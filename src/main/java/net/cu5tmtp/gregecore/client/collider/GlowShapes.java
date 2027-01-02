package net.cu5tmtp.gregecore.client.collider;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

final class GlowShapes {

    private static final int ROUND_PARTS = 32;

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

    static void ring(VertexConsumer buffer, Matrix4f pose, Vector3f center, Vector3f right, Vector3f up, float inner,
                     float outer, float[] color, float innerAlpha, float outerAlpha) {
        for (int i = 0; i < ROUND_PARTS; i++) {
            float from = i * Mth.TWO_PI / ROUND_PARTS;
            float to = (i + 1) * Mth.TWO_PI / ROUND_PARTS;
            vertex(buffer, pose, around(center, right, up, inner, from), color, innerAlpha);
            vertex(buffer, pose, around(center, right, up, outer, from), color, outerAlpha);
            vertex(buffer, pose, around(center, right, up, outer, to), color, outerAlpha);
            vertex(buffer, pose, around(center, right, up, inner, to), color, innerAlpha);
        }
    }

    static Vector3f side(Vector3f pos, Vector3f direction, float width) {
        Vector3f side = new Vector3f(direction).cross(pos);
        return side.lengthSquared() < 1.0E-8F ? side.zero() : side.normalize(width / 2);
    }

    static void ribbon(VertexConsumer buffer, Matrix4f pose, Vector3f from, Vector3f to, Vector3f fromSide, Vector3f toSide,
                       float[] color, float fromAlpha, float toAlpha, boolean soft) {
        if (soft) {
            strip(buffer, pose, from, to, fromSide, toSide, 1, 0, color, 0, fromAlpha, 0, toAlpha);
            strip(buffer, pose, from, to, fromSide, toSide, 0, -1, color, fromAlpha, 0, toAlpha, 0);
        } else {
            strip(buffer, pose, from, to, fromSide, toSide, 1, -1, color, fromAlpha, fromAlpha, toAlpha, toAlpha);
        }
    }

    private static void strip(VertexConsumer buffer, Matrix4f pose, Vector3f from, Vector3f to, Vector3f fromSide, Vector3f toSide,
                              float left, float right, float[] color, float fromLeft, float fromRight, float toLeft, float toRight) {
        vertex(buffer, pose, new Vector3f(fromSide).mul(left).add(from), color, fromLeft);
        vertex(buffer, pose, new Vector3f(fromSide).mul(right).add(from), color, fromRight);
        vertex(buffer, pose, new Vector3f(toSide).mul(right).add(to), color, toRight);
        vertex(buffer, pose, new Vector3f(toSide).mul(left).add(to), color, toLeft);
    }

    static void vertex(VertexConsumer buffer, Matrix4f pose, Vector3f pos, float[] color, float alpha) {
        buffer.vertex(pose, pos.x, pos.y, pos.z).color(color[0], color[1], color[2], alpha).endVertex();
    }

    private static Vector3f around(Vector3f center, Vector3f right, Vector3f up, float radius, float angle) {
        float x = Mth.cos(angle) * radius;
        float y = Mth.sin(angle) * radius;
        return new Vector3f(center).add(right.x * x + up.x * y, right.y * x + up.y * y, right.z * x + up.z * y);
    }
}
