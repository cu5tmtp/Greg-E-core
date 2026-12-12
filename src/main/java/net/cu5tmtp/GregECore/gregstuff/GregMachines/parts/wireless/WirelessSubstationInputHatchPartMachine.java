package net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.wireless;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableEnergyContainer;
import com.gregtechceu.gtceu.common.data.machines.GTMachineUtils;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore.REGISTRATE;

public class WirelessSubstationInputHatchPartMachine extends WirelessEnergyHatchPartMachine {

    public static final int MAX_AMPERAGE = 1 << 24;
    public static final long BUFFER_TICKS = 4L;

    public WirelessSubstationInputHatchPartMachine(IMachineBlockEntity holder, int tier) {
        super(holder, tier, IO.IN, MAX_AMPERAGE);
    }

    @Override
    protected NotifiableEnergyContainer createEnergyContainer(Object... args) {
        NotifiableEnergyContainer container = NotifiableEnergyContainer.receiverContainer(this,
                getSubstationBufferCapacity(getTier()), GTValues.V[getTier()], MAX_AMPERAGE);
        container.setSideInputCondition(side -> false);
        container.setSideOutputCondition(side -> false);
        container.setCapabilityValidator(Objects::isNull);
        return container;
    }

    public static long getSubstationBufferCapacity(int tier) {
        return GTValues.V[tier] * MAX_AMPERAGE * BUFFER_TICKS;
    }

    public static final MachineDefinition[] WIRELESS_SUBSTATION_INPUT_HATCH = GTMachineUtils.registerTieredMachines(
            REGISTRATE, "wireless_substation_input_hatch",
            WirelessSubstationInputHatchPartMachine::new,
            (tier, builder) -> builder
                    .langValue(tierName(tier) + " Wireless Substation Input Hatch")
                    .rotationState(RotationState.ALL)
                    .abilities(WirelessPartAbilities.WIRELESS_SUBSTATION_INPUT)
                    .tooltips(
                            Component.translatable("gtceu.universal.tooltip.voltage_in",
                                    FormattingUtil.formatNumbers(GTValues.V[tier]), GTValues.VNF[tier]),
                            Component.translatable("gtceu.universal.tooltip.amperage_in",
                                    FormattingUtil.formatNumbers(MAX_AMPERAGE)),
                            Component.translatable("gtceu.universal.tooltip.energy_storage_capacity",
                                    FormattingUtil.formatNumbers(getSubstationBufferCapacity(tier))),
                            Component.translatable("info.gregecore.wireless_substation_input_hatch")
                                    .withStyle(ChatFormatting.AQUA),
                            Component.translatable("info.gregecore.wireless_substation_only")
                                    .withStyle(ChatFormatting.RED),
                            Component.translatable("info.gregecore.wireless_frequency_hint")
                                    .withStyle(ChatFormatting.GRAY))
                    .colorOverlayTieredHullModel(OVERLAY_INPUT)
                    .register(),
            TIERS);

    public static List<MachineDefinition> getAllSubstationDefinitions() {
        List<MachineDefinition> all = new ArrayList<>();
        for (MachineDefinition definition : WIRELESS_SUBSTATION_INPUT_HATCH) {
            if (definition != null) all.add(definition);
        }
        return all;
    }

    public static void init() {
    }
}
