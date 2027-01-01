package net.cu5tmtp.GregECore.client.collider;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore;
import net.cu5tmtp.GregECore.network.ProjectilePacket;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber(modid = GregECore.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ProjectileView {

    private static final int TIMEOUT = 60;
    private static final double PART_STEP = 0.32;
    private static final float HALO = 1.1F;

    private static class Launcher {
        private final List<ProjectileTrail> trails = new ArrayList<>();
        private int silence;
    }

    private static final Map<BlockPos, Launcher> LAUNCHERS = new HashMap<>();
    @Nullable
    private static ClientLevel level;

    private static double now() {
        return Util.getMillis() / 50.0;
    }

    public static void receive(ProjectilePacket packet) {
        if (level != Minecraft.getInstance().level) {
            LAUNCHERS.clear();
            level = Minecraft.getInstance().level;
        }
        Launcher launcher = LAUNCHERS.computeIfAbsent(packet.launcher(), pos -> new Launcher());
        launcher.silence = 0;
        List<ProjectileTrail> trails = launcher.trails;
        ProjectileTrail current = trails.isEmpty() ? null : trails.get(trails.size() - 1);
        if (current != null && !current.hasEnded()) {
            if (current.follow(packet, now())) {
                return;
            }
            current.finish();
        }
        ProjectileTrail trail = new ProjectileTrail(packet.from());
        trail.follow(packet, now());
        trails.add(trail);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || level == null || Minecraft.getInstance().isPaused()) {
            return;
        }
        if (level != Minecraft.getInstance().level) {
            LAUNCHERS.clear();
            level = null;
            return;
        }
        LAUNCHERS.values().removeIf(launcher -> {
            launcher.trails.removeIf(ProjectileTrail::isGone);
            return launcher.trails.isEmpty() || ++launcher.silence > TIMEOUT;
        });
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES || LAUNCHERS.isEmpty() ||
                level != Minecraft.getInstance().level) {
            return;
        }
        double now = now();
        Camera camera = event.getCamera();
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer glow = buffers.getBuffer(ColliderRenderTypes.GLOW);
        for (Launcher launcher : LAUNCHERS.values()) {
            for (ProjectileTrail trail : launcher.trails) {
                trail.advance(now);
                renderTrail(glow, poseStack.last().pose(), trail, camera);
            }
        }
        buffers.endBatch(ColliderRenderTypes.GLOW);
    }

    private static void renderTrail(VertexConsumer glow, Matrix4f pose, ProjectileTrail trail, Camera camera) {
        float heat = trail.getHeat();
        float red = Mth.lerp(heat, 0.45F, 0.95F);
        float green = Mth.lerp(heat, 0.85F, 0.97F);
        int parts = Mth.ceil(trail.getLength() / PART_STEP);
        for (int part = 0; part < parts; part++) {
            float strength = 1.0F - (float) part / parts;
            Vector3f center = relative(trail.at(trail.getHead() - part * PART_STEP), camera);
            GlowShapes.box(glow, pose, center, 0.05F + 0.13F * strength, red, green, 1.0F, 0.75F * strength * strength);
        }
        if (!trail.hasEnded()) {
            Vector3f head = relative(trail.at(trail.getHead()), camera);
            Vector3f right = new Vector3f(camera.getLeftVector()).negate();
            GlowShapes.disc(glow, pose, head, right, new Vector3f(camera.getUpVector()), HALO, red, green, 1.0F, 0.5F + 0.3F * heat);
        }
    }

    private static Vector3f relative(Vec3 pos, Camera camera) {
        return pos.subtract(camera.getPosition()).toVector3f();
    }
}
