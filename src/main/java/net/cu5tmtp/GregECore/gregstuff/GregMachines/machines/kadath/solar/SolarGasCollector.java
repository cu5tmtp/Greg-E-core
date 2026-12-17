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
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.solar.CoronalExhaustHatchPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.recipe.GregERecipeTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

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

    @Nullable
    private CoronalExhaustHatchPartMachine exhaustHatch;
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
    }

    @Override
    public void onStructureInvalid() {
        exhaustHatch = null;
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
            .appearanceBlock(GTBlocks.FUSION_CASING_MK2)
            .pattern(definition -> FactoryBlockPattern.start()
                    .aisle("CCC", "CCC", "CCC")
                    .aisle("CCC", "C#C", "CCC")
                    .aisle("CCC", "CSC", "CCC")
                    .where('S', Predicates.controller(Predicates.blocks(definition.getBlock())))
                    .where('C', Predicates.blocks(GTBlocks.FUSION_CASING_MK2.get())
                            .or(Predicates.autoAbilities(definition.getRecipeTypes()))
                            .or(Predicates.abilities(CoronalExhaustHatchPartMachine.getPartAbility())
                                    .setExactLimit(1).setPreviewCount(1)))
                    .where('#', Predicates.any())
                    .build())
            .workableCasingModel(GTCEu.id("block/casings/fusion/fusion_casing_mk2"),
                    GTCEu.id("block/multiblock/fusion_reactor"))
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
