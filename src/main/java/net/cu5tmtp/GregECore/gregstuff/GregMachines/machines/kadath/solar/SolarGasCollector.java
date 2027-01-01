package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.solar;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.common.data.GCYMBlocks;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import net.cu5tmtp.GregECore.block.GreggyBlocks;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.renderRegistries.GregERenederRegistries;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.solar.CoronalExhaustHatchPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.recipe.GregEModifiers;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.recipe.GregERecipeTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.createWorkableCasingMachineModel;
import static net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore.REGISTRATE;

public class SolarGasCollector extends WorkableElectricMultiblockMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            SolarGasCollector.class, WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    public static final int EXHAUST_MIN = 1000;
    public static final int EXHAUST_MAX = 5000;
    public static final int EXHAUST_INTERVAL = 20;
    public static final int FULL_BONUS_AMOUNT = 90000;
    public static final double MAX_TIME_REDUCTION = 0.95;
    public static final float EXPLOSION_POWER = 15.0F;

    @Persisted
    private int workingTicks = 0;
    @Persisted
    private double bonusProgress = 0;

    @DescSynced
    private int exhaustPercent = 0;

    @Nullable
    private CoronalExhaustHatchPartMachine exhaustHatch;
    @Nullable
    private TickableSubscription exhaustSubscription;
    @Nullable
    private TickableSubscription explosionSubscription;

    public SolarGasCollector(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public @NotNull ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    protected RecipeLogic createRecipeLogic(Object... args) {
        return new CollectorRecipeLogic(this);
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        exhaustHatch = null;
        for (IMultiPart part : getParts()) {
            if (part instanceof CoronalExhaustHatchPartMachine hatch) {
                exhaustHatch = hatch;
                break;
            }
        }
        if (exhaustSubscription != null) {
            exhaustSubscription.unsubscribe();
        }
        exhaustSubscription = subscribeServerTick(this::updateExhaustPercent);
    }

    private void updateExhaustPercent() {
        int capacity = getExhaustCapacity();
        int percent = capacity <= 0 ? 0 : (int) (getExhaust() * 100L / capacity);
        if (percent != exhaustPercent) {
            exhaustPercent = percent;
        }
    }

    public int getExhaustPercent() {
        return exhaustPercent;
    }

    @Override
    public void onStructureInvalid() {
        if (exhaustSubscription != null) {
            exhaustSubscription.unsubscribe();
            exhaustSubscription = null;
        }
        exhaustHatch = null;
        exhaustPercent = 0;
        super.onStructureInvalid();
    }

    public int getExhaust() {
        return exhaustHatch == null ? 0 : exhaustHatch.getStored();
    }

    public int getExhaustCapacity() {
        return exhaustHatch == null ? CoronalExhaustHatchPartMachine.CAPACITY : exhaustHatch.getCapacity();
    }

    public double getTimeReduction() {
        return MAX_TIME_REDUCTION * Math.min(1.0, getExhaust() / (double) FULL_BONUS_AMOUNT);
    }

    public double getSpeedMultiplier() {
        return 1.0 / (1.0 - getTimeReduction());
    }

    @Override
    public boolean onWorking() {
        if (!super.onWorking() || exhaustHatch == null || explosionSubscription != null) {
            return false;
        }
        if (++workingTicks >= EXHAUST_INTERVAL) {
            workingTicks = 0;
            Level level = getLevel();
            int amount = EXHAUST_MIN + (level == null ? 0 : level.random.nextInt(EXHAUST_MAX - EXHAUST_MIN + 1));
            if (exhaustHatch.getStored() + amount >= exhaustHatch.getCapacity()) {
                explosionSubscription = subscribeServerTick(this::explode);
                return false;
            }
            exhaustHatch.addExhaust(amount);
        }
        bonusProgress += getSpeedMultiplier() - 1.0;
        int extra = (int) bonusProgress;
        if (extra > 0) {
            bonusProgress -= extra;
            if (getRecipeLogic() instanceof CollectorRecipeLogic logic) {
                logic.addProgress(extra);
            }
        }
        return true;
    }

    private void explode() {
        if (explosionSubscription != null) {
            explosionSubscription.unsubscribe();
            explosionSubscription = null;
        }
        Level level = getLevel();
        if (level != null && !level.isClientSide) {
            var pos = getPos();
            if (exhaustHatch != null) {
                exhaustHatch.clearExhaust();
            }
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            level.explode(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, EXPLOSION_POWER,
                    Level.ExplosionInteraction.BLOCK);
        }
    }

    @Override
    public void addDisplayText(@NotNull List<Component> textList) {
        super.addDisplayText(textList);
        if (!isFormed()) {
            return;
        }
        int stored = getExhaust();
        int capacity = getExhaustCapacity();
        double fill = capacity <= 0 ? 0 : stored / (double) capacity;
        ChatFormatting color = stored >= FULL_BONUS_AMOUNT ? ChatFormatting.RED
                : fill >= 0.5 ? ChatFormatting.YELLOW : ChatFormatting.GREEN;
        textList.add(Component.translatable("gregecore.solar_gas_collector.exhaust",
                String.format("%,d", stored), String.format("%,d", capacity),
                String.format("%.1f", fill * 100)).withStyle(color));
        textList.add(Component.translatable("gregecore.solar_gas_collector.reduction",
                String.format("%.1f", getTimeReduction() * 100)).withStyle(ChatFormatting.AQUA));
        if (stored >= FULL_BONUS_AMOUNT) {
            textList.add(Component.translatable("gregecore.solar_gas_collector.critical")
                    .withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
        }
    }

    public static class CollectorRecipeLogic extends RecipeLogic {

        public CollectorRecipeLogic(IRecipeLogicMachine machine) {
            super(machine);
        }

        public void addProgress(int amount) {
            progress = Math.min(duration, progress + amount);
        }
    }

    public static final MachineDefinition SOLAR_GAS_COLLECTOR = REGISTRATE
            .multiblock("solar_gas_collector", SolarGasCollector::new)
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType(GregERecipeTypes.SOLAR_GAS_COLLECTION)
            .recipeModifier(GregEModifiers::withoutOverclock)
            .appearanceBlock(GreggyBlocks.ECLIPSE_CASING)
            .pattern(definition -> FactoryBlockPattern.start()
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaabcbaaaaaaaaaa", "aaaaaaaaaabdbaaaaaaaaaa", "aaaaaaaaaabdbaaaaaaaaaa", "aaaaaaaaaabdbaaaaaaaaaa", "aaaaaaaaaabcbaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaabcbaaaaaaaaaa", "aaaaaaaaaabdbaaaaaaaaaa", "aaaaaaaaaabcbaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaabcbaaaaaaaaaa", "aaaaaaaaaabdbaaaaaaaaaa", "aaaaaaaaaabcbaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaabbcbbaaaaaaaaa", "aaaaaaaaaabdbaaaaaaaaaa", "aaaaaaaaaabcbaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaabcbaaaaaaaaaa", "aaaaaaaaaabdbaaaaaaaaaa", "aaaaaaaaaabcbaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaabbcccccbbaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaabcbaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaabcceeceeccbaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaabdbaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaabceeeeceeeecbaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaabcbaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaabceeeeeceeeeecbaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaabbbcbbbaaaaaaaa")
                    .aisle("aaabceeeeeccceeeeecbaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaabfffcfffbaaaaaaa")
                    .aisle("aaabceeeecgcgceeeecbaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaabfaahchaafbaaaaaa")
                    .aisle("aabceeeecggcggceeeecbaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaahchaaaaaaaaaa", "aaaaaabfaaaaaaafbaaaaaa")
                    .aisle("aabceeecgggcgggceeecbaa", "aabaaaaaaaaaaaaaaaaabaa", "aabaaaaaaaaaaaaaaaaabaa", "abaaaaaaaaaaaaaaaaaaaba", "abaaaaaaaaaaaaaaaaaaaba", "abaaaaaaaaaaaaaaaaaaaba", "baaaaaaaaaaaaaaaaaaaaab", "baaaaaaaaaaaaaaaaaaaaab", "baaaaaaaaaaaaaaaaaaaaab", "baaaaaaaaaaaaaaaaaaaaab", "baaaaaaaaaaaaaaaaaaaaab", "abaaaaaaaaaaaaaaaaaaaba", "abaaaaaaaaaaaaaaaaaaaba", "abaaaaaaaaaaaaaaaaaaaba", "aabaaaaaaaaaaaaaaaaabaa", "aabaaaaaaaaaaaaaaaaabaa", "aabaaaaaaaacaaaaaaaabaa", "aaabbbaaahaaahaaabbbaaa", "aaaaaabfhaaaaahfbaaaaaa")
                    .aisle("aacccccccccccccccccccaa", "aadaaaaaaaaaaaaaaaaadaa", "aacaaaaaaaaaaaaaaaaacaa", "acaaaaaaaaaaaaaaaaaaaca", "adaaaaaaaaaaaaaaaaaaada", "acaaaaaaaaaaaaaaaaaaaca", "caaaaaaaaaaaaaaaaaaaaac", "daaaaaaaaaaaaaaaaaaaaad", "daaaaaaaaaaaaaaaaaaaaad", "daaaaaaaaaaaaaaaaaaaaad", "caaaaaaaaaaaaaaaaaaaaac", "acaaaaaaaaaaaaaaaaaaaca", "adaaaaaaaaaaaaaaaaaaada", "acaaaaaaaaacaaaaaaaaaca", "aacaaaaaaaacaaaaaaaacaa", "aadaaaaaaaacaaaaaaaadaa", "aacaaaaaaacccaaaaaaacaa", "aaacdcaaacaaacaaacdcaaa", "aaaaaacccaaaaacccaaaaaa")
                    .aisle("aabceeecgggcgggceeecbaa", "aabaaaaaaaaaaaaaaaaabaa", "aabaaaaaaaaaaaaaaaaabaa", "abaaaaaaaaaaaaaaaaaaaba", "abaaaaaaaaaaaaaaaaaaaba", "abaaaaaaaaaaaaaaaaaaaba", "baaaaaaaaaaaaaaaaaaaaab", "baaaaaaaaaaaaaaaaaaaaab", "baaaaaaaaaaaaaaaaaaaaab", "baaaaaaaaaaaaaaaaaaaaab", "baaaaaaaaaaaaaaaaaaaaab", "abaaaaaaaaaaaaaaaaaaaba", "abaaaaaaaaaaaaaaaaaaaba", "abaaaaaaaaaaaaaaaaaaaba", "aabaaaaaaaaaaaaaaaaabaa", "aabaaaaaaaaaaaaaaaaabaa", "aabaaaaaaaacaaaaaaaabaa", "aaabbbaaahaaahaaabbbaaa", "aaaaaabfhaaaaahfbaaaaaa")
                    .aisle("aabceeeecggcggceeeecbaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaahchaaaaaaaaaa", "aaaaaabfaaaaaaafbaaaaaa")
                    .aisle("aaabceeeecgcgceeeecbaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaabfaahchaafbaaaaaa")
                    .aisle("aaabceeeeeccceeeeecbaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaabfffcfffbaaaaaaa")
                    .aisle("aaaabceeeeeceeeeecbaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaabbbcbbbaaaaaaaa")
                    .aisle("aaaaabceeeeceeeecbaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaabcbaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaabcceeceeccbaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaabdbaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaabbcccccbbaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaabcbaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaabbSbbaaaaaaaaa", "aaaaaaaaaabdbaaaaaaaaaa", "aaaaaaaaaabcbaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaabcbaaaaaaaaaa", "aaaaaaaaaabdbaaaaaaaaaa", "aaaaaaaaaabcbaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaabcbaaaaaaaaaa", "aaaaaaaaaabdbaaaaaaaaaa", "aaaaaaaaaabcbaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaabcbaaaaaaaaaa", "aaaaaaaaaabdbaaaaaaaaaa", "aaaaaaaaaabcbaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaabcbaaaaaaaaaa", "aaaaaaaaaabdbaaaaaaaaaa", "aaaaaaaaaabdbaaaaaaaaaa", "aaaaaaaaaabdbaaaaaaaaaa", "aaaaaaaaaabcbaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaa")
                    .where('S', Predicates.controller(Predicates.blocks(definition.getBlock())))
                    .where('a', Predicates.any())
                    .where('b', Predicates.blocks(GCYMBlocks.CASING_STRESS_PROOF.get()))
                    .where('c', Predicates.blocks(GreggyBlocks.ECLIPSE_CASING.get())
                            .or(Predicates.autoAbilities(definition.getRecipeTypes()))
                            .or(Predicates.abilities(CoronalExhaustHatchPartMachine.getPartAbility())
                                    .setExactLimit(1).setPreviewCount(1)))
                    .where('d', Predicates.frames(GTMaterials.IncoloyMA956))
                    .where('e', Predicates.blocks(GreggyBlocks.BURGUNDY_RIBBED_CASING.get()))
                    .where('f', Predicates.blocks(GTBlocks.CASING_PTFE_INERT.get()))
                    .where('g', Predicates.blocks(GCYMBlocks.CASING_VIBRATION_SAFE.get()))
                    .where('h', Predicates.frames(GTMaterials.Polytetrafluoroethylene))
                    .build())
            .model(createWorkableCasingMachineModel(GregECore.id("block/casings/solar/eclipse_casing"),
                    GTCEu.id("block/multiblock/fusion_reactor"))
                    .andThen(b -> b.addDynamicRenderer(GregERenederRegistries::createSolarGasCollectorRender)))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.solar_gas_collector1").withStyle(style -> style.withColor(0xFFD700)))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.solar_gas_collector2").withStyle(ChatFormatting.GOLD))
            .tooltips(Component.translatable("info.gregecore.solar_gas_collector3").withStyle(ChatFormatting.AQUA))
            .tooltips(Component.translatable("info.gregecore.solar_gas_collector4").withStyle(ChatFormatting.RED))
            .register();

    public static void init() {
    }
}
