package net.cu5tmtp.gregecore.block;

import com.gregtechceu.gtceu.api.block.ActiveBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class CasingOverlayActiveBlock extends ActiveBlock {

    private final Supplier<? extends Block> casing;

    public CasingOverlayActiveBlock(Properties properties, Supplier<? extends Block> casing) {
        super(properties);
        this.casing = casing;
    }

    @Override
    public BlockState getAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side, @Nullable BlockState sourceState, @Nullable BlockPos sourcePos) {
        return casing.get().defaultBlockState();
    }
}
