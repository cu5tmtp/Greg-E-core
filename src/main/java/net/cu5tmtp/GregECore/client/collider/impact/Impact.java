package net.cu5tmtp.GregECore.client.collider.impact;

import net.cu5tmtp.GregECore.client.collider.EffectCanvas;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.collider.ColliderFlight.Ending;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public abstract class Impact {

    protected static final float[] WHITE = {1.0F, 1.0F, 1.0F};

    protected final Vec3 center;
    private final double startedAt;
    private final float life;

    protected Impact(Vec3 center, double startedAt, float life) {
        this.center = center;
        this.startedAt = startedAt;
        this.life = life;
    }

    @Nullable
    public static Impact create(Ending ending, ClientLevel level, Vec3 center, Vec3 direction, int speed, double now) {
        RandomSource random = RandomSource.create();
        return switch (ending) {
            case HIT -> new HitImpact(center, direction, random, now);
            case TOO_SLOW -> new CrumbleImpact(level, center, random, now);
            case TOO_FAST, WRONG_ITEM -> new BlastImpact(center, direction, speed, random, now);
            case BURST -> new BurstImpact(level, center, direction, speed, random, now);
            case CANCELLED -> null;
        };
    }

    public boolean isOver(double now) {
        return now - startedAt > life;
    }

    public void render(EffectCanvas canvas, double now) {
        float age = (float) (now - startedAt);
        if (age <= life) {
            renderAt(canvas, age);
        }
    }

    protected abstract void renderAt(EffectCanvas canvas, float age);

    protected static float fade(float age, float from, float to) {
        return Mth.clamp((to - age) / (to - from), 0, 1);
    }

    protected static Vec3 randomDirection(RandomSource random) {
        double y = random.nextDouble() * 2 - 1;
        double angle = random.nextDouble() * Math.PI * 2;
        double flat = Math.sqrt(1 - y * y);
        return new Vec3(Math.cos(angle) * flat, y, Math.sin(angle) * flat);
    }

    protected static double between(RandomSource random, double from, double to) {
        return from + random.nextDouble() * (to - from);
    }
}
