package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.machines.GCYMMachines;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.threadParts.ThreadT1OverclockPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.threadParts.ThreadT1PartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.threadParts.ThreadT2PartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.threadParts.ThreadT3PartMachine;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Locale;

public enum MasteryNode {
    TIER_1(Branch.TIER, 1, 3, 1),
    TIER_2(Branch.TIER, 2, 4, 2),
    TIER_3(Branch.TIER, 3, 5, 3),
    SPEED_1(Branch.SPEED, 1, 1, 15),
    SPEED_2(Branch.SPEED, 2, 1, 15),
    SPEED_3(Branch.SPEED, 3, 2, 15),
    SPEED_4(Branch.SPEED, 4, 2, 45),
    PARALLEL_1(Branch.PARALLEL, 1, 1, 32),
    PARALLEL_2(Branch.PARALLEL, 2, 1, 128),
    PARALLEL_3(Branch.PARALLEL, 3, 2, 512),
    PARALLEL_4(Branch.PARALLEL, 4, 2, 1024),
    THREADING_1(Branch.THREADING, 1, 2, 2),
    THREADING_2(Branch.THREADING, 2, 2, 4),
    THREADING_3(Branch.THREADING, 3, 2, 6),
    THREADING_4(Branch.THREADING, 4, 3, 8);

    private static final String[] ROMAN = {"I", "II", "III", "IV", "V", "VI"};

    public final Branch branch;
    public final int level;
    public final int cost;
    public final int value;

    MasteryNode(Branch branch, int level, int cost, int value) {
        this.branch = branch;
        this.level = level;
        this.cost = cost;
        this.value = value;
    }

    public MasteryNode previous() {
        for (MasteryNode node : values()) {
            if (node.branch == branch && node.level == level - 1) {
                return node;
            }
        }
        return null;
    }

    public boolean isPerfectOverclock() {
        return this == SPEED_3;
    }

    public ItemStack icon() {
        return switch (branch) {
            case SPEED -> switch (level) {
                case 1 -> GTItems.CONVEYOR_MODULE_IV.asStack();
                case 2 -> GTItems.CONVEYOR_MODULE_LuV.asStack();
                case 3 -> GTItems.CONVEYOR_MODULE_ZPM.asStack();
                default -> GTItems.CONVEYOR_MODULE_UV.asStack();
            };
            case PARALLEL -> new ItemStack(GCYMMachines.PARALLEL_HATCH[GTValues.IV + level - 1].getItem());
            case THREADING -> new ItemStack(switch (level) {
                case 1 -> ThreadT1OverclockPartMachine.THREADING_1_O_MACHINE.getItem();
                case 2 -> ThreadT1PartMachine.THREADING_1_MACHINE.getItem();
                case 3 -> ThreadT2PartMachine.THREADING_2_MACHINE.getItem();
                default -> ThreadT3PartMachine.THREADING_3_MACHINE.getItem();
            });
            default -> new ItemStack(branch.icon);
        };
    }

    public Component title() {
        return Component.translatable("gregecore.ars_fulguris.node", branch.title(), ROMAN[level - 1]);
    }

    public Component effect() {
        String amount = String.valueOf(value);
        return switch (branch) {
            case TIER -> Component.translatable("gregecore.ars_fulguris.effect.tier", amount);
            case SPEED -> isPerfectOverclock()
                    ? Component.translatable("gregecore.ars_fulguris.effect.speed_perfect", amount)
                    : Component.translatable("gregecore.ars_fulguris.effect.speed", amount);
            case PARALLEL -> Component.translatable("gregecore.ars_fulguris.effect.parallel", amount);
            case THREADING -> Component.translatable("gregecore.ars_fulguris.effect.threading", amount);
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
        TIER(0, -1, 0xFFAA00, Items.NETHER_STAR),
        SPEED(1, 0, 0x55FFFF, Items.SUGAR),
        PARALLEL(0, 1, 0x55FF55, Items.CHEST),
        THREADING(-1, 0, 0xFF55FF, Items.STRING);

        public final int dx;
        public final int dy;
        public final int color;
        private final Item icon;

        Branch(int dx, int dy, int color, Item icon) {
            this.dx = dx;
            this.dy = dy;
            this.color = color;
            this.icon = icon;
        }

        public Component title() {
            return Component.translatable("gregecore.ars_fulguris.branch." + name().toLowerCase(Locale.ROOT));
        }
    }
}
