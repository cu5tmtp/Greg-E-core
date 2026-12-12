package net.cu5tmtp.GregECore.mixin.gregtech;

import com.gregtechceu.gtceu.api.pattern.MultiblockState;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.structure.IStructureDiagnostics;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.structure.StructureMismatch;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = MultiblockState.class, remap = false)
public abstract class MultiblockStateMixin implements IStructureDiagnostics {

    @Unique
    private volatile StructureMismatch grege$bestMismatch;
    @Unique
    private int grege$attemptMatched;
    @Unique
    private boolean grege$attemptFailed;

    @Override
    public void grege$resetDiagnostics() {
        grege$bestMismatch = null;
        grege$beginAttempt();
    }

    @Override
    public void grege$beginAttempt() {
        grege$attemptMatched = 0;
        grege$attemptFailed = false;
    }

    @Override
    public void grege$recordTest(boolean matched) {
        if (matched) {
            if (!grege$attemptFailed) grege$attemptMatched++;
            return;
        }
        if (grege$attemptFailed) return;
        grege$attemptFailed = true;

        MultiblockState self = (MultiblockState) (Object) this;
        StructureMismatch best = grege$bestMismatch;
        if (best == null || grege$attemptMatched > best.matchedBefore()) {
            grege$bestMismatch = new StructureMismatch(self.getPos(), self.getBlockState(), self.predicate,
                    self.error, grege$attemptMatched);
        }
    }

    @Override
    @Nullable
    public StructureMismatch grege$getBestMismatch() {
        return grege$bestMismatch;
    }
}
