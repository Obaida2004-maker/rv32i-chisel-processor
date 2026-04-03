package projet

import chisel3._


class RFFF extends Module {
 val io = IO(new Bundle {
 val rs1_addr = Input(UInt(5.W))
 val rs2_addr = Input(UInt(5.W))
 val rd_addr = Input(UInt(5.W))
 val rd_data = Input(UInt(32.W))
 val we = Input(Bool())
 val x31 = Output(UInt(32.W))
 val rs1_data = Output(UInt(32.W))
 val rs2_data = Output(UInt(32.W))
 })

  val regs = RegInit(VecInit(Seq.fill(32)(0.U(32.W))))
 
 io.rs1_data := Mux(io.rs1_addr === 0.U, 0.U, regs(io.rs1_addr))
 io.rs2_data := Mux(io.rs2_addr === 0.U, 0.U, regs(io.rs2_addr))


 when(io.we && io.rd_addr =/= 0.U) {
 regs(io.rd_addr) := io.rd_data
 }
 io.x31 :=regs(31)
}