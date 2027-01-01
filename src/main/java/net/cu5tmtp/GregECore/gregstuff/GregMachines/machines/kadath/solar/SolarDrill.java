package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.solar;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.gui.fancy.TabsWidget;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.feature.IMachineLife;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.gregtechceu.gtceu.common.data.GCYMBlocks;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import net.cu5tmtp.GregECore.block.solar.BorePipeBlock;
import net.cu5tmtp.GregECore.block.GreggyBlocks;
import net.cu5tmtp.GregECore.block.ModBlocks;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.solar.SolarDrillLogic.Stop;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.solar.gui.SolarDrillPage;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.solar.BorePortPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.renderRegistries.GregERenederRegistries;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.misc.FluidInputs;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.misc.RawRecipes;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.recipe.GregERecipeTypes;
import net.cu5tmtp.GregECore.item.GreggyItems;
import net.cu5tmtp.GregECore.item.SolarDrillPartItem;
import net.cu5tmtp.GregECore.item.SolarDrillPartItem.Part;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.createWorkableCasingMachineModel;
import static net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore.REGISTRATE;

public class SolarDrill extends WorkableElectricMultiblockMachine implements IMachineLife {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            SolarDrill.class, WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    public static final int HEAD_SLOT = 0;
    public static final int CORE_SLOT = 1;
    public static final int COOLING_SLOT = 2;
    public static final int MIN_RPM = 1;
    public static final int MAX_BORE_PORTS = 3;

    public static final int SHAFT_DISTANCE = 10;
    private static final int BLOCKS_PER_ROW = 9;
    private static final int[] ROW_TICKS = {200, 400, 800};
    private static final long BASE_EU = GTValues.V[GTValues.UIV];
    private static final int SEARCH_DELAY = 100;
    private static final int POWER_DELAY = 40;
    private static final int RETRY_DELAY = 20;
    private static final int PIPE_LAYING_TICKS = 5;
    private static final int PIPE_SCAN_INTERVAL = 20;
    private static final int WALL_DISTANCE = 2;

    @Persisted
    private final CustomItemStackHandler partSlots;
    @Persisted
    @DescSynced
    private int targetRpm = SolarDrillPartItem.BASE_RPM;
    @Persisted
    @DescSynced
    private int currentRpm = 0;
    @Persisted
    private int coolantTicks = 0;
    @Persisted
    private double rowProgress = 0;
    @Persisted
    private double wear = 0;
    @DescSynced
    private int headTier = 0;
    @DescSynced
    private int drillDepth = 0;
    @DescSynced
    private int drillLayer = 0;
    @DescSynced
    private int brokenHeadTier = 0;
    @DescSynced
    private long headBrokenAt = Long.MIN_VALUE / 2;

    @Nullable
    private Row row;
    private int searchDelay = 0;
    private int layingDelay = 0;
    private int pipeLayer = 0;
    private long pipeScannedAt = -PIPE_SCAN_INTERVAL;
    private int retryDelay = 0;
    @Nullable
    private Stop retryReason;

    private record Row(int y, int layer) {
    }

    public SolarDrill(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
        this.partSlots = new CustomItemStackHandler(3) {
            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }

            @Override
            public boolean isItemValid(int slot, @NotNull ItemStack stack) {
                return SolarDrillPartItem.getTier(stack, Part.values()[slot]) > 0;
            }

            @Override
            public void onContentsChanged(int slot) {
                super.onContentsChanged(slot);
                if (isRemote()) {
                    return;
                }
                updateShownParts();
                if (slot == COOLING_SLOT) {
                    setTargetRpm(targetRpm);
                }
            }
        };
    }

    @Override
    public @NotNull ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    protected RecipeLogic createRecipeLogic(Object... args) {
        return new SolarDrillLogic(this);
    }

    public CustomItemStackHandler getPartSlots() {
        return partSlots;
    }

    public int getTargetRpm() {
        return targetRpm;
    }

    public void setTargetRpm(int rpm) {
        targetRpm = Mth.clamp(rpm, MIN_RPM, getRpmLimit());
    }

    public int getRpmLimit() {
        int cooling = getPartTier(Part.COOLING);
        return cooling == 0 ? SolarDrillPartItem.HIGHEST_RPM : SolarDrillPartItem.getMaxRpm(cooling);
    }

    private int getPartTier(Part part) {
        return SolarDrillPartItem.getTier(partSlots.getStackInSlot(part.ordinal()), part);
    }

    public int getCurrentRpm() {
        return currentRpm;
    }

    public int getHeadTier() {
        return headTier;
    }

    public int getDrillDepth() {
        return drillDepth;
    }

    public int getDrilledLayer() {
        return drillLayer;
    }

    public int getBrokenHeadTier() {
        return brokenHeadTier;
    }

    public long getHeadBrokenAt() {
        return headBrokenAt;
    }

    public void clearClientSlots() {
        if (isRemote()) {
            for (int slot = 0; slot < partSlots.getSlots(); slot++) {
                partSlots.setStackInSlot(slot, ItemStack.EMPTY);
            }
        }
    }

    private void updateShownParts() {
        headTier = getPartTier(Part.HEAD);
    }

    void updateShownRow() {
        drillLayer = row == null ? 0 : row.layer();
        drillDepth = row == null ? 0 : getShaftTop().getY() - row.y();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (!isRemote()) {
            updateShownParts();
        }
    }

    private static double speedOf(int rpm) {
        return rpm / (double) SolarDrillPartItem.BASE_RPM;
    }

    private static long energyFor(int rpm) {
        return Math.round(BASE_EU * speedOf(rpm));
    }

    public double getRowProgress() {
        return rowProgress;
    }

    private boolean isLayingPipe() {
        return row != null && row.layer() == 0;
    }

    private int drilledLayer() {
        return row == null ? 1 : Math.max(1, row.layer());
    }

    public int getRowDuration() {
        int layer = drilledLayer();
        return (int) Math.ceil(ROW_TICKS[layer - 1] / speedOf(currentRpm > 0 ? currentRpm : targetRpm));
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        resetSearch();
    }

    @Override
    public void onStructureInvalid() {
        resetSearch();
        super.onStructureInvalid();
    }

    private void resetSearch() {
        row = null;
        updateShownRow();
        searchDelay = 0;
        retryDelay = 0;
    }

    private static Stop stopped(String reason, Object... args) {
        return new Stop(Component.translatable("gregecore.solar_drill.stop." + reason, args), false);
    }

    private Stop retryLater(String reason, int delay) {
        retryDelay = delay;
        retryReason = new Stop(Component.translatable("gregecore.solar_drill.stop." + reason), true);
        return retryReason;
    }

    @Nullable
    Stop drillTick() {
        if (!(getLevel() instanceof ServerLevel level)) return null;
        int head = getPartTier(Part.HEAD);
        int core = getPartTier(Part.CORE);
        int cooling = getPartTier(Part.COOLING);
        if (retryDelay > 0) {
            retryDelay--;
            return retryReason;
        }
        if (!isShaftLoaded(level)) return retryLater("unloaded", RETRY_DELAY);
        if (row == null) {
            if (searchDelay > 0) {
                searchDelay--;
                return stopped("no_sun");
            }
            row = findRow(level);
            if (row == null) {
                searchDelay = SEARCH_DELAY;
                rowProgress = 0;
                return stopped("no_sun");
            }
        }
        BlockState center = level.getBlockState(getShaftTop().atY(row.y()));
        if (!BorePipeBlock.isPipe(center) && !center.canBeReplaced() && layerOf(center) == 0) {
            return stopped("blocked", center.getBlock().getName());
        }
        if (row.layer() == 0) {
            if (layingDelay > 0) {
                layingDelay--;
                return null;
            }
            if (!layPipe(level)) return retryLater("no_pipes", RETRY_DELAY);
            layingDelay = PIPE_LAYING_TICKS - 1;
            row = findRow(level);
            return null;
        }
        if (head == 0) return stopped("no_head");
        if (core == 0) return stopped("no_core");
        if (cooling == 0) return stopped("no_cooling");
        if (row.layer() > core) return stopped("weak_core", SolarDrillPartItem.layerName(row.layer()));
        if (row.layer() > head) return stopped("weak_head", SolarDrillPartItem.layerName(row.layer()));
        if (rowProgress >= 1) {
            return finishRow(level) ? null : retryLater("no_pipes", RETRY_DELAY);
        }
        if (coolantTicks <= 0) {
            int target = Math.min(targetRpm, SolarDrillPartItem.getMaxRpm(cooling));
            if (!hasEnergy(target)) return retryLater("no_power", POWER_DELAY);
            int needed = SolarDrillPartItem.getCoolantFor(cooling, target);
            int drained = FluidInputs.drain(this, GreggyItems.LENG_CRYOFLUID, needed, IFluidHandler.FluidAction.EXECUTE);
            if (drained <= 0) return retryLater("no_coolant", RETRY_DELAY);
            currentRpm = drained >= needed ? target :
                    Mth.clamp(SolarDrillPartItem.getRpmFor(cooling, drained), MIN_RPM, target);
            coolantTicks = SolarDrillPartItem.COOLANT_CYCLE;
        }
        if (!hasEnergy(currentRpm)) return retryLater("no_power", POWER_DELAY);
        energyContainer.changeEnergy(-energyFor(currentRpm));
        coolantTicks--;
        double speed = speedOf(currentRpm);
        double step = Math.min(1 - rowProgress, speed / ROW_TICKS[row.layer() - 1]);
        rowProgress += step;
        wearHead(level, step * BLOCKS_PER_ROW * speed);
        return null;
    }

    private boolean hasEnergy(int rpm) {
        return energyContainer != null && energyContainer.getEnergyStored() >= energyFor(rpm);
    }

    private void wearHead(ServerLevel level, double amount) {
        wear += amount;
        int damage = (int) wear;
        if (damage <= 0) return;
        wear -= damage;
        ItemStack head = partSlots.getStackInSlot(HEAD_SLOT).copy();
        head.setDamageValue(head.getDamageValue() + damage);
        if (head.getDamageValue() >= head.getMaxDamage()) {
            brokenHeadTier = getPartTier(Part.HEAD);
            headBrokenAt = level.getGameTime();
            head = ItemStack.EMPTY;
            level.playSound(null, getPos(), SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 2.0F, 0.6F);
        }
        partSlots.setStackInSlot(HEAD_SLOT, head);
    }

    private BlockPos getShaftTop() {
        return getPos().relative(getFrontFacing().getOpposite(), SHAFT_DISTANCE).below();
    }

    private static List<BlockPos> rowPositions(BlockPos center) {
        List<BlockPos> positions = new ArrayList<>(BLOCKS_PER_ROW);
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                positions.add(center.offset(x, 0, z));
            }
        }
        return positions;
    }

    private boolean isShaftLoaded(ServerLevel level) {
        BlockPos top = getShaftTop();
        return level.isLoaded(top.offset(-WALL_DISTANCE, 0, -WALL_DISTANCE)) &&
                level.isLoaded(top.offset(-WALL_DISTANCE, 0, WALL_DISTANCE)) &&
                level.isLoaded(top.offset(WALL_DISTANCE, 0, -WALL_DISTANCE)) &&
                level.isLoaded(top.offset(WALL_DISTANCE, 0, WALL_DISTANCE));
    }

    private static int layerOf(BlockState state) {
        for (int i = 0; i < GreggyBlocks.SUN_LAYERS.length; i++) {
            if (state.is(GreggyBlocks.SUN_LAYERS[i].get())) {
                return i + 1;
            }
        }
        return 0;
    }

    @Nullable
    private Row findRow(ServerLevel level) {
        BlockPos top = getShaftTop();
        Row gap = null;
        for (int y = top.getY(); y >= level.getMinBuildHeight(); y--) {
            BlockPos center = top.atY(y);
            int layer = 0;
            for (BlockPos pos : rowPositions(center)) {
                layer = Math.max(layer, layerOf(level.getBlockState(pos)));
            }
            boolean pipe = BorePipeBlock.isPipe(level.getBlockState(center));
            if (gap == null && layer == 0 && !pipe) {
                gap = new Row(y, 0);
            }
            if (gap != null && (layer > 0 || pipe || wallLayer(level, center) > 0)) {
                return gap;
            }
            if (layer > 0) {
                return new Row(y, layer);
            }
        }
        return null;
    }

    private boolean layPipe(ServerLevel level) {
        BlockPos center = getShaftTop().atY(row.y());
        if (BorePipeBlock.isPipe(level.getBlockState(center))) return true;
        BorePipeBlock pipe = (BorePipeBlock) ModBlocks.SOLAR_BORE_PIPE.get();
        if (!RawRecipes.consume(this, GTRecipeBuilder.ofRaw().inputItems(new ItemStack(pipe)).buildRawRecipe())) {
            return false;
        }
        level.setBlockAndUpdate(center, pipe.withConnections(level, center));
        pipeScannedAt = -PIPE_SCAN_INTERVAL;
        return true;
    }

    private boolean finishRow(ServerLevel level) {
        if (!layPipe(level)) return false;
        for (BlockPos pos : rowPositions(getShaftTop().atY(row.y()))) {
            if (layerOf(level.getBlockState(pos)) > 0) {
                level.destroyBlock(pos, false);
            }
        }
        row = findRow(level);
        rowProgress = 0;
        return true;
    }

    public int getPipeLayer() {
        if (!isFormed() || !(getLevel() instanceof ServerLevel level)) return 0;
        long time = level.getGameTime();
        if (time < pipeScannedAt || time - pipeScannedAt >= PIPE_SCAN_INTERVAL) {
            if (isShaftLoaded(level)) {
                pipeLayer = scanPipeLayer(level, getShaftTop());
                pipeScannedAt = time;
            }
        }
        return pipeLayer;
    }

    private static int scanPipeLayer(ServerLevel level, BlockPos top) {
        int layer = 0;
        for (int y = top.getY(); y >= level.getMinBuildHeight(); y--) {
            BlockPos center = top.atY(y);
            if (!BorePipeBlock.isPipe(level.getBlockState(center))) break;
            layer = Math.max(layer, wallLayer(level, center));
        }
        return layer;
    }

    private static int wallLayer(ServerLevel level, BlockPos center) {
        int layer = 0;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            layer = Math.max(layer, layerOf(level.getBlockState(center.relative(side, WALL_DISTANCE))));
        }
        return layer;
    }

    @Override
    public void addDisplayText(@NotNull List<Component> textList) {
        if (!isFormed()) {
            textList.add(Component.translatable("gtceu.multiblock.invalid_structure").withStyle(ChatFormatting.RED));
            return;
        }
        if (recipeLogic.isSuspend()) {
            textList.add(Component.translatable("gregecore.solar_drill.paused").withStyle(ChatFormatting.YELLOW));
        } else if (recipeLogic.isWorking()) {
            textList.add(Component.translatable(isLayingPipe() ? "gregecore.solar_drill.laying" : "gregecore.solar_drill.drilling").withStyle(ChatFormatting.GREEN));
        } else {
            for (Component reason : recipeLogic.getFancyTooltip()) {
                textList.add(reason.copy().withStyle(ChatFormatting.RED));
            }
        }
        if (row != null && row.layer() > 0) {
            textList.add(Component.translatable("gregecore.solar_drill.layer", SolarDrillPartItem.layerName(row.layer()))
                    .withStyle(ChatFormatting.GOLD));
            textList.add(Component.translatable("gregecore.solar_drill.depth",
                    String.valueOf(getShaftTop().getY() - row.y())).withStyle(ChatFormatting.GRAY));
            textList.add(Component.translatable("gregecore.solar_drill.progress",
                    String.valueOf((int) (rowProgress * 100))).withStyle(ChatFormatting.AQUA));
        }
        int reached = getPipeLayer();
        if (reached > 0) {
            textList.add(Component.translatable("gregecore.solar_drill.pipe_layer", SolarDrillPartItem.layerName(reached))
                    .withStyle(ChatFormatting.YELLOW));
        }
        if (recipeLogic.isWorking() && row != null && row.layer() > 0) {
            textList.add(Component.translatable("gregecore.solar_drill.current_rpm",
                    FormattingUtil.formatNumbers(currentRpm)).withStyle(ChatFormatting.WHITE));
            if (currentRpm < targetRpm) {
                textList.add(Component.translatable("gregecore.solar_drill.low_coolant").withStyle(ChatFormatting.RED));
            }
        }
    }

    public void addSpeedText(List<Component> textList) {
        int cooling = getPartTier(Part.COOLING);
        double speed = speedOf(targetRpm);
        if (cooling > 0) {
            textList.add(Component.translatable("gregecore.solar_drill.max_rpm",
                    FormattingUtil.formatNumbers(SolarDrillPartItem.getMaxRpm(cooling))).withStyle(ChatFormatting.GOLD));
        }
        textList.add(Component.translatable("gregecore.solar_drill.speed",
                FormattingUtil.formatNumber2Places(speed)).withStyle(ChatFormatting.GREEN));
        textList.add(Component.translatable("gregecore.solar_drill.wear",
                FormattingUtil.formatNumber2Places(speed)).withStyle(ChatFormatting.RED));
    }

    public void addUsageText(List<Component> textList) {
        int cooling = getPartTier(Part.COOLING);
        double speed = speedOf(targetRpm);
        textList.add(Component.translatable("gregecore.solar_drill.energy",
                FormattingUtil.formatNumbers(energyFor(targetRpm))).withStyle(ChatFormatting.YELLOW));
        if (cooling > 0) {
            textList.add(Component.translatable("gregecore.solar_drill.coolant",
                    FormattingUtil.formatNumbers(SolarDrillPartItem.getCoolantFor(cooling, targetRpm)),
                    String.valueOf(SolarDrillPartItem.COOLANT_CYCLE)).withStyle(ChatFormatting.AQUA));
        }
        ItemStack head = partSlots.getStackInSlot(HEAD_SLOT);
        if (!head.isEmpty()) {
            double blocks = (head.getMaxDamage() - head.getDamageValue()) / speed;
            int layer = drilledLayer();
            long seconds = Math.round(blocks / BLOCKS_PER_ROW * ROW_TICKS[layer - 1] / speed / 20);
            textList.add(Component.translatable("gregecore.solar_drill.head_life",
                    FormattingUtil.formatNumbers((long) blocks),
                    String.format("%d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60))
                    .withStyle(ChatFormatting.WHITE));
        }
    }

    public void addStatusText(List<Component> textList) {
        if (!isFormed()) {
            textList.add(Component.translatable("gtceu.multiblock.invalid_structure").withStyle(ChatFormatting.RED));
            return;
        }
        List<Component> missing = new ArrayList<>();
        for (Part part : Part.values()) {
            if (getPartTier(part) == 0) {
                missing.add(Component.translatable("gregecore.gui.solar_drill." + part.name().toLowerCase(Locale.ROOT)));
            }
        }
        if (!missing.isEmpty()) {
            textList.add(Component.translatable("gregecore.solar_drill.missing",
                    ComponentUtils.formatList(missing, Component.literal(", "))).withStyle(ChatFormatting.RED));
        } else if (recipeLogic.isSuspend()) {
            textList.add(Component.translatable("gregecore.solar_drill.paused").withStyle(ChatFormatting.YELLOW));
        } else if (recipeLogic.isWorking()) {
            textList.add(Component.translatable("gregecore.solar_drill.ready").withStyle(ChatFormatting.GREEN));
            textList.add(Component.translatable("gregecore.gui.solar_drill.locked").withStyle(ChatFormatting.GRAY));
        } else {
            List<Component> reasons = recipeLogic.getFancyTooltip();
            for (Component reason : reasons) {
                textList.add(reason.copy().withStyle(ChatFormatting.RED));
            }
            if (reasons.isEmpty()) {
                textList.add(Component.translatable("gregecore.solar_drill.ready").withStyle(ChatFormatting.GREEN));
            }
        }
    }

    @Override
    public void attachSideTabs(TabsWidget sideTabs) {
        super.attachSideTabs(sideTabs);
        sideTabs.attachSubTab(new SolarDrillPage(this));
    }

    @Override
    public void onMachineRemoved() {
        clearInventory(partSlots);
    }

    public static final MachineDefinition SOLAR_DRILL = REGISTRATE
            .multiblock("solar_drill", SolarDrill::new)
            .rotationState(RotationState.NON_Y_AXIS)
            .allowExtendedFacing(false)
            .recipeType(GregERecipeTypes.DUMMYRECIPE)
            .appearanceBlock(GCYMBlocks.CASING_STRESS_PROOF)
            .pattern(definition -> FactoryBlockPattern.start()
                    .aisle("aaaaaaaaaabaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaabcbaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaabcbaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaabcccbaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaaeaaaaaaaaaa", "aaaaaaaaaaeaaaaaaaaaa", "aaaaaaaaaaeaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaabcccbaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaaeaaaaaaaaaa", "aaaaaaaaaaeaaaaaaaaaa", "aaaaaaaaaaeaaaaaaaaaa", "aaaaaaaaaaeaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaabbbbbbbaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaaeaaaaaaaaaa", "aaaaaaaaaaeaaaaaaaaaa", "aaaaaaaaaaeaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaabcccbcccbaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaafgfaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaabccccbccccbaaaaa", "aaaaaaaaaahaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaafghgfaaaaaaaa", "aaaaaaaaaagaaaaaaaaaa", "aaaaaaaaaagaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaabbbcccbbbcccbbbaaa", "aaaaaaaaahhhaaaaaaaaa", "aaaaaaaaaahaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaahaaaaaaaaaa", "aaaaaaaaaahaaaaaaaaaa", "aaaaaaaffgagffaaaaaaa", "aaaaaaaafaaafaaaaaaaa", "aaaaaaaafaaafaaaaaaaa", "aaaaaaaaaagaaaaaaaaaa", "aaaaaaaaaagaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa")
                    .aisle("abbccbccbaaabccbccbba", "aaaaaaaahaaahaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaahaaaaaaaaaa", "aaaaaaaaaahaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaafggaaaggfaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaafafaaaaaaaaa", "aaaaaaaaafafaaaaaaaaa", "aaaaaaaaafgfaaaaaaaaa", "aaaaaaaaaafaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa")
                    .aisle("bccccbbbbaaabbbbccccb", "addddaahhaaahhaadddda", "aadedaaahaaahaaadedaa", "aadedaaaaaaaaaaadedaa", "aadeddaaaaaaaaaddedaa", "aaddedaaaaaaaaadeddaa", "aaadedaaaaaaaaadedaaa", "aaadedaaaaaaaaadedaaa", "aaadeddaaahaaaddedaaa", "aaaddedaahahaadeddaaa", "aaaadedaahahaadedaaaa", "aaaadedahaaahadedaaaa", "aaaadddahaaahadddaaaa", "aaaaadghaaaaahgdaaaaa", "aaaaaaagaaaaagaaaaaaa", "aaaaaaagaaaaagaaaaaaa", "aaaaaaaagaaagaaaaaaaa", "aaaaaaaagaaagaaaaaaaa", "aaaaaaaaagagaaaaaaaaa", "aaaaaaaaafafaaaaaaaaa", "aaaaaaaaaafaaaaaaaaaa", "aaaaaaaaaafaaaaaaaaaa", "aaaaaaaaaafaaaaaaaaaa")
                    .aisle("abbccbccbaaabccbccbba", "aaaaaaaahaaahaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaahaaaaaaaaaa", "aaaaaaaaaahaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaafggaaaggfaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaafafaaaaaaaaa", "aaaaaaaaafafaaaaaaaaa", "aaaaaaaaafgfaaaaaaaaa", "aaaaaaaaaafaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaabbbcccbbbcccbbbaaa", "aaaaaaaaahhhaaaaaaaaa", "aaaaaaaaaahaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaahaaaaaaaaaa", "aaaaaaaaaahaaaaaaaaaa", "aaaaaaaffgagffaaaaaaa", "aaaaaaaafaaafaaaaaaaa", "aaaaaaaafaaafaaaaaaaa", "aaaaaaaaaagaaaaaaaaaa", "aaaaaaaaaagaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaabccccbccccbaaaaa", "aaaaaaaaaahaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaafghgfaaaaaaaa", "aaaaaaaaaagaaaaaaaaaa", "aaaaaaaaaagaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaabcccbcccbaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaafgfaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaabbbbbbbaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaaeaaaaaaaaaa", "aaaaaaaaaaeaaaaaaaaaa", "aaaaaaaaaaeaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaabcccbaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaaeaaaaaaaaaa", "aaaaaaaaaaeaaaaaaaaaa", "aaaaaaaaaaeaaaaaaaaaa", "aaaaaaaaaaeaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaabcccbaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaaeaaaaaaaaaa", "aaaaaaaaaaeaaaaaaaaaa", "aaaaaaaaaaeaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaabcbaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaabcbaaaaaaaaa", "aaaaaaaaaadaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaSaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaa")
                    .where('S', Predicates.controller(Predicates.blocks(definition.getBlock())))
                    .where('a', Predicates.any())
                    .where('b', Predicates.blocks(GCYMBlocks.CASING_STRESS_PROOF.get())
                            .or(Predicates.autoAbilities(definition.getRecipeTypes()))
                            .or(Predicates.abilities(BorePortPartMachine.BORE_PORT_ABILITY)
                                    .setMaxGlobalLimited(MAX_BORE_PORTS, 1)))
                    .where('c', Predicates.blocks(GCYMBlocks.CASING_LASER_SAFE_ENGRAVING.get()))
                    .where('d', Predicates.blocks(GCYMBlocks.CASING_LARGE_SCALE_ASSEMBLING.get()))
                    .where('e', Predicates.blocks(GreggyBlocks.OBSIDIAN_PLATED_CASING.get()))
                    .where('f', Predicates.frames(GTMaterials.HastelloyC276))
                    .where('g', Predicates.blocks(GreggyBlocks.HELIUM_FLUX_CASING.get()))
                    .where('h', Predicates.frames(GTMaterials.TungstenCarbide))
                    .build())
            .model(createWorkableCasingMachineModel(GTCEu.id("block/casings/gcym/stress_proof_casing"),
                    GTCEu.id("block/multiblock/bedrock_ore_miner"))
                    .andThen(b -> b.addDynamicRenderer(GregERenederRegistries::createSolarDrillRender)))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.solar_drill1").withStyle(style -> style.withColor(0xFFD700)))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.solar_drill2").withStyle(ChatFormatting.GOLD))
            .tooltips(Component.translatable("info.gregecore.solar_drill3").withStyle(ChatFormatting.AQUA))
            .tooltips(Component.translatable("info.gregecore.solar_drill4").withStyle(ChatFormatting.RED))
            .tooltips(Component.translatable("info.gregecore.solar_drill5").withStyle(ChatFormatting.GRAY))
            .register();

    public static void init() {
    }
}
