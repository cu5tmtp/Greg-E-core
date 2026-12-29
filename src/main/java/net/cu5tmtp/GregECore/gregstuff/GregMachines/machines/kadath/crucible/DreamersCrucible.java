package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.crucible;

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
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import net.cu5tmtp.GregECore.block.GreggyBlocks;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.crucible.gui.CruciblePage;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.crucible.gui.JournalPage;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.renderRegistries.GregERenederRegistries;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible.DreamAlloy;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible.DreamCell;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible.DreamLayout;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible.DreamMap;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible.DreamMelt;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible.DreamMetal;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.misc.FluidInputs;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.misc.RawRecipes;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.recipe.GregERecipeTypes;
import net.cu5tmtp.GregECore.item.CrucibleLiningItem;
import net.cu5tmtp.GregECore.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.createWorkableCasingMachineModel;
import static net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore.REGISTRATE;

public class DreamersCrucible extends WorkableElectricMultiblockMachine implements IMachineLife {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            DreamersCrucible.class, WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    public static final int LADLES = 2;
    public static final int SAMPLE_VOLUME = 300;

    public static final int POUR_TICKS = 10;
    public static final int LADLE_HOLD_TICKS = 24;
    public static final int NO_COLOR = -1;

    private static final int TILT_TICKS = 16;
    private static final int STALL_TICKS = 40;
    private static final int SHOWN_INTERVAL = 10;
    private static final long NEVER = Long.MIN_VALUE / 2;
    private static final String DATA_KEY = "DreamersCrucible";
    private static final int NO_LADLE = -1;
    private static final int POUR_PER_TICK = 20;
    private static final int DEFAULT_AMOUNT = 144;
    private static final long ENERGY = GTValues.V[GTValues.UIV];

    @Persisted
    private final CustomItemStackHandler liningSlot;
    @Persisted
    @DescSynced
    private int amount = DEFAULT_AMOUNT;

    private final DreamMelt melt = new DreamMelt();
    private final String[] ladles = {"", ""};
    @Nullable
    private DreamMap.Hint hint;
    private Component message = Component.empty();
    @DescSynced
    private int pouringLadle = NO_LADLE;
    @DescSynced
    private int flowLadle = NO_LADLE;
    @DescSynced
    private long flowedAt = NEVER;
    @DescSynced
    private int meltVolume;
    @DescSynced
    private int shownCapacity;
    @DescSynced
    private int meltColor;
    @DescSynced
    private int firstColor = NO_COLOR;
    @DescSynced
    private int secondColor = NO_COLOR;
    @DescSynced
    private ItemStack castItem = ItemStack.EMPTY;
    @DescSynced
    private long castAt = NEVER;
    @DescSynced
    private long lostAt = NEVER;
    @DescSynced
    private boolean ladleResting;
    private int tiltLeft;
    private int stalledTicks;
    private int pourLeft;
    private int pourTotal;

    public DreamersCrucible(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
        this.liningSlot = new CustomItemStackHandler(1) {
            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }

            @Override
            public boolean isItemValid(int slot, @NotNull ItemStack stack) {
                return CrucibleLiningItem.getCapacity(stack) > 0;
            }
        };
    }

    @Override
    public @NotNull ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    protected RecipeLogic createRecipeLogic(Object... args) {
        return new DreamersCrucibleLogic(this);
    }

    public CustomItemStackHandler getLiningSlot() {
        return liningSlot;
    }

    public void clearClientSlot() {
        if (isRemote()) {
            liningSlot.setStackInSlot(0, ItemStack.EMPTY);
        }
    }

    public boolean hasMelt() {
        return !melt.isEmpty();
    }

    public DreamMelt getMelt() {
        return melt;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = Mth.clamp(amount, 1, CrucibleLiningItem.HIGHEST_CAPACITY);
    }

    public boolean isFlowing(int ladle, long flowAge) {
        return flowLadle == ladle && flowAge < POUR_TICKS;
    }

    public boolean isLadleTilted(int ladle, long flowAge) {
        return pouringLadle == ladle && !ladleResting || flowLadle == ladle && flowAge < LADLE_HOLD_TICKS;
    }

    public long getFlowedAt() {
        return flowedAt;
    }

    void restLadle() {
        ladleResting = isPouring();
    }

    public int getLadleColor(int ladle) {
        return ladle == 0 ? firstColor : secondColor;
    }

    public float getMeltFill() {
        return shownCapacity == 0 ? 0.0F : Mth.clamp(meltVolume / (float) shownCapacity, 0.0F, 1.0F);
    }

    public int getMeltColor() {
        return meltColor;
    }

    public ItemStack getCastItem() {
        return castItem;
    }

    public long getCastAt() {
        return castAt;
    }

    public long getLostAt() {
        return lostAt;
    }

    void updateShown() {
        if (!(getLevel() instanceof ServerLevel level) || level.getGameTime() % SHOWN_INTERVAL != 0) {
            return;
        }
        showMelt(DreamMap.get(level).getLayout(level));
    }

    private void showMelt(DreamLayout layout) {
        meltVolume = melt.volume();
        shownCapacity = getCapacity();
        firstColor = shownColor(layout, 0);
        secondColor = shownColor(layout, 1);
        double red = 0;
        double green = 0;
        double blue = 0;
        int total = 0;
        for (DreamMelt.Step step : melt.steps()) {
            DreamMetal metal = layout.metal(step.metal());
            if (metal != null) {
                red += (metal.color() >> 16 & 0xFF) * (double) step.amount();
                green += (metal.color() >> 8 & 0xFF) * (double) step.amount();
                blue += (metal.color() & 0xFF) * (double) step.amount();
                total += step.amount();
            }
        }
        if (total > 0) {
            meltColor = (int) (red / total) << 16 | (int) (green / total) << 8 | (int) (blue / total);
        }
    }

    private int shownColor(DreamLayout layout, int ladle) {
        DreamMetal metal = ladleMetal(layout, ladle);
        boolean filled = isFormed() && (isFlowing(ladle, getLevel().getGameTime() - flowedAt) ||
                drainMetal(this, metal, 1, IFluidHandler.FluidAction.SIMULATE) > 0);
        return filled ? metal.color() : NO_COLOR;
    }

    public boolean isPouring() {
        return pouringLadle != NO_LADLE;
    }

    int getPourTotal() {
        return pourTotal;
    }

    int getPourLeft() {
        return pourLeft;
    }

    private int getCapacity() {
        return CrucibleLiningItem.getCapacity(liningSlot.getStackInSlot(0));
    }

    private int ladleIndex(DreamLayout layout, int ladle) {
        for (int i = 0; i < layout.metals().size(); i++) {
            if (layout.metals().get(i).id().equals(ladles[ladle])) {
                return i;
            }
        }
        return ladle % layout.metals().size();
    }

    private DreamMetal ladleMetal(DreamLayout layout, int ladle) {
        return layout.metals().get(ladleIndex(layout, ladle));
    }

    public void changeMetal(int ladle, int step) {
        if (getLevel() instanceof ServerLevel level && pouringLadle != ladle) {
            DreamLayout layout = DreamMap.get(level).getLayout(level);
            int next = Math.floorMod(ladleIndex(layout, ladle) + step, layout.metals().size());
            ladles[ladle] = layout.metals().get(next).id();
            showMelt(layout);
            markDirty();
        }
    }

    private void say(String key, ChatFormatting color, Object... args) {
        message = Component.translatable("gregecore.dreamers_crucible." + key, args).withStyle(color);
    }

    private void play(ServerLevel level, SoundEvent sound, float pitch) {
        level.playSound(null, getPos(), sound, SoundSource.BLOCKS, 1.0F, pitch);
    }

    public void pour(int ladle) {
        if (!isFormed() || !(getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (pouringLadle == ladle) {
            stopPouring();
            return;
        }
        if (getCapacity() == 0) {
            say("no_lining", ChatFormatting.RED);
        } else if (melt.volume() >= getCapacity()) {
            say("full", ChatFormatting.RED);
        } else {
            DreamMetal metal = ladleMetal(DreamMap.get(level).getLayout(level), ladle);
            if (drainMetal(this, metal, 1, IFluidHandler.FluidAction.SIMULATE) <= 0) {
                say("no_metal", ChatFormatting.RED, metalName(metal));
                return;
            }
            message = Component.empty();
            ladles[ladle] = metal.id();
            tiltLeft = isLadleTilted(ladle, level.getGameTime() - flowedAt) ? 0 : TILT_TICKS;
            pouringLadle = ladle;
            ladleResting = recipeLogic.isSuspend();
            stalledTicks = 0;
            pourTotal = amount;
            pourLeft = amount;
        }
    }

    private void stopPouring() {
        pouringLadle = NO_LADLE;
        ladleResting = false;
        pourTotal = 0;
        pourLeft = 0;
    }

    private static int drainMetal(DreamersCrucible machine, DreamMetal metal, int amount, IFluidHandler.FluidAction action) {
        int drained = 0;
        for (Fluid fluid : metal.fluids()) {
            if (drained < amount) {
                drained += FluidInputs.drain(machine, fluid, amount - drained, action);
            }
        }
        return drained;
    }

    boolean pourTick() {
        if (!(getLevel() instanceof ServerLevel level) || !isFormed()) {
            stopPouring();
            return true;
        }
        if (energyContainer == null || energyContainer.getEnergyStored() < ENERGY) {
            if (++stalledTicks >= STALL_TICKS) {
                restLadle();
            }
            return false;
        }
        stalledTicks = 0;
        if (ladleResting) {
            ladleResting = false;
            tiltLeft = TILT_TICKS;
        }
        if (tiltLeft > 0) {
            tiltLeft--;
            return true;
        }
        DreamMap map = DreamMap.get(level);
        DreamLayout layout = map.getLayout(level);
        DreamMetal metal = layout.metal(ladles[pouringLadle]);
        if (metal == null) {
            stopPouring();
            return true;
        }
        int room = getCapacity() - melt.volume();
        int wanted = Math.min(POUR_PER_TICK, Math.min(pourLeft, room));
        int available = wanted <= 0 ? 0 : drainMetal(this, metal, wanted, IFluidHandler.FluidAction.SIMULATE);
        if (available <= 0) {
            say(room <= 0 ? "full" : "no_metal", ChatFormatting.RED, metalName(metal));
            stopPouring();
            return true;
        }
        energyContainer.changeEnergy(-ENERGY);
        int used = 0;
        DreamMelt.Outcome outcome = DreamMelt.Outcome.MOVED;
        while (used < available && outcome == DreamMelt.Outcome.MOVED) {
            outcome = melt.pour(layout.zones(), metal);
            if (outcome != DreamMelt.Outcome.EDGE) {
                used++;
            }
        }
        if (used > 0) {
            drainMetal(this, metal, used, IFluidHandler.FluidAction.EXECUTE);
            map.learnMetal(metal);
            flowLadle = pouringLadle;
            flowedAt = level.getGameTime();
        }
        map.reveal(melt.x(), melt.y());
        pourLeft -= used;
        if (outcome == DreamMelt.Outcome.LOST) {
            loseMelt(level);
        } else if (outcome == DreamMelt.Outcome.EDGE) {
            say("edge", ChatFormatting.RED);
            stopPouring();
        } else if (pourLeft <= 0) {
            stopPouring();
        }
        showMelt(layout);
        markDirty();
        return true;
    }

    private void loseMelt(ServerLevel level) {
        melt.clear();
        stopPouring();
        lostAt = level.getGameTime();
        insert(new ItemStack(ModItems.DREAM_DROSS.get()));
        say("lost", ChatFormatting.RED);
        play(level, SoundEvents.LAVA_EXTINGUISH, 0.6F);
    }

    private boolean insert(ItemStack stack) {
        return RawRecipes.insert(this, GTRecipeBuilder.ofRaw().outputItems(stack).buildRawRecipe());
    }

    public void takeSample() {
        if (!isFormed() || isPouring() || !(getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (melt.isEmpty()) {
            say("no_melt", ChatFormatting.RED);
            return;
        }
        if (getCapacity() - melt.volume() < SAMPLE_VOLUME) {
            say("sample_full", ChatFormatting.RED);
            return;
        }
        DreamMap map = DreamMap.get(level);
        DreamMap.Hint found = map.findHint(map.getLayout(level), melt.x(), melt.y());
        if (found == null) {
            say("all_found", ChatFormatting.GREEN);
            return;
        }
        melt.addSample(SAMPLE_VOLUME);
        hint = found;
        showMelt(map.getLayout(level));
        say("sampled", ChatFormatting.LIGHT_PURPLE);
        play(level, SoundEvents.BREWING_STAND_BREW, 0.8F);
        markDirty();
    }

    public void cast() {
        if (!isFormed() || isPouring() || !(getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (melt.isEmpty()) {
            say("no_melt", ChatFormatting.RED);
            return;
        }
        DreamMap map = DreamMap.get(level);
        DreamLayout layout = map.getLayout(level);
        DreamAlloy alloy = layout.alloyAt(melt.x(), melt.y());
        if (alloy == null) {
            say("nothing_here", ChatFormatting.RED);
            return;
        }
        if (!insert(alloy.item().copy())) {
            say("no_space", ChatFormatting.RED);
            return;
        }
        boolean discovered = map.discover(alloy);
        melt.clear();
        castItem = alloy.item().copy();
        castAt = level.getGameTime();
        showMelt(layout);
        say(discovered ? "discovered" : "cast", ChatFormatting.GOLD, alloy.item().getHoverName());
        play(level, SoundEvents.ANVIL_USE, 0.7F);
        markDirty();
    }

    public void dump() {
        if (isPouring() || melt.isEmpty() || !(getLevel() instanceof ServerLevel level)) {
            return;
        }
        melt.clear();
        showMelt(DreamMap.get(level).getLayout(level));
        say("dumped", ChatFormatting.GRAY);
        play(level, SoundEvents.LAVA_EXTINGUISH, 1.0F);
        markDirty();
    }

    public static Component metalName(DreamMetal metal) {
        return new FluidStack(metal.fluids().get(0), 1).getDisplayName();
    }

    public void writeView(ServerLevel level, CompoundTag tag) {
        DreamMap map = DreamMap.get(level);
        DreamLayout layout = map.getLayout(level);
        tag.put("Melt", melt.save());
        tag.getCompound("Melt").remove("Steps");
        tag.putInt("Capacity", getCapacity());
        tag.putInt("Pouring", pouringLadle);
        tag.putIntArray("Ladles", new int[]{ladleIndex(layout, 0), ladleIndex(layout, 1)});
        if (hint != null && !map.isDiscovered(hint.alloy())) {
            CompoundTag shown = hint.save();
            shown.remove("Alloy");
            tag.put("Hint", shown);
        }
        ListTag metals = new ListTag();
        for (DreamMetal metal : layout.metals()) {
            CompoundTag saved = new CompoundTag();
            saved.putString("Id", metal.id());
            saved.putInt("Color", metal.color());
            if (map.isKnown(metal)) {
                saved.putDouble("Angle", metal.angle());
            }
            metals.add(saved);
        }
        tag.put("Metals", metals);
        ListTag alloys = new ListTag();
        for (DreamAlloy alloy : layout.alloys()) {
            if (map.isDiscovered(alloy.id())) {
                CompoundTag saved = new CompoundTag();
                saved.put("Item", alloy.item().save(new CompoundTag()));
                saved.putDouble("X", alloy.x());
                saved.putDouble("Y", alloy.y());
                alloys.add(saved);
            }
        }
        tag.put("Alloys", alloys);
    }

    public void addStatusText(List<Component> textList) {
        if (!isFormed() || !(getLevel() instanceof ServerLevel level)) {
            textList.add(Component.translatable("gtceu.multiblock.invalid_structure").withStyle(ChatFormatting.RED));
            return;
        }
        if (recipeLogic.isSuspend()) {
            textList.add(Component.translatable("gregecore.dreamers_crucible.paused").withStyle(ChatFormatting.YELLOW));
        } else if (recipeLogic.isWaiting()) {
            textList.add(Component.translatable("gregecore.dreamers_crucible.no_power").withStyle(ChatFormatting.RED));
        } else if (isPouring()) {
            textList.add(Component.translatable("gregecore.dreamers_crucible.pouring",
                    FormattingUtil.formatNumbers(pourLeft)).withStyle(ChatFormatting.GREEN));
        } else if (!message.getString().isEmpty()) {
            textList.add(message);
        } else {
            textList.add(Component.translatable("gregecore.dreamers_crucible.ready").withStyle(ChatFormatting.GREEN));
        }
        DreamLayout layout = DreamMap.get(level).getLayout(level);
        int capacity = getCapacity();
        if (capacity == 0) {
            textList.add(Component.translatable("gregecore.dreamers_crucible.needs_lining").withStyle(ChatFormatting.YELLOW));
        } else {
            textList.add(Component.translatable("gregecore.dreamers_crucible.volume",
                    FormattingUtil.formatNumbers(melt.volume()), FormattingUtil.formatNumbers(capacity))
                    .withStyle(ChatFormatting.WHITE));
        }
        if (!melt.isEmpty()) {
            DreamCell cell = layout.cellAt(melt.x(), melt.y());
            textList.add(cell.title().copy().withStyle(style -> style.withColor(cell == DreamCell.CALM ? 0xB9AEE6 : cell.color)));
        }
        for (int ladle = 0; ladle < LADLES; ladle++) {
            DreamMetal metal = ladleMetal(layout, ladle);
            if (ladle == 0 || metal != ladleMetal(layout, 0)) {
                textList.add(Component.translatable("gregecore.dreamers_crucible.stored", metalName(metal),
                        FormattingUtil.formatNumbers(drainMetal(this, metal, Integer.MAX_VALUE, IFluidHandler.FluidAction.SIMULATE)))
                        .withStyle(ChatFormatting.GRAY));
            }
        }
    }

    @Override
    public void addDisplayText(@NotNull List<Component> textList) {
        addStatusText(textList);
    }

    @Override
    public Widget createUIWidget() {
        return CruciblePage.create(this);
    }

    @Override
    public void attachSideTabs(TabsWidget sideTabs) {
        super.attachSideTabs(sideTabs);
        sideTabs.attachSubTab(new JournalPage(this));
    }

    @Override
    public void setVoidingMode(VoidingMode mode) {
        super.setVoidingMode(VoidingMode.VOID_NONE);
    }

    @Override
    public VoidingMode getVoidingMode() {
        return VoidingMode.VOID_NONE;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (getLevel() instanceof ServerLevel level) {
            showMelt(DreamMap.get(level).getLayout(level));
        }
    }

    @Override
    public void onStructureInvalid() {
        stopPouring();
        super.onStructureInvalid();
    }

    @Override
    public void onMachineRemoved() {
        clearInventory(liningSlot);
    }

    @Override
    public void saveCustomPersistedData(@NotNull CompoundTag tag, boolean forDrop) {
        super.saveCustomPersistedData(tag, forDrop);
        if (forDrop) {
            return;
        }
        CompoundTag data = new CompoundTag();
        data.put("Melt", melt.save());
        data.putString("LeftMetal", ladles[0]);
        data.putString("RightMetal", ladles[1]);
        if (hint != null) {
            data.put("Hint", hint.save());
        }
        tag.put(DATA_KEY, data);
    }

    @Override
    public void loadCustomPersistedData(@NotNull CompoundTag tag) {
        CompoundTag data = tag.getCompound(DATA_KEY);
        melt.load(data.getCompound("Melt"));
        ladles[0] = data.getString("LeftMetal");
        ladles[1] = data.getString("RightMetal");
        hint = data.contains("Hint") ? DreamMap.Hint.load(data.getCompound("Hint")) : null;
        super.loadCustomPersistedData(tag);
    }

    private static Block registryBlock(String id) {
        return ForgeRegistries.BLOCKS.getValue(ResourceLocation.parse(id));
    }

    public static final MachineDefinition DREAMERS_CRUCIBLE = REGISTRATE
            .multiblock("dreamers_crucible", DreamersCrucible::new)
            .rotationState(RotationState.NON_Y_AXIS)
            .allowExtendedFacing(false)
            .recipeType(GregERecipeTypes.DREAMERS_CRUCIBLE)
            .appearanceBlock(GCYMBlocks.CASING_STRESS_PROOF)
            .pattern(definition -> FactoryBlockPattern.start()
                    .aisle("bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbcdcbbbbbbbbbb", "bbbbbbbbbbcdcbbbbbbbbbb", "bbbbbbbbbbcdcbbbbbbbbbb", "bbbbbbbbbbeeebbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbfbbbbbbbbbbbfbbbbb", "bbbbbgbbbbbbbbbbbgbbbbb", "bbbbbgbbbbbbbbbbbgbbbbb", "bbbbbgbbbbbbbbbbbgbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb")
                    .aisle("bbbbbbaaaaaaaaaaabbbbbb", "bbbbbabbbbcdcbbbbabbbbb", "bbbbbabbbbcdcbbbbabbbbb", "bbbbabbbbcbbbcbbbbabbbb", "bbbbabbbbcbbbcbbbbabbbb", "bbbabbbbbcbbbcbbbbbabbb", "bbbabbbbbebbbebbbbbabbb", "bbabbbbbbbbbbbbbbbbbabb", "bbabbbbbbbbbbbbbbbbbabb", "bbabbbbbbbbbbbbbbbbbabb", "babbbdbbbbbbbbbbbdbbbab", "babbbdbbbbbbbbbbbdbbbab", "babbbebbbbbbbbbbbebbbab", "babbbbbbbbbbbbbbbbbbbab", "babbbbbbbbbbbbbbbbbbbab", "babbbgbbbbbbbbbbbgbbbab", "bgbbbbbbbbbbbbbbbbbbbgb")
                    .aisle("bbbbbaeeeecdceeeeabbbbb", "bbbbabbbbcbbbcbbbbabbbb", "bbbbabbbbcbbbcbbbbabbbb", "bbbabbbbcbbbbbcbbbbabbb", "bbbabbbbcbbbbbcbbbbabbb", "bbabbbbbcbbbbbcbbbbbabb", "bbabbbbbebbbbbebbbbbabb", "babbbbbbbbbbbbbbbbbbbab", "babbbdbbbbbbbbbbbdbbbab", "babbbdbbbbbbbbbbbdbbbab", "abbbcbcbbbbbbbbbcbcbbba", "abbbcbcbbbbbbbbbcbcbbba", "abbbebebbbbbbbbbebebbba", "abbbbbbbbbbbbbbbbbbbbba", "abbbbbbbbbbbbbbbbbbbbba", "abbbbbbbbbbbbbbbbbbbbba", "aagbbgbbbbbbbbbbbgbbgaa")
                    .aisle("bbbbbaeeeedddeeeeabbbbb", "bbbbabbbbdbbbdbbbbabbbb", "bbbbabbbbdbbbdbbbbabbbb", "bbbabbbbdbbbbbdbbbbabbb", "bbbabbbbdbbbbbdbbbbabbb", "bbabbbbbdbbbbbdbbbbbabb", "bbabbbbbebbbbbebbbbbabb", "babbbdbbbbbbbbbbbdbbbab", "bhbbdbdbbbbbbbbbdbdbbhb", "babbdbdbbbbbbbbbdbdbbab", "abbdbbbdbbbbbbbdbbbdbba", "hbbdbbbdbbbbbbbdbbbdbbh", "hbbebbbebbbbbbbebbbebbh", "hbbbbbbbbbbbbbbbbbbbbbh", "hbbbbbbbbbbbbbbbbbbbbbh", "abbbbbbbbbbbbbbbbbbbbba", "gggggigggggggggggiggggg")
                    .aisle("bbbbbaeeeecdceeeeabbbbb", "bbbbabbbbcbbbcbbbbabbbb", "bbbbabbbbcbbbcbbbbabbbb", "bbbabbbbcbbbbbcbbbbabbb", "bbbabbbbcbbbbbcbbbbabbb", "bbabbbbbcbbbbbcbbbbbabb", "bbabbbbbebbbbbebbbbbabb", "babbbbbbbbbbbbbbbbbbbab", "babbbdbbbbbbbbbbbdbbbab", "babbbdbbbbbbbbbbbdbbbab", "abbbcbcbbbbbbbbbcbcbbba", "abbbcbcbbbbbbbbbcbcbbba", "abbbebebbbbbbbbbebebbba", "abbbbbbbbbbbbbbbbbbbbba", "abbbbbbbbbbbbbbbbbbbbba", "abbbbbbbbbbbbbbbbbbbbba", "aagbbgbbbbbbbbbbbgbbgaa")
                    .aisle("bbbbbbaaaaaSaaaaabbbbbb", "bbbbbabbbbcdcbbbbabbbbb", "bbbbbabbbbcdcbbbbabbbbb", "bbbbabbbbcbbbcbbbbabbbb", "bbbbabbbbcbbbcbbbbabbbb", "bbbabbbbbcbbbcbbbbbabbb", "bbbabbbbbebbbebbbbbabbb", "bbabbbbbbbbbbbbbbbbbabb", "bbabbbbbbbbbbbbbbbbbabb", "bbabbbbbbbbbbbbbbbbbabb", "babbbdbbbbbbbbbbbdbbbab", "babbbdbbbbbbbbbbbdbbbab", "babbbebbbbbbbbbbbebbbab", "babbbbbbbbbbbbbbbbbbbab", "babbbbbbbbbbbbbbbbbbbab", "babbbgbbbbbbbbbbbgbbbab", "bgbbbbbbbbbbbbbbbbbbbgb")
                    .aisle("bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbcdcbbbbbbbbbb", "bbbbbbbbbbcdcbbbbbbbbbb", "bbbbbbbbbbcdcbbbbbbbbbb", "bbbbbbbbbbeeebbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbfbbbbbbbbbbbfbbbbb", "bbbbbgbbbbbbbbbbbgbbbbb", "bbbbbgbbbbbbbbbbbgbbbbb", "bbbbbgbbbbbbbbbbbgbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb")
                    .where('S', Predicates.controller(Predicates.blocks(definition.getBlock())))
                    .where('a', Predicates.blocks(GCYMBlocks.CASING_STRESS_PROOF.get())
                            .or(Predicates.autoAbilities(definition.getRecipeTypes())))
                    .where('b', Predicates.any())
                    .where('c', Predicates.blocks(GTBlocks.CASING_STEEL_SOLID.get()))
                    .where('d', Predicates.blocks(registryBlock("kubejs:machine_casing_tiled_dark_gray")))
                    .where('e', Predicates.blocks(GreggyBlocks.MAGNETAR_CASING.get()))
                    .where('f', Predicates.blocks(GTBlocks.CASING_POLYTETRAFLUOROETHYLENE_PIPE.get()))
                    .where('g', Predicates.blocks(GTBlocks.CASING_PTFE_INERT.get()))
                    .where('h', Predicates.frames(GTMaterials.TungstenSteel))
                    .where('i', Predicates.blocks(GreggyBlocks.PTFE_ENGINE_INTAKE.get()))
                    .build())
            .model(createWorkableCasingMachineModel(GTCEu.id("block/casings/gcym/stress_proof_casing"),
                    GTCEu.id("block/multiblock/gcym/blast_alloy_smelter"))
                    .andThen(b -> b.addDynamicRenderer(GregERenederRegistries::createDreamersCrucibleRender)))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.dreamers_crucible1").withStyle(style -> style.withColor(0xB08CFF)))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.dreamers_crucible2").withStyle(ChatFormatting.GOLD))
            .tooltips(Component.translatable("info.gregecore.dreamers_crucible3").withStyle(ChatFormatting.AQUA))
            .tooltips(Component.translatable("info.gregecore.dreamers_crucible4").withStyle(ChatFormatting.GRAY))
            .tooltips(Component.translatable("info.gregecore.dreamers_crucible5").withStyle(ChatFormatting.RED))
            .register();

    public static void init() {
    }
}
