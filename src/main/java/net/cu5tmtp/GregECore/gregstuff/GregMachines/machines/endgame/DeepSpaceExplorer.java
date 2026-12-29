package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.endgame;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.ingredient.IntProviderIngredient;
import com.gregtechceu.gtceu.common.data.GCYMBlocks;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.endgame.DroneAccessHatchPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.threadParts.ThreadT3PartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.renderRegistries.GregERenederRegistries;
import net.cu5tmtp.GregECore.gregstuff.GregRecipeLogic.MultiThreadedRecipeLogic;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.recipe.GregEModifiers;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.recipe.GregERecipeTypes;
import net.cu5tmtp.GregECore.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static com.gregtechceu.gtceu.api.pattern.Predicates.blocks;
import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.createWorkableCasingMachineModel;
import static net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore.REGISTRATE;

public class DeepSpaceExplorer extends WorkableElectricMultiblockMachine{

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            DeepSpaceExplorer.class, WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    private static final int MAX_CARGO = 6;

    @DescSynced
    public final List<ItemStack> cargo = new ArrayList<>();

    private ResourceLocation cargoRecipe;

    public DeepSpaceExplorer(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public @NotNull ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    private final List<IItemHandler> cachedDroneHandler = new ArrayList<>();

    private int neededDrone;

    public int droneIn;

    private boolean canBeThreaded = false;

    private TickableSubscription checkingSubscription;

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        this.cachedDroneHandler.clear();

        for (IMultiPart part : getParts()) {

            if (part instanceof ThreadT3PartMachine) {
                canBeThreaded = true;
                if (getRecipeLogic() instanceof MultiThreadedRecipeLogic logic) {
                    logic.setMultiThreaded(canBeThreaded);
                }
            }

            if (!(part instanceof DroneAccessHatchPartMachine)) {
                continue;
            }

            var handlerLists = part.getRecipeHandlers();
            for (var handlerList : handlerLists) {
                handlerList.getCapability(ItemRecipeCapability.CAP).stream()
                        .filter(IItemHandler.class::isInstance)
                        .map(IItemHandler.class::cast)
                        .forEach(this.cachedDroneHandler::add);
            }
        }

        if (checkingSubscription != null) {
            checkingSubscription.unsubscribe();
            checkingSubscription = null;
        }
        checkingSubscription = this.subscribeServerTick(this::checkWhichDroneIsIn);
    }

    @Override
    protected RecipeLogic createRecipeLogic(Object... args) {
        return new MultiThreadedRecipeLogic(this, 8);
    }

    @Override
    public boolean beforeWorking(@Nullable GTRecipe recipe) {

        assert recipe != null;
        neededDrone = recipe.data.getInt("drone");
        if (neededDrone > droneIn){
            return false;
        }
        return super.beforeWorking(recipe);
    }

    private void updateCargo() {
        GTRecipe recipe = getRecipeLogic().getLastRecipe();
        if (getRecipeLogic() instanceof MultiThreadedRecipeLogic logic && logic.isMultiThreaded()) {
            recipe = logic.getActiveThreads().isEmpty() ? null : logic.getActiveThreads().get(0).recipe;
        }
        if (recipe == null || recipe.id.equals(cargoRecipe)) {
            return;
        }
        cargoRecipe = recipe.id;
        cargo.clear();
        for (Content content : recipe.getOutputContents(ItemRecipeCapability.CAP)) {
            Ingredient ingredient = ItemRecipeCapability.CAP.of(content.getContent());
            if (ingredient instanceof IntProviderIngredient ranged) {
                ingredient = ranged.getInner();
            }
            ItemStack[] stacks = ingredient.getItems();
            if (stacks.length > 0 && cargo.size() < MAX_CARGO) {
                cargo.add(stacks[0].copyWithCount(1));
            }
        }
    }

    @Override
    public boolean onWorking() {
        if (neededDrone > droneIn){
            return false;
        }
        updateCargo();
        return super.onWorking();
    }

    @Override
    public void onStructureInvalid() {
        canBeThreaded = false;

        if (checkingSubscription != null) {
            checkingSubscription.unsubscribe();
            checkingSubscription = null;
        }
        super.onStructureInvalid();
        droneIn = 0;
    }

    private void checkWhichDroneIsIn() {

        if (getOffsetTimer() % 20 == 0){
            return;
        }

        for (IItemHandler handler : this.cachedDroneHandler) {
            for (int i = 0; i < handler.getSlots(); i++) {
                ItemStack stack = handler.getStackInSlot(i);
                Item item = stack.getItem();

                if (item == ModItems.SPACESHIP1.get()) droneIn = 1;
                else if(item == ModItems.SPACESHIP2.get()) droneIn = 2;
                else if(item == ModItems.SPACESHIP3.get()) droneIn = 3;
                else droneIn = 0;

            }
        }
    }

    public static MachineDefinition DEEPSPACEEXPLORER = REGISTRATE
            .multiblock("deep_space_explorer", DeepSpaceExplorer::new)
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType(GregERecipeTypes.DEEP_SPACE_EXPLORE)
            .recipeModifiers(GregEModifiers::deepSpaceExplorerRocketBoost)
            .appearanceBlock(GCYMBlocks.CASING_ATOMIC)
            .pattern(definition -> {
                return FactoryBlockPattern.start()
                        .aisle("bbbbbbbcccb", "bbbbbbbcdcb", "bbbbbbbcdcb", "bbbbbbbcdcb", "bbbbbbbcdcb", "bbbbbbbcdcb", "bbbbbbbcdcb", "bbbbbbbcccb", "bbbbbbbeeeb")
                        .aisle("aaaaabceeec", "ahhhabcbbbc", "ahhhabcbbbc", "ahhhabcbbbc", "aaaaabcbbbc", "bbbbbbcbbbc", "bbbbbbcbbbc", "bbbbbbcbbbc", "bbbbbbebbbe")
                        .aisle("aaaaabceeec", "aggggggbbbd", "agggabcbbbd", "aggggggbbbd", "aaaaabcbbbd", "bbbbbbcbbbd", "bbbbbbcbbbd", "bbbbbbcbbbc", "bbbbbbebbbe")
                        .aisle("aaaaabceeec", "affgabcbbbc", "affgabcbbbc", "agggabcbbbc", "aaaaabcbbbc", "bbbbbbcbbbc", "bbbbbbcbbbc", "bbbbbbcbbbc", "bbbbbbebbbe")
                        .aisle("bbbbbbbcicb", "bbbbbbbcdcb", "bbbbbbbcdcb", "bbbbbbbcdcb", "bbbbbbbcdcb", "bbbbbbbcdcb", "bbbbbbbcdcb", "bbbbbbbcccb", "bbbbbbbeeeb")
                        .where("e", Predicates.blocks(ForgeRegistries.BLOCKS.getValue(ResourceLocation.parse("gtceu:vibration_safe_casing"))))
                        .where("b", Predicates.any())
                        .where("c", Predicates.blocks(ForgeRegistries.BLOCKS.getValue(ResourceLocation.parse("gtceu:atomic_casing")))
                                .or(Predicates.abilities(PartAbility.IMPORT_ITEMS).setMaxGlobalLimited(1).setPreviewCount(1))
                                .or(Predicates.abilities(PartAbility.EXPORT_ITEMS).setMaxGlobalLimited(1).setPreviewCount(1))
                                .or(Predicates.abilities(PartAbility.IMPORT_FLUIDS).setMaxGlobalLimited(1).setPreviewCount(1))
                                .or(Predicates.abilities(PartAbility.EXPORT_FLUIDS).setMaxGlobalLimited(1).setPreviewCount(1))
                                .or(Predicates.abilities(DroneAccessHatchPartMachine.getPartAbility()).setMaxGlobalLimited(1).setPreviewCount(1))
                                .or(Predicates.abilities(ThreadT3PartMachine.getPartAbility()).setMaxGlobalLimited(1).setPreviewCount(1)))
                        .where("d", Predicates.blocks(ForgeRegistries.BLOCKS.getValue(ResourceLocation.parse("gtceu:laminated_glass"))))
                        .where("a", Predicates.blocks(ForgeRegistries.BLOCKS.getValue(ResourceLocation.parse("gtceu:computer_casing"))))
                        .where("f", Predicates.blocks(ForgeRegistries.BLOCKS.getValue(ResourceLocation.parse("gtceu:monitor"))))
                        .where("g", Predicates.blocks(ForgeRegistries.BLOCKS.getValue(ResourceLocation.parse("gtceu:advanced_computer_casing"))))
                        .where("h", Predicates.blocks(ForgeRegistries.BLOCKS.getValue(ResourceLocation.parse("gtceu:computer_heat_vent"))))
                        .where('i', Predicates.controller(blocks(definition.getBlock())))
                        .build();
            })
            .model(createWorkableCasingMachineModel(
                    GTCEu.id("block/casings/gcym/atomic_casing"),
                    GTCEu.id("block/multiblock/fusion_reactor"))
                    .andThen(b -> b.addDynamicRenderer(GregERenederRegistries::createDeepSpaceRender)))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.deepspaceexplorer1").withStyle(style -> style.withColor(0xFFD700)))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.deepspaceexplorer2").withStyle(style -> style.withColor(0x90EE90)))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.deepspaceexplorer3").withStyle(style -> style.withColor(0x90EE90)))
            .tooltips(Component.translatable("info.gregecore.deepspaceexplorer4").withStyle(ChatFormatting.LIGHT_PURPLE))
            .tooltips(Component.translatable("info.gregecore.deepspaceexplorer5").withStyle(ChatFormatting.LIGHT_PURPLE))
            .tooltips(Component.translatable("info.gregecore.deepspaceexplorer6").withStyle(ChatFormatting.LIGHT_PURPLE))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.deepspaceexplorer7").withStyle(style -> style.withColor(0x90EE90)))
            .tooltips(Component.translatable("info.gregecore.deepspaceexplorer8").withStyle(style -> style.withColor(0x90EE90)))
            .tooltips(Component.translatable("info.gregecore.threading3"))
            .register();

    @Override
    public void addDisplayText(@NotNull List<Component> textList) {
        super.addDisplayText(textList);

        switch (droneIn){
            case 1 -> textList.add(Component.translatable("info.gregecore.deepspaceexplorer9").withStyle(ChatFormatting.GOLD));
            case 2 -> textList.add(Component.translatable("info.gregecore.deepspaceexplorer10").withStyle(ChatFormatting.GOLD));
            case 3 -> textList.add(Component.translatable("info.gregecore.deepspaceexplorer11").withStyle(ChatFormatting.GOLD));
            default -> textList.add(Component.translatable("info.gregecore.deepspaceexplorer12").withStyle(ChatFormatting.RED));
        }
    }

    public int getDroneIn() {
        return droneIn;
    }

    public static void init() {
    }
}
