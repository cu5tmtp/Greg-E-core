package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.List;

public final class DreamMelt {

    public static final double UNITS_PER_MB = 20.0 / 144.0;

    private static final double BRITTLE_FACTOR = 0.5;
    private static final double DRIFT_FACTOR = 0.3;
    private static final double TRAIL_STEP = 12;

    private double x;
    private double y;
    private int poured;
    private int sampled;
    private final List<Step> steps = new ArrayList<>();
    private final List<Integer> trail = new ArrayList<>();

    public enum Outcome {
        MOVED,
        EDGE,
        LOST
    }

    public record Step(String metal, int amount) {

        public static ListTag save(List<Step> steps) {
            ListTag list = new ListTag();
            for (Step step : steps) {
                CompoundTag tag = new CompoundTag();
                tag.putString("Metal", step.metal());
                tag.putInt("Amount", step.amount());
                list.add(tag);
            }
            return list;
        }

        public static List<Step> load(ListTag list) {
            List<Step> steps = new ArrayList<>();
            for (int i = 0; i < list.size(); i++) {
                CompoundTag tag = list.getCompound(i);
                steps.add(new Step(tag.getString("Metal"), tag.getInt("Amount")));
            }
            return steps;
        }
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public int poured() {
        return poured;
    }

    public int volume() {
        return poured + sampled;
    }

    public boolean isEmpty() {
        return volume() == 0;
    }

    public List<Step> steps() {
        return steps;
    }

    public int[] trail() {
        return trail.stream().mapToInt(Integer::intValue).toArray();
    }

    public void addSample(int amount) {
        sampled += amount;
    }

    public void clear() {
        x = 0;
        y = 0;
        poured = 0;
        sampled = 0;
        steps.clear();
        trail.clear();
    }

    public Outcome pour(DreamZones zones, DreamMetal metal) {
        DreamZones.Zone zone = zones.zoneAt(x, y);
        DreamCell cell = zone == null ? DreamCell.CALM : zone.kind();
        double move = cell == DreamCell.BRITTLE ? UNITS_PER_MB * BRITTLE_FACTOR : UNITS_PER_MB;
        double nextX = x + metal.dx() * move;
        double nextY = y + metal.dy() * move;
        if (cell == DreamCell.BOILING) {
            nextX += Math.cos(zone.drift()) * UNITS_PER_MB * DRIFT_FACTOR;
            nextY += Math.sin(zone.drift()) * UNITS_PER_MB * DRIFT_FACTOR;
        }
        if (!DreamZones.isInside(nextX, nextY)) {
            return Outcome.EDGE;
        }
        x = nextX;
        y = nextY;
        poured++;
        addStep(metal.id());
        addTrail();
        return zones.cellAt(x, y) == DreamCell.UNSTABLE ? Outcome.LOST : Outcome.MOVED;
    }

    private void addStep(String metal) {
        int last = steps.size() - 1;
        if (last >= 0 && steps.get(last).metal().equals(metal)) {
            steps.set(last, new Step(metal, steps.get(last).amount() + 1));
        } else {
            steps.add(new Step(metal, 1));
        }
    }

    private void addTrail() {
        int size = trail.size();
        double lastX = size == 0 ? 0 : trail.get(size - 2);
        double lastY = size == 0 ? 0 : trail.get(size - 1);
        if (Math.hypot(x - lastX, y - lastY) >= TRAIL_STEP) {
            trail.add((int) Math.round(x));
            trail.add((int) Math.round(y));
        }
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putDouble("X", x);
        tag.putDouble("Y", y);
        tag.putInt("Poured", poured);
        tag.putInt("Sampled", sampled);
        tag.put("Steps", Step.save(steps));
        tag.putIntArray("Trail", trail());
        return tag;
    }

    public void load(CompoundTag tag) {
        clear();
        x = tag.getDouble("X");
        y = tag.getDouble("Y");
        poured = tag.getInt("Poured");
        sampled = tag.getInt("Sampled");
        steps.addAll(Step.load(tag.getList("Steps", Tag.TAG_COMPOUND)));
        int[] points = tag.getIntArray("Trail");
        for (int i = 0; i + 1 < points.length; i += 2) {
            trail.add(points[i]);
            trail.add(points[i + 1]);
        }
    }
}
