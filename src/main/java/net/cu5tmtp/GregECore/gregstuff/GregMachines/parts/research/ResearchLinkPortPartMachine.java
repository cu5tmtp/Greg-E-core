package net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.research;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

import static net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore.REGISTRATE;

public class ResearchLinkPortPartMachine extends TieredPartMachine {

    public static final PartAbility RESEARCH_LINK = new PartAbility("research_link");

    public ResearchLinkPortPartMachine(IMachineBlockEntity holder, int tier) {
        super(holder, tier);
    }

    public static PartAbility getPartAbility() {
        return RESEARCH_LINK;
    }

    public static boolean isPort(BlockState state) {
        return state.is(RESEARCH_LINK_PORT.getBlock());
    }

    @Override
    public boolean canShared() {
        return false;
    }

    public static final MachineDefinition RESEARCH_LINK_PORT = REGISTRATE.machine("research_link_port", (holder) ->
                    new ResearchLinkPortPartMachine(holder, GTValues.UXV))
            .rotationState(RotationState.ALL)
            .abilities(RESEARCH_LINK)
            .colorOverlayTieredHullModel(GregECore.id("block/overlay/research_link/overlay_front"))
            .tier(GTValues.UXV)
            .tooltips(Component.translatable("info.gregecore.research_link_port1").withStyle(ChatFormatting.AQUA))
            .tooltips(Component.translatable("info.gregecore.research_link_port2").withStyle(ChatFormatting.GRAY))
            .register();

    public static void init() {
    }
}
