CC = riscv32-linux-gcc
CFLAGS = -Wall -Wextra -fanalyzer -g -I.
ARCHFLAGS = -march=rv32imd -mabi=ilp32d
ASFLAGS = $(ARCHFLAGS)
LDFLAGS = $(ARCHFLAGS)
LIBRV32 = ${HOME}/bin/bootlin/riscv32-buildroot-linux-gnu/sysroot

TARGET = station_manager.elf

CSRCS = central_data.c \
	manage_railway.c \
	manager.c \
	mem_allocations.c \
	ui.c \
	update_board.c \
	usac11.c \
	export_user_logs.c \
	usac13.c \
	send_cmd_to_lightsigns.c

ASRCS = decrypt_data.s \
	dequeue_value.s \
	encrypt_data.s \
	enqueue_value.s \
	extract_data.s \
	format_command.s \
	median.s \
	move_n_to_array.s \
	sort_array.s \
	to_upper.s \
	update_track_state.s

COBJS = $(CSRCS:.c=.o)
AOBJS = $(ASRCS:.s=.o)
OBJS = $(COBJS) $(AOBJS)

all: $(TARGET)

$(TARGET): $(OBJS)
	$(CC) $(LDFLAGS) $^ -o $@

%.o: %.c
	$(CC) $(ARCHFLAGS) $(CFLAGS) -c $< -o $@

%.o: %.s
	$(CC) $(ASFLAGS) -c $< -o $@

clean:
	rm -f $(OBJS) $(TARGET)

run: $(TARGET)
	qemu-riscv32 -L $(LIBRV32) ./$(TARGET)

debug: $(TARGET)
	riscv32-buildroot-linux-gnu-gdb $(TARGET)

.PHONY: all clean run debug
