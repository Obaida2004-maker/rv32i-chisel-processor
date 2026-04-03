# expected: 11223344,00000044,00000044,FFFFFFAA,000000AA,FFFFF234,0000F234

.text

# base mémoire
ori  x20, x0, 0x100

# mot 0x11223344
lui  x10, 0x11223
addi x10, x10, 0x344
sw   x10, 0(x20)

# lw
lw   x31, 0(x20)     # 11223344

# byte positif 0x44
lb   x31, 0(x20)     # 00000044
lbu  x31, 0(x20)     # 00000044

# byte négatif 0xAA
ori  x11, x0, 0x0AA
sb   x11, 4(x20)
lb   x31, 4(x20)     # FFFFFFAA
lbu  x31, 4(x20)     # 000000AA

# half négatif 0xF234
lui  x12, 0x0000F
addi x12, x12, 0x234
sh   x12, 6(x20)
lh   x31, 6(x20)     # FFFFF234
lhu  x31, 6(x20)     # 0000F234
