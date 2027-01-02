package net.cu5tmtp.gregecore.registry;

import net.cu5tmtp.gregecore.machine.multiblock.endgame.worldeater.IncompleteWorldEaterTamer;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.crucible.DreamersCrucible;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.collider.ColliderLauncher;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.nidavellir.Nidavellir;
import net.cu5tmtp.gregecore.machine.hpca.GregEHPCAInit;
import net.cu5tmtp.gregecore.machine.multiblock.chiller.BigFreezer;
import net.cu5tmtp.gregecore.machine.multiblock.chiller.EnhancedBlastChiller;
import net.cu5tmtp.gregecore.machine.multiblock.dyson.DysonSwarmEnergyCollector;
import net.cu5tmtp.gregecore.machine.multiblock.dyson.DysonSwarmLauncher;
import net.cu5tmtp.gregecore.machine.multiblock.euclid.*;
import net.cu5tmtp.gregecore.machine.multiblock.furnace.AcceleratedEBF;
import net.cu5tmtp.gregecore.machine.multiblock.furnace.GiantAcceleratedEBF;
import net.cu5tmtp.gregecore.machine.multiblock.furnace.GiantAlloyBlastSmelter;
import net.cu5tmtp.gregecore.machine.multiblock.furnace.LearningAcceleratedEBF;
import net.cu5tmtp.gregecore.machine.multiblock.endgame.*;
import net.cu5tmtp.gregecore.machine.multiblock.misc.*;
import net.cu5tmtp.gregecore.machine.multiblock.reactor.BigChemicalReactor;
import net.cu5tmtp.gregecore.machine.multiblock.reactor.EnhancedFusionReactor;
import net.cu5tmtp.gregecore.machine.multiblock.reactor.FissionReactor;
import net.cu5tmtp.gregecore.machine.multiblock.reactor.GiantChemicalReactor;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.arsfulguris.ArsFulguris;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.research.ResearchBase;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.research.support.ContainmentLaboratory;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.research.support.ResearchSupercomputer;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.research.UmbralConstructor;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.solar.SolarGasCollector;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.solar.SolarDrill;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.solar.SolarExtractor;
import net.cu5tmtp.gregecore.machine.part.solar.CoronalExhaustHatchPartMachine;
import net.cu5tmtp.gregecore.machine.part.solar.BorePortPartMachine;
import net.cu5tmtp.gregecore.machine.part.research.CalibrationBusPartMachine;
import net.cu5tmtp.gregecore.machine.part.research.ResearchLinkPortPartMachine;
import net.cu5tmtp.gregecore.machine.single.DimensionalCleaningMaintenance;
import net.cu5tmtp.gregecore.machine.single.EpicParallelControlHatch;
import net.cu5tmtp.gregecore.machine.multiblock.uhv.UHVMultiRegistry;
import net.cu5tmtp.gregecore.machine.part.coolant.AdvancedCoolantInputPartMachine;
import net.cu5tmtp.gregecore.machine.part.coolant.CoolantInputPartMachine;
import net.cu5tmtp.gregecore.machine.part.coolant.CoolantOutputPartMachine;
import net.cu5tmtp.gregecore.machine.part.endgame.*;
import net.cu5tmtp.gregecore.machine.part.essentia.*;
import net.cu5tmtp.gregecore.machine.part.misc.*;
import net.cu5tmtp.gregecore.machine.part.parallel.AdvancedParallelBoosterPartMachine;
import net.cu5tmtp.gregecore.machine.part.parallel.ParallelBoosterPartMachine;
import net.cu5tmtp.gregecore.machine.part.thread.ThreadT1OverclockPartMachine;
import net.cu5tmtp.gregecore.machine.part.thread.ThreadT1PartMachine;
import net.cu5tmtp.gregecore.machine.part.thread.ThreadT2PartMachine;
import net.cu5tmtp.gregecore.machine.part.thread.ThreadT3PartMachine;
import net.cu5tmtp.gregecore.machine.part.wireless.WirelessEnergyHatchPartMachine;
import net.cu5tmtp.gregecore.machine.part.wireless.WirelessSubstationInputHatchPartMachine;
import net.cu5tmtp.gregecore.client.renderer.registry.GregERenederRegistries;

public class GregEStuffInit {
    public static void initGregEMulti(){
        AcceleratedEBF.init();
        GiantAcceleratedEBF.init();
        GiantChemicalReactor.init();
        DysonSwarmLauncher.init();
        DysonSwarmEnergyCollector.init();
        LearningAcceleratedEBF.init();
        EnhancedFusionReactor.init();
        StarMaykr.init();
        FornaxUniversi.init();
        EnhancedBlastChiller.init();
        BigFreezer.init();
        AscencionAltar.init();
        RealityFractureEngine.init();
        SpaceElevator.init();
        DeepSpaceExplorer.init();
        InfusionAltar.init();
        FissionReactor.init();
        GiantAlloyBlastSmelter.init();
        SpecializedAssemblyLine.init();
        AutomaticAssemblyLine.init();
        UHVMultiRegistry.init();
        SubatomicAntimatterSyntheticator.init();
        PressureChamber.init();
        AntiMassSpectrometer.init();
        NetherDrillRig.init();
        BloodCathedral.init();
        GenesisCrucible.init();
        GenesisCrucibleCases.init();
        AssemblyHall.init();
        PrecisionFabricationArray.init();
        IncompleteWorldEaterTamer.init();
        QuantumSynergizer.init();
        ConvergenceMatrix.init();
        BigChemicalReactor.init();
        ResearchBase.init();
        UmbralConstructor.init();
        ResearchSupercomputer.init();
        ContainmentLaboratory.init();
        SolarGasCollector.init();
        SolarDrill.init();
        SolarExtractor.init();
        DreamersCrucible.init();
        Nidavellir.init();
        ColliderLauncher.init();
        ArsFulguris.init();
    }

    public static void initGregEParts(){
        IntentionHatchPartMachine.init();
        if (com.gregtechceu.gtceu.GTCEu.Mods.isAE2Loaded()) MEDemandHatchPartMachine.init();
        if (com.gregtechceu.gtceu.GTCEu.Mods.isAE2Loaded()) CreativeDemandPatternProviderMachine.init();
        StarFeederPartMachine.init();
        ParallelBoosterPartMachine.init();
        AdvancedParallelBoosterPartMachine.init();
        AdvancedCoolantInputPartMachine.init();
        RealityFractureEnginePartMachine.init();
        BacteriaInputPartMachine.init();
        CoolantInputPartMachine.init();
        RepairPartsInputPartMachine.init();
        AscencionPartMachine.init();
        AdvancedHeaterInputPartMachine.init();
        DroneAccessHatchPartMachine.init();
        PedestalPartMachine.init();
        AerInputPartMachine.init();
        AquaInputPartMachine.init();
        TerraInputPartMachine.init();
        OrdoInputPartMachine.init();
        IgnisInputPartMachine.init();
        PerditioInputPartMachine.init();
        CoolantOutputPartMachine.init();
        ThreadT1PartMachine.init();
        ThreadT1OverclockPartMachine.init();
        ThreadT2PartMachine.init();
        ThreadT3PartMachine.init();
        PressurePartMachine.init();
        DimensionalRelicsPartMachine.init();
        DimensionalCleaningMaintenance.init();
        BloodStoragePartMachine.init();
        DysonSwarmEnergyOutputPartMachine.init();
        DysonSwarmEuclidEnergyOutputPartMachine.init();
        EpicParallelControlHatch.init();
        WirelessEnergyHatchPartMachine.init();
        WirelessSubstationInputHatchPartMachine.init();
        CalibrationBusPartMachine.init();
        ResearchLinkPortPartMachine.init();
        BorePortPartMachine.init();
        CoronalExhaustHatchPartMachine.init();
    }

    public static void initHPCAParts(){
        GregEHPCAInit.init();
    }

    public static void initGregERenderRegistries(){
        GregERenederRegistries.init();
    }
}
