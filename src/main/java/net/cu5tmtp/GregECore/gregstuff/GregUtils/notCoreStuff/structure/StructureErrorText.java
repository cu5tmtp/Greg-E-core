package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.structure;

import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.pattern.MultiblockState;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;
import com.gregtechceu.gtceu.api.pattern.error.PatternError;
import com.gregtechceu.gtceu.api.pattern.error.PatternStringError;
import com.gregtechceu.gtceu.api.pattern.error.SinglePredicateError;
import com.gregtechceu.gtceu.api.pattern.predicates.SimplePredicate;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class StructureErrorText {

    private static final int MAX_CANDIDATES = 4;
    private static final String INVALID_STRUCTURE_KEY = "gtceu.multiblock.invalid_structure";

    private StructureErrorText() {}

    public static List<Component> getDetails(IMultiController controller) {
        if (controller.isFormed() || controller.self().isRemote()) return List.of();
        MultiblockState state = controller.getMultiblockState();
        if (state == null) return List.of();
        try {
            return buildDetails(state);
        } catch (RuntimeException e) {
            return List.of();
        }
    }

    public static void append(IMultiController controller, List<Component> textList) {
        List<Component> details = getDetails(controller);
        if (details.isEmpty()) return;

        int insertAt = findInvalidStructureLine(textList);
        if (insertAt < 0) {
            textList.addAll(details);
        } else {
            textList.addAll(insertAt + 1, details);
        }
    }

    private static List<Component> buildDetails(MultiblockState state) {
        List<Component> lines = new ArrayList<>();
        PatternError finalError = state.error;
        StructureMismatch mismatch = state instanceof IStructureDiagnostics diagnostics ?
                diagnostics.grege$getBestMismatch() : null;

        if (finalError instanceof SinglePredicateError countError && (countError.type == 1 || countError.type == 3)) {
            lines.add(Component.translatable("gregecore.structure.not_enough",
                    candidates(countError.predicate.getCandidates()), countError.getErrorInfo())
                    .withStyle(ChatFormatting.RED));
            return lines;
        }

        if (mismatch != null) {
            lines.add(position(mismatch.pos()));
            PatternError error = mismatch.error();
            if (error instanceof SinglePredicateError countError) {
                lines.add(Component.translatable("gregecore.structure.too_many",
                        candidates(countError.predicate.getCandidates()), countError.getErrorInfo())
                        .withStyle(ChatFormatting.RED));
            } else if (error instanceof PatternStringError) {
                lines.add(Component.translatable("gregecore.structure.reason", error.getErrorInfo())
                        .withStyle(ChatFormatting.RED));
            } else {
                lines.add(Component.translatable("gregecore.structure.found", found(mismatch.found()))
                        .withStyle(ChatFormatting.GRAY));
                lines.add(Component.translatable("gregecore.structure.expected", expected(mismatch.expected()))
                        .withStyle(ChatFormatting.GRAY));
            }
            return lines;
        }

        if (finalError instanceof PatternStringError || finalError instanceof SinglePredicateError) {
            lines.add(Component.translatable("gregecore.structure.reason", finalError.getErrorInfo())
                    .withStyle(ChatFormatting.RED));
        }
        return lines;
    }

    private static Component position(BlockPos pos) {
        return Component.translatable("gregecore.structure.problem_at",
                Component.literal(String.valueOf(pos.getX())).withStyle(ChatFormatting.GOLD),
                Component.literal(String.valueOf(pos.getY())).withStyle(ChatFormatting.GOLD),
                Component.literal(String.valueOf(pos.getZ())).withStyle(ChatFormatting.GOLD))
                .withStyle(ChatFormatting.RED);
    }

    private static Component found(BlockState state) {
        if (state == null) return Component.literal("?");
        return state.getBlock().getName().copy().withStyle(ChatFormatting.WHITE);
    }

    private static Component expected(TraceabilityPredicate predicate) {
        if (predicate == null) return Component.literal("?");
        List<ItemStack> all = new ArrayList<>();
        for (SimplePredicate simple : predicate.common) {
            all.addAll(simple.getCandidates());
        }
        for (SimplePredicate simple : predicate.limited) {
            all.addAll(simple.getCandidates());
        }
        return candidates(all);
    }

    private static Component candidates(List<ItemStack> stacks) {
        Map<Item, ItemStack> unique = new LinkedHashMap<>();
        for (ItemStack stack : stacks) {
            if (!stack.isEmpty()) unique.putIfAbsent(stack.getItem(), stack);
        }
        if (unique.isEmpty()) return Component.literal("?");

        MutableComponent result = Component.empty();
        int shown = 0;
        for (ItemStack stack : unique.values()) {
            if (shown == MAX_CANDIDATES) {
                result.append(Component.literal(", +" + (unique.size() - MAX_CANDIDATES)));
                break;
            }
            if (shown > 0) result.append(Component.literal(", "));
            result.append(stack.getHoverName().copy().withStyle(ChatFormatting.WHITE));
            shown++;
        }
        return result;
    }

    private static int findInvalidStructureLine(List<Component> textList) {
        for (int i = 0; i < textList.size(); i++) {
            if (textList.get(i).getContents() instanceof TranslatableContents contents &&
                    INVALID_STRUCTURE_KEY.equals(contents.getKey())) {
                return i;
            }
        }
        return -1;
    }
}
