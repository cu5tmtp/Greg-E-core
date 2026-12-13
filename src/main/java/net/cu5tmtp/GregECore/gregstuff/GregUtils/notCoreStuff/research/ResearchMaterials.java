package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.research;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.recipe.GregERecipeTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

public final class ResearchMaterials {

    public static final String RECIPE_KEY = "research_material";
    public static final String FAIL_OUTPUT_KEY = "fail_output";
    public static final String TESTS_TAG = "GregEResearchTests";

    public static final String[] PROPERTY_KEYS = {
            "core_temperature", "plasma_density", "magnetic_flux", "fusion_resonance", "radiation_output"
    };
    public static final int PROPERTY_COUNT = PROPERTY_KEYS.length;

    public static final int MIN_VALUE = 100;
    public static final int MAX_VALUE = 10000;
    public static final int STEP = 100;
    public static final int RANGE_SPAN = 200;
    public static final double EXACT_BASE = 5.0;
    public static final double EXACT_MAX = 30.0;
    public static final double RANGE_BASE = 15.0;
    public static final double RANGE_MAX = 50.0;
    public static final double BREAK_STEP_BASE = 30.0;
    public static final double BREAK_STEP_MIN = 10.0;

    private ResearchMaterials() {
    }

    public static Component propertyName(int index) {
        return Component.translatable("gregecore.research.property." + PROPERTY_KEYS[index]);
    }

    @Nullable
    public static ResourceLocation getRecipeMaterial(@Nullable GTRecipe recipe) {
        if (recipe == null || recipe.data == null || !recipe.data.contains(RECIPE_KEY)) return null;
        return ResourceLocation.tryParse(recipe.data.getString(RECIPE_KEY));
    }

    public static Set<ResourceLocation> getResearchMaterials(@Nullable Level level) {
        Set<ResourceLocation> materials = new HashSet<>();
        if (level == null) return materials;
        for (GTRecipe recipe : level.getRecipeManager().getAllRecipesFor(GregERecipeTypes.SOLARIS_REFICERE)) {
            ResourceLocation material = getRecipeMaterial(recipe);
            if (material != null) materials.add(material);
        }
        return materials;
    }

    @Nullable
    public static ResourceLocation getItemId(ItemStack stack) {
        if (stack.isEmpty()) return null;
        return ForgeRegistries.ITEMS.getKey(stack.getItem());
    }

    public static boolean isResearchMaterial(@Nullable Level level, ItemStack stack) {
        ResourceLocation id = getItemId(stack);
        return id != null && getResearchMaterials(level).contains(id);
    }

    public static long getSeed(ServerLevel level) {
        return level.getServer().overworld().getSeed();
    }

    public static int getValue(long seed, ResourceLocation material, int property) {
        long hash = mix(seed ^ (material.toString().hashCode() * 0x9E3779B97F4A7C15L));
        hash = mix(hash + (property + 1) * 0xBF58476D1CE4E5B9L);
        int steps = (MAX_VALUE - MIN_VALUE) / STEP + 1;
        return MIN_VALUE + (int) Math.floorMod(hash, (long) steps) * STEP;
    }

    public static int[] getValues(ServerLevel level, ResourceLocation material) {
        long seed = getSeed(level);
        int[] values = new int[PROPERTY_COUNT];
        for (int i = 0; i < PROPERTY_COUNT; i++) {
            values[i] = getValue(seed, material, i);
        }
        return values;
    }

    public static int rangeLow(int value, RandomSource random) {
        int lowest = Math.max(MIN_VALUE, value - RANGE_SPAN);
        int highest = Math.min(value, MAX_VALUE - RANGE_SPAN);
        int options = (highest - lowest) / STEP + 1;
        return lowest + random.nextInt(options) * STEP;
    }

    public static int getTests(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? 0 : tag.getInt(TESTS_TAG);
    }

    public static void setTests(ItemStack stack, int tests) {
        stack.getOrCreateTag().putInt(TESTS_TAG, tests);
    }

    public static double gapClosed(int machines) {
        return 1.0 - Math.pow(0.5, Math.max(0, machines));
    }

    public static double exactChance(int supercomputers) {
        return EXACT_BASE + (EXACT_MAX - EXACT_BASE) * gapClosed(supercomputers);
    }

    public static double rangeChance(int supercomputers) {
        return RANGE_BASE + (RANGE_MAX - RANGE_BASE) * gapClosed(supercomputers);
    }

    public static double nothingChance(int supercomputers) {
        return 100.0 - exactChance(supercomputers) - rangeChance(supercomputers);
    }

    public static double breakStep(int laboratories) {
        return BREAK_STEP_BASE - (BREAK_STEP_BASE - BREAK_STEP_MIN) * gapClosed(laboratories);
    }

    public static double breakChance(int tests, int laboratories) {
        return Math.min(100.0, tests * breakStep(laboratories));
    }

    public static String percent(double value) {
        String text = String.format(java.util.Locale.ROOT, "%.1f", value);
        return text.endsWith(".0") ? text.substring(0, text.length() - 2) : text;
    }

    private static long mix(long z) {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }
}
