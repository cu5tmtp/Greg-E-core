package net.cu5tmtp.gregecore.machine.multiblock.kadath.solar.logic;

import net.cu5tmtp.gregecore.machine.multiblock.kadath.solar.SolarExtractor;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import net.minecraft.network.chat.Component;

public class SolarExtractorLogic extends RecipeLogic {

    private final SolarExtractor extractor;

    public SolarExtractorLogic(SolarExtractor extractor) {
        super(extractor);
        this.extractor = extractor;
    }

    @Override
    public void handleRecipeWorking() {
        Component problem = lastRecipe == null ? null : extractor.getLinkProblem(SolarExtractor.recipeLayer(lastRecipe.data));
        if (problem != null) {
            setWaiting(problem);
            return;
        }
        super.handleRecipeWorking();
    }
}
