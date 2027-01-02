package net.cu5tmtp.gregecore.machine.multiblock.kadath.crucible.dream;

import net.minecraft.world.item.ItemStack;

public record DreamAlloy(String id, ItemStack item, int ring, double x, double y, double radius) {

    public boolean contains(double px, double py) {
        return Math.hypot(px - x, py - y) <= radius;
    }
}
