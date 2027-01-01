package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider;

import net.cu5tmtp.GregECore.block.collider.ColliderPipeBlock;
import net.cu5tmtp.GregECore.block.collider.ColliderPipeType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public interface ColliderPipes {

    @Nullable
    ColliderPipeType typeAt(BlockPos pos);

    default boolean isLoaded(BlockPos pos) {
        return true;
    }

    static ColliderPipes of(BlockGetter level) {
        return pos -> level.getBlockState(pos).getBlock() instanceof ColliderPipeBlock pipe ? pipe.getType() : null;
    }

    static ColliderPipes of(Level level) {
        ColliderPipes pipes = of((BlockGetter) level);
        return new ColliderPipes() {
            @Override
            public @Nullable ColliderPipeType typeAt(BlockPos pos) {
                return pipes.typeAt(pos);
            }

            @Override
            public boolean isLoaded(BlockPos pos) {
                return level.isLoaded(pos);
            }
        };
    }
}
