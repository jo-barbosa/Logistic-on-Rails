#ifndef DECRYPT_DATA_H
#define DECRYPT_DATA_H

/**
 * Decrypts a string using the Caesar Cipher.
 *
 * @param in   Pointer to the input string (must contain only uppercase A–Z).
 * @param key  Integer key in the range [1, 26] used for shifting.
 * @param out  Pointer to the output buffer where the decrypted string will be stored.
 *             Must be large enough to hold the result and null terminator.
 * @return     1 if decryption is successful, 0 if input is invalid (e.g., contains non-uppercase letters).
 */

int decrypt_data(char* in, int key, char* out);

#endif