#ifndef USAC13_H
#define USAC13_H

/**
 * USAC13: Update Sensor State.
 * 1. Parses the raw string from sensors (using ASM extract_data).
 * 2. Enqueues values into circular buffers (using ASM enqueue_value).
 * 3. Calculates the moving median (using ASM median).
 * 4. Updates the global 'last_sensor_readings'.
 * * @param raw_data The string received from the sensors (ex: "TEMP&...").
 */

void update_sensors_data();

#endif