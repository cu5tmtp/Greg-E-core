package net.cu5tmtp.GregECore.client.collider.impact;

import net.cu5tmtp.GregECore.client.collider.EffectCanvas;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.List;

final class Sparks {

    private static final double DRAG = 0.93;
    private static final double GRAVITY = 0.035;
    private static final int FLOOR_DEPTH = 24;
    private static final float STREAK = 1.6F;

    private record Spark(Vec3 start, Vec3 velocity, double floor, float life, float width) {}

    private final List<Spark> sparks = new ArrayList<>();
    private final ClientLevel level;

    Sparks(ClientLevel level) {
        this.level = level;
    }

    void add(Vec3 start, Vec3 velocity, float life, float width) {
        Vec3 landing = start.add(velocity.scale(1 / (1 - DRAG) * 0.8));
        sparks.add(new Spark(start, velocity, findFloor(landing.x, start.y, landing.z), life, width));
    }

    private double findFloor(double x, double y, double z) {
        BlockPos.MutableBlockPos pos = BlockPos.containing(x, y, z).mutable();
        for (int i = 0; i < FLOOR_DEPTH; i++) {
            VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
            if (!shape.isEmpty() && pos.getY() + shape.max(Direction.Axis.Y) <= y) {
                return pos.getY() + shape.max(Direction.Axis.Y) + 0.03;
            }
            pos.move(0, -1, 0);
        }
        return Double.NEGATIVE_INFINITY;
    }

    private static Vec3 at(Spark spark, float age) {
        double slowed = (1 - Math.pow(DRAG, age)) / (1 - DRAG);
        double fall = GRAVITY * (age - slowed) / (1 - DRAG);
        Vec3 pos = spark.start.add(spark.velocity.scale(slowed));
        return new Vec3(pos.x, Math.max(spark.floor, pos.y - fall), pos.z);
    }

    void render(EffectCanvas canvas, float age, float[] young, float[] old, boolean glowing) {
        for (Spark spark : sparks) {
            float left = 1 - age / spark.life;
            if (left <= 0) {
                continue;
            }
            Vec3 head = at(spark, age);
            Vec3 tail = at(spark, Math.max(0, age - STREAK));
            if (head.distanceToSqr(tail) < 0.0025) {
                tail = head.add(0, 0.05, 0);
            }
            float[] color = RenderMath.mix(old, young, left);
            float alpha = Math.min(1, left * 2);
            if (glowing) {
                canvas.line(tail, head, spark.width, color, alpha * 0.2F, alpha);
            } else {
                canvas.streak(tail, head, spark.width, color, alpha * 0.4F, alpha);
            }
        }
    }
}
