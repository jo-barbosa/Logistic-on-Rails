#ifndef USAC11_H
#define USAC11_H

/**
 * USAC11: Initial setup of data structures using a text file.
 * * This function is responsible for:
 * 1. Opening the configuration file.
 * 2. Reading counts for Users, Tracks, Trains.
 * 3. Allocating memory using 'mem_allocations.h'.
 * 4. Populating the global structures in 'central_data.h'.
 */
void load_data_files();

#endif