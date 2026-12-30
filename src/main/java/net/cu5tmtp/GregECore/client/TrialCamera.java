package net.cu5tmtp.GregECore.client;

import com.mojang.logging.LogUtils;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.nidavellir.Nidavellir;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Axes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.lang.reflect.Method;

@Mod.EventBusSubscriber(modid = GregECore.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class TrialCamera {

    private static final Method SET_POSITION = ObfuscationReflectionHelper.findMethod(Camera.class, "m_90581_", Vec3.class);
    private static final Method SET_ROTATION = ObfuscationReflectionHelper.findMethod(Camera.class, "m_90572_",
            float.class, float.class);

    private static final float DEPART_TICKS = 50.0F;
    private static final float RETURN_TICKS = 25.0F;
    private static final int LINGER_TICKS = 30;
    private static final double FOV = 70.0;
    private static final double DISTANCE = 68.0;
    private static final double MIN_DISTANCE = 8.0;
    private static final float AZIMUTH = 65.0F;
    private static final float DRIFT_PER_TICK = 0.07F;
    private static final int DRIFT_TICKS = 400;
    private static final double HIDE_DISTANCE = 1.5;
    private static final float[][] SHOTS = {{1, 28}, {-1, 28}, {1, 50}, {-1, 50}, {1, 75}};

    private static final Vector3f FOCUS = new Vector3f(0.0F, -2.0F, 31.0F);
    private static final Vector3f PATH = new Vector3f(20.0F, 14.0F, -14.0F);

    private static boolean active;
    @Nullable
    private static LocalPlayer viewer;
    private static BlockPos center = BlockPos.ZERO;
    @Nullable
    private static Axes axes;
    private static CameraType savedType = CameraType.FIRST_PERSON;
    private static float side;
    private static float elevation;
    private static double distance;
    private static float yaw;
    private static float pitch;
    private static float blend;
    private static float lastBlend;
    private static int age;
    private static int linger;

    public static boolean isActive() {
        return active;
    }

    static void tick(@Nullable Nidavellir running, boolean holding) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null || !player.isAlive()) {
            finish();
            return;
        }
        if (active && player != viewer) {
            finish();
        }
        if (running != null && !active) {
            begin(minecraft, player, running);
        }
        if (!active) {
            return;
        }
        age++;
        lastBlend = blend;
        if (running != null) {
            linger = LINGER_TICKS;
            blend = Math.min(1.0F, blend + 1.0F / DEPART_TICKS);
        } else if (!holding || linger-- <= 0) {
            linger = 0;
            if (blend <= 0.0F) {
                finish();
                return;
            }
            blend = Math.max(0.0F, blend - 1.0F / RETURN_TICKS);
        }
        minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        lockView(player);
    }

    private static void begin(Minecraft minecraft, LocalPlayer player, Nidavellir machine) {
        active = true;
        viewer = player;
        center = machine.getPos();
        axes = Axes.of(machine);
        savedType = minecraft.options.getCameraType();
        yaw = player.getYRot();
        pitch = player.getXRot();
        blend = 0.0F;
        lastBlend = 0.0F;
        age = 0;
        linger = 0;
        chooseShot(minecraft.level, player);
    }

    private static void finish() {
        if (active) {
            active = false;
            viewer = null;
            axes = null;
            Minecraft.getInstance().options.setCameraType(savedType);
        }
    }

    private static void lockView(LocalPlayer player) {
        player.setYRot(yaw);
        player.setXRot(pitch);
        player.yRotO = yaw;
        player.xRotO = pitch;
        player.yHeadRot = yaw;
        player.yHeadRotO = yaw;
    }

    private static void chooseShot(ClientLevel level, LocalPlayer player) {
        distance = 0.0;
        for (float[] shot : SHOTS) {
            double free = Math.min(freeDistance(level, player, shot, 0.0F),
                    Math.min(freeDistance(level, player, shot, DRIFT_TICKS / 2.0F), freeDistance(level, player, shot, DRIFT_TICKS)));
            if (free > distance + 1.0) {
                distance = free;
                side = shot[0];
                elevation = shot[1];
            }
        }
        distance = Math.max(distance, MIN_DISTANCE);
    }

    private static double freeDistance(ClientLevel level, LocalPlayer player, float[] shot, float time) {
        Vec3 from = local(FOCUS);
        Vec3 to = from.add(direction(shot[0], shot[1], time).scale(DISTANCE + 1.0));
        HitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player));
        return hit.getType() == HitResult.Type.MISS ? DISTANCE : hit.getLocation().distanceTo(from) - 1.0;
    }

    private static Vec3 local(Vector3f point) {
        return Vec3.atLowerCornerOf(center).add(new Vec3(axes.at(point.x, point.y, point.z)));
    }

    private static Vec3 direction(float side, float elevation, float time) {
        float turn = (AZIMUTH - Math.min(time, DRIFT_TICKS) * DRIFT_PER_TICK) * Mth.DEG_TO_RAD;
        float height = elevation * Mth.DEG_TO_RAD;
        return new Vec3(axes.direction(side * Mth.sin(turn) * Mth.cos(height), Mth.sin(height), -Mth.cos(turn) * Mth.cos(height)));
    }

    private static float blendAt(float partialTick) {
        return RenderMath.smooth(Mth.lerp(partialTick, lastBlend, blend));
    }

    @SubscribeEvent
    public static void onRenderTick(TickEvent.RenderTickEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (active && player != null && event.phase == TickEvent.Phase.START) {
            player.hurtTime = 0;
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (!active || player == null) {
            return;
        }
        float partialTick = (float) event.getPartialTick();
        float t = blendAt(partialTick);
        Vec3 start = savedType.isFirstPerson() ? player.getEyePosition(partialTick) : event.getCamera().getPosition();
        Vec3 focus = local(FOCUS);
        Vec3 shot = focus.add(direction(side, elevation, age + partialTick).scale(distance));
        Vec3 path = local(new Vector3f(PATH.x * side, PATH.y, PATH.z));
        Vec3 position = start.lerp(path, t).lerp(path.lerp(shot, t), t);
        Vec3 look = focus.subtract(position);
        float lookYaw = (float) (Mth.atan2(look.z, look.x) * Mth.RAD_TO_DEG) - 90.0F;
        float lookPitch = (float) (-Mth.atan2(look.y, look.horizontalDistance()) * Mth.RAD_TO_DEG);
        float turn = Math.min(1.0F, t * 2.0F);
        float cameraYaw = Mth.rotLerp(turn, yaw, lookYaw);
        float cameraPitch = Mth.lerp(turn, pitch, lookPitch);
        try {
            SET_POSITION.invoke(event.getCamera(), position);
            SET_ROTATION.invoke(event.getCamera(), cameraYaw, cameraPitch);
        } catch (ReflectiveOperationException exception) {
            LogUtils.getLogger().warn("Could not move the camera", exception);
            finish();
            return;
        }
        event.setYaw(cameraYaw);
        event.setPitch(cameraPitch);
        event.setRoll(0.0F);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onFov(ViewportEvent.ComputeFov event) {
        if (active && event.usedConfiguredFov()) {
            event.setFOV(Mth.lerp(blendAt((float) event.getPartialTick()), event.getFOV(), FOV));
        }
    }

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (active && event.getEntity() == minecraft.player && minecraft.gameRenderer.getMainCamera().getPosition()
                .distanceTo(event.getEntity().getEyePosition(event.getPartialTick())) < HIDE_DISTANCE) {
            event.setCanceled(true);
        }
    }
}
