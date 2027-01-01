package net.cu5tmtp.GregECore.block.collider;

import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderLinks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class BeamPipeBlock extends ColliderPipeBlock {

    public static final BooleanProperty JOINT = BooleanProperty.create("joint");

    public BeamPipeBlock(Properties properties) {
        super(ColliderPipeType.BEAM, properties);
    }

    @Override
    protected BlockState withLinks(BlockState state, int links) {
        return super.withLinks(state, links).setValue(JOINT, !ColliderLinks.isStraight(links));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(JOINT);
    }
}
