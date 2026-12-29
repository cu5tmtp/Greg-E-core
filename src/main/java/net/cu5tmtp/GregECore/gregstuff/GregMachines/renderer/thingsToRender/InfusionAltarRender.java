package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.misc.InfusionAltar;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Axes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.GregERender;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Shapes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.SmoothProgress;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InfusionAltarRender extends GregERender<InfusionAltar, InfusionAltarRender> {

    public static final Codec<InfusionAltarRender> CODEC = Codec.unit(new InfusionAltarRender());
    public static final DynamicRenderType<InfusionAltar, InfusionAltarRender> TYPE = new DynamicRenderType<>(InfusionAltarRender.CODEC);

    private static final ResourceLocation RUNIC_MATRIX_TEXTURE = ResourceLocation.parse("gregecore:block/blankrune");
    private static final ResourceLocation GLOW_TEXTURE = ResourceLocation.parse("minecraft:block/purple_concrete");
    private static final ResourceLocation CLAW_TEXTURE = ResourceLocation.parse("minecraft:block/polished_blackstone_bricks");

    private static final SmoothProgress PROGRESS = new SmoothProgress(0.075F);
    private static final Map<BlockPos, Float> ROTATION_ANGLE = new HashMap<>();
    private static final Map<BlockPos, Float> LAST_RENDER_TIME = new HashMap<>();
    private static final Map<BlockPos, Float> SMOOTH_SPEED = new HashMap<>();

    private static final float[][] ITEM_OFFSETS = {
            {1, 1}, {1, 0}, {1, -1},
            {7, 1}, {7, 0}, {7, -1},
            {3, -3}, {4, -3}, {5, -3},
            {3, 3}, {4, 3}, {5, 3}
    };

    private static final float[][] ESSENTIA_OFFSETS = {
            {3, -4, 0.0F, 0.0F, 1.0F},
            {4, -4, 0.0F, 1.0F, 0.0F},
            {5, -4, 1.0F, 1.0F, 0.0F},
            {3, 4, 1.0F, 0.0F, 0.0F},
            {4, 4, 0.25F, 0.25F, 0.25F},
            {5, 4, 0.5F, 0.5F, 0.5F}
    };

    public InfusionAltarRender() {
        super(12.0D);
    }

    @Override
    public DynamicRenderType<InfusionAltar, InfusionAltarRender> getType() {
        return TYPE;
    }

    @Override
    protected boolean isVisible(InfusionAltar machine) {
        boolean formed = machine.isFormed();
        if (!formed) {
            BlockPos pos = machine.getPos();
            PROGRESS.remove(pos);
            ROTATION_ANGLE.remove(pos);
            LAST_RENDER_TIME.remove(pos);
            SMOOTH_SPEED.remove(pos);
        }
        return formed;
    }

    @Override
    public void render(InfusionAltar machine, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {

        Axes axes = Axes.of(machine);
        Vector3f matrix = axes.at(0.0F, 0.0F, 4.0F).add(0.0F, 0.5F, 0.0F);
        float time = machine.getOffsetTimer() + partialTick;
        BlockPos pos = machine.getPos();

        boolean isWorking = machine.getRecipeLogic().isWorking();

        float lastTime = LAST_RENDER_TIME.getOrDefault(pos, time);
        float deltaTime = time - lastTime;
        if (deltaTime < 0.0F || deltaTime > 5.0F) {
            deltaTime = 0.0F;
        }
        LAST_RENDER_TIME.put(pos, time);

        float targetSpeed = isWorking ? 4.0F : 1.0F;
        float currentSpeed = SMOOTH_SPEED.getOrDefault(pos, 1.0F);

        currentSpeed = currentSpeed + (targetSpeed - currentSpeed) * RenderMath.ease(0.08F, deltaTime);
        SMOOTH_SPEED.put(pos, currentSpeed);

        float currentAngle = ROTATION_ANGLE.getOrDefault(pos, 0.0F);
        currentAngle += deltaTime * currentSpeed * 1.2F;
        currentAngle %= 360.0F;
        ROTATION_ANGLE.put(pos, currentAngle);

        float visualProgress = PROGRESS.forward(pos, machine.getRecipeLogic(), partialTick);

        renderClawsAndPedestal(poseStack, buffer, matrix.x, matrix.y, matrix.z, FULL_BRIGHT, packedOverlay);

        renderRunicMatrix(poseStack, buffer, matrix.x, matrix.y, matrix.z, time, currentAngle, FULL_BRIGHT, packedOverlay);

        renderFixedItems(machine, axes, poseStack, buffer, matrix.x, matrix.y, matrix.z, time, visualProgress, FULL_BRIGHT, packedOverlay, machine.itemsForRenderer);

        if (isWorking) {
            renderSequentialBeams(machine, axes, poseStack, buffer, matrix.x, matrix.y, matrix.z, time, visualProgress, machine.itemsForRenderer);

            if (visualProgress > 0.5F) {
                renderEssentiaArcs(machine, axes, poseStack, buffer, matrix.x, matrix.y, matrix.z, time, visualProgress, FULL_BRIGHT, packedOverlay);
            }
        }
    }

    @OnlyIn(Dist.CLIENT)
    private void renderEssentiaArcs(InfusionAltar machine, Axes axes, PoseStack stack, MultiBufferSource bufferSource,
                                    float matrixX, float matrixY, float matrixZ, float time, float visualProgress,
                                    int packedLight, int packedOverlay) {
        if (machine.essentiaToRender == null) return;

        VertexConsumer glowBuffer = bufferSource.getBuffer(RenderType.entityTranslucent(InventoryMenu.BLOCK_ATLAS));

        float targetY = matrixY + 2.53F + (Mth.sin(time * 0.05F) * 0.12F);

        TextureAtlasSprite white = sprite(WHITE_CONCRETE);
        float phaseAlpha = Mth.clamp((visualProgress - 0.5F) * 4.0F, 0.0F, 1.0F);

        for (int i = 0; i < 6; i++) {
            if (i >= machine.essentiaToRender.length) break;
            if (!machine.essentiaToRender[i]) continue;

            float offsetBack = ESSENTIA_OFFSETS[i][0];
            float offsetLeft = ESSENTIA_OFFSETS[i][1];

            float r = ESSENTIA_OFFSETS[i][2];
            float g = ESSENTIA_OFFSETS[i][3];
            float b = ESSENTIA_OFFSETS[i][4];

            Vector3f start = axes.at(-offsetLeft, 1.0F, offsetBack).sub(0.0F, 0.5F, 0.0F);

            int particlesCount = 10;
            for (int p = 0; p < particlesCount; p++) {
                float t = (time * 0.035F + (float) p / particlesCount) % 1.0F;

                float easeT = t * t;

                float px = Mth.lerp(easeT, start.x, matrixX);
                float pz = Mth.lerp(easeT, start.z, matrixZ);
                float py = Mth.lerp(easeT, start.y, targetY) + Mth.sin(easeT * (float)Math.PI) * 1.5F;

                stack.pushPose();
                stack.translate(px, py, pz);

                stack.mulPose(Axis.YP.rotationDegrees(time * 5F + p * 45F));
                stack.mulPose(Axis.XP.rotationDegrees(time * 3F + p * 30F));

                float baseScale = Mth.sin(t * (float)Math.PI) * 0.12F;
                float scale = baseScale * phaseAlpha;

                if (scale > 0.01F) {
                    renderBox(stack, glowBuffer, 0, 0, 0, scale, scale, scale, white, r, g, b, 0.8F * phaseAlpha, packedLight, packedOverlay);
                }
                stack.popPose();
            }
        }
    }

    @OnlyIn(Dist.CLIENT)
    private void renderClawsAndPedestal(PoseStack stack, MultiBufferSource bufferSource,
                                        float x, float y, float z, int packedLight, int packedOverlay) {
        VertexConsumer solidBuffer = bufferSource.getBuffer(RenderType.entityCutout(InventoryMenu.BLOCK_ATLAS));
        TextureAtlasSprite claw = sprite(CLAW_TEXTURE);

        renderBox(stack, solidBuffer, x, y + 0.15F, z, 1.0F, 0.3F, 1.0F, claw, 1F, 1F, 1F, 1F, packedLight, packedOverlay);
        renderBox(stack, solidBuffer, x, y + 0.55F, z, 0.6F, 0.5F, 0.6F, claw, 1F, 1F, 1F, 1F, packedLight, packedOverlay);
        renderBox(stack, solidBuffer, x, y + 0.9F, z, 0.9F, 0.2F, 0.9F, claw, 1F, 1F, 1F, 1F, packedLight, packedOverlay);

        for (int i = 0; i < 4; i++) {
            stack.pushPose();
            stack.translate(x, y, z);
            stack.mulPose(Axis.YP.rotationDegrees(45 + i * 90));
            stack.translate(0, 0, 2.6F);

            stack.translate(0, 0.2F, 0);
            renderBox(stack, solidBuffer, 0, 0, 0, 0.9F, 0.4F, 0.9F, claw, 1F, 1F, 1F, 1F, packedLight, packedOverlay);

            stack.translate(0, 0.2F, 0);
            stack.mulPose(Axis.XP.rotationDegrees(-20));
            stack.translate(0, 0.4F, 0);
            renderBox(stack, solidBuffer, 0, 0, 0, 0.6F, 0.8F, 0.6F, claw, 1F, 1F, 1F, 1F, packedLight, packedOverlay);

            stack.translate(0, 0.4F, 0);
            stack.mulPose(Axis.XP.rotationDegrees(-20));
            stack.translate(0, 0.35F, 0);
            renderBox(stack, solidBuffer, 0, 0, 0, 0.5F, 0.7F, 0.5F, claw, 1F, 1F, 1F, 1F, packedLight, packedOverlay);

            stack.translate(0, 0.35F, 0);
            stack.mulPose(Axis.XP.rotationDegrees(-20));
            stack.translate(0, 0.3F, 0);
            renderBox(stack, solidBuffer, 0, 0, 0, 0.4F, 0.6F, 0.4F, claw, 1F, 1F, 1F, 1F, packedLight, packedOverlay);

            stack.popPose();
        }
    }

    @OnlyIn(Dist.CLIENT)
    private void renderRunicMatrix(PoseStack stack, MultiBufferSource bufferSource,
                                   float x, float y, float z, float time, float customAngle, int packedLight, int packedOverlay) {
        float bobbing = Mth.sin(time * 0.05F) * 0.12F;
        float matrixY = y + 2.53F + bobbing;

        stack.pushPose();
        stack.translate(x, matrixY, z);

        stack.mulPose(Axis.YP.rotationDegrees(customAngle));
        stack.mulPose(Axis.XP.rotationDegrees(35.0F));
        stack.mulPose(Axis.ZP.rotationDegrees(25.0F));

        VertexConsumer glowBuffer = bufferSource.getBuffer(RenderType.entityTranslucent(InventoryMenu.BLOCK_ATLAS));
        float corePulse = 0.35F + Mth.sin(time * 0.1F) * 0.05F;
        renderBox(stack, glowBuffer, 0, 0, 0, corePulse, corePulse, corePulse, sprite(GLOW_TEXTURE), 0.75F, 0.0F, 1.0F, 0.9F, packedLight, packedOverlay);

        float d = 0.22F;
        float size = 0.38F;

        VertexConsumer solidBuffer = bufferSource.getBuffer(RenderType.entityCutout(InventoryMenu.BLOCK_ATLAS));

        TextureAtlasSprite rune = sprite(RUNIC_MATRIX_TEXTURE);
        for (int i = 0; i < 8; i++) {
            renderBox(stack, solidBuffer, (i & 1) == 0 ? -d : d, (i & 2) == 0 ? -d : d, (i & 4) == 0 ? -d : d,
                    size, size, size, rune, 1F, 1F, 1F, 1F, packedLight, packedOverlay);
        }

        stack.popPose();
    }

    @OnlyIn(Dist.CLIENT)
    private void renderFixedItems(InfusionAltar machine, Axes axes, PoseStack stack, MultiBufferSource bufferSource,
                                  float matrixX, float matrixY, float matrixZ, float time, float visualProgress,
                                  int packedLight, int packedOverlay, List<ItemStack> items) {
        if (items == null || items.isEmpty()) return;

        int count = items.size();

        int consumedCount = 0;
        if (visualProgress > 0.0F) {
            float clampedProgress = Math.min(visualProgress, 0.5F);
            consumedCount = (int) Math.floor((clampedProgress / 0.5F) * count);
        }

        for (int i = 0; i < count; i++) {
            if (i < consumedCount && visualProgress > 0.0F) continue;

            ItemStack itemStack = items.get(i);
            if (itemStack.isEmpty()) continue;

            float offsetBack = ITEM_OFFSETS[i % 12][0];
            float offsetLeft = ITEM_OFFSETS[i % 12][1];

            float bobbing = Mth.sin(time * 0.08F + i) * 0.08F;
            Vector3f position = axes.at(-offsetLeft, 1.5F + bobbing, offsetBack);

            stack.pushPose();
            stack.translate(position.x, position.y, position.z);
            stack.mulPose(Axis.YP.rotationDegrees(time * 2.0F));
            stack.scale(1.2F, 1.2F, 1.2F);

            renderItem(itemStack, ItemDisplayContext.GROUND, packedLight, packedOverlay, stack, bufferSource, machine.getLevel());
            stack.popPose();
        }

        ItemStack outputItem = machine.outputItem;
        if (!outputItem.isEmpty()) {
            Vector3f position = axes.at(0.0F, 1.5F, 4.0F);

            stack.pushPose();
            stack.translate(position.x, position.y + 0.25F, position.z);
            stack.mulPose(Axis.YP.rotationDegrees(time * 1.5F));
            stack.scale(1.5F, 1.5F, 1.5F);

            renderItem(outputItem, ItemDisplayContext.GROUND, packedLight, packedOverlay, stack, bufferSource, machine.getLevel());
            stack.popPose();
        }
    }

    @OnlyIn(Dist.CLIENT)
    private void renderSequentialBeams(InfusionAltar machine, Axes axes, PoseStack stack, MultiBufferSource bufferSource,
                                       float matrixX, float matrixY, float matrixZ, float time, float visualProgress, List<ItemStack> items) {
        if (items == null || items.isEmpty()) return;

        if (visualProgress <= 0.0F || visualProgress >= 0.5F) return;

        int count = items.size();

        int currentIndex = (int) Math.floor((visualProgress / 0.5F) * count);

        if (currentIndex >= count) currentIndex = count - 1;

        if (!items.get(currentIndex).isEmpty()) {
            VertexConsumer beamBuffer = bufferSource.getBuffer(RenderType.lightning());

            float offsetBack = ITEM_OFFSETS[currentIndex % 12][0];
            float offsetLeft = ITEM_OFFSETS[currentIndex % 12][1];
            float bobbing = Mth.sin(time * 0.08F + currentIndex) * 0.08F;
            Vector3f start = axes.at(-offsetLeft, 1.5F + bobbing, offsetBack).add(0.0F, 0.25F, 0.0F);
            Vector3f end = new Vector3f(matrixX, matrixY + 2.53F + (Mth.sin(time * 0.05F) * 0.12F), matrixZ);
            Shapes.lightning(stack, beamBuffer, start, end, time, currentIndex, 0.8F, 0.1F, 1.0F, sprite(WHITE_CONCRETE));
        }
    }

    @OnlyIn(Dist.CLIENT)
    private void renderBox(PoseStack poseStack, VertexConsumer buffer,
                           float x, float y, float z, float width, float height, float depth,
                           TextureAtlasSprite sprite, float r, float g, float b, float a,
                           int light, int overlay) {
        Matrix4f mat = poseStack.last().pose();
        Matrix3f normalMat = poseStack.last().normal();

        float hw = width / 2.0F;
        float hh = height / 2.0F;
        float hd = depth / 2.0F;

        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();

        addVertex(buffer, mat, normalMat, x - hw, y - hh, z - hd, u0, v0, r, g, b, a, light, overlay, 0, -1, 0);
        addVertex(buffer, mat, normalMat, x + hw, y - hh, z - hd, u1, v0, r, g, b, a, light, overlay, 0, -1, 0);
        addVertex(buffer, mat, normalMat, x + hw, y - hh, z + hd, u1, v1, r, g, b, a, light, overlay, 0, -1, 0);
        addVertex(buffer, mat, normalMat, x - hw, y - hh, z + hd, u0, v1, r, g, b, a, light, overlay, 0, -1, 0);

        addVertex(buffer, mat, normalMat, x - hw, y + hh, z - hd, u0, v0, r, g, b, a, light, overlay, 0, 1, 0);
        addVertex(buffer, mat, normalMat, x - hw, y + hh, z + hd, u0, v1, r, g, b, a, light, overlay, 0, 1, 0);
        addVertex(buffer, mat, normalMat, x + hw, y + hh, z + hd, u1, v1, r, g, b, a, light, overlay, 0, 1, 0);
        addVertex(buffer, mat, normalMat, x + hw, y + hh, z - hd, u1, v0, r, g, b, a, light, overlay, 0, 1, 0);

        addVertex(buffer, mat, normalMat, x - hw, y - hh, z - hd, u0, v0, r, g, b, a, light, overlay, 0, 0, -1);
        addVertex(buffer, mat, normalMat, x - hw, y + hh, z - hd, u0, v1, r, g, b, a, light, overlay, 0, 0, -1);
        addVertex(buffer, mat, normalMat, x + hw, y + hh, z - hd, u1, v1, r, g, b, a, light, overlay, 0, 0, -1);
        addVertex(buffer, mat, normalMat, x + hw, y - hh, z - hd, u1, v0, r, g, b, a, light, overlay, 0, 0, -1);

        addVertex(buffer, mat, normalMat, x - hw, y - hh, z + hd, u0, v0, r, g, b, a, light, overlay, 0, 0, 1);
        addVertex(buffer, mat, normalMat, x + hw, y - hh, z + hd, u1, v0, r, g, b, a, light, overlay, 0, 0, 1);
        addVertex(buffer, mat, normalMat, x + hw, y + hh, z + hd, u1, v1, r, g, b, a, light, overlay, 0, 0, 1);
        addVertex(buffer, mat, normalMat, x - hw, y + hh, z + hd, u0, v1, r, g, b, a, light, overlay, 0, 0, 1);

        addVertex(buffer, mat, normalMat, x - hw, y - hh, z - hd, u0, v0, r, g, b, a, light, overlay, -1, 0, 0);
        addVertex(buffer, mat, normalMat, x - hw, y - hh, z + hd, u1, v0, r, g, b, a, light, overlay, -1, 0, 0);
        addVertex(buffer, mat, normalMat, x - hw, y + hh, z + hd, u1, v1, r, g, b, a, light, overlay, -1, 0, 0);
        addVertex(buffer, mat, normalMat, x - hw, y + hh, z - hd, u0, v1, r, g, b, a, light, overlay, -1, 0, 0);

        addVertex(buffer, mat, normalMat, x + hw, y - hh, z - hd, u0, v0, r, g, b, a, light, overlay, 1, 0, 0);
        addVertex(buffer, mat, normalMat, x + hw, y + hh, z - hd, u0, v1, r, g, b, a, light, overlay, 1, 0, 0);
        addVertex(buffer, mat, normalMat, x + hw, y + hh, z + hd, u1, v1, r, g, b, a, light, overlay, 1, 0, 0);
        addVertex(buffer, mat, normalMat, x + hw, y - hh, z + hd, u1, v0, r, g, b, a, light, overlay, 1, 0, 0);
    }

    @OnlyIn(Dist.CLIENT)
    private void addVertex(VertexConsumer buffer, Matrix4f mat, Matrix3f normalMat,
                           float x, float y, float z, float u, float v,
                           float r, float g, float b, float a, int light, int overlay,
                           float nx, float ny, float nz) {
        buffer.vertex(mat, x, y, z)
                .color(r, g, b, a)
                .uv(u, v)
                .overlayCoords(overlay)
                .uv2(light)
                .normal(normalMat, nx, ny, nz)
                .endVertex();
    }

    public static void init() {}
}
