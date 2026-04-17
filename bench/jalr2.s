#expected 0X000000C
auipc x10,0
addi x10,x10,16
jalr x5,x10,0
ori x31,x0,0xAA

L1:
or x31,x0,x5
