package net.cu5tmtp.gregecore.machine.multiblock.kadath.solar.logic;

import net.cu5tmtp.gregecore.machine.multiblock.kadath.solar.SolarDrill;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SolarDrillLogic extends RecipeLogic {

    private final SolarDrill drill;

    public SolarDrillLogic(SolarDrill drill) {
        super(drill);
        this.drill = drill;
    }

    public record Stop(Component reason, boolean temporary) {
    }

    @Override
    public void serverTick() {
        if (isSuspend()) return;
        if (suspendAfterFinish) {
            suspendAfterFinish = false;
            isActive = false;
            setReasons(null);
            setStatus(Status.SUSPEND);
            return;
        }
        Stop stop = drill.drillTick();
        drill.updateShownRow();
        duration = drill.getRowDuration();
        progress = Math.min(duration, (int) (duration * drill.getRowProgress()));
        if (stop == null) {
            isActive = true;
            totalContinuousRunningTime++;
            setReasons(null);
            setStatus(Status.WORKING);
        } else if (stop.temporary()) {
            setReasons(null);
            setWaiting(stop.reason());
        } else {
            isActive = false;
            setReasons(stop.reason());
            setStatus(Status.IDLE);
        }
    }

    private void setReasons(@Nullable Component reason) {
        List<Component> reasons = reason == null ? List.of() : List.of(reason);
        if (!failureReasons.equals(reasons)) {
            failureReasons.clear();
            failureReasons.addAll(reasons);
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
