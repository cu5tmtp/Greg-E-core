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
import net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.recipe.GregERecipeTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import static net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore.REGISTRATE;

public class ContainmentLaboratory extends ResearchSupportMachine {

    public ContainmentLaboratory(IMachineBlockEntity holder) {
        super(holder);
    }

    public static final MachineDefinition CONTAINMENT_LABORATORY = REGISTRATE
            .multiblock("containment_laboratory", ContainmentLaboratory::new)
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType(GregERecipeTypes.DUMMYRECIPE)
            .appearanceBlock(GreggyBlocks.STELLARITE_PLATED_CASING)
            .pattern(definition -> FactoryBlockPattern.start()
                    .aisle("aaaaa", "abbba", "abbba", "abbba", "abbba", "abbba", "aaaaa")
                    .aisle("accca", "bdedb", "bdddb", "bdddb", "bdddb", "bdedb", "accca")
                    .aisle("accca", "beceb", "bdcdb", "bdfdb", "bdcdb", "beceb", "accca")
                    .aisle("accca", "bdedb", "bdddb", "bdddb", "bdddb", "bdedb", "accca")
                    .aisle("aaSaa", "abbba", "abbba", "abbba", "abbba", "abbba", "aaaaa")
                    .where('a', Predicates.blocks(GreggyBlocks.STELLARITE_PLATED_CASING.get())
                            .or(Predicates.abilities(PartAbility.IMPORT_FLUIDS))
                            .or(Predicates.abilities(ResearchLinkPortPartMachine.RESEARCH_LINK).setMaxGlobalLimited(1)))
                    .where('b', Predicates.blocks(GTBlocks.CASING_LAMINATED_GLASS.get()))
                    .where('c', Predicates.blocks(GTBlocks.COMPUTER_CASING.get()))
                    .where('d', Predicates.air())
                    .where('e', Predicates.blocks(GreggyBlocks.COMPUTER_ENGINE_INTAKE.get()))
                    .where('f', Predicates.blocks(GTBlocks.CASING_STAINLESS_STEEL_GEARBOX.get()))
                    .where('S', Predicates.controller(Predicates.blocks(definition.getBlock())))
                    .build())
            .workableCasingModel(GregECore.id("block/casings/solar/stellarite_plated_casing"),
                    GTCEu.id("block/multiblock/data_bank"))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.containment_laboratory1").withStyle(style -> style.withColor(0xFFD700)))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.containment_laboratory2").withStyle(ChatFormatting.AQUA))
            .tooltips(Component.translatable("info.gregecore.research_support_coolant",
                    String.valueOf(FRITRIUM_PER_SECOND)).withStyle(ChatFormatting.BLUE))
            .tooltips(Component.translatable("info.gregecore.research_support_network").withStyle(ChatFormatting.GRAY))
            .register();

    public static void init() {
    }
}
