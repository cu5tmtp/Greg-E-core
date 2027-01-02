package net.cu5tmtp.gregecore.machine.multiblock.kadath.collider.logic;

import net.cu5tmtp.gregecore.machine.multiblock.kadath.collider.ColliderLauncher;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.ActionResult;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

public class ColliderLogic extends RecipeLogic {

    private final ColliderLauncher launcher;

    public ColliderLogic(ColliderLauncher launcher) {
        super(launcher);
        this.launcher = launcher;
    }

    @Override
    public void setupRecipe(GTRecipe recipe) {
        super.setupRecipe(recipe);
        if (isWorking() && progress == 0 && duration > 0 && launcher.getLevel() instanceof ServerLevel level) {
            launcher.getFlight().launch(level);
        }
    }

    @Override
    public void handleRecipeWorking() {
        ColliderFlight flight = launcher.getFlight();
        if (lastRecipe == null || !flight.isFlying() || !(launcher.getLevel() instanceof ServerLevel level)) {
            abort();
            return;
        }
        Component delay = flight.getDelay(level);
        if (delay != null) {
            setWaiting(delay);
            flight.showWaiting(level);
            return;
        }
        ActionResult ready = RecipeHelper.checkConditions(lastRecipe, this);
        if (ready.isSuccess()) {
            ready = handleTickRecipe(lastRecipe);
        }
        if (!ready.isSuccess()) {
            setWaiting(ready.reason());
            flight.showWaiting(level);
            return;
        }
        setStatus(Status.WORKING);
        if (!machine.onWorking()) {
            abort();
            return;
        }
        totalContinuousRunningTime++;
        ColliderFlight.Progress result = flight.tick(level, lastRecipe.data);
        if (result == ColliderFlight.Progress.HIT) {
            progress = duration;
        } else if (result == ColliderFlight.Progress.LOST) {
            abort();
            flight.explode(level);
        }
    }

    private void abort() {
        machine.afterWorking();
        resetRecipeLogic();
        if (suspendAfterFinish) {
            setStatus(Status.SUSPEND);
        }
    }

    @Override
    public void resetRecipeLogic() {
        launcher.getFlight().cancel();
        super.resetRecipeLogic();
    }

    @Override
    public void interruptRecipe() {
        abort();
    }

    @Override
    public int getMaxProgress() {
        return 0;
    }
}
