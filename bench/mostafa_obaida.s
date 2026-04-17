# expected : 00000005,00000003,00000000,00000005,00000001,00000002,00000038,0000000A

.text
addi x1,x0,1
addi x2,x0,4
add  x31,x1,x2        # 5
sub  x31,x2,x1        # 3
sltu x31,x2,x1        # 0
beqz x31,non_zero
addi x31,x0,1         # sautée
non_zero:
addi x31,x0,5         # 5

addi x3,x0,16         # adresse alignée
sw   x1,0(x3)         # mem[16] = 1
lw   x31,0(x3)        # x31 = 1
lw   x2,0(x3)         # x2 = 1
add  x31,x31,x2       # x31 = 2

jal  x1,L1            # x1 = adresse de retour = 0x38
addi x31,x0,10        # exécutée après retour

jal  x0,FIN           # saut direct vers FIN
addi x31,x0,1         # jamais exécutée

L1:
addi x31,x1,0         # x31 = 0x38
jalr x0,x1,0          # ret

FIN:
