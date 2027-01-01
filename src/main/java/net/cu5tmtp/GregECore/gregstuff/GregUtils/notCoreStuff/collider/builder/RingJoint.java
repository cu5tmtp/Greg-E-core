package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.builder;

import net.cu5tmtp.GregECore.block.collider.ColliderPipeType;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderCurve;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderLinks;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderPipes;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderTrack;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.builder.RingShape.Cell;
import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

record RingJoint(Cell exit, Cell entry, Cell outerCenter, int gap) {

    private static final int MIN_GAP = 2;
    private static final int MAX_GAP = 5;
    private static final int REACH = ColliderCurve.MAX_REACH + 5;

    private record Pair(int inner, int outer, boolean atLauncher) {}

    private record Candidate(RingJoint joint, int limit) {}

    private static final Map<Pair, Optional<RingJoint>> JOINTS = new ConcurrentHashMap<>();

    static Optional<RingJoint> between(int inner, int outer, boolean atLauncher) {
        return outer <= inner ? Optional.empty() : JOINTS.computeIfAbsent(new Pair(inner, outer, atLauncher), RingJoint::search);
    }

    List<Cell> connectors() {
        List<Cell> connectors = new ArrayList<>();
        for (int step = 1; step < gap; step++) {
            connectors.add(exit.plus(-2 * step, -2 * step));
        }
        return connectors;
    }

    private static Optional<RingJoint> search(Pair pair) {
        List<Candidate> candidates = new ArrayList<>();
        for (int gap = MIN_GAP; gap <= MAX_GAP; gap++) {
            for (int exitU : RingShape.flat(pair.inner())) {
                Cell exit = new Cell(exitU, RingShape.topRow(pair.inner()));
                Cell entry = exit.plus(-2 * gap, -2 * gap);
                for (int entryU : RingShape.flat(pair.outer())) {
                    Cell center = entry.plus(-entryU, -RingShape.topRow(pair.outer()));
                    RingJoint joint = new RingJoint(exit, entry, center, gap);
                    candidates.add(new Candidate(joint, joint.findLimit(pair)));
                }
            }
        }
        candidates.sort(Comparator.comparingInt(candidate -> -candidate.limit()));
        for (Candidate candidate : candidates) {
            if (candidate.joint().isPossible(pair)) {
                return Optional.of(candidate.joint());
            }
        }
        return Optional.empty();
    }

    private int findLimit(Pair pair) {
        List<Cell> inner = RingShape.ring(pair.inner());
        List<Cell> outer = RingShape.ring(pair.outer());
        List<BlockPos> path = new ArrayList<>();
        int from = inner.indexOf(exit);
        for (int i = REACH; i >= 0; i--) {
            path.add(toPos(inner.get(Math.floorMod(from - i, inner.size())), pair));
        }
        for (Cell cell : connectors()) {
            path.add(toPos(cell, pair));
        }
        int to = outer.indexOf(entry.plus(-outerCenter.u(), -outerCenter.v()));
        for (int i = 0; i <= REACH; i++) {
            path.add(toPos(outer.get((to + i) % outer.size()).plus(outerCenter), pair));
        }
        int smallest = ColliderCurve.MAX_SPEED;
        for (int limit : ColliderCurve.limits(path, false)) {
            smallest = Math.min(smallest, limit);
        }
        return smallest;
    }

    private boolean isPossible(Pair pair) {
        Map<BlockPos, ColliderPipeType> pipes = new HashMap<>();
        for (Cell cell : RingShape.ring(pair.inner())) {
            pipes.put(toPos(cell, pair), ColliderPipeType.BEAM);
        }
        for (Cell cell : RingShape.ring(pair.outer())) {
            Cell placed = cell.plus(outerCenter);
            if (pipes.put(toPos(placed, pair), ColliderPipeType.BEAM) != null ||
                    pair.atLauncher() && LauncherRoom.contains(placed.plus(RingShape.tunnel(pair.inner()).opposite()))) {
                return false;
            }
        }
        for (Cell cell : connectors()) {
            if (pipes.put(toPos(cell, pair), ColliderPipeType.BEAM) != null) {
                return false;
            }
        }
        pipes.put(toPos(exit, pair), ColliderPipeType.SWITCH);
        pipes.put(toPos(entry, pair), ColliderPipeType.SWITCH);
        ColliderPipes view = pipes::get;
        for (Map.Entry<BlockPos, ColliderPipeType> pipe : pipes.entrySet()) {
            int links = ColliderLinks.scan(view, pipe.getKey(), pipe.getValue());
            int expected = pipe.getValue() == ColliderPipeType.SWITCH ? 3 : 2;
            if (Integer.bitCount(links) != expected || ColliderTrack.findProblem(pipe.getValue(), links) != null) {
                return false;
            }
        }
        return true;
    }

    private static BlockPos toPos(Cell cell, Pair pair) {
        return new BlockPos(cell.u() + pair.inner() - 1 >> 1, 0, cell.v() + pair.inner() - 1 >> 1);
    }
}
