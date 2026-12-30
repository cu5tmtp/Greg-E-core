package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.nidavellir;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

public final class InfinityArmor {

    public static final String STARFORGED_TAG = "GregEStarforged";

    private static final List<ResourceLocation> PIECES = List.of(
            ResourceLocation.parse("avaritia:infinity_helmet"),
            ResourceLocation.parse("avaritia:infinity_chestplate"),
            ResourceLocation.parse("avaritia:infinity_pants"),
            ResourceLocation.parse("avaritia:infinity_boots"));

    public static final int SLOTS = PIECES.size();

    private InfinityArmor() {
    }

    public static Item getPiece(int slot) {
        return ForgeRegistries.ITEMS.getValue(PIECES.get(slot));
    }

    public static boolean isPiece(int slot, ItemStack stack) {
        return !stack.isEmpty() && PIECES.get(slot).equals(ForgeRegistries.ITEMS.getKey(stack.getItem()));
    }

    public static boolean isStarforged(ItemStack stack) {
        return stack.getTag() != null && stack.getTag().getBoolean(STARFORGED_TAG);
    }

    public static ItemStack starforge(ItemStack stack) {
        ItemStack forged = stack.copy();
        forged.getOrCreateTag().putBoolean(STARFORGED_TAG, true);
        return forged;
    }
}
