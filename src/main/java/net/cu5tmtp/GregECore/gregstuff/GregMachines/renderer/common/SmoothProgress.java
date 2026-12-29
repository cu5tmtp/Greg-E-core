package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common;

import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

import java.util.HashMap;
import java.util.Map;

public class SmoothProgress {

    private final Map<BlockPos, Float> values = new HashMap<>();
    private final float decay;

    public SmoothProgress(float decay) {
        this.decay = decay;
    }

    public float get(BlockPos pos) {
        return values.getOrDefault(pos, 0.0F);
    }

    public void remove(BlockPos pos) {
        values.remove(pos);
    }

    public static boolean isRunning(RecipeLogic logic) {
        return logic.isWorking() && logic.getMaxProgress() > 0;
    }

    public static float target(RecipeLogic logic, float partialTick) {
        return Mth.clamp((logic.getProgress() + partialTick) / logic.getMaxProgress(), 0.0F, 1.0F);
    }

    public float forward(BlockPos pos, RecipeLogic logic, float partialTick) {
        Float current = values.get(pos);
        if (logic.getMaxProgress() <= 0 || (current != null && !logic.isWorking())) {
            return current == null ? 0.0F : current;
        }
        float target = target(logic, partialTick);
        float tolerance = Math.min(0.25F, 2.0F / logic.getMaxProgress());
        float next = current == null || target < current - tolerance || target > current + 0.8F ? target :
                Math.max(current, current + (target - current) * 0.15F);
        values.put(pos, next);
        return next;
    }

    public float update(BlockPos pos, RecipeLogic logic, float partialTick) {
        boolean running = isRunning(logic);
        return update(pos, running, running ? target(logic, partialTick) : 0.0F, partialTick);
    }

    public float update(BlockPos pos, boolean running, float target, float partialTick) {
        float current = get(pos);
        if (running) {
            current = Math.abs(current - target) > 0.8F ? target : current + (target - current) * 0.15F;
        } else {
            current -= decay * partialTick;
        }
        if (!running && current <= 0.0F) {
            values.remove(pos);
            return 0.0F;
        }
        values.put(pos, current);
        return current;
    }
}
