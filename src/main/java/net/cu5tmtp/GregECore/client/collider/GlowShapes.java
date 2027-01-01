package net.cu5tmtp.GregECore.client.collider;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

final class GlowShapes {

    private static final int DISC_PARTS = 24;

    private GlowShapes() {
    }

    static void box(VertexConsumer buffer, Matrix4f pose, Vector3f center, float half, float red, float green,
                    float blue, float alpha) {
        for (int axis = 0; axis < 3; axis++) {
            for (int side = -1; side <= 1; side += 2) {
                for (int corner = 0; corner < 4; corner++) {
                    float first = corner == 0 || corner == 3 ? -half : half;
                    float second = corner < 2 ? -half * side : half * side;
                    float depth = half * side;
                    float x = axis == 0 ? depth : axis == 1 ? second : first;
                    float y = axis == 1 ? depth : axis == 2 ? second : first;
                    float z = axis == 2 ? depth : axis == 0 ? second : first;
                    buffer.vertex(pose, center.x + x, center.y + y, center.z + z).color(red, green, blue, alpha).endVertex();
                }
            }
        }
    }

    static void disc(VertexConsumer buffer, Matrix4f pose, Vector3f center, Vector3f right, Vector3f up, float radius,
                     float red, float green, float blue, float alpha) {
        for (int i = 0; i < DISC_PARTS; i++) {
            Vector3f from = onDisc(center, right, up, radius, i * Mth.TWO_PI / DISC_PARTS);
            Vector3f to = onDisc(center, right, up, radius, (i + 1) * Mth.TWO_PI / DISC_PARTS);
            buffer.vertex(pose, center.x, center.y, center.z).color(red, green, blue, alpha).endVertex();
            buffer.vertex(pose, from.x, from.y, from.z).color(red, green, blue, 0.0F).endVertex();
            buffer.vertex(pose, to.x, to.y, to.z).color(red, green, blue, 0.0F).endVertex();
            buffer.vertex(pose, center.x, center.y, center.z).color(red, green, blue, alpha).endVertex();
        }
    }

    private static Vector3f onDisc(Vector3f center, Vector3f right, Vector3f up, float radius, float angle) {
        float x = Mth.cos(angle) * radius;
        float y = Mth.sin(angle) * radius;
        return new Vector3f(center).add(right.x * x + up.x * y, right.y * x + up.y * y, right.z * x + up.z * y);
    }
}
