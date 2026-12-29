package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common;

import net.minecraft.util.Mth;

public final class RenderMath {

    private static final float FRAMES_PER_TICK = 3.0F;

    private RenderMath() {}

    public static float[] rgb(int color) {
        return new float[]{((color >> 16) & 0xFF) / 255.0F, ((color >> 8) & 0xFF) / 255.0F, (color & 0xFF) / 255.0F};
    }

    public static float[] mix(float[] from, float[] to, float t) {
        return new float[]{Mth.lerp(t, from[0], to[0]), Mth.lerp(t, from[1], to[1]), Mth.lerp(t, from[2], to[2])};
    }

    public static float smooth(float x) {
        float t = Mth.clamp(x, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    public static float ease(float perFrame, float ticks) {
        return 1.0F - (float) Math.pow(1.0F - perFrame, ticks * FRAMES_PER_TICK);
    }

    public static float hash(int seed) {
        int h = seed * 0x27d4eb2d;
        h ^= h >>> 15;
        h *= 0x165667b1;
        h ^= h >>> 13;
        return ((h & 0xFFFF) / 65535.0F) * 2.0F - 1.0F;
    }
}
