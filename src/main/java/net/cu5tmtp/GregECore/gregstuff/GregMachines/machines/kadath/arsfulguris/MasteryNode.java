package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.machines.GCYMMachines;
import com.tterrag.registrate.util.entry.ItemEntry;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.single.EpicParallelControlHatch;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.parallel.AdvancedParallelBoosterPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.parallel.ParallelBoosterPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.threadParts.ThreadT1OverclockPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.threadParts.ThreadT1PartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.threadParts.ThreadT2PartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.threadParts.ThreadT3PartMachine;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public enum MasteryNode {
    SPEED_1(Branch.SPEED, 1, 1, 5, null),
    PARALLEL_1(Branch.PARALLEL, 1, 1, 32, null),
    TIER_1(Branch.TIER, 1, 3, 1, null),
    SPEED_2(Branch.SPEED, 2, 1, 7, SPEED_1),
    THREADING_1(Branch.THREADING, 1, 1, 2, SPEED_1),
    PARALLEL_2(Branch.PARALLEL, 2, 1, 64, PARALLEL_1),
    THREADING_2(Branch.THREADING, 2, 2, 2, PARALLEL_1),
    SPEED_3(Branch.SPEED, 3, 1, 10, TIER_1),
    PARALLEL_3(Branch.PARALLEL, 3, 1, 96, TIER_1),
    PARALLEL_4(Branch.PARALLEL, 4, 2, 128, SPEED_3),
    TIER_2(Branch.TIER, 2, 4, 2, SPEED_3),
    SPEED_4(Branch.SPEED, 4, 2, 12, PARALLEL_3),
    MULTIPLIER_1(Branch.MULTIPLIER, 1, 3, 2, PARALLEL_3),
    SPEED_5(Branch.SPEED, 5, 2, 15, TIER_2),
    TIER_3(Branch.TIER, 3, 5, 3, TIER_2),
    PARALLEL_5(Branch.PARALLEL, 5, 2, 256, SPEED_5),
    SPEED_6(Branch.SPEED, 6, 2, 18, SPEED_5),
    PARALLEL_6(Branch.PARALLEL, 6, 2, 320, TIER_3),
    SPEED_7(Branch.SPEED, 7, 3, 23, TIER_3),
    PARALLEL_7(Branch.PARALLEL, 7, 3, 512, PARALLEL_6),
    THREADING_4(Branch.THREADING, 4, 3, 2, PARALLEL_6),
    PARALLEL_8(Branch.PARALLEL, 8, 3, 640, SPEED_7),
    MULTIPLIER_2(Branch.MULTIPLIER, 2, 4, 2, SPEED_7),
    OVERCLOCK(Branch.OVERCLOCK, 1, 3, 0, MULTIPLIER_1),
    THREADING_3(Branch.THREADING, 3, 2, 2, MULTIPLIER_1);

    private static final String[] ROMAN = {"I", "II", "III", "IV", "V", "VI", "VII", "VIII"};

    public final Branch branch;
    public final int level;
    public final int cost;
    public final int value;
    private final MasteryNode parent;

    MasteryNode(Branch branch, int level, int cost, int value, MasteryNode parent) {
        this.branch = branch;
        this.level = level;
        this.cost = cost;
        this.value = value;
        this.parent = parent;
    }

    public MasteryNode parent() {
        return parent;
    }

    public List<MasteryNode> children() {
        return childrenOf(this);
    }

    public static List<MasteryNode> childrenOf(MasteryNode node) {
        List<MasteryNode> list = new ArrayList<>();
        for (MasteryNode other : values()) {
            if (other.parent == node) {
                list.add(other);
            }
        }
        return Collections.unmodifiableList(list);
    }

    public MasteryNode requiredTier() {
        if (branch != Branch.TIER || level <= 1) {
            return null;
        }
        for (MasteryNode node : values()) {
            if (node.branch == Branch.TIER && node.level == level - 1) {
                return node;
            }
        }
        return null;
    }

    public boolean isPerfectOverclock() {
        return branch == Branch.OVERCLOCK;
    }

    public ItemStack icon() {
        return switch (branch) {
            case SPEED -> conveyor(level);
            case PARALLEL -> level == 8
                    ? new ItemStack(EpicParallelControlHatch.EPIC_PARALLEL_HATCH.getItem())
                    : new ItemStack(GCYMMachines.PARALLEL_HATCH[GTValues.IV + (level - 1) / 2].getItem());
            case THREADING -> new ItemStack(switch (level) {
                case 1 -> ThreadT1OverclockPartMachine.THREADING_1_O_MACHINE.getItem();
                case 2 -> ThreadT1PartMachine.THREADING_1_MACHINE.getItem();
                case 3 -> ThreadT2PartMachine.THREADING_2_MACHINE.getItem();
                default -> ThreadT3PartMachine.THREADING_3_MACHINE.getItem();
            });
            case MULTIPLIER -> new ItemStack(level == 1
                    ? ParallelBoosterPartMachine.PARALLEL_BOOSTER_MACHINE.getItem()
                    : AdvancedParallelBoosterPartMachine.ADVANCED_PARALLEL_BOOSTER_MACHINE.getItem());
            case OVERCLOCK -> GTItems.GRAVI_STAR.asStack();
            case TIER -> new ItemStack(Items.NETHER_STAR);
        };
    }

    private static ItemStack conveyor(int level) {
        ItemEntry<?> entry = switch (level) {
            case 1 -> GTItems.CONVEYOR_MODULE_IV;
            case 2 -> GTItems.CONVEYOR_MODULE_LuV;
            case 3 -> GTItems.CONVEYOR_MODULE_ZPM;
            case 4 -> GTItems.CONVEYOR_MODULE_UV;
            case 5 -> GTItems.CONVEYOR_MODULE_UHV;
            case 6 -> GTItems.CONVEYOR_MODULE_UEV;
            default -> GTItems.CONVEYOR_MODULE_UIV;
        };
        return entry == null ? GTItems.CONVEYOR_MODULE_UV.asStack() : new ItemStack(entry.get());
    }

    public Component title() {
        if (branch == Branch.OVERCLOCK) {
            return branch.title();
        }
        return Component.translatable("gregecore.ars_fulguris.node", branch.title(), ROMAN[level - 1]);
    }

    public Component effect() {
        String amount = String.valueOf(value);
        return switch (branch) {
            case TIER -> Component.translatable("gregecore.ars_fulguris.effect.tier", amount);
            case SPEED -> Component.translatable("gregecore.ars_fulguris.effect.speed", amount);
            case PARALLEL -> Component.translatable("gregecore.ars_fulguris.effect.parallel", amount);
            case THREADING -> Component.translatable("gregecore.ars_fulguris.effect.threading", amount);
            case MULTIPLIER -> Component.translatable("gregecore.ars_fulguris.effect.multiplier", amount);
            case OVERCLOCK -> Component.translatable("gregecore.ars_fulguris.effect.overclock");
        };
    }

    public static MasteryNode byName(String name) {
        for (MasteryNode node : values()) {
            if (node.name().equals(name)) {
                return node;
            }
        }
        return null;
    }

    public enum Branch {
        TIER(0xFFAA00),
        SPEED(0x55FFFF),
        PARALLEL(0x55FF55),
        THREADING(0xFF55FF),
        MULTIPLIER(0xFF5555),
        OVERCLOCK(0xFFFF55);

        public final int color;

        Branch(int color) {
            this.color = color;
        }

        public Component title() {
            return Component.translatable("gregecore.ars_fulguris.branch." + name().toLowerCase(Locale.ROOT));
        }
    }
}
