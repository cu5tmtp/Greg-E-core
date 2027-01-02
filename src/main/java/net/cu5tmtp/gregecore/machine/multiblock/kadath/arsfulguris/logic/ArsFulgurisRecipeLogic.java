package net.cu5tmtp.gregecore.machine.multiblock.kadath.arsfulguris.logic;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.recipe.ActionResult;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.arsfulguris.ArsFulguris;
import net.cu5tmtp.gregecore.recipe.logic.MultiThreadedRecipeLogic;

public class ArsFulgurisRecipeLogic extends MultiThreadedRecipeLogic {

    public ArsFulgurisRecipeLogic(ArsFulguris machine) {
        super(machine, 1);
    }

    @Override
    protected ActionResult handleRecipeIO(GTRecipe recipe, IO io) {
        ActionResult result = super.handleRecipeIO(recipe, io);
        if (io == IO.OUT && machine instanceof ArsFulguris arsFulguris) {
            arsFulguris.onRecipeCompleted(recipe);
        }
        return result;
    }
}
