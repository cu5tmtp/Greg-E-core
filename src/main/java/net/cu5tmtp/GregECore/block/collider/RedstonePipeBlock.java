package net.cu5tmtp.GregECore.block.collider;

import net.cu5tmtp.GregECore.block.collider.entity.RedstonePipeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class RedstonePipeBlock extends ColliderPipeBlock implements EntityBlock {

    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public RedstonePipeBlock(Properties properties) {
        super(ColliderPipeType.REDSTONE, properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RedstonePipeBlockEntity(ColliderBlocks.REDSTONE_PIPE_ENTITY.get(), pos, state);
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return level.getBlockEntity(pos) instanceof RedstonePipeBlockEntity pipe ? pipe.getSignal() : 0;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }
}
