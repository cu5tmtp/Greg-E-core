package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.solar;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.feature.IMachineLife;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.MultiblockWorldSavedData;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.data.GCYMBlocks;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.lowdragmc.lowdraglib.gui.texture.ColorBorderTexture;
import com.lowdragmc.lowdraglib.gui.texture.DynamicTexture;
import com.lowdragmc.lowdraglib.gui.texture.GuiTextureGroup;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.ComponentPanelWidget;
import com.lowdragmc.lowdraglib.gui.widget.DraggableScrollableWidgetGroup;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import net.cu5tmtp.GregECore.block.GreggyBlocks;
import net.cu5tmtp.GregECore.block.HideableCoilBlock;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.solar.BorePortPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Axes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.renderRegistries.GregERenederRegistries;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.recipe.GregEModifiers;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.recipe.GregERecipeTypes;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.solar.BoreLink;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.structure.StructureErrorText;
import net.cu5tmtp.GregECore.item.SolarDrillPartItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.createWorkableCasingMachineModel;
import static net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore.REGISTRATE;

public class SolarExtractor extends WorkableElectricMultiblockMachine implements IMachineLife {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            SolarExtractor.class, WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    public static final String LAYER_KEY = "layer";
    public static final int LAYERS = GreggyBlocks.SUN_LAYERS.length;

    public static final int CUBE_HEIGHT = 6;
    public static final int CUBE_DISTANCE = 9;

    private static final int LINK_INTERVAL = 20;

    @Persisted
    @DescSynced
    private int selectedLayer = 1;

    @Persisted
    private boolean cubeHidden;
    @Persisted
    private BlockPos hiddenCube = BlockPos.ZERO;

    @Nullable
    private BoreLink link;
    private long linkCheckedAt;

    public SolarExtractor(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public @NotNull ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    protected RecipeLogic createRecipeLogic(Object... args) {
        return new SolarExtractorLogic(this);
    }

    public static int recipeLayer(@Nullable CompoundTag data) {
        if (data == null || !data.contains(LAYER_KEY)) {
            return 0;
        }
        if (data.contains(LAYER_KEY, Tag.TAG_STRING)) {
            try {
                return Integer.parseInt(data.getString(LAYER_KEY).trim());
            } catch (NumberFormatException exception) {
                return 0;
            }
        }
        return data.getInt(LAYER_KEY);
    }

    public int getSelectedLayer() {
        return selectedLayer;
    }

    private void selectLayer(int layer) {
        int selected = Mth.clamp(layer, 1, LAYERS);
        if (selected != selectedLayer) {
            selectedLayer = selected;
            recipeLogic.markLastRecipeDirty();
            if (recipeLogic.isWaiting() && getLinkProblem(getActiveLayer()) != null) {
                recipeLogic.interruptRecipe();
            }
            recipeLogic.updateTickSubscription();
        }
    }

    public int getActiveLayer() {
        GTRecipe running = recipeLogic.isActive() ? recipeLogic.getLastRecipe() : null;
        return running == null ? selectedLayer : recipeLayer(running.data);
    }

    private BoreLink getLink() {
        long time = getLevel() == null ? 0 : getLevel().getGameTime();
        if (link == null || time < linkCheckedAt || time - linkCheckedAt >= LINK_INTERVAL ||
                link.drill() != null && !link.drill().isFormed()) {
            link = isFormed() ? BoreLink.scan(this) : BoreLink.NONE;
            linkCheckedAt = time;
        }
        return link;
    }

    @Nullable
    public Component getLinkProblem(int layer) {
        BoreLink current = getLink();
        if (current.conflict()) {
            return Component.translatable("gregecore.solar_extractor.conflict");
        }
        if (current.drill() == null) {
            return Component.translatable("gregecore.solar_extractor.no_drill");
        }
        if (current.drill().getPipeLayer() < layer) {
            return Component.translatable("gregecore.solar_extractor.too_shallow", SolarDrillPartItem.layerName(layer));
        }
        return null;
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        link = null;
        hideCube();
    }

    @Override
    public void onStructureInvalid() {
        link = null;
        if (getLevel() instanceof ServerLevel level) {
            MultiblockWorldSavedData.getOrCreate(level).removeMapping(getMultiblockState());
        }
        super.onStructureInvalid();
        showCube();
    }

    @Override
    public void setUpwardsFacing(@NotNull Direction upwardsFacing) {
        if (isFormed() && upwardsFacing != getUpwardsFacing() && upwardsFacing.getAxis() != Direction.Axis.Y &&
                getLevel() instanceof ServerLevel level) {
            onStructureInvalid();
            MultiblockWorldSavedData.getOrCreate(level).addAsyncLogic(this);
        }
        super.setUpwardsFacing(upwardsFacing);
    }

    @Override
    public void onMachineRemoved() {
        showCube();
    }

    public static BlockPos cubeCenter(BlockPos controller, Axes axes) {
        return controller.relative(axes.up(), CUBE_HEIGHT).relative(axes.back(), CUBE_DISTANCE);
    }

    private void hideCube() {
        BlockPos center = cubeCenter(getPos(), Axes.of(this));
        if (cubeHidden && !hiddenCube.equals(center)) {
            showCube();
        }
        if (getLevel() instanceof ServerLevel level) {
            cubeHidden = true;
            hiddenCube = center;
            setCubeHidden(level, center, true);
        }
    }

    private void showCube() {
        if (cubeHidden && getLevel() instanceof ServerLevel level) {
            cubeHidden = false;
            setCubeHidden(level, hiddenCube, false);
        }
    }

    private static void setCubeHidden(ServerLevel level, BlockPos center, boolean hidden) {
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-1, -1, -1), center.offset(1, 1, 1))) {
            BlockState state = level.getBlockState(pos);
            if (state.hasProperty(HideableCoilBlock.HIDDEN) && state.getValue(HideableCoilBlock.HIDDEN) != hidden) {
                level.setBlock(pos.immutable(), state.setValue(HideableCoilBlock.HIDDEN, hidden), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    @Override
    public boolean keepSubscribing() {
        return true;
    }

    @Override
    public boolean beforeWorking(@Nullable GTRecipe recipe) {
        return recipe != null && recipeLayer(recipe.data) == selectedLayer && getLinkProblem(selectedLayer) == null &&
                super.beforeWorking(recipe);
    }

    @Override
    public void addDisplayText(@NotNull List<Component> textList) {
        if (isFormed()) {
            textList.add(Component.translatable("gregecore.solar_extractor.layer", SolarDrillPartItem.layerName(selectedLayer))
                    .withStyle(ChatFormatting.GOLD));
            Component problem = getLinkProblem(getActiveLayer());
            textList.add(problem == null ?
                    Component.translatable("gregecore.solar_extractor.linked").withStyle(ChatFormatting.GREEN) :
                    problem.copy().withStyle(ChatFormatting.RED));
        }
        super.addDisplayText(textList);
    }

    @Override
    public Widget createUIWidget() {
        WidgetGroup group = new WidgetGroup(0, 0, 214, 139);
        group.addWidget(new DraggableScrollableWidgetGroup(4, 4, 206, 109).setBackground(getScreenTexture())
                .addWidget(new LabelWidget(4, 5, self().getBlockState().getBlock().getDescriptionId()))
                .addWidget(new ComponentPanelWidget(4, 17, this::addDisplayText)
                        .textSupplier(this.getLevel().isClientSide ? null : textList -> {
                            addDisplayText(textList);
                            StructureErrorText.append(this, textList);
                        })
                        .setMaxWidthLimit(194)
                        .clickHandler(this::handleDisplayClick)));
        for (int layer = 1; layer <= LAYERS; layer++) {
            addLayerButton(group, layer);
        }
        group.setBackground(GuiTextures.BACKGROUND_INVERSE);
        return group;
    }

    private void addLayerButton(WidgetGroup group, int layer) {
        IGuiTexture selected = new ColorBorderTexture(-1, 0xFFFFB347);
        group.addWidget(new ButtonWidget(4 + (layer - 1) * 69, 117, 68, 18,
                new GuiTextureGroup(GuiTextures.VANILLA_BUTTON,
                        new DynamicTexture(() -> selectedLayer == layer ? selected : IGuiTexture.EMPTY),
                        new TextTexture("gregecore.gui.solar_extractor.layer" + layer)),
                clickData -> {
                    if (!clickData.isRemote) {
                        selectLayer(layer);
                    }
                }).setHoverTooltips(Component.translatable("gregecore.gui.solar_extractor.select")));
    }

    public static final MachineDefinition SOLAR_EXTRACTOR = REGISTRATE
            .multiblock("solar_extractor", SolarExtractor::new)
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType(GregERecipeTypes.SOLAR_EXTRACTION)
            .recipeModifiers(GregEModifiers::solarExtraction, GTRecipeModifiers.OC_NON_PERFECT)
            .appearanceBlock(GreggyBlocks.HELIUM_FLUX_CASING)
            .pattern(definition -> FactoryBlockPattern.start()
                    .aisle("aaaaaaaabbbaaaaaaaa", "aaaaaaaabcbaaaaaaaa", "aaaaaaaabdbaaaaaaaa", "aaaaaaaadddaaaaaaaa", "aaaaaaaadddaaaaaaaa", "aaaaaaaadddaaaaaaaa", "aaaaaaaadddaaaaaaaa", "aaaaaaaabcbaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaabbbaaaaaaaa", "aaaaaaaacecaaaaaaaa", "aaaaaaaadedaaaaaaaa", "aaaaaaaadedaaaaaaaa", "aaaaaaaadedaaaaaaaa", "aaaaaaaadedaaaaaaaa", "aaaaaaaacecaaaaaaaa", "aaaaaaaadddaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaabbbaaaaaaaa", "aaaaaaaabcbaaaaaaaa", "aaaaaaaabdbaaaaaaaa", "aaaaaaaadddaaaaaaaa", "aaaaaaaadddaaaaaaaa", "aaaaaaaabcbaaaaaaaa", "aaaaaaaadedaaaaaaaa", "aaaaaaaadddaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaadddaaaaaaaa", "aaaaaaaadedaaaaaaaa", "aaaaaaaadddaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaadddaaaaaaaa", "aaaaaaaadedaaaaaaaa", "aaaaaaaadddaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaabcbaaaaaaaa", "aaaaaaaacecaaaaaaaa", "aaaaaaaabcbaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaadfdaaaaaaaa", "aaaaaaaddfddaaaaaaa", "aaaaaadddfdddaaaaaa", "aaaaaafffefffaaaaaa", "aaaaaadddfdddaaaaaa", "aaaaaaaddfddaaaaaaa", "aaaaaaaadfdaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaddfddaaaaaaa", "aaaaaadaaaaadaaaaaa", "aaaaaadaaaaadaaaaaa", "aaaaaafaaaaafaaaaaa", "aaaaaadaaaaadaaaaaa", "aaaaaadaaaaadaaaaaa", "aaaaaaaddfddaaaaaaa")
                    .aisle("bbbaaaaaaaaaaaaabbb", "bcbaaaaaaaaaaaaabcb", "bdbaaaaaaaaaaaaabdb", "dddaaadddfdddaaaddd", "dddaaadaaaaadaaaddd", "ddbddbdagggadbddbdd", "dcdddcfagggafcdddcd", "bddddbdagggadbddddb", "aaaaaadaaaaadaaaaaa", "aaaaaadddfdddaaaaaa")
                    .aisle("bbbaaaaaaaaaaaaabbb", "cecaaaaaaaaaaaaacec", "dedaaaaaaaaaaaaaded", "dedaaafffffffaaaded", "dedaaafaaaaafaaaded", "decddcfagggafcddced", "deeeeeeagggaeeeeeed", "cddddcfagggafcddddc", "aaaaaafaaaaafaaaaaa", "aaaaaafffffffaaaaaa")
                    .aisle("bbbaaaaaaaaaaaaabbb", "bcbaaaaaaaaaaaaabcb", "bdbaaaaaaaaaaaaabdb", "dddaaadddfdddaaaddd", "dddaaadaaaaadaaaddd", "ddbddbdagggadbddbdd", "dcdddcfagggafcdddcd", "bddddbdagggadbddddb", "aaaaaadaaaaadaaaaaa", "aaaaaadddfdddaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaddfddaaaaaaa", "aaaaaadaaaaadaaaaaa", "aaaaaadaaaaadaaaaaa", "aaaaaafaaaaafaaaaaa", "aaaaaadaaaaadaaaaaa", "aaaaaadaaaaadaaaaaa", "aaaaaaaddfddaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaadfdaaaaaaaa", "aaaaaaaddfddaaaaaaa", "aaaaaadddfdddaaaaaa", "aaaaaafffefffaaaaaa", "aaaaaadddfdddaaaaaa", "aaaaaaaddfddaaaaaaa", "aaaaaaaadfdaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaabcbaaaaaaaa", "aaaaaaaacecaaaaaaaa", "aaaaaaaabcbaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaadddaaaaaaaa", "aaaaaaaadedaaaaaaaa", "aaaaaaaadddaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaadddaaaaaaaa", "aaaaaaaadedaaaaaaaa", "aaaaaaaadddaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaabbbaaaaaaaa", "aaaaaaaabcbaaaaaaaa", "aaaaaaaabdbaaaaaaaa", "aaaaaaaadddaaaaaaaa", "aaaaaaaadddaaaaaaaa", "aaaaaaaabcbaaaaaaaa", "aaaaaaaadedaaaaaaaa", "aaaaaaaadddaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaabbbaaaaaaaa", "aaaaaaaacecaaaaaaaa", "aaaaaaaadedaaaaaaaa", "aaaaaaaadedaaaaaaaa", "aaaaaaaadedaaaaaaaa", "aaaaaaaadedaaaaaaaa", "aaaaaaaacecaaaaaaaa", "aaaaaaaadddaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaabSbaaaaaaaa", "aaaaaaaabcbaaaaaaaa", "aaaaaaaabdbaaaaaaaa", "aaaaaaaadddaaaaaaaa", "aaaaaaaadddaaaaaaaa", "aaaaaaaadddaaaaaaaa", "aaaaaaaadddaaaaaaaa", "aaaaaaaabcbaaaaaaaa", "aaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaa")
                    .where('S', Predicates.controller(Predicates.blocks(definition.getBlock())))
                    .where('a', Predicates.any())
                    .where('b', Predicates.blocks(GreggyBlocks.HELIUM_FLUX_CASING.get())
                            .or(Predicates.autoAbilities(definition.getRecipeTypes()))
                            .or(Predicates.abilities(BorePortPartMachine.BORE_PORT_ABILITY)
                                    .setExactLimit(1).setPreviewCount(1)))
                    .where('c', Predicates.blocks(GCYMBlocks.CASING_LASER_SAFE_ENGRAVING.get()))
                    .where('d', Predicates.blocks(GTBlocks.CASING_LAMINATED_GLASS.get()))
                    .where('e', Predicates.blocks(GTBlocks.SUPERCONDUCTING_COIL.get()))
                    .where('f', Predicates.blocks(GreggyBlocks.OBSIDIAN_PLATED_CASING.get()))
                    .where('g', Predicates.blocks(GreggyBlocks.CREPKIUM_COIL.get()).disableRenderFormed())
                    .build())
            .model(createWorkableCasingMachineModel(GregECore.id("block/casings/solar/helium_flux_casing"),
                    GTCEu.id("block/multiblock/gcym/large_extractor"))
                    .andThen(b -> b.addDynamicRenderer(GregERenederRegistries::createSolarExtractorRender)))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.solar_extractor1").withStyle(style -> style.withColor(0xFFD700)))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.solar_extractor2").withStyle(ChatFormatting.GOLD))
            .tooltips(Component.translatable("info.gregecore.solar_extractor3").withStyle(ChatFormatting.AQUA))
            .tooltips(Component.translatable("info.gregecore.solar_extractor4").withStyle(ChatFormatting.GRAY))
            .register();

    public static void init() {
    }
}
