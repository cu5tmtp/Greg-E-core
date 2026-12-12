package net.cu5tmtp.GregECore.integration.jade.provider;

import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.wireless.WirelessEnergyHatchPartMachine;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

@SuppressWarnings("removal")
public class WirelessEnergyHatchProvider implements IBlockComponentProvider {

    public static final ResourceLocation UID = new ResourceLocation("gregecore", "wireless_energy_hatch");

    @Override
    public int getDefaultPriority() {
        return 100;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (accessor.getBlockEntity() instanceof MetaMachineBlockEntity be &&
                be.getMetaMachine() instanceof WirelessEnergyHatchPartMachine hatch) {
            tooltip.add(Component.translatable("gregecore.jade.wireless_frequency", hatch.getFrequency())
                    .withStyle(ChatFormatting.AQUA));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
