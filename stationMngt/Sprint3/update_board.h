#ifndef UPDATE_BOARD_H
#define UPDATE_BOARD_H
#include "structs.h"
/**
 * USAC15: Update Board Display.
 * As a User, I want to send data to the Board component.
 * * This handler generates a system status report (Sensors + Tracks)
 * and formats it for the Board output.
 * * It is triggered explicitly by the user (Refresh) or implicitly 
 * after other operations.
 * * @param inst The instruction 
 * @param b_out Pointer to BoardData to store the formatted status.
 */
void handle_update_board(Instruction *inst, BoardData *b_out);

#endif