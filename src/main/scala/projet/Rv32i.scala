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



 val opcode = inst(6,0)
 val rs1=inst(19,15)
 val rs2=inst(24,20)
 val rw=inst(11,7)


 val immU=Cat(inst(31,12),0.U(12.W))

 val est_lui = opcode === "b0110111".U

 val est_auipc = opcode=== "b0010111".U

 val reg_pc=RegNext(pc)

 val additon = immU + reg_pc

// Mux à plusieurs entrées
val result = MuxCase(0.U, Seq(
  (est_lui, immU),
  (est_auipc, additon)
  
))



 val regs = Module(new RFFF)
 regs.io.rs1_addr :=rs1
 regs.io.rs2_addr :=rs2
 regs.io.rd_addr :=rw
 regs.io.rd_data :=result
 regs.io.we :=est_lui || est_auipc

 io.x31 :=regs.io.x31

if(sim){
    io.valid_x31.get :=((est_lui || est_auipc) && (rw===31.U))
 }

 val rs1_data = regs.io.rs1_data
 val rs2_data = regs.io.rs2_data


 
 

 
 

 dontTouch(rs1_data)
 dontTouch(rs2_data)
 dontTouch(rs1)
 dontTouch(rs2)
 dontTouch(inst)
 dontTouch(immU)
 dontTouch(rw)
 dontTouch(est_lui)
 dontTouch(opcode)
 dontTouch(result)
 dontTouch(est_auipc)
 dontTouch(additon)
 
 

 
 pc := pc + 4.U

 locally(sim)
}


