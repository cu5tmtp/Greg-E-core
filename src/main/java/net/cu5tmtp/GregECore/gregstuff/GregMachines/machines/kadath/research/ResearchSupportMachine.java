package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.research;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeHandler;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.research.ResearchLinkPortPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.recipe.GregERecipeTypes;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.research.ResearchNetwork;
import net.cu5tmtp.GregECore.item.GreggyItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

import static net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore.REGISTRATE;

public class ResearchSupportMachine extends WorkableElectricMultiblockMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            ResearchSupportMachine.class, WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    public static final int FRITRIUM_PER_SECOND = 35;

    public enum Kind {
        SUPERCOMPUTER,
        LABORATORY
    }

    private final Kind kind;
    @Persisted
    @DescSynced
    private boolean online = false;
    private TickableSubscription coolantSubscription;

    public ResearchSupportMachine(IMachineBlockEntity holder, Kind kind) {
        super(holder);
        this.kind = kind;
    }

    @Override
    public @NotNull ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    public Kind getKind() {
        return kind;
    }

    public boolean isOnline() {
        return isFormed() && online;
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        if (coolantSubscription != null) {
            coolantSubscription.unsubscribe();
        }
        coolantSubscription = subscribeServerTick(this::coolantTick);
    }

    @Override
    public void onStructureInvalid() {
        if (coolantSubscription != null) {
            coolantSubscription.unsubscribe();
            coolantSubscription = null;
        }
        online = false;
        super.onStructureInvalid();
    }

    private void coolantTick() {
        if (getOffsetTimer() % 20 != 0) {
            return;
        }
        boolean drained = isFormed() && drainFritrium();
        if (drained != online) {
            online = drained;
        }
    }

    private boolean drainFritrium() {
        List<NotifiableFluidTank> tanks = new ArrayList<>();
        for (IRecipeHandler<?> handler : new LinkedHashSet<>(getCapabilitiesFlat(IO.IN, FluidRecipeCapability.CAP))) {
            if (handler instanceof NotifiableFluidTank tank) {
                tanks.add(tank);
            }
        }
        if (drain(tanks, IFluidHandler.FluidAction.SIMULATE) < FRITRIUM_PER_SECOND) {
            return false;
        }
        drain(tanks, IFluidHandler.FluidAction.EXECUTE);
        return true;
    }

    private static int drain(List<NotifiableFluidTank> tanks, IFluidHandler.FluidAction action) {
        int remaining = FRITRIUM_PER_SECOND;
        for (NotifiableFluidTank tank : tanks) {
            if (remaining <= 0) {
                break;
            }
            FluidStack request = GreggyItems.SUPERCOOLED_FRITRIUM.getFluid(remaining);
            remaining -= tank.drainInternal(request, action).getAmount();
        }
        return FRITRIUM_PER_SECOND - remaining;
    }

    @Override
    public void addDisplayText(@NotNull List<Component> textList) {
        if (!isFormed()) {
            textList.add(Component.translatable("gtceu.multiblock.invalid_structure").withStyle(ChatFormatting.RED));
            return;
        }
        textList.add(online
                ? Component.translatable("gregecore.research_support.online").withStyle(ChatFormatting.GREEN)
                : Component.translatable("gregecore.research_support.offline").withStyle(ChatFormatting.RED));
        textList.add(Component.translatable("gregecore.research_support.fritrium",
                String.valueOf(FRITRIUM_PER_SECOND)).withStyle(ChatFormatting.AQUA));
        ResearchNetwork.Result network = ResearchNetwork.scan(this);
        if (!network.hasPort()) {
            textList.add(Component.translatable("gregecore.research_network.no_port").withStyle(ChatFormatting.GRAY));
        } else if (network.bases() == 0) {
            textList.add(Component.translatable("gregecore.research_network.no_base").withStyle(ChatFormatting.GRAY));
        } else if (network.conflict()) {
            textList.add(Component.translatable("gregecore.research_network.conflict").withStyle(ChatFormatting.RED));
        } else {
            textList.add(Component.translatable("gregecore.research_network.linked").withStyle(ChatFormatting.GREEN));
        }
    }

    private static MachineDefinition register(String id, Kind kind, BlockEntry<? extends Block> casing,
                                              ResourceLocation casingTexture, ResourceLocation overlay, String tooltip) {
        return REGISTRATE.multiblock(id, holder -> new ResearchSupportMachine(holder, kind))
                .rotationState(RotationState.NON_Y_AXIS)
                .recipeType(GregERecipeTypes.DUMMYRECIPE)
                .appearanceBlock(casing)
                .pattern(definition -> FactoryBlockPattern.start()
                        .aisle("CCC", "CCC", "CCC")
                        .aisle("CCC", "C#C", "CCC")
                        .aisle("CCC", "CSC", "CCC")
                        .where('S', Predicates.controller(Predicates.blocks(definition.getBlock())))
                        .where('C', Predicates.blocks(casing.get())
                                .or(Predicates.abilities(PartAbility.IMPORT_FLUIDS))
                                .or(Predicates.abilities(ResearchLinkPortPartMachine.RESEARCH_LINK).setMaxGlobalLimited(1)))
                        .where('#', Predicates.any())
                        .build())
                .workableCasingModel(casingTexture, overlay)
                .tooltips(Component.translatable("info.gregecore.dashline"))
                .tooltips(Component.translatable("info.gregecore." + tooltip + "1").withStyle(style -> style.withColor(0xFFD700)))
                .tooltips(Component.translatable("info.gregecore.dashline"))
                .tooltips(Component.translatable("info.gregecore." + tooltip + "2").withStyle(ChatFormatting.AQUA))
                .tooltips(Component.translatable("info.gregecore.research_support_coolant",
                        String.valueOf(FRITRIUM_PER_SECOND)).withStyle(ChatFormatting.BLUE))
                .tooltips(Component.translatable("info.gregecore.research_support_network").withStyle(ChatFormatting.GRAY))
                .register();
    }

    public static final MachineDefinition RESEARCH_SUPERCOMPUTER = register("research_supercomputer",
            Kind.SUPERCOMPUTER, GTBlocks.ADVANCED_COMPUTER_CASING,
            ResourceLocation.parse("gtceu:block/casings/hpca/advanced_computer_casing/side"),
            ResourceLocation.parse("gtceu:block/multiblock/hpca"), "research_supercomputer");

    public static final MachineDefinition CONTAINMENT_LABORATORY = register("containment_laboratory",
            Kind.LABORATORY, GTBlocks.PLASTCRETE,
            ResourceLocation.parse("gtceu:block/casings/cleanroom/plascrete"),
            ResourceLocation.parse("gtceu:block/multiblock/data_bank"), "containment_laboratory");

    public static void init() {
    }
}
