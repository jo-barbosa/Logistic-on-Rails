#include <stdio.h>
#include <string.h>
#include <time.h>
#include <stdlib.h> 
#include "structs.h"
#include "central_data.h"

#define MAX_FILENAME_LEN 100

/**
 * =====================================================================================
 * USAC12: As an Administrator, I want to create a text file (.txt file) with a sequence
 * of actions performed by a specific user.
 * @param username The user's username specified for log export.
 * @return 1 if sucess, 0 if fail
 * ====================================================================================
 */
int export_user_logs(char *username) {
     if (system_logs == NULL || num_logs == 0) {
        printf("[LOG EXPORT ERROR] User Log is empty. Nothing to export.\n");
        return 0;
    }

    if (username == NULL || strlen(username) == 0) {
        fprintf(stderr, "[LOG EXPORT ERROR] Username cannot be NULL or empty.\n");
        return 0;
    }

    // 1. Create file name (ex: log_username.txt)
    char filename[MAX_FILENAME_LEN];

    // Calculate required lenght for "LOG_" + username + ".txt" + '\0'
    // 5 + strlen(username) + 4 + 1
    // if username is too long, return error
    if (5 + strlen(username) + 4 > MAX_FILENAME_LEN) {
        fprintf(stderr, "[LOG EXPORT ERROR] Username is too long for filename.\n");
        return 0;
    }

    // Creates final string for file name
    snprintf(filename, MAX_FILENAME_LEN, "LOG_%s.txt", username);

    // 2. Open file for writing
    FILE *fp = fopen(filename, "w");
    
    if (fp == NULL) {
        fprintf(stderr, "[LOG EXPORT ERROR] Failed to create or open file: %s\n", filename);
        return 0;
    }

    // Writes header
    fprintf(fp, "================================================================================\n");
    fprintf(fp, "AUDIT LOG EXPORT\n");
    fprintf(fp, "USER: %s\n", username); // O username no cabeçalho
    fprintf(fp, "ID\t| Timestamp\t\t| Action\n");
    fprintf(fp, "--------------------------------------------------------------------------------\n");


    int records_written = 0;
    
    // Pointer to the beggining of the array of logs
    Log *current_log = system_logs;
    
    // Pointer to the address after the last log entry
    // calculated as: base address + (num_logs * sizeof(Log))
    Log *end_log = system_logs + num_logs;
    
    // 3. Iterate through logs and write those matching the username
    while (current_log < end_log) {
        
        // Filters by username
        if (strcmp(current_log->username, username) == 0) {
            
            // Format: ID | Timestamp | Action
            fprintf(fp, "%d\t| %s\t| %s\n", 
                    current_log->id, 
                    current_log->timestamp, 
                    current_log->action);
            
            records_written++;
        }
        
        // Advaces to the next Log
        current_log++; 
    }

    // Closes and reports
    fclose(fp);
    
    if (records_written > 0) {
        printf("[LOG EXPORT SUCCESS] %d records for user '%s' exported to %s.\n", 
               records_written, username, filename);
        return 1;
    } else {
        printf("[LOG EXPORT INFO] No actions found for user '%s'. File %s created but empty.\n", 
               username, filename);
        return 1;
    }
}

