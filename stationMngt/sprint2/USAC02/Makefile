CC=riscv32-linux-gcc
CFLAGS=-Wall -Wextra -fanalyzer -g
ARCHFLAGS=-march=rv32imd -mabi=ilp32d
LIBRV32=${HOME}/bin/bootlin/riscv32-buildroot-linux-gnu/sysroot

decrypt_data.elf : test_decrypt_data.o decrypt_data.o
	$(CC) $(CFLAGS) $(ARCHFLAGS) test_decrypt_data.o decrypt_data.o -o decrypt_data.elf

test_encrypt_data.o : test_decrypt_data.c
	$(CC) $(CFLAGS) $(ARCHFLAGS) -c test_decrypt_data.c

decrypt_data.o : decrypt_data.s decrypt_data.h
	$(CC) $(CFLAGS) $(ARCHFLAGS) -c decrypt_data.s

clean:
	rm -f *.o *.elf

run: decrypt_data.elf
	qemu-riscv32 -L $(LIBRV32) ./decrypt_data.elf

debug: decrypt_data.elf
	@echo "On other terminal window do:"
	@echo " riscv32-linux-gdb -tui ./decrypt_data.elf "
	qemu-riscv32 -L $(LIBRV32) -g 1234 decrypt_data.elf -S
