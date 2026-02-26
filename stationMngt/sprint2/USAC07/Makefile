CC=riscv32-linux-gcc
CFLAGS=-Wall -Wextra -fanalyzer -g
ARCHFLAGS=-march=rv32imd -mabi=ilp32d
LIBRV32=${HOME}/bin/bootlin/riscv32-buildroot-linux-gnu/sysroot

move_n_to_array.elf : test_move_n_to_array.o move_n_to_array.o
	$(CC) $(CFLAGS) $(ARCHFLAGS) test_move_n_to_array.o move_n_to_array.o -o move_n_to_array.elf

test_move_n_to_array.o : test_move_n_to_array.c
	$(CC) $(CFLAGS) $(ARCHFLAGS) -c test_move_n_to_array.c

move_n_to_array.o : move_n_to_array.s move_n_to_array.h
	$(CC) $(CFLAGS) $(ARCHFLAGS) -c move_n_to_array.s

clean:
	rm -f *.o *.elf

run: move_n_to_array.elf
	qemu-riscv32 -L $(LIBRV32) ./move_n_to_array.elf

debug: move_n_to_array.elf
	@echo "On other terminal window do:"
	@echo " riscv32-linux -gdb -tui ./move_n_to_array.elf "
	qemu-riscv32 -L $(LIBRV32) -g 1234 move_n_to_array.elf -S
