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

 val inst= RegNext(io.ibus.rdata)

 io.dbus.en := false.B
 io.dbus.addr := 0.U
 io.dbus.be := VecInit(false.B,false.B,false.B,false.B)
 io.dbus.wdata := 0.U



 val opcode = inst(6,0)
 val rs1=inst(19,15)
 val rs2=inst(24,20)
 val rw=inst(11,7)


 val immU=Cat(inst(31,12),0.U(12.W))

 val immI=Cat(Fill(20, inst(31)),inst(31,20))

 
 

 val est_lui = opcode === "b0110111".U

 val est_auipc = opcode=== "b0010111".U

 val est_addi = opcode=== "b0010011".U




 val regs = Module(new RFFF)
 regs.io.rs1_addr :=rs1
 regs.io.rs2_addr :=rs2
 regs.io.rd_addr :=rw
 regs.io.rd_data :=result


 val rs1_data = regs.io.rs1_data
 val rs2_data = regs.io.rs2_data

val pc_reg=RegNext(pc)



 val res_lui   = immU
 val res_auipc = pc_reg + immU
 val res_addi  = rs1_data + immI




// Mux à plusieurs entrées
val result = MuxCase(0.U, Seq(
  (est_lui, res_lui),
  (est_auipc, res_auipc),
  (est_addi, res_addi)
  
))

 regs.io.we :=est_lui || est_auipc || est_addi

 io.x31 :=regs.io.x31

if(sim){
    io.valid_x31.get :=(regs.io.we && (rw===31.U))
 }

 
 

 
 

//  dontTouch(rs1_data)
//  dontTouch(rs2_data)
//  dontTouch(rs1)
//  dontTouch(rs2)
 dontTouch(inst)
//  dontTouch(immU)
//  dontTouch(rw)
//  dontTouch(est_lui)
//  dontTouch(opcode)
 dontTouch(result)
//  dontTouch(est_auipc)

 
 

 
 pc := pc + 4.U

 locally(sim)
}




 

 




 