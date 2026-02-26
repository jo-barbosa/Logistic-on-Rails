.section .text
.global dequeue_value

# int dequeue_value(int* buffer, int length, int *nelem, int* tail, int* head, int *value)

dequeue_value:
    # Note: Leaf function, no stack frame needed.

    # 1. Check if empty
    lw t1, 0(a2)            # t1 = *nelem (current number of elements)
    beq t1, zero, is_empty  # If nelem == 0, buffer is empty, jump to error

    # 2. Retrieve the value
    lw t2, 0(a3)            # t2 = *tail (current tail index)
    
    slli t3, t2, 2          # t3 = tail * 4 (byte offset)
    add t3, a0, t3          # t3 = buffer + offset (address of buffer[tail])
    
    lw t4, 0(t3)            # t4 = buffer[tail] (Load value from buffer)
    sw t4, 0(a5)            # *value = t4 (Store value into the destination pointer)

    # 3. Update Tail
    addi t2, t2, 1          # tail++
    bne t2, a1, save_tail   # If tail != length, skip wrap
    li t2, 0                # Else, wrap around: tail = 0

save_tail:
    sw t2, 0(a3)            # Update *tail in memory

    # 4. Update Nelem and Success
    addi t1, t1, -1         # nelem-- (decrement element count)
    sw t1, 0(a2)            # Update *nelem in memory
    
    li a0, 1                # Return 1 (Success)
    j end                   # Jump to end

is_empty:
    li a0, 0                # Return 0 (Error/Empty)
    
end:
    ret                     # Return to caller