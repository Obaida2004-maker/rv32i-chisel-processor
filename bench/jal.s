.section .text
.globl _start
_start:
 addi x31,x0,0
 addi x1, x0, 5
 addi x1, x1, 5
 sw x1,0(x31)
 lw x31,0(x31)
fin:
