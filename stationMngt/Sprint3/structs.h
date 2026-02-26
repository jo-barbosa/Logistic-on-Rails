#ifndef STRUCTS_H
#define STRUCTS_H

// Constants
#define MAX_NAME 100
#define MAX_USERNAME 50
#define MAX_PASS 50
#define DEFAULT_BUFFER_SIZE 10
#define MAX_TRACKS 100
#define SENSOR_FRAME_MAX 256

// 1. User

typedef struct {
    int caesar_key;              // Offset 0
    char name[MAX_NAME];         // Offset 4
    char username[MAX_USERNAME]; // Offset 104
    char password[MAX_PASS];     // Offset 154
} User;

// Forward declarations to allow mutual references without reordering headers
typedef struct Track Track;
typedef struct Train Train;

// 2. Train (Aligned to 12 bytes)
struct Train {
    int id;              // Offset 0
    int state;           // Offset 4 (Ex: 0=Stopped, 1=Moving)
    Track *Track;        // Offset 8 (Pointer to assigned Track)
};

//  Track
struct Track {
    int id;              // Offset 0
    Train *Train;        // Pointer to the Train currently on the track
    char state;          // Offset 8 ('F'=Free, 'O'=Occupied, 'M'=Maintenance, 'R'=Reserved)
    char padding[3];     // Offset 9
};

//  Log
typedef struct {
    int id;
    char username[MAX_USERNAME]; // user who performed the action
    char action[100];            // Description 
    char timestamp[60];          // Ex: "2025-11-30 14:00"
} Log;

//  CircularBuffer
typedef struct {
    int *data;      
    int length;     
    int *nelem;      
    int *head;      
    int *tail;      
} CircularBuffer;

//  SensorData 
typedef struct {
    int temp_val;
    char temp_unit[20];
    int hum_val;
    char hum_unit[20];
} SensorData;

//  BoardData - data to update the board
typedef struct {
    char msg[100];
} BoardData;

//  LightCmd 
typedef struct {
    int number;
    char cmd_str[4]; // Ex: "RE,01" ( RE, YE, RB, GE)
} LightCmd;


typedef enum {
    OP_EXIT = 0,
    OP_ERROR,
    EMERGENCY_STOP,
    OP_LOGOUT,
    OP_EXPORT_LOGS,      // USAC12
    OP_ARRIVE_TRAIN,    
    OP_DEPART_TRAIN,
    OP_SET_TRACK_LIGHT     
} OpCode;

// Struct to represent an instruction between UI and Manager
typedef struct {
    OpCode code;         // Operation Code
    Track * Track;           
    Train * Train;
    char username[MAX_USERNAME]; // For EXPORT_LOGS            
    char track_state;   // For SET_TRACK_LIGHT          
} Instruction;

#endif