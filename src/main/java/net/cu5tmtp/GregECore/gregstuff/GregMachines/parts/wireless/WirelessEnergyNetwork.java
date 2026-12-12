package net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.wireless;

import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class WirelessEnergyNetwork {

    public static final int MIN_FREQUENCY = 1;
    public static final int MAX_FREQUENCY = 32767;
    public static final int DEFAULT_FREQUENCY = 1;

    private static final Int2ObjectOpenHashMap<List<WirelessEnergyHatchPartMachine>> RECEIVERS = new Int2ObjectOpenHashMap<>();
    private static final Int2IntOpenHashMap NEXT_START = new Int2IntOpenHashMap();

    private WirelessEnergyNetwork() {}

    public static int clampFrequency(int frequency) {
        return Math.max(MIN_FREQUENCY, Math.min(MAX_FREQUENCY, frequency));
    }

    public static int channelKey(int tier, int frequency) {
        return (tier << 16) | frequency;
    }

    public static void addReceiver(int channel, WirelessEnergyHatchPartMachine hatch) {
        List<WirelessEnergyHatchPartMachine> list = RECEIVERS.computeIfAbsent(channel, c -> new ArrayList<>());
        if (!list.contains(hatch)) {
            list.add(hatch);
        }
    }

    public static void removeReceiver(int channel, WirelessEnergyHatchPartMachine hatch) {
        List<WirelessEnergyHatchPartMachine> list = RECEIVERS.get(channel);
        if (list == null) return;
        list.remove(hatch);
        if (list.isEmpty()) {
            RECEIVERS.remove(channel);
            NEXT_START.remove(channel);
        }
    }

    public static List<WirelessEnergyHatchPartMachine> getReceivers(int channel) {
        List<WirelessEnergyHatchPartMachine> list = RECEIVERS.get(channel);
        return list == null ? Collections.emptyList() : list;
    }

    public static int nextStartIndex(int channel, int size) {
        int start = NEXT_START.get(channel) % size;
        NEXT_START.put(channel, (start + 1) % size);
        return start;
    }

    public static void clear() {
        RECEIVERS.clear();
        NEXT_START.clear();
    }
}
