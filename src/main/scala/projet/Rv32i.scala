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
 io.ibus.be := 0000
 io.ibus.wdata := 0.U


 

 
 pc := pc + 4.U


 io.dbus.en := false.B
 io.dbus.addr := 0.U
 io.dbus.be := 0001
 io.dbus.wdata := 0.U


 io.x31 := 0.U
 

 locally(sim)
}


