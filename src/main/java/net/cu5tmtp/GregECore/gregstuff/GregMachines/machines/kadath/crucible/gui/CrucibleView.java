package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.crucible.gui;

import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible.DreamCell;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible.DreamMelt;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible.DreamZones;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class CrucibleView {

    final byte[] cells = new byte[DreamZones.SIZE * DreamZones.SIZE];
    final DreamMelt melt = new DreamMelt();
    final List<Metal> metals = new ArrayList<>();
    final List<Alloy> alloys = new ArrayList<>();
    int cellsRevision;
    int capacity;
    int pouring = -1;
    int[] ladles = {0, 0};
    @Nullable
    Hint hint;

    record Metal(String id, int color, @Nullable Double angle) {
    }

    record Alloy(ItemStack item, double x, double y) {
    }

    record Hint(double x, double y, double angle) {
    }

    void load(CompoundTag tag) {
        melt.load(tag.getCompound("Melt"));
        capacity = tag.getInt("Capacity");
        pouring = tag.getInt("Pouring");
        int[] selected = tag.getIntArray("Ladles");
        ladles = selected.length == 2 ? selected : new int[]{0, 0};
        CompoundTag savedHint = tag.getCompound("Hint");
        hint = savedHint.isEmpty() ? null :
                new Hint(savedHint.getDouble("X"), savedHint.getDouble("Y"), savedHint.getDouble("Angle"));
        metals.clear();
        ListTag savedMetals = tag.getList("Metals", Tag.TAG_COMPOUND);
        for (int i = 0; i < savedMetals.size(); i++) {
            CompoundTag metal = savedMetals.getCompound(i);
            metals.add(new Metal(metal.getString("Id"), metal.getInt("Color"),
                    metal.contains("Angle") ? metal.getDouble("Angle") : null));
        }
        alloys.clear();
        ListTag savedAlloys = tag.getList("Alloys", Tag.TAG_COMPOUND);
        for (int i = 0; i < savedAlloys.size(); i++) {
            CompoundTag alloy = savedAlloys.getCompound(i);
            alloys.add(new Alloy(ItemStack.of(alloy.getCompound("Item")), alloy.getDouble("X"), alloy.getDouble("Y")));
        }
    }

    @Nullable
    Metal metalIn(int ladle) {
        int index = ladles[ladle];
        return index >= 0 && index < metals.size() ? metals.get(index) : null;
    }

    DreamCell cell(int index) {
        return DreamCell.VALUES[cells[index]];
    }
}
