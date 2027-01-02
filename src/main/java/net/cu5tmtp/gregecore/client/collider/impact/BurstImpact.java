package net.cu5tmtp.gregecore.client.collider.impact;

import net.cu5tmtp.gregecore.client.collider.EffectCanvas;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

final class BurstImpact extends Impact {

    private static final float[] FRESH = {1.0F, 0.85F, 0.45F};
    private static final float[] COOLED = {0.85F, 0.16F, 0.03F};
    private static final float[] FIRE = {1.0F, 0.45F, 0.1F};
    private static final float[] ESCAPE = {0.8F, 0.95F, 1.0F};
    private static final int SPARKS = 90;
    private static final double SPREAD = 0.3;
    private static final float FLASH_TIME = 8;
    private static final float ESCAPE_TIME = 8;
    private static final float ESCAPE_FADE = 24;
    private static final float LIFE = 52;

    private final Sparks sparks;
    private final Vec3 escape;

    BurstImpact(ClientLevel level, Vec3 center, Vec3 direction, int speed, RandomSource random, double now) {
        super(center, now, LIFE);
        sparks = new Sparks(level);
        double force = 0.3 + speed * 0.007;
        escape = direction.scale(5 + speed * 0.12);
        for (int i = 0; i < SPARKS; i++) {
            Vec3 velocity = direction.add(randomDirection(random).scale(SPREAD * random.nextDouble())).scale(force * between(random, 0.25, 1.5));
            sparks.add(center, velocity, (float) between(random, 18, LIFE), (float) between(random, 0.03, 0.08));
        }
    }

    @Override
    protected void renderAt(EffectCanvas canvas, float age) {
        float flash = fade(age, 0, FLASH_TIME);
        if (flash > 0) {
            canvas.disc(center, 2.4F, FIRE, flash);
            canvas.shell(center, 0.4F + 2.2F * (1 - flash), 0.5F, FIRE, flash * 0.8F);
        }
        float left = fade(age, ESCAPE_TIME, ESCAPE_FADE);
        if (left > 0) {
            float head = Math.min(1, age / ESCAPE_TIME);
            Vec3 tip = center.add(escape.scale(head));
            canvas.line(center.add(escape.scale(Math.max(0, head - 0.5))), tip, 0.09F, ESCAPE, 0, left);
            canvas.disc(tip, 0.9F, ESCAPE, left * 0.8F);
        }
        sparks.render(canvas, age, FRESH, COOLED, true);
    }
}
