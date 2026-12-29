package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.misc.BloodCathedral;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Axes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.GregERender;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Shapes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class BloodCathedralRender extends GregERender<BloodCathedral, BloodCathedralRender> {

    public static final Codec<BloodCathedralRender> CODEC = Codec.unit(new BloodCathedralRender());
    public static final DynamicRenderType<BloodCathedral, BloodCathedralRender> TYPE = new DynamicRenderType<>(BloodCathedralRender.CODEC);

    private static final ResourceLocation BLOODBALL_TEXTURE = ResourceLocation.parse("gregecore:textures/block/bloodball.png");
    private static final ResourceLocation BLOODFLOW_TEXTURE = ResourceLocation.parse("gregecore:textures/block/bloodflow.png");

    public BloodCathedralRender() {
        super(64.0D);
    }

    @Override
    public DynamicRenderType<BloodCathedral, BloodCathedralRender> getType() {
        return TYPE;
    }

    @Override
    public void render(BloodCathedral machine, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {

        VertexConsumer ballBuffer = buffer.getBuffer(RenderType.entityCutout(BLOODBALL_TEXTURE));
        VertexConsumer flowBuffer = buffer.getBuffer(RenderType.entityCutout(BLOODFLOW_TEXTURE));

        Vector3f center = Axes.of(machine).at(0.0F, 11.0F, 3.0F);
        float radius = 0.96F + machine.getBlood() * 0.0001F;
        float time = machine.getOffsetTimer() + partialTick;

        poseStack.pushPose();
        poseStack.translate(center.x, center.y, center.z);
        poseStack.mulPose(Axis.YP.rotationDegrees(time * 0.5F));
        poseStack.mulPose(Axis.XP.rotationDegrees(time * 0.25F));
        Shapes.sphere(poseStack, ballBuffer, new Vector3f(), radius, 24, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F, 1.0F, 0.0F, 1.0F, FULL_BRIGHT);
        poseStack.popPose();

        renderBloodStreams(time * 0.05F, poseStack, flowBuffer, center.x, center.y, center.z, radius);
    }

    @OnlyIn(Dist.CLIENT)
    private void renderBloodStreams(float time, PoseStack stack, VertexConsumer buffer, float x, float y, float z, float radius) {
        int numStreams = 3;
        int segments = 8;

        for (int i = 0; i < numStreams; i++) {
            float angle = time * 0.8f + (i * (float) Math.PI * 2 / numStreams);

            float p0x = x + Mth.cos(angle) * 0.5f;
            float p0y = y - 10.0f;
            float p0z = z + Mth.sin(angle) * 0.5f;

            float p2x = x;
            float p2y = y - radius * 0.4f;
            float p2z = z;

            float bulge = 4.5f + Mth.sin(time * 2 + i) * 1.5f;
            float p1x = x + Mth.cos(angle) * bulge;
            float p1y = y - 5.0f;
            float p1z = z + Mth.sin(angle) * bulge;

            float prevX = p0x, prevY = p0y, prevZ = p0z;

            for (int j = 1; j <= segments; j++) {
                float t = (float) j / segments;
                float invT = 1.0f - t;

                float currX = invT * invT * p0x + 2 * invT * t * p1x + t * t * p2x;
                float currY = invT * invT * p0y + 2 * invT * t * p1y + t * t * p2y;
                float currZ = invT * invT * p0z + 2 * invT * t * p1z + t * t * p2z;

                float width = 0.12f * (1.0f - t * 0.4f) + 0.03f * Mth.sin(time * 15 - t * 10);

                renderBeam(stack, buffer, prevX, prevY, prevZ, currX, currY, currZ, width, FULL_BRIGHT);

                prevX = currX;
                prevY = currY;
                prevZ = currZ;
            }
        }
    }

    private void renderBeam(PoseStack poseStack, VertexConsumer buffer, float sx, float sy, float sz,
                            float ex, float ey, float ez, float width, int light) {
        float dx = ex - sx;
        float dy = ey - sy;
        float dz = ez - sz;
        float length = Mth.sqrt(dx * dx + dy * dy + dz * dz);

        poseStack.pushPose();
        poseStack.translate(sx, sy, sz);
        poseStack.mulPose(Axis.YP.rotation((float) Math.atan2(dx, dz)));
        poseStack.mulPose(Axis.XP.rotation((float) -Math.atan2(dy, Mth.sqrt(dx * dx + dz * dz))));
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        float zStart = -width * 0.75F;
        float zEnd = length + width * 0.75F;
        beamSide(buffer, pose, normal, -width, width, width, width, zStart, zEnd, 1.0F, 0, 1, light);
        beamSide(buffer, pose, normal, width, -width, -width, -width, zStart, zEnd, 0.5F, 0, -1, light);
        beamSide(buffer, pose, normal, -width, -width, -width, width, zStart, zEnd, 0.75F, -1, 0, light);
        beamSide(buffer, pose, normal, width, width, width, -width, zStart, zEnd, 0.75F, 1, 0, light);
        poseStack.popPose();
    }

    private void beamSide(VertexConsumer buffer, Matrix4f pose, Matrix3f normal, float x0, float y0, float x1, float y1,
                          float z0, float z1, float shade, float nx, float ny, int light) {
        beamVertex(buffer, pose, normal, x0, y0, z0, 0.0F, 0.0F, shade, nx, ny, light);
        beamVertex(buffer, pose, normal, x0, y0, z1, 0.0F, 1.0F, shade, nx, ny, light);
        beamVertex(buffer, pose, normal, x1, y1, z1, 1.0F, 1.0F, shade, nx, ny, light);
        beamVertex(buffer, pose, normal, x1, y1, z0, 1.0F, 0.0F, shade, nx, ny, light);
    }

    private void beamVertex(VertexConsumer buffer, Matrix4f pose, Matrix3f normal, float x, float y, float z,
                            float u, float v, float shade, float nx, float ny, int light) {
        buffer.vertex(pose, x, y, z)
                .color(shade, shade, shade, 1.0F)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light)
                .normal(normal, nx, ny, 0.0F)
                .endVertex();
    }

    @Override
    public boolean shouldRenderOffScreen(BloodCathedral machine) {
        return machine.getRecipeLogic().isWorking();
    }

    public static void init(){}
}
