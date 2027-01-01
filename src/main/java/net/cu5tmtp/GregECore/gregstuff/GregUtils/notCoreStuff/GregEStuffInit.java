package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff;

import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.crucible.DreamersCrucible;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.collider.ColliderLauncher;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.nidavellir.Nidavellir;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.hpca.GregEHPCAInit;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.chillers.BigFreezer;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.chillers.EnhancedBlastChiller;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.dyson.DysonSwarmEnergyCollector;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.dyson.DysonSwarmLauncher;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.euclid.*;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.furnaces.AcceleratedEBF;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.furnaces.GiantAcceleratedEBF;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.furnaces.GiantAlloyBlastSmelter;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.furnaces.LearningAcceleratedEBF;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.endgame.*;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.misc.*;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.reactors.BigChemicalReactor;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.reactors.EnhancedFusionReactor;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.reactors.FissionReactor;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.reactors.GiantChemicalReactor;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.ArsFulguris;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.research.ResearchBase;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.research.ContainmentLaboratory;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.research.ResearchSupercomputer;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.research.UmbralConstructor;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.solar.SolarGasCollector;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.solar.SolarDrill;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.solar.SolarExtractor;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.solar.CoronalExhaustHatchPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.solar.BorePortPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.research.CalibrationBusPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.research.ResearchLinkPortPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.single.DimensionalCleaningMaintenance;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.single.EpicParallelControlHatch;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.uhvmulti.UHVMultiRegistry;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.coolant.AdvancedCoolantInputPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.coolant.CoolantInputPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.coolant.CoolantOutputPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.endgame.*;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.essentiaParts.*;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.misc.*;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.parallel.AdvancedParallelBoosterPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.parallel.ParallelBoosterPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.threadParts.ThreadT1OverclockPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.threadParts.ThreadT1PartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.threadParts.ThreadT2PartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.threadParts.ThreadT3PartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.wireless.WirelessEnergyHatchPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.wireless.WirelessSubstationInputHatchPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.renderRegistries.GregERenederRegistries;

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
        //BoxMachines.init();
        //CartridgeCase.init();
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
