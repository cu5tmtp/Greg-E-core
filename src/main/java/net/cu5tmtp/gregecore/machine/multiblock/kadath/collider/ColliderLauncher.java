package net.cu5tmtp.gregecore.machine.multiblock.kadath.collider;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.gui.fancy.TabsWidget;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockDisplayText;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.collider.builder.TrackBuilder;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.collider.logic.ColliderFlight;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.collider.logic.ColliderLogic;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.collider.logic.ColliderRecipe;
import net.cu5tmtp.gregecore.registry.GreggyBlocks;
import net.cu5tmtp.gregecore.block.collider.ColliderBlocks;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.collider.gui.TrackBuilderPage;
import net.cu5tmtp.gregecore.GregECore;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.collider.track.ColliderLinks;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.collider.track.ColliderPipes;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.collider.track.ColliderTrack;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.collider.builder.RingSettings;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.collider.builder.TrackPlan;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.collider.builder.TrackSettings;
import net.cu5tmtp.gregecore.recipe.GregERecipeTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.function.UnaryOperator;

import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.createWorkableCasingMachineModel;
import static net.cu5tmtp.gregecore.GregECore.REGISTRATE;

public class ColliderLauncher extends WorkableElectricMultiblockMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            ColliderLauncher.class, WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    private static final int SCAN_INTERVAL = 20;
    private static final int SHOWN_FAULTS = 3;
    private static final String FLIGHT_TAG = "ColliderFlight";

    private record PlanKey(String settings, BlockPos tunnel, int heading) {}

    @Persisted
    @DescSynced
    private String trackSettings = TrackSettings.DEFAULT.encode();
    @DescSynced
    private TrackBuilder.Job builderJob = TrackBuilder.Job.NONE;

    private final TrackBuilder builder = new TrackBuilder(this);
    private final ColliderFlight flight = new ColliderFlight(this);
    @Nullable
    private ColliderTrack track;
    private long trackScannedAt;
    @Nullable
    private PlanKey planKey;
    private TrackPlan plan;

    public ColliderLauncher(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public @NotNull ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    public void attachSideTabs(TabsWidget sideTabs) {
        super.attachSideTabs(sideTabs);
        sideTabs.attachSubTab(new TrackBuilderPage(this));
    }

    @Override
    protected RecipeLogic createRecipeLogic(Object... args) {
        return new ColliderLogic(this);
    }

    @Override
    public boolean keepSubscribing() {
        return true;
    }

    @Override
    public boolean beforeWorking(@Nullable GTRecipe recipe) {
        if (recipe == null || builderJob != TrackBuilder.Job.NONE) {
            return false;
        }
        if (!ColliderRecipe.isValid(recipe.data)) {
            RecipeLogic.putFailureReason(this, recipe, Component.translatable("gregecore.collider.flight.bad_recipe"));
            return false;
        }
        return isTrackReady() && super.beforeWorking(recipe);
    }

    private boolean isTrackReady() {
        ColliderTrack known = getTrack();
        if (known == null || !known.isValid()) {
            return false;
        }
        track = null;
        return getTrack().isValid();
    }

    @Override
    public void saveCustomPersistedData(@NotNull CompoundTag tag, boolean forDrop) {
        super.saveCustomPersistedData(tag, forDrop);
        if (!forDrop) {
            tag.put(FLIGHT_TAG, flight.save());
        }
    }

    @Override
    public void loadCustomPersistedData(@NotNull CompoundTag tag) {
        super.loadCustomPersistedData(tag);
        flight.load(tag.getCompound(FLIGHT_TAG));
    }

    public ColliderFlight getFlight() {
        return flight;
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        track = null;
    }

    @Override
    public void onStructureInvalid() {
        track = null;
        builder.stop();
        super.onStructureInvalid();
    }

    @Override
    public void onUnload() {
        builder.stop();
        super.onUnload();
    }

    public TrackSettings getTrackSettings() {
        return TrackSettings.decode(trackSettings);
    }

    public void changeTrackSettings(UnaryOperator<TrackSettings> change) {
        if (!isRemote() && builderJob == TrackBuilder.Job.NONE) {
            String changed = change.apply(getTrackSettings()).encode();
            if (!changed.equals(trackSettings)) {
                trackSettings = changed;
                builder.clearResult();
            }
        }
    }

    public void addRing() {
        int last = getTrackSettings().rings().size() - 1;
        changeTrackSettings(TrackSettings::withNextRing);
        TrackPlan.Limits limits = getPlan().getLimits();
        if (limits.exits().size() > last) {
            int limit = Math.min(limits.rings().get(last), limits.exits().get(last));
            changeTrackSettings(settings -> {
                RingSettings ring = settings.rings().get(last);
                return settings.with(last, ring.withLeaveSpeed(limit - ring.accelerators()));
            });
        }
    }

    public TrackPlan getPlan() {
        PlanKey key = new PlanKey(trackSettings, getTunnel(), getLaunchDirection());
        if (!key.equals(planKey)) {
            plan = TrackPlan.create(getTrackSettings(), key.tunnel(), key.heading());
            planKey = key;
        }
        return plan;
    }

    public TrackBuilder getBuilder() {
        return builder;
    }

    public TrackBuilder.Job getBuilderJob() {
        return builderJob;
    }

    public void setBuilderJob(TrackBuilder.Job job) {
        builderJob = job;
        track = null;
    }

    public BlockPos getTunnel() {
        return getPos().relative(getFrontFacing().getOpposite());
    }

    public int getLaunchDirection() {
        return ColliderLinks.fromDirection(getFrontFacing().getCounterClockWise());
    }

    @Nullable
    public ColliderTrack getTrack() {
        Level level = getLevel();
        if (level == null || level.isClientSide || !isFormed()) {
            return null;
        }
        long time = level.getGameTime();
        if (track == null || time - trackScannedAt >= SCAN_INTERVAL || time < trackScannedAt) {
            track = ColliderTrack.scan(ColliderPipes.of(level), getTunnel(), getLaunchDirection());
            trackScannedAt = time;
        }
        return track;
    }

    @Override
    public void addDisplayText(@NotNull List<Component> textList) {
        MultiblockDisplayText.builder(textList, isFormed())
                .setWorkingStatus(recipeLogic.isWorkingEnabled(), recipeLogic.isActive())
                .setWorkingStatusKeys(null, null, recipeLogic.isWaiting() ? "gtceu.multiblock.waiting" : null)
                .addEnergyUsageLine(energyContainer)
                .addEnergyTierLine(tier)
                .addWorkingStatusLine()
                .addRecipeFailReasonLine(recipeLogic);
        getDefinition().getAdditionalDisplay().accept(this, textList);
        for (IMultiPart part : getParts()) {
            part.addMultiText(textList);
        }
        ColliderTrack current = getTrack();
        if (current == null) {
            return;
        }
        addFlightText(textList, current);
        List<ColliderTrack.Fault> faults = current.getFaults();
        if (faults.isEmpty()) {
            textList.add(Component.translatable("gregecore.collider.track.ready", current.getPipes().size())
                    .withStyle(ChatFormatting.GREEN));
        } else {
            textList.add(Component.translatable("gregecore.collider.track.faulty").withStyle(ChatFormatting.RED));
            for (ColliderTrack.Fault fault : faults.subList(0, Math.min(SHOWN_FAULTS, faults.size()))) {
                String key = "gregecore.collider.fault." + fault.problem().name().toLowerCase(Locale.ROOT);
                textList.add(Component.translatable(key).withStyle(ChatFormatting.YELLOW));
                textList.add(describe(fault.pos()));
            }
            if (faults.size() > SHOWN_FAULTS) {
                textList.add(Component.translatable("gregecore.collider.track.more", faults.size() - SHOWN_FAULTS)
                        .withStyle(ChatFormatting.GRAY));
            }
        }
        if (current.getEntry() != null) {
            textList.add(Component.translatable("gregecore.collider.track.entry", current.getEntry().limit())
                    .withStyle(ChatFormatting.AQUA));
        }
        int number = 1;
        for (ColliderTrack.Ring ring : current.getRings()) {
            textList.add(Component.translatable("gregecore.collider.track.ring", number++, ring.limit(), ring.accelerators())
                    .withStyle(ChatFormatting.AQUA));
            textList.add(Component.translatable("gregecore.collider.track.weakest").withStyle(ChatFormatting.GRAY)
                    .append(describe(ring.weakest())));
        }
        for (ColliderTrack.Exit exit : current.getExits()) {
            textList.add(Component.translatable("gregecore.collider.track.exit", exit.limit()).withStyle(ChatFormatting.GOLD));
            textList.add(describe(exit.pos()));
        }
    }

    private void addFlightText(List<Component> textList, ColliderTrack current) {
        if (recipeLogic.isWaiting() && recipeLogic.getWaitingReason() != null) {
            textList.add(recipeLogic.getWaitingReason().copy().withStyle(ChatFormatting.YELLOW));
        }
        if (flight.isFlying()) {
            textList.add(Component.translatable("gregecore.collider.flight.speed", flight.getSpeed())
                    .withStyle(ChatFormatting.WHITE));
        }
        ColliderFlight.Ending ending = flight.getEnding();
        if (ending != null) {
            textList.add(Component.translatable(ending.getKey(), flight.getEndingSpeed())
                    .withStyle(ending == ColliderFlight.Ending.HIT ? ChatFormatting.GREEN : ChatFormatting.RED));
        }
        flight.getTargetSpeeds().forEach((pos, speed) -> {
            if (current.getPipes().containsKey(pos)) {
                textList.add(Component.translatable("gregecore.collider.flight.target", speed).withStyle(ChatFormatting.LIGHT_PURPLE));
                textList.add(describe(pos));
            }
        });
    }

    private static Component describe(BlockPos pos) {
        return Component.translatable("gregecore.collider.track.at", pos.getX(), pos.getY(), pos.getZ())
                .withStyle(ChatFormatting.GRAY);
    }

    public static final MachineDefinition COLLIDER_LAUNCHER = REGISTRATE
            .multiblock("collider_launcher", ColliderLauncher::new)
            .rotationState(RotationState.NON_Y_AXIS)
            .allowExtendedFacing(false)
            .recipeType(GregERecipeTypes.PARTICLE_COLLISION)
            .noRecipeModifier()
            .appearanceBlock(GreggyBlocks.OBSIDIAN_PLATED_CASING)
            .pattern(definition -> FactoryBlockPattern.start()
                    .aisle("aba", "bbb", "aba")
                    .aisle("bbb", "ccc", "bbb")
                    .aisle("aba", "bSb", "aba")
                    .where('S', Predicates.controller(Predicates.blocks(definition.getBlock())))
                    .where('a', Predicates.blocks(GreggyBlocks.SUNSPOT_ABSORBER_CASING.get()))
                    .where('b', Predicates.blocks(GreggyBlocks.OBSIDIAN_PLATED_CASING.get())
                            .or(Predicates.autoAbilities(definition.getRecipeTypes())))
                    .where('c', Predicates.air().or(Predicates.blocks(ColliderBlocks.BEAM_PIPE.get())))
                    .build())
            .model(createWorkableCasingMachineModel(GregECore.id("block/casings/solar/obsidian_plated_casing"),
                    GTCEu.id("block/multiblock/gcym/large_engraving_laser")))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.collider_launcher1").withStyle(style -> style.withColor(0x7FD4FF)))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.collider_launcher2").withStyle(ChatFormatting.GOLD))
            .tooltips(Component.translatable("info.gregecore.collider_launcher3").withStyle(ChatFormatting.AQUA))
            .tooltips(Component.translatable("info.gregecore.collider_launcher4").withStyle(ChatFormatting.AQUA))
            .tooltips(Component.translatable("info.gregecore.collider_launcher5").withStyle(ChatFormatting.AQUA))
            .tooltips(Component.translatable("info.gregecore.collider_launcher6").withStyle(ChatFormatting.AQUA))
            .register();

    public static void init() {
    }
}
