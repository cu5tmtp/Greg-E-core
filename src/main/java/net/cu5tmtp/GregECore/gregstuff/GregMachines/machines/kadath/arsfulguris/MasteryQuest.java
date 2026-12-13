package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris;

import net.minecraft.network.chat.Component;

import java.util.Locale;

public enum MasteryQuest {
    T0_SMELT(0, Type.SMELT, 100_000L, 0, 1),
    T0_RECIPES(0, Type.EBF_RECIPES, 1_000L, 0, 1),
    T0_HEAT(0, Type.EBF_HEAT, 200L, 4500, 1),
    T0_ENERGY(0, Type.CONSUME_EU, 500_000_000_000L, 0, 1),
    T0_UPTIME(0, Type.UPTIME, 10L * 60 * 20, 0, 1),
    T0_PARALLEL(0, Type.PARALLEL, 8L, 0, 1),
    T0_THREADS(0, Type.THREADS, 2L, 0, 1),
    T0_BATCH(0, Type.PARALLEL_TOTAL, 10_000L, 0, 1),
    T1_SMELT(1, Type.SMELT, 250_000L, 0, 1),
    T1_FORGING(1, Type.FORGING, 100L, 1, 2),
    T1_HEAT(1, Type.EBF_HEAT, 500L, 7200, 1),
    T1_PARALLEL(1, Type.PARALLEL, 96L, 0, 2),
    T1_UPTIME(1, Type.UPTIME, 30L * 60 * 20, 0, 1),
    T1_ENERGY(1, Type.CONSUME_EU, 5_000_000_000_000L, 0, 1),
    T1_FORGED(1, Type.FORGE_ITEMS, 5_000L, 0, 2),
    T2_SMELT(2, Type.SMELT, 1_000_000L, 0, 3),
    T2_FORGING(2, Type.FORGING, 500L, 2, 3),
    T2_HEAT(2, Type.EBF_HEAT, 1_000L, 9000, 2),
    T2_THREADS(2, Type.THREADS, 6L, 0, 2),
    T2_PARALLEL(2, Type.PARALLEL, 384L, 0, 3),
    T2_ENERGY(2, Type.CONSUME_EU, 25_000_000_000_000L, 0, 2),
    T2_UPTIME(2, Type.UPTIME, 60L * 60 * 20, 0, 2),
    T2_OVERCLOCK(2, Type.PERFECT_OC, 100L, 0, 1),
    T3_SMELT(3, Type.SMELT, 2_000_000L, 0, 3),
    T3_FORGING(3, Type.FORGING, 1_000L, 3, 4),
    T3_THREADS(3, Type.THREADS, 8L, 0, 3),
    T3_PARALLEL(3, Type.PARALLEL, 1_536L, 0, 3),
    T3_UPTIME(3, Type.UPTIME, 120L * 60 * 20, 0, 3),
    T3_ENERGY(3, Type.CONSUME_EU, 500_000_000_000_000L, 0, 3),
    T3_FORGED(3, Type.FORGE_ITEMS, 50_000L, 0, 2);

    private static final String[] SUFFIXES = {"", "K", "M", "G", "T", "P", "E"};

    public final int tier;
    public final Type type;
    public final long target;
    public final int param;
    public final int reward;

    MasteryQuest(int tier, Type type, long target, int param, int reward) {
        this.tier = tier;
        this.type = type;
        this.target = target;
        this.param = param;
        this.reward = reward;
    }

    public Component description() {
        String key = "gregecore.ars_fulguris.quest." + type.name().toLowerCase(Locale.ROOT);
        return switch (type) {
            case UPTIME -> Component.translatable(key, durationWords(target));
            case EBF_HEAT, FORGING -> Component.translatable(key, compact(target), String.valueOf(param));
            default -> Component.translatable(key, compact(target));
        };
    }

    public String progressText(long progress) {
        long shown = Math.min(progress, target);
        if (type == Type.UPTIME) {
            return clock(shown) + " / " + clock(target);
        }
        return compact(shown) + " / " + compact(target);
    }

    public static String compact(long value) {
        if (value < 1000) {
            return Long.toString(value);
        }
        double scaled = value;
        int index = 0;
        while (scaled >= 1000 && index < SUFFIXES.length - 1) {
            scaled /= 1000;
            index++;
        }
        if (scaled == Math.floor(scaled)) {
            return (long) scaled + SUFFIXES[index];
        }
        return String.format(Locale.ROOT, "%.1f", Math.floor(scaled * 10) / 10) + SUFFIXES[index];
    }

    private static String durationWords(long ticks) {
        long seconds = ticks / 20;
        if (seconds % 3600 == 0) {
            return (seconds / 3600) + " h";
        }
        return (seconds / 60) + " min";
    }

    private static String clock(long ticks) {
        long seconds = ticks / 20;
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long rest = seconds % 60;
        if (hours > 0) {
            return String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, rest);
        }
        return String.format(Locale.ROOT, "%d:%02d", minutes, rest);
    }

    public static MasteryQuest byName(String name) {
        for (MasteryQuest quest : values()) {
            if (quest.name().equals(name)) {
                return quest;
            }
        }
        return null;
    }

    public enum Type {
        SMELT,
        EBF_RECIPES,
        EBF_HEAT,
        CONSUME_EU,
        UPTIME,
        FORGING,
        PARALLEL,
        THREADS,
        PARALLEL_TOTAL,
        FORGE_ITEMS,
        PERFECT_OC
    }
}
