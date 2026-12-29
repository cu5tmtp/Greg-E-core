package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common;

import com.gregtechceu.gtceu.client.renderer.GTRenderTypes;
import com.gregtechceu.gtceu.client.util.RenderBufferHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.Random;

public final class Shapes {

    private static final int BOLT_SEGMENTS = 8;
    private static final Random RANDOM = new Random();

    private Shapes() {}

    public static void sphere(PoseStack poseStack, VertexConsumer buffer, float radius, int segments,
                              float r, float g, float b, float a, TextureAtlasSprite sprite, int light) {
        sphere(poseStack, buffer, new Vector3f(), radius, segments, r, g, b, a, sprite, light);
    }

    public static void sphere(PoseStack poseStack, VertexConsumer buffer, Vector3f center, float radius, int segments,
                              float r, float g, float b, float a, TextureAtlasSprite sprite, int light) {
        sphere(poseStack, buffer, center, radius, segments, r, g, b, a,
                sprite.getU0(), sprite.getU1(), sprite.getV0(), sprite.getV1(), light);
    }

    public static void sphere(PoseStack poseStack, VertexConsumer buffer, Vector3f center, float radius, int segments,
                              float r, float g, float b, float a, float u0, float u1, float v0, float v1, int light) {
        Pen pen = new Pen(poseStack.last(), buffer, r, g, b, a, light);
        for (int i = 0; i < segments; i++) {
            float t0 = (float) i / segments;
            float t1 = (float) (i + 1) / segments;
            float y0 = Mth.sin(Mth.PI * (t0 - 0.5F));
            float y1 = Mth.sin(Mth.PI * (t1 - 0.5F));
            float ring0 = Mth.cos(Mth.PI * (t0 - 0.5F));
            float ring1 = Mth.cos(Mth.PI * (t1 - 0.5F));
            float top = Mth.lerp(t0, v0, v1);
            float bottom = Mth.lerp(t1, v0, v1);
            for (int j = 0; j < segments; j++) {
                float s0 = (float) j / segments;
                float s1 = (float) (j + 1) / segments;
                float cos0 = Mth.cos(Mth.TWO_PI * s0);
                float sin0 = Mth.sin(Mth.TWO_PI * s0);
                float cos1 = Mth.cos(Mth.TWO_PI * s1);
                float sin1 = Mth.sin(Mth.TWO_PI * s1);
                float left = Mth.lerp(s0, u0, u1);
                float right = Mth.lerp(s1, u0, u1);
                pen.surface(center, radius, cos0 * ring0, y0, sin0 * ring0, left, top);
                pen.surface(center, radius, cos0 * ring1, y1, sin0 * ring1, left, bottom);
                pen.surface(center, radius, cos1 * ring1, y1, sin1 * ring1, right, bottom);
                pen.surface(center, radius, cos1 * ring0, y0, sin1 * ring0, right, top);
            }
        }
    }

    public static void torus(PoseStack poseStack, VertexConsumer buffer, float majorRadius, float minorRadius, float sweep,
                             int majorSegments, int minorSegments, float r, float g, float b,
                             TextureAtlasSprite sprite, int light) {
        torus(poseStack, buffer, majorRadius, minorRadius, sweep, majorSegments, minorSegments, r, g, b,
                sprite.getU0(), sprite.getU1(), sprite.getV0(), sprite.getV1(), light);
    }

    public static void torus(PoseStack poseStack, VertexConsumer buffer, float majorRadius, float minorRadius, float sweep,
                             int majorSegments, int minorSegments, float r, float g, float b,
                             float u0, float u1, float v0, float v1, int light) {
        Pen pen = new Pen(poseStack.last(), buffer, r, g, b, 1.0F, light);
        for (int i = 0; i < majorSegments; i++) {
            float s0 = (float) i / majorSegments;
            float s1 = (float) (i + 1) / majorSegments;
            float cos0 = Mth.cos(s0 * sweep);
            float sin0 = Mth.sin(s0 * sweep);
            float cos1 = Mth.cos(s1 * sweep);
            float sin1 = Mth.sin(s1 * sweep);
            Vector3f center0 = new Vector3f(cos0 * majorRadius, 0.0F, sin0 * majorRadius);
            Vector3f center1 = new Vector3f(cos1 * majorRadius, 0.0F, sin1 * majorRadius);
            float left = Mth.lerp(s0, u0, u1);
            float right = Mth.lerp(s1, u0, u1);
            for (int j = 0; j < minorSegments; j++) {
                float t0 = (float) j / minorSegments;
                float t1 = (float) (j + 1) / minorSegments;
                float ring0 = Mth.cos(t0 * Mth.TWO_PI);
                float y0 = Mth.sin(t0 * Mth.TWO_PI);
                float ring1 = Mth.cos(t1 * Mth.TWO_PI);
                float y1 = Mth.sin(t1 * Mth.TWO_PI);
                float top = Mth.lerp(t0, v0, v1);
                float bottom = Mth.lerp(t1, v0, v1);
                pen.surface(center0, minorRadius, cos0 * ring0, y0, sin0 * ring0, left, top);
                pen.surface(center0, minorRadius, cos0 * ring1, y1, sin0 * ring1, left, bottom);
                pen.surface(center1, minorRadius, cos1 * ring1, y1, sin1 * ring1, right, bottom);
                pen.surface(center1, minorRadius, cos1 * ring0, y0, sin1 * ring0, right, top);
            }
        }
    }

    private record Pen(PoseStack.Pose pose, VertexConsumer buffer, float r, float g, float b, float a, int light) {

        private void surface(Vector3f center, float radius, float nx, float ny, float nz, float u, float v) {
            buffer.vertex(pose.pose(), center.x + nx * radius, center.y + ny * radius, center.z + nz * radius)
                    .color(r, g, b, a)
                    .uv(u, v)
                    .overlayCoords(OverlayTexture.NO_OVERLAY)
                    .uv2(light)
                    .normal(pose.normal(), nx, ny, nz)
                    .endVertex();
        }
    }

    public static void orbWithLightning(PoseStack poseStack, VertexConsumer buffer, Vector3f center, long tick, int seedOffset,
                                        float r, float g, float b, TextureAtlasSprite sprite) {
        sphere(poseStack, buffer, center, 0.1F, 24, r, g, b, 0.9F, sprite, LightTexture.FULL_BRIGHT);
        for (int i = 0; i < 5; i++) {
            RANDOM.setSeed(tick + i * 1337L + seedOffset);
            float length = 1.0F + RANDOM.nextFloat();
            float yaw = RANDOM.nextFloat() * Mth.TWO_PI;
            float pitch = (RANDOM.nextFloat() - 0.5F) * Mth.PI;
            Vector3f end = new Vector3f(Mth.cos(yaw) * Mth.cos(pitch), Mth.sin(pitch), Mth.sin(yaw) * Mth.cos(pitch))
                    .mul(length).add(center);
            lightning(poseStack, buffer, center, end, tick, i + seedOffset, r, g, b, sprite);
        }
    }

    public static void lightning(PoseStack poseStack, VertexConsumer buffer, Vector3f start, Vector3f end, float time, int index,
                                 float r, float g, float b, TextureAtlasSprite sprite) {
        RANDOM.setSeed((long) (index * 1000L + time * 0.4F));
        lightning(poseStack, buffer, start, end, RANDOM, 0.15F, 0.035F, r, g, b, 0.8F, sprite);
    }

    public static void lightning(PoseStack poseStack, VertexConsumer buffer, Vector3f start, Vector3f end, Random random,
                                 float deviation, float thickness, float r, float g, float b, float a, TextureAtlasSprite sprite) {
        Matrix4f pose = poseStack.last().pose();
        Vector3f current = start;
        for (int i = 1; i <= BOLT_SEGMENTS; i++) {
            Vector3f next = new Vector3f(start).lerp(end, (float) i / BOLT_SEGMENTS);
            if (i < BOLT_SEGMENTS) {
                next.add((random.nextFloat() - 0.5F) * deviation, (random.nextFloat() - 0.5F) * deviation,
                        (random.nextFloat() - 0.5F) * deviation);
            }
            prism(pose, buffer, current, next, thickness, r, g, b, a, sprite);
            current = next;
        }
    }

    private static void prism(Matrix4f pose, VertexConsumer buffer, Vector3f start, Vector3f end, float thickness,
                              float r, float g, float b, float a, TextureAtlasSprite sprite) {
        Vector3f direction = new Vector3f(end).sub(start);
        Vector3f up = new Vector3f(0.0F, 1.0F, 0.0F).cross(direction);
        if (up.lengthSquared() < 0.001F) {
            up.set(1.0F, 0.0F, 0.0F);
        }
        up.normalize().mul(thickness);
        Vector3f side = new Vector3f(up).cross(direction).normalize().mul(thickness);
        Vector3f[] corners = {
                new Vector3f(up).add(side), new Vector3f(up).sub(side),
                new Vector3f(up).negate().sub(side), new Vector3f(up).negate().add(side)
        };
        for (int i = 0; i < 4; i++) {
            Vector3f from = corners[i];
            Vector3f to = corners[(i + 1) % 4];
            prismVertex(pose, buffer, start, from, r, g, b, a, sprite.getU0(), sprite.getV0());
            prismVertex(pose, buffer, start, to, r, g, b, a, sprite.getU1(), sprite.getV0());
            prismVertex(pose, buffer, end, to, r, g, b, a, sprite.getU1(), sprite.getV1());
            prismVertex(pose, buffer, end, from, r, g, b, a, sprite.getU0(), sprite.getV1());
        }
    }

    private static void prismVertex(Matrix4f pose, VertexConsumer buffer, Vector3f point, Vector3f corner,
                                    float r, float g, float b, float a, float u, float v) {
        buffer.vertex(pose, point.x + corner.x, point.y + corner.y, point.z + corner.z)
                .color(r, g, b, a)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(0.0F, 1.0F, 0.0F)
                .endVertex();
    }

    public static void box(PoseStack poseStack, VertexConsumer buffer, float minX, float minY, float minZ,
                           float maxX, float maxY, float maxZ, float r, float g, float b, float bottomAlpha, float topAlpha,
                           TextureAtlasSprite sprite, int light) {
        BoxPen pen = new BoxPen(poseStack.last(), buffer, r, g, b, minY, bottomAlpha, maxY, topAlpha, sprite, light);

        pen.vertex(minX, false, minZ, false, false, 0, -1, 0);
        pen.vertex(maxX, false, minZ, true, false, 0, -1, 0);
        pen.vertex(maxX, false, maxZ, true, true, 0, -1, 0);
        pen.vertex(minX, false, maxZ, false, true, 0, -1, 0);

        pen.vertex(minX, true, maxZ, false, true, 0, 1, 0);
        pen.vertex(maxX, true, maxZ, true, true, 0, 1, 0);
        pen.vertex(maxX, true, minZ, true, false, 0, 1, 0);
        pen.vertex(minX, true, minZ, false, false, 0, 1, 0);

        pen.vertex(minX, true, minZ, false, true, 0, 0, -1);
        pen.vertex(maxX, true, minZ, true, true, 0, 0, -1);
        pen.vertex(maxX, false, minZ, true, false, 0, 0, -1);
        pen.vertex(minX, false, minZ, false, false, 0, 0, -1);

        pen.vertex(minX, false, maxZ, false, false, 0, 0, 1);
        pen.vertex(maxX, false, maxZ, true, false, 0, 0, 1);
        pen.vertex(maxX, true, maxZ, true, true, 0, 0, 1);
        pen.vertex(minX, true, maxZ, false, true, 0, 0, 1);

        pen.vertex(minX, true, maxZ, false, true, -1, 0, 0);
        pen.vertex(minX, true, minZ, true, true, -1, 0, 0);
        pen.vertex(minX, false, minZ, true, false, -1, 0, 0);
        pen.vertex(minX, false, maxZ, false, false, -1, 0, 0);

        pen.vertex(maxX, false, maxZ, false, false, 1, 0, 0);
        pen.vertex(maxX, false, minZ, true, false, 1, 0, 0);
        pen.vertex(maxX, true, minZ, true, true, 1, 0, 0);
        pen.vertex(maxX, true, maxZ, false, true, 1, 0, 0);
    }

    private record BoxPen(PoseStack.Pose pose, VertexConsumer buffer, float r, float g, float b, float minY, float bottomAlpha,
                          float maxY, float topAlpha, TextureAtlasSprite sprite, int light) {

        private void vertex(float x, boolean top, float z, boolean maxU, boolean maxV, float nx, float ny, float nz) {
            buffer.vertex(pose.pose(), x, top ? maxY : minY, z)
                    .color(r, g, b, top ? topAlpha : bottomAlpha)
                    .uv(maxU ? sprite.getU1() : sprite.getU0(), maxV ? sprite.getV1() : sprite.getV0())
                    .overlayCoords(OverlayTexture.NO_OVERLAY)
                    .uv2(light)
                    .normal(pose.normal(), nx, ny, nz)
                    .endVertex();
        }
    }

    public static void risingRings(PoseStack poseStack, MultiBufferSource buffers, Vector3f base, Direction direction,
                                   float travel, float distance, int count, float fadeZone, float fromRadius, float toRadius,
                                   float thickness, float[] fromColor, float[] toColor) {
        for (int i = 0; i < count; i++) {
            float current = (travel + i * (distance / count)) % distance;
            float alpha = Math.min(1.0F, Math.min(current, distance - current) / fadeZone);
            if (alpha <= 0.01F) {
                continue;
            }
            float progress = current / distance;
            float[] color = RenderMath.mix(fromColor, toColor, progress);
            RenderBufferHelper.renderRing(poseStack, buffers.getBuffer(GTRenderTypes.getLightRing()),
                    base.x + direction.getStepX() * current,
                    base.y + direction.getStepY() * current,
                    base.z + direction.getStepZ() * current,
                    Mth.lerp(progress, fromRadius, toRadius), thickness, 10, 20,
                    color[0], color[1], color[2], alpha, direction.getAxis());
        }
    }
}
