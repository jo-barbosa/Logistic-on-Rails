.text
    .globl decrypt_data
    # int decrypt_data(char* in, int key, char* out)
    # Success: return 1 and write decrypted string to out (null-terminated)
    # Failure: return 0 and set *out = "" if out != NULL

decrypt_data:


    # Check for empty input string BEFORE key validation
    lb    t0, 0(a0)                # t0 = *in
    li    t5, 0                    # ' '
    beq   zero, a1, fail           # if key == 0 -> fail
    beq   t0, t5, empty_success    # if *in == ' ' -> success

    # ---------------------------
    # Save and validate key in [1,26]
    # ---------------------------
    mv    t6, a1                # t6 = key
    li    t2, 1
    blt   a1, t2, fail          # key < 1 -> fail
    li    t2, 26
    bgt a1, t2, fail            # key > 26 -> fail

    # ---------------------------
    # Constants
    # ---------------------------
    li    t3, 65                # 'A'
    li    t4, 90                # 'Z'
    li    t5, 0                 # '\0'

loop:
    lb    t0, 0(a0)             # load *in
    beq   t0, t5, done          # end of string?

    blt   t0, t3, fail          # invalid char (< 'A')
    bgt   t0, t4, fail          # invalid char (> 'Z')

    # t1 = ( (t0 - 'A') - key ) mod 26
    sub   t1, t0, t3            # t1 = c - 'A'      ; range 0..25
    sub   t1, t1, t6            # t1 -= key         ; range [-26..24]

    # Normalize to non-negative by +26 while negative
norm_neg:
    bge   t1, zero, mod_reduce
    addi  t1, t1, 26
    j     norm_neg

    # Reduce to [0..25] by subtracting 26 while >= 26
mod_reduce:
    li    t2, 26

mod_loop:
    blt   t1, t2, mod_done
    addi  t1, t1, -26
    j     mod_loop

empty_success:
    sb    t5, 0(a2)                # out = ""
    li    a0, 1                    # return success
    ret

mod_done:
    add   t1, t1, t3            # back to ASCII: + 'A'
    sb    t1, 0(a2)             # *out = decrypted char

    addi  a0, a0, 1             # in++
    addi  a2, a2, 1             # out++
    j     loop

# ---------------------------
# Failure path
# ---------------------------
fail:
    beq   a2, zero, fail_ret    # cannot write if out == NULL
    sb    zero, 0(a2)           # *out = '\0'

fail_ret:
    li    a0, 0                 # return 0
    ret

# ---------------------------
# Success path
# ---------------------------
done:
    sb    zero, 0(a2)           # null-terminate output
    li    a0, 1                 # return 1
    ret
