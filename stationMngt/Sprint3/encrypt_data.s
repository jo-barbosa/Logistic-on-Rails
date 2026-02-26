.text
    .globl encrypt_data

encrypt_data:
    # ------------------------------------------------------------------
    # int encrypt_data(char* in, int key, char* out)
    # Returns:
    #   1 on success
    #   0 on failure (and sets *out = "" if out != NULL)
    #
    # Constraints:
    #   - in: non-NULL; contents only 'A'..'Z' (empty string allowed)
    #   - key: 1..26
    #   - out: non-NULL
    #
    # ------------------------------------------------------------------


    # Check for empty input string BEFORE key validation
    lb    t0, 0(a0)                # t0 = *in
    li    t5, 0                    # ' '
    beq   zero, a1, fail           # if key == 0 -> fail
    beq   t0, t5, empty_success    # if *in == ' ' -> success

    # Save key
    mv    t6, a1                   # t6 = key

    # Validate key in [1,26]
    li    t2, 1
    blt   a1, t2, fail             # if key < 1 -> fail
    li    t2, 26
    bgt   a1, t2, fail             # if key > 26 -> fail

    # Constants
    li    t3, 65                   # 'A'
    li    t4, 90                   # 'Z'
    li    t5, 0                    # '\0'

loop:
    lb    t0, 0(a0)                # t0 = *in
    beq   t0, t5, done             # end? yes -> done

    blt   t0, t3, fail             # if c < 'A' -> fail
    bgt   t0, t4, fail             # if c > 'Z' -> fail

    # t1 = (c - 'A' + key)
    sub   t1, t0, t3               # t1 = c - 'A'   (0..25)
    add   t1, t1, t6               # t1 += key      (1..51)

    # modulo 26
    # Reduce t1 to [0..25] by repeated subtraction.
    # Since max is 51, this runs at most twice.
    li    t2, 26

mod_loop:
    blt   t1, t2, mod_done         # if t1 < 26 -> done
    addi  t1, t1, -26              # t1 -= 26
    j     mod_loop

mod_done:
    add   t1, t1, t3               # t1 += 'A' -> encrypted ASCII
    sb    t1, 0(a2)                # *out = enc char
    addi  a0, a0, 1                # in++
    addi  a2, a2, 1                # out++
    j     loop

empty_success:
    sb    t5, 0(a2)                # out = ""
    li    a0, 1                    # return success
    ret

fail:
    # On failure: return 0 and set out to "" if possible
    beq   a2, zero, fail_ret       # cannot write if out == NULL
    sb    t5, 0(a2)                # *out = '\0'

fail_ret:
    li    a0, 0                    # return 0
    ret

done:
    sb    t5, 0(a2)                # null-terminate output
    li    a0, 1                    # return 1
    ret
