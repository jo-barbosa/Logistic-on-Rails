# USAC08 – Integer Array Sorting in RISC-V

This User Story (USAC08) implements an in-place **selection sort** for integer arrays in RISC-V assembly.  
The function supports both ascending and descending order, controlled at runtime by a parameter.

---

## 📁 Project Structure (suggested)

```text
sprint2/
└── usac08/
    ├── sort_array.s
    ├── sort_array.h
    ├── main.c        // C test program
    └── makefile
```

---

## 1. `sort_array.s` — Selection Sort

### Function Prototype (C)

```c
int sort_array(int *vec, int length, char order);
```

### Parameters (RISC-V Calling Convention)

| Register | C Parameter | Description                                      |
|----------|------------|--------------------------------------------------|
| `a0`     | `vec`      | Pointer to the first element of the int array    |
| `a1`     | `length`   | Number of elements in the array                  |
| `a2`     | `order`    | Sort order: `1` = ascending, `0` = descending    |

### Return Value

- `a0 = 1` → success
- `a0 = 0` → failure (`length <= 0`, no sorting performed)

---

## 2. Algorithm Description

The implementation is a classic **selection sort**:

1. If `length <= 0`, branch to `fail` and return `0`.
2. Outer loop (`i` from `0` to `length-2`):
    - Assume `best = i` (index of smallest or largest element, depending on order).
    - Inner loop (`j` from `i+1` to `length-1`):
        - Compare `vec[j]` with `vec[best]`:
            - If `order == 1` (ascending) → choose smaller value as new `best`.
            - If `order == 0` (descending) → choose larger value as new `best`.
    - After inner loop, if `best != i`, swap `vec[i]` and `vec[best]`.
3. When sorting completes, return `1` from label `done_sort`.

### Implementation Details

- Index and temporary registers:
    - `t0` → `length`
    - `t1` → `i` (outer index)
    - `t2` → `j` or temporary for address computation
    - `t3` → `best` index
    - `t4` → temporary for byte offset/address
    - `t5`, `t6` → temporary for values `vec[best]`, `vec[j]`, etc.
- Integer elements are 32-bit:
    - Each index is multiplied by 4 using `slli` (shift left by 2) to compute offsets.
    - Array accesses use `lw` and `sw`.

---

## 3. C Test Program (`main.c` – example)


Used to test `median`

---

## 4. Build Instructions

Example `make` usage from `sprint2/usac08/`:

```bash
make
```

---

## 5. Edge Cases

- `length <= 0`:
    - The function does **not** access memory and returns `0`.
- Works with:
    - Negative values
    - Duplicates
    - Already sorted arrays

---

## 6. Unit Tests

Run terminal inside `utests/sprint2/usac08/`:

```c
export REPO=stationMngt
make run
```

## Summary

USAC08 implements a reusable, parameterized selection sort in RISC-V:

- Supports ascending and descending order with a single routine.
- Uses correct RISC-V calling convention.
- Can be called directly from C, enabling easy testing and reuse in later User Stories (e.g., median calculation in USAC09).
