
Author: Ege Germen

# MIPS to Machine Code Converter

This project is a graphical user interface (GUI) application built with Java Swing that converts MIPS assembly language instructions into their corresponding 32-bit machine code. It's a helpful tool for students and developers working with MIPS architecture to understand how assembly instructions are translated into binary code.

## Features

-   **Simple GUI:** An easy-to-use interface with separate text areas for MIPS assembly input and machine code output.
-   **Two-Pass Assembler:**
    1.  **First Pass:** Scans the code to identify and map all labels to their memory addresses.
    2.  **Second Pass:** Translates each instruction into machine code, resolving label addresses for branching and jumping.
-   **Address and Code Display:** The output displays the memory address for each instruction alongside its hexadecimal machine code representation.
-   **Support for R, I, and J type instructions.**

## How to Use

1.  Compile and run the `MIPSConverterGUIC.java` file.
2.  Enter your MIPS assembly code into the "MIPS Assembly" text area on the left.
3.  Click the "Convert" button.
4.  The corresponding memory addresses and machine code will be displayed in the "Address                  Machine Code" text area on the right.

## Supported MIPS Instructions

### R-type

-   `add`
-   `sub`
-   `and`
-   `or`
-   `sll`
-   `srl`
-   `sllv`
-   `srlv`

### I-type

-   `addi`
-   `lw`
-   `sw`
-   `beq`
-   `bne`

### J-type

-   `j`
-   `jal`

## Example Code

Here is a sample MIPS code snippet you can use for testing:

```mips
        again:  add $t0, $s3, $v0
                addi $s0, $zero, 4
                beq $a0, $s0, x1
                sw $s0, 4($t0)
        x1:     addi $t0, $t0, 4
                lw $t6, -4($zero)
                bne $t0, $t1, again
```
