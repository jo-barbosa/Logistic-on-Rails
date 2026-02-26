# ------------------------------------------------------------------
# RISC-V Assembly: extract_data
# Purpose:
#   Search for a token in a structured string and extract its unit and value.
# Behavior:
#   - Returns 1 if token found and data extracted
#   - Returns 0 otherwise (unit="", value=0)
# Key Features:
#   - Handles empty str or token
#   - Enforces full token match only if preceded by start or '#' and followed by '&'
#   - Bounds checking for unit (max 31 chars)
#   - Proper null termination
#   - Safe integer parsing
# ------------------------------------------------------------------

.section .text
.globl extract_data

# ------------------------------------------------------------------
# int extract_data(char* str, char* token, char* unit, int* value)
# Purpose:
#   Search for a token in a structured string and extract its unit and value.
# Returns:
#   1 if token found and data extracted
#   0 otherwise (unit="", value=0)
# Fixes:
#   - Handle empty str or token by returning 0
#   - Enforce full token match only if preceded by start or '#' and followed by '&'
#   - Bounds checking for unit copy (max 31 chars)
#   - Proper null termination
#   - Safe integer parsing
# ------------------------------------------------------------------

extract_data:
    # Save registers
    addi sp, sp, -16
    sw ra, 12(sp)
    sw s0, 8(sp)
    sw s1, 4(sp)
    sw s2, 0(sp)

    mv s0, a0      # s0 = str
    mv s1, a1      # s1 = token
    mv s2, a2      # s2 = unit

    # Check empty str or token
    lbu t0, 0(s0)
    beq t0, zero, fail
    lbu t1, 0(s1)
    beq t1, zero, fail

search_loop:
    mv t2, s0      # t2 = current str pos
    mv t3, s1      # t3 = token pointer

    # Check if previous char is '#' or start of string
    li t6, 35      # '#'
    beq s0, a0, token_cmp_start  # start of string
    lbu t5, -1(s0)
    bne t5, t6, advance_str      # if previous char != '#', skip

token_cmp_start:
    # Compare token
    lbu t4, 0(t3)
    beq t4, zero, check_delim
    lbu t5, 0(t2)
    beq t5, zero, fail
    bne t4, t5, advance_str
    addi t2, t2, 1
    addi t3, t3, 1
    j token_cmp_start

check_delim:
    lbu t5, 0(t2)
    li t6, 38      # '&'
    bne t5, t6, advance_str

    # Token fully matched
    mv s0, t2      # s0 points to '&'
    j extract_unit

advance_str:
    lbu t5, 0(s0)
    beq t5, zero, fail
    addi s0, s0, 1
    j search_loop

extract_unit:
    addi s0, s0, 6         # skip "&unit:"
    mv t1, s2              # t1 = unit buffer
    li t0, 0               # t0 = unit char count

unit_copy:
    lbu t2, 0(s0)
    beq t2, zero, fail
    li t3, 38              # '&'
    beq t2, t3, check_value_prefix
    li t4, 31
    bge t0, t4, unit_done
    sb t2, 0(t1)
    addi s0, s0, 1
    addi t1, t1, 1
    addi t0, t0, 1
    j unit_copy

unit_done:
    sb zero, 0(t1)

check_value_prefix:
    # Check "value:"
    lbu t2, 1(s0)
    li t3, 118
    bne t2, t3, fail
    lbu t2, 2(s0)
    li t3, 97
    bne t2, t3, fail
    lbu t2, 3(s0)
    li t3, 108
    bne t2, t3, fail
    lbu t2, 4(s0)
    li t3, 117
    bne t2, t3, fail
    lbu t2, 5(s0)
    li t3, 101
    bne t2, t3, fail
    lbu t2, 6(s0)
    li t3, 58
    bne t2, t3, fail

    sb zero, 0(t1)
    addi s0, s0, 7

    # Parse integer value
    li t0, 0
parse_value:
    lbu t2, 0(s0)
    beq t2, zero, store_value
    li t3, 48
    li t4, 57
    blt t2, t3, store_value
    bgt t2, t4, store_value
    addi t2, t2, -48
    li t5, 10
    mul t0, t0, t5
    add t0, t0, t2
    addi s0, s0, 1
    j parse_value

store_value:
    sw t0, 0(a3)
    li a0, 1
    j epilogue

fail:
    sb zero, 0(s2)
    sw zero, 0(a3)
    li a0, 0

epilogue:
    lw ra, 12(sp)
    lw s0, 8(sp)
    lw s1, 4(sp)
    lw s2, 0(sp)
    addi sp, sp, 16
    ret
