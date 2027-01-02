package net.cu5tmtp.gregecore.machine.multiblock.kadath.nidavellir.trial;

import net.cu5tmtp.gregecore.GregECore;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GregECore.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class TrialDeathHandler {

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void onDeath(LivingDeathEvent event) {
        if (event.isCanceled() && event.getSource().is(InfinityTrial.NEUTRON_STAR)) {
            event.getEntity().setHealth(0.0F);
            event.setCanceled(false);
        }
    }
}
