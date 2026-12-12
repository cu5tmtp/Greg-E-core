package net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.wireless;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.gui.fancy.ConfiguratorPanel;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableEnergyContainer;
import com.gregtechceu.gtceu.common.data.machines.GTMachineUtils;
import com.gregtechceu.gtceu.common.machine.multiblock.part.EnergyHatchPartMachine;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore.REGISTRATE;

public class WirelessEnergyHatchPartMachine extends EnergyHatchPartMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            WirelessEnergyHatchPartMachine.class, EnergyHatchPartMachine.MANAGED_FIELD_HOLDER);

    public static final ResourceLocation OVERLAY_INPUT = GregECore.id("block/overlay/wireless_input/overlay_front");
    public static final ResourceLocation OVERLAY_OUTPUT = GregECore.id("block/overlay/wireless_output/overlay_front");

    public static final int[] TIERS = {GTValues.UIV, GTValues.UXV, GTValues.OpV, GTValues.MAX};

    private static final int NOT_REGISTERED = -1;

    @Persisted
    @DescSynced
    private int frequency = WirelessEnergyNetwork.DEFAULT_FREQUENCY;

    private int registeredChannel = NOT_REGISTERED;
    @Nullable
    private TickableSubscription transferSubs;

    public WirelessEnergyHatchPartMachine(IMachineBlockEntity holder, int tier, IO io, int amperage) {
        super(holder, tier, io, amperage);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    protected NotifiableEnergyContainer createEnergyContainer(Object... args) {
        NotifiableEnergyContainer container = super.createEnergyContainer(args);
        container.setSideInputCondition(side -> false);
        container.setSideOutputCondition(side -> false);
        container.setCapabilityValidator(Objects::isNull);
        return container;
    }

    @Override
    public boolean shouldWeatherOrTerrainExplosion() {
        return false;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (!isRemote()) {
            frequency = WirelessEnergyNetwork.clampFrequency(frequency);
            if (io == IO.IN) {
                registerReceiver();
            } else if (io == IO.OUT) {
                transferSubs = subscribeServerTick(transferSubs, this::transferEnergy);
            }
        }
    }

    @Override
    public void onUnload() {
        super.onUnload();
        unregisterReceiver();
        if (transferSubs != null) {
            transferSubs.unsubscribe();
            transferSubs = null;
        }
    }

    public int getChannel() {
        return WirelessEnergyNetwork.channelKey(getTier(), frequency);
    }

    private void registerReceiver() {
        if (io != IO.IN) return;
        int channel = getChannel();
        if (registeredChannel == channel) return;
        unregisterReceiver();
        WirelessEnergyNetwork.addReceiver(channel, this);
        registeredChannel = channel;
    }

    private void unregisterReceiver() {
        if (registeredChannel != NOT_REGISTERED) {
            WirelessEnergyNetwork.removeReceiver(registeredChannel, this);
            registeredChannel = NOT_REGISTERED;
        }
    }

    public int getFrequency() {
        return frequency;
    }

    public void setFrequency(int frequency) {
        int clamped = WirelessEnergyNetwork.clampFrequency(frequency);
        if (clamped == this.frequency) return;
        this.frequency = clamped;
        if (!isRemote() && registeredChannel != NOT_REGISTERED) {
            registerReceiver();
        }
    }

    protected boolean canReceiveWireless(long voltage) {
        return io == IO.IN && !isInValid() && isFormed() && isWorkingEnabled() &&
                energyContainer.getInputVoltage() >= voltage;
    }

    protected void transferEnergy() {
        if (io != IO.OUT || !isFormed() || !isWorkingEnabled()) return;

        long voltage = GTValues.V[getTier()];
        long stored = energyContainer.getEnergyStored();
        if (voltage <= 0) return;
        if (stored < voltage) {
            if (getOffsetTimer() % 20 == 0) {
                energyContainer.notifyListeners();
            }
            return;
        }

        int channel = getChannel();
        List<WirelessEnergyHatchPartMachine> receivers = WirelessEnergyNetwork.getReceivers(channel);
        int size = receivers.size();
        if (size == 0) return;

        long ampsAvailable = Math.min(stored / voltage, getAmperage());
        long ampsUsed = 0;
        int start = WirelessEnergyNetwork.nextStartIndex(channel, size);
        for (int i = 0; i < size && ampsUsed < ampsAvailable; i++) {
            WirelessEnergyHatchPartMachine receiver = receivers.get((start + i) % size);
            if (receiver == this || !receiver.canReceiveWireless(voltage)) continue;
            ampsUsed += receiver.energyContainer.acceptEnergyFromNetwork(null, voltage, ampsAvailable - ampsUsed);
        }
        if (ampsUsed > 0) {
            energyContainer.removeEnergy(ampsUsed * voltage);
        }
    }

    @Override
    public boolean shouldOpenUI(Player player, InteractionHand hand, BlockHitResult hit) {
        return true;
    }

    @Override
    public void attachConfigurators(ConfiguratorPanel configuratorPanel) {
        super.attachConfigurators(configuratorPanel);
        configuratorPanel.attachConfigurators(new FrequencyFancyConfigurator(this));
    }

    public static ResourceLocation overlayFor(IO io, int amperage) {
        return io == IO.OUT ? OVERLAY_OUTPUT : OVERLAY_INPUT;
    }

    public static long getBufferCapacity(IO io, int tier, int amperage) {
        return GTValues.V[tier] * (io == IO.OUT ? 64L : 16L) * amperage;
    }

    protected static String tierName(int tier) {
        return switch (tier) {
            case GTValues.UIV -> "§2UIV";
            case GTValues.UXV -> "§eUXV";
            case GTValues.OpV -> "§9§lOpV";
            case GTValues.MAX -> "§c§lMAX";
            default -> GTValues.VN[tier];
        };
    }

    private static MachineDefinition[] registerWirelessHatches(IO io, int amperage) {
        boolean input = io == IO.IN;
        String name = (input ? "wireless_energy_input_hatch" : "wireless_energy_output_hatch") +
                (amperage == 2 ? "" : "_" + amperage + "a");
        String langSuffix = (amperage == 2 ? "" : " " + amperage + "A") +
                (input ? " Wireless Energy Input Hatch" : " Wireless Energy Output Hatch");

        return GTMachineUtils.registerTieredMachines(REGISTRATE, name,
                (holder, tier) -> new WirelessEnergyHatchPartMachine(holder, tier, io, amperage),
                (tier, builder) -> builder
                        .langValue(tierName(tier) + langSuffix)
                        .rotationState(RotationState.ALL)
                        .abilities(input ? PartAbility.INPUT_ENERGY : PartAbility.OUTPUT_ENERGY)
                        .tooltips(
                                Component.translatable(input ? "gtceu.universal.tooltip.voltage_in" :
                                        "gtceu.universal.tooltip.voltage_out",
                                        FormattingUtil.formatNumbers(GTValues.V[tier]), GTValues.VNF[tier]),
                                Component.translatable(input ? "gtceu.universal.tooltip.amperage_in" :
                                        "gtceu.universal.tooltip.amperage_out", amperage),
                                Component.translatable("gtceu.universal.tooltip.energy_storage_capacity",
                                        FormattingUtil.formatNumbers(getBufferCapacity(io, tier, amperage))),
                                Component.translatable(input ? "info.gregecore.wireless_input_hatch" :
                                        "info.gregecore.wireless_output_hatch")
                                        .withStyle(ChatFormatting.AQUA),
                                Component.translatable("info.gregecore.wireless_frequency_hint")
                                        .withStyle(ChatFormatting.GRAY))
                        .colorOverlayTieredHullModel(overlayFor(io, amperage))
                        .register(),
                TIERS);
    }

    public static final MachineDefinition[] WIRELESS_ENERGY_INPUT_HATCH = registerWirelessHatches(IO.IN, 2);
    public static final MachineDefinition[] WIRELESS_ENERGY_INPUT_HATCH_4A = registerWirelessHatches(IO.IN, 4);
    public static final MachineDefinition[] WIRELESS_ENERGY_INPUT_HATCH_8A = registerWirelessHatches(IO.IN, 8);
    public static final MachineDefinition[] WIRELESS_ENERGY_INPUT_HATCH_16A = registerWirelessHatches(IO.IN, 16);

    public static final MachineDefinition[] WIRELESS_ENERGY_OUTPUT_HATCH = registerWirelessHatches(IO.OUT, 2);
    public static final MachineDefinition[] WIRELESS_ENERGY_OUTPUT_HATCH_4A = registerWirelessHatches(IO.OUT, 4);
    public static final MachineDefinition[] WIRELESS_ENERGY_OUTPUT_HATCH_8A = registerWirelessHatches(IO.OUT, 8);
    public static final MachineDefinition[] WIRELESS_ENERGY_OUTPUT_HATCH_16A = registerWirelessHatches(IO.OUT, 16);
    public static final MachineDefinition[] WIRELESS_ENERGY_OUTPUT_HATCH_256A = registerWirelessHatches(IO.OUT, 256);

    public static List<MachineDefinition> getAllDefinitions() {
        List<MachineDefinition> all = new ArrayList<>();
        for (MachineDefinition[] array : new MachineDefinition[][] {
                WIRELESS_ENERGY_INPUT_HATCH, WIRELESS_ENERGY_INPUT_HATCH_4A,
                WIRELESS_ENERGY_INPUT_HATCH_8A, WIRELESS_ENERGY_INPUT_HATCH_16A,
                WIRELESS_ENERGY_OUTPUT_HATCH, WIRELESS_ENERGY_OUTPUT_HATCH_4A,
                WIRELESS_ENERGY_OUTPUT_HATCH_8A, WIRELESS_ENERGY_OUTPUT_HATCH_16A,
                WIRELESS_ENERGY_OUTPUT_HATCH_256A}) {
            for (MachineDefinition definition : array) {
                if (definition != null) all.add(definition);
            }
        }
        return all;
    }

    public static void init() {
    }
}
