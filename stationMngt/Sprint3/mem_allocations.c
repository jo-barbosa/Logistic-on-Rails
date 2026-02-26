#include <stdio.h>
#include <stdlib.h>
#include "mem_allocations.h"

/*
 * Creates a dynamic array and initializes it to zero.
 */
void* create_dynamic_array(size_t number_of_elements, size_t size_of_element) {
    // calloc allocates memory and initializes all bits to zero
    void* ptr = calloc(number_of_elements, size_of_element);

    if (ptr == NULL) {
        printf("Error: Memory allocation failed (calloc).\n");
        return NULL;
    }

    return ptr;
}

/*
 * Resizes a dynamic array safely.
 */
void* resize_dynamic_array(void* ptr, size_t new_total_elements, size_t size_of_element) {
    // We calculate the total new size in bytes
    size_t total_size = new_total_elements * size_of_element;

    // Use a temporary pointer to protect the original data if realloc fails
    void* ptr_tmp = realloc(ptr, total_size);

    if (ptr_tmp == NULL) {
        printf("Error: Memory reallocation failed (realloc).\n");
        // We return NULL to indicate failure, but the original 'ptr' 
        // remains valid in the main program (it was not freed).
        return NULL;
    }

    // If successful, return the new pointer (which might be at a different address)
    return ptr_tmp;
}