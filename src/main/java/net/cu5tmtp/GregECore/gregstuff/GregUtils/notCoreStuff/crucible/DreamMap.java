package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.recipe.GregERecipeTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DreamMap extends SavedData {

    public static final String RING_KEY = "ring";
    public static final String SIZE_KEY = "size";

    private static final String NAME = "greg_ecore_dream_map";
    private static final int REFRESH_INTERVAL = 100;
    private static final int REVEAL_RADIUS = 60;
    private static final int[] SPOT_SIZES = {40, 34, 28, 24};
    private static final int[] MAX_COSTS = {4200, 8400, 14000, 14000};
    private static final int START_DISTANCE = 120;
    private static final int PLACE_TRIES = 6000;
    private static final int SITE_GAP = 160;
    private static final int UNSTABLE_GAP = 15;
    private static final double JITTER = Math.toRadians(8);
    private static final double WIDEST_GAP = Math.toRadians(140);
    private static final double HINT_ERROR = Math.toRadians(20);
    private static final int HINT_GRID = 50;

    private static final Item[] TEST_ALLOYS = {Items.COPPER_INGOT, Items.IRON_INGOT, Items.GOLD_INGOT, Items.BRICK,
            Items.NETHER_BRICK, Items.NETHERITE_INGOT};
    private static final int[] TEST_RINGS = {1, 1, 2, 2, 3, 4};

    private final Map<String, Double> angles = new HashMap<>();
    private final Set<String> knownMetals = new HashSet<>();
    private final Map<String, Site> sites = new HashMap<>();
    private final Map<String, List<DreamMelt.Step>> journal = new LinkedHashMap<>();
    private BitSet seen = new BitSet();
    private int revision;

    private long seed;
    @Nullable
    private DreamZones zones;
    @Nullable
    private DreamLayout layout;
    private long refreshedAt;

    private record Site(int ring, double x, double y) {
    }

    private record AlloyEntry(String id, ItemStack item, int ring, double radius) {
    }

    public record Hint(String alloy, double x, double y, double angle) {

        public CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putString("Alloy", alloy);
            tag.putDouble("X", x);
            tag.putDouble("Y", y);
            tag.putDouble("Angle", angle);
            return tag;
        }

        public static Hint load(CompoundTag tag) {
            return new Hint(tag.getString("Alloy"), tag.getDouble("X"), tag.getDouble("Y"), tag.getDouble("Angle"));
        }
    }

    public static DreamMap get(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        DreamMap map = overworld.getDataStorage().computeIfAbsent(DreamMap::load, DreamMap::new, NAME);
        if (map.zones == null) {
            map.seed = DreamZones.mix(overworld.getSeed() ^ NAME.hashCode() * 0x9E3779B97F4A7C15L);
            map.zones = new DreamZones(map.seed);
        }
        return map;
    }

    public DreamLayout getLayout(ServerLevel level) {
        long time = level.getServer().overworld().getGameTime();
        if (layout == null || time < refreshedAt || time - refreshedAt >= REFRESH_INTERVAL) {
            layout = createLayout(level);
            refreshedAt = time;
        }
        return layout;
    }

    private DreamLayout createLayout(ServerLevel level) {
        Map<String, List<Fluid>> metals = new LinkedHashMap<>();
        Map<String, AlloyEntry> alloys = new LinkedHashMap<>();
        for (GTRecipe recipe : level.getRecipeManager().getAllRecipesFor(GregERecipeTypes.DREAMERS_CRUCIBLE)) {
            ItemStack item = firstOutput(recipe);
            if (!item.isEmpty()) {
                addAlloy(alloys, item, number(recipe.data, RING_KEY), number(recipe.data, SIZE_KEY));
            } else {
                addMetal(metals, inputFluids(recipe));
            }
        }
        if (metals.isEmpty()) {
            for (String id : angles.keySet()) {
                Fluid fluid = ForgeRegistries.FLUIDS.getValue(ResourceLocation.tryParse(id));
                if (fluid != null && fluid != Fluids.EMPTY) {
                    addMetal(metals, List.of(fluid));
                }
            }
        }
        if (metals.isEmpty()) {
            for (Material material : List.of(GTMaterials.Iron, GTMaterials.Gold, GTMaterials.Osmium)) {
                addMetal(metals, List.of(material.getFluid(FluidStorageKeys.LIQUID)));
            }
        }
        if (alloys.isEmpty()) {
            for (int i = 0; i < TEST_ALLOYS.length; i++) {
                addAlloy(alloys, new ItemStack(TEST_ALLOYS[i]), TEST_RINGS[i], 0);
            }
        }
        List<DreamMetal> listedMetals = createMetals(metals);
        return new DreamLayout(zones, listedMetals, createAlloys(alloys.values(), listedMetals));
    }

    private static void addMetal(Map<String, List<Fluid>> metals, List<Fluid> fluids) {
        if (!fluids.isEmpty()) {
            metals.putIfAbsent(ForgeRegistries.FLUIDS.getKey(fluids.get(0)).toString(), fluids);
        }
    }

    private static void addAlloy(Map<String, AlloyEntry> alloys, ItemStack item, int ring, int size) {
        int clamped = Mth.clamp(ring, 1, DreamZones.RINGS);
        String id = ForgeRegistries.ITEMS.getKey(item.getItem()).toString();
        alloys.putIfAbsent(id, new AlloyEntry(id, item, clamped, size > 0 ? size : SPOT_SIZES[clamped - 1]));
    }

    private static int number(@Nullable CompoundTag data, String key) {
        if (data == null) {
            return 0;
        }
        if (data.contains(key, Tag.TAG_STRING)) {
            try {
                return Integer.parseInt(data.getString(key).trim());
            } catch (NumberFormatException exception) {
                return 0;
            }
        }
        return data.getInt(key);
    }

    private static ItemStack firstOutput(GTRecipe recipe) {
        for (Content content : recipe.getOutputContents(ItemRecipeCapability.CAP)) {
            ItemStack[] items = ItemRecipeCapability.CAP.of(content.getContent()).getItems();
            if (items.length > 0) {
                return items[0].copy();
            }
        }
        return ItemStack.EMPTY;
    }

    private static List<Fluid> inputFluids(GTRecipe recipe) {
        List<Fluid> fluids = new ArrayList<>();
        for (Content content : recipe.getInputContents(FluidRecipeCapability.CAP)) {
            for (FluidStack stack : FluidRecipeCapability.CAP.of(content.getContent()).getStacks()) {
                fluids.add(stack.getFluid());
            }
        }
        return fluids;
    }

    private List<DreamMetal> createMetals(Map<String, List<Fluid>> entries) {
        List<String> ids = entries.keySet().stream().sorted().toList();
        spreadMetals(ids);
        List<DreamMetal> metals = new ArrayList<>();
        for (String id : ids) {
            Material material = ChemicalHelper.getMaterial(entries.get(id).get(0));
            int color = material == null || material.isNull() ? (int) DreamZones.mix(id.hashCode()) | 0x404040 : material.getMaterialRGB();
            metals.add(new DreamMetal(id, entries.get(id), color & 0xFFFFFF, angles.get(id)));
        }
        return metals;
    }

    private void spreadMetals(List<String> ids) {
        boolean anyPlaced = ids.stream().anyMatch(angles::containsKey);
        boolean changed = false;
        for (String id : ids) {
            if (anyPlaced && !angles.containsKey(id)) {
                double[] gap = widestGap(ids);
                angles.put(id, gap[0] + gap[1] / 2);
                changed = true;
            }
        }
        if (!anyPlaced || ids.size() >= 3 && widestGap(ids)[1] > WIDEST_GAP) {
            spreadEvenly(ids);
            changed = true;
        }
        if (changed) {
            setDirty();
        }
    }

    private void spreadEvenly(List<String> ids) {
        RandomSource random = RandomSource.create(DreamZones.mix(seed + 1));
        List<String> order = new ArrayList<>(ids);
        Collections.shuffle(order, new java.util.Random(seed));
        double start = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < order.size(); i++) {
            double jitter = (random.nextDouble() * 2 - 1) * JITTER;
            angles.put(order.get(i), start + Math.PI * 2 * i / order.size() + jitter);
        }
        ids.forEach(knownMetals::remove);
        journal.replaceAll((alloy, steps) -> steps.stream().anyMatch(step -> ids.contains(step.metal())) ? List.of() : steps);
    }

    private double[] widestGap(Collection<String> ids) {
        double[] sorted = ids.stream().filter(angles::containsKey)
                .mapToDouble(id -> Mth.positiveModulo(angles.get(id), Math.PI * 2)).sorted().toArray();
        double[] widest = {0, 0};
        for (int i = 0; i < sorted.length; i++) {
            double next = i + 1 < sorted.length ? sorted[i + 1] : sorted[0] + Math.PI * 2;
            if (next - sorted[i] > widest[1]) {
                widest = new double[]{sorted[i], next - sorted[i]};
            }
        }
        return widest;
    }

    private List<DreamAlloy> createAlloys(Collection<AlloyEntry> entries, List<DreamMetal> metals) {
        List<AlloyEntry> sorted = entries.stream()
                .sorted(Comparator.comparingInt(AlloyEntry::ring).thenComparing(AlloyEntry::id)).toList();
        List<DreamAlloy> alloys = new ArrayList<>();
        for (AlloyEntry entry : sorted) {
            Site site = sites.get(entry.id());
            if (site == null || site.ring() != entry.ring() && !isDiscovered(entry.id())) {
                sites.remove(entry.id());
                site = placeSite(entry, sorted, metals);
                sites.put(entry.id(), site);
                setDirty();
            }
            alloys.add(new DreamAlloy(entry.id(), entry.item(), entry.ring(), site.x(), site.y(), entry.radius()));
        }
        return alloys;
    }

    private Site placeSite(AlloyEntry entry, List<AlloyEntry> listed, List<DreamMetal> metals) {
        RandomSource random = RandomSource.create(DreamZones.mix(seed ^ entry.id().hashCode() * 0x9E3779B97F4A7C15L));
        double nearest = Math.max(START_DISTANCE, (entry.ring() - 1) * DreamZones.RING_WIDTH) + entry.radius();
        double farthest = entry.ring() * DreamZones.RING_WIDTH - entry.radius();
        Site fallback = null;
        for (int attempt = 0; attempt < PLACE_TRIES; attempt++) {
            double distance = Mth.lerp(random.nextDouble(), nearest, Math.max(nearest, farthest));
            double angle = random.nextDouble() * Math.PI * 2;
            Site site = new Site(entry.ring(), Math.cos(angle) * distance, Math.sin(angle) * distance);
            if (!zones.isReachable(site.x(), site.y()) || zones.nearUnstable(site.x(), site.y(), entry.radius() + UNSTABLE_GAP) ||
                    zones.cellAt(site.x(), site.y()) == DreamCell.BOILING) {
                continue;
            }
            if (attempt < PLACE_TRIES / 2 && pathCost(site, metals) > MAX_COSTS[entry.ring() - 1]) {
                continue;
            }
            double gap = nearestSite(site, listed) - entry.radius();
            if (gap >= (attempt < PLACE_TRIES / 3 ? SITE_GAP : SPOT_SIZES[0])) {
                return site;
            }
            if (fallback == null) {
                fallback = site;
            }
        }
        return fallback != null ? fallback : new Site(entry.ring(), nearest, 0);
    }

    private double nearestSite(Site site, List<AlloyEntry> listed) {
        double nearest = Double.MAX_VALUE;
        for (AlloyEntry other : listed) {
            Site placed = sites.get(other.id());
            if (placed != null) {
                nearest = Math.min(nearest, Math.hypot(placed.x() - site.x(), placed.y() - site.y()));
            }
        }
        return nearest;
    }

    private double pathCost(Site site, List<DreamMetal> metals) {
        double best = Double.MAX_VALUE;
        for (DreamMetal first : metals) {
            for (DreamMetal second : metals) {
                double determinant = first.dx() * second.dy() - first.dy() * second.dx();
                if (Math.abs(determinant) < 1.0E-4) {
                    continue;
                }
                double a = (site.x() * second.dy() - site.y() * second.dx()) / determinant;
                double b = (site.y() * first.dx() - site.x() * first.dy()) / determinant;
                if (a >= 0 && b >= 0) {
                    best = Math.min(best, a + b);
                }
            }
        }
        return best / DreamMelt.UNITS_PER_MB;
    }

    public boolean isKnown(DreamMetal metal) {
        return knownMetals.contains(metal.id());
    }

    public void learnMetal(DreamMetal metal) {
        if (knownMetals.add(metal.id())) {
            setDirty();
        }
    }

    public boolean isDiscovered(String alloy) {
        return journal.containsKey(alloy);
    }

    public List<DreamMelt.Step> getSteps(String alloy) {
        return journal.getOrDefault(alloy, List.of());
    }

    public boolean recordCast(DreamLayout layout, DreamAlloy alloy, DreamMelt melt) {
        List<DreamMelt.Step> known = journal.get(alloy.id());
        List<DreamMelt.Step> steps = leadsTo(layout, alloy, melt.steps()) ? List.copyOf(melt.steps()) : List.of();
        if (known == null || !steps.isEmpty() && (known.isEmpty() || amountOf(known) > amountOf(steps))) {
            journal.put(alloy.id(), steps);
            setDirty();
        }
        return known == null;
    }

    private static boolean leadsTo(DreamLayout layout, DreamAlloy alloy, List<DreamMelt.Step> steps) {
        DreamMelt replay = new DreamMelt();
        for (DreamMelt.Step step : steps) {
            DreamMetal metal = layout.metal(step.metal());
            for (int i = 0; i < step.amount(); i++) {
                if (metal == null || replay.pour(layout.zones(), metal) != DreamMelt.Outcome.MOVED) {
                    return false;
                }
            }
        }
        return alloy.contains(replay.x(), replay.y());
    }

    public static int amountOf(List<DreamMelt.Step> steps) {
        return steps.stream().mapToInt(DreamMelt.Step::amount).sum();
    }

    @Nullable
    public Hint findHint(DreamLayout layout, double x, double y) {
        DreamAlloy nearest = null;
        for (DreamAlloy alloy : layout.alloys()) {
            if (!isDiscovered(alloy.id()) && (nearest == null ||
                    Math.hypot(alloy.x() - x, alloy.y() - y) < Math.hypot(nearest.x() - x, nearest.y() - y))) {
                nearest = alloy;
            }
        }
        if (nearest == null) {
            return null;
        }
        long place = Mth.floor(x / HINT_GRID) * 31L + Mth.floor(y / HINT_GRID);
        RandomSource random = RandomSource.create(DreamZones.mix(seed ^ nearest.id().hashCode() + place * 0x9E3779B97F4A7C15L));
        return new Hint(nearest.id(), x, y,
                Math.atan2(nearest.y() - y, nearest.x() - x) + (random.nextDouble() * 2 - 1) * HINT_ERROR);
    }

    public void reveal(double x, double y) {
        boolean changed = false;
        for (double cellY = y - REVEAL_RADIUS; cellY <= y + REVEAL_RADIUS; cellY += DreamZones.CELL) {
            for (double cellX = x - REVEAL_RADIUS; cellX <= x + REVEAL_RADIUS; cellX += DreamZones.CELL) {
                int cell = DreamZones.cellIndex(cellX, cellY);
                if (cell >= 0 && !seen.get(cell) && DreamZones.isInside(DreamZones.cellX(cell), DreamZones.cellY(cell)) &&
                        Math.hypot(DreamZones.cellX(cell) - x, DreamZones.cellY(cell) - y) <= REVEAL_RADIUS) {
                    seen.set(cell);
                    changed = true;
                }
            }
        }
        if (changed) {
            revision++;
            setDirty();
        }
    }

    public int getRevision() {
        return revision;
    }

    public BitSet getSeen() {
        return (BitSet) seen.clone();
    }

    public static DreamCell cellAt(DreamLayout layout, int cell) {
        return layout.cellAt(DreamZones.cellX(cell), DreamZones.cellY(cell));
    }

    public static DreamMap load(CompoundTag tag) {
        DreamMap map = new DreamMap();
        CompoundTag angles = tag.getCompound("Angles");
        angles.getAllKeys().forEach(id -> map.angles.put(id, angles.getDouble(id)));
        ListTag known = tag.getList("KnownMetals", Tag.TAG_STRING);
        for (int i = 0; i < known.size(); i++) {
            map.knownMetals.add(known.getString(i));
        }
        CompoundTag sites = tag.getCompound("Sites");
        for (String id : sites.getAllKeys()) {
            CompoundTag site = sites.getCompound(id);
            map.sites.put(id, new Site(site.getInt("Ring"), site.getDouble("X"), site.getDouble("Y")));
        }
        CompoundTag journal = tag.getCompound("Journal");
        journal.getAllKeys().forEach(id -> map.journal.put(id, DreamMelt.Step.load(journal.getList(id, Tag.TAG_COMPOUND))));
        map.seen = BitSet.valueOf(tag.getLongArray("Seen"));
        return map;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        CompoundTag savedAngles = new CompoundTag();
        angles.forEach(savedAngles::putDouble);
        tag.put("Angles", savedAngles);
        ListTag known = new ListTag();
        knownMetals.forEach(id -> known.add(StringTag.valueOf(id)));
        tag.put("KnownMetals", known);
        CompoundTag savedSites = new CompoundTag();
        sites.forEach((id, site) -> {
            CompoundTag saved = new CompoundTag();
            saved.putInt("Ring", site.ring());
            saved.putDouble("X", site.x());
            saved.putDouble("Y", site.y());
            savedSites.put(id, saved);
        });
        tag.put("Sites", savedSites);
        CompoundTag savedJournal = new CompoundTag();
        journal.forEach((id, steps) -> savedJournal.put(id, DreamMelt.Step.save(steps)));
        tag.put("Journal", savedJournal);
        tag.putLongArray("Seen", seen.toLongArray());
        return tag;
    }
}
