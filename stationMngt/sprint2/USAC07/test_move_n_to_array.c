#include <stdio.h>
#include <string.h>

// Declaration of the assembly function
extern int move_n_to_array(int* buffer, int length, int* nelem, int* tail, int* head, int n, int* array);

void print_array(const char* label, int* arr, int size) {
    printf("%s: [", label);
    for (int i = 0; i < size; i++) {
        printf("%d", arr[i]);
        if (i < size - 1) printf(", ");
    }
    printf("]\n");
}

void test_success_case() {
    int buffer[5] = {10, 20, 30, 40, 50};
    int length = 5;
    int nelem = 5;
    int tail = 0;
    int head = 0;
    int n = 3;
    int array[5] = {0};

    printf("\n--- Success Case ---\n");
    int result = move_n_to_array(buffer, length, &nelem, &tail, &head, n, array);

    print_array("Moved array", array, n);
    printf("Result = %d\n", result);
    printf("nelem = %d, tail = %d\n", nelem, tail);

    if (result == 1 && array[0] == 10 && array[1] == 20 && array[2] == 30 && nelem == 2 && tail == 3) {
        printf("Success test passed!\n");
    } else {
        printf("Success test failed!\n");
    }
}

void test_failure_case() {
    int buffer[5] = {10, 20, 30, 40, 50};
    int length = 5;
    int nelem = 2;
    int tail = 0;
    int head = 0;
    int n = 3;
    int array[5] = {0};

    printf("\n--- Failure Case ---\n");
    int result = move_n_to_array(buffer, length, &nelem, &tail, &head, n, array);

    print_array("Moved array", array, n);
    printf("Result = %d\n", result);
    printf("nelem = %d, tail = %d\n", nelem, tail);

    if (result == 0 && nelem == 2 && tail == 0 && array[0] == 0) {
        printf("Failure test passed!\n");
    } else {
        printf("Failure test failed!\n");
    }
}

int main() {
    test_success_case();
    test_failure_case();
    return 0;
}