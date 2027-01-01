package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.builder;

import net.cu5tmtp.GregECore.block.collider.ColliderPipeType;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderTrack;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.builder.RingShape.Cell;
import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class TrackPlan {

    public enum Problem {
        RING_TOO_SMALL,
        TOO_MANY_PIPES,
        IMPOSSIBLE
    }

    public record Failure(Problem problem, int ring, int value) {}

    public record Limits(List<Integer> rings, List<Integer> exits) {}

    private final ColliderTrack.Step start;
    private final Map<BlockPos, ColliderPipeType> pipes = new LinkedHashMap<>();
    private final Map<BlockPos, Integer> exitSpeeds = new LinkedHashMap<>();
    private final List<List<BlockPos>> lines = new ArrayList<>();
    private Limits limits = new Limits(List.of(), List.of());
    private int width;
    @Nullable
    private Failure failure;

    private TrackPlan(ColliderTrack.Step start) {
        this.start = start;
    }

    public static TrackPlan create(TrackSettings settings, BlockPos tunnel, int heading) {
        TrackPlan plan = new TrackPlan(new ColliderTrack.Step(tunnel.immutable(), heading));
        Map<Cell, ColliderPipeType> cells = new LinkedHashMap<>();
        Map<Cell, Integer> speeds = new LinkedHashMap<>();
        List<List<Cell>> cellLines = new ArrayList<>();
        plan.failure = layOut(settings, cells, speeds, cellLines);
        if (plan.failure != null) {
            return plan;
        }
        int quarters = Math.floorMod(2 - heading, 8) / 2;
        cells.forEach((cell, type) -> plan.pipes.put(toPos(cell, tunnel, quarters), type));
        speeds.forEach((cell, speed) -> plan.exitSpeeds.put(toPos(cell, tunnel, quarters), speed));
        for (List<Cell> line : cellLines) {
            plan.lines.add(line.stream().map(cell -> toPos(cell, tunnel, quarters)).toList());
        }
        plan.width = settings.rings().get(settings.rings().size() - 1).diameter();
        plan.check(settings.rings().size());
        return plan;
    }

    public ColliderTrack.Step getStart() {
        return start;
    }

    public Map<BlockPos, ColliderPipeType> getPipes() {
        return Collections.unmodifiableMap(pipes);
    }

    public Map<BlockPos, Integer> getExitSpeeds() {
        return Collections.unmodifiableMap(exitSpeeds);
    }

    public List<List<BlockPos>> getLines() {
        return Collections.unmodifiableList(lines);
    }

    public Limits getLimits() {
        return limits;
    }

    public int getWidth() {
        return width;
    }

    @Nullable
    public Failure getFailure() {
        return failure;
    }

    private void check(int rings) {
        ColliderTrack track = ColliderTrack.scan(pipes::get, start.pos(), start.heading());
        if (track.isValid() && track.getPipes().size() == pipes.size() && track.getRings().size() == rings &&
                track.getExits().size() == rings - 1) {
            limits = new Limits(track.getRings().stream().map(ColliderTrack.Ring::limit).toList(),
                    track.getExits().stream().map(ColliderTrack.Exit::limit).toList());
            return;
        }
        pipes.clear();
        exitSpeeds.clear();
        lines.clear();
        failure = new Failure(Problem.IMPOSSIBLE, rings, 0);
    }

    @Nullable
    private static Failure layOut(TrackSettings settings, Map<Cell, ColliderPipeType> cells, Map<Cell, Integer> speeds,
                                  List<List<Cell>> lines) {
        List<RingSettings> rings = settings.rings();
        int first = rings.get(0).diameter();
        if (first < RingSettings.MIN_DIAMETER) {
            return new Failure(Problem.RING_TOO_SMALL, 1, RingSettings.MIN_DIAMETER);
        }
        Cell start = new Cell(0, 0);
        Cell center = RingShape.tunnel(first).opposite();
        for (int index = 0; index < rings.size(); index++) {
            RingSettings ring = rings.get(index);
            Cell exit = null;
            Cell entry = null;
            Cell nextCenter = null;
            List<Cell> line = List.of();
            if (index + 1 < rings.size()) {
                int outer = rings.get(index + 1).diameter();
                Optional<RingJoint> found = RingJoint.between(ring.diameter(), outer, index == 0);
                if (found.isEmpty()) {
                    return new Failure(Problem.RING_TOO_SMALL, index + 2, findDiameter(ring.diameter(), outer, index == 0));
                }
                RingJoint joint = found.get();
                Cell middle = center;
                int quarters = index;
                exit = joint.exit().turned(quarters).plus(middle);
                entry = joint.entry().turned(quarters).plus(middle);
                nextCenter = joint.outerCenter().turned(quarters).plus(middle);
                line = joint.connectors().stream().map(cell -> cell.turned(quarters).plus(middle)).toList();
            }
            List<Cell> route = routeFrom(ring.diameter(), center, start);
            Map<Cell, ColliderPipeType> placed = new LinkedHashMap<>();
            for (Cell cell : route) {
                placed.put(cell, ColliderPipeType.BEAM);
            }
            if (index > 0) {
                placed.put(start, ColliderPipeType.SWITCH);
            }
            if (exit != null) {
                placed.put(exit, ColliderPipeType.SWITCH);
                speeds.put(exit, ring.leaveSpeed());
            }
            int room = placeDevices(ring, route, placed, index == 0);
            if (room >= 0) {
                return new Failure(Problem.TOO_MANY_PIPES, index + 1, room);
            }
            cells.putAll(placed);
            lines.add(route);
            if (exit != null) {
                line.forEach(cell -> cells.put(cell, ColliderPipeType.BEAM));
                lines.add(line);
                start = entry;
                center = nextCenter;
            }
        }
        return cells.keySet().stream().anyMatch(LauncherRoom::contains) ? new Failure(Problem.IMPOSSIBLE, 1, 0) : null;
    }

    private static int findDiameter(int inner, int outer, boolean atLauncher) {
        for (int diameter = outer + 1; diameter <= RingSettings.MAX_DIAMETER; diameter++) {
            if (RingJoint.between(inner, diameter, atLauncher).isPresent()) {
                return diameter;
            }
        }
        return 0;
    }

    private static List<Cell> routeFrom(int diameter, Cell center, Cell start) {
        List<Cell> ring = RingShape.ring(diameter);
        int from = ring.indexOf(start.plus(-center.u(), -center.v()));
        List<Cell> route = new ArrayList<>(ring.size());
        for (int i = 0; i < ring.size(); i++) {
            route.add(ring.get((from + i) % ring.size()).plus(center));
        }
        return route;
    }

    private static int placeDevices(RingSettings ring, List<Cell> route, Map<Cell, ColliderPipeType> placed, boolean atLauncher) {
        List<Integer> free = new ArrayList<>();
        for (int i = 1; i < route.size(); i++) {
            boolean tunnel = atLauncher && (i <= LauncherRoom.TUNNEL_REACH || i >= route.size() - LauncherRoom.TUNNEL_REACH);
            if (!tunnel && placed.get(route.get(i)) == ColliderPipeType.BEAM) {
                free.add(i);
            }
        }
        int room = free.size() - 2 * ring.targets();
        if (ring.accelerators() > room) {
            return Math.max(0, room);
        }
        List<Integer> spots = List.copyOf(free);
        for (int target = 0; target < ring.targets(); target++) {
            int wanted = spots.get((2 * target + 1) * spots.size() / (2 * ring.targets()));
            int found = Collections.binarySearch(free, wanted);
            int index = findPair(free, found < 0 ? -found - 1 : found);
            if (index < 0) {
                return 0;
            }
            placed.put(route.get(free.remove(index)), ColliderPipeType.TARGETING);
            placed.put(route.get(free.remove(index)), ColliderPipeType.REDSTONE);
        }
        for (int accelerator = 0; accelerator < ring.accelerators(); accelerator++) {
            int index = (2 * accelerator + 1) * free.size() / (2 * ring.accelerators());
            placed.put(route.get(free.get(index)), ColliderPipeType.ACCELERATOR);
        }
        return -1;
    }

    private static int findPair(List<Integer> free, int wanted) {
        for (int distance = 0; distance < free.size(); distance++) {
            for (int index : new int[] {wanted - distance, wanted + distance}) {
                if (index >= 0 && index + 1 < free.size() && free.get(index + 1) == free.get(index) + 1) {
                    return index;
                }
            }
        }
        return -1;
    }

    private static BlockPos toPos(Cell cell, BlockPos tunnel, int quarters) {
        Cell turned = cell.turned(quarters);
        return tunnel.offset(turned.u() / 2, 0, turned.v() / 2);
    }
}
