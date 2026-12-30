package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.nidavellir;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.gui.fancy.TabsWidget;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.feature.IInteractedMachine;
import com.gregtechceu.gtceu.api.machine.feature.IMachineLife;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.common.data.GCYMBlocks;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import net.cu5tmtp.GregECore.block.GreggyBlocks;
import net.cu5tmtp.GregECore.client.TrialHold;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.nidavellir.gui.TrialPage;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.recipe.GregERecipeTypes;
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
import static net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore.REGISTRATE;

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

    void setTrial(InfinityTrial.Stage stage, int player) {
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
            .pattern(definition -> FactoryBlockPattern.start()
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaabbbbbbbbbbbaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaacdceeeeecdcaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaabbbbbbbbbbbaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaabbbbaaaaaaaaaaabbbbaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaceecaaaaaaaaaaaceecaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaabbbbaaaaaaaaaaabbbbaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaabbbaaaaaaaaaaaaaaaaaaabbbaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaacdcaaaaaaaaaaaaaaaaaaacdcaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaabbbaaaaaaaaaaaaaaaaaaabbbaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaabbaaaaaaaaaaaaaaaaaaaaaaaaabbaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaccaaaaaaaaaaaaaaaaaaaaaaaaaccaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaabbaaaaaaaaaaaaaaaaaaaaaaaaabbaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaabbaaaaaaaaabbbbbbbbbbbaaaaaaaaabbaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaccaaaaaaaaacdceeeeecdcaaaaaaaaaccaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaabbaaaaaaaaabbbbbbbbbbbaaaaaaaaabbaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaabaaaaaaaabbbaaaaaaaaaaabbbaaaaaaaabaaaaaaaaaaaaaa", "aaaaaaaaaaaaaadaaaaaaaacecaaaaaaaaaaacecaaaaaaaadaaaaaaaaaaaaaa", "aaaaaaaaaaaaaabaaaaaaaabbbaaaaaaaaaaabbbaaaaaaaabaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaabbaaaaaabbbaaaaaaaaaaaaaaaaabbbaaaaaabbaaaaaaaaaaaa", "aaaaaaaaaaaaccaaaaaacdcaaaaaaaaaaaaaaaaacdcaaaaaaccaaaaaaaaaaaa", "aaaaaaaaaaaabbaaaaaabbbaaaaaaaaaaaaaaaaabbbaaaaaabbaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaabaaaaaabbaaaaaaaaaaaaaaaaaaaaaaabbaaaaaabaaaaaaaaaaa", "aaaaaaaaaaacaaaaaaccaaaaaaaaaaaaaaaaaaaaaaaccaaaaaacaaaaaaaaaaa", "aaaaaaaaaaabaaaaaabbaaaaaaaaaaaaaaaaaaaaaaabbaaaaaabaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaabaaaaabbaaaaaaaaabbbbbbbbbaaaaaaaaabbaaaaabaaaaaaaaaa", "aaaaaaaaaacaaaaaccaaaaaaaaacdceeecdcaaaaaaaaaccaaaaacaaaaaaaaaa", "aaaaaaaaaabaaaaabbaaaaaaaaabbbbbbbbbaaaaaaaaabbaaaaabaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaabaaaaabaaaaaaabbbbaaaaaaaaabbbbaaaaaaabaaaaabaaaaaaaaa", "aaaaaaaaadaaaaacaaaaaaaceecaaaaaaaaaceecaaaaaaacaaaaadaaaaaaaaa", "aaaaaaaaabaaaaabaaaaaaabbbbaaaaaaaaabbbbaaaaaaabaaaaabaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaabaaaaabaaaaaabbaaaaaaaaaaaaaaaaabbaaaaaabaaaaabaaaaaaaa", "aaaaaaaacaaaaacaaaaaaccaaaaaaaaaaaaaaaaaccaaaaaacaaaaacaaaaaaaa", "aaaaaaaabaaaaabaaaaaabbaaaaaaaaaaaaaaaaabbaaaaaabaaaaabaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaabaaaaabaaaaabbaaaaaaaaaaaaaaaaaaaaabbaaaaabaaaaabaaaaaaa", "aaaaaaacaaaaacaaaaaccaaaaaaaaaaaaaaaaaaaaaccaaaaacaaaaacaaaaaaa", "aaaaaaabaaaaabaaaaabbaaaaaaaaaaaaaaaaaaaaabbaaaaabaaaaabaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaabaaaaabaaaaabaaaaaaaaaaaaaaaaaaaaaaaaabaaaaabaaaaabaaaaaa", "aaaaaacaaaaadaaaaadaaaaaaaaaaaaaaaaaaaaaaaaadaaaaadaaaaacaaaaaa", "aaaaaabaaaaabaaaaabaaaaaaaaaaaaaaaaaaaaaaaaabaaaaabaaaaabaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaabaaaabaaaabbaaaaaaaaaaaaaaaaaaaaaaaaaaabbaaaabaaaabaaaaaa", "aaaaaacaaaacaaaaccaaaaaaaaaaaaaaaaaaaaaaaaaaaccaaaacaaaacaaaaaa", "aaaaaabaaaabaaaabbaaaaaaaaaaaaaaaaaaaaaaaaaaabbaaaabaaaabaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaabaaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaaabaaaaa", "aaaaadaaaacaaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaacaaaadaaaaa", "aaaaabaaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaaabaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaabaaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaaabaaaa", "aaaacaaaacaaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaacaaaacaaaa", "aaaabaaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaaabaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaabaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaabaaaa", "aaaacaaacaaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaacaaacaaaa", "aaaabaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaabaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaabaaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaaabaaa", "aaacaaaacaaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaacaaaacaaa", "aaabaaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaaabaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaabaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaabaaa", "aaacaaacaaaadaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaadaaaacaaacaaa", "aaabaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaabaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aabaaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaabaa", "aacaaaacaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaacaaaacaa", "aabaaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaabaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aabaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaabaa", "aadaaacaaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaacaaadaa", "aabaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaabaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aabaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaabaa", "aacaaadaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaadaaacaa", "aabaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaabaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "abaaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaaba", "acaaaacaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaacaaaaca", "abaaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaaba", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "abaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaba", "aeaaacaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaacaaaea", "abaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaba", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "abaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaba", "aeaaaeaaaeaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaeaaaeaaaea", "abaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaba", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "abaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaba", "acaaacaaaeaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaeaaacaaaca", "abaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaba", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "baaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaab", "caaacaaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaacaaac", "baaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaab", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "daaadaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaadaaad", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "caaacaaadaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaadaaacaaac", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "eaaaeaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaeaaae", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "eaaaeaaaeaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaeaaaeaaae", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "eaaaeaaaeaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaeaaaeaaae", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "eaaaeaaaeaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaeaaaeaaae", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "eaaaeaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaeaaae", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "caaacaaadaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaadaaacaaac", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "daaadaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaadaaad", "baaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaab", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "baaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaab", "caaacaaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaacaaac", "baaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaab", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "abaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaba", "acaaacaaaeaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaeaaacaaaca", "abaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaba", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "abaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaba", "aeaaaeaaaeaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaeaaaeaaaea", "abaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaba", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "abaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaba", "aeaaacaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaacaaaea", "abaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaba", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "abaaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaaba", "acaaaacaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaacaaaaca", "abaaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaaba", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aabaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaabaa", "aacaaadaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaadaaacaa", "aabaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaabaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aabaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaabaa", "aadaaacaaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaacaaadaa", "aabaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaabaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aabaaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaabaa", "aacaaaacaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaacaaaacaa", "aabaaaabaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaabaaaabaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaabaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaabaaa", "aaacaaacaaaadaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaadaaaacaaacaaa", "aaabaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaabaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaabaaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaaabaaa", "aaacaaaacaaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaacaaaacaaa", "aaabaaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaaabaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaabaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaabaaaa", "aaaacaaacaaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaacaaacaaaa", "aaaabaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaabaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaabaaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaaabaaaa", "aaaacaaaacaaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaacaaaacaaaa", "aaaabaaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaaabaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaabaaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaaabaaaaa", "aaaaadaaaacaaaacaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaacaaaacaaaadaaaaa", "aaaaabaaaabaaaabaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaabaaaabaaaabaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaabaaaabaaaabbaaaaaaaaaaaaaaaaaaaaaaaaaaabbaaaabaaaabaaaaaa", "aaaaaacaaaacaaaaccaaaaaaaaaaaaaaaaaaaaaaaaaaaccaaaacaaaacaaaaaa", "aaaaaabaaaabaaaabbaaaaaaaaaaaaaaaaaaaaaaaaaaabbaaaabaaaabaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaabaaaaabaaaaabaaaaaaaaaaaaaaaaaaaaaaaaabaaaaabaaaaabaaaaaa", "aaaaaacaaaaadaaaaadaaaaaaaaaaaaaaaaaaaaaaaaadaaaaadaaaaacaaaaaa", "aaaaaabaaaaabaaaaabaaaaaaaaaaaaaaaaaaaaaaaaabaaaaabaaaaabaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaabaaaaabaaaaabbaaaaaaaaaaaaaaaaaaaaabbaaaaabaaaaabaaaaaaa", "aaaaaaacaaaaacaaaaaccaaaaaaaaaaaaaaaaaaaaaccaaaaacaaaaacaaaaaaa", "aaaaaaabaaaaabaaaaabbaaaaaaaaaaaaaaaaaaaaabbaaaaabaaaaabaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaabaaaaabaaaaaabbaaaaaaaaaaaaaaaaabbaaaaaabaaaaabaaaaaaaa", "aaaaaaaacaaaaacaaaaaaccaaaaaaaaaaaaaaaaaccaaaaaacaaaaacaaaaaaaa", "aaaaaaaabaaaaabaaaaaabbaaaaaaaaaaaaaaaaabbaaaaaabaaaaabaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaabaaaaabaaaaaaabbbbaaaaaaaaabbbbaaaaaaabaaaaabaaaaaaaaa", "aaaaaaaaadaaaaacaaaaaaaceecaaaaaaaaaceecaaaaaaacaaaaadaaaaaaaaa", "aaaaaaaaabaaaaabaaaaaaabbbbaaaaaaaaabbbbaaaaaaabaaaaabaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaafffaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaabaaaaabbaaaaaaaaabbfaaafbbaaaaaaaaabbaaaaabaaaaaaaaaa", "aaaaaaaaaacaaaaaccaaaaaaaaacdfaaafdcaaaaaaaaaccaaaaacaaaaaaaaaa", "aaaaaaaaaabaaaaabbaaaaaaaaabbfaaafbbaaaaaaaaabbaaaaabaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaafffaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaabaaaaaabbaaaaaaaaaaaaaaaaaaaaaaabbaaaaaabaaaaaaaaaaa", "aaaaaaaaaaacaaaaaaccaaaaaaaaaaaaaaaaaaaaaaaccaaaaaacaaaaaaaaaaa", "aaaaaaaaaaabaaaaaabbaaaaaaaaaaaaaaaaaaaaaaabbaaaaaabaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaabbaaaaaabbbaaaaaaaaaaaaaaaaabbbaaaaaabbaaaaaaaaaaaa", "aaaaaaaaaaaaccaaaaaacdcaaaaaaaaaaaaaaaaacdcaaaaaaccaaaaaaaaaaaa", "aaaaaaaaaaaabbaaaaaabbbaaaaaaaaaaaaaaaaabbbaaaaaabbaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaabaaaaaaaabbbaaaaaaaaaaabbbaaaaaaaabaaaaaaaaaaaaaa", "aaaaaaaaaaaaaadaaaaaaaacecaaaaaaaaaaacecaaaaaaaadaaaaaaaaaaaaaa", "aaaaaaaaaaaaaabaaaaaaaabbbaaaaaaaaaaabbbaaaaaaaabaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaafffaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaabbaaaaaaaaabbbfaaafbbbaaaaaaaaabbaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaccaaaaaaaaacdcfaaafcdcaaaaaaaaaccaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaabbaaaaaaaaabbbfaaafbbbaaaaaaaaabbaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaafffaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaabbaaaaaaaaaaaaaaaaaaaaaaaaabbaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaccaaaaaaaaaaaaaaaaaaaaaaaaaccaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaabbaaaaaaaaaaaaaaaaaaaaaaaaabbaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaabbbaaaaaaaaaaaaaaaaaaabbbaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaacdcaaaaaaaaaaaaaaaaaaacdcaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaabbbaaaaaaaaaaaaaaaaaaabbbaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaabbbbaaaaaaaaaaabbbbaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaceecaaaaaaaaaaaceecaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaabbbbaaaaaaaaaaabbbbaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaafffaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaabbbfaaafbbbaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaacdcfaaafcdcaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaabbbfaaafbbbaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaafffaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaagggaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaghhhgaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaghhhgaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaghhhgaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaafaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaSaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .aisle("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaagggaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                    .where('S', Predicates.controller(Predicates.blocks(definition.getBlock())))
                    .where('a', Predicates.any())
                    .where('b', Predicates.blocks(GCYMBlocks.CASING_STRESS_PROOF.get()))
                    .where('c', Predicates.blocks(GreggyBlocks.ECLIPSE_CASING.get()))
                    .where('d', Predicates.blocks(GreggyBlocks.CREPKIUM_COIL.get()))
                    .where('e', Predicates.blocks(GTBlocks.CASING_LAMINATED_GLASS.get()))
                    .where('f', Predicates.blocks(GreggyBlocks.MAGNETAR_CASING.get()))
                    .where('g', Predicates.blocks(registryBlock("kubejs:machine_casing_tiled_dark_gray")))
                    .where('h', Predicates.blocks(GreggyBlocks.MAGNETAR_CASING.get())
                            .or(Predicates.autoAbilities(definition.getRecipeTypes())))
                    .build())
            .model(createWorkableCasingMachineModel(GregECore.id("block/casings/solar/magnetar_casing"),
                    GTCEu.id("block/multiblock/gcym/mega_blast_furnace")))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.nidavellir1").withStyle(style -> style.withColor(0x9FD8FF)))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.nidavellir2").withStyle(ChatFormatting.GOLD))
            .register();

    public static void init() {
    }
}
