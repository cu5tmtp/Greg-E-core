package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible;

import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;

public final class DreamZones {

    public static final int RADIUS = 1000;
    public static final int RINGS = 4;
    public static final int RING_WIDTH = RADIUS / RINGS;
    public static final int CELL = 10;
    public static final int SIZE = 2 * RADIUS / CELL;

    private static final int START_RADIUS = 100;
    private static final int ZONE_GAP = 12;
    private static final int RED_CLEARANCE = 15;
    private static final int TRIES = 60;
    private static final int[][] ZONES_PER_RING = {{2, 1, 0}, {3, 2, 3}, {3, 4, 5}, {3, 4, 8}};
    private static final DreamCell[] KINDS = {DreamCell.BRITTLE, DreamCell.BOILING, DreamCell.UNSTABLE};

    private final List<Zone> zones = new ArrayList<>();
    private final BitSet reachable;

    public record Zone(DreamCell kind, double x, double y, double radius, double phase, double drift) {

        private static final double WOBBLE = 1.28;

        private double edgeDistance(double px, double py) {
            double angle = Math.atan2(py - y, px - x);
            double edge = radius * (1 + 0.18 * Math.sin(3 * angle + phase) + 0.1 * Math.sin(5 * angle + phase * 2));
            return Math.hypot(px - x, py - y) - edge;
        }

        private boolean isNear(double px, double py, double margin) {
            double limit = reach() + margin;
            return (px - x) * (px - x) + (py - y) * (py - y) <= limit * limit;
        }

        private double reach() {
            return radius * WOBBLE;
        }
    }

    public DreamZones(long seed) {
        RandomSource random = RandomSource.create(seed);
        for (int kind = KINDS.length - 1; kind >= 0; kind--) {
            for (int ring = 0; ring < RINGS; ring++) {
                for (int i = 0; i < ZONES_PER_RING[ring][kind]; i++) {
                    addZone(random, KINDS[kind], ring);
                }
            }
        }
        reachable = findReachable();
    }

    private void addZone(RandomSource random, DreamCell kind, int ring) {
        for (int attempt = 0; attempt < TRIES; attempt++) {
            double radius = 45 + 15 * Math.min(ring, 2) + random.nextDouble() * 30;
            double distance = (ring + random.nextDouble()) * RING_WIDTH;
            double angle = random.nextDouble() * Math.PI * 2;
            Zone zone = new Zone(kind, Math.cos(angle) * distance, Math.sin(angle) * distance, radius,
                    random.nextDouble() * Math.PI * 2, random.nextDouble() * Math.PI * 2);
            if (fits(zone, distance)) {
                zones.add(zone);
                return;
            }
        }
    }

    private boolean fits(Zone zone, double distance) {
        if (distance - zone.reach() < START_RADIUS || distance + zone.radius() * 0.5 > RADIUS) {
            return false;
        }
        for (Zone other : zones) {
            if (Math.hypot(other.x() - zone.x(), other.y() - zone.y()) < other.reach() + zone.reach() + ZONE_GAP) {
                return false;
            }
        }
        return true;
    }

    @Nullable
    public Zone zoneAt(double x, double y) {
        for (Zone zone : zones) {
            if (zone.isNear(x, y, 0) && zone.edgeDistance(x, y) <= 0) {
                return zone;
            }
        }
        return null;
    }

    public DreamCell cellAt(double x, double y) {
        Zone zone = zoneAt(x, y);
        return zone == null ? DreamCell.CALM : zone.kind();
    }

    public boolean nearUnstable(double x, double y, double margin) {
        for (Zone zone : zones) {
            if (zone.kind() == DreamCell.UNSTABLE && zone.isNear(x, y, margin) && zone.edgeDistance(x, y) <= margin) {
                return true;
            }
        }
        return false;
    }

    public boolean isReachable(double x, double y) {
        int cell = cellIndex(x, y);
        return cell >= 0 && reachable.get(cell);
    }

    public static int cellIndex(double x, double y) {
        int column = (int) Math.floor((x + RADIUS) / CELL);
        int row = (int) Math.floor((y + RADIUS) / CELL);
        return column < 0 || row < 0 || column >= SIZE || row >= SIZE ? -1 : row * SIZE + column;
    }

    public static double cellX(int index) {
        return (index % SIZE + 0.5) * CELL - RADIUS;
    }

    public static double cellY(int index) {
        return (index / SIZE + 0.5) * CELL - RADIUS;
    }

    public static boolean isInside(double x, double y) {
        return Math.hypot(x, y) <= RADIUS;
    }

    private BitSet findReachable() {
        BitSet found = new BitSet(SIZE * SIZE);
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        int start = cellIndex(0, 0);
        found.set(start);
        queue.add(start);
        while (!queue.isEmpty()) {
            int cell = queue.poll();
            visit(cellX(cell) + CELL, cellY(cell), found, queue);
            visit(cellX(cell) - CELL, cellY(cell), found, queue);
            visit(cellX(cell), cellY(cell) + CELL, found, queue);
            visit(cellX(cell), cellY(cell) - CELL, found, queue);
        }
        return found;
    }

    private void visit(double x, double y, BitSet found, ArrayDeque<Integer> queue) {
        int cell = cellIndex(x, y);
        if (cell >= 0 && !found.get(cell) && Math.hypot(x, y) <= RADIUS - CELL && !nearUnstable(x, y, RED_CLEARANCE)) {
            found.set(cell);
            queue.add(cell);
        }
    }

    public static long mix(long z) {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }
}
