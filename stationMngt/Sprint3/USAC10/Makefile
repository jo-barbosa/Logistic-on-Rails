CC = riscv32-linux-gcc
CFLAGS = -Wall -Wextra -fanalyzer -g -I.
ARCHFLAGS = -march=rv32imd -mabi=ilp32d
ASFLAGS = $(ARCHFLAGS)
LDFLAGS = $(ARCHFLAGS)
LIBRV32 = ${HOME}/bin/bootlin/riscv32-buildroot-linux-gnu/sysroot

TARGET = port_tester.elf

CSRCS = port_tester.c

COBJS = $(CSRCS:.c=.o)
OBJS = $(COBJS)

all: $(TARGET)

$(TARGET): $(OBJS)
	$(CC) $(LDFLAGS) $^ -o $@

%.o: %.c
	$(CC) $(ARCHFLAGS) $(CFLAGS) -c $< -o $@

clean:
	rm -f $(OBJS) $(TARGET)

run: $(TARGET)
	qemu-riscv32 -L $(LIBRV32) ./$(TARGET)

debug: $(TARGET)
	riscv32-buildroot-linux-gnu-gdb $(TARGET)

.PHONY: all clean run debug
