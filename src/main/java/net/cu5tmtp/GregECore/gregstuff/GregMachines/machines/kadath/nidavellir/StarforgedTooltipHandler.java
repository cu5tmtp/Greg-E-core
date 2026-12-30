package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.nidavellir;

import net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GregECore.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class StarforgedTooltipHandler {

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (InfinityArmor.isStarforged(event.getItemStack())) {
            event.getToolTip().add(Component.translatable("gregecore.nidavellir.starforged")
                    .withStyle(style -> style.withColor(0x9FD8FF)));
        }
    }
}
