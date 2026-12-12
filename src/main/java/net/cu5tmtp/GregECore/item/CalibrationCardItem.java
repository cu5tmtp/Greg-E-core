package net.cu5tmtp.GregECore.item;

import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.UITemplate;
import com.gregtechceu.gtceu.api.gui.widget.IntInputWidget;
import com.gregtechceu.gtceu.api.gui.widget.PhantomSlotWidget;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.lowdragmc.lowdraglib.gui.factory.HeldItemUIFactory;
import com.lowdragmc.lowdraglib.gui.modular.IUIHolder;
import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.research.ResearchMaterials;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class CalibrationCardItem extends Item implements IUIHolder.ItemUI {

    public static final String TAG = "GregECalibration";
    public static final String MATERIAL_TAG = "Material";
    public static final String VALUES_TAG = "Values";

    public CalibrationCardItem(Properties properties) {
        super(properties);
    }

    @Nullable
    public static ResourceLocation getMaterial(ItemStack stack) {
        CompoundTag tag = stack.getTagElement(TAG);
        if (tag == null || !tag.contains(MATERIAL_TAG)) return null;
        return ResourceLocation.tryParse(tag.getString(MATERIAL_TAG));
    }

    public static void setMaterial(ItemStack stack, @Nullable ResourceLocation material) {
        CompoundTag tag = stack.getOrCreateTagElement(TAG);
        if (material == null) {
            tag.remove(MATERIAL_TAG);
        } else {
            tag.putString(MATERIAL_TAG, material.toString());
        }
    }

    public static int getValue(ItemStack stack, int index) {
        CompoundTag tag = stack.getTagElement(TAG);
        if (tag == null) return ResearchMaterials.MIN_VALUE;
        int[] values = tag.getIntArray(VALUES_TAG);
        if (index < 0 || index >= values.length || values[index] <= 0) return ResearchMaterials.MIN_VALUE;
        return values[index];
    }

    public static void setValue(ItemStack stack, int index, int value) {
        if (index < 0 || index >= ResearchMaterials.PROPERTY_COUNT) return;
        CompoundTag tag = stack.getOrCreateTagElement(TAG);
        int[] values = tag.getIntArray(VALUES_TAG);
        if (values.length != ResearchMaterials.PROPERTY_COUNT) {
            int[] resized = new int[ResearchMaterials.PROPERTY_COUNT];
            for (int i = 0; i < resized.length; i++) {
                resized[i] = i < values.length && values[i] > 0 ? values[i] : ResearchMaterials.MIN_VALUE;
            }
            values = resized;
        }
        values[index] = Mth.clamp(value, ResearchMaterials.MIN_VALUE, ResearchMaterials.MAX_VALUE);
        tag.putIntArray(VALUES_TAG, values);
    }

    public static boolean matches(ItemStack card, ResourceLocation material, int[] correctValues) {
        if (!material.equals(getMaterial(card))) return false;
        for (int i = 0; i < correctValues.length; i++) {
            if (getValue(card, i) != correctValues[i]) return false;
        }
        return true;
    }

    private static ItemStack materialStack(ItemStack card) {
        ResourceLocation material = getMaterial(card);
        if (material == null) return ItemStack.EMPTY;
        Item item = ForgeRegistries.ITEMS.getValue(material);
        return item == null || item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            HeldItemUIFactory.INSTANCE.openUI(serverPlayer, hand);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        ItemStack material = materialStack(stack);
        if (material.isEmpty()) {
            tooltip.add(Component.translatable("gregecore.calibration_card.empty").withStyle(ChatFormatting.GRAY));
            return;
        }
        tooltip.add(Component.translatable("gregecore.calibration_card.material", material.getHoverName())
                .withStyle(ChatFormatting.GOLD));
        for (int i = 0; i < ResearchMaterials.PROPERTY_COUNT; i++) {
            tooltip.add(Component.translatable("gregecore.calibration_card.value",
                    ResearchMaterials.propertyName(i), String.valueOf(getValue(stack, i)))
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public ModularUI createUI(Player entityPlayer, HeldItemUIFactory.HeldItemHolder holder) {
        ItemStack held = holder.getHeld();
        ModularUI ui = new ModularUI(230, 244, holder, entityPlayer).background(GuiTextures.BACKGROUND);

        LabelWidget title = new LabelWidget(7, 7, "gregecore.gui.calibration_card.title");
        title.setDropShadow(false);
        title.setTextColor(0x404040);
        ui.widget(title);

        LabelWidget materialLabel = new LabelWidget(7, 26, "gregecore.gui.calibration_card.material");
        materialLabel.setDropShadow(false);
        materialLabel.setTextColor(0x404040);
        ui.widget(materialLabel);

        CustomItemStackHandler materialHandler = new CustomItemStackHandler(materialStack(held));
        PhantomSlotWidget materialSlot = new PhantomSlotWidget(materialHandler, 0, 204, 21);
        materialSlot.setMaxStackSize(1);
        materialSlot.setChangeListener(() -> {
            if (!holder.isRemote()) {
                setMaterial(held, ResearchMaterials.getItemId(materialHandler.getStackInSlot(0)));
            }
        });
        materialSlot.setBackground(GuiTextures.SLOT);
        ui.widget(materialSlot);

        for (int i = 0; i < ResearchMaterials.PROPERTY_COUNT; i++) {
            final int index = i;
            int y = 44 + i * 22;
            LabelWidget label = new LabelWidget(7, y + 6, ResearchMaterials.propertyName(i));
            label.setDropShadow(false);
            label.setTextColor(0x404040);
            ui.widget(label);
            ui.widget(new IntInputWidget(106, y, 116, 20,
                    () -> getValue(held, index),
                    value -> setValue(held, index, value))
                    .setMin(ResearchMaterials.MIN_VALUE)
                    .setMax(ResearchMaterials.MAX_VALUE));
        }

        ui.widget(UITemplate.bindPlayerInventory(entityPlayer.getInventory(), GuiTextures.SLOT, 34, 162, true));
        return ui;
    }
}
