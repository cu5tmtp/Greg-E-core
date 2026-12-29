package net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.solar;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.machine.trait.RecipeHandlerList;
import com.gregtechceu.gtceu.common.machine.multiblock.part.FluidHatchPartMachine;
import net.cu5tmtp.GregECore.item.GreggyItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraftforge.fluids.capability.IFluidHandler;

import java.util.List;

import static net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore.REGISTRATE;

public class CoronalExhaustHatchPartMachine extends FluidHatchPartMachine {

    public static final PartAbility CORONAL_EXHAUST = new PartAbility("coronal_exhaust");
    public static final int CAPACITY = 100000;

    public CoronalExhaustHatchPartMachine(IMachineBlockEntity holder, int tier) {
        super(holder, tier, IO.OUT, CAPACITY, 1);
    }

    public static PartAbility getPartAbility() {
        return CORONAL_EXHAUST;
    }

    @Override
    protected NotifiableFluidTank createTank(int initialCapacity, int slots, Object... args) {
        return new NotifiableFluidTank(this, slots, CAPACITY, io);
    }

    @Override
    public List<RecipeHandlerList> getRecipeHandlers() {
        return List.of();
    }

    @Override
    public boolean canShared() {
        return false;
    }

    public int getStored() {
        return tank.getFluidInTank(0).getAmount();
    }

    public int getCapacity() {
        return tank.getTankCapacity(0);
    }

    public void addExhaust(int amount) {
        tank.fillInternal(GreggyItems.CORONAL_EXHAUST.getFluid(amount), IFluidHandler.FluidAction.EXECUTE);
    }

    public void clearExhaust() {
        tank.drainInternal(getStored(), IFluidHandler.FluidAction.EXECUTE);
    }

    public static final MachineDefinition CORONAL_EXHAUST_HATCH = REGISTRATE.machine("coronal_exhaust_hatch", (holder) ->
                    new CoronalExhaustHatchPartMachine(holder, GTValues.UXV))
            .rotationState(RotationState.ALL)
            .abilities(CORONAL_EXHAUST)
            .tier(GTValues.UXV)
            .colorOverlayTieredHullModel("overlay_fluid_hatch_output", null, "overlay_pipe_out_emissive")
            .tooltips(Component.translatable("info.gregecore.coronal_exhaust_hatch1").withStyle(ChatFormatting.GOLD))
            .tooltips(Component.translatable("info.gregecore.coronal_exhaust_hatch2").withStyle(ChatFormatting.GRAY))
            .register();

    public static void init() {
    }
}
