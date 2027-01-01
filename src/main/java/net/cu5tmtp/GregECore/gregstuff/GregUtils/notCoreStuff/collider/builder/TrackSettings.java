package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.builder;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public record TrackSettings(List<RingSettings> rings) {

    public static final int MAX_RINGS = 4;
    public static final TrackSettings DEFAULT = new TrackSettings(List.of(new RingSettings(16, 4, 1, 25)));

    private static final int DIAMETER_STEP = 19;

    public TrackSettings {
        rings = List.copyOf(rings);
    }

    public static TrackSettings decode(String text) {
        List<RingSettings> rings = new ArrayList<>();
        try {
            for (String ring : text.split(";")) {
                String[] values = ring.split(",");
                rings.add(new RingSettings(Integer.parseInt(values[0]), Integer.parseInt(values[1]),
                        Integer.parseInt(values[2]), Integer.parseInt(values[3])));
            }
        } catch (NumberFormatException | IndexOutOfBoundsException exception) {
            return DEFAULT;
        }
        return rings.size() > MAX_RINGS ? DEFAULT : new TrackSettings(rings);
    }

    public String encode() {
        return rings.stream()
                .map(ring -> ring.diameter() + "," + ring.accelerators() + "," + ring.targets() + "," + ring.leaveSpeed())
                .collect(Collectors.joining(";"));
    }

    public TrackSettings with(int index, RingSettings ring) {
        List<RingSettings> changed = new ArrayList<>(rings);
        changed.set(index, ring);
        return new TrackSettings(changed);
    }

    public TrackSettings withNextRing() {
        if (rings.size() >= MAX_RINGS) {
            return this;
        }
        RingSettings last = rings.get(rings.size() - 1);
        List<RingSettings> changed = new ArrayList<>(rings);
        changed.add(last.withDiameter(last.diameter() + DIAMETER_STEP));
        return new TrackSettings(changed);
    }

    public TrackSettings withoutLastRing() {
        return rings.size() <= 1 ? this : new TrackSettings(rings.subList(0, rings.size() - 1));
    }
}
