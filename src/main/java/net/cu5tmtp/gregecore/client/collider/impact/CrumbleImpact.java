package net.cu5tmtp.gregecore.client.collider.impact;

import net.cu5tmtp.gregecore.client.collider.EffectCanvas;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

final class CrumbleImpact extends Impact {

    private static final float[] PALE = {0.72F, 0.75F, 0.8F};
    private static final float[] ASH = {0.2F, 0.21F, 0.23F};
    private static final int SPARKS = 60;
    private static final int SMOKE = 10;
    private static final float FLASH_TIME = 7;
    private static final float LIFE = 50;

    private final Sparks sparks;

    CrumbleImpact(ClientLevel level, Vec3 center, RandomSource random, double now) {
        super(center, now, LIFE);
        sparks = new Sparks(level);
        for (int i = 0; i < SPARKS; i++) {
            Vec3 aim = randomDirection(random);
            Vec3 velocity = aim.multiply(0.1, 0.07, 0.1).add(0, 0.06, 0).scale(between(random, 0.5, 1.6));
            sparks.add(center.add(aim.scale(0.5)), velocity, (float) between(random, 26, LIFE), (float) between(random, 0.06, 0.13));
        }
        for (int i = 0; i < SMOKE; i++) {
            Vec3 start = center.add(randomDirection(random).scale(0.5));
            level.addParticle(ParticleTypes.SMOKE, start.x, start.y, start.z, 0, 0.02, 0);
        }
    }

    @Override
    protected void renderAt(EffectCanvas canvas, float age) {
        float flash = fade(age, 0, FLASH_TIME);
        if (flash > 0) {
            canvas.disc(center, 1.3F, PALE, flash * 0.6F);
        }
        sparks.render(canvas, age, PALE, ASH, false);
    }
}
