package net.cu5tmtp.GregECore.block;

import com.tterrag.registrate.util.entry.BlockEntry;
import net.cu5tmtp.GregECore.block.research.ResearchConduitBlock;
import net.cu5tmtp.GregECore.block.solar.BorePipeBlock;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore;
import net.cu5tmtp.GregECore.item.ModItems;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore.REGISTRATE;

@SuppressWarnings("unchecked")
public class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, GregECore.MOD_ID);

    public static final List<RegistryObject<Block>> TAB_BLOCKS = new ArrayList<>();


    //Blocks that can rotate
    public static final RegistryObject<Block> LINEARACCELERATOR =
            registerBlock("linearaccelerator", () -> new HorizontalFacingBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)));
    public static final RegistryObject<Block> CONVEYORBELT =
            registerBlock("conveyorbelt", () -> new HorizontalFacingBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)));
    public static final RegistryObject<Block> ITEMTRANSLOCATOR =
            registerBlock("itemtranslocator", () -> new HorizontalFacingBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)));
    public static final RegistryObject<Block> DRACONIUM_FUSION =
            registerBlock("draconiumfusion", () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)));
    public static final RegistryObject<Block> FROSTCORE =
            registerBlock("frostcore", () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)));
    public static final RegistryObject<Block> NOZZLE =
            registerBlock("nozzle", () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)));
    public static final RegistryObject<Block> RESEARCH_CONDUIT =
            registerBlock("research_conduit", () -> new ResearchConduitBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)
                    .strength(1.5F).noOcclusion()));
    public static final RegistryObject<Block> SOLAR_BORE_PIPE =
            registerBlock("solar_bore_pipe", () -> new BorePipeBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)
                    .strength(1.5F).noOcclusion()));

    public static final BlockEntry<RealityPortalBlock> REALITY_PORTAL = REGISTRATE
            .block("reality_portal", RealityPortalBlock::new)
            .properties(p -> BlockBehaviour.Properties.of()
                    .noOcclusion()
                    .air()
                    .noCollission()
            )
            .blockstate((ctx, prov) -> prov.simpleBlock(
                    ctx.getEntry(),
                    prov.models().getBuilder(ctx.getName())
            ))
            .register();


    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block){
        RegistryObject<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        TAB_BLOCKS.add((RegistryObject<Block>) toReturn);
        return toReturn;
    }

    private static <T extends Block> RegistryObject<Item> registerBlockItem(String name, RegistryObject<T> block){
        return ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static class HorizontalFacingBlock extends Block {
        public static final DirectionProperty FACING =
                HorizontalDirectionalBlock.FACING;

        public HorizontalFacingBlock(Properties properties) {
            super(properties);
            this.registerDefaultState(this.stateDefinition.any().setValue(FACING, net.minecraft.core.Direction.NORTH));
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }
    }

    public static void register(IEventBus eventBus){
        BLOCKS.register(eventBus);
    }
}
