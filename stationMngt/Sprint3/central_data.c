#include <stdio.h>
#include <stdlib.h>
#include "central_data.h"
#include "asm.h"

// --- Variable Definitions ---

User *users_db = NULL;
Track *tracks = NULL;
Train *trains = NULL;
Log *system_logs = NULL;

int num_users = 0;
int num_tracks = 0;
int num_trains = 0;
int num_logs = 0;
int max_logs_capacity = 0;

CircularBuffer temp_buffer;
CircularBuffer hum_buffer;
SensorData last_sensor_readings;

char * frame = NULL;


// --- Function Implementations ---

void init_central_data() {
    int capacity = DEFAULT_BUFFER_SIZE;

     temp_buffer.data = (int*) calloc(capacity, sizeof(int));
    if (temp_buffer.data == NULL) {
        printf("[DATA ERROR] Failed to init Temp Buffer data.\n");
        return;
    }

    temp_buffer.nelem = (int*)calloc(1, sizeof(int));
    if (temp_buffer.nelem == NULL) {
        printf("[DATA ERROR] Failed to init Temp Buffer nelem.\n");
        free(temp_buffer.data);
        return;
    }

    temp_buffer.head = (int*)calloc(1, sizeof(int));  // Allocate for index
    if (temp_buffer.head == NULL) {
        printf("[DATA ERROR] Failed to init Temp Buffer head.\n");
        free(temp_buffer.data);
        free(temp_buffer.nelem);
        return;
    }

    temp_buffer.tail = (int*)calloc(1, sizeof(int));  // Allocate for index
    if (temp_buffer.tail == NULL) {
        printf("[DATA ERROR] Failed to init Temp Buffer tail.\n");
        free(temp_buffer.data);
        free(temp_buffer.nelem);
        free(temp_buffer.head);
        return;
    }

    temp_buffer.length = capacity;
    *temp_buffer.nelem = 0;
    *temp_buffer.head = 0;  // Initialize index to 0
    *temp_buffer.tail = 0;  // Initialize index to 0


    // --- Hum Buffer ---
    hum_buffer.data = (int*) calloc(capacity, sizeof(int));
    if (hum_buffer.data == NULL) {
        printf("[DATA ERROR] Failed to init Hum Buffer data.\n");
        // Free previously allocated temp buffer
        free(temp_buffer.data);
        free(temp_buffer.nelem);
        free(temp_buffer.head);
        free(temp_buffer.tail);
        return;
    }
    hum_buffer.nelem = (int*)calloc(1, sizeof(int));
    if (hum_buffer.nelem == NULL) {
        printf("[DATA ERROR] Failed to init Hum Buffer nelem.\n");
        // Free previously allocated buffers
        free(temp_buffer.data);
        free(temp_buffer.nelem);
        free(temp_buffer.head);
        free(temp_buffer.tail);
        free(hum_buffer.data);
        return;
    }
    hum_buffer.head = (int*)calloc(1, sizeof(int));  // Allocate for index
    if (hum_buffer.head == NULL) {
        printf("[DATA ERROR] Failed to init Hum Buffer head.\n");
        // Free previously allocated buffers
        free(temp_buffer.data);
        free(temp_buffer.nelem);
        free(temp_buffer.head);
        free(temp_buffer.tail);
        free(hum_buffer.data);
        free(hum_buffer.nelem);
        return;
    }
    hum_buffer.tail = (int*)calloc(1, sizeof(int));  // Allocate for index
    if (hum_buffer.tail == NULL) {
        printf("[DATA ERROR] Failed to init Hum Buffer tail.\n");
        // Free previously allocated buffers
        free(temp_buffer.data);
        free(temp_buffer.nelem);
        free(temp_buffer.head);
        free(temp_buffer.tail);
        free(hum_buffer.data);
        free(hum_buffer.nelem);
        free(hum_buffer.head);
        return;
    }
    hum_buffer.length = capacity;
    *hum_buffer.nelem = 0;
    *hum_buffer.head = 0;  // Initialize index to 0
    *hum_buffer.tail = 0;  // Initialize index to 0

    frame = (char*) calloc(SENSOR_FRAME_MAX, sizeof(char));
    if (frame == NULL) {
        printf("[DATA ERROR] Failed to init sensor frame buffer.\n");
        // Free previously allocated buffers
        free(temp_buffer.data);
        free(temp_buffer.nelem);
        free(temp_buffer.head);
        free(temp_buffer.tail);
        free(hum_buffer.data);
        free(hum_buffer.nelem);
        free(hum_buffer.head);
        free(hum_buffer.tail);
        return;
    }

    printf("[DATA] Central data initialized.\n");
}

void cleanup_central_data() {
    // Free all global structures
    if (users_db) { free(users_db); users_db = NULL; }
    if (tracks) { free(tracks); tracks = NULL; }
    if (trains) { free(trains); trains = NULL; }
    if (system_logs) { free(system_logs); system_logs = NULL; }
    if (temp_buffer.nelem) { free(temp_buffer.nelem); temp_buffer.nelem = NULL; }
    if (hum_buffer.nelem) { free(hum_buffer.nelem); hum_buffer.nelem = NULL; }
    if (temp_buffer.data) { free(temp_buffer.data); temp_buffer.data = NULL; }
    if (hum_buffer.data) { free(hum_buffer.data); hum_buffer.data = NULL; }
    if (temp_buffer.head) { free(temp_buffer.head); temp_buffer.head = NULL; }
    if (hum_buffer.head) { free(hum_buffer.head); hum_buffer.head = NULL; }
    if (temp_buffer.tail) { free(temp_buffer.tail); temp_buffer.tail = NULL; }
    if (hum_buffer.tail) { free(hum_buffer.tail); hum_buffer.tail = NULL; }


    printf("[DATA] System memory cleaned.\n");
}

void init_test_data() {
    // Initialize some test users
    num_users = 2;
    users_db = (User*) create_dynamic_array(num_users, sizeof(User));
    if (users_db != NULL) {
        // User 1
        users_db[0].caesar_key = 3;
        snprintf(users_db[0].name, MAX_NAME, "Alice Smith");
        snprintf(users_db[0].username, MAX_USERNAME, "alice");
        char password_plain[] = "ALICE";
        char encrypted_pass[MAX_PASS];
        encrypt_data(password_plain, 3, encrypted_pass);
        snprintf(users_db[0].password, MAX_PASS, "%s", encrypted_pass);

        // User 2
        users_db[1].caesar_key = 5;
        snprintf(users_db[1].name, MAX_NAME, "Admin Bob");
        snprintf(users_db[1].username, MAX_USERNAME, "bob");
        char password_plain2[] = "BOB";
        encrypt_data(password_plain2, 5, encrypted_pass);
        snprintf(users_db[1].password, MAX_PASS, "%s", encrypted_pass);
        
    } else {
        printf("[DATA ERROR] Failed to initialize test users.\n");
    }

    // Initialize some test tracks
    num_tracks = 3;
    tracks = (Track*) create_dynamic_array(num_tracks, sizeof(Track));
    if (tracks != NULL) {
        for (int i = 0; i < num_tracks; i++) {
            tracks[i].id = i + 1;
            tracks[i].Train = NULL;
            tracks[i].state = 'F'; // Free
        }
    } else {
        printf("[DATA ERROR] Failed to initialize test tracks.\n");
    }

    // Initialize some test trains
    num_trains = 2;
    trains = (Train*) create_dynamic_array(num_trains, sizeof(Train));
    if (trains != NULL) {
        for (int i = 0; i < num_trains; i++) {
            trains[i].id = i + 1;
            trains[i].state = 1; // Moving
            trains[i].Track = NULL;
        }
    } else {
        printf("[DATA ERROR] Failed to initialize test trains.\n");
    }

    printf("[DATA] Test data initialized.\n");
}