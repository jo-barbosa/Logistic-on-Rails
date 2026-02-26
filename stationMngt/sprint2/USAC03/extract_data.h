#ifndef EXTRACT_DATA_H
#define EXTRACT_DATA_H

/**
 * Extracts the unit and value associated with a given token from a formatted string.
 *
 * @param str The input string containing tokenized data.
 * @param token The token to search for (e.g., "TEMP").
 * @param unit A character array to store the extracted unit string.
 * @param value A pointer to an integer to store the extracted value.
 * @return 1 if the token is found and data extracted, 0 otherwise.
 */
int extract_data(char* str, char* token, char* unit, int* value);

#endif
