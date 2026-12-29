package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common;

import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.pattern.util.RelativeDirection;
import net.minecraft.core.Direction;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public record Axes(Direction right, Direction up, Direction back) {

    public static Axes of(WorkableElectricMultiblockMachine machine) {
        var front = machine.getFrontFacing();
        var upwards = machine.getUpwardsFacing();
        var flipped = machine.isFlipped();
        return new Axes(RelativeDirection.RIGHT.getRelative(front, upwards, flipped),
                RelativeDirection.UP.getRelative(front, upwards, flipped),
                RelativeDirection.BACK.getRelative(front, upwards, flipped));
    }

    public Vector3f direction(float x, float y, float z) {
        return new Vector3f(right.getStepX() * x + up.getStepX() * y + back.getStepX() * z,
                right.getStepY() * x + up.getStepY() * y + back.getStepY() * z,
                right.getStepZ() * x + up.getStepZ() * y + back.getStepZ() * z);
    }

    public Vector3f at(float x, float y, float z) {
        return direction(x, y, z).add(0.5F, 0.5F, 0.5F);
    }

    public Matrix4f matrix() {
        return new Matrix4f(
                right.getStepX(), right.getStepY(), right.getStepZ(), 0.0F,
                up.getStepX(), up.getStepY(), up.getStepZ(), 0.0F,
                back.getStepX(), back.getStepY(), back.getStepZ(), 0.0F,
                0.5F, 0.5F, 0.5F, 1.0F);
    }
}
