# expected: 0000000C,00000020

.text

# -------------------------------------------------
# 1er jalr
# -------------------------------------------------
# Adresses :
# 0x00 auipc x10, 0
# 0x04 addi  x10, x10, 16
# 0x08 jalr  x5, x10, 0
# 0x0C ori   x31, x0, 0xAA   (doit être sauté)
# 0x10 L1: or x31, x0, x5

auipc x10, 0
addi  x10, x10, 16
jalr  x5, x10, 0
ori   x31, x0, 0xAA

L1:
or    x31, x0, x5      # x5 = adresse retour = 0x0C

# -------------------------------------------------
# 2e jalr
# -------------------------------------------------
# Ici on est à :
# 0x14 auipc x11, 0
# 0x18 addi  x11, x11, 16
# 0x1C jalr  x6, x11, 0
# 0x20 ori   x31, x0, 0xBB   (doit être sauté)
# 0x24 L2: or x31, x0, x6

auipc x11, 0
addi  x11, x11, 16
jalr  x6, x11, 0
ori   x31, x0, 0xBB

L2:
or    x31, x0, x6      # x6 = adresse retour = 0x20
