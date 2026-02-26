.section .text
    .globl sort_array
    # ==================================================
    # int sort_array(int* vec, int length, char order)
    # a0 = vec
    # a1 = length
    # a2 = order (1 = ascending, 0 = descending)
    # ==================================================
sort_array:
    sort_array:
    # If length <= 0, return 0
    # blez is a pseudo-instruction: blez a1, fail  =>  bge x0, a1, fail
    bge     x0, a1, fail

    mv      t0, a1          # t0 = length
    mv      t1, x0          # t1 = i = 0  (outer index)

outer_loop:
    addi    t2, t0, -1      # t2 = length - 1
    bge     t1, t2, done_sort   # if i >= length-1, done

    mv      t3, t1          # t3 = best = i
    addi    t2, t1, 1       # t2 = j = i + 1

inner_loop:
    bge     t2, t0, end_inner   # if j >= length, end inner loop

    # Load vec[best] into t5
    slli    t4, t3, 2       # t4 = best * 4
    add     t4, a0, t4      # t4 = &vec[best]
    lw      t5, 0(t4)       # t5 = vec[best]

    # Load vec[j] into t6
    slli    t4, t2, 2       # t4 = j * 4
    add     t4, a0, t4      # t4 = &vec[j]
    lw      t6, 0(t4)       # t6 = vec[j]

    # order: 1 = ascending, 0 = descending
    beqz    a2, desc_compare    # if order == 0, go to descending compare

asc_compare:
    # ascending: choose smaller as best
    # if vec[j] < vec[best] -> best = j
    blt     t6, t5, update_best
    j       no_update

desc_compare:
    # descending: choose larger as best
    # if vec[j] > vec[best] -> best = j
    blt     t5, t6, update_best
    j       no_update

update_best:
    mv      t3, t2          # best = j

no_update:
    addi    t2, t2, 1       # j++
    j       inner_loop

end_inner:
    # After inner loop, swap vec[i] and vec[best] if different
    beq     t3, t1, next_i  # if best == i, no swap

    # Load vec[i] into t5
    slli    t4, t1, 2       # t4 = i * 4
    add     t4, a0, t4      # t4 = &vec[i]
    lw      t5, 0(t4)       # t5 = vec[i]

    # Load vec[best] into t6
    slli    t2, t3, 2       # t2 = best * 4
    add     t2, a0, t2      # t2 = &vec[best]
    lw      t6, 0(t2)       # t6 = vec[best]

    # Swap
    sw      t6, 0(t4)       # vec[i]   = old vec[best]
    sw      t5, 0(t2)       # vec[best] = old vec[i]

next_i:
    addi    t1, t1, 1       # i++
    j       outer_loop

done_sort:
    li      a0, 1           # success
    ret

fail:
    li      a0, 0           # failure (length <= 0)
    ret
