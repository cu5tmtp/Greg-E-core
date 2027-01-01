package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider;

import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class ColliderCurve {

    public static final int MAX_SPEED = 99;
    public static final int MIN_REACH = 3;
    public static final int MAX_REACH = 20;

    private static final int SMOOTHING = 3;
    private static final double TOLERANCE = 0.2;
    private static final double TINY_DIAMETER = 1;
    private static final double[] DIAMETERS = {0, 14, 21, 32, 42, 62};
    private static final int[] SPEEDS = {0, 30, 50, 75, 90, MAX_SPEED};

    private ColliderCurve() {}

    public static int speedFor(double diameter) {
        for (int i = 1; i < DIAMETERS.length; i++) {
            if (diameter <= DIAMETERS[i]) {
                double part = (diameter - DIAMETERS[i - 1]) / (DIAMETERS[i] - DIAMETERS[i - 1]);
                return (int) (SPEEDS[i - 1] + part * (SPEEDS[i] - SPEEDS[i - 1]));
            }
        }
        return MAX_SPEED;
    }

    public static int[] limits(List<BlockPos> path, boolean closed) {
        int[] kept = withoutCorners(path, closed);
        int count = kept.length;
        double[] x = new double[count];
        double[] z = new double[count];
        boolean[] known = new boolean[count];
        for (int i = 0; i < count; i++) {
            known[i] = closed || i >= SMOOTHING && i + SMOOTHING < count;
            if (!known[i]) {
                continue;
            }
            for (int offset = -SMOOTHING; offset <= SMOOTHING; offset++) {
                BlockPos pos = path.get(kept[Math.floorMod(i + offset, count)]);
                x[i] += pos.getX();
                z[i] += pos.getZ();
            }
            x[i] /= 2 * SMOOTHING + 1;
            z[i] /= 2 * SMOOTHING + 1;
        }
        int[] limits = new int[path.size()];
        if (closed && count < 4 * MIN_REACH) {
            Arrays.fill(limits, speedFor(TINY_DIAMETER));
            return limits;
        }
        Arrays.fill(limits, MAX_SPEED);
        for (int i = 0; i < count; i++) {
            int limit = speedFor(diameterAt(x, z, known, i, closed));
            int end = i + 1 < count ? kept[i + 1] : path.size();
            for (int index = kept[i]; index < end; index++) {
                limits[index] = limit;
            }
        }
        if (count > 0) {
            Arrays.fill(limits, 0, kept[0], limits[kept[0]]);
        }
        return limits;
    }

    private static double diameterAt(double[] x, double[] z, boolean[] known, int center, boolean closed) {
        int count = x.length;
        double smallest = Double.MAX_VALUE;
        if (!known[center]) {
            return smallest;
        }
        for (int reach = MIN_REACH; reach <= MAX_REACH; reach++) {
            int before = center - reach;
            int after = center + reach;
            if (closed) {
                if (4 * reach > count) {
                    break;
                }
                before = Math.floorMod(before, count);
                after = Math.floorMod(after, count);
            } else if (before < 0 || after >= count || !known[before] || !known[after]) {
                break;
            }
            double chordX = x[after] - x[before];
            double chordZ = z[after] - z[before];
            double chord = Math.sqrt(chordX * chordX + chordZ * chordZ);
            if (chord < 0.5) {
                return TINY_DIAMETER;
            }
            double height = Math.abs(chordX * (z[center] - z[before]) - chordZ * (x[center] - x[before])) / chord - TOLERANCE;
            if (height > 0) {
                smallest = Math.min(smallest, chord * chord / (4 * height) + height);
            }
        }
        return smallest;
    }

    private static int[] withoutCorners(List<BlockPos> path, boolean closed) {
        int size = path.size();
        List<Integer> kept = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            BlockPos previous = !kept.isEmpty() ? path.get(kept.get(kept.size() - 1)) : closed ? path.get(size - 1) : null;
            BlockPos next = closed || i + 1 < size ? path.get((i + 1) % size) : null;
            boolean corner = previous != null && next != null && Math.abs(previous.getX() - next.getX()) == 1 &&
                    Math.abs(previous.getZ() - next.getZ()) == 1;
            if (!corner) {
                kept.add(i);
            }
        }
        return kept.stream().mapToInt(Integer::intValue).toArray();
    }
}
