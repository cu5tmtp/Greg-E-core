package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.research;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeHandler;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableFluidTank;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.research.ResearchNetwork;
import net.cu5tmtp.GregECore.item.GreggyItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

public abstract class ResearchSupportMachine extends WorkableElectricMultiblockMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            ResearchSupportMachine.class, WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    public static final int FRITRIUM_PER_SECOND = 35;

    @Persisted
    @DescSynced
    private boolean online = false;
    private TickableSubscription coolantSubscription;

    protected ResearchSupportMachine(IMachineBlockEntity holder) {
        super(holder);
    }

    @Override
    public @NotNull ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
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
}
