package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.structure;

import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;
import com.gregtechceu.gtceu.api.pattern.error.PatternError;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public record StructureMismatch(BlockPos pos, @Nullable BlockState found, @Nullable TraceabilityPredicate expected,
                                @Nullable PatternError error, int matchedBefore) {
}
