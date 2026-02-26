#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <ctype.h>
#include "ui.h"
#include "structs.h"
#include "central_data.h"
#include <termios.h>
#include <unistd.h>


// Clears the input buffer (stdin) if there is leftover data
void clean_stdin() {
    int c;
    while ((c = getchar()) != '\n' && c != EOF);
}

// Safely reads an integer. Retries until valid input is received.
int read_int(int *value) {
    char buffer[20];
    while (1) {
        if (fgets(buffer, sizeof(buffer), stdin) != NULL) {
            // Remove trailing newline
            buffer[strcspn(buffer, "\n")] = 0;
            
            // Check if string is empty
            if (strlen(buffer) == 0) {
                printf("Invalid input. Please enter a number: ");
                continue;
            }

            // Try to convert
            if (sscanf(buffer, "%d", value) == 1) {
                return 1;
            }
            printf("Invalid input. Please enter a number: ");
        } else {
            return 0;
        }
    }
}

// Reads a string and removes the trailing newline
void read_str(char *buffer, int size) {
    if (fgets(buffer, size, stdin) != NULL) {
        size_t len = strlen(buffer);
        if (len > 0 && buffer[len-1] == '\n') {
            buffer[len-1] = '\0';
        }
    }
}
/**
 * Reads a password from stdin with masked input (no echo).
 */
static void read_password_masked(char *buffer, int size) {
    struct termios oldt, newt;

    if (tcgetattr(STDIN_FILENO, &oldt) == -1) {
        buffer[0] = '\0';
        return;
    }

    newt = oldt;
    newt.c_lflag &= ~(ECHO | ICANON);
    newt.c_cc[VMIN] = 1;
    newt.c_cc[VTIME] = 0;

    if (tcsetattr(STDIN_FILENO, TCSANOW, &newt) == -1) {
        buffer[0] = '\0';
        return;
    }

    int idx = 0;
    int ch;
    while (idx < size - 1 && (ch = getchar()) != '\n' && ch != EOF) {
        if (ch == 127 || ch == '\b') {
            if (idx > 0) {
                idx--;
                printf("\b \b");
                fflush(stdout);
            }
        } else if (isprint(ch)) {
            buffer[idx++] = (char)ch;
            putchar('*');
            fflush(stdout);
        }
    }

    buffer[idx] = '\0';
    putchar('\n');

    tcsetattr(STDIN_FILENO, TCSANOW, &oldt);
}

// --- MENUS ---

void show_main_menu() {
    printf("\n========================================\n");
    printf("      RAILWAY STATION MANAGER v1.0      \n");
    printf("========================================\n");
        printf("\n");
    printf("1. Manage Trains\n");
    printf("2. Manage Tracks\n");
    printf("3. Export Logs\n");
        printf("\n");
    printf("========================================\n");
        printf("\n");
    printf("4. Logout\n");
    printf("0. Exit System\n");
        printf("\n");
    printf("========================================\n");
        printf("\n");
    printf("Select Option: ");
}
/**
 * Show Track Management Menu
 */
void show_track_menu() {
    printf("\n--- Track Management Operations ---\n");
    printf("1. Set Track as Reserved \n");
    printf("2. Set Track to Non-Operational (Maintenance)\n");
    printf("3. Set Track to Free\n");
    printf("4. Set Track to Occupied\n");
    printf("0. Back\n");
    printf("Select Operation: ");
}

// --- LOGIN HANDLER ---

void handle_login_screen(char *user, char *pass) {
    char * input_user = malloc(sizeof(char) * MAX_USERNAME);
    char * input_pass = malloc(sizeof(char) * MAX_PASS);
    

    printf("\n=== AUTHENTICATION REQUIRED ===\n");
    printf("\n===============================\n");
    printf("\n");
    printf("Default user credentials:\n");
    printf("Username: bob\n");
    printf("Password: BOB\n");
    printf("\n===============================\n");
    printf("\n");
    printf("Username: "); 
    read_str(input_user, MAX_USERNAME);

    printf("\n===============================\n");

    printf("\n");
    printf("Password: "); 
    read_password_masked(input_pass, MAX_PASS);
    printf("\n");

    // printf("Username entered: %s\n", input_user);
    // printf("Password entered: %s\n", input_pass);

    if (user) {
        strcpy(user, input_user);
    }
    if (pass) {
        strcpy(pass, input_pass);
    }

    printf("===============================\n");
        printf("\n");
    printf("Verifying credentials...\n");
        printf("\n");
    printf("===============================\n");
        printf("\n");
}

// --- INSTRUCTION BUILDERS ---
const char *train_state_str(int state) {
    switch (state) {
        case 0: return "Stopped";
        case 1: return "Moving";
        case -1: return "Emergency Stop";
        default: return "Unknown";
    }
}

/**
 * Show list of Trains
 */
void show_trains_list() {
    printf("\nAvailable Trains:\n");
    printf("\n");
    for (int i = 0; i < num_trains; i++) {
        const char *state_str = train_state_str(trains[i].state);
        printf("%d. Train ID: %d | State: %s\n", 
            i+1, 
            trains[i].id, 
            state_str);
    }
    printf("0. Back\n");
    printf("\n");
}

const char *show_extended_state(char state) {
    switch (state) {
        case 'F': return "Free";
        case 'O': return "Occupied";
        case 'M': return "Maintenance";
        case 'R': return "Reserved";
        default:  return "Unknown";
    }
}

/**
 * Show list of Tracks
 */
void show_tracks_list() {
    printf("\nAvailable Tracks:\n\n");
    for (int i = 0; i < num_tracks; i++) {
        const char *state_str = show_extended_state(tracks[i].state);
        printf("%d. Track ID: %d | State: %s\n",
               i + 1,
               tracks[i].id,
               state_str);
    }
    printf("0. Back\n\n");
}
/**
 * Assign Track to Arriving Train
 */
void assign_track_to_arrival(Instruction * inst) {
    show_tracks_list();
    printf("Enter Track ID to assign for arrival: ");
    int track_nr = -1;
    read_int(&track_nr);
    if (track_nr == 0) {
        inst->code = OP_ERROR;
        return;
    }

    if (track_nr < 1 || track_nr > num_tracks) {
        printf("Invalid Track ID. Aborting assignment.\n");
        inst->Track = NULL;
        inst->code = OP_ERROR;
        return;
    }
    inst->Track = &tracks[track_nr - 1];
    printf("\n");
    printf("Selected Track ID: %d\n", inst->Track->id);
    
}

// Manage Train Operations
void ui_manage_train_ops_instruction(Instruction * inst) {
    printf("\n>>> Manage Train Operations <<<\n");
        printf("\n");
    show_trains_list();
    printf("\n");
    printf("Enter Train NR to manage: ");
    int train_nr = -1;
    read_int(&train_nr);
    if (train_nr == 0) {
        inst->code = OP_ERROR;
        return;
    }

    if (train_nr < 1 || train_nr > num_trains) {
        printf("Invalid Train ID. Aborting operation.\n");
        inst->code = OP_ERROR;
        return;
    }

    inst->Train = &trains[train_nr - 1];
    printf("\n");
    printf("Selected Train ID: %d\n", inst->Train->id);
    

    if (inst->Train->state == 1 || inst->Train->state == -1) {
        inst->code = OP_ARRIVE_TRAIN;
        assign_track_to_arrival(inst);
    } else {
        inst->code = OP_DEPART_TRAIN;
    }

}
/**
 * Manage Track Operations
 */

void ui_manage_track_ops_instruction(Instruction * inst) {
    show_track_menu();
    int option = -1;
    read_int(&option);

    switch (option) {
        case 1: // Set Reserved
            printf("Selecte a Track to set as Reserved:\n");
                printf("\n");
            show_tracks_list();
                printf("\n");
            printf("Enter Track ID: ");
            int track_nr = -1;
            read_int(&track_nr);
            if (track_nr == 0) {
                inst->code = OP_ERROR;
                return;
            }

            if (track_nr < 1 || track_nr > num_tracks) {
                printf("Invalid Track ID. Aborting operation.\n");
                inst->code = OP_ERROR;
                return;
            }
            inst->Track = &tracks[track_nr - 1];
            if(inst->Track->state == 'M') {
                printf("Track is under Maintenance. Cannot set as Reserved.\n");
                inst->code = OP_ERROR;
                return;
            }else if (inst->Track->state == 'R') {
                printf("Track is already Reserved.\n");
                inst->code = OP_ERROR;
                return;
            }else if (inst->Track->state == 'O') {
                printf("Track is Occupied. Cannot set as Reserved.\n");
                inst->code = OP_ERROR;
                return;
            }
            printf("Selected Track ID: %d\n", inst->Track->id);
                printf("\n");
            //assign a train
            printf("Select a Train to reserve the Track:\n");
            show_trains_list();
                printf("\n");
            printf("Enter Train ID: ");
            int train_nr = -1;
            read_int(&train_nr);
            if (train_nr == 0) {
                inst->code = OP_ERROR;
                return;
            }
            if (train_nr < 1 || train_nr > num_trains) {
                printf("Invalid Train ID. Aborting operation.\n");
                inst->code = OP_ERROR;
                return;
            }
            if (trains[train_nr - 1].Track != NULL) {
                printf("Train is already assigned to a Track.\n");
                inst->code = OP_ERROR;
                return;
            }
                printf("Selected Train ID: %d\n", train_nr);
                    printf("\n");
            inst->Train = &trains[train_nr - 1];
            inst->code = OP_SET_TRACK_LIGHT;
            inst->track_state = 'R';
            break;


        case 2: // Set Maintenance
            printf("Selecte a Track to set to Maintenance:\n");
            show_tracks_list();
            printf("Enter Track ID: ");
            track_nr = -1;
            read_int(&track_nr);
            if (track_nr < 1 || track_nr > num_tracks) {
                printf("Invalid Track ID. Aborting operation.\n");
                inst->code = OP_ERROR;
                return;
            }
            inst->Track = &tracks[track_nr - 1];
            if(inst->Track->state == 'R') {
                printf("Track is Reserved. Cannot set to Maintenance.\n");
                inst->code = OP_ERROR;
                return;
            } 
            printf("Selected Track ID: %d\n", inst->Track->id);
            printf("\n");
            inst->code = OP_SET_TRACK_LIGHT;
            inst->track_state = 'M';
            break;


        case 3: // Set Free
            printf("Selecte a Track to set as Free:\n");
            show_tracks_list();
            printf("Enter Track ID: ");
            track_nr = -1;
            read_int(&track_nr);
            if (track_nr < 1 || track_nr > num_tracks) {
                printf("Invalid Track ID. Aborting operation.\n");
                inst->code = OP_ERROR;
                return;
            }
            inst->Track = &tracks[track_nr - 1];
            if (inst->Track->state == 'F') {
                printf("Track is already Free.\n");
                inst->code = OP_ERROR;
                return;
            }
            printf("Selected Track ID: %d\n", inst->Track->id);
            printf("\n");
            inst->code = OP_SET_TRACK_LIGHT;
            inst->track_state = 'F';
            break;


        case 4: // Set Occupied
            printf("Selecte a Track to set as Occupied:\n");
            show_tracks_list();
            printf("Enter Track ID: ");
            track_nr = -1;
            read_int(&track_nr);
            if (track_nr < 1 || track_nr > num_tracks) {
                printf("Invalid Track ID. Aborting operation.\n");
                inst->code = OP_ERROR;
                return;
            }
            inst->Track = &tracks[track_nr - 1];
            if (inst->Track->Train != NULL) {
                printf("Track is already Occupied by a Train.\n");
                inst->code = OP_ERROR;
                return;
            }
            if(inst->Track->state == 'M') {
                printf("Track is under Maintenance. Cannot set as Occupied.\n");
                inst->code = OP_ERROR;
                return;
            }
            printf("Selected Track ID: %d\n", inst->Track->id);
                printf("\n");
            printf("Select a Train to occupy the Track:\n");
            show_trains_list();
                printf("\n");
            printf("Enter Train ID: ");
            train_nr = -1;
            read_int(&train_nr);
            if (train_nr < 1 || train_nr > num_trains) {
                printf("Invalid Train ID. Aborting operation.\n");
                inst->code = OP_ERROR;
                return;
            }
            inst->Train = &trains[train_nr - 1];
            if (inst->Train->Track != NULL) {
                printf("Train is already assigned to a Track.\n");
                inst->code = OP_ERROR;
                return;
            }
            printf("Selected Train ID: %d\n", inst->Train->id);
                printf("\n");

            inst->code = OP_SET_TRACK_LIGHT;
            inst->track_state = 'O';
            break;
        case 0:
            wait_for_instructions_from_ui(inst);
            break;
        default:
            printf("Invalid Option. Aborting operation.\n");
            inst->code = OP_ERROR;
            break;
    }
}



// USAC12: Export Logs
void ui_get_export_logs_instruction(Instruction * inst) {
    inst->code = OP_EXPORT_LOGS; 

    printf("\n>>> Export Logs <<<\n");
    printf("Enter target username (case sensitive): ");
    read_str(inst->username, MAX_USERNAME);
        printf("\n");
    printf("Logs will be exported for user: %s\n", inst->username);


}

// --- MAIN UI FUNCTION ---

void wait_for_instructions_from_ui(Instruction * inst) {

    int option = -1;

    // Show menu and wait for option
    show_main_menu();
    
    if (read_int(&option)) {
        switch (option) {
            case 1: // USAC14
                ui_manage_train_ops_instruction(inst);
                break;
            case 2: // USAC16
                ui_manage_track_ops_instruction(inst);
                break;
            case 3: // USAC12
                ui_get_export_logs_instruction(inst);
                break;
            case 4: // Logout
                inst->code = OP_LOGOUT;
                break;
            case 0:
                inst->code = OP_EXIT;
                break;
            default:
                printf("Invalid Option. Try again.\n");
        }
    } else {
        printf("Invalid Input. Please enter a number.\n");
    }

}