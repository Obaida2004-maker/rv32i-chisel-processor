package projet

import chisel3._
import chisel3.util._

class Rv32i(sim: Boolean = true) extends Module {
 val io = IO(new Bundle {
 val ibus = Flipped(new BusInterface)
 val dbus = Flipped(new BusInterface)
 val x31 = Output(UInt(32.W))
 val valid_x31 = if (sim) Some(Output(Bool())) else None
 })

 
 val pc = RegInit(0.U(32.W))

 io.ibus.en := true.B
 io.ibus.addr := pc
 io.ibus.be := VecInit(false.B,false.B,false.B,false.B)
 io.ibus.wdata := 0.U

 val inst=io.ibus.rdata

 io.dbus.en := false.B
 io.dbus.addr := 0.U
 io.dbus.be := VecInit(false.B,false.B,false.B,false.B)
 io.dbus.wdata := 0.U


 io.x31 := 0.U
 
 

 if(sim){
    io.valid_x31.get :=false.B
 }

 val rs1=inst(19,15)
 val rs2=inst(24,20)

 val rw=inst(11,7)

 val regs = Module(new RFFF)

 regs.io.rs1_addr :=rs1
 regs.io.rs2_addr :=rs2
 regs.io.rd_addr :=rw
 regs.io.rd_data :=0.U
 regs.io.we :=false.B

 val immU=Cat(inst(31,12),0.U(12.W))

 val rs1_data = regs.io.rs1_data
 val rs2_data = regs.io.rs2_data

 if(inst(7,0)==55.U){
    regs.io.we :=true.B

 }
 regs.io.rd_data :=immU

 io.x31 :=regs.io.x31
 

 dontTouch(rs1_data)
 dontTouch(rs2_data)
 dontTouch(rs1)
 dontTouch(rs2)
 dontTouch(inst)
 dontTouch(immU)
 dontTouch(rw)

 
 pc := pc + 4.U

 locally(sim)
}


