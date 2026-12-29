package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.misc;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeHandlerList;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class RawRecipes {

    private static final int UNPAINTED = -1;

    public static boolean insert(WorkableMultiblockMachine machine, GTRecipe recipe) {
        return handle(machine, recipe, IO.OUT);
    }

    public static boolean consume(WorkableMultiblockMachine machine, GTRecipe recipe) {
        return handle(machine, recipe, IO.IN);
    }

    private static boolean handle(WorkableMultiblockMachine machine, GTRecipe recipe, IO io) {
        Set<Integer> colors = new LinkedHashSet<>();
        for (RecipeHandlerList handlers : machine.getCapabilitiesProxy().getOrDefault(io, List.of())) {
            if (handlers.getColor() != UNPAINTED) {
                colors.add(handlers.getColor());
            }
        }
        colors.add(UNPAINTED);
        for (int color : colors) {
            recipe.groupColor = color;
            if (RecipeHelper.matchContents(machine, recipe).isSuccess() &&
                    RecipeHelper.handleRecipeIO(machine, recipe, io, machine.getRecipeLogic().getChanceCaches()).isSuccess()) {
                return true;
            }
        }
        return false;
    }
}
