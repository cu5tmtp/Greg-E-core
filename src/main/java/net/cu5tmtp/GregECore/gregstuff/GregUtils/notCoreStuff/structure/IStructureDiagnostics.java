package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.structure;

import org.jetbrains.annotations.Nullable;

public interface IStructureDiagnostics {

    void grege$resetDiagnostics();

    void grege$beginAttempt();

    void grege$recordTest(boolean matched);

    @Nullable
    StructureMismatch grege$getBestMismatch();
}
