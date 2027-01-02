package net.cu5tmtp.gregecore.block.collider;

import net.cu5tmtp.gregecore.block.collider.entity.TargetingPipeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.items.ItemHandlerHelper;

public class TargetingPipeBlock extends ColliderPipeBlock implements EntityBlock {

    public TargetingPipeBlock(Properties properties) {
        super(ColliderPipeType.TARGETING, properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TargetingPipeBlockEntity(ColliderBlocks.TARGETING_PIPE_ENTITY.get(), pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                                 BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof TargetingPipeBlockEntity pipe)) {
            return InteractionResult.PASS;
        }
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty()) {
            if (hand != InteractionHand.MAIN_HAND || pipe.getTarget().isEmpty()) {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide) {
                ItemHandlerHelper.giveItemToPlayer(player, pipe.takeTarget());
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (held.getItem() instanceof BlockItem item && item.getBlock() instanceof ColliderPipeBlock) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && pipe.getTarget().isEmpty()) {
            pipe.setTarget(held.copyWithCount(1));
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!newState.is(this) && level.getBlockEntity(pos) instanceof TargetingPipeBlockEntity pipe) {
            Block.popResource(level, pos, pipe.takeTarget());
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }
}
