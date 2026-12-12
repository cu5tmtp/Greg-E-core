package net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.research;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.widget.SlotWidget;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.feature.IMachineLife;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredPartMachine;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore;
import net.cu5tmtp.GregECore.item.CalibrationCardItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayList;
import java.util.List;

import static net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore.REGISTRATE;

public class CalibrationBusPartMachine extends TieredPartMachine implements IMachineLife {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            CalibrationBusPartMachine.class, MultiblockPartMachine.MANAGED_FIELD_HOLDER);

    public static final PartAbility CALIBRATION_BUS = new PartAbility("calibration_bus");
    public static final int SLOTS = 9;

    @Persisted
    public final CustomItemStackHandler cards;

    public CalibrationBusPartMachine(IMachineBlockEntity holder, int tier) {
        super(holder, tier);
        this.cards = new CustomItemStackHandler(SLOTS) {
            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }
        };
        this.cards.setFilter(stack -> stack.getItem() instanceof CalibrationCardItem);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    public static PartAbility getPartAbility() {
        return CALIBRATION_BUS;
    }

    public List<ItemStack> getCardsFor(ResourceLocation material) {
        List<ItemStack> found = new ArrayList<>();
        for (int i = 0; i < cards.getSlots(); i++) {
            ItemStack stack = cards.getStackInSlot(i);
            if (stack.getItem() instanceof CalibrationCardItem && material.equals(CalibrationCardItem.getMaterial(stack))) {
                found.add(stack);
            }
        }
        return found;
    }

    @Override
    public Widget createUIWidget() {
        int rowSize = 3;
        WidgetGroup group = new WidgetGroup(0, 0, 18 * rowSize + 8, 18 * rowSize + 8);
        for (int y = 0; y < rowSize; y++) {
            for (int x = 0; x < rowSize; x++) {
                int index = y * rowSize + x;
                group.addWidget(new SlotWidget(cards, index, 4 + x * 18, 4 + y * 18, true, true)
                        .setBackgroundTexture(GuiTextures.SLOT));
            }
        }
        group.setBackground(GuiTextures.BACKGROUND_INVERSE);
        return group;
    }

    @Override
    public boolean shouldOpenUI(Player player, InteractionHand hand, BlockHitResult hit) {
        return true;
    }

    @Override
    public void onMachineRemoved() {
        clearInventory(cards);
    }

    @Override
    public boolean canShared() {
        return false;
    }

    public static final MachineDefinition CALIBRATION_BUS_MACHINE = REGISTRATE.machine("calibration_bus", (holder) ->
                    new CalibrationBusPartMachine(holder, GTValues.UXV))
            .rotationState(RotationState.ALL)
            .abilities(CALIBRATION_BUS)
            .colorOverlayTieredHullModel(GregECore.id("block/overlay/feeder/overlay_front"))
            .tier(GTValues.UXV)
            .tooltips(Component.translatable("info.gregecore.calibration_bus1").withStyle(ChatFormatting.AQUA))
            .tooltips(Component.translatable("info.gregecore.calibration_bus2").withStyle(ChatFormatting.GRAY))
            .register();

    public static void init() {
    }
}
