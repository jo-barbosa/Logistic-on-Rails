.section .data

.section .text
.globl median
    # ==================================================
    # int median(int* vec, int length, int *me)
    # a0 = vec
    # a1 = length
    # a2 = me
    # returns 1 on success, 0 if length <= 0
    # ==================================================
median:
    # if (length <= 0) return 0;
    bge     x0, a1, median_fail_no_stack   # if 0 >= length -> fail

    # make stack frame: 16 bytes (aligned)
    addi    sp, sp, -16
    sw      ra, 12(sp)
    sw      s0, 8(sp)
    sw      s1, 4(sp)
    sw      s2, 0(sp)

    # move arguments into saved registers
    mv      s0, a0        # s0 = vec
    mv      s1, a1        # s1 = length
    mv      s2, a2        # s2 = me pointer

    # ---- call sort_array(vec, length, 1) ----
    mv      a0, s0        # vec
    mv      a1, s1        # length
    li      a2, 1         # order = 1 (ascending)
    call sort_array

    beqz    a0, median_fail_restore  # if sort_array returned 0 -> fail

    # check if length is odd or even (s1 = length)
    li      t6, 2              # t6 = 2
    rem     t6, s1, t6         # t6 = length % 2
    bnez    t6, median_odd     # if odd -> handle odd case

    # ---------- even length ----------
    # idx1 = length/2 - 1
    # idx2 = length/2
    li      t6, 2           # t6 = 2
    div     t1, s1, t6      # t1 = length / 2
    addi    t2, t1, -1      # t2 = idx1
    mv      t3, t1          # t3 = idx2

    # load vec[idx1] into t4
    slli    t4, t2, 2       # t4 = idx1 * 4
    add     t4, s0, t4      # &vec[idx1]
    lw      t4, 0(t4)       # t4 = vec[idx1]

    # load vec[idx2] into t5
    slli    t5, t3, 2       # t5 = idx2 * 4
    add     t5, s0, t5      # &vec[idx2]
    lw      t5, 0(t5)       # t5 = vec[idx2]

    add     t4, t4, t5      # t4 = v1 + v2
    srai    t4, t4, 1       # t4 = (v1 + v2) / 2   (integer)

    # store median into *me (s2)
    sw      t4, 0(s2)
    j       median_success

median_odd:
    # ---------- odd length ----------
    # idx = length / 2
    li      t6, 2           # t6 = 2   
    div     t1, s1, t6      # t1 = length / 2 = idx

    slli    t4, t1, 2       # t4 = idx * 4
    add     t4, s0, t4      # &vec[idx]
    lw      t4, 0(t4)       # t4 = vec[idx]

    # store median into *me
    sw      t4, 0(s2)
    j       median_success

median_success:
    # restore s0–s2 and ra
    lw      s2, 0(sp)
    lw      s1, 4(sp)
    lw      s0, 8(sp)
    lw      ra, 12(sp)
    addi    sp, sp, 16

    li      a0, 1           # return 1 (success)
    ret

median_fail_restore:
    # restore s0–s2 and ra
    lw      s2, 0(sp)
    lw      s1, 4(sp)
    lw      s0, 8(sp)
    lw      ra, 12(sp)
    addi    sp, sp, 16
    li      a0, 0           # return 0 (failure)
    ret

median_fail_no_stack:
    li      a0, 0           # failure, no frame created
    ret
