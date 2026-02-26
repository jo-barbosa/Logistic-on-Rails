#ifndef ASM_H
#define ASM_H

#include "structs.h"

// Sprint 2 - String Manipulation & Cryptography
// USAC01
int encrypt_data(char* in, int key, char *out);

// USAC02
int decrypt_data(char* in, int key, char *out);

// USAC03 - Sensor Data Extraction
int extract_data(char* str, char* token, char* unit, int* value);

// USAC04 - Command Formatting (Usada na UI/Manager)
int format_command(char* op, int n, char *cmd);

// Sprint 2 - Circular Buffers & Arrays (Sensores)
// USAC05
int enqueue_value(int* buffer, int length, int *nelem, int* tail, int *head, int value);

// USAC06
int dequeue_value(int* buffer, int length, int *nelem, int* tail, int *head, int *value);

// USAC07
int move_n_to_array(int* buffer, int length, int *nelem, int *tail, int *head, int n, int* array);

// USAC08
int sort_array(int* vec, int length, char order);

// USAC09
int median(int* vec, int length, int *me);

void update_track_state(Track *t, Train * train_ptr, char state);

void to_upper(char c);

#endif