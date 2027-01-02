package net.cu5tmtp.gregecore.block.collider.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TargetingPipeBlockEntity extends BlockEntity {

    private static final String TARGET_TAG = "Target";

    private final ItemStackHandler slot = new ItemStackHandler(1) {

        @Override
        public int getSlotLimit(int index) {
            return 1;
        }

        @Override
        public @NotNull ItemStack extractItem(int index, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        protected void onContentsChanged(int index) {
            setChanged();
            if (level != null && !level.isClientSide) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    };

    private LazyOptional<IItemHandler> slotCapability = LazyOptional.of(() -> slot);

    public TargetingPipeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public ItemStack getTarget() {
        return slot.getStackInSlot(0);
    }

    public void setTarget(ItemStack stack) {
        slot.setStackInSlot(0, stack);
    }

    public ItemStack takeTarget() {
        ItemStack target = getTarget();
        setTarget(ItemStack.EMPTY);
        return target;
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.ITEM_HANDLER) {
            return slotCapability.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        slotCapability.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        slotCapability = LazyOptional.of(() -> slot);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put(TARGET_TAG, slot.serializeNBT());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        slot.deserializeNBT(tag.getCompound(TARGET_TAG));
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
