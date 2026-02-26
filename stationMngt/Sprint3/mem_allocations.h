#ifndef MEM_ALLOCATIONS_H
#define MEM_ALLOCATIONS_H

#include <stddef.h> 

/**
 * Allocates memory for an array of n elements of a specific size.
 * Uses calloc to initialize memory to zero.
 */
void* create_dynamic_array(size_t number_of_elements, size_t size_of_element);

/**
 * Resizes an existing memory block.
 * Safely handles realloc failures to avoid memory leaks.
 */
void* resize_dynamic_array(void* ptr, size_t new_total_elements, size_t size_of_element);

#endif