package net.cu5tmtp.GregECore.mixin.gregtech;

import com.gregtechceu.gtceu.api.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.pattern.MultiblockState;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.structure.IStructureDiagnostics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BlockPattern.class, remap = false)
public abstract class BlockPatternMixin {

    @Inject(
            method = "checkPatternAt(Lcom/gregtechceu/gtceu/api/pattern/MultiblockState;Z)Z",
            at = @At("HEAD")
    )
    private void grege$resetDiagnostics(MultiblockState worldState, boolean savePredicate,
                                        CallbackInfoReturnable<Boolean> cir) {
        if (worldState instanceof IStructureDiagnostics diagnostics) {
            diagnostics.grege$resetDiagnostics();
        }
    }

    @Inject(
            method = "checkPatternAt(Lcom/gregtechceu/gtceu/api/pattern/MultiblockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Lnet/minecraft/core/Direction;ZZ)Z",
            at = @At("HEAD")
    )
    private void grege$beginAttempt(MultiblockState worldState, BlockPos centerPos, Direction frontFacing,
                                    Direction upwardsFacing, boolean isFlipped, boolean savePredicate,
                                    CallbackInfoReturnable<Boolean> cir) {
        if (worldState instanceof IStructureDiagnostics diagnostics) {
            diagnostics.grege$beginAttempt();
        }
    }

    @Redirect(
            method = "checkPatternAt(Lcom/gregtechceu/gtceu/api/pattern/MultiblockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Lnet/minecraft/core/Direction;ZZ)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/gregtechceu/gtceu/api/pattern/TraceabilityPredicate;test(Lcom/gregtechceu/gtceu/api/pattern/MultiblockState;)Z"
            )
    )
    private boolean grege$recordPredicateTest(TraceabilityPredicate predicate, MultiblockState worldState) {
        boolean matched = predicate.test(worldState);
        if (worldState instanceof IStructureDiagnostics diagnostics) {
            diagnostics.grege$recordTest(matched);
        }
        return matched;
    }
}
