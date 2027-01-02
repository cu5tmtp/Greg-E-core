package net.cu5tmtp.gregecore.registry;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.block.ActiveBlock;
import com.gregtechceu.gtceu.api.block.IFilterType;
import com.gregtechceu.gtceu.api.block.property.GTBlockStateProperties;
import com.gregtechceu.gtceu.common.data.GCYMBlocks;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.models.GTModels;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import net.cu5tmtp.gregecore.block.CasingOverlayActiveBlock;
import net.cu5tmtp.gregecore.block.HideableCoilBlock;
import net.cu5tmtp.gregecore.machine.multiblock.cleanroom.DimensionalFilterType;
import net.cu5tmtp.gregecore.GregECore;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.item.BlockItem;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.client.model.generators.BlockModelBuilder;
import net.minecraftforge.client.model.generators.ModelFile;

import java.util.Map;
import java.util.function.Supplier;

import static net.cu5tmtp.gregecore.GregECore.REGISTRATE;

@SuppressWarnings("removal")
public class GreggyBlocks {

    private static BlockEntry<Block> worldEaterCasing(String suffix, String displayName) {
        String name = "world_eater_tamer_casing" + suffix;
        return REGISTRATE.block(name, Block::new)
                .initialProperties(() -> Blocks.IRON_BLOCK)
                .properties(properties -> properties.strength(5.0f, 6.0f).sound(SoundType.METAL))
                .lang(displayName)
                .addLayer(() -> RenderType::cutoutMipped)
                .blockstate((ctx, prov) -> prov.simpleBlock(ctx.get(),
                        new ModelFile.UncheckedModelFile(GregECore.id("block/" + name))))
                .loot((prov, block) -> prov.dropSelf(block))
                .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH, CustomTags.TOOL_TIERS[1])
                .item(BlockItem::new)
                .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), GregECore.id("block/" + name)))
                .build()
                .register();
    }

    public static final BlockEntry<Block> WORLD_EATER_TAMER_CASING = worldEaterCasing("", "World Eater Tamer Casing");
    public static final BlockEntry<Block> WORLD_EATER_TAMER_CASING_PURPLE = worldEaterCasing("_purple", "Dark Purple World Eater Casing");

    private static BlockEntry<Block> ctmCasing(String name, String displayName) {
        return REGISTRATE.block(name, Block::new)
                .initialProperties(() -> Blocks.IRON_BLOCK)
                .properties(properties -> properties.strength(5.0f, 6.0f).sound(SoundType.METAL)
                        .isValidSpawn((state, level, pos, ent) -> false))
                .lang(displayName)
                .blockstate((ctx, prov) -> prov.simpleBlock(ctx.get(),
                        new ModelFile.UncheckedModelFile(GregECore.id("block/" + name))))
                .loot((prov, block) -> prov.dropSelf(block))
                .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH, CustomTags.TOOL_TIERS[1])
                .item(BlockItem::new)
                .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), GregECore.id("block/" + name)))
                .build()
                .register();
    }

    public static final BlockEntry<Block> HELIOSTEEL_CASING = ctmCasing("heliosteel_casing", "Heliosteel Casing");
    public static final BlockEntry<Block> SUNSPOT_ABSORBER_CASING = ctmCasing("sunspot_absorber_casing", "Sunspot Absorber Casing");
    public static final BlockEntry<Block> STELLARITE_PLATED_CASING = ctmCasing("stellarite_plated_casing", "Stellarite Plated Casing");
    public static final BlockEntry<Block> PLASMA_PROOF_CASING = ctmCasing("plasma_proof_casing", "Plasma-Proof Casing");
    public static final BlockEntry<Block> KADATH_TRITANIUM_CASING = ctmCasing("kadath_tritanium_casing", "Kadath Tritanium Casing");
    public static final BlockEntry<Block> MAGNETAR_CASING = ctmCasing("magnetar_casing", "Magnetar Casing");
    public static final BlockEntry<Block> UMBRAL_CASING = ctmCasing("umbral_casing", "Umbral Casing");
    public static final BlockEntry<Block> CHROMOSPHERIC_CASING = ctmCasing("chromospheric_casing", "Chromospheric Casing");
    public static final BlockEntry<Block> HELIUM_FLUX_CASING = ctmCasing("helium_flux_casing", "Helium Flux Casing");
    public static final BlockEntry<Block> ECLIPSE_CASING = ctmCasing("eclipse_casing", "Eclipse Casing");
    public static final BlockEntry<Block> OBSIDIAN_PLATED_CASING = ctmCasing("obsidian_plated_casing", "Obsidian Plated Casing");
    public static final BlockEntry<Block> SHADOWSTEEL_CASING = ctmCasing("shadowsteel_casing", "Shadowsteel Casing");
    public static final BlockEntry<Block> GARNET_TRIMMED_CASING = ctmCasing("garnet_trimmed_casing", "Garnet Trimmed Casing");
    public static final BlockEntry<Block> BURGUNDY_RIBBED_CASING = ctmCasing("burgundy_ribbed_casing", "Burgundy Ribbed Casing");

    private static BlockEntry<Block> sunLayer(String name, String displayName, MapColor color, int light) {
        return REGISTRATE.block(name, Block::new)
                .initialProperties(() -> Blocks.BEDROCK)
                .properties(properties -> properties.mapColor(color).sound(SoundType.AMETHYST)
                        .lightLevel(state -> light))
                .lang(displayName)
                .blockstate((ctx, prov) -> prov.simpleBlock(ctx.get(),
                        new ModelFile.UncheckedModelFile(GregECore.id("block/" + name))))
                .tag(BlockTags.WITHER_IMMUNE, BlockTags.DRAGON_IMMUNE)
                .item(BlockItem::new)
                .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), GregECore.id("block/" + name)))
                .build()
                .register();
    }

    public static final BlockEntry<Block> FROZEN_CONVECTIVE_PLASMA = sunLayer("frozen_convective_plasma", "Frozen Convective Plasma", MapColor.COLOR_ORANGE, 6);
    public static final BlockEntry<Block> FROZEN_RADIATIVE_PLASMA = sunLayer("frozen_radiative_plasma", "Frozen Radiative Plasma", MapColor.GOLD, 9);
    public static final BlockEntry<Block> FROZEN_CORE_MATTER = sunLayer("frozen_core_matter", "Frozen Core Matter", MapColor.SNOW, 12);

    public static final BlockEntry<?>[] SUN_LAYERS = {
            FROZEN_CONVECTIVE_PLASMA, FROZEN_RADIATIVE_PLASMA, FROZEN_CORE_MATTER
    };

    public static final BlockEntry<?>[] CTM_CASINGS = {
            HELIOSTEEL_CASING, SUNSPOT_ABSORBER_CASING, STELLARITE_PLATED_CASING,
            PLASMA_PROOF_CASING, KADATH_TRITANIUM_CASING,
            MAGNETAR_CASING, UMBRAL_CASING, CHROMOSPHERIC_CASING, HELIUM_FLUX_CASING,
            ECLIPSE_CASING, OBSIDIAN_PLATED_CASING, SHADOWSTEEL_CASING, GARNET_TRIMMED_CASING, BURGUNDY_RIBBED_CASING
    };

    //Thanks to StarT core for teaching me how to do this
    protected static BlockEntry<ActiveBlock> createActiveBlock(String name, ResourceLocation baseTexture) {
        return createActiveBlock(name, baseTexture, ActiveBlock::new);
    }

    protected static BlockEntry<ActiveBlock> createActiveBlock(String name, ResourceLocation baseTexture,
                                                               NonNullFunction<BlockBehaviour.Properties, ActiveBlock> factory) {
        return REGISTRATE.block(name, factory)
                .initialProperties(() -> Blocks.IRON_BLOCK)
                .addLayer(() -> RenderType::cutoutMipped)
                .blockstate((ctx, prov) -> {
                    ModelFile inactive = prov.models().cubeAll(ctx.getName(), baseTexture);
                    ResourceLocation activeTexLoc = new ResourceLocation(baseTexture.getNamespace(), baseTexture.getPath() + "_active");
                    ModelFile active = prov.models().withExistingParent(ctx.getName() + "_active", "minecraft:block/cube_all")
                            .texture("all", activeTexLoc);

                    prov.getVariantBuilder(ctx.get())
                            .partialState().with(GTBlockStateProperties.ACTIVE, false)
                            .modelForState().modelFile(inactive).addModel()
                            .partialState().with(GTBlockStateProperties.ACTIVE, true)
                            .modelForState().modelFile(active).addModel();
                })
                .item(BlockItem::new)
                .build()
                .register();
    }

    protected static BlockEntry<ActiveBlock> createCasingOverlayBlock(String name, ResourceLocation baseTexture,
                                                                      ResourceLocation casingTexture, Supplier<? extends Block> casing) {
        return createCasingOverlayBlock(name, baseTexture, GregECore.id("block/casing_overlay"),
                Map.of("casing", casingTexture), casing);
    }

    protected static BlockEntry<ActiveBlock> createCasingOverlayBlock(String name, ResourceLocation baseTexture,
                                                                      ResourceLocation parent, Map<String, ResourceLocation> casingTextures,
                                                                      Supplier<? extends Block> casing) {
        return REGISTRATE.<ActiveBlock>block(name, properties -> new CasingOverlayActiveBlock(properties, casing))
                .initialProperties(() -> Blocks.IRON_BLOCK)
                .addLayer(() -> RenderType::cutoutMipped)
                .blockstate((ctx, prov) -> {
                    ResourceLocation overlay = baseTexture.withSuffix("_overlay");
                    BlockModelBuilder inactive = prov.models().withExistingParent(ctx.getName(), parent)
                            .texture("overlay", overlay);
                    BlockModelBuilder active = prov.models().withExistingParent(ctx.getName() + "_active", parent)
                            .texture("overlay", overlay.withSuffix("_active"));
                    casingTextures.forEach((key, texture) -> {
                        inactive.texture(key, texture);
                        active.texture(key, texture);
                    });

                    prov.getVariantBuilder(ctx.get())
                            .partialState().with(GTBlockStateProperties.ACTIVE, false)
                            .modelForState().modelFile(inactive).addModel()
                            .partialState().with(GTBlockStateProperties.ACTIVE, true)
                            .modelForState().modelFile(active).addModel();
                })
                .item(BlockItem::new)
                .build()
                .register();
    }

    private static BlockEntry<Block> createCleanroomFilters(IFilterType filterType) {
        var filterBlock = REGISTRATE.block(filterType.getSerializedName(), Block::new)
                .initialProperties(() -> Blocks.IRON_BLOCK)
                .properties(properties -> properties.strength(2.0f, 8.0f).sound(SoundType.METAL)
                        .isValidSpawn((blockState, blockGetter, blockPos, entityType) -> false))
                .blockstate(GTModels.createCleanroomFilterModel(filterType))
                .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH, CustomTags.TOOL_TIERS[1])
                .item(BlockItem::new)
                .build()
                .register();
        GTCEuAPI.CLEANROOM_FILTERS.put(filterType, filterBlock);
        return filterBlock;
    }

    public static final BlockEntry<Block> BLAZING_CLEANROOM_FILTER_CASING = createCleanroomFilters(
                    DimensionalFilterType.FILTER_CASING_DIMENSIONAL);

    public static final BlockEntry<ActiveBlock> MANASTEEL_COIL = createActiveBlock("manasteel_coil",
            GregECore.id("block/coils/machine_coil_manasteel"));

    public static final BlockEntry<ActiveBlock> TWILIGHT_COIL = createActiveBlock("twilight_coil",
            GregECore.id("block/coils/machine_coil_twilight"));

    public static final BlockEntry<ActiveBlock> DESH_COIL = createActiveBlock("desh_coil",
            GregECore.id("block/coils/machine_coil_desh"));

    public static final BlockEntry<ActiveBlock> MALACHITE_COIL = createActiveBlock("malachite_coil",
            GregECore.id("block/coils/machine_coil_malachite"));

    public static final BlockEntry<ActiveBlock> FORGOTTEN_COIL = createActiveBlock("forgotten_coil",
            GregECore.id("block/coils/machine_coil_forgotten"));

    public static final BlockEntry<ActiveBlock> SUPERELEMENT_COIL = createActiveBlock("superelement_coil",
            GregECore.id("block/coils/machine_coil_superelement"));

    public static final BlockEntry<ActiveBlock> PTFE_ENGINE_INTAKE = createCasingOverlayBlock("ptfe_engine_intake",
            GregECore.id("block/engines/ptfe_engine_intake"), GTCEu.id("block/casings/solid/machine_casing_inert_ptfe"),
            () -> GTBlocks.CASING_PTFE_INERT.get());

    public static final BlockEntry<ActiveBlock> VIBRATION_ENGINE_INTAKE = createCasingOverlayBlock("vibration_engine_intake",
            GregECore.id("block/engines/vibration_engine_intake"), GTCEu.id("block/casings/gcym/vibration_safe_casing"),
            () -> GCYMBlocks.CASING_VIBRATION_SAFE.get());

    public static final BlockEntry<ActiveBlock> PTFE_FIREBOX = createCasingOverlayBlock("ptfe_firebox_casing",
            GregECore.id("block/firebox/ptfe_firebox"), GTCEu.id("block/casings/solid/machine_casing_inert_ptfe"),
            () -> GTBlocks.CASING_PTFE_INERT.get());

    public static final BlockEntry<ActiveBlock> SHOCKPROOF_ENGINE = createCasingOverlayBlock("shockproof_engine",
            GregECore.id("block/engines/shockproof_engine_intake"), GTCEu.id("block/casings/gcym/shock_proof_cutting_casing"),
            () -> GCYMBlocks.CASING_SHOCK_PROOF.get());

    public static final BlockEntry<ActiveBlock> AW_DRACONIUM_COIL = createActiveBlock("awakened_draconium_coil",
            GregECore.id("block/coils/machine_coil_aw_draconium"));

    public static final BlockEntry<ActiveBlock> CREPKIUM_COIL = createActiveBlock("crepkium_coil",
            GregECore.id("block/coils/machine_coil_crepkium"), HideableCoilBlock::new);

    public static final BlockEntry<ActiveBlock> ATOMIC_ENGINE_INTAKE = createCasingOverlayBlock("atomic_engine_intake",
            GregECore.id("block/engines/atomic_engine_intake"), GTCEu.id("block/casings/gcym/atomic_casing"),
            () -> GCYMBlocks.CASING_ATOMIC.get());

    public static final BlockEntry<ActiveBlock> SOLID_ENGINE_INTAKE = createCasingOverlayBlock("solid_engine_intake",
            GregECore.id("block/engines/solid_engine_intake"), GTCEu.id("block/casings/solid/machine_casing_solid_steel"),
            () -> GTBlocks.CASING_STEEL_SOLID.get());

    public static final BlockEntry<ActiveBlock> ASSEMBLY_ENGINE_INTAKE = createCasingOverlayBlock("assembly_engine_intake",
            GregECore.id("block/engines/assembly_engine_intake"), GTCEu.id("block/casings/gcym/large_scale_assembling_casing"),
            () -> GCYMBlocks.CASING_LARGE_SCALE_ASSEMBLING.get());

    public static final BlockEntry<ActiveBlock> COMPUTER_ENGINE_INTAKE = createCasingOverlayBlock("computer_engine_intake",
            GregECore.id("block/engines/computer_engine_intake"), GregECore.id("block/casing_overlay_sided"),
            Map.of("bottom", GTCEu.id("block/casings/hpca/computer_casing/bottom"),
                    "top", GTCEu.id("block/casings/hpca/computer_casing/top"),
                    "front", GTCEu.id("block/casings/hpca/computer_casing/front"),
                    "back", GTCEu.id("block/casings/hpca/computer_casing/back"),
                    "side", GTCEu.id("block/casings/hpca/computer_casing/side")),
            () -> GTBlocks.COMPUTER_CASING.get());

    public static final void init(){}
}


