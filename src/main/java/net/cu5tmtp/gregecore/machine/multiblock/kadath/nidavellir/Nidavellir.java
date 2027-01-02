package net.cu5tmtp.gregecore.machine.multiblock.kadath.nidavellir;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.gui.fancy.TabsWidget;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.feature.IInteractedMachine;
import com.gregtechceu.gtceu.api.machine.feature.IMachineLife;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.nidavellir.structure.NidavellirLayout;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.nidavellir.trial.InfinityArmor;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.nidavellir.trial.InfinityTrial;
import net.cu5tmtp.gregecore.registry.GreggyBlocks;
import net.cu5tmtp.gregecore.client.TrialHold;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.nidavellir.gui.TrialPage;
import net.cu5tmtp.gregecore.client.renderer.registry.GregERenederRegistries;
import net.cu5tmtp.gregecore.GregECore;
import net.cu5tmtp.gregecore.recipe.GregERecipeTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.createWorkableCasingMachineModel;
import static net.cu5tmtp.gregecore.GregECore.REGISTRATE;

public class Nidavellir extends WorkableElectricMultiblockMachine implements IInteractedMachine, IMachineLife {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            Nidavellir.class, WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    public static final int NO_PLAYER = -1;

    @Persisted
    private final CustomItemStackHandler armorSlots;
    @DescSynced
    private InfinityTrial.Stage trialStage = InfinityTrial.Stage.IDLE;
    @DescSynced
    private int trialPlayer = NO_PLAYER;
    @DescSynced
    private long forgedAt;
    private final InfinityTrial trial = new InfinityTrial(this);

    public Nidavellir(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
        this.armorSlots = new CustomItemStackHandler(InfinityArmor.SLOTS) {
            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }

            @Override
            public boolean isItemValid(int slot, @NotNull ItemStack stack) {
                return InfinityArmor.isPiece(slot, stack);
            }
        };
    }

    @Override
    public @NotNull ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    public CustomItemStackHandler getArmorSlots() {
        return armorSlots;
    }

    public void clearClientSlots() {
        if (isRemote()) {
            for (int slot = 0; slot < armorSlots.getSlots(); slot++) {
                armorSlots.setStackInSlot(slot, ItemStack.EMPTY);
            }
        }
    }

    public InfinityTrial getTrial() {
        return trial;
    }

    public InfinityTrial.Stage getTrialStage() {
        return trialStage;
    }

    public int getTrialPlayer() {
        return trialPlayer;
    }

    public long getForgedAt() {
        return forgedAt;
    }

    public void markForged(long time) {
        forgedAt = time;
    }

    public void setTrial(InfinityTrial.Stage stage, int player) {
        trialStage = stage;
        trialPlayer = player;
    }

    @Override
    public InteractionResult onUse(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand,
                                   BlockHitResult hit) {
        if (trialStage == InfinityTrial.Stage.IDLE || trialPlayer != player.getId()) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            trial.start(serverPlayer);
        } else if (world.isClientSide && !InfinityTrial.wearsArmor(player)) {
            TrialHold.start(pos);
        }
        return InteractionResult.sidedSuccess(world.isClientSide);
    }

    @Override
    public void attachSideTabs(TabsWidget sideTabs) {
        super.attachSideTabs(sideTabs);
        sideTabs.attachSubTab(new TrialPage(this));
    }

    @Override
    public void onStructureInvalid() {
        trial.stop();
        super.onStructureInvalid();
    }

    @Override
    public void onMachineRemoved() {
        trial.stop();
        clearInventory(armorSlots);
    }

    private static Block registryBlock(String id) {
        return ForgeRegistries.BLOCKS.getValue(ResourceLocation.parse(id));
    }

    public static final MachineDefinition NIDAVELLIR = REGISTRATE
            .multiblock("nidavellir", Nidavellir::new)
            .rotationState(RotationState.NON_Y_AXIS)
            .allowExtendedFacing(false)
            .recipeType(GregERecipeTypes.DUMMYRECIPE)
            .appearanceBlock(GreggyBlocks.MAGNETAR_CASING)
            .pattern(definition -> NidavellirLayout.start()
                    .where('S', Predicates.controller(Predicates.blocks(definition.getBlock())))
                    .where('a', Predicates.any())
                    .where('b', Predicates.blocks(NidavellirLayout.ringBlock('b')))
                    .where('c', Predicates.blocks(NidavellirLayout.ringBlock('c')))
                    .where('d', Predicates.blocks(NidavellirLayout.ringBlock('d')))
                    .where('e', Predicates.blocks(NidavellirLayout.ringBlock('e')))
                    .where('f', Predicates.blocks(NidavellirLayout.ringBlock('f')))
                    .where('g', Predicates.blocks(registryBlock("kubejs:machine_casing_tiled_dark_gray")))
                    .where('h', Predicates.blocks(GreggyBlocks.MAGNETAR_CASING.get())
                            .or(Predicates.autoAbilities(definition.getRecipeTypes())))
                    .build())
            .model(createWorkableCasingMachineModel(GregECore.id("block/casings/solar/magnetar_casing"),
                    GTCEu.id("block/multiblock/gcym/mega_blast_furnace"))
                    .andThen(b -> b.addDynamicRenderer(GregERenederRegistries::createNidavellirRender)))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.nidavellir1").withStyle(style -> style.withColor(0x9FD8FF)))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.nidavellir2").withStyle(ChatFormatting.GOLD))
            .register();

    public static void init() {
    }
}
