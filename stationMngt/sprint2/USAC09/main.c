#include <stdio.h>
#include "median.h"
#include "sort_array.h"


void print_array(const char *label, int *v, int n) {
    printf("%s [", label);
    for (int i = 0; i < n; i++) {
        printf("%d", v[i]);
        if (i < n - 1) printf(", ");
    }
    printf("]\n");
}

int main(void) {
    /* ---------- Test sort_array directly ---------- */

    int arr_sort1[] = {5, 1, 9, 3, 7};
    int arr_sort2[] = {5, 1, 9, 3, 7};
    int len_sort = 5;

    printf("=== Testing sort_array ===\n");

    print_array("Original (asc)   :", arr_sort1, len_sort);
    int ret = sort_array(arr_sort1, len_sort, 1); // ascending
    printf("sort_array asc ret = %d\n", ret);
    print_array("Sorted (asc)     :", arr_sort1, len_sort);

    print_array("Original (desc)  :", arr_sort2, len_sort);
    ret = sort_array(arr_sort2, len_sort, 0);     // descending
    printf("sort_array desc ret = %d\n", ret);
    print_array("Sorted (desc)    :", arr_sort2, len_sort);

    printf("\n=== Testing median ===\n");

    /* ---------- Test 1: odd length ---------- */
    int arr_odd[] = {5, 1, 9, 3, 7};  // sorted: 1,3,5,7,9 → median = 5
    int me1 = 0;
    int expected1 = 5;

    ret = median(arr_odd, 5, &me1);
    printf("Test 1 (odd length): expected median %d, got %d (ret = %d)\n",
           expected1, me1, ret);

    /* ---------- Test 2: even length ---------- */
    int arr_even[] = {10, 2, 8, 4};   // sorted: 2,4,8,10 → median = (4+8)/2 = 6
    int me2 = 0;
    int expected2 = 6;

    ret = median(arr_even, 4, &me2);
    printf("Test 2 (even length): expected median %d, got %d (ret = %d)\n",
           expected2, me2, ret);

    /* ---------- Test 3: empty array (NULL ptr, length 0) ---------- */
    int *arr_empty = NULL;
    int me3 = 0;

    ret = median(arr_empty, 0, &me3);
    printf("Test 3 (empty array): expected ret 0, got ret = %d, me = %d\n",
           ret, me3);

    /* ---------- Test 4: valid array but passing length = 0 ---------- */
    int arr_len0[] = {42, 100, 7};
    int me4 = 0;

    ret = median(arr_len0, 0, &me4);
    printf("Test 4 (len = 0 on valid array): expected ret 0, got ret = %d, me = %d\n",
           ret, me4);

    return 0;
}