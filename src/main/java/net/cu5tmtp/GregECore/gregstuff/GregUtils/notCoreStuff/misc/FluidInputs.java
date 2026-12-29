package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.misc;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeHandler;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableFluidTank;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

import java.util.LinkedHashSet;

public class FluidInputs {

    public static int drain(WorkableMultiblockMachine machine, Material fluid, int amount, IFluidHandler.FluidAction action) {
        return drain(machine, fluid.getFluid(), amount, action);
    }

    public static int drain(WorkableMultiblockMachine machine, Fluid fluid, int amount, IFluidHandler.FluidAction action) {
        int remaining = amount;
        for (IRecipeHandler<?> handler : new LinkedHashSet<>(machine.getCapabilitiesFlat(IO.IN, FluidRecipeCapability.CAP))) {
            if (remaining <= 0) {
                break;
            }
            if (handler instanceof NotifiableFluidTank tank) {
                remaining -= tank.drainInternal(new FluidStack(fluid, remaining), action).getAmount();
            }
        }
        return amount - remaining;
    }
}
