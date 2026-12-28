package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.research;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import net.cu5tmtp.GregECore.block.GreggyBlocks;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.research.ResearchLinkPortPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.recipe.GregERecipeTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import static net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore.REGISTRATE;

public class ResearchSupercomputer extends ResearchSupportMachine {

    public ResearchSupercomputer(IMachineBlockEntity holder) {
        super(holder);
    }

    public static final MachineDefinition RESEARCH_SUPERCOMPUTER = REGISTRATE
            .multiblock("research_supercomputer", ResearchSupercomputer::new)
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType(GregERecipeTypes.DUMMYRECIPE)
            .appearanceBlock(GTBlocks.COMPUTER_HEAT_VENT)
            .pattern(definition -> FactoryBlockPattern.start()
                    .aisle("abbba", "ccccc", "ccccc", "ccccc", "ccccc", "abbba")
                    .aisle("bdddb", "ceeec", "ceeec", "ceeec", "ceeec", "bdddb")
                    .aisle("abSba", "ccccc", "ccccc", "ccccc", "ccccc", "abbba")
                    .where('a', Predicates.blocks(GTBlocks.COMPUTER_CASING.get()))
                    .where('b', Predicates.blocks(GTBlocks.COMPUTER_HEAT_VENT.get())
                            .or(Predicates.abilities(PartAbility.IMPORT_FLUIDS))
                            .or(Predicates.abilities(ResearchLinkPortPartMachine.RESEARCH_LINK).setMaxGlobalLimited(1)))
                    .where('c', Predicates.blocks(GTBlocks.CASING_LAMINATED_GLASS.get()))
                    .where('d', Predicates.blocks(GreggyBlocks.COMPUTER_ENGINE_INTAKE.get()))
                    .where('e', Predicates.blocks(GTBlocks.ADVANCED_COMPUTER_CASING.get()))
                    .where('S', Predicates.controller(Predicates.blocks(definition.getBlock())))
                    .build())
            .workableCasingModel(GTCEu.id("block/casings/hpca/computer_heat_vent_side"),
                    GTCEu.id("block/multiblock/hpca"))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.research_supercomputer1").withStyle(style -> style.withColor(0xFFD700)))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.research_supercomputer2").withStyle(ChatFormatting.AQUA))
            .tooltips(Component.translatable("info.gregecore.research_support_coolant",
                    String.valueOf(FRITRIUM_PER_SECOND)).withStyle(ChatFormatting.BLUE))
            .tooltips(Component.translatable("info.gregecore.research_support_network").withStyle(ChatFormatting.GRAY))
            .register();

    public static void init() {
    }
}
