# expected : 00000005,00000003,00000000,00000005,00000001,00000002
.text
addi x1,x0,1
addi x2,x0,4
add  x31,x1,x2        # 5
sub  x31,x2,x1        # 3
sltu x31,x2,x1        # 0
beqz x31,non_zero
addi x31,x0,1         # sautee
non_zero:
addi x31,x0,5         # 5

addi x3,x0,16         # adresse alignee
sw   x1,0(x3)         # mem[16] = 1
lw   x31,0(x3)        # x31 = 1
lw   x2,0(x3)         # x2 = 1
add  x31,x31,x2       # x31 = 2
