package net.cu5tmtp.GregECore.block.collider;

import com.lowdragmc.lowdraglib.gui.factory.BlockEntityUIFactory;
import net.cu5tmtp.GregECore.block.collider.entity.SwitchPipeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class SwitchPipeBlock extends ColliderPipeBlock implements EntityBlock {

    public SwitchPipeBlock(Properties properties) {
        super(ColliderPipeType.SWITCH, properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SwitchPipeBlockEntity(ColliderBlocks.SWITCH_PIPE_ENTITY.get(), pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                                 BlockHitResult hit) {
        if (player.getItemInHand(hand).getItem() instanceof BlockItem item && item.getBlock() instanceof ColliderPipeBlock) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer serverPlayer && level.getBlockEntity(pos) instanceof SwitchPipeBlockEntity pipe) {
            BlockEntityUIFactory.INSTANCE.openUI(pipe, serverPlayer);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
