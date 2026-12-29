package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common;

import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public abstract class LocalRender<T extends WorkableElectricMultiblockMachine, S extends LocalRender<T, S>> extends GregERender<T, S> {

    private final int tubeSides;
    private final int sphereLatitudes;
    private final int sphereLongitudes;

    protected Matrix4f pose;
    protected Matrix3f normal;
    protected float whiteU;
    protected float whiteV;
    protected int metalLight = FULL_BRIGHT;

    protected LocalRender(double reach, int tubeSides, int sphereLatitudes, int sphereLongitudes) {
        super(reach);
        this.tubeSides = tubeSides;
        this.sphereLatitudes = sphereLatitudes;
        this.sphereLongitudes = sphereLongitudes;
    }

    protected void usePose(PoseStack poseStack) {
        TextureAtlasSprite white = sprite(WHITE_CONCRETE);
        whiteU = white.getU(8.0D);
        whiteV = white.getV(8.0D);
        pose = poseStack.last().pose();
        normal = poseStack.last().normal();
    }

    protected void box(VertexConsumer solid, Matrix4f frame, float x, float y, float z, float hx, float hy, float hz, float[] color) {
        for (Direction direction : Direction.values()) {
            Vector3f n = direction.step();
            Vector3f u = direction.getAxis() == Direction.Axis.Y ? new Vector3f(1.0F, 0.0F, 0.0F) : new Vector3f(0.0F, 1.0F, 0.0F);
            Vector3f v = new Vector3f(n).cross(u);
            Vector3f[] corners = new Vector3f[4];
            for (int i = 0; i < 4; i++) {
                float su = i == 0 || i == 3 ? -1.0F : 1.0F;
                float sv = i < 2 ? -1.0F : 1.0F;
                corners[i] = new Vector3f(x + (n.x + u.x * su + v.x * sv) * hx,
                        y + (n.y + u.y * su + v.y * sv) * hy,
                        z + (n.z + u.z * su + v.z * sv) * hz);
            }
            face(solid, frame, corners[0], corners[1], corners[2], corners[3], n, color);
        }
    }

    protected void face(VertexConsumer solid, Matrix4f frame, Vector3f a, Vector3f b, Vector3f c, Vector3f d,
                        Vector3f faceNormal, float[] color) {
        Vector3f n = frame.transformDirection(faceNormal, new Vector3f());
        solidVertex(solid, frame.transformPosition(a), n, color, whiteU, whiteV, metalLight);
        solidVertex(solid, frame.transformPosition(b), n, color, whiteU, whiteV, metalLight);
        solidVertex(solid, frame.transformPosition(c), n, color, whiteU, whiteV, metalLight);
        solidVertex(solid, frame.transformPosition(d), n, color, whiteU, whiteV, metalLight);
    }

    protected void solidVertex(VertexConsumer solid, Vector3f p, Vector3f n, float[] color, float u, float v, int light) {
        solid.vertex(pose, p.x, p.y, p.z)
                .color(color[0], color[1], color[2], 1.0F)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light)
                .normal(normal, n.x, n.y, n.z)
                .endVertex();
    }

    protected void tube(VertexConsumer glow, Vector3f from, Vector3f to, float fromRadius, float toRadius, float[] color, float alpha) {
        Vector3f direction = new Vector3f(to).sub(from);
        if (alpha <= 0.0F || direction.lengthSquared() < 1.0E-8F) {
            return;
        }
        direction.normalize();
        Vector3f reference = Math.abs(direction.y) < 0.9F ? new Vector3f(0.0F, 1.0F, 0.0F) : new Vector3f(1.0F, 0.0F, 0.0F);
        Vector3f u = new Vector3f(direction).cross(reference).normalize();
        Vector3f v = new Vector3f(direction).cross(u).normalize();
        for (int i = 0; i < tubeSides; i++) {
            float a0 = i * Mth.TWO_PI / tubeSides;
            float a1 = (i + 1) * Mth.TWO_PI / tubeSides;
            tubePoint(glow, from, u, v, a0, fromRadius, color, alpha);
            tubePoint(glow, from, u, v, a1, fromRadius, color, alpha);
            tubePoint(glow, to, u, v, a1, toRadius, color, alpha);
            tubePoint(glow, to, u, v, a0, toRadius, color, alpha);
        }
    }

    private void tubePoint(VertexConsumer glow, Vector3f center, Vector3f u, Vector3f v, float angle, float radius, float[] color, float alpha) {
        float c = Mth.cos(angle) * radius;
        float s = Mth.sin(angle) * radius;
        glowVertex(glow, center.x + u.x * c + v.x * s, center.y + u.y * c + v.y * s, center.z + u.z * c + v.z * s, color, alpha);
    }

    protected void sphere(VertexConsumer glow, Vector3f center, float radius, float[] color, float alpha) {
        if (alpha <= 0.0F) {
            return;
        }
        for (int i = 0; i < sphereLatitudes; i++) {
            float lat0 = Mth.PI * ((float) i / sphereLatitudes - 0.5F);
            float lat1 = Mth.PI * ((float) (i + 1) / sphereLatitudes - 0.5F);
            for (int j = 0; j < sphereLongitudes; j++) {
                float lng0 = Mth.TWO_PI * j / sphereLongitudes;
                float lng1 = Mth.TWO_PI * (j + 1) / sphereLongitudes;
                spherePoint(glow, center, radius, lng0, lat0, color, alpha);
                spherePoint(glow, center, radius, lng0, lat1, color, alpha);
                spherePoint(glow, center, radius, lng1, lat1, color, alpha);
                spherePoint(glow, center, radius, lng1, lat0, color, alpha);
            }
        }
    }

    private void spherePoint(VertexConsumer glow, Vector3f center, float radius, float lng, float lat, float[] color, float alpha) {
        float c = Mth.cos(lat) * radius;
        glowVertex(glow, center.x + Mth.cos(lng) * c, center.y + Mth.sin(lat) * radius, center.z + Mth.sin(lng) * c, color, alpha);
    }

    protected void glowPoint(VertexConsumer glow, Vector3f p, float[] color, float alpha) {
        glowVertex(glow, p.x, p.y, p.z, color, alpha);
    }

    protected void glowVertex(VertexConsumer glow, float x, float y, float z, float[] color, float alpha) {
        glowVertex(glow, x, y, z, color, alpha, whiteU, whiteV);
    }

    protected void glowVertex(VertexConsumer glow, float x, float y, float z, float[] color, float alpha, float u, float v) {
        glow.vertex(pose, x, y, z)
                .color(color[0], color[1], color[2], Mth.clamp(alpha, 0.0F, 1.0F))
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(FULL_BRIGHT)
                .normal(normal, 0.0F, 1.0F, 0.0F)
                .endVertex();
    }
}
