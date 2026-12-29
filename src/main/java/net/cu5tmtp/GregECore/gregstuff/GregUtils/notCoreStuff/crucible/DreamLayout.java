package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public record DreamLayout(DreamZones zones, List<DreamMetal> metals, List<DreamAlloy> alloys) {

    @Nullable
    public DreamMetal metal(String id) {
        for (DreamMetal metal : metals) {
            if (metal.id().equals(id)) {
                return metal;
            }
        }
        return null;
    }

    @Nullable
    public DreamAlloy alloyAt(double x, double y) {
        for (DreamAlloy alloy : alloys) {
            if (alloy.contains(x, y)) {
                return alloy;
            }
        }
        return null;
    }

    public DreamCell cellAt(double x, double y) {
        return alloyAt(x, y) != null ? DreamCell.ALLOY : zones.cellAt(x, y);
    }
}
