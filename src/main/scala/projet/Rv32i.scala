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

  val pc  = RegInit(0.U(32.W))
  val nop = "h00000013".U(32.W)

  io.ibus.en    := true.B
  io.ibus.addr  := pc
  io.ibus.be    := VecInit(false.B, false.B, false.B, false.B)
  io.ibus.wdata := 0.U

  val reg_jal = RegInit(false.B)
  val inst    = Mux(reg_jal, io.ibus.rdata,nop)
  val pc_reg  = RegNext(pc)

  val opcode = inst(6,0)
  val rs1    = inst(19,15)
  val rs2    = inst(24,20)
  val rw     = inst(11,7)
  val funct3 = inst(14,12)
  val funct7 = inst(31,25)

  val immU = Cat(inst(31,12), 0.U(12.W))
  val immI = Cat(Fill(20, inst(31)), inst(31,20))

  val immS = Cat(
    inst(31,25),
    inst(11,7)
  )
  val immS_sext = Cat(Fill(20, inst(31)), immS)

  val immB = Cat(
    inst(31),
    inst(7),
    inst(30,25),
    inst(11,8),
    0.U(1.W)
  )
  val immB_sext = Cat(Fill(19, inst(31)), immB)

  val immJ = Cat(
    inst(31),
    inst(19,12),
    inst(20),
    inst(30,21),
    0.U(1.W)
  )
  val immJ_sext = Cat(Fill(11, inst(31)), immJ)

  val est_lui   = opcode === "b0110111".U
  val est_auipc = opcode === "b0010111".U
  val est_typei = opcode === "b0010011".U
  val est_typer = opcode === "b0110011".U
  val est_jal   = opcode === "b1101111".U
  val est_jalr  = (opcode === "b1100111".U) && (funct3 === "b000".U)
  val est_typeB = opcode === "b1100011".U
  val est_typeS = opcode === "b0100011".U
  val est_typeL = opcode === "b0000011".U


  val regs = Module(new RFFF)
  regs.io.rs1_addr := rs1
  regs.io.rs2_addr := rs2

  val rs1_data = regs.io.rs1_data
  val rs2_data = regs.io.rs2_data


  io.dbus.en := est_typeS || est_typeL


  val wb_funct3   = RegInit(0.U(3.W))
  val wb_rd       = RegInit(0.U(5.W))
  val wb_we       = RegInit(false.B)
  val wb_isLoad   = RegInit(false.B)
  val wb_addr_low = RegInit(0.U(2.W))
  val wb_result   = RegInit(0.U(32.W))


  val load_byte = MuxLookup(wb_addr_low, 0.U(8.W))(Seq(
    "b00".U -> io.dbus.rdata(7,0),
    "b01".U -> io.dbus.rdata(15,8),
    "b10".U -> io.dbus.rdata(23,16),
    "b11".U -> io.dbus.rdata(31,24)
  ))

  val load_half = Mux(wb_addr_low(1),
    io.dbus.rdata(31,16),
    io.dbus.rdata(15,0)
  )

  val load_data = MuxLookup(wb_funct3, io.dbus.rdata)(Seq(
    "b000".U -> Cat(Fill(24, load_byte(7)), load_byte),   // lb
    "b100".U -> Cat(0.U(24.W), load_byte),                // lbu
    "b001".U -> Cat(Fill(16, load_half(15)), load_half),  // lh
    "b101".U -> Cat(0.U(16.W), load_half),                // lhu
    "b010".U -> io.dbus.rdata                             // lw
  ))

  val wb_data = Mux(wb_isLoad, load_data, wb_result)

  val fwd_rs1 = wb_we && (wb_rd =/= 0.U) && (wb_rd === rs1)
  val fwd_rs2 = wb_we && (wb_rd =/= 0.U) && (wb_rd === rs2)

  val rs1_val = Mux(fwd_rs1, wb_data, rs1_data)
  val rs2_val = Mux(fwd_rs2, wb_data, rs2_data)


  val target_jalr = (rs1_val + immI) & (~1.U)
  val target_jal  = pc_reg + immJ_sext
  val target_b    = pc_reg + immB_sext

  val comparaison = MuxLookup(funct3, false.B)(Seq(
    "b000".U -> (rs1_val === rs2_val),              // beq
    "b001".U -> (rs1_val =/= rs2_val),              // bne
    "b100".U -> (rs1_val.asSInt < rs2_val.asSInt),  // blt
    "b101".U -> (rs1_val.asSInt >= rs2_val.asSInt), // bge
    "b110".U -> (rs1_val < rs2_val),                // bltu
    "b111".U -> (rs1_val >= rs2_val)                // bgeu
  ))

  val branch_taken = est_typeB && comparaison


  val opA = Mux(est_auipc, pc_reg, rs1_val)
  val Imm = Mux(est_typei || est_typeL || est_jalr, immI,
            Mux(est_typeS, immS_sext, immU))
  val opB = Mux(est_typer, rs2_val, Imm)

  val add_sub = Mux(est_typer && (funct3 === "b000".U) && (funct7 === "b0100000".U),
                    opA - opB,
                    opA + opB)

  val logic = MuxLookup(funct3, 0.U(32.W))(Seq(
    "b111".U -> (opA & opB),
    "b110".U -> (opA | opB),
    "b100".U -> (opA ^ opB)
  ))

  val shamtI = inst(24,20)
  val shamtR = rs2_val(4,0)
  val shamt  = Mux(est_typer, shamtR, shamtI)

  val shift = MuxLookup(funct3, 0.U(32.W))(Seq(
    "b001".U -> (opA << shamt),
    "b101".U -> Mux(
      funct7 === "b0100000".U,
      (opA.asSInt >> shamt).asUInt,
      (opA >> shamt)
    )
  ))

  val slt    = (opA.asSInt < opB.asSInt).asUInt
  val sltu   = (opA < opB).asUInt
  val compare = Mux(funct3 === "b010".U, slt, sltu)

  val alu_res = Mux(est_auipc || est_typeS || est_typeL, add_sub,
    MuxLookup(funct3, add_sub)(Seq(
      "b000".U -> add_sub,
      "b111".U -> logic,
      "b110".U -> logic,
      "b100".U -> logic,
      "b001".U -> shift,
      "b101".U -> shift,
      "b010".U -> compare,
      "b011".U -> compare
    ))
  )

  val result    = Mux(est_lui, immU, alu_res)
  val ex_result = Mux(est_jal || est_jalr, pc_reg + 4.U, result)

  io.dbus.addr := alu_res

  val byte_enable = MuxLookup(funct3, VecInit(false.B, false.B, false.B, false.B))(Seq(
    // sb
    "b000".U -> MuxLookup(alu_res(1,0), VecInit(false.B, false.B, false.B, false.B))(Seq(
      "b00".U -> VecInit(true.B,  false.B, false.B, false.B),
      "b01".U -> VecInit(false.B, true.B,  false.B, false.B),
      "b10".U -> VecInit(false.B, false.B, true.B,  false.B),
      "b11".U -> VecInit(false.B, false.B, false.B, true.B)
    )),
    // sh
    "b001".U -> Mux(alu_res(1),
      VecInit(false.B, false.B, true.B,  true.B),
      VecInit(true.B,  true.B,  false.B, false.B)
    ),
    // sw
    "b010".U -> VecInit(true.B, true.B, true.B, true.B)
  ))

  io.dbus.be := Mux(est_typeS, byte_enable,
                VecInit(false.B, false.B, false.B, false.B))

  val store_data = MuxLookup(funct3, rs2_val)(Seq(
    // sb
    "b000".U -> MuxLookup(alu_res(1,0), 0.U(32.W))(Seq(
      "b00".U -> Cat(0.U(24.W), rs2_val(7,0)),
      "b01".U -> Cat(0.U(16.W), rs2_val(7,0), 0.U(8.W)),
      "b10".U -> Cat(0.U(8.W),  rs2_val(7,0), 0.U(16.W)),
      "b11".U -> Cat(rs2_val(7,0), 0.U(24.W))
    )),
    // sh
    "b001".U -> Mux(alu_res(1),
      Cat(rs2_val(15,0), 0.U(16.W)),
      Cat(0.U(16.W), rs2_val(15,0))
    ),
    // sw
    "b010".U -> rs2_val
  ))

  io.dbus.wdata := store_data


  wb_funct3   := funct3
  wb_rd       := rw
  wb_we       := (est_lui || est_auipc || est_typei || est_typer || est_jal || est_jalr || est_typeL) && (rw =/= 0.U)
  wb_isLoad   := est_typeL
  wb_addr_low := alu_res(1,0)
  wb_result   := ex_result

  val we_next=RegNext(wb_we)
  val wb_next=RegNext(wb_rd)
  regs.io.rd_addr := wb_rd
  regs.io.rd_data := wb_data
  regs.io.we      := wb_we

  io.x31 := regs.io.x31

  if (sim) {
    io.valid_x31.get := we_next && (wb_next === 31.U)
  }

  reg_jal := ~(est_jal || est_jalr || branch_taken)

  pc := Mux(est_jalr, target_jalr,
        Mux(est_jal, target_jal,
        Mux(branch_taken, target_b,
            pc + 4.U)))

  dontTouch(inst)
  dontTouch(result)
  dontTouch(ex_result)
  dontTouch(target_jalr)
  dontTouch(target_jal)
  dontTouch(target_b)
  dontTouch(load_data)
  dontTouch(wb_data)
  dontTouch(rs1_val)
  dontTouch(rs2_val)

  locally(sim)
}