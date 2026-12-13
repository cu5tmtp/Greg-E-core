package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris;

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
import net.cu5tmtp.GregECore.block.GreggyBlocks;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.gui.MasteryQuestPage;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.gui.MasteryTreePage;
import net.cu5tmtp.GregECore.gregstuff.GregRecipeLogic.MultiThreadedRecipeLogic;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.recipe.GregEModifiers;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.recipe.GregERecipeTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.NotNull;

import java.util.List;

import static net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore.REGISTRATE;

public class ArsFulguris extends WorkableElectricMultiblockMachine {

    public static final String DATA_KEY = "ArsFulguris";

    private final MasteryState mastery = new MasteryState();
    private TickableSubscription masterySubscription;

    public ArsFulguris(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    public MasteryState getMastery() {
        return mastery;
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
        }
        mastery.add(MasteryQuest.Type.CONSUME_EU, consumedEnergy(recipe), param -> true);
        mastery.record(MasteryQuest.Type.PARALLEL, recipe.parallels);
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

    public static final MachineDefinition ARS_FULGURIS = REGISTRATE
            .multiblock("ars_fulguris", ArsFulguris::new)
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeTypes(GTRecipeTypes.BLAST_RECIPES, GregERecipeTypes.PLASMA_FORGING)
            .recipeModifiers(GregEModifiers::arsFulgurisMastery, GregEModifiers::arsFulgurisOverclock)
            .appearanceBlock(GreggyBlocks.PLASMA_PROOF_CASING)
            .pattern(definition -> FactoryBlockPattern.start()
                    .aisle("CCC", "CCC", "CCC")
                    .aisle("CCC", "C#C", "CCC")
                    .aisle("CCC", "CSC", "CCC")
                    .where('S', Predicates.controller(Predicates.blocks(definition.getBlock())))
                    .where('C', Predicates.blocks(GreggyBlocks.PLASMA_PROOF_CASING.get())
                            .or(Predicates.autoAbilities(definition.getRecipeTypes())))
                    .where('#', Predicates.any())
                    .build())
            .workableCasingModel(ResourceLocation.parse("gregecore:block/casings/solar/plasma_proof_casing"),
                    ResourceLocation.parse("gtceu:block/multiblock/fusion_reactor"))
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
