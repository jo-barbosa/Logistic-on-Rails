.section .text
.global enqueue_value

# int enqueue_value(int* buffer, int length, int* nelem, int* tail, int* head, int value)

enqueue_value:
    # Note: Leaf function, no stack frame needed as we use temporary registers (t0-t5)

    # 1. Load current state
    lw t0, 0(a2)            # t0 = *nelem (current number of elements)
    lw t1, 0(a4)            # t1 = *head (current head index)

    # 2. Check if it was full (Flag t2)
    slt t2, t0, a1          # t2 = 1 if (*nelem < length), 0 if full

    # 3. Insert Value (buffer[*head] = value)
    slli t3, t1, 2          # t3 = head * 4 (byte offset)
    add t3, a0, t3          # t3 = buffer + offset (address of buffer[head])
    sw a5, 0(t3)            # Store value at buffer[head]

    # 4. Advance Head
    addi t1, t1, 1          # head++
    bne t1, a1, save_head   # If head != length, skip wrap
    li t1, 0                # Else, wrap around: head = 0

save_head:
    sw t1, 0(a4)            # Update *head in memory

    # 5. Handle Full vs Not Full logic
    li t4, 1                # t4 = 1
    beq t2, t4, not_full    # If t2 == 1 (was not full), jump to not_full

    # Case A: Was Full - We overwrote data, so we must advance Tail too
    lw t5, 0(a3)            # Load *tail
    addi t5, t5, 1          # tail++
    bne t5, a1, save_tail   # If tail != length, skip wrap
    li t5, 0                # Else, wrap around: tail = 0

save_tail:
    sw t5, 0(a3)            # Update *tail in memory
    j end                   # Jump to end (nelem does not change if full)

    # Case B: Was Not Full - Increment nelem
not_full:
    addi t0, t0, 1          # nelem++
    sw t0, 0(a2)            # Update *nelem in memory

    # 6. Calculate Return Value
end:
    # Check if buffer is now full (nelem == length)
    sub t0, t0, a1          # t0 = nelem - length
    seqz a0, t0             # a0 = 1 if result is 0 (full), else 0
    ret                     # Return