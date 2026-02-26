#include <stdio.h>
#include <string.h>

extern int decrypt_data(char* in, int key, char* out);

void run_test(const char* label, char* input, int key, char* expected) {
    char output[100] = {0};
    int result = decrypt_data(input, key, output);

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
    // Decrypt
    run_test("Decrypt KHOORK", "KHOOR", 3, "HELLO");
    run_test("Decrypt KHOORKHOOR", "KHOORKHOOR", 3, "HELLOHELLO");

    // Key boundaries
    run_test("Key = 1", "BCD", 1, "ABC");
    run_test("Key = 26", "XYZ", 26, "XYZ");

    // Wrap-around
    run_test("Wrap-around A←Z", "ABC", 3, "XYZ");

    return 0;
}
