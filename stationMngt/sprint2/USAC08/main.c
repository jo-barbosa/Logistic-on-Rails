#include <stdio.h>
#include "sort_array.h"


void print_array(const int *vec, int length) {
    for (int i = 0; i < length; i++) {
        printf("%d ", vec[i]);
    }
    printf("\n");
}

int main(void) {
    int ret;

    int v1[] = {5, 2, 9, 1, 7};
    int n1 = 5;

    printf("=== Test 1: Ascending ===\n");
    printf("Original:  ");
    print_array(v1, n1);

    ret = sort_array(v1, n1, 1);   // order = 1 → ascending
    printf("Return value: %d\n", ret);
    printf("Sorted:    ");
    print_array(v1, n1);
    printf("\n");

    int v2[] = {3, -1, 10, 0, 4, 4};
    int n2 = 6;

    printf("=== Test 2: Descending ===\n");
    printf("Original:  ");
    print_array(v2, n2);

    ret = sort_array(v2, n2, 0);   // order = 0 → descending
    printf("Return value: %d\n", ret);
    printf("Sorted:    ");
    print_array(v2, n2);
    printf("\n");

    printf("=== Test 3: Invalid length (0) ===\n");
    ret = sort_array(v1, 0, 1);
    printf("Return value (should be 0): %d\n", ret);

    return 0;
}