#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h> 
#include <time.h>   

#include "structs.h"
#include "central_data.h" 
#include "ui.h" 
#include "manager.h"
#include "update_board.h"
#include "manage_railway.h"
#include "asm.h"
#include "send_cmd_to_lightsigns.h"
#include "export_user_logs.h"

// TODO: change these includes as per your project structure
#include "usac13.h"
#include "usac11.h"

// --- Function Prototypes ---
User* login();
void process_instruction(Instruction *inst, BoardData *b_out, LightCmd *l_out);
void record(User * user, Instruction * inst);
void bootstrap_track_states();

// --- Main Loop ---
void main_loop(){

    User * current_user;

    Instruction *inst = (Instruction *) malloc(sizeof(Instruction));
    BoardData *board_data = (BoardData *) malloc(sizeof(BoardData));
    LightCmd *light_cmd = (LightCmd *) malloc(sizeof(LightCmd));

    if (!inst || !board_data || !light_cmd) {
        printf("[FATAL ERROR] Memory allocation failed. Exiting.\n");
        free(inst);
        free(board_data);
        free(light_cmd);
        exit(1);
    }

    // 4. Main Cycle
    while(1) {
        //clear data structures
        memset(inst, 0, sizeof(Instruction));
        memset(board_data, 0, sizeof(BoardData));
        memset(light_cmd, 0, sizeof(LightCmd));



        current_user = login();

        if (current_user == NULL) {
            printf("Login failed. Exiting system.\n");
            free(inst);
            free(board_data);
            free(light_cmd);
            inst = NULL;
            board_data = NULL;
            light_cmd = NULL;
            return;
        }

        printf("\n[SYSTEM] System Running. Welcome %s.\n", current_user->name);

        int active_session = 1;

        while (active_session){

            update_sensors_data();

            wait_for_instructions_from_ui(inst);

            if(inst->code == OP_ERROR) {
                printf("[ERROR] Invalid instruction received. Please try again.\n");
                continue;
            }

            if(inst->code == OP_LOGOUT) {
                printf("[SYSTEM] User %s logged out.\n", current_user->username);
                active_session = 0;
                continue; // Exit to login screen
            }

            if (inst->code == OP_EXIT) {
                printf("[SYSTEM] Shutting down...\n");
                active_session = -1;
                break;
            }

            // Process instruction (
            process_instruction(inst, board_data, light_cmd);

            record(current_user, inst);

            sleep(1);
            
            //clear data_msd for next iteration
            board_data->msg[0] = '\0';
            light_cmd->cmd_str[0] = '\0';
        
        }

        
        if (active_session == -1) {
            break; // Exit main loop and terminate program
        }


    }
    // Free allocated memory
    current_user = NULL;

    free(inst);
    free(board_data);
    free(light_cmd);


    inst = NULL;
    board_data = NULL;
    light_cmd = NULL;

    
}

// --- Main Entry Point ---
int main(void) {
    //clear the console
    system("clear");

    printf("Starting Railway Station Manager...\n");
    
    init_central_data();
    //init_test_data();

    //load data from files (users, tracks, trains)
    load_data_files();
    bootstrap_track_states();
    main_loop();

    // Cleanup (via Central Data module)
    cleanup_central_data();
    printf("Exiting Railway Station Manager. Goodbye!\n");
    return 0;
}

// --- Function Definitions ---

User* login() {
    char input_user[MAX_USERNAME];
    char input_pass[MAX_PASS];
    char encrypted_pass[MAX_PASS];

    if (users_db == NULL || num_users == 0) {
        printf("Error: User database not initialized.\n");
        return NULL;
    }

    int max_attempts = 3;
    
    


    printf("\n--- LOGIN REQUIRED ---\n");
    printf("(Type 'exit' as username to quit application)\n");

    for (int attempt = 0; attempt < max_attempts; attempt++) {
        printf("\nAttempt %d/%d\n", attempt + 1, max_attempts);
        
        
        handle_login_screen(input_user, input_pass);

        // CHECK FOR EXIT COMMAND
        if (strcmp(input_user, "exit") == 0) {
            printf("Exiting application...\n");
            exit(0); // Terminate program immediately
        }

        // Find user
        User *found_user = NULL;
        for (int i = 0; i < num_users; i++) {
            if (strcmp(users_db[i].username, input_user) == 0) {
                found_user = &users_db[i];
                break;
            }
        }

        if (found_user) {
            // Encrypt input password to compare
            
            memset(encrypted_pass, 0, MAX_PASS);
            if(encrypt_data(input_pass, found_user->caesar_key, encrypted_pass) == 1){
                if (strcmp(encrypted_pass, found_user->password) == 0) {
                system("clear");
                printf("Login successful!\n");
                return found_user;
                }
            }

        
        }

        //clear console
        system("clear");

        printf("User or password incorrect. Please try again.\n");
        

    }
    
    printf("Maximum login attempts exceeded. Access denied.\n");
    return NULL;
}


// --- Dispatcher Implementation ---

void process_instruction(Instruction *inst, BoardData *b_out, LightCmd *l_out) {
    if (!inst || !b_out || !l_out) {
        printf("[ERROR] Invalid instruction parameters.\n");
        return;
    }

    int update_board = 0;

    switch (inst->code) {
        case OP_SET_TRACK_LIGHT:
        case OP_ARRIVE_TRAIN:
        case OP_DEPART_TRAIN:
            handle_railway(inst, b_out, l_out);
            send_cmd_to_lightsigns(l_out);
            update_board = 1;
            break;
        case OP_EXPORT_LOGS:
            export_user_logs(inst->username);
            break;
        default:
            printf("[ERROR] Unknown operation code: %d\n", inst->code);
            break;
    }

    if (update_board) {
        handle_update_board(inst, b_out);
    }
}

// --- Logging ---

void record(User * user, Instruction * inst) {
    if (system_logs == NULL) {
        // Initialize logs if not present (Safety check)
        system_logs = (Log*) create_dynamic_array(10, sizeof(Log));
        max_logs_capacity = 10;
    }

    // Resize logs if necessary
    if (num_logs >= max_logs_capacity) {
        int new_capacity = max_logs_capacity + 10;
        Log * resized_logs = (Log *) resize_dynamic_array(system_logs, new_capacity, sizeof(Log));
        
        if (resized_logs != NULL) {
            system_logs = resized_logs;
            max_logs_capacity = new_capacity;
        } else {
            printf("[ERROR] Failed to resize logs array. Log not recorded.\n");
            return;
        }
    }

    // Create log entry
    Log *new_log = &system_logs[num_logs];
    new_log->id = num_logs + 1;
    
    if (user) strncpy(new_log->username, user->username, MAX_USERNAME);
    else strcpy(new_log->username, "UNKNOWN");
    
    switch (inst->code) {
        case OP_ERROR:
            snprintf(new_log->action, 100, "Attempted invalid operation.");
            break;
        case EMERGENCY_STOP:
            snprintf(new_log->action, 100, "Emergency stop triggered for Train %d on Track %d.", 
                     (inst->Train) ? inst->Train->id : -1, 
                     (inst->Track) ? inst->Track->id : -1);
            break;
        case OP_ARRIVE_TRAIN:
            Track *track = inst->Track;
            Train *train = inst->Train;

            snprintf(new_log->action, 100, "Assigned Track %d to arriving Train %d.", 
                     (track) ? track->id : -1, 
                     (train) ? train->id : -1);
            break;
        case OP_DEPART_TRAIN:
            Track *d_track = inst->Track;
            Train *d_train = inst->Train;
            snprintf(new_log->action, 100, "Order Train %d departed from Track %d.", 
                     (d_train) ? d_train->id : -1, 
                     (d_track) ? d_track->id : -1);
            break;
        case OP_SET_TRACK_LIGHT:
            Track *s_track = inst->Track;
            Train *s_train = inst->Train;
            if (s_track && s_train) {
                if (inst->track_state == 'O') {
                    snprintf(new_log->action, 100, "Set track %d to Occupied by train %d.", 
                             s_track->id, s_train->id);
                } else if (inst->track_state == 'F') {
                    snprintf(new_log->action, 100, "Set track %d to Free from train %d.", 
                             s_track->id, s_train->id);
                } else {
                    snprintf(new_log->action, 100, "Set track %d to state '%c'.", 
                             s_track->id, inst->track_state);
                }
            } else {
                snprintf(new_log->action, 100, "Set track light with incomplete data.");
            }
            break;
        case OP_EXPORT_LOGS:
            snprintf(new_log->action, 100, "Exported logs by user %s.", 
                     inst->username);
            break;
        default:
            snprintf(new_log->action, 100, "Performed unknown operation code %d.", 
                     inst->code);
            break;
    }

    // Timestamp
    time_t now = time(NULL);
    struct tm *t = localtime(&now);
    sprintf(new_log->timestamp, "%04d-%03d-%02d %02d:%02d", 
            t->tm_year + 1900, t->tm_mon + 1, t->tm_mday, t->tm_hour, t->tm_min);

    num_logs++;
    printf("[LOG] User: %s | Action: %s\n", new_log->username, new_log->action);
}

void bootstrap_track_states() {
    if (tracks == NULL || num_tracks == 0) {
        printf("[ERROR] No tracks available to bootstrap states.\n");
        return;
    }

    LightCmd light_cmd;
    int track_number;
    char track_state;

    for (int i = 0; i < num_tracks; i++) {
        Track *t = &tracks[i];
        track_number = t->id;
        light_cmd.number = track_number;

        track_state = t->state;

        switch (track_state) {
            case 'F':
                sprintf(light_cmd.cmd_str, "GE");
                break;
            case 'O':
                sprintf(light_cmd.cmd_str, "RE");
                break;
            case 'M':
                sprintf(light_cmd.cmd_str, "RB");
                break;
            case 'R':
                sprintf(light_cmd.cmd_str, "YE");
                break;
            default:
                printf("[ERROR] Invalid state '%c' for Track %d during bootstrap.\n", track_state, track_number);
                continue;
        }

        send_cmd_to_lightsigns(&light_cmd);

    }

    printf("[SYSTEM] Track states bootstrapped based on current assignments.\n");
}

