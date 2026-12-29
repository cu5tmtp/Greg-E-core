package net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.solar;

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

public class BorePortPartMachine extends TieredPartMachine {

    public static final PartAbility BORE_PORT_ABILITY = new PartAbility("bore_port");

    public BorePortPartMachine(IMachineBlockEntity holder, int tier) {
        super(holder, tier);
    }

    public static boolean isPort(BlockState state) {
        return state.is(BORE_PORT.getBlock());
    }

    @Override
    public boolean canShared() {
        return false;
    }

    public static final MachineDefinition BORE_PORT = REGISTRATE.machine("bore_port", (holder) ->
                    new BorePortPartMachine(holder, GTValues.UXV))
            .rotationState(RotationState.ALL)
            .abilities(BORE_PORT_ABILITY)
            .colorOverlayTieredHullModel(GregECore.id("block/overlay/bore_port/overlay_front"))
            .tier(GTValues.UXV)
            .tooltips(Component.translatable("info.gregecore.bore_port1").withStyle(ChatFormatting.GOLD))
            .tooltips(Component.translatable("info.gregecore.bore_port2").withStyle(ChatFormatting.GRAY))
            .register();

    public static void init() {
    }
}
