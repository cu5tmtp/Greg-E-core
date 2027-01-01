package net.cu5tmtp.GregECore.client.collider;

import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.collider.ColliderFlight;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderLinks;
import net.cu5tmtp.GregECore.network.ProjectilePacket;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

final class ProjectileTrail {

    private static final double DELAY = 1.5;
    private static final double CORRECTION = 0.2;
    private static final double MAX_INTERVAL = 5;
    private static final double BASE_LENGTH = 3;
    private static final double LENGTH_PER_SPEED = 0.09;

    private record Point(BlockPos pos, double distance) {}

    private final List<Point> points = new ArrayList<>();
    private double target;
    private double head;
    private double tail;
    private double pace;
    private double interval = 1;
    private double receivedAt = Double.NaN;
    private double advancedAt = Double.NaN;
    private int speed;
    private boolean ended;

    ProjectileTrail(BlockPos start) {
        points.add(new Point(start, 0));
    }

    boolean hasEnded() {
        return ended;
    }

    boolean isGone() {
        return ended && tail >= target;
    }

    void finish() {
        ended = true;
    }

    boolean follow(ProjectilePacket packet, double now) {
        int last = points.size() - 1;
        int from = points.get(last).pos().equals(packet.from()) ? last : last - 1;
        if (from < 0 || !points.get(from).pos().equals(packet.from())) {
            return false;
        }
        Point end = points.get(from);
        if (packet.headings().length > 0) {
            points.subList(from + 1, points.size()).clear();
        }
        for (byte heading : packet.headings()) {
            end = new Point(ColliderLinks.relative(end.pos(), heading), end.distance() + ColliderFlight.getLength(heading));
            points.add(end);
        }
        target = end.distance() - packet.rest();
        speed = packet.speed();
        pace = ColliderFlight.getPace(speed);
        ended = packet.ended();
        double passed = now - receivedAt;
        if (passed < MAX_INTERVAL) {
            interval += (Mth.clamp(passed, 0.2, MAX_INTERVAL) - interval) * 0.1;
        }
        receivedAt = now;
        return true;
    }

    void advance(double now) {
        double passed = Double.isNaN(advancedAt) ? 0 : Mth.clamp(now - advancedAt, 0, MAX_INTERVAL);
        advancedAt = now;
        double move = pace / interval;
        double expected = target - pace * DELAY + move * Math.min(now - receivedAt, DELAY * interval);
        double moved = head + move * passed;
        head = Mth.clamp(moved + (expected - moved) * (1 - Math.pow(1 - CORRECTION, passed)), head, Math.max(head, target));
        tail = Math.max(ended ? tail + move * passed : tail, head - BASE_LENGTH - speed * LENGTH_PER_SPEED);
        while (points.size() > 2 && points.get(1).distance() < tail) {
            points.remove(0);
        }
    }

    double getHead() {
        return head;
    }

    double getLength() {
        return head - tail;
    }

    float getHeat() {
        return speed / 99F;
    }

    Vec3 at(double distance) {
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
