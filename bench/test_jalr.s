# expected: 00000008,00000018

.text

# On prépare une cible dans x10
auipc x10, 0         # x10 = PC courant = 0
addi  x10, x10, 12   # cible = L1

# jalr à l'adresse 4, donc x5 = 8
jalr  x5, x10, 0
ori   x31, x0, 0xAA  # sauté

L1:
or    x31, x0, x5    # 00000008

# deuxième test
auipc x11, 0         # ici PC = 16
addi  x11, x11, 12   # cible = L2

# jalr à l'adresse 20, donc x6 = 24
jalr  x6, x11, 0
ori   x31, x0, 0xBB  # sauté

L2:
or    x31, x0, x6    # 00000018
