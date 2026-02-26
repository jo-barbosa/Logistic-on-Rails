
// usac13.c (revised with error-return fixes and robustness)
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>

#include "usac13.h"
#include "central_data.h"
#include "asm.h"

// ---------------------- Configuration ----------------------
#ifndef SENSOR_SERIAL_PORT
// "/dev/ttyS1" or "/dev/ttyUSB0" or "/dev/ttyACM0"
#define SENSOR_SERIAL_PORT "/dev/ttyACM0"
#endif

#ifndef SENSOR_BAUD
#define SENSOR_BAUD 9600
#endif

#ifndef SENSOR_READ_TIMEOUT_MS
#define SENSOR_READ_TIMEOUT_MS 500   // half a second
#endif


#define FALLBACK_GTH_CMD "GTH\n"
// -----------------------------------------------------------

#include <fcntl.h>
#include <termios.h>
#include <unistd.h>
#include <errno.h>



static int baud_to_constant(int baud) {
  switch (baud) {
    case 9600:   return B9600;
    case 19200:  return B19200;
    case 38400:  return B38400;
    case 57600:  return B57600;
    case 115200: return B115200;
    default:     return B9600;
  }
}


static int open_sensor_port_read(void) {
  int fd = open(SENSOR_SERIAL_PORT, O_RDWR | O_NOCTTY | O_SYNC);
  if (fd < 0) {
      perror("[SENSORS DRIVER] open(read)");
      return -1;
  }

  struct termios tty;
  memset(&tty, 0, sizeof tty);
  if (tcgetattr(fd, &tty) != 0) {
      perror("[SENSORS DRIVER] tcgetattr");
      close(fd);
      return -1;
  }

  cfsetospeed(&tty, baud_to_constant(SENSOR_BAUD));
  cfsetispeed(&tty, baud_to_constant(SENSOR_BAUD));
  tty.c_cflag = (tty.c_cflag & ~CSIZE) | CS8;
  tty.c_iflag &= ~IGNBRK;
  tty.c_lflag = 0;
  tty.c_oflag = 0;
  tty.c_cc[VMIN]  = 0;  // non-blocking-ish
  tty.c_cc[VTIME] = (SENSOR_READ_TIMEOUT_MS + 99) / 100; // deciseconds

  tty.c_iflag &= ~(IXON | IXOFF | IXANY);
  tty.c_cflag |= (CLOCAL | CREAD);
  tty.c_cflag &= ~(PARENB | PARODD);
  tty.c_cflag &= ~CSTOPB;
  tty.c_cflag &= ~CRTSCTS;

  if (tcsetattr(fd, TCSANOW, &tty) != 0) {
      perror("[SENSORS DRIVER] tcsetattr");
      close(fd);
      return -1;
  }

  return fd;
}

static int read_frame(int fd, char *out, size_t out_sz) {
  if (fd < 0) return 0;
  size_t used = 0;
  char buf[64];

  for (;;) {
      if (used >= out_sz - 1) break;

      size_t to_read = (out_sz - used - 1 < sizeof(buf))
                       ? (out_sz - used - 1) : sizeof(buf);
      ssize_t n = read(fd, buf, to_read);

      if (n < 0) {
          if (errno == EAGAIN || errno == EWOULDBLOCK) {
              printf("[SENSORS DRIVER] read timeout/no data (used=%zu bytes so far)\n", used);
              break;
          }
          perror("[SENSORS DRIVER] read");
          return 0;
      }
      if (n == 0) {
          printf("[SENSORS DRIVER] EOF reached (used=%zu bytes)\n", used);
          break;
      }

      for (ssize_t i = 0; i < n && used < out_sz - 1; i++) {
          out[used++] = buf[i];
          if (buf[i] == '\n') goto done;
      }
  }
done:
  while (used > 0 && (out[used-1] == '\r' || out[used-1] == '\n')) used--;
  out[used] = '\0';
  return (used > 0);
}

static int send_and_read_sensors(const char *cmd, char *response, size_t resp_sz) {
  // Open port once for both write and read
  int fd = open_sensor_port_read();  // Opens with O_RDWR
  if (fd < 0) return 0;

  // Send command
  char buf[32];
  snprintf(buf, sizeof(buf), "%s\n", cmd);
  size_t len = strlen(buf);

  ssize_t n = write(fd, buf, len);
  if (n < 0) {
      perror("[SENSORS DRIVER] write");
      close(fd);
      return 0;
  }
  if ((size_t)n != len) {
      fprintf(stderr, "[SENSORS DRIVER] write: short write (%zd/%zu)\n", n, len);
      close(fd);
      return 0;
  }

  // Wait for Arduino to process and respond
  usleep(100000); // 100ms delay

  // Clear response buffer
  memset(response, 0, resp_sz);

  // Read response
  int ok = read_frame(fd, response, resp_sz);
  close(fd);

  return ok;
}

void wait_for_data_from_sensors(void) {
  // This function is now a wrapper for backward compatibility
  // But should not be used - use send_and_read_sensors instead
  int fd = open_sensor_port_read();
  if (fd < 0) return;

  // Clear frame buffer before reading
  memset(frame, 0, SENSOR_FRAME_MAX);

  int ok = read_frame(fd, frame, SENSOR_FRAME_MAX);
  close(fd);


  if (!ok || frame[0] == '\0') return;

  // Optional basic validation:
  // if (!strstr(frame, "TEMP&unit:") || !strstr(frame, "HUM&unit:")) return;
}

// ----------------- Helper: Copy last 'take' values (FIFO order) -----------------
static void copy_last_window_to_array(const CircularBuffer *cb, int *dest, int take) {
    int idx = *(cb->tail);               // dereference tail pointer
    for (int i = 0; i < take; i++) {
        dest[i] = cb->data[idx];
        idx++;
        if (idx >= cb->length) idx = 0;
    }
}


// ----------------- Helper: Enqueue via ASM -----------------
static int enqueue_value_c(CircularBuffer *cb, int value) {
    // enqueue_value expects int* for nelem/tail/head — we pass the pointers stored in cb
    return enqueue_value(cb->data, cb->length, cb->nelem, cb->tail, cb->head, value);
}


// ----------------- Process a single sensor (TEMP or HUM) -----------------
static int process_single_sensor(char *raw, char *token,
                                 CircularBuffer *cb,
                                 char *unit_dest, int *median_out) {
    int value = 0;
    char unit_buf[20] = {0};
    if (extract_data(raw, token, unit_buf, &value) == 0) return 0;

    if (unit_dest) strcpy(unit_dest, unit_buf);
    enqueue_value_c(cb, value);

    if (*(cb->nelem) > 0) {
        int take = (cb->length > 0)
            ? ((*(cb->nelem) < cb->length) ? *(cb->nelem) : cb->length)
            : *(cb->nelem);

        int *tmp = (int*)malloc((size_t)take * sizeof(int));
        if (!tmp) return 0;

        copy_last_window_to_array(cb, tmp, take);
        int ok = median(tmp, take, median_out);
        free(tmp);
        return ok ? 1 : 0;
    }
    return 0;
}

// ----------------- Cold start priming -----------------
static void cold_start_fill(void) {
    int spins = temp_buffer.length > 0 ? temp_buffer.length : 10;

    for (int i = 0; i < spins; i++) {
        // Perform a single read cycle
        char cmd[20] = {0};
        if (!format_command("GTH", 0, cmd)) strcpy(cmd, FALLBACK_GTH_CMD);


        int ok = send_and_read_sensors(cmd, frame, SENSOR_FRAME_MAX);
        if (!ok) {
            printf("Failed to get sensor data, retrying...\n");
            usleep(500000); // wait longer on error
            continue;
        }

        char *raw_data = frame;

        if (!raw_data || raw_data[0] == '\0') {
            // If no data, wait a bit and retry next spin
            usleep(100000);
            continue;
        }

        int temp_med = 0, hum_med = 0;
        (void)process_single_sensor(raw_data, "TEMP", &temp_buffer,
                                    last_sensor_readings.temp_unit, &temp_med);
        (void)process_single_sensor(raw_data, "HUM",  &hum_buffer,
                                    last_sensor_readings.hum_unit,  &hum_med);

        usleep(100000); // 100ms pacing
    }
}

// ----------------- Public API: USAC13 -----------------
void update_sensors_data() {

    int numb_elems = *temp_buffer.nelem;

    if (numb_elems == 0) {
        printf("[SYSTEM] Auto-calibrating sensors...");
        fflush(stdout);
        cold_start_fill();
        printf(" Done.\n");
    }

    // 1) Build and send GTH, then read response
    char cmd[20] = {0};
    if (!format_command("gTh", 0, cmd)) strcpy(cmd, FALLBACK_GTH_CMD);

    int ok = send_and_read_sensors(cmd, frame, SENSOR_FRAME_MAX);
    if (!ok) {
        fprintf(stderr, "[SYSTEM] Failed to get sensor data.\n");
        return; // Abort update if read fails
    }

    char *raw_data = frame;
    if (!raw_data || raw_data[0] == '\0') return;

    // 3) Parse, enqueue, median
    int temp_med = 0, hum_med = 0;
    int t_ok = process_single_sensor(raw_data, "TEMP", &temp_buffer,
                                     last_sensor_readings.temp_unit, &temp_med);
    int h_ok = process_single_sensor(raw_data, "HUM",  &hum_buffer,
                                     last_sensor_readings.hum_unit,  &hum_med);

    // 4) Update global state
    if (t_ok) last_sensor_readings.temp_val = temp_med;
    if (h_ok) last_sensor_readings.hum_val  = hum_med;
}
