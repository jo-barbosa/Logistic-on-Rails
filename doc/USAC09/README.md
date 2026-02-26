# USAC09 – Array Median Calculation Using RISC-V Assembly

This User Story (USAC09) extends **USAC08** by reusing the `sort_array` function to compute the **median** of an integer vector using RISC-V assembly.  
The system follows the standard RISC-V(32IM) calling convention and integrates with a C test program.

---

## Project Structure

```
sprint2/
│
└── usac09/
    ├── median.s
    ├── median.h
    ├── sort_array.h
    ├── sort_array.s 
    ├── main.c              (test program)
    └── makefile
```

---

## 1. `sort_array.s` (from USAC08)

Implements a configurable **selection sort** in RISC-V.

### **Function Prototype**
```c
int sort_array(int *vec, int length, char order);
```

### **Parameters**
| Register | Description |
|----------|-------------|
| `a0` | pointer to array |
| `a1` | length of array |
| `a2` | sort order → `1` = ascending, `0` = descending |

### **Return Value**
- `1` → success
- `0` → failure (`length <= 0`)

### **Key Features**
- In-place selection sort
- Supports ascending/descending
- Proper use of `lw` / `sw` for 32-bit integers

---

## 2. `median.s` — Median Calculation

Implements the median computation, reusing `sort_array`.

### **Function Prototype**
```c
int median(int *vec, int length, int *me);
```

### **Parameters**
| Register | Description |
|----------|-------------|
| `a0` | pointer to array |
| `a1` | array length |
| `a2` | pointer where median will be stored |

### **Return Value**
- `1` → success
- `0` → failure (invalid length or sorting error)

### **Algorithm Summary**
1. If `length <= 0` → return `0`
2. Build stack frame and save registers
3. Call:
   ```c
   sort_array(vec, length, 1); // ascending
   ```
4. If length is **odd**:
    - median = `vec[length / 2]`
5. If length is **even**:
    - median = integer average of the two middle values
6. Store result at `*me`
7. Restore registers and return

---

## 3. C Test Program (`main.c`)

Used to test both `sort_array` and `median`.

---

## 4. Header File (`median.h`)

```c
#ifndef MEDIAN_H
#define MEDIAN_H

int median(int *vec, int length, int *me);

#endif
```

---

## 5. Build Instructions

```bash
make
make run
```
---

## 6. Unit Tests

Run terminal inside `utests/sprint2/usac09/`:

```c
export REPO=stationMngt
make run
```

## Edge Cases Covered
- `length <= 0`
- Odd/even array sizes
- Supports negative values and duplicates

---

## Summary

USAC09 demonstrates correct RISC-V conventions, stack management, and functional reuse by calling `sort_array` inside `median`.