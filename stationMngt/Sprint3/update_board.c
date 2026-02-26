#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include "update_board.h"
#include "central_data.h" 
#include "structs.h"

// Códigos ANSI para cores e controlo do cursor
#define ANSI_CLEAR  "\033[H\033[J"
#define ANSI_BOLD   "\033[1m"
#define ANSI_RESET  "\033[0m"
#define ANSI_GREEN  "\033[32m"
#define ANSI_YELLOW "\033[33m"
#define ANSI_CYAN   "\033[36m"

static int train_indent = 40;
static int train_direction = -1;

static void print_station_status(const char *data);
static void print_train(int indent);
static int next_train_indent(void);


void handle_update_board(Instruction *inst, BoardData *b_out) {
    if (inst == NULL || b_out == NULL) {
        return;
    }

    int t = last_sensor_readings.temp_val;
    int h = last_sensor_readings.hum_val;


    Track * track = inst->Track;
    Train * train = inst->Train;

    char * action_str = "SOMETHING GOT WRONG";

    if (b_out->msg[0] == '\0') {
        if (train->id > 0) {
            snprintf(b_out->msg, sizeof(b_out->msg), "%s | Trk:%02d | Train:%d",
                     action_str, track->id, train->id);
        } else if (train->id > 0) {
            snprintf(b_out->msg, sizeof(b_out->msg), "%s | Trk:%02d",
                     action_str, track->id);
        } else {
            snprintf(b_out->msg, sizeof(b_out->msg), "%-25s", action_str);
        }
    } else {
        char *sensor_sep = strstr(b_out->msg, "||");
        if (sensor_sep != NULL) {
            while (sensor_sep > b_out->msg && sensor_sep[-1] == ' ') {
                sensor_sep--;
            }
            *sensor_sep = '\0';
        }
    }


    size_t base_len = strlen(b_out->msg);
    if (base_len > 0 && b_out->msg[base_len - 1] != ' ' && base_len < sizeof(b_out->msg) - 1) {
        b_out->msg[base_len++] = ' ';
        b_out->msg[base_len] = '\0';
    }

    snprintf(b_out->msg + base_len, sizeof(b_out->msg) - base_len, "|| T:%02dC H:%02d%%",
             t, h);

    const unsigned int frame_delay_us = 150000; // ~0.15s between frames
    const int total_frames = 3000000 / frame_delay_us; // Roughly 5 seconds

    for (int frame = 0; frame < total_frames; frame++) {
        system("clear");
        print_station_status(b_out->msg);
        print_train(next_train_indent());
        fflush(stdout);
        usleep(frame_delay_us);
   }
    printf("\n");
    printf("\n");
}
// Draw the station status board
static void print_station_status(const char *data) {
    printf(ANSI_BOLD ANSI_CYAN);
    printf("\n\t   ____________________________________________________________   \n");
    printf("\t  |                                                            |  \n");
    printf("\t  |            RAILWAY STATION STATUS MONITOR                  |  \n");
    printf("\t  |____________________________________________________________|  \n");
    printf("\t  |                                                            |  \n");

    // Print the data line
    printf("\t  |  %-58s|  \n", data);

    printf("\t  |____________________________________________________________|  \n");
    printf("\t    ||                                                    ||    \n");
    printf(ANSI_RESET);
    printf("\n");
}

// Draw an impressive animated train ASCII art
static void print_train(int indent) {
    if (indent < 0) {
        indent = 0;
    } else if (indent > 60) {
        indent = 60;
    }

    char pad[100] = "";
    for (int i = 0; i < indent && i < 99; i++) {
        pad[i] = ' ';
    }
    pad[(indent < 99) ? indent : 99] = '\0';

    // Animated smoke puffs (alternate between frames)
    static int frame = 0;
    frame = (frame + 1) % 4;

    // Animated smoke - rises and drifts
    printf(ANSI_YELLOW);
    switch (frame) {
        case 0:
            printf("%s                 . . .                                              \n", pad);
            printf("%s                ( o o )                                             \n", pad);
            printf("%s               (  o  )                                              \n", pad);
            break;
        case 1:
            printf("%s                  . . .                                             \n", pad);
            printf("%s                 ( o o )                                            \n", pad);
            printf("%s                (  o  )                                             \n", pad);
            break;
        case 2:
            printf("%s                   . . .                                            \n", pad);
            printf("%s                  ( o o )                                           \n", pad);
            printf("%s                 (  o  )                                            \n", pad);
            break;
        default:
            printf("%s                    . . .                                           \n", pad);
            printf("%s                   ( o o )                                          \n", pad);
            printf("%s                  (  o  )                                           \n", pad);
            break;
    }

    // Locomotive body
    printf(ANSI_GREEN ANSI_BOLD);
    printf("%s               _||_                                                 \n", pad);
    printf("%s              |    | __   ___________________________________       \n", pad);
    printf("%s     _________|____|_||__|   EXPRESS  |  CAR 1  |  CAR 2   |_       \n", pad);
    printf("%s    |  _   _   ===      ||  _______   | _______ | _______  | |      \n", pad);
    printf("%s    | |_| |_|  ===  []  || |MEDWAY |  ||FREIGHT|||FREIGHT| | |      \n", pad);
    printf("%s    |  _   _   ===      || | 2025  |  || ::::: ||| ::::: | | |      \n", pad);
    printf("%s    | |*| |*|   O   []  || |_______|  ||_______|||_______| | |      \n", pad);
    printf(ANSI_RESET ANSI_GREEN);
    printf(
        "%s    |_________|_________|L|__________|_|_______|_|_______|_|_|      \n", pad);

    // Animated wheels with rail
    printf(ANSI_YELLOW);
    switch (frame) {
        case 0:
            printf("%s       (O)  (O)       (O)  (O)    (O)  (O)   (O)  (O)            \n", pad);
            break;
        case 1:
            printf("%s       (@)  (@)       (@)  (@)    (@)  (@)   (@)  (@)            \n", pad);
            break;
        case 2:
            printf("%s       (*)  (*)       (*)  (*)    (*)  (*)   (*)  (*)            \n", pad);
            break;
        default:
            printf("%s       (#)  (#)       (#)  (#)    (#)  (#)   (#)  (#)            \n", pad);
            break;
    }
    printf(ANSI_CYAN);
    printf("%s    ====o======o=========o======o======o====o=====o====o============\n", pad);
    printf(ANSI_RESET);
}

static int next_train_indent(void) {
    int indent = train_indent;

    train_indent += train_direction * 2;

    // Only move right-to-left, reset when reaching left edge
    if (train_indent <= 0) {
        train_indent = 40;  // Reset to right side
    }

    return indent;
}
