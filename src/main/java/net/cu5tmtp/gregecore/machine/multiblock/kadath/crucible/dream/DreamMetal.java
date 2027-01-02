package net.cu5tmtp.gregecore.machine.multiblock.kadath.crucible.dream;

import net.minecraft.world.level.material.Fluid;

import java.util.List;

public record DreamMetal(String id, List<Fluid> fluids, int color, double angle) {

    public double dx() {
        return Math.cos(angle);
    }

    public double dy() {
        return Math.sin(angle);
    }
}
