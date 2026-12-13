package com.example.model

internal object ExamScopes {
  val GT_LUB = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.GAS_TURBINE, ExamSubSystem.LUBE_OIL)
  val GT_JCK = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.GAS_TURBINE, ExamSubSystem.JACKING_TURNING)
  val GT_HYD = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.GAS_TURBINE, ExamSubSystem.HYDRAULIC_160)
  val GT_FUEL = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.GAS_TURBINE, ExamSubSystem.FUEL_SYSTEM)
  val GT_AIR = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.GAS_TURBINE, ExamSubSystem.AIR_COMBUSTION)
  val GT_TSI = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.GAS_TURBINE, ExamSubSystem.TSI_IGNITION)

  val HRSG_PURGE = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.HRSG_BFWP, ExamSubSystem.HRSG_PURGE_DRUM)
  val HRSG_BFWP = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.HRSG_BFWP, ExamSubSystem.BFWP_PUMPS)
  val HRSG_SAFETY = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.HRSG_BFWP, ExamSubSystem.HRSG_DRUM_SAFETY)

  val ST_SGC = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.STEAM_TURBINE, ExamSubSystem.STEAM_SGC_TSE)
  val ST_BYPASS = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.STEAM_TURBINE, ExamSubSystem.STEAM_BYPASS_MAW_MAL)
  val ST_ACC = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.STEAM_TURBINE, ExamSubSystem.ACC_COOLING_VACUUM)

  val ELEC_SWGR = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.CCPP_ELECTRICAL, ExamSubSystem.CCPP_SLD_SWGR)
  val ELEC_GEN = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.CCPP_ELECTRICAL, ExamSubSystem.CCPP_GEN_PROT)

  val IC_MAPCS = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.INSTRUMENTATION_CONTROL, ExamSubSystem.IC_MAPCS_FIELD)
  val IC_GOV = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.INSTRUMENTATION_CONTROL, ExamSubSystem.IC_GOVERNOR_PROT)

  val CCPP_BOP = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.CCPP_COMMON_UTILITIES, ExamSubSystem.COMMON_BOP_UTILITY)

  val SOL_PV = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.SOLAR, ExamSystemGroup.SOLAR_PV_INV)
  val SOL_TRK = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.SOLAR, ExamSystemGroup.SOLAR_TRACKER)
  val SOL_ACCB = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.SOLAR, ExamSystemGroup.SOLAR_ACCB_POST)
  val SOL_WASH = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.SOLAR_WASH)

  val PELLET = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.PELLET_DRI)
  val STEEL = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.STEEL_ARFA)
  val MINE = ExamQuestionScope(ExamSector.MINING, ExamDivision.SAGHAND_MINE)
  val CONC = ExamQuestionScope(ExamSector.MINING, ExamDivision.CONCENTRATE)
}
