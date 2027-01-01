package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.builder;

import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderCurve;
import net.minecraft.util.Mth;

public record RingSettings(int diameter, int accelerators, int targets, int leaveSpeed) {

    public static final int MIN_DIAMETER = 9;
    public static final int MAX_DIAMETER = 101;
    public static final int MAX_ACCELERATORS = 300;
    public static final int MAX_TARGETS = 9;

    public RingSettings {
        diameter = Mth.clamp(diameter, 1, MAX_DIAMETER);
        accelerators = Mth.clamp(accelerators, 1, MAX_ACCELERATORS);
        targets = Mth.clamp(targets, 0, MAX_TARGETS);
        leaveSpeed = Mth.clamp(leaveSpeed, 1, ColliderCurve.MAX_SPEED);
    }

    public RingSettings withDiameter(int value) {
        return new RingSettings(value, accelerators, targets, leaveSpeed);
    }

    public RingSettings withAccelerators(int value) {
        return new RingSettings(diameter, value, targets, leaveSpeed);
    }

    public RingSettings withTargets(int value) {
        return new RingSettings(diameter, accelerators, value, leaveSpeed);
    }

    public RingSettings withLeaveSpeed(int value) {
        return new RingSettings(diameter, accelerators, targets, value);
    }
}
