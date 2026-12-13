package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.function.IntPredicate;

public class MasteryState {

    public static final int MAX_TIER = 3;
    public static final String RECIPE_TIER_KEY = "tier";
    private static final int TREE_VERSION = 2;

    private final EnumSet<MasteryNode> owned = EnumSet.noneOf(MasteryNode.class);
    private final long[] progress = new long[MasteryQuest.values().length];
    private int highestTier = 0;

    public enum NodeStatus {
        OWNED,
        AVAILABLE,
        TOO_EXPENSIVE,
        LOCKED
    }

    public boolean owns(MasteryNode node) {
        return owned.contains(node);
    }

    public int highestTier() {
        return highestTier;
    }

    public int currentTier() {
        int tier = 0;
        for (MasteryNode node : owned) {
            if (node.branch == MasteryNode.Branch.TIER) {
                tier = Math.max(tier, node.value);
            }
        }
        return tier;
    }

    public long progress(MasteryQuest quest) {
        return progress[quest.ordinal()];
    }

    public boolean isUnlocked(MasteryQuest quest) {
        return quest.tier <= highestTier;
    }

    public boolean isComplete(MasteryQuest quest) {
        return progress[quest.ordinal()] >= quest.target;
    }

    public static final int STARTING_POINTS = 0;

    public int earnedPoints() {
        int points = STARTING_POINTS;
        for (MasteryQuest quest : MasteryQuest.values()) {
            if (isComplete(quest)) {
                points += quest.reward;
            }
        }
        return points;
    }

    public int spentPoints() {
        int points = 0;
        for (MasteryNode node : owned) {
            points += node.cost;
        }
        return points;
    }

    public int availablePoints() {
        return earnedPoints() - spentPoints();
    }

    public int completedQuests() {
        int count = 0;
        for (MasteryQuest quest : MasteryQuest.values()) {
            if (isComplete(quest)) {
                count++;
            }
        }
        return count;
    }

    public int unlockedQuests() {
        int count = 0;
        for (MasteryQuest quest : MasteryQuest.values()) {
            if (isUnlocked(quest)) {
                count++;
            }
        }
        return count;
    }

    public NodeStatus status(MasteryNode node) {
        if (owned.contains(node)) {
            return NodeStatus.OWNED;
        }
        MasteryNode parent = node.parent();
        if (parent != null && !owned.contains(parent)) {
            return NodeStatus.LOCKED;
        }
        MasteryNode requiredTier = node.requiredTier();
        if (requiredTier != null && !owned.contains(requiredTier)) {
            return NodeStatus.LOCKED;
        }
        return availablePoints() >= node.cost ? NodeStatus.AVAILABLE : NodeStatus.TOO_EXPENSIVE;
    }

    public boolean purchase(MasteryNode node) {
        if (status(node) != NodeStatus.AVAILABLE) {
            return false;
        }
        owned.add(node);
        if (node.branch == MasteryNode.Branch.TIER) {
            highestTier = Math.max(highestTier, node.value);
        }
        return true;
    }

    public boolean respec() {
        if (owned.isEmpty()) {
            return false;
        }
        owned.clear();
        return true;
    }

    public double durationMultiplier() {
        int reduction = 0;
        for (MasteryNode node : owned) {
            if (node.branch == MasteryNode.Branch.SPEED) {
                reduction += node.value;
            }
        }
        return Math.max(0.05, 1.0 - reduction / 100.0);
    }

    public boolean perfectOverclock() {
        for (MasteryNode node : owned) {
            if (node.isPerfectOverclock()) {
                return true;
            }
        }
        return false;
    }

    public int maxParallel() {
        int parallels = Math.max(1, sum(MasteryNode.Branch.PARALLEL));
        for (MasteryNode node : owned) {
            if (node.branch == MasteryNode.Branch.MULTIPLIER) {
                parallels *= node.value;
            }
        }
        return parallels;
    }

    public int maxThreads() {
        return Math.max(1, sum(MasteryNode.Branch.THREADING));
    }

    private int sum(MasteryNode.Branch branch) {
        int total = 0;
        for (MasteryNode node : owned) {
            if (node.branch == branch) {
                total += node.value;
            }
        }
        return total;
    }

    private boolean isValidTree() {
        for (MasteryNode node : owned) {
            MasteryNode parent = node.parent();
            MasteryNode requiredTier = node.requiredTier();
            if ((parent != null && !owned.contains(parent)) || (requiredTier != null && !owned.contains(requiredTier))) {
                return false;
            }
        }
        return true;
    }

    public boolean add(MasteryQuest.Type type, long amount, IntPredicate param) {
        if (amount <= 0) {
            return false;
        }
        boolean changed = false;
        for (MasteryQuest quest : MasteryQuest.values()) {
            if (quest.type != type || !isUnlocked(quest) || isComplete(quest) || !param.test(quest.param)) {
                continue;
            }
            int index = quest.ordinal();
            long sum = progress[index] + amount;
            progress[index] = sum < 0 ? quest.target : Math.min(quest.target, sum);
            changed = true;
        }
        return changed;
    }

    public boolean record(MasteryQuest.Type type, long value) {
        boolean changed = false;
        for (MasteryQuest quest : MasteryQuest.values()) {
            if (quest.type != type || !isUnlocked(quest) || isComplete(quest)) {
                continue;
            }
            int index = quest.ordinal();
            long capped = Math.min(quest.target, value);
            if (capped > progress[index]) {
                progress[index] = capped;
                changed = true;
            }
        }
        return changed;
    }

    public boolean tickUptime() {
        return add(MasteryQuest.Type.UPTIME, 1, param -> true);
    }

    public boolean resetUptime() {
        boolean changed = false;
        for (MasteryQuest quest : MasteryQuest.values()) {
            if (quest.type == MasteryQuest.Type.UPTIME && !isComplete(quest) && progress[quest.ordinal()] > 0) {
                progress[quest.ordinal()] = 0;
                changed = true;
            }
        }
        return changed;
    }

    public static int recipeTier(CompoundTag data) {
        if (data == null || !data.contains(RECIPE_TIER_KEY)) {
            return 0;
        }
        if (data.contains(RECIPE_TIER_KEY, Tag.TAG_STRING)) {
            try {
                return Integer.parseInt(data.getString(RECIPE_TIER_KEY).trim());
            } catch (NumberFormatException e) {
                return Integer.MAX_VALUE;
            }
        }
        return data.getInt(RECIPE_TIER_KEY);
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        ListTag nodes = new ListTag();
        for (MasteryNode node : owned) {
            nodes.add(StringTag.valueOf(node.name()));
        }
        tag.put("Owned", nodes);
        tag.putInt("TreeVersion", TREE_VERSION);
        CompoundTag quests = new CompoundTag();
        for (MasteryQuest quest : MasteryQuest.values()) {
            long value = progress[quest.ordinal()];
            if (value > 0) {
                quests.putLong(quest.name(), value);
            }
        }
        tag.put("Quests", quests);
        tag.putInt("HighestTier", highestTier);
        return tag;
    }

    public void load(CompoundTag tag) {
        owned.clear();
        Arrays.fill(progress, 0);
        if (tag == null) {
            highestTier = 0;
            return;
        }
        if (tag.getInt("TreeVersion") == TREE_VERSION) {
            ListTag nodes = tag.getList("Owned", Tag.TAG_STRING);
            for (int i = 0; i < nodes.size(); i++) {
                MasteryNode node = MasteryNode.byName(nodes.getString(i));
                if (node != null) {
                    owned.add(node);
                }
            }
        }
        CompoundTag quests = tag.getCompound("Quests");
        for (String key : quests.getAllKeys()) {
            MasteryQuest quest = MasteryQuest.byName(key);
            if (quest != null) {
                progress[quest.ordinal()] = Math.max(0, Math.min(quest.target, quests.getLong(key)));
            }
        }
        highestTier = Math.max(0, Math.min(MAX_TIER, tag.getInt("HighestTier")));
        highestTier = Math.max(highestTier, currentTier());
        if (availablePoints() < 0 || !isValidTree()) {
            owned.clear();
        }
    }
}
