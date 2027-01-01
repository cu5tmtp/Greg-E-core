package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider;

import net.cu5tmtp.GregECore.block.collider.ColliderPipeType;
import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ColliderTrack {

    public static final int MAX_PIPES = 2048;

    private static final int EXIT_REACH = ColliderCurve.MAX_REACH + 5;

    public enum Problem {
        NO_TRACK,
        NOT_LOADED,
        TOO_LONG,
        DEAD_END,
        TOO_MANY_LINKS,
        SWITCH_NOT_STRAIGHT,
        NO_ACCELERATOR,
        UNREACHABLE
    }

    public record Fault(Problem problem, BlockPos pos) {}

    public record Pipe(ColliderPipeType type, int links) {}

    public record Step(BlockPos pos, int heading) {}

    public record Ring(List<BlockPos> pipes, int accelerators, int limit, BlockPos weakest) {}

    public record Exit(BlockPos pos, int limit, BlockPos weakest) {}

    private final Step start;
    private final Map<BlockPos, Pipe> pipes = new LinkedHashMap<>();
    private final List<Fault> faults = new ArrayList<>();
    private final List<Ring> rings = new ArrayList<>();
    private final List<Exit> exits = new ArrayList<>();
    @Nullable
    private Exit entry;
    private final Set<Step> steps = new HashSet<>();
    private final Map<BlockPos, Step> switches = new LinkedHashMap<>();
    private final Map<Step, Integer> limits = new HashMap<>();
    private final Map<Step, Map<Step, Integer>> exitLimits = new HashMap<>();

    private ColliderTrack(Step start) {
        this.start = start;
    }

    public static ColliderTrack scan(ColliderPipes world, BlockPos startPos, int heading) {
        ColliderTrack track = new ColliderTrack(new Step(startPos.immutable(), heading));
        track.findPipes(world);
        if (track.faults.isEmpty()) {
            track.findRoutes();
        }
        return track;
    }

    public Step getStart() {
        return start;
    }

    public Map<BlockPos, Pipe> getPipes() {
        return pipes;
    }

    public List<Fault> getFaults() {
        return faults;
    }

    public List<Ring> getRings() {
        return rings;
    }

    public List<Exit> getExits() {
        return exits;
    }

    @Nullable
    public Exit getEntry() {
        return entry;
    }

    public Collection<Step> getSwitches() {
        return switches.values();
    }

    public boolean isValid() {
        return faults.isEmpty();
    }

    public boolean contains(Step step) {
        return steps.contains(step);
    }

    public int getLimit(Step step) {
        return limits.getOrDefault(step, ColliderCurve.MAX_SPEED);
    }

    public Map<Step, Integer> getExitLimits(Step from) {
        return exitLimits.getOrDefault(from, Map.of());
    }

    public boolean canLeave(Step step) {
        return canLeave(step, pipes.get(step.pos()));
    }

    public static boolean canLeave(Step step, Pipe pipe) {
        return pipe.type() == ColliderPipeType.SWITCH && Integer.bitCount(pipe.links()) == 3 &&
                ColliderLinks.has(pipe.links(), step.heading()) && sideOf(step, pipe.links()) >= 0;
    }

    public Step next(Step step, boolean leave) {
        return next(step, pipes.get(step.pos()).links(), leave);
    }

    public static Step next(Step step, int links, boolean leave) {
        int side = sideOf(step, links);
        int heading;
        if (leave && side >= 0) {
            heading = side;
        } else if (ColliderLinks.has(links, step.heading())) {
            heading = step.heading();
        } else if (side >= 0) {
            heading = side;
        } else {
            heading = Integer.numberOfTrailingZeros(links & ~(1 << ColliderLinks.opposite(step.heading())));
        }
        return new Step(ColliderLinks.relative(step.pos(), heading), heading);
    }

    private static int sideOf(Step step, int links) {
        for (int direction = 0; direction < ColliderLinks.DIRECTIONS; direction++) {
            if (ColliderLinks.has(links, direction) && ColliderLinks.turn(step.heading(), direction) == 1) {
                return direction;
            }
        }
        return -1;
    }

    private void findPipes(ColliderPipes world) {
        ColliderPipeType startType = world.isLoaded(start.pos()) ? world.typeAt(start.pos()) : null;
        if (startType == null) {
            faults.add(new Fault(Problem.NO_TRACK, start.pos()));
            return;
        }
        Deque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> found = new HashSet<>();
        queue.add(start.pos());
        found.add(start.pos());
        while (!queue.isEmpty()) {
            BlockPos pos = queue.poll();
            if (!isAreaLoaded(world, pos)) {
                faults.add(new Fault(Problem.NOT_LOADED, pos));
                continue;
            }
            ColliderPipeType type = world.typeAt(pos);
            int links = ColliderLinks.scan(world, pos, type);
            pipes.put(pos, new Pipe(type, links));
            Problem problem = findProblem(type, links);
            if (problem != null) {
                faults.add(new Fault(problem, pos));
            }
            for (int direction = 0; direction < ColliderLinks.DIRECTIONS; direction++) {
                BlockPos next = ColliderLinks.relative(pos, direction);
                if (ColliderLinks.has(links, direction) && found.add(next)) {
                    queue.add(next);
                }
            }
            if (found.size() > MAX_PIPES) {
                faults.add(new Fault(Problem.TOO_LONG, pos));
                return;
            }
        }
        int links = pipes.containsKey(start.pos()) ? pipes.get(start.pos()).links() : 0;
        if (faults.isEmpty() && (!ColliderLinks.isStraight(links) || !ColliderLinks.has(links, start.heading()))) {
            faults.add(new Fault(Problem.NO_TRACK, start.pos()));
        }
    }

    public static boolean isAreaLoaded(ColliderPipes world, BlockPos pos) {
        return world.isLoaded(pos.offset(-1, 0, -1)) && world.isLoaded(pos.offset(1, 0, -1)) &&
                world.isLoaded(pos.offset(-1, 0, 1)) && world.isLoaded(pos.offset(1, 0, 1));
    }

    @Nullable
    public static Problem findProblem(ColliderPipeType type, int links) {
        int count = Integer.bitCount(links);
        if (count < 2) {
            return Problem.DEAD_END;
        }
        if (count > (type == ColliderPipeType.SWITCH ? 3 : 2)) {
            return Problem.TOO_MANY_LINKS;
        }
        return count == 3 && !isJunction(links) ? Problem.SWITCH_NOT_STRAIGHT : null;
    }

    private static boolean isJunction(int links) {
        for (int direction = 0; direction < 4; direction++) {
            int line = 1 << direction | 1 << ColliderLinks.opposite(direction);
            if ((links & line) == line) {
                int side = Integer.numberOfTrailingZeros(links & ~line);
                return ColliderLinks.turn(direction, side) != 2;
            }
        }
        return false;
    }

    private void findRoutes() {
        Map<Step, Step> previous = new LinkedHashMap<>();
        Deque<Step> queue = new ArrayDeque<>();
        previous.put(start, null);
        queue.add(start);
        while (!queue.isEmpty()) {
            Step step = queue.poll();
            List<Step> following = canLeave(step) ? List.of(next(step, false), next(step, true)) : List.of(next(step, false));
            for (Step next : following) {
                if (!previous.containsKey(next)) {
                    previous.put(next, step);
                    queue.add(next);
                }
            }
        }
        steps.addAll(previous.keySet());
        findSwitches();
        checkReached();
        Map<Step, Step> before = new HashMap<>();
        Set<Step> done = new HashSet<>();
        for (Step step : previous.keySet()) {
            findRing(step, done, before);
        }
        if (!before.containsKey(start)) {
            entry = findPath(start, false, previous, before);
        }
        for (Step step : previous.keySet()) {
            if (canLeave(step)) {
                exits.add(findPath(step, true, previous, before));
            }
        }
    }

    private void findSwitches() {
        for (Step step : steps) {
            if (pipes.get(step.pos()).type() == ColliderPipeType.SWITCH && (canLeave(step) || !switches.containsKey(step.pos()))) {
                switches.put(step.pos(), step);
            }
        }
    }

    private void checkReached() {
        Set<BlockPos> reached = new HashSet<>();
        for (Step step : steps) {
            reached.add(step.pos());
        }
        for (BlockPos pos : pipes.keySet()) {
            if (!reached.contains(pos)) {
                faults.add(new Fault(Problem.UNREACHABLE, pos));
                return;
            }
        }
    }

    private void findRing(Step from, Set<Step> done, Map<Step, Step> before) {
        List<Step> route = new ArrayList<>();
        Map<Step, Integer> order = new HashMap<>();
        Step step = from;
        while (!done.contains(step) && !order.containsKey(step)) {
            order.put(step, route.size());
            route.add(step);
            step = next(step, false);
        }
        done.addAll(route);
        if (!order.containsKey(step)) {
            return;
        }
        List<Step> ring = route.subList(order.get(step), route.size());
        List<BlockPos> positions = new ArrayList<>(ring.size());
        int accelerators = 0;
        for (int i = 0; i < ring.size(); i++) {
            BlockPos pos = ring.get(i).pos();
            positions.add(pos);
            before.put(ring.get(i), ring.get(Math.floorMod(i - 1, ring.size())));
            if (pipes.get(pos).type() == ColliderPipeType.ACCELERATOR) {
                accelerators++;
            }
        }
        if (accelerators == 0) {
            faults.add(new Fault(Problem.NO_ACCELERATOR, positions.get(0)));
        }
        int[] curve = ColliderCurve.limits(positions, true);
        for (int i = 0; i < curve.length; i++) {
            limits.put(ring.get(i), curve[i]);
        }
        int weakest = weakest(curve);
        rings.add(new Ring(List.copyOf(positions), accelerators, curve[weakest], positions.get(weakest)));
    }

    private Exit findPath(Step from, boolean leave, Map<Step, Step> previous, Map<Step, Step> before) {
        Deque<BlockPos> path = new ArrayDeque<>();
        Step step = from;
        for (int i = 0; i <= EXIT_REACH && step != null; i++) {
            path.addFirst(step.pos());
            step = before.containsKey(step) ? before.get(step) : previous.get(step);
        }
        int left = path.size();
        List<Step> after = new ArrayList<>();
        step = next(from, leave);
        int remaining = EXIT_REACH;
        while (remaining > 0) {
            path.addLast(step.pos());
            after.add(step);
            if (before.containsKey(step)) {
                remaining--;
            }
            step = next(step, false);
        }
        List<BlockPos> positions = List.copyOf(path);
        int[] curve = ColliderCurve.limits(positions, false);
        Map<Step, Integer> ahead = new HashMap<>();
        for (int i = 0; i < curve.length; i++) {
            ahead.merge(i < left ? from : after.get(i - left), curve[i], Math::min);
        }
        exitLimits.put(from, ahead);
        int weakest = weakest(curve);
        return new Exit(from.pos(), curve[weakest], positions.get(weakest));
    }

    private static int weakest(int[] limits) {
        int weakest = 0;
        for (int i = 1; i < limits.length; i++) {
            if (limits[i] < limits[weakest]) {
                weakest = i;
            }
        }
        return weakest;
    }
}
