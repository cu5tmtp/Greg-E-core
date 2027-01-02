package net.cu5tmtp.gregecore.block.research;

import net.cu5tmtp.gregecore.block.pipe.LinkPipeBlock;
import net.cu5tmtp.gregecore.machine.part.research.ResearchLinkPortPartMachine;
import net.minecraft.world.level.block.state.BlockState;

public class ResearchConduitBlock extends LinkPipeBlock {

    public ResearchConduitBlock(Properties properties) {
        super(0.1875F, properties);
    }

    @Override
    protected boolean connectsTo(BlockState state) {
        return state.getBlock() instanceof ResearchConduitBlock || ResearchLinkPortPartMachine.isPort(state);
    }
}
