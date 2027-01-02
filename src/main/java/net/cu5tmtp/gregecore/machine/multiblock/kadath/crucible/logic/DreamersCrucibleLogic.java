package net.cu5tmtp.gregecore.machine.multiblock.kadath.crucible.logic;

import net.cu5tmtp.gregecore.machine.multiblock.kadath.crucible.DreamersCrucible;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import net.minecraft.network.chat.Component;

public class DreamersCrucibleLogic extends RecipeLogic {

    private final DreamersCrucible crucible;

    public DreamersCrucibleLogic(DreamersCrucible crucible) {
        super(crucible);
        this.crucible = crucible;
    }

    @Override
    public void serverTick() {
        if (isSuspend()) return;
        if (suspendAfterFinish) {
            suspendAfterFinish = false;
            isActive = false;
            crucible.restLadle();
            setStatus(Status.SUSPEND);
            return;
        }
        crucible.updateShown();
        duration = crucible.getPourTotal();
        progress = duration - crucible.getPourLeft();
        if (!crucible.isPouring()) {
            isActive = false;
            setStatus(Status.IDLE);
        } else if (crucible.pourTick()) {
            isActive = true;
            totalContinuousRunningTime++;
            setStatus(Status.WORKING);
        } else {
            setWaiting(Component.translatable("gregecore.dreamers_crucible.no_power"));
        }
    }

    @Override
    public void setWorkingEnabled(boolean isWorkingAllowed) {
        if (isWorkingAllowed) {
            suspendAfterFinish = false;
            if (isSuspend()) {
                setStatus(Status.IDLE);
            }
        } else {
            super.setWorkingEnabled(false);
        }
    }
}
