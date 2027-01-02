package net.cu5tmtp.gregecore.client.collider.impact;

import net.cu5tmtp.gregecore.client.collider.EffectCanvas;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

final class HitImpact extends Impact {

    private static final float[] CHARGE = {0.45F, 0.9F, 1.0F};
    private static final int TRACKS = 26;
    private static final int TRACK_PARTS = 26;
    private static final int STREAMS = 18;
    private static final float CHARGE_TIME = 7;
    private static final float GROW_TIME = 9;
    private static final float FADE_START = 32;
    private static final float LIFE = 66;

    private record Track(Vec3[] points, float delay) {}

    private final List<Track> tracks = new ArrayList<>();
    private final List<Vec3> streams = new ArrayList<>();

    HitImpact(Vec3 center, Vec3 direction, RandomSource random, double now) {
        super(center, now, LIFE);
        for (int i = 0; i < TRACKS; i++) {
            Vec3 aim = randomDirection(random).multiply(1, 0.7, 1);
            if (i % 3 == 0) {
                aim = aim.scale(0.5).add(direction);
            }
            tracks.add(new Track(curl(center, aim.normalize(), random), random.nextFloat() * 4));
        }
        for (int i = 0; i < STREAMS; i++) {
            streams.add(randomDirection(random).scale(between(random, 1.8, 3)));
        }
    }

    private static Vec3[] curl(Vec3 center, Vec3 aim, RandomSource random) {
        double length = between(random, 2.8, 5.2);
        double bend = between(random, 0.2, 2.1) * (random.nextBoolean() ? 1 : -1);
        double step = length / (TRACK_PARTS - 1);
        double flat = Math.sqrt(aim.x * aim.x + aim.z * aim.z);
        double angle = Math.atan2(aim.z, aim.x);
        Vec3[] points = new Vec3[TRACK_PARTS];
        points[0] = center;
        for (int i = 1; i < TRACK_PARTS; i++) {
            double part = (double) i / TRACK_PARTS;
            angle += bend * step * (0.5 + 4 * part * part);
            points[i] = points[i - 1].add(Math.cos(angle) * flat * step, aim.y * step, Math.sin(angle) * flat * step);
        }
        return points;
    }

    @Override
    protected void renderAt(EffectCanvas canvas, float age) {
        if (age < CHARGE_TIME) {
            renderCharge(canvas, age / CHARGE_TIME);
            return;
        }
        float since = age - CHARGE_TIME;
        float flash = fade(since, 0, 9);
        if (flash > 0) {
            canvas.disc(center, 1.5F + 2.5F * flash, WHITE, flash);
            canvas.shell(center, 0.5F + 3.6F * (1 - flash), 0.55F, CHARGE, flash * 0.9F);
        }
        canvas.disc(center, 1.3F, CHARGE, 0.5F * fade(age, CHARGE_TIME, LIFE));
        float strength = fade(age, FADE_START, LIFE);
        for (Track track : tracks) {
            renderTrack(canvas, track, (since - track.delay) / GROW_TIME, strength);
        }
    }

    private void renderCharge(EffectCanvas canvas, float part) {
        canvas.disc(center, Mth.lerp(part, 3.2F, 0.7F), CHARGE, 0.15F + 0.75F * part);
        canvas.shell(center, Mth.lerp(part * part, 3, 0.4F), 0.4F, CHARGE, 0.7F * part);
        for (Vec3 stream : streams) {
            Vec3 tail = center.add(stream.scale(1 - part * part));
            canvas.line(tail, center.add(stream.scale((1 - part) * (1 - part) * 0.8)), 0.04F, CHARGE, 0, 0.9F * part);
        }
    }

    private static void renderTrack(EffectCanvas canvas, Track track, float grown, float strength) {
        if (grown <= 0 || strength <= 0) {
            return;
        }
        float eased = 1 - (1 - Math.min(1, grown)) * (1 - Math.min(1, grown));
        float shown = eased * (TRACK_PARTS - 1);
        int last = Math.min(Mth.floor(shown), TRACK_PARTS - 2);
        Vec3 tip = track.points[last].lerp(track.points[last + 1], shown - last);
        List<Vec3> curve = new ArrayList<>(List.of(track.points).subList(0, last + 1));
        curve.add(tip);
        canvas.curve(curve, 0.055F, EffectCanvas.ACCELERATION, strength, strength * (1 - 0.45F * eased));
        if (grown < 1) {
            canvas.disc(tip, 0.28F, WHITE, 0.9F);
        }
    }
}
