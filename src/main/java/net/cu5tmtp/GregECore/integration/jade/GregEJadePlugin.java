package net.cu5tmtp.GregECore.integration.jade;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import net.cu5tmtp.GregECore.integration.jade.provider.MultiThreadedMachineProvider;
import net.cu5tmtp.GregECore.integration.jade.provider.StructureDetailsProvider;
import net.cu5tmtp.GregECore.integration.jade.provider.WirelessEnergyHatchProvider;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class GregEJadePlugin implements IWailaPlugin {

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(new MultiThreadedMachineProvider(), MetaMachineBlockEntity.class);
        registration.registerBlockDataProvider(new StructureDetailsProvider(), MetaMachineBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(new MultiThreadedMachineProvider(), MetaMachineBlock.class);
        registration.registerBlockComponent(new WirelessEnergyHatchProvider(), MetaMachineBlock.class);
        registration.registerBlockComponent(new StructureDetailsProvider(), MetaMachineBlock.class);
    }
}