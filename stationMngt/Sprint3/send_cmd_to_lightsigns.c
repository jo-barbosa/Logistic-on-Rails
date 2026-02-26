#include <stdio.h>
#include "asm.h"
#include <string.h>
#include <unistd.h>     // Para write, close
#include <fcntl.h>      // Para open
#include <termios.h>    // Para configuração da porta de serie
#include <stdlib.h>     // Para exit
#include "structs.h"

#define SERIAL_PORT_NAME "/dev/ttyACM0"
#define BAUD_RATE B9600

// Função auxiliar para configurar a porta de serie
static int configure_serial_port(int fd) {
    struct termios tty;

    if (tcgetattr(fd, &tty) != 0) {
        perror("[COMMS] tcgetattr failed");
        return 0;
    }

    // Configurar Baud Rate (Input e Output)
    cfsetospeed(&tty, BAUD_RATE);
    cfsetispeed(&tty, BAUD_RATE);

    // Configurações standard para 8N1 (8 bits de dados, Sem paridade, 1 Stop bit)
    tty.c_cflag &= ~PARENB;      // Sem paridade
    tty.c_cflag &= ~CSTOPB;      // 1 Stop bit
    tty.c_cflag &= ~CSIZE;
    tty.c_cflag |= CS8;          // 8 bits de dados
    tty.c_cflag |= CREAD | CLOCAL; // Ativar leitura e modo local
    
    // Configurações de modo (Raw mode: sem processamento de caracteres)
    tty.c_lflag = 0;
    tty.c_oflag = 0;
    tty.c_cc[VMIN]  = 0;         // Non-blocking read (mínimo de 0 bytes)
    tty.c_cc[VTIME] = 5;         // Timeout de 0.5s

    tcflush(fd, TCIFLUSH); // Limpa o buffer de entrada

    if (tcsetattr(fd, TCSANOW, &tty) != 0) {
        perror("[COMMS] tcsetattr failed");
        return 0;
    }
    return 1;
}

void send_cmd_to_lightsigns(LightCmd *l_out) {
    //printf("[DEBUG] About to open %s\n", SERIAL_PORT_NAME);

    char formated_cmd[19];
    if (l_out== NULL) {
        printf("[LIGHTSIGNS ERROR]: Empty light command received.\n");
        return;
    }

    if (format_command(l_out->cmd_str, l_out->number, formated_cmd) == 0) {
        printf("[LIGHTSIGNS ERROR]: Command invalid.\n");
        return;
    }

    // 2. Abertura da Porta de Serie
    // O_WRONLY: Apenas para escrita. O_NOCTTY: Não o torna o terminal de controlo. O_SYNC: Escrita síncrona.
    int fd = open(SERIAL_PORT_NAME, O_WRONLY | O_NOCTTY | O_SYNC);

    if (!isatty(fd)) {
    printf("[COMMS ERROR] %s is not a TTY device.\n", SERIAL_PORT_NAME);
    close(fd);
    return;
    }
    
   if (fd < 0) {
        printf("\n[COMMS ERROR] Failed to open port %s. (Permissions? Device connected?)\n",
               SERIAL_PORT_NAME);
        perror("[COMMS ERROR] open failed");
        return;
    }

    // 3. Configuração da Porta
    if (!configure_serial_port(fd)) {
        close(fd);
        return;
    }

    // 4. Escrita do Comando (com '\n' no final)
    char final_cmd[20];
    snprintf(final_cmd, sizeof(final_cmd), "%s\n", formated_cmd);
    
    ssize_t bytes_written = write(fd, final_cmd, strlen(final_cmd));
    
    // 5. Fecho e Relatório
    close(fd);

    if (bytes_written < 0) {
        printf("\n[COMMS ERROR] Failed to write command '%s' to port.\n", formated_cmd);
        perror("[COMMS ERROR] write failed");
    } else {
        //printf("\n[COMMS SUCCESS] Telegram '%s' sent to %s (%d bytes).\n", formated_cmd, SERIAL_PORT_NAME, bytes_written);
    }
    return;

}

