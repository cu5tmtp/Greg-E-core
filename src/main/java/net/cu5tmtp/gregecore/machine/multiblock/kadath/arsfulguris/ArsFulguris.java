package net.cu5tmtp.gregecore.machine.multiblock.kadath.arsfulguris;

import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.gui.fancy.TabsWidget;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import net.cu5tmtp.gregecore.client.renderer.registry.GregERenederRegistries;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.arsfulguris.logic.ArsFulgurisRecipeLogic;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.arsfulguris.mastery.MasteryNode;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.arsfulguris.mastery.MasteryQuest;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.arsfulguris.mastery.MasteryState;
import net.cu5tmtp.gregecore.registry.GreggyBlocks;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.arsfulguris.gui.MasteryQuestPage;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.arsfulguris.gui.MasteryTreePage;
import net.cu5tmtp.gregecore.recipe.logic.MultiThreadedRecipeLogic;
import net.cu5tmtp.gregecore.recipe.GregEModifiers;
import net.cu5tmtp.gregecore.recipe.GregERecipeTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.List;

import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.createWorkableCasingMachineModel;
import static net.cu5tmtp.gregecore.GregECore.REGISTRATE;

public class ArsFulguris extends WorkableElectricMultiblockMachine {

    public static final String DATA_KEY = "ArsFulguris";

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            ArsFulguris.class, WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    private final MasteryState mastery = new MasteryState();
    @DescSynced
    private int displayTier = 0;
    private TickableSubscription masterySubscription;

    public ArsFulguris(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public @NotNull ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    public MasteryState getMastery() {
        return mastery;
    }

    public int getDisplayTier() {
        return displayTier;
    }

    @Override
    protected RecipeLogic createRecipeLogic(Object... args) {
        return new ArsFulgurisRecipeLogic(this);
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        applyThreads();
        if (getRecipeLogic() instanceof MultiThreadedRecipeLogic logic) {
            logic.setMultiThreaded(true);
        }
        if (masterySubscription != null) {
            masterySubscription.unsubscribe();
        }
        masterySubscription = subscribeServerTick(this::masteryTick);
    }

    @Override
    public void onStructureInvalid() {
        if (masterySubscription != null) {
            masterySubscription.unsubscribe();
            masterySubscription = null;
        }
        if (getRecipeLogic() instanceof MultiThreadedRecipeLogic logic) {
            logic.setMultiThreaded(false);
        }
        super.onStructureInvalid();
    }

    private void applyThreads() {
        displayTier = mastery.currentTier();
        if (getRecipeLogic() instanceof MultiThreadedRecipeLogic logic) {
            logic.setMaxThreads(mastery.maxThreads());
        }
    }

    private void masteryTick() {
        if (!isFormed()) {
            return;
        }
        RecipeLogic logic = getRecipeLogic();
        boolean changed = false;
        if (logic.isWorking()) {
            changed = mastery.tickUptime();
            if (logic instanceof MultiThreadedRecipeLogic threaded) {
                changed |= mastery.record(MasteryQuest.Type.THREADS, threaded.getActiveThreads().size());
            }
        } else if (logic.isWaiting()) {
            changed = mastery.resetUptime();
        }
        if (changed) {
            markDirty();
        }
    }

    public void onRecipeCompleted(GTRecipe recipe) {
        if (recipe == null) {
            return;
        }
        CompoundTag data = recipe.data == null ? new CompoundTag() : recipe.data;
        if (recipe.recipeType == GTRecipeTypes.BLAST_RECIPES) {
            int temperature = data.getInt("ebf_temp");
            mastery.add(MasteryQuest.Type.SMELT, countOutputItems(recipe), param -> true);
            mastery.add(MasteryQuest.Type.EBF_RECIPES, 1, param -> true);
            mastery.add(MasteryQuest.Type.EBF_HEAT, 1, param -> temperature >= param);
        } else if (recipe.recipeType == GregERecipeTypes.PLASMA_FORGING) {
            int tier = MasteryState.recipeTier(data);
            mastery.add(MasteryQuest.Type.FORGING, 1, param -> tier != Integer.MAX_VALUE && tier >= param);
            mastery.add(MasteryQuest.Type.FORGE_ITEMS, countOutputItems(recipe), param -> true);
        }
        mastery.add(MasteryQuest.Type.CONSUME_EU, consumedEnergy(recipe), param -> true);
        mastery.record(MasteryQuest.Type.PARALLEL, recipe.parallels);
        mastery.add(MasteryQuest.Type.PARALLEL_TOTAL, Math.max(1, recipe.parallels), param -> true);
        if (mastery.perfectOverclock()) {
            mastery.add(MasteryQuest.Type.PERFECT_OC, 1, param -> true);
        }
        markDirty();
    }

    private static long countOutputItems(GTRecipe recipe) {
        long count = 0;
        for (Content content : recipe.getOutputContents(ItemRecipeCapability.CAP)) {
            Ingredient ingredient = ItemRecipeCapability.CAP.of(content.getContent());
            ItemStack[] stacks = ingredient.getItems();
            count += stacks.length > 0 ? Math.max(1, stacks[0].getCount()) : 1;
        }
        return count;
    }

    private static long consumedEnergy(GTRecipe recipe) {
        long perTick = recipe.getInputEUt().getTotalEU();
        long duration = Math.max(1, recipe.duration);
        if (perTick <= 0) {
            return 0;
        }
        if (perTick > Long.MAX_VALUE / duration) {
            return Long.MAX_VALUE;
        }
        return perTick * duration;
    }

    public void purchase(MasteryNode node) {
        if (mastery.purchase(node)) {
            applyThreads();
            markDirty();
        }
    }

    public int respec() {
        int refunded = mastery.spentPoints();
        if (mastery.respec()) {
            applyThreads();
            markDirty();
            return refunded;
        }
        return 0;
    }

    @Override
    public void saveCustomPersistedData(@NotNull CompoundTag tag, boolean forDrop) {
        super.saveCustomPersistedData(tag, forDrop);
        if (!forDrop) {
            tag.put(DATA_KEY, mastery.save());
        }
    }

    @Override
    public void loadCustomPersistedData(@NotNull CompoundTag tag) {
        mastery.load(tag.getCompound(DATA_KEY));
        displayTier = mastery.currentTier();
        super.loadCustomPersistedData(tag);
    }

    @Override
    public void attachSideTabs(TabsWidget sideTabs) {
        super.attachSideTabs(sideTabs);
        sideTabs.attachSubTab(new MasteryTreePage(this));
        sideTabs.attachSubTab(new MasteryQuestPage(this));
    }

    @Override
    public void addDisplayText(@NotNull List<Component> textList) {
        super.addDisplayText(textList);
        if (!isFormed()) {
            return;
        }
        textList.add(Component.translatable("gregecore.ars_fulguris.display.tier",
                String.valueOf(mastery.currentTier()), String.valueOf(MasteryState.MAX_TIER)).withStyle(ChatFormatting.GOLD));
        textList.add(Component.translatable("gregecore.ars_fulguris.display.points",
                String.valueOf(mastery.availablePoints()), String.valueOf(mastery.earnedPoints())).withStyle(ChatFormatting.AQUA));
        textList.add(Component.translatable("gregecore.ars_fulguris.display.quests",
                String.valueOf(mastery.completedQuests()), String.valueOf(mastery.unlockedQuests())).withStyle(ChatFormatting.GREEN));
        if (getRecipeLogic() instanceof MultiThreadedRecipeLogic logic && logic.isMultiThreaded()) {
            List<MultiThreadedRecipeLogic.RecipeThread> threads = logic.getActiveThreads();
            for (int i = 0; i < threads.size(); i++) {
                MultiThreadedRecipeLogic.RecipeThread thread = threads.get(i);
                int percent = thread.duration > 0 ? (int) (((float) thread.progress / thread.duration) * 100) : 0;
                textList.add(Component.literal("  Thread " + (i + 1) + ": " + percent + "%").withStyle(ChatFormatting.LIGHT_PURPLE));
            }
        }
        textList.add(Component.translatable("gregecore.ars_fulguris.display.hint").withStyle(ChatFormatting.GRAY));
    }

    private static Block registryBlock(String id) {
        return ForgeRegistries.BLOCKS.getValue(ResourceLocation.parse(id));
    }

    public static final MachineDefinition ARS_FULGURIS = REGISTRATE
            .multiblock("ars_fulguris", ArsFulguris::new)
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeTypes(GTRecipeTypes.BLAST_RECIPES, GregERecipeTypes.PLASMA_FORGING)
            .recipeModifiers(GregEModifiers::arsFulgurisMastery, GregEModifiers::arsFulgurisOverclock)
            .appearanceBlock(GreggyBlocks.UMBRAL_CASING)
            .pattern(definition -> FactoryBlockPattern.start()
                    .aisle("bbbbbbbbbcdddcbbbbbbbbb", "bbbbbbbbbceeecbbbbbbbbb", "bbbbbbbbbceeecbbbbbbbbb", "bbbbbbbbbceeecbbbbbbbbb", "bbbbbbbbbcdddcbbbbbbbbb", "bbbbbbbbbcbfbcbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb")
                    .aisle("bbbbbbbbbdaaadbbbbbbbbb", "bbbbbbbbbegggebbbbbbbbb", "bbbbbbbbbegggebbbbbbbbb", "bbbbbbbbbegggebbbbbbbbb", "bbbbbbbbbdhahdbbbbbbbbb", "bbbbbbbbbbfffbbbbbbbbbb", "bbbbbbbbbbcfcbbbbbbbbbb", "bbbbbbbbbbbcbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb")
                    .aisle("bbbbbbbbbdaaadbbbbbbbbb", "bbbbbbbbbegbgebbbbbbbbb", "bbbbbbbbbegbgebbbbbbbbb", "bbbbbbbbbegbgebbbbbbbbb", "bbbbbbbbbdaaadbbbbbbbbb", "bbbbbbbbbfffffbbbbbbbbb", "bbbbbbbbbbfffbbbbbbbbbb", "bbbbbbbbbbcfcbbbbbbbbbb", "bbbbbbbbbbbfbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb")
                    .aisle("bbbbbbbbbdaaadbbbbbbbbb", "bbbbbbbbbegggebbbbbbbbb", "bbbbbbbbbegggebbbbbbbbb", "bbbbbbbbbegggebbbbbbbbb", "bbbbbbbbbdhahdbbbbbbbbb", "bbbbbbbbbbfffbbbbbbbbbb", "bbbbbbbbbbcfcbbbbbbbbbb", "bbbbbbbbbbbcbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb")
                    .aisle("bbbbbbbbbcdddcbbbbbbbbb", "bbbbbbbbbceeecbbbbbbbbb", "bbbbbbbbbceeecbbbbbbbbb", "bbbbbbbbbceeecbbbbbbbbb", "bbbbbbbbbcdddcbbbbbbbbb", "bbbbbbbbbcbfbcbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb")
                    .aisle("bbbbbbbbbcidicbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb")
                    .aisle("bbbbbbbbbcidicbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb")
                    .aisle("bbbbbbbbciiiiicbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb")
                    .aisle("bbbbbbbcihhihhicbbbbbbb", "bbbbbbbbbbbcbbbbbbbbbbb", "bbbbbbbbbbbcbbbbbbbbbbb", "bbbbbbbbbbbcbbbbbbbbbbb", "bbbbbbbbbbbcbbbbbbbbbbb", "bbbbbbbbbbcccbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb")
                    .aisle("cdddcccihhhihhhicccdddc", "ceeecbbbbjgggjbbbbceeec", "ceeecbbbbjgggjbbbbceeec", "ceeecbbbbjgggjbbbbceeec", "cdddcbbbbjgggjbbbbcdddc", "cbfbcbbbbckkkcbbbbcbfbc", "bbbbbbbbbbbcbbbbbbbbbbb", "bbbbbbbbbbbcbbbbbbbbbbb", "bbbbbbbbbbbcbbbbbbbbbbb", "bbbbbbbbbbbcbbbbbbbbbbb", "bbbbbbbbbbbcbbbbbbbbbbb", "bbbbbbbbbbdkdbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb")
                    .aisle("daaadiiihhhihhhiiidaaad", "egggebbbbgbbbgbbbbeggge", "egggebbbbgbbbgbbbbeggge", "egggebbbbgbbbgbbbbeggge", "dhahdbbbbgbbbgbbbbdhahd", "bfffbbbbckbbbkcbbbbfffb", "bcfcbbbbbbgggbbbbbbcfcb", "bbcbbbbbbbgggbbbbbbbbbb", "bbbbbbbbbbjjjbbbbbbbbbb", "bbbbbbbbbbgggbbbbbbbbbb", "bbbbbbbbbbgggbbbbbbbbbb", "bbbbbbbbbdllldbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb")
                    .aisle("daaadddiiiiiiiiidddaaad", "egbgebbbcgbbbgcbbbegbge", "egbgebbbcgbbbgcbbbegbge", "egbgebbbcgbbbgcbbbegbge", "daaadbbbcgbbbgcbbbdaaad", "fffffbbbckbbbkcbbbfffff", "bfffbbbbbcgbgcbbbbbfffb", "bcfcbbbbbcgbgcbbbbbcfcb", "bbfbbbbbbcjbjcbbbbbbfbb", "bbbbbbbbbcgbgcbbbbbbbbb", "bbbbbbbbbcgbgcbbbbbbbbb", "bbbbbbbbbklmlkbbbbbbbbb", "bbbbbbbbbbbnbbbbbbbbbbb")
                    .aisle("daaadiiihhhihhhiiidaaad", "egggebbbbgbbbgbbbbeggge", "egggebbbbgbbbgbbbbeggge", "egggebbbbgbbbgbbbbeggge", "dhahdbbbbgbbbgbbbbdhahd", "bfffbbbbckbbbkcbbbbfffb", "bcfcbbbbbbgggbbbbbbcfcb", "bbcbbbbbbbgggbbbbbbbcbb", "bbbbbbbbbbjjjbbbbbbbbbb", "bbbbbbbbbbgggbbbbbbbbbb", "bbbbbbbbbbgggbbbbbbbbbb", "bbbbbbbbbdllldbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb")
                    .aisle("cdddcccihhhihhhicccdddc", "ceeecbbbbjgggjbbbbceeec", "ceeecbbbbjgggjbbbbceeec", "ceeecbbbbjgggjbbbbceeec", "cdddcbbbbjgggjbbbbcdddc", "cbfbcbbbbckkkcbbbbcbfbc", "bbbbbbbbbbbcbbbbbbbbbbb", "bbbbbbbbbbbcbbbbbbbbbbb", "bbbbbbbbbbbcbbbbbbbbbbb", "bbbbbbbbbbbcbbbbbbbbbbb", "bbbbbbbbbbbcbbbbbbbbbbb", "bbbbbbbbbbdkdbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb")
                    .aisle("bbbbbbbcihhihhicbbbbbbb", "bbbbbbbbbbbcbbbbbbbbbbb", "bbbbbbbbbbbcbbbbbbbbbbb", "bbbbbbbbbbbcbbbbbbbbbbb", "bbbbbbbbbbbcbbbbbbbbbbb", "bbbbbbbbbbcccbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb")
                    .aisle("bbbbbbbbciiiiicbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb")
                    .aisle("bbbbbbbbbcidicbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb")
                    .aisle("bbbbbbbbbcidicbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb")
                    .aisle("bbbbbbbbbcdddcbbbbbbbbb", "bbbbbbbbbceeecbbbbbbbbb", "bbbbbbbbbceeecbbbbbbbbb", "bbbbbbbbbceeecbbbbbbbbb", "bbbbbbbbbcdddcbbbbbbbbb", "bbbbbbbbbcbfbcbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb")
                    .aisle("bbbbbbbbbdaaadbbbbbbbbb", "bbbbbbbbbegggebbbbbbbbb", "bbbbbbbbbegggebbbbbbbbb", "bbbbbbbbbegggebbbbbbbbb", "bbbbbbbbbdhahdbbbbbbbbb", "bbbbbbbbbbfffbbbbbbbbbb", "bbbbbbbbbbcfcbbbbbbbbbb", "bbbbbbbbbbbcbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb")
                    .aisle("bbbbbbbbbdaaadbbbbbbbbb", "bbbbbbbbbegbgebbbbbbbbb", "bbbbbbbbbegbgebbbbbbbbb", "bbbbbbbbbegbgebbbbbbbbb", "bbbbbbbbbdaaadbbbbbbbbb", "bbbbbbbbbfffffbbbbbbbbb", "bbbbbbbbbbfffbbbbbbbbbb", "bbbbbbbbbbcfcbbbbbbbbbb", "bbbbbbbbbbbfbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb")
                    .aisle("bbbbbbbbbdaaadbbbbbbbbb", "bbbbbbbbbegggebbbbbbbbb", "bbbbbbbbbegggebbbbbbbbb", "bbbbbbbbbegggebbbbbbbbb", "bbbbbbbbbdhahdbbbbbbbbb", "bbbbbbbbbbfffbbbbbbbbbb", "bbbbbbbbbbcfcbbbbbbbbbb", "bbbbbbbbbbbcbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb")
                    .aisle("bbbbbbbbbcdSdcbbbbbbbbb", "bbbbbbbbbceeecbbbbbbbbb", "bbbbbbbbbceeecbbbbbbbbb", "bbbbbbbbbceeecbbbbbbbbb", "bbbbbbbbbcdddcbbbbbbbbb", "bbbbbbbbbcbfbcbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbbbbbbbbb")
                    .where('S', Predicates.controller(Predicates.blocks(definition.getBlock())))
                    .where('a', Predicates.blocks(GreggyBlocks.BURGUNDY_RIBBED_CASING.get()))
                    .where('b', Predicates.any())
                    .where('c', Predicates.blocks(registryBlock("gtceu:hastelloy_c_276_frame")))
                    .where('d', Predicates.blocks(GreggyBlocks.UMBRAL_CASING.get())
                            .or(Predicates.autoAbilities(definition.getRecipeTypes())))
                    .where('e', Predicates.blocks(registryBlock("gtceu:laminated_glass")))
                    .where('f', Predicates.blocks(GreggyBlocks.HELIUM_FLUX_CASING.get()))
                    .where('g', Predicates.blocks(GreggyBlocks.CREPKIUM_COIL.get()))
                    .where('h', Predicates.blocks(registryBlock("gtceu:secure_maceration_casing")))
                    .where('i', Predicates.blocks(registryBlock("gtceu:high_temperature_smelting_casing")))
                    .where('j', Predicates.blocks(GreggyBlocks.PTFE_FIREBOX.get()))
                    .where('k', Predicates.blocks(GreggyBlocks.PTFE_ENGINE_INTAKE.get()))
                    .where('l', Predicates.blocks(registryBlock("gtceu:nonconducting_casing")))
                    .where('m', Predicates.blocks(registryBlock("avaritia:infinity")))
                    .where('n', Predicates.blocks(registryBlock("avaritia:extreme_anvil")))
                    .build())
            .model(createWorkableCasingMachineModel(
                    ResourceLocation.parse("gregecore:block/casings/solar/umbral_casing"),
                    ResourceLocation.parse("gtceu:block/multiblock/fusion_reactor"))
                    .andThen(b -> b.addDynamicRenderer(GregERenederRegistries::createArsFulgurisRender)))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.ars_fulguris1").withStyle(style -> style.withColor(0xFFD700)))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.ars_fulguris2").withStyle(ChatFormatting.AQUA))
            .tooltips(Component.translatable("info.gregecore.ars_fulguris3").withStyle(ChatFormatting.AQUA))
            .tooltips(Component.translatable("info.gregecore.ars_fulguris4").withStyle(ChatFormatting.GOLD))
            .tooltips(Component.translatable("info.gregecore.ars_fulguris5").withStyle(ChatFormatting.LIGHT_PURPLE))
            .tooltips(Component.translatable("info.gregecore.ars_fulguris6").withStyle(ChatFormatting.GREEN))
            .register();

    public static void init() {
    }
}
