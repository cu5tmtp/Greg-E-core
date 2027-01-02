package net.cu5tmtp.gregecore.client.collider.impact;

import net.cu5tmtp.gregecore.client.collider.EffectCanvas;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

final class BlastImpact extends Impact {

    private static final float[][] COLORS = {
            {1.0F, 0.55F, 0.1F}, {1.0F, 0.25F, 0.05F}, {1.0F, 0.8F, 0.25F}, {1.0F, 0.4F, 0.15F}
    };
    private static final float[] FIRE = {1.0F, 0.5F, 0.12F};
    private static final Vec3 EAST = new Vec3(1, 0, 0);
    private static final Vec3 SOUTH = new Vec3(0, 0, 1);
    private static final int RAYS = 46;
    private static final float FLASH_TIME = 8;
    private static final float WAVE_TIME = 16;
    private static final float GROW_TIME = 6;
    private static final float FADE_START = 12;
    private static final float LIFE = 46;

    private record Ray(Vec3 reach, float[] color, float width) {}

    private final List<Ray> rays = new ArrayList<>();
    private final float radius;

    BlastImpact(Vec3 center, Vec3 direction, int speed, RandomSource random, double now) {
        super(center, now, LIFE);
        radius = 3.5F + speed * 0.05F;
        for (int i = 0; i < RAYS; i++) {
            Vec3 aim = randomDirection(random).add(direction.scale(i % 4 == 0 ? 1.2 : 0.25)).normalize();
            rays.add(new Ray(aim.scale(radius * between(random, 0.7, 1.6)), COLORS[i % COLORS.length], (float) between(random, 0.03, 0.07)));
        }
    }

    @Override
    protected void renderAt(EffectCanvas canvas, float age) {
        float flash = fade(age, 0, FLASH_TIME);
        if (flash > 0) {
            canvas.disc(center, radius * (0.6F + 0.8F * (1 - flash)), FIRE, flash);
            canvas.disc(center, radius * 0.5F, WHITE, flash * flash);
        }
        if (age < WAVE_TIME) {
            float part = 1 - (1 - age / WAVE_TIME) * (1 - age / WAVE_TIME);
            float alpha = 1 - age / WAVE_TIME;
            canvas.shell(center, Mth.lerp(part, 0.5F, radius * 1.3F), 1.1F, FIRE, alpha * 0.8F);
            canvas.wave(center, EAST, SOUTH, Mth.lerp(part, 0.5F, radius * 1.8F), 1.6F, FIRE, alpha);
        }
        float grown = Math.min(1, age / GROW_TIME);
        float head = 1 - (1 - grown) * (1 - grown);
        float strength = fade(age, FADE_START, LIFE);
        float tail = 0.75F * (1 - strength);
        for (Ray ray : rays) {
            canvas.line(center.add(ray.reach.scale(tail * head)), center.add(ray.reach.scale(head)), ray.width, ray.color,
                    strength, strength * 0.35F);
        }
    }
}
