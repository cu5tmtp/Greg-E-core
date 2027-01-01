package net.cu5tmtp.GregECore.client.collider;

import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.collider.ColliderFlight;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.collider.ColliderFlight.Ending;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderCurve;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderLinks;
import net.cu5tmtp.GregECore.network.ProjectilePacket;
import net.cu5tmtp.GregECore.network.ProjectilePacket.Hop;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

final class ProjectileTrail {

    private static final float[] SLOW = {0.45F, 0.85F, 1.0F};
    private static final float[] FAST = {0.95F, 0.97F, 1.0F};
    private static final float HALO = 1.1F;
    private static final double PART_STEP = 0.32;
    private static final double DELAY = 1.5;
    private static final double CORRECTION = 0.2;
    private static final double MAX_INTERVAL = 5;
    private static final double BASE_LENGTH = 3;
    private static final double LENGTH_PER_SPEED = 0.09;
    private static final double DIRECTION_REACH = 3;

    record Point(BlockPos pos, double distance, int strain) {}

    private final List<Point> points = new ArrayList<>();
    private double target;
    private double head;
    private double tail;
    private double pace;
    private double interval = 1;
    private double receivedAt = Double.NaN;
    private double advancedAt = Double.NaN;
    private int speed;
    @Nullable
    private Ending ending;
    private boolean landed;

    ProjectileTrail(BlockPos start) {
        points.add(new Point(start, 0, 0));
    }

    boolean hasEnded() {
        return ending != null;
    }

    boolean hasArrived() {
        return hasEnded() && head >= target;
    }

    boolean land() {
        if (landed || !hasArrived()) {
            return false;
        }
        landed = true;
        return true;
    }

    boolean isGone() {
        return landed && tail >= target;
    }

    void finish() {
        ending = Ending.CANCELLED;
    }

    Ending getEnding() {
        return ending;
    }

    int getSpeed() {
        return speed;
    }

    float getHeat() {
        return speed / (float) ColliderCurve.MAX_SPEED;
    }

    boolean follow(ProjectilePacket packet, double now) {
        int last = points.size() - 1;
        int from = points.get(last).pos().equals(packet.from()) ? last : last - 1;
        if (from < 0 || !points.get(from).pos().equals(packet.from())) {
            return false;
        }
        Point end = points.get(from);
        if (!packet.hops().isEmpty()) {
            points.subList(from + 1, points.size()).clear();
        }
        for (Hop hop : packet.hops()) {
            end = new Point(ColliderLinks.relative(end.pos(), hop.heading()),
                    end.distance() + ColliderFlight.getLength(hop.heading()), hop.strain());
            points.add(end);
        }
        target = end.distance() - packet.rest();
        speed = packet.speed();
        pace = ColliderFlight.getPace(speed);
        ending = packet.ending();
        double passed = now - receivedAt;
        if (passed < MAX_INTERVAL) {
            interval += (Mth.clamp(passed, 0.2, MAX_INTERVAL) - interval) * 0.1;
        }
        receivedAt = now;
        return true;
    }

    List<Point> advance(double now) {
        double passed = Double.isNaN(advancedAt) ? 0 : Mth.clamp(now - advancedAt, 0, MAX_INTERVAL);
        advancedAt = now;
        double move = pace / interval;
        double expected = target - pace * DELAY + move * Math.min(now - receivedAt, DELAY * interval);
        double moved = head + move * passed;
        double before = head;
        head = Mth.clamp(moved + (expected - moved) * (1 - Math.pow(1 - CORRECTION, passed)), head, Math.max(head, target));
        tail = Math.max(hasEnded() ? tail + move * passed : tail, head - BASE_LENGTH - speed * LENGTH_PER_SPEED);
        List<Point> reached = points.stream().filter(point -> point.distance() > before && point.distance() <= head).toList();
        while (points.size() > 2 && points.get(1).distance() < tail) {
            points.remove(0);
        }
        return reached;
    }

    void render(EffectCanvas canvas) {
        float[] color = RenderMath.mix(SLOW, FAST, getHeat());
        int parts = Mth.ceil((head - tail) / PART_STEP);
        for (int part = 0; part < parts; part++) {
            float strength = 1.0F - (float) part / parts;
            canvas.box(at(head - part * PART_STEP), 0.05F + 0.13F * strength, color, 0.75F * strength * strength);
        }
        if (!hasArrived()) {
            canvas.disc(at(head), HALO, color, 0.5F + 0.3F * getHeat());
        }
    }

    Vec3 getEnd() {
        return at(target);
    }

    Vec3 getDirection() {
        return getDirection(target);
    }

    Vec3 getDirection(double distance) {
        return at(distance).subtract(at(distance - DIRECTION_REACH)).normalize();
    }

    private Vec3 at(double distance) {
        for (int i = points.size() - 1; i > 0; i--) {
            Point from = points.get(i - 1);
            if (distance >= from.distance()) {
                Point to = points.get(i);
                double part = Math.min(1, (distance - from.distance()) / (to.distance() - from.distance()));
                return Vec3.atCenterOf(from.pos()).lerp(Vec3.atCenterOf(to.pos()), part);
            }
        }
        return Vec3.atCenterOf(points.get(0).pos());
    }
}
