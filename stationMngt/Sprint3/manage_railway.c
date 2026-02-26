#include <stdio.h>
#include "manage_railway.h"
#include "central_data.h" 
#include "asm.h"
#include "structs.h"

//--- Function Declarations ---
void handle_train_arrival(Instruction *inst, BoardData *b_out, LightCmd *l_out);
void handle_train_departure(Instruction *inst, BoardData *b_out, LightCmd *l_out);
void handle_set_track_light(Instruction *inst, BoardData *b_out, LightCmd *l_out);

/**
 * Main handler for railway operations based on the provided instruction.
 * Delegates to specific handlers for arrival, departure, and track light setting.
 */

void handle_railway(Instruction *inst, BoardData *b_out, LightCmd *l_out) {

    switch (inst->code) {
        case OP_ARRIVE_TRAIN:
            handle_train_arrival(inst, b_out, l_out);
            break;
        case OP_DEPART_TRAIN: 
            handle_train_departure(inst, b_out, l_out);
            break;
        case OP_SET_TRACK_LIGHT: 
            handle_set_track_light(inst, b_out, l_out);
            break;
        default:
            break;
    }
}
/**
 * Handles the arrival of a train to a track.
 * Updates the track state and assigns the train if the track is free.
 * Otherwise, triggers an emergency stop.
 */

void handle_train_arrival(Instruction *inst, BoardData *b_out, LightCmd *l_out) {
    Track *t = inst->Track;
    Train *tr = inst->Train;

    if (t->state == 'F' && t->Train == NULL) {
        
        // update track state to Occupied and assign train
        update_track_state(t, tr, 'O');
        tr->Track = t;
        tr->state = 0; // Set train state to Stopped
        
        l_out->number = t->id;
        sprintf(l_out->cmd_str, "RE");
        sprintf(b_out->msg, "ARRIVAL | Train %d assigned to Track %d", tr->id, t->id);
    }else if( t->state == 'R' && t->Train == NULL && tr->Track == t) {
        
        // update track state to Occupied and assign train
        update_track_state(t, tr, 'O');
        tr->Track = t;
        tr->state = 0; // Set train state to Stopped
        
        l_out->number = t->id;
        sprintf(l_out->cmd_str, "RE");
        sprintf(b_out->msg, "ARRIVAL | Train %d assigned to the RESERVED Track %d", tr->id, t->id);
    }else {
        // Emergency Stop (Não muda estado, só avisa)
        l_out->number = t->id;
        sprintf(l_out->cmd_str, "RE");
        sprintf(b_out->msg, "EMERGENCY | Track %d BUSY! Train %d STOP!", t->id, tr->id);
        tr->state = 0; // Set train state to Stopped
        inst->code = EMERGENCY_STOP;
        tr->state = -1; // Set train state to Emergency Stop

    }
}

/**
 * Handles the departure of a train from a track.
 * Updates the track state and removes the train if it is currently assigned.
 * Otherwise, reports an error.
 */
void handle_train_departure(Instruction *inst, BoardData *b_out, LightCmd *l_out) {
    
    Train *tr = inst->Train;
    Track *t = tr->Track;

    if (t->Train == tr && t->state == 'O') {
        // Set track to Free and remove train
        update_track_state(t, NULL, 'F');
        tr->state = 1; // Set train state to Moving
        tr->Track = NULL;
        l_out->number = t->id;
        sprintf(l_out->cmd_str, "GE");
        sprintf(b_out->msg, "DEPART | Train %d leaving Track %d", tr->id, t->id);
    } else if (t->Train != tr) {
        sprintf(b_out->msg, "ERROR | Train %d not on Track %d", tr->id, t->id);
        inst->code = OP_ERROR;
    } else {
        if (t->state == 'M') {
            sprintf(b_out->msg, "ERROR | Track %d under Maintenance", t->id);
            inst->code = OP_ERROR;
        } else {
            sprintf(b_out->msg, "ERROR | Track %d not Occupied", t->id);
            inst->code = OP_ERROR;
        }
    }
}
/**
 * Handles setting the track light state.
 * Updates the track state based on the requested state (Maintenance, Free, Reserved).
 * Sends appropriate commands and messages.
 */

void handle_set_track_light(Instruction *inst, BoardData *b_out, LightCmd *l_out) {
    Track *t = inst->Track;

    switch (inst->track_state) {
        case 'M': // Set to Maintenance
            update_track_state(t, t->Train, 'M');
            l_out->number = t->id;
            sprintf(l_out->cmd_str, "RB");
            sprintf(b_out->msg, "MAINT | Track %d CLOSED", t->id);
            break;

        case 'F': // Set to Free
            if (t->Train != NULL) {
                Train *tr = t->Train;
                sprintf(b_out->msg, "ERROR | Cannot Free Track %d, Train %d still assigned", t->id, tr->id);
                inst->code = OP_ERROR;
                break;
            }
            update_track_state(t, NULL, 'F');
            l_out->number = t->id;
            sprintf(l_out->cmd_str, "GE");
            sprintf(b_out->msg, "TRACK | Track %d is now FREE", t->id);
            break;
        case 'R':
            if (t->Train != NULL) {
                Train *tr = t->Train;
                sprintf(b_out->msg, "ERROR | Cannot Reserve Track %d, Train %d still assigned", t->id, tr->id);
            } else {
                update_track_state(t, NULL, 'R');
                Train *tr = inst->Train;
                tr->Track = t;
                
                l_out->number = t->id;
                sprintf(l_out->cmd_str, "YE");
                sprintf(b_out->msg, "TRACK | Track %d RESERVED for Train %d", t->id, tr->id);
            }
            break;
        case 'O':
            if (t->Train != NULL) {
                Train *tr = t->Train;
                sprintf(b_out->msg, "ERROR | Cannot occupy Track %d, Train %d still assigned", t->id, tr->id);
            } else {
                Train *tr = inst->Train;
                update_track_state(t, tr, 'O');
                tr->Track = t;
                
                l_out->number = t->id;
                sprintf(l_out->cmd_str, "RE");
                sprintf(b_out->msg, "TRACK | Track %d OCCUPIED by Train %d", t->id, tr->id);
            }
            break; 
        default:
            sprintf(b_out->msg, "ERROR | Invalid state for Track %d", t->id);
            break;
    }
}