package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.research;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.cu5tmtp.GregECore.block.GreggyBlocks;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.renderRegistries.GregERenederRegistries;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.research.CalibrationBusPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.recipe.GregERecipeTypes;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.research.ResearchMaterials;
import net.cu5tmtp.GregECore.item.CalibrationCardItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.createWorkableCasingMachineModel;
import static net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore.REGISTRATE;

public class UmbralConstructor extends WorkableElectricMultiblockMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            UmbralConstructor.class, WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    public static final ResourceLocation DEFAULT_SLAG = ResourceLocation.parse("gregecore:solar_slag");

    @Persisted
    private boolean doomed = false;
    @Persisted
    private int failTick = -1;

    @Persisted
    @DescSynced
    private ItemStack displayItem = ItemStack.EMPTY;
    @DescSynced
    private long finishedAt = -1000L;
    @DescSynced
    private long failedAt = -1000L;
    @DescSynced
    private float failedProgress = 0.0F;

    @Nullable
    private ResourceLocation missingMaterial;

    public UmbralConstructor(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public @NotNull ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    public ItemStack getDisplayItem() {
        return displayItem;
    }

    public long getFinishedAt() {
        return finishedAt;
    }

    public long getFailedAt() {
        return failedAt;
    }

    public float getFailedProgress() {
        return failedProgress;
    }

    private List<ItemStack> findCards(ResourceLocation material) {
        List<ItemStack> found = new ArrayList<>();
        for (IMultiPart part : getParts()) {
            if (part instanceof CalibrationBusPartMachine bus) {
                found.addAll(bus.getCardsFor(material));
            }
        }
        return found;
    }

    @Override
    public boolean beforeWorking(@Nullable GTRecipe recipe) {
        doomed = false;
        failTick = -1;
        missingMaterial = null;
        ResourceLocation material = ResearchMaterials.getRecipeMaterial(recipe);
        if (recipe != null && material != null) {
            if (!(getLevel() instanceof ServerLevel level)) return false;
            List<ItemStack> cards = findCards(material);
            if (cards.isEmpty()) {
                missingMaterial = material;
                return false;
            }
            int[] values = ResearchMaterials.getValues(level, material);
            boolean correct = false;
            for (ItemStack card : cards) {
                if (CalibrationCardItem.matches(card, material, values)) {
                    correct = true;
                    break;
                }
            }
            if (!correct) {
                int duration = Math.max(1, recipe.duration);
                int earliest = Math.max(1, (int) (duration * 0.3));
                int latest = Math.max(earliest, (int) (duration * 0.7));
                doomed = true;
                failTick = earliest + level.getRandom().nextInt(latest - earliest + 1);
            }
        }
        displayItem = findDisplayItem(recipe);
        return super.beforeWorking(recipe);
    }

    private static ItemStack findDisplayItem(@Nullable GTRecipe recipe) {
        if (recipe == null) return ItemStack.EMPTY;
        for (Content content : recipe.getOutputContents(ItemRecipeCapability.CAP)) {
            ItemStack[] items = ItemRecipeCapability.CAP.of(content.getContent()).getItems();
            if (items.length > 0 && !items[0].isEmpty()) {
                return items[0].copyWithCount(1);
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void afterWorking() {
        super.afterWorking();
        if (getLevel() != null && getRecipeLogic().getDuration() > 0 &&
                getRecipeLogic().getProgress() >= getRecipeLogic().getDuration()) {
            finishedAt = getLevel().getGameTime();
        }
    }

    @Override
    public boolean onWorking() {
        if (doomed && getRecipeLogic().getProgress() >= failTick) {
            GTRecipe recipe = getRecipeLogic().getLastRecipe();
            doomed = false;
            failTick = -1;
            failedProgress = (float) getRecipeLogic().getProgressPercent();
            failedAt = getLevel().getGameTime();
            outputSlag(recipe);
            getRecipeLogic().resetRecipeLogic();
            return false;
        }
        return super.onWorking();
    }

    private void outputSlag(@Nullable GTRecipe recipe) {
        ResourceLocation slagId = DEFAULT_SLAG;
        if (recipe != null && recipe.data != null && recipe.data.contains(ResearchMaterials.FAIL_OUTPUT_KEY)) {
            ResourceLocation custom = ResourceLocation.tryParse(recipe.data.getString(ResearchMaterials.FAIL_OUTPUT_KEY));
            if (custom != null) slagId = custom;
        }
        Item item = ForgeRegistries.ITEMS.getValue(slagId);
        if (item == null || item == Items.AIR) return;
        GTRecipe slagRecipe = GTRecipeBuilder.ofRaw().outputItems(new ItemStack(item)).buildRawRecipe();
        Map<RecipeCapability<?>, Object2IntMap<?>> chanceCaches = new HashMap<>();
        RecipeHelper.handleRecipeIO(this, slagRecipe, IO.OUT, chanceCaches);
    }

    @Override
    public void addDisplayText(@NotNull List<Component> textList) {
        super.addDisplayText(textList);
        if (isFormed() && missingMaterial != null && !getRecipeLogic().isWorking()) {
            Item item = ForgeRegistries.ITEMS.getValue(missingMaterial);
            Component name = item == null || item == Items.AIR ? Component.literal(missingMaterial.toString()) :
                    new ItemStack(item).getHoverName();
            textList.add(Component.translatable("gregecore.solaris.missing_card", name).withStyle(ChatFormatting.RED));
        }
    }

    public static final MachineDefinition UMBRAL_CONSTRUCTOR = REGISTRATE
            .multiblock("solaris_reficere", UmbralConstructor::new)
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType(GregERecipeTypes.SOLARIS_REFICERE)
            .recipeModifiers(GTRecipeModifiers.OC_NON_PERFECT)
            .appearanceBlock(GTBlocks.FUSION_CASING_MK3)
            .pattern(definition -> FactoryBlockPattern.start()
                    .aisle("abbbabbba", "accccccca", "accccccca", "accccccca", "accccccca", "accccccca", "accccccca")
                    .aisle("baddaddab", "cacccccac", "cacccccac", "cacccccac", "ccccccccc", "ccccccccc", "ccccccccc")
                    .aisle("bdaadaadb", "ccacccacc", "ccccccccc", "ccccccccc", "ccccccccc", "ccccccccc", "ccccccccc")
                    .aisle("bdadddadb", "ccccccccc", "ccccccccc", "ccccccccc", "ccccccccc", "ccccccccc", "ccccccccc")
                    .aisle("aaddaddaa", "ccccccccc", "ccccccccc", "ccccccccc", "ccccccccc", "ccccccccc", "ccccccccc")
                    .aisle("bdadddadb", "ccccccccc", "ccccccccc", "ccccccccc", "ccccccccc", "ccccccccc", "ccccccccc")
                    .aisle("bdaadaadb", "ccacccacc", "ccccccccc", "ccccccccc", "ccccccccc", "ccccccccc", "ccccccccc")
                    .aisle("baddaddab", "cacccccac", "cacccccac", "cacccccac", "ccccccccc", "ccccccccc", "ccccccccc")
                    .aisle("abbbSbbba", "accccccca", "accccccca", "accccccca", "accccccca", "accccccca", "accccccca")
                    .where('a', Predicates.blocks(GTBlocks.FUSION_CASING_MK3.get())
                            .or(Predicates.autoAbilities(definition.getRecipeTypes()))
                            .or(Predicates.abilities(CalibrationBusPartMachine.getPartAbility())
                                    .setMaxGlobalLimited(1).setPreviewCount(1)))
                    .where('b', Predicates.blocks(GreggyBlocks.UMBRAL_CASING.get()))
                    .where('c', Predicates.air())
                    .where('d', Predicates.blocks(GreggyBlocks.OBSIDIAN_PLATED_CASING.get()))
                    .where('S', Predicates.controller(Predicates.blocks(definition.getBlock())))
                    .build())
            .model(createWorkableCasingMachineModel(GTCEu.id("block/casings/fusion/fusion_casing_mk3"),
                    GTCEu.id("block/multiblock/fusion_reactor"))
                    .andThen(b -> b.addDynamicRenderer(GregERenederRegistries::createUmbralConstructorRender)))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.solaris_reficere1").withStyle(style -> style.withColor(0xFFD700)))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.solaris_reficere2").withStyle(ChatFormatting.AQUA))
            .tooltips(Component.translatable("info.gregecore.solaris_reficere3").withStyle(ChatFormatting.RED))
            .register();

    public static void init() {
    }
}
