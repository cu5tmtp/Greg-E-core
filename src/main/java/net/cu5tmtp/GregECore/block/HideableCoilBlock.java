package net.cu5tmtp.GregECore.block;

import com.gregtechceu.gtceu.api.block.ActiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jetbrains.annotations.NotNull;

public class HideableCoilBlock extends ActiveBlock {

    public static final BooleanProperty HIDDEN = BooleanProperty.create("hidden");

    public HideableCoilBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(HIDDEN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HIDDEN);
    }

    @Override
    @SuppressWarnings("deprecation")
    public @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return state.getValue(HIDDEN) ? RenderShape.INVISIBLE : super.getRenderShape(state);
    }
}
