package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible;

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
