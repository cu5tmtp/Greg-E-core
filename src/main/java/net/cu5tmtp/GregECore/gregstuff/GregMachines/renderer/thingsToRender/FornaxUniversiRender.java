package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.endgame.FornaxUniversi;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Axes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.GregERender;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Shapes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class FornaxUniversiRender extends GregERender<FornaxUniversi, FornaxUniversiRender> {

    public static final Codec<FornaxUniversiRender> CODEC = Codec.unit(new FornaxUniversiRender());
    public static final DynamicRenderType<FornaxUniversi, FornaxUniversiRender> TYPE = new DynamicRenderType<>(FornaxUniversiRender.CODEC);

    private static final float DISK_U = 0.5f;
    private static final float DISK_V = 0.5f;
    private static final float DISK_INTENSITY = 0.4f;

    private static final ResourceLocation WHITE_TEXTURE = ResourceLocation.parse("minecraft:textures/block/white_concrete.png");

    private static final ResourceLocation MAGMA_TEXTURE_LOC = ResourceLocation.parse("minecraft:block/magma");
    private static final ResourceLocation STONE_TEXTURE_LOC = ResourceLocation.parse("minecraft:block/stone");
    private static final ResourceLocation COBBLESTONE_TEXTURE_LOC = ResourceLocation.parse("minecraft:block/cobblestone");
    private static final ResourceLocation LAPIS_TEXTURE_LOC = ResourceLocation.parse("minecraft:block/lapis_block");

    private static final ResourceLocation[] TEXTURE_POOL = new ResourceLocation[] {
            MAGMA_TEXTURE_LOC, LAPIS_TEXTURE_LOC, STONE_TEXTURE_LOC,
            MAGMA_TEXTURE_LOC, COBBLESTONE_TEXTURE_LOC,
            LAPIS_TEXTURE_LOC, MAGMA_TEXTURE_LOC, STONE_TEXTURE_LOC, MAGMA_TEXTURE_LOC
    };

    private static final PlanetData[] PLANETS = new PlanetData[9];

    private static final ArcData[] ARCS = new ArcData[] {
            new ArcData(5.5f, 2.2f, 90.0f, 0.08f, 0.0f),
            new ArcData(4.0f, 2.5f, 90.0f, 0.1f, 120.0f),
            new ArcData(2.5f, 2.8f, 90.0f, 0.08f, 240.0f)
    };

    private static ItemStack CACHED_ROCKET_STACK = null;
    private static final Map<Long, Float> ROCKET_ANIMATION_TIMES = new HashMap<>();
    private static final Map<Long, Long> ROCKET_LAST_TICKS = new HashMap<>();

    static {
        Random r = new Random(42);
        for (int i = 0; i < 9; i++) {
            float orbitalSpeed;
            float radiusBase;
            float radiusVar;

            if (i < 2) {
                orbitalSpeed = 8.0f;
                radiusBase = 2.8f;
                radiusVar = 0.5f;
            } else if (i < 5) {
                orbitalSpeed = 2.0f;
                radiusBase = 4.5f;
                radiusVar = 1.0f;
            } else {
                orbitalSpeed = 1.5f;
                radiusBase = 6.5f;
                radiusVar = 1.5f;
            }

            float angleOffset = r.nextFloat() * 360.0f;
            float radius = radiusBase + r.nextFloat() * radiusVar;
            float bobSpeed = 0.05f + r.nextFloat() * 0.05f;
            float bobOffset = r.nextFloat() * 10.0f;
            float scale = 0.2f + r.nextFloat() * 0.2f;

            PLANETS[i] = new PlanetData(orbitalSpeed, angleOffset, radius, bobSpeed, bobOffset, scale, TEXTURE_POOL[i]);
        }
    }

    private record PlanetData(float speed, float angleOffset, float radius, float bobSpeed, float bobOffset, float scale, ResourceLocation texture) {}

    private record ArcData(float speed, float radius, float lengthDeg, float thickness, float angleOffset) {}

    public FornaxUniversiRender() {
        super(20.0D);
    }

    @Override
    public DynamicRenderType<FornaxUniversi, FornaxUniversiRender> getType() {
        return TYPE;
    }

    @Override
    public void render(FornaxUniversi machine, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {

        Vector3f center = Axes.of(machine).at(0.0F, 9.0F, 3.0F);

        poseStack.pushPose();
        poseStack.translate(center.x, center.y, center.z);

        float holeU = sprite(WHITE_CONCRETE).getU(0.5F);
        float holeV = sprite(WHITE_CONCRETE).getV(0.5F);
        Shapes.sphere(poseStack, buffer.getBuffer(RenderType.solid()), new Vector3f(), 1.8F, 16, 0.0F, 0.0F, 0.0F, 1.0F,
                holeU, holeU, holeV, holeV, FULL_BRIGHT);

        renderPlanets(machine, partialTick, poseStack, buffer.getBuffer(RenderType.solid()), FULL_BRIGHT);

        if (machine.getRecipeLogic().isWorking()) {
            renderRocket(machine, partialTick, poseStack, buffer, FULL_BRIGHT);
        }

        renderMotionArcs(machine, partialTick, poseStack, buffer.getBuffer(RenderType.eyes(WHITE_TEXTURE)), FULL_BRIGHT);

        renderAccretionDisk(machine, partialTick, poseStack, buffer.getBuffer(RenderType.eyes(WHITE_TEXTURE)), FULL_BRIGHT, center.x, center.y, center.z);

        poseStack.popPose();
    }

    @OnlyIn(Dist.CLIENT)
    private void renderRocket(FornaxUniversi machine, float partialTicks, PoseStack stack, MultiBufferSource buffer, int packedLight) {
        if (CACHED_ROCKET_STACK == null) {
            Item adAstraRocket = ForgeRegistries.ITEMS.getValue(ResourceLocation.parse("ad_astra:tier_1_rocket"));
            if (adAstraRocket != null && adAstraRocket != Items.AIR) {
                CACHED_ROCKET_STACK = new ItemStack(adAstraRocket);
            } else {
                CACHED_ROCKET_STACK = new ItemStack(Items.FIREWORK_ROCKET);
            }
        }

        float totalTime = 600.0f;
        float time = getRocketAnimationTime(machine, partialTicks) % totalTime;
        float progress = time / totalTime;

        float radius;
        float orbitSpeed = 4.0f;
        float currentAngle = time * orbitSpeed;

        stack.pushPose();

        stack.mulPose(Axis.XP.rotationDegrees(5.0F));

        if (progress < 0.15f) {
            float t = progress / 0.15f;
            radius = Mth.lerp(t, 20.0f, 3.8f);
        } else if (progress > 0.85f) {
            float t = (progress - 0.85f) / 0.15f;
            radius = Mth.lerp(t, 3.8f, 20.0f);
        } else {
            radius = 3.8f;
        }

        stack.mulPose(Axis.YP.rotationDegrees(currentAngle));
        stack.translate(radius, 0, 0);

        stack.mulPose(Axis.YP.rotationDegrees(90.0F));

        stack.mulPose(Axis.ZP.rotationDegrees(-90.0F));

        if (progress < 0.15f) {
            stack.mulPose(Axis.ZP.rotationDegrees(-20.0F));
        } else if (progress > 0.85f) {
            stack.mulPose(Axis.ZP.rotationDegrees(20.0F));
        }

        stack.scale(1.5f, 1.5f, 1.5f);

        renderItem(CACHED_ROCKET_STACK, ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY, stack, buffer, machine.getLevel());

        stack.popPose();
    }

    private float getRocketAnimationTime(FornaxUniversi machine, float partialTicks) {
        boolean isSuspended = machine.getRecipeLogic().isSuspend();
        boolean isWorking = machine.getRecipeLogic().isWorking();
        boolean shouldAnimate = isWorking && !isSuspended;

        long posKey = machine.getPos().asLong();
        long currentTick = machine.getOffsetTimer();

        Long lastTickObj = ROCKET_LAST_TICKS.get(posKey);
        long lastTick = lastTickObj != null ? lastTickObj : currentTick;
        float savedTime = ROCKET_ANIMATION_TIMES.getOrDefault(posKey, 0f);

        if (lastTickObj == null || currentTick != lastTick) {
            if (shouldAnimate) {
                long delta = currentTick - lastTick;
                if (delta > 0 && delta < 20) {
                    savedTime += delta;
                }
            }

            if (ROCKET_ANIMATION_TIMES.size() > 1000) {
                ROCKET_ANIMATION_TIMES.clear();
                ROCKET_LAST_TICKS.clear();
            }

            ROCKET_ANIMATION_TIMES.put(posKey, savedTime);
            ROCKET_LAST_TICKS.put(posKey, currentTick);
        }

        return shouldAnimate ? savedTime + partialTicks : savedTime;
    }

    @OnlyIn(Dist.CLIENT)
    private void renderPlanets(FornaxUniversi machine, float partialTicks, PoseStack stack, VertexConsumer buffer, int packedLight) {
        float time = (machine.getOffsetTimer() + partialTicks);

        stack.pushPose();
        stack.mulPose(Axis.XP.rotationDegrees(5.0F));

        for (PlanetData planet : PLANETS) {
            stack.pushPose();

            float currentAngle = (time * planet.speed) + planet.angleOffset;
            float bobHeight = Mth.sin(time * planet.bobSpeed + planet.bobOffset) * 0.3f;

            stack.mulPose(Axis.YP.rotationDegrees(currentAngle));
            stack.translate(planet.radius, bobHeight, 0);

            stack.scale(planet.scale, planet.scale, planet.scale);

            Shapes.sphere(stack, buffer, 1.0F, 24, 1.0F, 1.0F, 1.0F, 1.0F, sprite(planet.texture), packedLight);

            stack.popPose();
        }
        stack.popPose();
    }

    @OnlyIn(Dist.CLIENT)
    private void renderMotionArcs(FornaxUniversi machine, float partialTicks, PoseStack stack, VertexConsumer buffer, int packedLight) {
        float time = (machine.getOffsetTimer() + partialTicks);

        stack.pushPose();
        stack.mulPose(Axis.XP.rotationDegrees(5.0F));
        stack.scale(1.0F, 0.1F, 1.0F);

        for (ArcData arc : ARCS) {
            stack.pushPose();

            float currentRotation = (time * arc.speed) + arc.angleOffset;
            stack.mulPose(Axis.YP.rotationDegrees(currentRotation));

            float lengthRad = arc.lengthDeg * (float)(Math.PI / 180.0);

            Shapes.torus(stack, buffer, arc.radius, arc.thickness, lengthRad, 24, 16, 0.6F, 0.6F, 0.6F,
                    DISK_U, DISK_U, DISK_V, DISK_V, packedLight);

            stack.popPose();
        }

        stack.popPose();
    }

    @OnlyIn(Dist.CLIENT)
    private void renderAccretionDisk(FornaxUniversi machine, float partialTicks, PoseStack stack,
                                     VertexConsumer buffer, int packedLight, float x, float y, float z) {
        float time = (machine.getOffsetTimer() + partialTicks);

        stack.pushPose();
        stack.mulPose(Axis.XP.rotationDegrees(5.0F));
        stack.mulPose(Axis.YP.rotationDegrees(time * 3.0F));

        stack.scale(1.0F, 0.1F, 1.0F);

        Shapes.torus(stack, buffer, 2.5F, 1.0F, Mth.TWO_PI, 24, 16, DISK_INTENSITY, DISK_INTENSITY, DISK_INTENSITY,
                DISK_U, DISK_U, DISK_V, DISK_V, packedLight);
        stack.popPose();

        stack.pushPose();

        Vec3 camPos = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        BlockPos blockPos = machine.getPos();
        double worldX = blockPos.getX() + x;
        double worldY = blockPos.getY() + y;
        double worldZ = blockPos.getZ() + z;

        double dx = camPos.x - worldX;
        double dy = camPos.y - worldY;
        double dz = camPos.z - worldZ;
        double dHor = Math.sqrt(dx * dx + dz * dz);

        float yaw = (float) (Math.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
        float pitch = (float) (-(Math.atan2(dy, dHor) * (180.0 / Math.PI)));

        stack.mulPose(Axis.YP.rotationDegrees(-yaw));
        stack.mulPose(Axis.XP.rotationDegrees(pitch));
        stack.mulPose(Axis.XP.rotationDegrees(90.0F));

        stack.scale(1.0F, 0.15F, 1.0F);

        Shapes.torus(stack, buffer, 2.2F, 0.4F, Mth.TWO_PI, 24, 16, DISK_INTENSITY, DISK_INTENSITY, DISK_INTENSITY,
                DISK_U, DISK_U, DISK_V, DISK_V, packedLight);

        stack.popPose();
    }

    public static void init(){}
}
