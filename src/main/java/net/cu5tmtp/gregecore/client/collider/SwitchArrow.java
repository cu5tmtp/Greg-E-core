package net.cu5tmtp.gregecore.client.collider;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

final class SwitchArrow {

    private static final float[] AMBER = {1.0F, 0.68F, 0.1F};
    private static final float[] SIDE = {0.72F, 0.4F, 0.03F};
    private static final float[] BRIGHT = {1.0F, 0.92F, 0.6F};
    private static final float[][] OUTLINE = {
            {-0.11F, -0.42F}, {0.11F, -0.42F}, {0.11F, 0.04F}, {0.3F, 0.04F}, {0.0F, 0.46F}, {-0.3F, 0.04F}, {-0.11F, 0.04F}
    };
    private static final float THICKNESS = 0.05F;
    private static final float HEIGHT = 0.74F;
    private static final float FLIP_TIME = 9;
    private static final double TURN_LEFT = 0.68;
    private static final double FADE_LEFT = 0.75;

    private final Vec3 center;
    private int heading;
    private double angle;
    private double flippedAt = Double.NEGATIVE_INFINITY;
    private double alpha;

    SwitchArrow(BlockPos pos, int heading) {
        center = Vec3.atCenterOf(pos);
        this.heading = heading;
        angle = heading * 45;
    }

    void turn(ClientLevel level, int direction, double now) {
        if (direction == heading) {
            return;
        }
        heading = direction;
        flippedAt = now;
        level.playLocalSound(center.x, center.y, center.z, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.7F, 1.7F, false);
    }

    void advance(boolean shown, double passed) {
        angle += Mth.wrapDegrees(heading * 45 - angle) * (1 - Math.pow(TURN_LEFT, passed));
        alpha += ((shown ? 1 : 0) - alpha) * (1 - Math.pow(FADE_LEFT, passed));
    }

    boolean isVisible() {
        return alpha > 0.02;
    }

    void render(EffectCanvas canvas, double now) {
        float flip = Math.max(0, 1 - (float) (now - flippedAt) / FLIP_TIME);
        float size = 1 + 0.3F * flip;
        double radians = Math.toRadians(angle);
        Vec3 forward = new Vec3(Math.sin(radians), 0, -Math.cos(radians)).scale(size);
        Vec3 right = new Vec3(-forward.z, 0, forward.x);
        Vec3 middle = center.add(0, HEIGHT + 0.04 * Math.sin(now * 0.12), 0);
        Vec3[] top = new Vec3[OUTLINE.length];
        Vec3[] bottom = new Vec3[OUTLINE.length];
        for (int i = 0; i < OUTLINE.length; i++) {
            Vec3 point = middle.add(right.scale(OUTLINE[i][0])).add(forward.scale(OUTLINE[i][1]));
            top[i] = point.add(0, THICKNESS, 0);
            bottom[i] = point.add(0, -THICKNESS, 0);
        }
        float opacity = (float) alpha;
        float[] face = flip > 0 ? BRIGHT : AMBER;
        for (Vec3[] side : new Vec3[][]{top, bottom}) {
            canvas.solid(side[0], side[1], side[2], side[6], face, opacity);
            canvas.solid(side[3], side[4], side[5], side[3], face, opacity);
        }
        for (int i = 0; i < OUTLINE.length; i++) {
            int next = (i + 1) % OUTLINE.length;
            canvas.solid(top[i], top[next], bottom[next], bottom[i], SIDE, opacity);
        }
        canvas.disc(middle, 0.85F * size, AMBER, opacity * (0.3F + 0.5F * flip));
    }
}
