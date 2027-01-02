package net.cu5tmtp.gregecore.block.collider.entity;

import net.cu5tmtp.gregecore.block.collider.RedstonePipeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class RedstonePipeBlockEntity extends BlockEntity {

    private static final String SPEED_TAG = "Speed";
    private static final int MAX_SIGNAL = 15;

    private int speed;

    public RedstonePipeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static int signalFor(int speed) {
        return Mth.clamp((speed * MAX_SIGNAL + 99) / 100, 0, MAX_SIGNAL);
    }

    public int getSpeed() {
        return speed;
    }

    public int getSignal() {
        return signalFor(speed);
    }

    public void setSpeed(int value) {
        int before = getSignal();
        if (value == speed) {
            return;
        }
        speed = value;
        setChanged();
        if (level == null || level.isClientSide || before == getSignal()) {
            return;
        }
        BlockState state = getBlockState().setValue(RedstonePipeBlock.LIT, getSignal() > 0);
        level.setBlock(worldPosition, state, Block.UPDATE_CLIENTS);
        level.updateNeighborsAt(worldPosition, state.getBlock());
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt(SPEED_TAG, speed);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        speed = tag.getInt(SPEED_TAG);
    }
}
