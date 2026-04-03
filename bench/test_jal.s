# expected: 00000004,00000010,0000001C

.text

# 1er jal : x5 reçoit PC+4 = 4
jal  x5, L1
ori  x31, x0, 0xAA   # sauté

L1:
or   x31, x0, x5     # 00000004

# 2e jal : ici jal est à l'adresse 12, donc x6 = 16
jal  x6, L2
ori  x31, x0, 0xBB   # sauté

L2:
or   x31, x0, x6     # 00000010

# 3e jal : ici jal est à l'adresse 24, donc x7 = 28
jal  x7, L3
ori  x31, x0, 0xCC   # sauté

L3:
or   x31, x0, x7     # 0000001C
