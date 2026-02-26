#ifndef CENTRAL_DATA_H
#define CENTRAL_DATA_H

#include "structs.h"
#include "mem_allocations.h"

// --- Shared Global Variables (Extern) ---

// Authenticated User
extern User *current_user;

// Dynamic Arrays (In-Memory Database)
extern User *users_db;
extern Track *tracks;
extern Train *trains;
extern Log *system_logs;

// Global Counters
extern int num_users;
extern int num_tracks;
extern int num_trains;
extern int num_logs;
extern int max_logs_capacity;

// Sensor Circular Buffers
extern CircularBuffer temp_buffer;
extern CircularBuffer hum_buffer;

extern SensorData last_sensor_readings;
extern LightCmd *current_light_cmd;
extern BoardData *current_board_data;
extern char * frame;

// --- State Management Functions ---

/**
 * Initializes basic data structures (e.g., circular buffers).
 * Must be called at the start of the program.
 */
void init_central_data();

/**
 * Frees all allocated memory in the system.
 * Must be called before exiting.
 */
void cleanup_central_data();
/**
 * Initializes test data for users, tracks, and trains.
 * Used for development and testing purposes.
 */
void init_test_data();

#endif