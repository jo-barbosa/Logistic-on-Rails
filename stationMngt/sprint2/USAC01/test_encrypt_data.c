#include <stdio.h>
#include <string.h>

extern int encrypt_data(char* in, int key, char* out);

void run_test(const char* label, char* input, int key, char* expected) {
    char output[100] = {0};
    int result = encrypt_data(input, key, output);

    printf("\n[%s]\n", label);
    printf("Input: \"%s\", Key: %d\n", input ? input : "NULL", key);
    printf("Output: \"%s\", Result: %d\n", output, result);

    if ((expected && result == 1 && strcmp(output, expected) == 0) ||
        (!expected && result == 0 && strcmp(output, "") == 0)) {
        printf("Test passed!\n");
    } else {
        printf("Test failed!\n");
    }
}


int main() {
    // Valid path
    run_test("Valid encryption", "HELLO", 3, "KHOOR");
    run_test("Valid encryption", "HELLOHELLO", 3, "KHOORKHOOR");

    // Key boundaries
    run_test("Key = 1", "ABC", 1, "BCD");
    run_test("Key = 26", "XYZ", 26, "XYZ");

    // Wrap-around
    run_test("Wrap-around Z→A", "XYZ", 3, "ABC");

    // Empty string
    run_test("Empty string", "", 5, "");

    return 0;
}
