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

val nop = "h00000013".U(32.W)

 io.ibus.en := true.B
 io.ibus.addr := pc
 io.ibus.be := VecInit(false.B,false.B,false.B,false.B)
 io.ibus.wdata := 0.U


 val reg_jal=RegInit(false.B)
 val inst= Mux(reg_jal,nop,io.ibus.rdata)
 val pc_reg=RegNext(pc)

 



 val opcode = inst(6,0)
 val rs1=inst(19,15)
 val rs2=inst(24,20)
 val rw=inst(11,7)
 val funct3=inst(14,12)
 val funct7= inst(31,25)


 val immU=Cat(inst(31,12),0.U(12.W))

 val immI=Cat(Fill(20, inst(31)),inst(31,20))


  val immS=Cat(
  inst(31,25),
  inst(11,7)
 )

 val immS_sext = Cat(Fill(20,inst(31)),immS)
 
  val immB = Cat(
    inst(31),
    inst(7),
    inst(30, 25),
    inst(11, 8),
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
 val est_lui = opcode === "b0110111".U
 val est_auipc = opcode=== "b0010111".U
 val est_typei = opcode=== "b0010011".U 
 val est_typer= opcode === "b0110011".U
 val est_jal = opcode=== "b1101111".U 
 val est_jalr = opcode=== "b1100111".U 
 val est_typeB = opcode ==="b1100011".U
 val est_typeS = opcode==="b0100011".U


val regs = Module(new RFFF)
 regs.io.rs1_addr :=rs1
 regs.io.rs2_addr :=rs2
 regs.io.rd_addr :=rw





val rs1_data = regs.io.rs1_data
val rs2_data = regs.io.rs2_data

val target_jalr = (rs1_data + immI) & (~1.U(32.W))
val target_jal = pc_reg + immJ_sext
val target_b = pc_reg + immB_sext

 
  // comparaison branches
  val comparaison = MuxLookup(funct3, false.B)(Seq(
    "b000".U -> (rs1_data === rs2_data),              // beq
    "b001".U -> (rs1_data =/= rs2_data),              // bne
    "b100".U -> (rs1_data.asSInt < rs2_data.asSInt),  // blt
    "b101".U -> (rs1_data.asSInt >= rs2_data.asSInt), // bge
    "b110".U -> (rs1_data < rs2_data),                // bltu
    "b111".U -> (rs1_data >= rs2_data)                // bgeu
  ))

 val branch_taken = est_typeB && comparaison

 val opA = Mux(est_auipc, pc_reg, rs1_data)
 val Imm = Mux(est_typei, immI, Mux(est_typeS,immS_sext,immU))
 val opB = Mux(est_typer, rs2_data, Imm)


 val add_sub = opA + opB

 val logic = MuxLookup(funct3, 0.U)(Seq(
    "b111".U -> (opA & opB), // ANDI
    "b110".U -> (opA | opB), // ORI
    "b100".U -> (opA ^ opB)  // XORI
  ))

val shamtI = inst(24,20)
val shamtR = rs2_data(4,0)
val shamt  = Mux(est_typer, shamtR, shamtI)
val shift = MuxLookup(funct3, 0.U(32.W))(Seq(
  "b001".U -> (opA << shamt), // SLLI
  "b101".U -> Mux(
    funct7 === "b0100000".U,
    (opA.asSInt >> shamt).asUInt, // SRAI
    (opA >> shamt)                // SRLI
  )  
))

  val slt  = (opA.asSInt < opB.asSInt).asUInt
  val sltu = (opA < opB).asUInt

  val compare = Mux(funct3 === "b010".U, slt, sltu)


  val alu_res = Mux(est_auipc || est_typeS, add_sub,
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

val result = Mux(est_lui,immU,alu_res)

 io.dbus.en := est_typeS
 io.dbus.addr := result

val byte_enable = Mux(est_typeS,
  MuxLookup(funct3, VecInit(false.B, false.B, false.B, false.B))(Seq(

    // SB
    "b000".U -> MuxLookup(result(1,0), VecInit(false.B, false.B, false.B, false.B))(Seq(
      "b00".U -> VecInit(true.B,  false.B, false.B, false.B),
      "b01".U -> VecInit(false.B, true.B,  false.B, false.B),
      "b10".U -> VecInit(false.B, false.B, true.B,  false.B),
      "b11".U -> VecInit(false.B, false.B, false.B, true.B)
    )),

    // SH
    "b001".U -> Mux(result(1),
      VecInit(false.B, false.B, true.B,  true.B),   
      VecInit(true.B,  true.B,  false.B, false.B)   
    ),

    // SW
    "b010".U -> VecInit(true.B, true.B, true.B, true.B)

  )),
  VecInit(false.B, false.B, false.B, false.B)
)

// Correct type: 4-bit byte enable
 io.dbus.be := byte_enable

val store_wdata = MuxLookup(funct3, rs2_data)(Seq(
  // SB
  "b000".U -> MuxLookup(result(1,0), rs2_data)(Seq(
    "b00".U -> rs2_data,
    "b01".U -> (rs2_data << 8)(31,0),
    "b10".U -> (rs2_data << 16)(31,0),
    "b11".U -> (rs2_data << 24)(31,0)
  )),

  // SH
  "b001".U -> Mux(result(1), (rs2_data << 16)(31,0), rs2_data),

  // SW
  "b010".U -> rs2_data
))
io.dbus.wdata := Mux(est_typeS, store_wdata, 0.U)

regs.io.rd_data :=Mux(est_jal|| est_jalr,pc_reg + 4.U,result) 

regs.io.we :=(est_lui || est_auipc || est_typei || est_typer || est_jal || est_jalr ) && (rw =/= 0.U)

io.x31 :=regs.io.x31

if(sim){
    io.valid_x31.get :=(regs.io.we && (rw===31.U))
 }

 reg_jal :=(est_jal || est_jalr || branch_taken)

   // prochain PC
  pc := Mux(est_jalr, target_jalr,
        Mux(est_jal, target_jal,
        Mux(branch_taken, target_b,
            pc + 4.U)))

 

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
 dontTouch(target_jalr)

 locally(sim)
}







 