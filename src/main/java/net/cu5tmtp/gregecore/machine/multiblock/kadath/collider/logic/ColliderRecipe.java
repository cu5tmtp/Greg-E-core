package net.cu5tmtp.gregecore.machine.multiblock.kadath.collider.logic;

import net.cu5tmtp.gregecore.machine.multiblock.kadath.collider.track.ColliderCurve;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public final class ColliderRecipe {

    public static final String TARGET_KEY = "target";
    public static final String SPEED_KEY = "speed";
    public static final int SPEED_WINDOW = 5;

    private ColliderRecipe() {}

    public static boolean isValid(CompoundTag data) {
        return getTarget(data) != Items.AIR && getMaxSpeed(data) > 0 &&
                getMinSpeed(data) <= ColliderCurve.MAX_SPEED;
    }

    public static Item getTarget(CompoundTag data) {
        ResourceLocation id = ResourceLocation.tryParse(data.getString(TARGET_KEY));
        return id == null ? Items.AIR : BuiltInRegistries.ITEM.get(id);
    }

    public static int getMaxSpeed(CompoundTag data) {
        if (data.contains(SPEED_KEY, Tag.TAG_STRING)) {
            try {
                return Integer.parseInt(data.getString(SPEED_KEY).trim());
            } catch (NumberFormatException exception) {
                return 0;
            }
        }
        return data.getInt(SPEED_KEY);
    }

    public static int getMinSpeed(CompoundTag data) {
        return Math.max(0, getMaxSpeed(data) - SPEED_WINDOW);
    }
}
