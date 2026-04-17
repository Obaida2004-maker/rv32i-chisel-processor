# expected:
# 00000000,FFFFFFFF,12345000,00000008,0000000F,00000013,0000005A,0000000C
# 00000004,FFFFFFFC,00000001,00000000,0000000E,00000009,00000008,0000000E
# 00000006,0000000E,00000007,FFFFFFFC,00000001,00000000,0000000B,00000016
# 00000021,00000022,0000002B,0000002C,00000004,00000004,0000002A,00000054
# FFFFFFFF,000000FF,00001234,00001234,00000000

.text

# -------------------------------------------------
# 1) addi / lui / auipc
# -------------------------------------------------
addi x31, x0, 0          # 00000000

addi x1, x0, -1
addi x31, x1, 0          # FFFFFFFF

lui  x2, 0x12345
addi x31, x2, 0          # 12345000

auipc x3, 0
addi  x4, x3, 8
sub   x5, x4, x3
addi  x31, x5, 0         # 00000008

# -------------------------------------------------
# 2) I-type ALU
# -------------------------------------------------
addi x6,  x0, -1
andi x7,  x6, 15
addi x31, x7, 0          # 0000000F

addi x8,  x0, 16
ori  x9,  x8, 3
addi x31, x9, 0          # 00000013

addi x10, x0, 0x55
xori x11, x10, 0x0F
addi x31, x11, 0         # 0000005A

addi x12, x0, 3
slli x13, x12, 2
addi x31, x13, 0         # 0000000C

addi x14, x0, 16
srli x15, x14, 2
addi x31, x15, 0         # 00000004

addi x16, x0, -16
srai x17, x16, 2
addi x31, x17, 0         # FFFFFFFC

addi x18, x0, 3
slti x19, x18, 5
addi x31, x19, 0         # 00000001

addi x18, x0, -1
sltiu x19, x18, 1
addi x31, x19, 0         # 00000000

# -------------------------------------------------
# 3) R-type ALU
# -------------------------------------------------
addi x1, x0, 9
addi x2, x0, 5

add  x3, x1, x2
addi x31, x3, 0          # 0000000E

sub  x4, x3, x2
addi x31, x4, 0          # 00000009

addi x5, x0, 10
addi x6, x0, 12

and  x7, x5, x6
addi x31, x7, 0          # 00000008

or   x8, x5, x6
addi x31, x8, 0          # 0000000E

xor  x9, x5, x6
addi x31, x9, 0          # 00000006

addi x10, x0, 7
addi x11, x0, 1

sll  x12, x10, x11
addi x31, x12, 0         # 0000000E

srl  x13, x12, x11
addi x31, x13, 0         # 00000007

addi x14, x0, -8
sra  x15, x14, x11
addi x31, x15, 0         # FFFFFFFC

addi x16, x0, -1
addi x17, x0, 1

slt  x18, x16, x17
addi x31, x18, 0         # 00000001

sltu x19, x16, x17
addi x31, x19, 0         # 00000000

# -------------------------------------------------
# 4) Branches
# -------------------------------------------------
addi x1, x0, 5
addi x2, x0, 5
beq  x1, x2, BEQ_OK
addi x31, x0, 99         # ne doit pas sortir
BEQ_OK:
addi x31, x0, 11         # 0000000B

addi x1, x0, 5
addi x2, x0, 6
bne  x1, x2, BNE_OK
addi x31, x0, 99
BNE_OK:
addi x31, x0, 22         # 00000016

addi x1, x0, -3
addi x2, x0, 2
blt  x1, x2, BLT_OK
addi x31, x0, 99
BLT_OK:
addi x31, x0, 33         # 00000021

addi x1, x0, 5
addi x2, x0, 2
bge  x1, x2, BGE_OK
addi x31, x0, 99
BGE_OK:
addi x31, x0, 34         # 00000022

addi x1, x0, 1
addi x2, x0, -1
bltu x1, x2, BLTU_OK
addi x31, x0, 99
BLTU_OK:
addi x31, x0, 43         # 0000002B

addi x1, x0, -1
addi x2, x0, 1
bgeu x1, x2, BGEU_OK
addi x31, x0, 99
BGEU_OK:
addi x31, x0, 44         # 0000002C

# -------------------------------------------------
# 5) jal
# x5 = adresse de retour
# à JAL_OK, auipc donne l'adresse courante
# différence attendue = 4
# -------------------------------------------------
jal  x5, JAL_OK
addi x31, x0, 0xEE       # doit être sauté
JAL_OK:
auipc x6, 0
sub   x7, x6, x5
addi  x31, x7, 0         # 00000004

# -------------------------------------------------
# 6) jalr
# x10 = cible
# x11 = adresse de retour
# différence attendue = 4
# -------------------------------------------------
auipc x10, 0
addi  x10, x10, 16
jalr  x11, x10, 0
addi  x31, x0, 0xEF      # doit être sauté
JALR_OK:
auipc x12, 0
sub   x13, x12, x11
addi  x31, x13, 0        # 00000004

# -------------------------------------------------
# 7) Mémoire : sw -> lw immédiat
# puis load-use direct
# -------------------------------------------------
addi x20, x0, 256
addi x21, x0, 42

sw   x21, 0(x20)
lw   x22, 0(x20)
addi x31, x22, 0         # 0000002A

add  x23, x22, x21
addi x31, x23, 0         # 00000054

# -------------------------------------------------
# 8) Mémoire : sb/lb/lbu
# -------------------------------------------------
addi x24, x0, -1
sb   x24, 4(x20)

lb   x25, 4(x20)
addi x31, x25, 0         # FFFFFFFF

lbu  x26, 4(x20)
addi x31, x26, 0         # 000000FF

# -------------------------------------------------
# 9) Mémoire : sh/lh/lhu
# -------------------------------------------------
lui  x27, 0x1
addi x27, x27, 0x234     # x27 = 0x00001234
sh   x27, 8(x20)

lh   x28, 8(x20)
addi x31, x28, 0         # 00001234

lhu  x29, 8(x20)
addi x31, x29, 0         # 00001234

# -------------------------------------------------
# 10) x0 doit rester nul
# -------------------------------------------------
addi x0, x0, 5
addi x31, x0, 0          # 00000000
