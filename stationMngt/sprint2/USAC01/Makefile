CC=riscv32-linux-gcc
CFLAGS=-Wall -Wextra -fanalyzer -g
ARCHFLAGS=-march=rv32imd -mabi=ilp32d
LIBRV32=${HOME}/bin/bootlin/riscv32-buildroot-linux-gnu/sysroot

encrypt_data.elf : test_encrypt_data.o encrypt_data.o
	$(CC) $(CFLAGS) $(ARCHFLAGS) test_encrypt_data.o encrypt_data.o -o encrypt_data.elf

test_encrypt_data.o : test_encrypt_data.c
	$(CC) $(CFLAGS) $(ARCHFLAGS) -c test_encrypt_data.c

encrypt_data.o : encrypt_data.s encrypt_data.h
	$(CC) $(CFLAGS) $(ARCHFLAGS) -c encrypt_data.s

clean:
	rm -f *.o *.elf

run: encrypt_data.elf
	qemu-riscv32 -L $(LIBRV32) ./encrypt_data.elf

debug: encrypt_data.elf
	@echo "On other terminal window do:"
	@echo " riscv32-linux-gdb -tui ./encrypt_data.elf "
	qemu-riscv32 -L $(LIBRV32) -g 1234 encrypt_data.elf -S
