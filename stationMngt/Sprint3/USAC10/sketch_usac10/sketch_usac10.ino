
// === USAC10: Sensors + LightSigns + Passive Buzzer (Arduino) ===
// Commands (newline-terminated):
//   "GTH" -> TEMP&unit:C&value:<int>#HUM&unit:%&value:<int>
//   "RE,xx" | "YE,xx" | "GE,xx" | "RB,xx"  (xx = 01..99)
//
// Features:
//   - Passive buzzer: startup 3-note melody; beep on every LED command;
//     beep during LED startup test (each per-track step + each group test).
//   - Startup LED self-test: per-track (G->Y->R) then all R, all Y, all G.
//   - Exclusive state per track; RB = red blink (non-blocking).
//   - White LED blinks exactly while any tone plays (startup, test, command beep).
//   - Blue LED blinks (non-blocking) every time sendTempHumFrame() is invoked.
//   - Blue error blink for invalid LED commands.
//   - Baud: 9600 to match PC side (usac13.c).

#include <Arduino.h>
#include <string.h>
#include <stdlib.h>
#include "DHT.h"

// ---------------- Configuration ----------------
#define DHTPIN   16
#define DHTTYPE  DHT11

#define NR_TRACKS 4

// ----- LED pin mapping -----
//   T1: R=2,  Y=3,  G=4
//   T2: R=6,  Y=7,  G=8
//   T3: R=10, Y=11, G=12
//   T4: R=21, Y=20, G=19
const uint8_t RED_PINS[NR_TRACKS]    = {2, 6, 10, 21};
const uint8_t YELLOW_PINS[NR_TRACKS] = {3, 7, 11, 20};
const uint8_t GREEN_PINS[NR_TRACKS]  = {4, 8, 12, 19};

// ----- Passive BUZZER (use tone()) + status LEDs -----
#define BUZZER_PIN       15      // buzzer pin
#define WHITE_PIN        14      // white LED pin (tones sync)
#define BLUE_PIN         17      // blue LED pin (blink on sensor frame)

// Command beep
#define CMD_BEEP_FREQ    1000    // Hz
#define CMD_BEEP_MS      40      // short command beep

// Blue sensor-frame blink
#define BLUE_BLINK_MS        60  // ms when sendTempHumFrame() runs
#define BLUE_ERROR_BLINK_MS  1000  // ms when an invalid LED command is received

// Startup melody: three notes
#define STARTUP_TONE_FREQ_1  880   // A5
#define STARTUP_TONE_FREQ_2  988   // B5
#define STARTUP_TONE_FREQ_3  1175  // D6
#define STARTUP_TONE_MS      120
#define STARTUP_GAP_MS        30

// LED startup test timing
#define TEST_STEP_MS       150     // per-track single-color step
#define TEST_GROUP_ON_MS   300     // hold time for group ON
#define TEST_GROUP_GAP_MS  150     // gap between groups

// RB blink period
#define RED_BLINK_PERIOD_MS 500

// Serial
#define RX_BUF_LEN 64

// ---------------- Globals ----------------
DHT dht(DHTPIN, DHTTYPE);

struct TrackState {
  bool blinkRed;
  bool redLevel;
  unsigned long lastToggleMs;
};

TrackState track[NR_TRACKS];

// White LED non-blocking blink state (for command beeps)
static bool whiteBlinkOn = false;
static unsigned long whiteBlinkOffAt = 0;

// Blue LED non-blocking blink state (for sensor frame + error feedback)
static bool blueBlinkOn = false;
static unsigned long blueBlinkOffAt = 0;

// ---------------- Prototypes ----------------
static inline void setPin(uint8_t pin, uint8_t level);
static void beep_cmd(void);
static void beep_note(uint16_t freq, uint16_t ms);
static void serviceWhiteBlink(void);
static void blink_blue_now(uint16_t ms);
static void serviceBlueBlink(void);

static void trackAllOff(int t);
static void allTracksAllOff(void);
static void setTrackState(int t, char cmd);
static void serviceBlinkers(void);

static char* trim(char* s);
static void toUpperStr(char* s);

struct LedCmd { char c; int trackIndex; };
static struct LedCmd parseLedCmd(char* line);

static void sendTempHumFrame(void);
static bool readCommandLine(char* rxBuf, size_t cap);

static void test_one_track_color(int t, char color);
static void set_all_color(char color, bool on);
static void run_startup_led_test(void);
static void serviceHeartbeat(void);

// ---------------- Helpers ----------------
static inline void setPin(uint8_t pin, uint8_t level) { digitalWrite(pin, level); }

// Non-blocking single beep for commands (sync white LED)
static void beep_cmd(void) {
  // Start tone for duration; the core stops it automatically
  tone(BUZZER_PIN, CMD_BEEP_FREQ, CMD_BEEP_MS);

  // Turn white LED ON now; schedule OFF at same time as tone ends
  digitalWrite(WHITE_PIN, HIGH);
  whiteBlinkOn = true;
  whiteBlinkOffAt = millis() + CMD_BEEP_MS;
}

// Blocking helper used only during startup sequences (sync white LED via delay)
static void beep_note(uint16_t freq, uint16_t ms) {
  digitalWrite(WHITE_PIN, HIGH);       // white LED ON while note plays
  tone(BUZZER_PIN, freq, ms);
  delay(ms);                           // keep LED on exactly for note duration
  noTone(BUZZER_PIN);
  digitalWrite(WHITE_PIN, LOW);        // white LED OFF after note
}

// Service white LED non-blocking blink (for command beeps)
static void serviceWhiteBlink(void) {
  if (whiteBlinkOn && (long)(millis() - whiteBlinkOffAt) >= 0) {
    digitalWrite(WHITE_PIN, LOW);
    whiteBlinkOn = false;
  }
}

// Turn blue ON now and schedule OFF after ms (non-blocking)
static void blink_blue_now(uint16_t ms) {
  digitalWrite(BLUE_PIN, HIGH);
  blueBlinkOn = true;
  blueBlinkOffAt = millis() + ms;
}

// Service blue LED auto-off
static void serviceBlueBlink(void) {
  if (blueBlinkOn && (long)(millis() - blueBlinkOffAt) >= 0) {
    digitalWrite(BLUE_PIN, LOW);
    blueBlinkOn = false;
  }
}

// ---------------- LightSigns helpers ----------------
static void trackAllOff(int t) {
  if (t < 0 || t >= NR_TRACKS) return;
  setPin(RED_PINS[t], LOW);
  setPin(YELLOW_PINS[t], LOW);
  setPin(GREEN_PINS[t], LOW);
  track[t].blinkRed = false;
  track[t].redLevel = LOW;
}

static void allTracksAllOff(void) {
  for (int t = 0; t < NR_TRACKS; ++t) trackAllOff(t);
}

// Set track state and beep once if valid
static void setTrackState(int t, char cmd) {
  if (t < 0 || t >= NR_TRACKS) return;

  // Enforce exclusivity
  trackAllOff(t);

  bool processed = true;
  switch (cmd) {
    case 'R': setPin(RED_PINS[t], HIGH); break;          // RE
    case 'Y': setPin(YELLOW_PINS[t], HIGH); break;       // YE
    case 'G': setPin(GREEN_PINS[t], HIGH); break;        // GE
    case 'B': // RB (blink red)
      track[t].blinkRed = true;
      track[t].redLevel = HIGH;
      setPin(RED_PINS[t], HIGH);
      track[t].lastToggleMs = millis();
      break;
    default:
      processed = false; // unknown -> keep OFF
      break;
  }

  if (processed) {
    beep_cmd(); // confirmation beep (non-blocking, white LED synced)
  }
}

static void serviceBlinkers(void) {
  unsigned long now = millis();
  for (int t = 0; t < NR_TRACKS; ++t) {
    if (track[t].blinkRed && (now - track[t].lastToggleMs) >= RED_BLINK_PERIOD_MS) {
      track[t].redLevel = !track[t].redLevel;
      setPin(RED_PINS[t], track[t].redLevel ? HIGH : LOW);
      track[t].lastToggleMs = now;
    }
  }
}

// ---------------- String utils ----------------
static char* trim(char* s) {
  while (*s == ' ' || *s == '\t' || *s == '\r') ++s;
  size_t n = strlen(s);
  while (n > 0 && (s[n-1] == ' ' || s[n-1] == '\t' || s[n-1] == '\r' || s[n-1] == '\n')) s[--n] = '\0';
  return s;
}
static void toUpperStr(char* s) {
  while (*s) {
    if (*s >= 'a' && *s <= 'z') *s = (char)(*s - 'a' + 'A');
    ++s;
  }
}

// ---------------- Command parsing ----------------
static struct LedCmd parseLedCmd(char* line) {
  struct LedCmd out;
  out.c = '\0';            // invalid marker
  out.trackIndex = -1;

  char* comma = strchr(line, ',');
  if (!comma) return out;

  *comma = '\0';
  toUpperStr(line);           // ensure token is uppercase (RE/YE/GE/RB) during test phase
  char* num = trim(comma + 1);

  int trackNo = atoi(num);
  if (trackNo < 1 || trackNo > 99) return out;

  int idx = trackNo - 1;
  if (idx >= NR_TRACKS) return out;

  if (strcmp(line, "RE") == 0)      out.c = 'R';
  else if (strcmp(line, "YE") == 0) out.c = 'Y';
  else if (strcmp(line, "GE") == 0) out.c = 'G';
  else if (strcmp(line, "RB") == 0) out.c = 'B';
  else                              out.c = '\0';

  out.trackIndex = (out.c == '\0') ? -1 : idx;
  return out;
}

// ---------------- Sensors ----------------
static void sendTempHumFrame(void) {
  float t = dht.readTemperature();  // Celsius
  float h = dht.readHumidity();     // Percentage
  if (isnan(t) || isnan(h)) return; // silent if sensor read fails (PC will retry)

  // Round to nearest int without math library dependency
  int ti = (int)(t >= 0 ? (t + 0.5f) : (t - 0.5f));
  int hi = (int)(h >= 0 ? (h + 0.5f) : (h - 0.5f));

  char buf[80];
  // No spaces; strict formatting for USAC03 extract_data(...)
  // NOTE: '%' must be escaped as "%%" in printf-format strings.
  snprintf(buf, sizeof(buf),
           "TEMP&unit:C&value:%d#HUM&unit:%%&value:%d",
           ti, hi);

  // Blink blue to indicate sensor frame transmission (non-blocking)
  blink_blue_now(BLUE_BLINK_MS);

  Serial.println(buf);
}

// ---------------- Serial input ----------------
static bool readCommandLine(char* rxBuf, size_t cap) {
  if (!Serial.available()) return false;
  size_t used = 0;
  while (Serial.available()) {
    char ch = (char)Serial.read();
    if (ch == '\n') break;
    if (used + 1 < cap) rxBuf[used++] = ch;
  }
  rxBuf[used] = '\0';
  return used > 0;
}

// ---------------- Startup LED test (with passive-buzzer beeps + white LED) ----------------
static void test_one_track_color(int t, char color) {
  if (t < 0 || t >= NR_TRACKS) return;

  // clear track
  setPin(RED_PINS[t], LOW);
  setPin(YELLOW_PINS[t], LOW);
  setPin(GREEN_PINS[t], LOW);

  switch (color) {
    case 'R': setPin(RED_PINS[t], HIGH);    break;
    case 'Y': setPin(YELLOW_PINS[t], HIGH); break;
    case 'G': setPin(GREEN_PINS[t], HIGH);  break;
  }
}

static void set_all_color(char color, bool on) {
  uint8_t lvl = on ? HIGH : LOW;
  for (int t = 0; t < NR_TRACKS; ++t) {
    switch (color) {
      case 'R': setPin(RED_PINS[t], lvl);    break;
      case 'Y': setPin(YELLOW_PINS[t], lvl); break;
      case 'G': setPin(GREEN_PINS[t], lvl);  break;
    }
  }
}

static void run_startup_led_test(void) {
  // Test blue led
    blink_blue_now(BLUE_BLINK_MS);

  // 1) One track at a time: G -> Y -> R for each track, beep + white LED at each step
  for (int t = 0; t < NR_TRACKS; ++t) {
    // Green
    test_one_track_color(t, 'G');
    digitalWrite(WHITE_PIN, HIGH);
    tone(BUZZER_PIN, CMD_BEEP_FREQ, CMD_BEEP_MS); delay(CMD_BEEP_MS);
    digitalWrite(WHITE_PIN, LOW);
    delay(TEST_STEP_MS);

    // Yellow
    test_one_track_color(t, 'Y');
    digitalWrite(WHITE_PIN, HIGH);
    tone(BUZZER_PIN, CMD_BEEP_FREQ, CMD_BEEP_MS); delay(CMD_BEEP_MS);
    digitalWrite(WHITE_PIN, LOW);
    delay(TEST_STEP_MS);

    // Red
    test_one_track_color(t, 'R');
    digitalWrite(WHITE_PIN, HIGH);
    tone(BUZZER_PIN, CMD_BEEP_FREQ, CMD_BEEP_MS); delay(CMD_BEEP_MS);
    digitalWrite(WHITE_PIN, LOW);
    delay(TEST_STEP_MS);

    // Clear
    setPin(RED_PINS[t], LOW);
    setPin(YELLOW_PINS[t], LOW);
    setPin(GREEN_PINS[t], LOW);
    delay(TEST_STEP_MS / 2);
  }

  // 2) Group tests: white LED blink + beep when turning ON each group
  set_all_color('R', true);
  digitalWrite(WHITE_PIN, HIGH);
  tone(BUZZER_PIN, CMD_BEEP_FREQ, CMD_BEEP_MS); delay(CMD_BEEP_MS);
  digitalWrite(WHITE_PIN, LOW);
  delay(TEST_GROUP_ON_MS);
  set_all_color('R', false);
  delay(TEST_GROUP_GAP_MS);

  set_all_color('Y', true);
  digitalWrite(WHITE_PIN, HIGH);
  tone(BUZZER_PIN, CMD_BEEP_FREQ, CMD_BEEP_MS); delay(CMD_BEEP_MS);
  digitalWrite(WHITE_PIN, LOW);
  delay(TEST_GROUP_ON_MS);
  set_all_color('Y', false);
  delay(TEST_GROUP_GAP_MS);

  set_all_color('G', true);
  digitalWrite(WHITE_PIN, HIGH);
  tone(BUZZER_PIN, CMD_BEEP_FREQ, CMD_BEEP_MS); delay(CMD_BEEP_MS);
  digitalWrite(WHITE_PIN, LOW);
  delay(TEST_GROUP_ON_MS);
  set_all_color('G', false);
  delay(TEST_GROUP_GAP_MS);

  // 3) Ensure all OFF and no blink latched
  allTracksAllOff();
}

// ---------------- Heartbeat (optional) ----------------
static void serviceHeartbeat(void) {
  static unsigned long lastBeat = 0;
  unsigned long now = millis();
  if (now - lastBeat >= 1000) {
    digitalWrite(LED_BUILTIN, !digitalRead(LED_BUILTIN));
    lastBeat = now;
  }
}

// ---------------- Arduino setup/loop ----------------
void setup() {
  Serial.begin(9600);
  dht.begin();

  // LED pins
  for (int t = 0; t < NR_TRACKS; ++t) {
    pinMode(RED_PINS[t], OUTPUT);
    pinMode(YELLOW_PINS[t], OUTPUT);
    pinMode(GREEN_PINS[t], OUTPUT);
    trackAllOff(t);
  }

  // Passive buzzer + status LEDs
  pinMode(BUZZER_PIN, OUTPUT);
  noTone(BUZZER_PIN);
  pinMode(WHITE_PIN, OUTPUT);
  digitalWrite(WHITE_PIN, LOW);
  pinMode(BLUE_PIN, OUTPUT);
  digitalWrite(BLUE_PIN, LOW);

  // Heartbeat LED (optional)
  pinMode(LED_BUILTIN, OUTPUT);
  digitalWrite(LED_BUILTIN, LOW);

  // --- Startup melody (3 notes) with white LED sync ---
  // Note 1
  digitalWrite(WHITE_PIN, HIGH);
  tone(BUZZER_PIN, STARTUP_TONE_FREQ_1, STARTUP_TONE_MS);
  delay(STARTUP_TONE_MS);
  noTone(BUZZER_PIN);
  digitalWrite(WHITE_PIN, LOW);
  delay(STARTUP_GAP_MS);
  // Note 2
  digitalWrite(WHITE_PIN, HIGH);
  tone(BUZZER_PIN, STARTUP_TONE_FREQ_2, STARTUP_TONE_MS);
  delay(STARTUP_TONE_MS);
  noTone(BUZZER_PIN);
  digitalWrite(WHITE_PIN, LOW);
  delay(STARTUP_GAP_MS);
  // Note 3
  digitalWrite(WHITE_PIN, HIGH);
  tone(BUZZER_PIN, STARTUP_TONE_FREQ_3, STARTUP_TONE_MS);
  delay(STARTUP_TONE_MS);
  noTone(BUZZER_PIN);
  digitalWrite(WHITE_PIN, LOW);

  // LED startup self-test (with beeps + white LED)
  run_startup_led_test();
}

void loop() {
  // Service periodic tasks
  serviceBlinkers();
  serviceWhiteBlink();  // handle white LED auto-off for non-blocking beeps
  serviceBlueBlink();   // handle blue LED auto-off for sensor frame / error blink

  // Handle incoming commands
  char rx[RX_BUF_LEN];
  if (readCommandLine(rx, sizeof(rx))) {
    char* line = trim(rx);
    toUpperStr(line);               // robust: handle lowercase inputs too

    if (strcmp(line, "GTH") == 0) {
      // Do not blink here (sendTempHumFrame() already blinks blue)
      sendTempHumFrame();
    } else {
      struct LedCmd lc = parseLedCmd(line);
      if (lc.c != '\0' && lc.trackIndex != -1) {
        setTrackState(lc.trackIndex, lc.c);
      } else {
        // Invalid / unknown command -> blue "error" blink
        blink_blue_now(BLUE_ERROR_BLINK_MS);
      }
    }
  }

  // Heartbeat
  serviceHeartbeat();
}
