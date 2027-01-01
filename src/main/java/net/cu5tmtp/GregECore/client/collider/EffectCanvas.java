package net.cu5tmtp.GregECore.client.collider;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Shapes;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.List;
import java.util.Map;
import java.util.Random;

public final class EffectCanvas {

    public static final float[] ACCELERATION = {0.2F, 0.5F, 1.0F};

    private static final MultiBufferSource.BufferSource BUFFERS = MultiBufferSource.immediateWithBuffers(Map.of(
            ColliderRenderTypes.SOLID, new BufferBuilder(ColliderRenderTypes.SOLID.bufferSize()),
            ColliderRenderTypes.PAINT, new BufferBuilder(ColliderRenderTypes.PAINT.bufferSize()),
            ColliderRenderTypes.GLOW, new BufferBuilder(ColliderRenderTypes.GLOW.bufferSize())), new BufferBuilder(256));
    private static final RenderType[] ORDER = {ColliderRenderTypes.SOLID, ColliderRenderTypes.PAINT, ColliderRenderTypes.GLOW};
    private static final float HALO = 4.5F;
    private static final float HALO_STRENGTH = 0.32F;

    private final PoseStack poseStack;
    private final Matrix4f pose;
    private final Vec3 camera;
    private final Vector3f right;
    private final Vector3f up;
    private final VertexConsumer solid = BUFFERS.getBuffer(ColliderRenderTypes.SOLID);
    private final VertexConsumer paint = BUFFERS.getBuffer(ColliderRenderTypes.PAINT);
    private final VertexConsumer glow = BUFFERS.getBuffer(ColliderRenderTypes.GLOW);

    EffectCanvas(PoseStack poseStack, Camera camera) {
        this.poseStack = poseStack;
        this.pose = poseStack.last().pose();
        this.camera = camera.getPosition();
        this.right = new Vector3f(camera.getLeftVector()).negate();
        this.up = new Vector3f(camera.getUpVector());
    }

    void finish() {
        for (RenderType type : ORDER) {
            BUFFERS.endBatch(type);
        }
    }

    private Vector3f relative(Vec3 pos) {
        return pos.subtract(camera).toVector3f();
    }

    public void box(Vec3 center, float half, float[] color, float alpha) {
        GlowShapes.box(glow, pose, relative(center), half, color[0], color[1], color[2], alpha);
    }

    public void disc(Vec3 center, float radius, float[] color, float alpha) {
        GlowShapes.ring(glow, pose, relative(center), right, up, 0, radius, color, alpha, 0);
    }

    public void shell(Vec3 center, float radius, float width, float[] color, float alpha) {
        ring(center, right, up, radius, width, color, alpha);
    }

    public void wave(Vec3 center, Vec3 first, Vec3 second, float radius, float width, float[] color, float alpha) {
        ring(center, first.toVector3f(), second.toVector3f(), radius, width, color, alpha);
        ring(center, second.toVector3f(), first.toVector3f(), radius, width, color, alpha);
    }

    private void ring(Vec3 center, Vector3f first, Vector3f second, float radius, float width, float[] color, float alpha) {
        Vector3f middle = relative(center);
        GlowShapes.ring(glow, pose, middle, first, second, Math.max(0, radius - width), radius, color, 0, alpha);
        GlowShapes.ring(glow, pose, middle, first, second, radius, radius + width / 2, color, alpha, 0);
    }

    public void line(Vec3 from, Vec3 to, float width, float[] color, float fromAlpha, float toAlpha) {
        curve(List.of(from, to), width, color, fromAlpha, toAlpha);
    }

    public void curve(List<Vec3> points, float width, float[] color, float fromAlpha, float toAlpha) {
        ribbon(paint, points, width, color, fromAlpha, toAlpha, false);
        ribbon(glow, points, width * HALO, color, fromAlpha * HALO_STRENGTH, toAlpha * HALO_STRENGTH, true);
    }

    public void streak(Vec3 from, Vec3 to, float width, float[] color, float fromAlpha, float toAlpha) {
        ribbon(paint, List.of(from, to), width, color, fromAlpha, toAlpha, false);
    }

    private void ribbon(VertexConsumer buffer, List<Vec3> points, float width, float[] color, float fromAlpha, float toAlpha, boolean soft) {
        int last = points.size() - 1;
        Vector3f from = null;
        Vector3f fromSide = null;
        for (int i = 0; i <= last; i++) {
            Vector3f to = relative(points.get(i));
            Vec3 direction = points.get(Math.min(i + 1, last)).subtract(points.get(Math.max(i - 1, 0)));
            Vector3f toSide = GlowShapes.side(to, direction.toVector3f(), width);
            if (from != null) {
                GlowShapes.ribbon(buffer, pose, from, to, fromSide, toSide, color, Mth.lerp((i - 1F) / last, fromAlpha, toAlpha),
                        Mth.lerp((float) i / last, fromAlpha, toAlpha), soft);
            }
            from = to;
            fromSide = toSide;
        }
    }

    void bolt(Vec3 from, Vec3 to, Random random, float deviation, float[] color, float alpha) {
        Shapes.lightning(poseStack, glow, relative(from), relative(to), random, deviation, 0.03F, color[0], color[1], color[2], alpha,
                Minecraft.getInstance().getModelManager().getMissingModel().getParticleIcon());
    }

    void solid(Vec3 first, Vec3 second, Vec3 third, Vec3 fourth, float[] color, float alpha) {
        for (Vec3 corner : new Vec3[]{first, second, third, fourth}) {
            GlowShapes.vertex(solid, pose, relative(corner), color, alpha);
        }
    }

    void quads(Vec3 origin, float[] corners, float[] color, float alpha, boolean bright) {
        Vector3f base = relative(origin);
        VertexConsumer buffer = bright ? glow : paint;
        for (int i = 0; i < corners.length; i += 3) {
            buffer.vertex(pose, base.x + corners[i], base.y + corners[i + 1], base.z + corners[i + 2])
                    .color(color[0], color[1], color[2], alpha).endVertex();
        }
    }
}
