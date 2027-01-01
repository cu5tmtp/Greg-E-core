package net.cu5tmtp.GregECore.client.collider;

import net.cu5tmtp.GregECore.client.collider.impact.Impact;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore;
import net.cu5tmtp.GregECore.network.ProjectilePacket;
import net.cu5tmtp.GregECore.network.SwitchesPacket;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber(modid = GregECore.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ColliderEffects {

    private static final Map<BlockPos, LauncherView> LAUNCHERS = new HashMap<>();
    private static final List<Impact> IMPACTS = new ArrayList<>();
    private static final PipeGlow PIPES = new PipeGlow();
    @Nullable
    private static ClientLevel level;

    private static double now() {
        return Util.getMillis() / 50.0;
    }

    public static void receive(ProjectilePacket packet) {
        if (enter()) {
            LAUNCHERS.computeIfAbsent(packet.launcher(), pos -> new LauncherView()).receive(packet, now());
        }
    }

    public static void receive(SwitchesPacket packet) {
        if (enter()) {
            LAUNCHERS.computeIfAbsent(packet.launcher(), pos -> new LauncherView()).receive(level, packet.headings(), now());
        }
    }

    private static boolean enter() {
        ClientLevel current = Minecraft.getInstance().level;
        if (level != current) {
            LAUNCHERS.clear();
            IMPACTS.clear();
            PIPES.clear();
            level = current;
        }
        return level != null;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || level == null || !enter() || Minecraft.getInstance().isPaused()) {
            return;
        }
        double now = now();
        LAUNCHERS.values().removeIf(LauncherView::tick);
        IMPACTS.removeIf(impact -> impact.isOver(now));
        PIPES.tick(level, now);
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES || level == null ||
                level != Minecraft.getInstance().level || LAUNCHERS.isEmpty() && IMPACTS.isEmpty() && PIPES.isEmpty()) {
            return;
        }
        double now = now();
        EffectCanvas canvas = new EffectCanvas(event.getPoseStack(), event.getCamera());
        for (LauncherView launcher : LAUNCHERS.values()) {
            launcher.render(level, canvas, PIPES, IMPACTS::add, now);
        }
        PIPES.render(level, canvas, now);
        for (Impact impact : IMPACTS) {
            impact.render(canvas, now);
        }
        canvas.finish();
    }
}
