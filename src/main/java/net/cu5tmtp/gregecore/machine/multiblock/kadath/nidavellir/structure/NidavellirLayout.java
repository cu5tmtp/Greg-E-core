package net.cu5tmtp.gregecore.machine.multiblock.kadath.nidavellir.structure;

import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.common.data.GCYMBlocks;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import net.cu5tmtp.gregecore.registry.GreggyBlocks;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;

public final class NidavellirLayout {

    public static final int RINGS = 3;
    public static final int CENTER_DISTANCE = 36;

    private static final int CONTROLLER_AISLE = 67;
    private static final int CONTROLLER_COLUMN = 31;
    private static final int CONTROLLER_ROW = 2;
    private static final int PLATFORM_AISLE = 64;
    private static final double MIDDLE_RING = 25.0;
    private static final double OUTER_RING = 29.0;

    private static final String[][] AISLES = {
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaabbbbbbbbbbbaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaacdceeeeecdcaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaabbbbbbbbbbbaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaabbbbaaaaaaaaaaabbbbaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaceecaaaaaaaaaaaceecaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaabbbbaaaaaaaaaaabbbbaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaabbbaaaaaaaaaaaaaaaaaaabbbaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaacdcaaaaaaaaaaaaaaaaaaacdcaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaabbbaaaaaaaaaaaaaaaaaaabbbaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaabbaaaaaaaaaaaaaaaaaaaaaaaaabbaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaccaaaaaaaaaaaaaaaaaaaaaaaaaccaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaabbaaaaaaaaaaaaaaaaaaaaaaaaabbaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaabbaaaaaaaaabbbbbbbbbbbaaaaaaaaabbaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaccaaaaaaaaacdceeeeecdcaaaaaaaaaccaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaabbaaaaaaaaabbbbbbbbbbbaaaaaaaaabbaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaabaaaaaaaabbbaaaaaaaaaaabbbaaaaaaaabaaaaaaaaaaaaaa", "aaaaaaaaaaaaaadaaaaaaaacecaaaaaaaaaaacecaaaaaaaadaaaaaaaaaaaaaa", "aaaaaaaaaaaaaabaaaaaaaabbbaaaaaaaaaaabbbaaaaaaaabaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaabbaaaaaabbbaaaaaaaaaaaaaaaaabbbaaaaaabbaaaaaaaaaaaa", "aaaaaaaaaaaaccaaaaaacdcaaaaaaaaaaaaaaaaacdcaaaaaaccaaaaaaaaaaaa", "aaaaaaaaaaaabbaaaaaabbbaaaaaaaaaaaaaaaaabbbaaaaaabbaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaabaaaaaabbaaaaaaaaaaaaaaaaaaaaaaabbaaaaaabaaaaaaaaaaa", "aaaaaaaaaaacaaaaaaccaaaaaaaaaaaaaaaaaaaaaaaccaaaaaacaaaaaaaaaaa", "aaaaaaaaaaabaaaaaabbaaaaaaaaaaaaaaaaaaaaaaabbaaaaaabaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaabaaaaabbaaaaaaaaabbbbbbbbbaaaaaaaaabbaaaaabaaaaaaaaaa", "aaaaaaaaaacaaaaaccaaaaaaaaacdceeecdcaaaaaaaaaccaaaaacaaaaaaaaaa", "aaaaaaaaaabaaaaabbaaaaaaaaabbbbbbbbbaaaaaaaaabbaaaaabaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaabaaaaabaaaaaaabbbbaaaaaaaaabbbbaaaaaaabaaaaabaaaaaaaaa", "aaaaaaaaadaaaaacaaaaaaaceecaaaaaaaaaceecaaaaaaacaaaaadaaaaaaaaa", "aaaaaaaaabaaaaabaaaaaaabbbbaaaaaaaaabbbbaaaaaaabaaaaabaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaabaaaaabaaaaaabbaaaaaaaaaaaaaaaaabbaaaaaabaaaaabaaaaaaaa", "aaaaaaaacaaaaacaaaaaaccaaaaaaaaaaaaaaaaaccaaaaaacaaaaacaaaaaaaa", "aaaaaaaabaaaaabaaaaaabbaaaaaaaaaaaaaaaaabbaaaaaabaaaaabaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaabaaaaabaaaaabbaaaaaaaaaaaaaaaaaaaaabbaaaaabaaaaabaaaaaaa", "aaaaaaacaaaaacaaaaaccaaaaaaaaaaaaaaaaaaaaaccaaaaacaaaaacaaaaaaa", "aaaaaaabaaaaabaaaaabbaaaaaaaaaaaaaaaaaaaaabbaaaaabaaaaabaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaabaaaaabaaaaabaaaaaaaaaaaaaaaaaaaaaaaaabaaaaabaaaaabaaaaaa", "aaaaaacaaaaadaaaaadaaaaaaaaaaaaaaaaaaaaaaaaadaaaaadaaaaacaaaaaa", "aaaaaabaaaaabaaaaabaaaaaaaaaaaaaaaaaaaaaaaaabaaaaabaaaaabaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaabaaaabaaaabbaaaaaaaaaaaaaaaaaaaaaaaaaaabbaaaabaaaabaaaaaa", "aaaaaacaaaacaaaaccaaaaaaaaaaaaaaaaaaaaaaaaaaaccaaaacaaaacaaaaaa", "aaaaaabaaaabaaaabbaaaaaaaaaaaaaaaaaaaaaaaaaaabbaaaabaaaabaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaabaaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaaabaaaaa", "aaaaadaaaacaaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaacaaaadaaaaa", "aaaaabaaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaaabaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaabaaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaaabaaaa", "aaaacaaaacaaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaacaaaacaaaa", "aaaabaaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaaabaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaabaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaabaaaa", "aaaacaaacaaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaacaaacaaaa", "aaaabaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaabaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaabaaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaaabaaa", "aaacaaaacaaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaacaaaacaaa", "aaabaaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaaabaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaabaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaabaaa", "aaacaaacaaaadaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaadaaaacaaacaaa", "aaabaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaabaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aabaaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaabaa", "aacaaaacaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaacaaaacaa", "aabaaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaabaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aabaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaabaa", "aadaaacaaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaacaaadaa", "aabaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaabaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aabaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaabaa", "aacaaadaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaadaaacaa", "aabaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaabaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "abaaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaaba", "acaaaacaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaacaaaaca", "abaaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaaba", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "abaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaba", "aeaaacaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaacaaaea", "abaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaba", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "abaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaba", "aeaaaeaaaeaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaeaaaeaaaea", "abaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaba", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "abaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaba", "acaaacaaaeaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaeaaacaaaca", "abaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaba", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "baaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaab", "caaacaaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaacaaac", "baaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaab", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "daaadaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaadaaad", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "caaacaaadaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaadaaacaaac", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "eaaaeaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaeaaae", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "eaaaeaaaeaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaeaaaeaaae", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "eaaaeaaaeaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaeaaaeaaae", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "eaaaeaaaeaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaeaaaeaaae", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "eaaaeaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaeaaae", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "caaacaaadaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaadaaacaaac", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "daaadaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaadaaad", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "baaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaab", "caaacaaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaacaaac", "baaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaab", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "abaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaba", "acaaacaaaeaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaeaaacaaaca", "abaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaba", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "abaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaba", "aeaaaeaaaeaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaeaaaeaaaea", "abaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaba", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "abaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaba", "aeaaacaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaacaaaea", "abaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaba", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "abaaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaaba", "acaaaacaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaacaaaaca", "abaaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaaba", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aabaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaabaa", "aacaaadaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaadaaacaa", "aabaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaabaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aabaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaabaa", "aadaaacaaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaacaaadaa", "aabaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaabaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aabaaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaabaa", "aacaaaacaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaacaaaacaa", "aabaaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaabaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaabaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaabaaa", "aaacaaacaaaadaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaadaaaacaaacaaa", "aaabaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaabaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaabaaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaaabaaa", "aaacaaaacaaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaacaaaacaaa", "aaabaaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaaabaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaabaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaabaaaa", "aaaacaaacaaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaacaaacaaaa", "aaaabaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaabaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaabaaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaaabaaaa", "aaaacaaaacaaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaacaaaacaaaa", "aaaabaaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaaabaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaabaaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaaabaaaaa", "aaaaadaaaacaaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaacaaaadaaaaa", "aaaaabaaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaaabaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaabaaaabaaaabbaaaaaaaaaaaaaaaaaaaaaaaaaaabbaaaabaaaabaaaaaa", "aaaaaacaaaacaaaaccaaaaaaaaaaaaaaaaaaaaaaaaaaaccaaaacaaaacaaaaaa", "aaaaaabaaaabaaaabbaaaaaaaaaaaaaaaaaaaaaaaaaaabbaaaabaaaabaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaabaaaaabaaaaabaaaaaaaaaaaaaaaaaaaaaaaaabaaaaabaaaaabaaaaaa", "aaaaaacaaaaadaaaaadaaaaaaaaaaaaaaaaaaaaaaaaadaaaaadaaaaacaaaaaa", "aaaaaabaaaaabaaaaabaaaaaaaaaaaaaaaaaaaaaaaaabaaaaabaaaaabaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaabaaaaabaaaaabbaaaaaaaaaaaaaaaaaaaaabbaaaaabaaaaabaaaaaaa", "aaaaaaacaaaaacaaaaaccaaaaaaaaaaaaaaaaaaaaaccaaaaacaaaaacaaaaaaa", "aaaaaaabaaaaabaaaaabbaaaaaaaaaaaaaaaaaaaaabbaaaaabaaaaabaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaabaaaaabaaaaaabbaaaaaaaaaaaaaaaaabbaaaaaabaaaaabaaaaaaaa", "aaaaaaaacaaaaacaaaaaaccaaaaaaaaaaaaaaaaaccaaaaaacaaaaacaaaaaaaa", "aaaaaaaabaaaaabaaaaaabbaaaaaaaaaaaaaaaaabbaaaaaabaaaaabaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaabaaaaabaaaaaaabbbbaaaaaaaaabbbbaaaaaaabaaaaabaaaaaaaaa", "aaaaaaaaadaaaaacaaaaaaaceecaaaaaaaaaceecaaaaaaacaaaaadaaaaaaaaa", "aaaaaaaaabaaaaabaaaaaaabbbbaaaaaaaaabbbbaaaaaaabaaaaabaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaafffaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaabaaaaabbaaaaaaaaabbfaaafbbaaaaaaaaabbaaaaabaaaaaaaaaa", "aaaaaaaaaacaaaaaccaaaaaaaaacdfaaafdcaaaaaaaaaccaaaaacaaaaaaaaaa", "aaaaaaaaaabaaaaabbaaaaaaaaabbfaaafbbaaaaaaaaabbaaaaabaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaafffaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaabaaaaaabbaaaaaaaaaaaaaaaaaaaaaaabbaaaaaabaaaaaaaaaaa", "aaaaaaaaaaacaaaaaaccaaaaaaaaaaaaaaaaaaaaaaaccaaaaaacaaaaaaaaaaa", "aaaaaaaaaaabaaaaaabbaaaaaaaaaaaaaaaaaaaaaaabbaaaaaabaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaabbaaaaaabbbaaaaaaaaaaaaaaaaabbbaaaaaabbaaaaaaaaaaaa", "aaaaaaaaaaaaccaaaaaacdcaaaaaaaaaaaaaaaaacdcaaaaaaccaaaaaaaaaaaa", "aaaaaaaaaaaabbaaaaaabbbaaaaaaaaaaaaaaaaabbbaaaaaabbaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaabaaaaaaaabbbaaaaaaaaaaabbbaaaaaaaabaaaaaaaaaaaaaa", "aaaaaaaaaaaaaadaaaaaaaacecaaaaaaaaaaacecaaaaaaaadaaaaaaaaaaaaaa", "aaaaaaaaaaaaaabaaaaaaaabbbaaaaaaaaaaabbbaaaaaaaabaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaafffaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaabbaaaaaaaaabbbfaaafbbbaaaaaaaaabbaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaccaaaaaaaaacdcfaaafcdcaaaaaaaaaccaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaabbaaaaaaaaabbbfaaafbbbaaaaaaaaabbaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaafffaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaabbaaaaaaaaaaaaaaaaaaaaaaaaabbaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaccaaaaaaaaaaaaaaaaaaaaaaaaaccaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaabbaaaaaaaaaaaaaaaaaaaaaaaaabbaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaabbbaaaaaaaaaaaaaaaaaaabbbaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaacdcaaaaaaaaaaaaaaaaaaacdcaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaabbbaaaaaaaaaaaaaaaaaaabbbaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaabbbbaaaaaaaaaaabbbbaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaceecaaaaaaaaaaaceecaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaabbbbaaaaaaaaaaabbbbaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaafffaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaabbbfaaafbbbaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaacdcfaaafcdcaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaabbbfaaafbbbaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaafffaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaagggaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaghhhgaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaghhhgaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaghhhgaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaafaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaSaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},
            {"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaagggaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"}
    };

    private static final List<RingBlock> RING_BLOCKS = findRingBlocks();

    public record RingBlock(int ring, int x, int y, int z, char symbol) {

        public boolean glows() {
            return symbol == 'd' || symbol == 'e';
        }
    }

    private NidavellirLayout() {
    }

    public static FactoryBlockPattern start() {
        FactoryBlockPattern pattern = FactoryBlockPattern.start();
        for (String[] aisle : AISLES) {
            pattern.aisle(aisle);
        }
        return pattern;
    }

    public static Block ringBlock(char symbol) {
        return switch (symbol) {
            case 'b' -> GCYMBlocks.CASING_STRESS_PROOF.get();
            case 'c' -> GreggyBlocks.ECLIPSE_CASING.get();
            case 'd' -> GreggyBlocks.CREPKIUM_COIL.get();
            case 'e' -> GTBlocks.CASING_LAMINATED_GLASS.get();
            case 'f' -> GreggyBlocks.MAGNETAR_CASING.get();
            default -> throw new IllegalArgumentException("No ring block for " + symbol);
        };
    }

    public static List<RingBlock> ringBlocks() {
        return RING_BLOCKS;
    }

    private static List<RingBlock> findRingBlocks() {
        List<RingBlock> blocks = new ArrayList<>();
        for (int aisle = 0; aisle < PLATFORM_AISLE; aisle++) {
            for (int row = 0; row < AISLES[aisle].length; row++) {
                String line = AISLES[aisle][row];
                for (int column = 0; column < line.length(); column++) {
                    if (line.charAt(column) != 'a') {
                        int x = CONTROLLER_COLUMN - column;
                        int z = CONTROLLER_AISLE - aisle - CENTER_DISTANCE;
                        double distance = Math.sqrt(x * x + z * z);
                        int ring = distance > OUTER_RING ? 0 : distance > MIDDLE_RING ? 1 : 2;
                        blocks.add(new RingBlock(ring, x, row - CONTROLLER_ROW, z, line.charAt(column)));
                    }
                }
            }
        }
        return List.copyOf(blocks);
    }
}
