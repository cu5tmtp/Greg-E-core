package net.cu5tmtp.GregECore.block.collider;

import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import net.cu5tmtp.GregECore.block.collider.entity.RedstonePipeBlockEntity;
import net.cu5tmtp.GregECore.block.collider.entity.SwitchPipeBlockEntity;
import net.cu5tmtp.GregECore.block.collider.entity.TargetingPipeBlockEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

import java.util.List;

import static net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore.REGISTRATE;

public class ColliderBlocks {

    public static final BlockEntry<BeamPipeBlock> BEAM_PIPE =
            pipe("collider_beam_pipe", "Beam Pipe", BeamPipeBlock::new);
    public static final BlockEntry<AcceleratorPipeBlock> ACCELERATOR_PIPE =
            pipe("collider_accelerator_pipe", "Accelerator Pipe", AcceleratorPipeBlock::new);
    public static final BlockEntry<TargetingPipeBlock> TARGETING_PIPE =
            pipe("collider_targeting_pipe", "Targeting Pipe", TargetingPipeBlock::new);
    public static final BlockEntry<SwitchPipeBlock> SWITCH_PIPE =
            pipe("collider_switch_pipe", "Switch Pipe", SwitchPipeBlock::new);
    public static final BlockEntry<RedstonePipeBlock> REDSTONE_PIPE =
            pipe("collider_redstone_pipe", "Redstone Pipe", RedstonePipeBlock::new);

    public static final List<BlockEntry<? extends ColliderPipeBlock>> PIPES =
            List.of(BEAM_PIPE, ACCELERATOR_PIPE, TARGETING_PIPE, SWITCH_PIPE, REDSTONE_PIPE);

    public static final BlockEntityEntry<TargetingPipeBlockEntity> TARGETING_PIPE_ENTITY = REGISTRATE
            .<TargetingPipeBlockEntity>blockEntity("collider_targeting_pipe", TargetingPipeBlockEntity::new)
            .validBlock(TARGETING_PIPE)
            .register();
    public static final BlockEntityEntry<SwitchPipeBlockEntity> SWITCH_PIPE_ENTITY = REGISTRATE
            .<SwitchPipeBlockEntity>blockEntity("collider_switch_pipe", SwitchPipeBlockEntity::new)
            .validBlock(SWITCH_PIPE)
            .register();
    public static final BlockEntityEntry<RedstonePipeBlockEntity> REDSTONE_PIPE_ENTITY = REGISTRATE
            .<RedstonePipeBlockEntity>blockEntity("collider_redstone_pipe", RedstonePipeBlockEntity::new)
            .validBlock(REDSTONE_PIPE)
            .register();

    private static <T extends ColliderPipeBlock> BlockEntry<T> pipe(String name, String displayName,
                                                                    NonNullFunction<BlockBehaviour.Properties, T> factory) {
        return REGISTRATE.block(name, factory)
                .initialProperties(() -> Blocks.IRON_BLOCK)
                .properties(properties -> properties.strength(3.0F, 6.0F).sound(SoundType.METAL).noOcclusion()
                        .pushReaction(PushReaction.BLOCK)
                        .isValidSpawn((state, level, pos, entity) -> false))
                .lang(displayName)
                .blockstate(NonNullBiConsumer.noop())
                .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH, CustomTags.TOOL_TIERS[1])
                .item(BlockItem::new)
                .model(NonNullBiConsumer.noop())
                .build()
                .register();
    }

    public static void init() {}
}
