.section .text
.global format_command

# int format_command(char* op, int n, char *cmd)

format_command:
    # PROLOGUE
    addi sp, sp, -32        # Allocate stack frame (32 bytes, 16-byte aligned)
    sw ra, 28(sp)           # Save Return Address
    sw s0, 24(sp)           # Save s0
    sw s1, 20(sp)           # Save s1
    sw s2, 16(sp)           # Save s2
    sw s3, 12(sp)           # Save s3
    sw s4, 8(sp)            # Save s4
    sw s5, 4(sp)            # Save s5

    # Move arguments to saved registers (s registers are preserved across calls)
    mv s0, a0               # s0 = op (input string pointer)
    mv s1, a1               # s1 = n (integer value)
    mv s2, a2               # s2 = cmd (output buffer pointer)

    li t0, 32               # t0 = 32 (ASCII space)

    # 1. Skip Spaces (Trim Left)
skip_loop:
    lbu a0, 0(s0)           # a0 = *s0 (load byte unsigned from 'op')
    beqz a0, return_0       # If char is '\0', jump to error
    bne a0, t0, process_chars # If char is not space, proceed to processing
    addi s0, s0, 1          # s0 = s0 + 1 (advance 'op' pointer)
    j skip_loop             # Repeat loop

    # 2. Read and Convert 3 Characters
process_chars:
    # a0 already holds the char loaded in the previous loop
    call to_upper           # Call modular function (clobbers a0-a7, t0-t6)
    mv s3, a0               # s3 = a0 (Save 1st char in s3)

    addi s0, s0, 1          # s0++ (advance op pointer)
    lbu a0, 0(s0)           # a0 = *s0 (load 2nd char)
    call to_upper           # Call to_upper
    mv s4, a0               # s4 = a0 (Save 2nd char in s4)

    addi s0, s0, 1          # s0++ (advance op pointer)
    lbu a0, 0(s0)           # a0 = *s0 (load 3rd char)
    call to_upper           # Call to_upper
    mv s5, a0               # s5 = a0 (Save 3rd char in s5)

    # Current State: s3=Char1, s4=Char2, s5=Char3

    # 3. Identify Command

check_gth:
    li t0, 'G'              # t0 = 'G'
    bne s3, t0, check_2_letters # If Char1 != 'G', check if it's a 2-letter cmd
    li t0, 'T'              # t0 = 'T'
    bne s4, t0, check_2_letters # If Char2 != 'T', check if it's a 2-letter cmd
    li t0, 'H'              # t0 = 'H'
    bne s5, t0, check_2_letters # If Char3 != 'H', check if it's a 2-letter cmd
    # It is GTH
    j write_gth             # Jump to write GTH logic

check_2_letters:
    # To be a 2-letter command, the 3rd char (s5) must be space or '\0'
    beqz s5, verify_pairs   # If s5 == '\0', it is valid, check pairs
    li t0, 32               # t0 = 32 (space)
    bne s5, t0, return_0    # If s5 != space AND s5 != '\0', return error

verify_pairs:
    # Check 2nd Char (must be 'E' or 'B')
    li t0, 'E'              # t0 = 'E'
    beq s4, t0, check_E_group # If Char2 == 'E', check valid first letters
    li t0, 'B'              # t0 = 'B'
    beq s4, t0, check_B_group # If Char2 == 'B', check valid first letters
    j return_0              # Else, invalid second char

check_E_group: # Valid commands: (RE, YE, GE)
    li t0, 'R'
    beq s3, t0, write_cmd_2 # If Char1 == 'R', valid (RE)
    li t0, 'Y'
    beq s3, t0, write_cmd_2 # If Char1 == 'Y', valid (YE)
    li t0, 'G'
    beq s3, t0, write_cmd_2 # If Char1 == 'G', valid (GE)
    j return_0              # Else, invalid first char for E group

check_B_group: # Valid commands: (RB)
    li t0, 'R'
    beq s3, t0, write_cmd_2 # If Char1 == 'R', valid (RB)
    j return_0              # Else, invalid first char for B group

write_gth:
    # Write "GTH\0" to cmd buffer (s2)
    li t0, 'G'
    sb t0, 0(s2)            # cmd[0] = 'G'
    li t0, 'T'
    sb t0, 1(s2)            # cmd[1] = 'T'
    li t0, 'H'
    sb t0, 2(s2)            # cmd[2] = 'H'
    sb zero, 3(s2)          # cmd[3] = '\0' (null terminator)
    
    li a0, 1                # Return 1 (Success)
    j end

write_cmd_2:
    # Validate n (s1): 0 <= n <= 99
    bltz s1, return_0       # If n < 0, error
    li t0, 99
    bgt s1, t0, return_0    # If n > 99, error

    # Write the 2 letters to output buffer
    sb s3, 0(s2)            # cmd[0] = Char1
    sb s4, 1(s2)            # cmd[1] = Char2
    
    # Write comma
    li t0, ','
    sb t0, 2(s2)            # cmd[2] = ','

    # Convert Integer to ASCII (0-99)
    li t0, 10               # Divisor = 10
    div t1, s1, t0          # t1 = n / 10 (Tens digit)
    rem t2, s1, t0          # t2 = n % 10 (Units digit)
    addi t1, t1, 48         # t1 = t1 + '0' (Convert to ASCII)
    addi t2, t2, 48         # t2 = t2 + '0' (Convert to ASCII)

    sb t1, 3(s2)            # cmd[3] = Tens digit char
    sb t2, 4(s2)            # cmd[4] = Units digit char
    sb zero, 5(s2)          # cmd[5] = '\0' (null terminator)

    li a0, 1                # Return 1 (Success)
    j end

return_0:
    li a0, 0                # Return 0 (Error)

end:
    # EPILOGUE
    # Restore preserved registers
    lw s5, 4(sp)            # Restore s5
    lw s4, 8(sp)            # Restore s4
    lw s3, 12(sp)           # Restore s3
    lw s2, 16(sp)           # Restore s2
    lw s1, 20(sp)           # Restore s1
    lw s0, 24(sp)           # Restore s0
    lw ra, 28(sp)           # Restore Return Address
    addi sp, sp, 32         # Deallocate stack frame
    ret                     # Return to caller
    