package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.sun;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

@SuppressWarnings("removal")
public class SunAccess {

    public static final ResourceLocation SUN = new ResourceLocation("gregecore", "sun");
    public static final ResourceLocation SUN_ORBIT = new ResourceLocation("gregecore", "sun_orbit");
    public static final ResourceLocation MERCURY_ORBIT = new ResourceLocation("ad_astra", "mercury_orbit");
    public static final String UNLOCK_TAG = "GregESunUnlocked";

    public static boolean isSun(ResourceLocation dimension) {
        return SUN.equals(dimension) || SUN_ORBIT.equals(dimension);
    }

    public static boolean isUnlocked(Player player) {
        return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getBoolean(UNLOCK_TAG);
    }

    public static void unlock(Player player) {
        CompoundTag data = player.getPersistentData();
        CompoundTag persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        persisted.putBoolean(UNLOCK_TAG, true);
        data.put(Player.PERSISTED_NBT_TAG, persisted);
    }

    public static String disabledPlanetsFor(Player player, String disabled) {
        if (isUnlocked(player)) return disabled;
        String sun = SUN.toString();
        if (disabled == null || disabled.isBlank()) return sun;
        return disabled + "," + sun;
    }
}
