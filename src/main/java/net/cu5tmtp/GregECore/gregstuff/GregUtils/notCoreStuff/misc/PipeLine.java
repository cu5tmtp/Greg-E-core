package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;

public record PipeLine(Set<BlockPos> pipes, Set<BlockPos> ports) {

    public static final int MAX_PIPES = 1024;

    public static PipeLine scan(Level level, Collection<BlockPos> startPorts, Predicate<BlockState> isPipe,
                                Predicate<BlockState> isPort) {
        PipeLine line = new PipeLine(new HashSet<>(), new HashSet<>(startPorts));
        Deque<BlockPos> queue = new ArrayDeque<>();
        for (BlockPos start : startPorts) {
            line.visit(level, start, false, queue, isPipe, isPort);
        }
        int walked = 0;
        while (!queue.isEmpty() && walked < MAX_PIPES) {
            walked++;
            line.visit(level, queue.poll(), true, queue, isPipe, isPort);
        }
        return line;
    }

    private void visit(Level level, BlockPos pos, boolean fromPipe, Deque<BlockPos> queue, Predicate<BlockState> isPipe,
                       Predicate<BlockState> isPort) {
        for (Direction direction : Direction.values()) {
            BlockPos next = pos.relative(direction);
            if (!level.isLoaded(next)) {
                continue;
            }
            BlockState state = level.getBlockState(next);
            if (isPipe.test(state)) {
                if (pipes.add(next)) {
                    queue.add(next);
                }
            } else if (fromPipe && isPort.test(state)) {
                ports.add(next);
            }
        }
    }
}
