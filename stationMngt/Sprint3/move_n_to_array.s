.text
    .globl move_n_to_array

/*
     * int move_n_to_array(
     *     int* buffer,   // a0: ring buffer base address (int array)
     *     int  length,   // a1: logical capacity of ring buffer (number of ints, >0)
     *     int* nelem,    // a2: pointer to current number of elements stored (0..length)
     *     int* tail,     // a3: pointer to tail index (index of oldest element) [0..length-1]
     *     int* head,     // a4: pointer to head index (next insertion position) [0..length-1]
     *     int  n,        // a5: number of elements to remove/move (n >= 0)
     *     int* array     // a6: destination linear array with space for at least n ints
     * );
     *
     *
     * Semantics (USAC07):
     *   - If (*nelem < n): fail → return 0, leave buffer state unchanged.
     *   - Else: copy the oldest n elements from buffer into array[0..n-1]
     *           in FIFO order starting at index (*tail), wrapping around
     *           the circular buffer as needed.
     *           Then update:
     *               *tail  = (*tail + n) % length
     *               *nelem = (*nelem - n)
     *           Return 1.
     *
     * Notes:
     *   - Does NOT modify *head (producer index).
     *   - If n == 0, this is a no-op and returns 1 (tail, nelem unchanged).
     */

move_n_to_array:
    # ----------- Load & validate availability: (*nelem >= n ?) -----------
    lw    t0, 0(a2)            # t0 = *nelem
    blt   t0, a5, fail         # if *nelem < n -> fail (no side effects)

    # ----------- Load tail index -----------
    lw    t1, 0(a3)            # t1 = *tail

    # ----------- Initialize loop counter i = 0 -----------
    li    t2, 0

loop:
    beq   t2, a5, done         # if i == n -> all copied

    # ----------- Compute (tail + i) % length without remu -----------
    add   t3, t1, t2           # t3 = tail + i
    # Reduce t3 while t3 >= length: t3 -= length

mod_idx:
    blt   t3, a1, have_idx     # if t3 < length -> ok
    sub   t3, t3, a1           # t3 -= length
    j     mod_idx

have_idx:
    # t3 now in [0, length-1]

    # ----------- Load buffer[t3] -----------
    slli  t5, t3, 2            # t5 = t3 * 4
    add   t6, a0, t5           # t6 = &buffer[t3]
    lw    t4, 0(t6)            # t4 = buffer[t3]

    # ----------- Store into array[i] -----------
    slli  t5, t2, 2            # t5 = i * 4
    add   t6, a6, t5           # t6 = &array[i]
    sw    t4, 0(t6)            # array[i] = buffer[t3]

    # ----------- i++ and continue -----------
    addi  t2, t2, 1
    j     loop

done:
    # ----------- Update tail = (tail + n) % length without remu -----------
    add   t1, t1, a5           # t1 = tail + n
mod_tail:
    blt   t1, a1, have_tail    # if t1 < length -> ok
    sub   t1, t1, a1           # t1 -= length
    j     mod_tail

have_tail:
    sw    t1, 0(a3)            # *tail = t1

    # ----------- Update nelem = *nelem - n -----------
    lw    t0, 0(a2)            # t0 = *nelem
    sub   t0, t0, a5           # t0 = *nelem - n
    sw    t0, 0(a2)

    # ----------- Success -----------
    li    a0, 1
    ret

fail:
    li    a0, 0
    ret
