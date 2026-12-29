package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;

public record FadingVertexConsumer(VertexConsumer parent, float alpha) implements VertexConsumer {

    public static MultiBufferSource wrap(MultiBufferSource buffers, float alpha) {
        if (alpha >= 1.0F) {
            return buffers;
        }
        return renderType -> new FadingVertexConsumer(buffers.getBuffer(renderType), alpha);
    }

    public static VertexConsumer wrap(VertexConsumer buffer, float alpha) {
        return new FadingVertexConsumer(buffer, alpha);
    }

    @Override
    public VertexConsumer vertex(double x, double y, double z) {
        parent.vertex(x, y, z);
        return this;
    }

    @Override
    public VertexConsumer color(int r, int g, int b, int a) {
        parent.color(r, g, b, (int) (a * alpha));
        return this;
    }

    @Override
    public VertexConsumer uv(float u, float v) {
        parent.uv(u, v);
        return this;
    }

    @Override
    public VertexConsumer overlayCoords(int u, int v) {
        parent.overlayCoords(u, v);
        return this;
    }

    @Override
    public VertexConsumer uv2(int u, int v) {
        parent.uv2(u, v);
        return this;
    }

    @Override
    public VertexConsumer normal(float x, float y, float z) {
        parent.normal(x, y, z);
        return this;
    }

    @Override
    public void endVertex() {
        parent.endVertex();
    }

    @Override
    public void defaultColor(int r, int g, int b, int a) {
        parent.defaultColor(r, g, b, (int) (a * alpha));
    }

    @Override
    public void unsetDefaultColor() {
        parent.unsetDefaultColor();
    }
}
