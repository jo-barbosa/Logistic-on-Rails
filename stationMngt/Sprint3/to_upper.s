.section .text
.global to_upper

# char to_upper(char c)

to_upper:
    li t0, 'a'              # t0 = 'a' (97)
    blt a0, t0, end         # If c < 'a', it is not lowercase, jump to end
    
    li t0, 'z'              # t0 = 'z' (122)
    bgt a0, t0, end         # If c > 'z', it is not lowercase, jump to end
    
    # If we are here, 'a' <= c <= 'z'
    addi a0, a0, -32        # a0 = a0 - 32 (Convert ASCII 'a'->'A')

end:
    ret                     # Return to caller (result in a0)
    