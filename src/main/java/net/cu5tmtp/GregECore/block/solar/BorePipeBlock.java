package net.cu5tmtp.GregECore.block.solar;

import net.cu5tmtp.GregECore.block.pipe.LinkPipeBlock;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.solar.BorePortPartMachine;
import net.minecraft.world.level.block.state.BlockState;

public class BorePipeBlock extends LinkPipeBlock {

    public BorePipeBlock(Properties properties) {
        super(0.25F, properties);
    }

    public static boolean isPipe(BlockState state) {
        return state.getBlock() instanceof BorePipeBlock;
    }

    @Override
    protected boolean connectsTo(BlockState state) {
        return isPipe(state) || BorePortPartMachine.isPort(state);
    }
}
