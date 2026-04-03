.section .text
.globl _start

_start:
    addi x1, x0, 128        # base mem
    addi x2, x0, 5

    addi x31, x0, 12
    addi x31, x31, -2
    andi x31, x31, 6
    ori  x31, x31, 8
    xori x31, x31, 3

    add  x31, x1, x2
    sub  x31, x1, x2
    sll  x31, x2, x2
    srl  x31, x31, x2
    or   x31, x1, x2
    and  x31, x1, x2
    xor  x31, x1, x2
    slt  x31, x2, x1
    sltu x31, x1, x2

    addi x2, x0, 127
    sb   x2, 0(x1)
    nop
    lb   x31, 0(x1)
    nop
    lbu  x31, 0(x1)

    addi x2, x0, -128
    sb   x2, 1(x1)
    nop
    lb   x31, 1(x1)
    nop
    lbu  x31, 1(x1)

    addi x2, x0, 291        # 0x123
    sh   x2, 2(x1)
    nop
    lh   x31, 2(x1)
    nop
    lhu  x31, 2(x1)

    lui  x2, 0x11223
    addi x2, x2, 0x344
    sw   x2, 4(x1)
    nop
    lw   x31, 4(x1)

fin:
    jal x0, fin
