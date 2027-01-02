package net.cu5tmtp.gregecore.machine.multiblock.endgame.worldeater;

import com.gregtechceu.gtceu.api.GTValues;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public final class WorldEaterDemands {
    private static List<Entry> pool;

    public static final int DEADLINE_TICKS_PER_TIER = 200;
    public static final int MIN_COUNT = 5;
    public static final int MAX_COUNT = 9;

    private WorldEaterDemands() {}

    public static int deadlineFor(int tier) { return DEADLINE_TICKS_PER_TIER * tier; }

    public record Entry(Item item, int tier) {
        public int deadline() { return deadlineFor(tier); }
        public ItemStack stack(int count) { return new ItemStack(item, count); }
    }

    public static List<Entry> pool() {
        // Material forms and optional components must already be registered.
        if (pool == null) pool = build(ForgeRegistries.ITEMS::getValue);
        return pool;
    }

    static List<Entry> build(Function<ResourceLocation, Item> lookup) {
        var entries = new ArrayList<Entry>();

        for (int tier = GTValues.LV; tier <= GTValues.UHV; tier++) {
            String tierName = GTValues.VN[tier].toLowerCase(Locale.ROOT);

            for (String family : List.of(
                    "electric_motor", "electric_pump", "conveyor_module",
                    "electric_piston", "robot_arm", "sensor",
                    "emitter", "field_generator")) {

                var id = new ResourceLocation("gtceu", tierName + "_" + family);
                var item = lookup.apply(id);

                if (item != null && item != Items.AIR) {
                    entries.add(new Entry(item, tier));
                }
            }

            var circuitId = new ResourceLocation(
                    "kubejs", "universal/" + tierName
            );

            var circuitItem = lookup.apply(circuitId);

            if (circuitItem != null && circuitItem != Items.AIR) {
                entries.add(new Entry(circuitItem, tier));
            }
        }

        return List.copyOf(entries);
    }
}
