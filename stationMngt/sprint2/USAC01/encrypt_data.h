#ifndef ENCRYPT_DATA_H
#define ENCRYPT_DATA_H

/**
 * Encrypts a string using the Caesar Cipher.
 *
 * @param in   Pointer to the input string (must contain only uppercase A–Z).
 * @param key  Integer key in the range [1, 26] used for shifting.
 * @param out  Pointer to the output buffer where the encrypted string will be stored.
 *             Must be large enough to hold the result and null terminator.
 * @return     1 if encryption is successful, 0 if input is invalid (e.g., contains non-uppercase letters).
 */

int encrypt_data(char* in, int key, char* out);

#endif