package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.builder;

import net.cu5tmtp.GregECore.block.collider.ColliderPipeType;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderLinks;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderPipes;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderTrack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public record TrackSurvey(Set<BlockPos> missing, Set<BlockPos> blocked, Set<BlockPos> unloaded, Set<BlockPos> different,
                          Map<ColliderPipeType, Integer> needed, @Nullable BlockPos conflict) {

    public static TrackSurvey of(Level level, TrackPlan plan) {
        ColliderPipes pipes = ColliderPipes.of(level);
        Set<BlockPos> missing = new LinkedHashSet<>();
        Set<BlockPos> blocked = new LinkedHashSet<>();
        Set<BlockPos> unloaded = new LinkedHashSet<>();
        Map<ColliderPipeType, Integer> needed = new EnumMap<>(ColliderPipeType.class);
        Set<BlockPos> different = new LinkedHashSet<>();
        boolean started = false;
        for (Map.Entry<BlockPos, ColliderPipeType> part : plan.getPipes().entrySet()) {
            BlockPos pos = part.getKey();
            if (!level.isLoaded(pos)) {
                unloaded.add(pos);
                continue;
            }
            ColliderPipeType present = pipes.typeAt(pos);
            if (present != null) {
                started = true;
                if (present != part.getValue()) {
                    different.add(pos);
                }
                continue;
            }
            needed.merge(part.getValue(), 1, Integer::sum);
            if (!isFree(level, pos)) {
                blocked.add(pos);
                continue;
            }
            missing.add(pos);
            for (int direction = 0; direction < ColliderLinks.DIRECTIONS; direction++) {
                BlockPos neighbor = ColliderLinks.relative(pos, direction);
                if (!plan.getPipes().containsKey(neighbor) && level.isLoaded(neighbor) && pipes.typeAt(neighbor) != null) {
                    blocked.add(neighbor);
                }
            }
        }
        BlockPos conflict = started && unloaded.isEmpty() ? findConflict(pipes, plan) : null;
        return new TrackSurvey(missing, blocked, unloaded, different, needed, conflict);
    }

    @Nullable
    private static BlockPos findConflict(ColliderPipes world, TrackPlan plan) {
        ColliderPipes finished = new ColliderPipes() {
            @Override
            public @Nullable ColliderPipeType typeAt(BlockPos pos) {
                ColliderPipeType present = world.typeAt(pos);
                return present != null ? present : plan.getPipes().get(pos);
            }

            @Override
            public boolean isLoaded(BlockPos pos) {
                return world.isLoaded(pos);
            }
        };
        ColliderTrack track = ColliderTrack.scan(finished, plan.getStart().pos(), plan.getStart().heading());
        return track.isValid() ? null : track.getFaults().get(0).pos();
    }

    public static boolean isFree(Level level, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos)) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.canBeReplaced() && state.getFluidState().isEmpty();
    }

    public boolean isComplete() {
        return missing.isEmpty() && blocked.isEmpty() && unloaded.isEmpty() && different.isEmpty() && conflict == null;
    }
}
