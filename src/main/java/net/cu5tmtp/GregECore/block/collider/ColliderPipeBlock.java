package net.cu5tmtp.GregECore.block.collider;

import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderLinks;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderPipes;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

public class ColliderPipeBlock extends Block {

    private static final BooleanProperty[] LINKS = {
            BooleanProperty.create("north"), BooleanProperty.create("north_east"),
            BooleanProperty.create("east"), BooleanProperty.create("south_east"),
            BooleanProperty.create("south"), BooleanProperty.create("south_west"),
            BooleanProperty.create("west"), BooleanProperty.create("north_west")
    };

    private static final VoxelShape[] ARMS = {
            box(3, 3, 0, 13, 13, 3), box(11, 3, 0, 16, 13, 5),
            box(13, 3, 3, 16, 13, 13), box(11, 3, 11, 16, 13, 16),
            box(3, 3, 13, 13, 13, 16), box(0, 3, 11, 5, 13, 16),
            box(0, 3, 3, 3, 13, 13), box(0, 3, 0, 5, 13, 5)
    };

    private static final VoxelShape[] BEAM_SHAPES = createShapes(box(3, 3, 3, 13, 13, 13));
    private static final VoxelShape[] DEVICE_SHAPES = createShapes(box(1, 1, 1, 15, 15, 15));

    private static int changes;

    private final ColliderPipeType type;

    public ColliderPipeBlock(ColliderPipeType type, Properties properties) {
        super(properties);
        this.type = type;
        registerDefaultState(withLinks(stateDefinition.any(), 0));
    }

    private static VoxelShape[] createShapes(VoxelShape core) {
        VoxelShape[] shapes = new VoxelShape[1 << ColliderLinks.DIRECTIONS];
        for (int links = 0; links < shapes.length; links++) {
            VoxelShape shape = core;
            for (int direction = 0; direction < ARMS.length; direction++) {
                if (ColliderLinks.has(links, direction)) {
                    shape = Shapes.or(shape, ARMS[direction]);
                }
            }
            shapes[links] = shape;
        }
        return shapes;
    }

    public static int getChanges() {
        return changes;
    }

    private static void countChange(Level level) {
        if (!level.isClientSide) {
            changes++;
        }
    }

    public ColliderPipeType getType() {
        return type;
    }

    public static int getLinks(BlockState state) {
        int links = 0;
        for (int direction = 0; direction < LINKS.length; direction++) {
            if (state.getValue(LINKS[direction])) {
                links |= 1 << direction;
            }
        }
        return links;
    }

    public BlockState getLinked(int links) {
        return withLinks(defaultBlockState(), links);
    }

    protected BlockState withLinks(BlockState state, int links) {
        for (int direction = 0; direction < LINKS.length; direction++) {
            state = state.setValue(LINKS[direction], ColliderLinks.has(links, direction));
        }
        return state;
    }

    private static void refresh(Level level, BlockPos pos) {
        if (level.isLoaded(pos) && level.getBlockState(pos).getBlock() instanceof ColliderPipeBlock pipe) {
            BlockState state = level.getBlockState(pos);
            BlockState updated = pipe.withLinks(state, ColliderLinks.scan(ColliderPipes.of(level), pos, pipe.type));
            if (updated != state) {
                level.setBlock(pos, updated, UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE);
            }
        }
    }

    private static void refreshAround(Level level, BlockPos pos) {
        for (int direction = 0; direction < ColliderLinks.DIRECTIONS; direction++) {
            refresh(level, ColliderLinks.relative(pos, direction));
        }
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return withLinks(defaultBlockState(), ColliderLinks.scan(ColliderPipes.of(context.getLevel()), context.getClickedPos(), type));
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level,
                                  BlockPos pos, BlockPos neighborPos) {
        return direction.getAxis().isHorizontal() ? withLinks(state, ColliderLinks.scan(ColliderPipes.of(level), pos, type)) : state;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (!oldState.is(this)) {
            countChange(level);
            refresh(level, pos);
            refreshAround(level, pos);
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        super.onRemove(state, level, pos, newState, isMoving);
        if (!newState.is(this)) {
            countChange(level);
            refreshAround(level, pos);
        }
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return (type == ColliderPipeType.BEAM ? BEAM_SHAPES : DEVICE_SHAPES)[getLinks(state)];
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip, TooltipFlag flag) {
        String key = "gregecore.collider." + type.name().toLowerCase(Locale.ROOT) + "_pipe.tooltip";
        tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LINKS);
    }
}
