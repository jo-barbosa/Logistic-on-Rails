.section .text
.global update_track_state

# void update_track_state(Track *t, Train *train_ptr, char state)
# a0 = Track *
# a1 = Train *
# a2 = state

update_track_state:
    beq     a0, zero, end_update     # Guard against NULL track pointer

    sw      a1, 4(a0)                # t->Train = train_ptr  (offset 4)
    sb      a2, 8(a0)                # t->state = state      (offset 8)

end_update:
    ret
    