package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible;

import net.minecraft.network.chat.Component;

import java.util.Locale;

public enum DreamCell {
    HIDDEN(0x0D0B18),
    CALM(0x3A3357),
    BRITTLE(0x4F9FD8),
    BOILING(0xE58A2E),
    UNSTABLE(0xC02238),
    ALLOY(0xFFE27A);

    public static final DreamCell[] VALUES = values();

    public final int color;

    DreamCell(int color) {
        this.color = color;
    }

    public Component title() {
        return Component.translatable(key());
    }

    public Component info() {
        return Component.translatable(key() + ".info");
    }

    private String key() {
        return "gregecore.dreamers_crucible.zone." + name().toLowerCase(Locale.ROOT);
    }
}
