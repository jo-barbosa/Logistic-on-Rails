CC=riscv32-linux-gcc
CFLAGS=-Wall -Wextra -fanalyzer -g
ARCHFLAGS=-march=rv32imd -mabi=ilp32d
LIBRV32=${HOME}/bin/bootlin/riscv32-buildroot-linux-gnu/sysroot

program.elf: test_extract_data.o extract_data.o
	$(CC) $(CFLAGS) $(ARCHFLAGS) test_extract_data.o extract_data.o -o program.elf

test_extract_data.o: test_extract_data.c
	$(CC) $(CFLAGS) $(ARCHFLAGS) -c test_extract_data.c

extract_data.o: extract_data.s extract_data.h
	$(CC) $(CFLAGS) $(ARCHFLAGS) -c extract_data.s

clean:
	rm -f *.o *.elf

run: program.elf
	qemu-riscv32 -L $(LIBRV32) ./program.elf

debug: program.elf
	@echo "On other terminal window do:"
	@echo "riscv32-linux-gdb -tui ./program.elf"
	qemu-riscv32 -L $(LIBRV32) -g 1234 program.elf -S
