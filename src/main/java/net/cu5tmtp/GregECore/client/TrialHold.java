package net.cu5tmtp.GregECore.client;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.nidavellir.InfinityTrial;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.nidavellir.Nidavellir;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore;
import net.cu5tmtp.GregECore.network.ModNetwork;
import net.cu5tmtp.GregECore.network.TrialHoldPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.Input;
import net.minecraft.core.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

@Mod.EventBusSubscriber(modid = GregECore.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class TrialHold {

    private static final int SEND_INTERVAL = 5;

    @Nullable
    private static BlockPos held;
    private static int ticks;

    public static void start(BlockPos pos) {
        if (held == null) {
            held = pos.immutable();
            ticks = 0;
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            updateHold();
            TrialCamera.tick(findRunning(), held != null);
        }
    }

    private static void updateHold() {
        if (held == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            held = null;
            return;
        }
        if (minecraft.screen != null || !minecraft.options.keyUse.isDown() || !minecraft.player.isAlive()) {
            ModNetwork.sendToServer(new TrialHoldPacket(held, false));
            held = null;
            return;
        }
        if (ticks++ % SEND_INTERVAL == 0) {
            ModNetwork.sendToServer(new TrialHoldPacket(held, true));
        }
    }

    @Nullable
    private static Nidavellir findRunning() {
        ClientLevel level = Minecraft.getInstance().level;
        return held != null && level != null && MetaMachine.getMachine(level, held) instanceof Nidavellir machine &&
                machine.getTrialStage() == InfinityTrial.Stage.RUNNING ? machine : null;
    }

    @SubscribeEvent
    public static void onInteract(InputEvent.InteractionKeyMappingTriggered event) {
        if (held != null || TrialCamera.isActive()) {
            event.setSwingHand(false);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onMovementInput(MovementInputUpdateEvent event) {
        if (TrialCamera.isActive() || findRunning() != null) {
            Input input = event.getInput();
            input.leftImpulse = 0.0F;
            input.forwardImpulse = 0.0F;
            input.jumping = false;
        }
    }
}
