#ifndef MOVE_N_TO_ARRAY_H
#define MOVE_N_TO_ARRAY_H

/**
 * Moves the oldest n elements from a circular buffer into a linear array.
 *
 * @param buffer Pointer to the circular buffer (array of integers).
 * @param length Total size of the buffer.
 * @param nelem Pointer to the number of elements currently in the buffer.
 * @param tail Pointer to the index of the oldest element in the buffer.
 * @param head Pointer to the index where the next element will be inserted (not modified by this function).
 * @param n Number of elements to move.
 * @param array Pointer to the destination array where the elements will be copied.
 * @return 1 if the operation succeeds, 0 if there are not enough elements to move.
 */
int move_n_to_array(int* buffer, int length, int* nelem, int* tail, int* head, int n, int* array);

#endif