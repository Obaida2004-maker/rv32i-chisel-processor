package projet

import chisel3._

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
 
 pc := pc + 4.U

 if(sim){
    io.valid_x31.get :=false.B
 }

 val rs1=inst(19,15)
 val rs2=inst(24,20)

 val rw=inst(11,7)

 val regs = (new RFFF)

 regs.io.rs1_addr :=rs1
 regs.io.rs2_addr :=rs2
 regs.io.rd_addr :=addr
 regs.io.we :=0.U

 val immU=inst(31,12) << 12


 

 locally(sim)
}


