package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.api.pattern.util.RelativeDirection;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.Codec;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.ArsFulguris;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@SuppressWarnings("removal")
public class ArsFulgurisRender extends DynamicRender<ArsFulguris, ArsFulgurisRender> {

    public static final Codec<ArsFulgurisRender> CODEC = Codec.unit(new ArsFulgurisRender());
    public static final DynamicRenderType<ArsFulguris, ArsFulgurisRender> TYPE = new DynamicRenderType<>(ArsFulgurisRender.CODEC);

    private static final int FULL_BRIGHT = 15728880;
    private static final float CYCLE = 40.0F;
    private static final float CHARGE_END = 0.4F;
    private static final float STREAM_END = 0.75F;

    private static final Vector3f STAR = new Vector3f(0.0F, 20.0F, 11.0F);
    private static final Vector3f TIP = new Vector3f(0.0F, 12.5F, 11.0F);
    private static final Vector3f[] SUPPORTS = {
            new Vector3f(0.0F, 10.0F, 2.0F),
            new Vector3f(0.0F, 10.0F, 20.0F),
            new Vector3f(-9.0F, 10.0F, 11.0F),
            new Vector3f(9.0F, 10.0F, 11.0F)
    };

    private static final float[] STAR_RADIUS = {0.9F, 1.1F, 1.3F, 1.5F};
    private static final float[][] CORE_COLOR = {
            rgb(0xFFE08A),
            rgb(0xFFF8EE),
            rgb(0xC8D8FF),
            rgb(0x8FA8FF)
    };
    private static final float[][] GLOW_COLOR = {
            rgb(0xFFB347),
            rgb(0xFFE6B0),
            rgb(0x6F8FFF),
            rgb(0x3A4CFF)
    };
    private static final float[][] STREAM_COLOR = {
            rgb(0xFFC060),
            rgb(0xFFF2D0),
            rgb(0xA8C0FF),
            rgb(0x7B8CFF)
    };
    private static final float[][] RING_COLOR = {
            rgb(0x8A8A8A),
            rgb(0x8A8A8A),
            rgb(0x555555),
            rgb(0x2A2A2A)
    };

    private static TextureAtlasSprite WHITE_SPRITE;

    private Matrix4f pose;
    private Matrix3f normal;
    private float glowU;
    private float glowV;
    private final Vector3f camera = new Vector3f();
    private float hotCentre;

    private static float[] rgb(int color) {
        return new float[]{((color >> 16) & 0xFF) / 255.0F, ((color >> 8) & 0xFF) / 255.0F, (color & 0xFF) / 255.0F};
    }

    public ArsFulgurisRender() {}

    @Override
    public DynamicRenderType<ArsFulguris, ArsFulgurisRender> getType() {
        return TYPE;
    }

    @Override
    public boolean shouldRender(ArsFulguris machine, Vec3 cameraPos) {
        return machine.isFormed();
    }

    @Override
    public void render(ArsFulguris machine, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        if (WHITE_SPRITE == null) {
            WHITE_SPRITE = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                    .apply(new ResourceLocation("minecraft:block/white_concrete"));
        }
        glowU = WHITE_SPRITE.getU(8.0D);
        glowV = WHITE_SPRITE.getV(8.0D);

        int tier = Mth.clamp(machine.getDisplayTier(), 0, 3);
        boolean working = machine.getRecipeLogic().isWorking();
        float time = machine.getOffsetTimer() + partialTick;
        float phase = (time % CYCLE) / CYCLE;
        int cycle = (int) Math.floor(time / CYCLE);

        float charge = 0.0F;
        float stream = 0.0F;
        float strike = -1.0F;
        if (working) {
            if (phase < CHARGE_END) {
                charge = phase / CHARGE_END;
            } else if (phase < STREAM_END) {
                charge = 1.0F;
                stream = (phase - CHARGE_END) / (STREAM_END - CHARGE_END);
            } else {
                strike = (phase - STREAM_END) / (1.0F - STREAM_END);
                charge = 1.0F - strike;
            }
        }

        var front = machine.getFrontFacing();
        var upwards = machine.getUpwardsFacing();
        var flipped = machine.isFlipped();
        Direction right = RelativeDirection.RIGHT.getRelative(front, upwards, flipped);
        Direction up = RelativeDirection.UP.getRelative(front, upwards, flipped);
        Direction back = RelativeDirection.BACK.getRelative(front, upwards, flipped);

        poseStack.pushPose();
        poseStack.mulPoseMatrix(new Matrix4f(
                right.getStepX(), right.getStepY(), right.getStepZ(), 0.0F,
                up.getStepX(), up.getStepY(), up.getStepZ(), 0.0F,
                back.getStepX(), back.getStepY(), back.getStepZ(), 0.0F,
                0.5F, 0.5F, 0.5F, 1.0F));
        pose = poseStack.last().pose();
        normal = poseStack.last().normal();

        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double dx = cam.x - (machine.getPos().getX() + 0.5D);
        double dy = cam.y - (machine.getPos().getY() + 0.5D);
        double dz = cam.z - (machine.getPos().getZ() + 0.5D);
        camera.set((float) (dx * right.getStepX() + dy * right.getStepY() + dz * right.getStepZ()),
                (float) (dx * up.getStepX() + dy * up.getStepY() + dz * up.getStepZ()),
                (float) (dx * back.getStepX() + dy * back.getStepY() + dz * back.getStepZ()));
        hotCentre = tier == 3 ? 0.9F : 0.0F;

        int supports = Math.min(SUPPORTS.length, tier + 1);
        float radius = STAR_RADIUS[tier] * (1.0F + 0.04F * Mth.sin(time * 0.15F)) * (1.0F + 0.2F * Mth.sin(charge * Mth.HALF_PI));

        VertexConsumer core = buffer.getBuffer(RenderType.cutout());
        float[] coreColor = CORE_COLOR[tier];
        float brighten = 0.85F + 0.15F * charge;
        float coreR = Math.min(1.0F, coreColor[0] * brighten);
        float coreG = Math.min(1.0F, coreColor[1] * brighten);
        float coreB = Math.min(1.0F, coreColor[2] * brighten);
        renderTexturedSphere(core, STAR, radius, WHITE_SPRITE, coreR, coreG, coreB);
        float[] supportRadius = new float[supports];
        for (int i = 0; i < supports; i++) {
            supportRadius[i] = (0.4F + 0.07F * tier) * (1.0F + 0.08F * Mth.sin(time * 0.2F + i * 1.6F));
            renderTexturedSphere(core, SUPPORTS[i], supportRadius[i], WHITE_SPRITE, coreR, coreG, coreB);
        }
        renderRings(core, tier, time, RING_COLOR[tier]);

        VertexConsumer glow = buffer.getBuffer(RenderType.entityTranslucentEmissive(InventoryMenu.BLOCK_ATLAS));
        float[] glowColor = GLOW_COLOR[tier];
        for (int i = 0; i < supports; i++) {
            renderGlowSphere(glow, SUPPORTS[i], supportRadius[i] * 1.4F, glowColor, 0.2F + 0.15F * charge);
            if (tier == 3) {
                renderGlowSphere(glow, SUPPORTS[i], supportRadius[i] * 1.9F, glowColor, 0.08F + 0.06F * charge);
            }
        }
        renderGlowSphere(glow, STAR, radius * 1.25F, glowColor, 0.2F + 0.2F * charge);
        if (tier == 3) {
            float corona = 0.5F + 0.5F * Mth.sin(time * 0.1F);
            renderGlowSphere(glow, STAR, radius * (1.55F + 0.1F * corona), glowColor, 0.12F + 0.08F * charge);
            renderGlowSphere(glow, STAR, radius * (1.9F + 0.15F * corona), glowColor, 0.06F + 0.05F * charge);
        }
        if (tier >= 2) {
            renderFlares(glow, radius, time, glowColor, tier);
        }

        if (working) {
            float[] streamColor = STREAM_COLOR[tier];
            Vector3f start = new Vector3f(STAR).add(0.0F, -radius, 0.0F);
            float head = strike >= 0.0F ? 1.0F : smooth(stream);
            float alpha = strike >= 0.0F ? 1.0F - strike : (stream > 0.0F ? 1.0F : 0.0F);
            if (alpha > 0.0F) {
                renderStream(glow, tier, start, head, alpha, time, streamColor);
            }
            if (tier >= 2) {
                float heat = strike >= 0.0F ? 1.0F - strike * 0.5F : stream;
                renderAnvilGlow(glow, 0.12F + 0.3F * heat);
            }
            float feed = strike >= 0.0F ? 0.0F : charge;
            if (feed > 0.0F) {
                float feedWidth = 0.03F + 0.02F * tier;
                for (int i = 0; i < supports; i++) {
                    Vector3f support = SUPPORTS[i];
                    renderTube(glow, support, STAR, feedWidth, feedWidth * 1.5F, streamColor, (0.35F + 0.15F * tier) * feed);
                    renderTube(glow, support, STAR, feedWidth * 3.0F, feedWidth * 4.0F, glowColor, 0.12F * feed);
                }
            }
            if (tier == 3) {
                float arc = strike >= 0.0F ? 1.0F - strike : stream;
                if (arc > 0.0F) {
                    for (int i = 0; i < supports; i++) {
                        renderLightning(glow, SUPPORTS[i], TIP, (int) (time / 2.0F) * 31 + i * 7919, streamColor, arc);
                    }
                }
            }
            if (strike >= 0.0F) {
                renderStrike(glow, tier, strike, cycle, streamColor);
            }
        }

        poseStack.popPose();
    }

    private static float smooth(float x) {
        return x * x * (3.0F - 2.0F * x);
    }

    private static float hash(int seed) {
        int h = seed * 0x27d4eb2d;
        h ^= h >>> 15;
        h *= 0x165667b1;
        h ^= h >>> 13;
        return ((h & 0xFFFF) / 65535.0F) * 2.0F - 1.0F;
    }

    private void renderStream(VertexConsumer glow, int tier, Vector3f start, float head, float alpha, float time, float[] color) {
        Vector3f end = lerp(start, TIP, head);
        switch (tier) {
            case 0 -> {
                float flicker = 0.05F + 0.02F * hash((int) time);
                renderTube(glow, start, end, flicker, flicker, color, 0.85F * alpha);
                renderTube(glow, start, end, flicker * 2.5F, flicker * 2.5F, color, 0.2F * alpha);
            }
            case 1 -> {
                renderTube(glow, start, end, 0.1F, 0.1F, color, 0.85F * alpha);
                renderTube(glow, start, end, 0.25F, 0.25F, color, 0.2F * alpha);
                renderHelix(glow, start, head, 2, 0.3F, 0.12F, 4.0F, time * 0.3F, color, 0.7F * alpha);
            }
            case 2 -> {
                renderTube(glow, start, end, 0.05F, 0.05F, color, 0.9F * alpha);
                renderHelix(glow, start, head, 3, 0.6F, 0.0F, 3.0F, time * 0.25F, color, 0.85F * alpha);
                renderTube(glow, start, end, 0.3F, 0.15F, color, 0.12F * alpha);
            }
            default -> {
                renderTube(glow, start, end, 0.14F, 0.14F, color, 0.9F * alpha);
                renderTube(glow, start, end, 0.35F, 0.35F, color, 0.2F * alpha);
                renderHelix(glow, start, head, 3, 0.5F, 0.0F, 3.0F, time * -0.3F, color, 0.6F * alpha);
            }
        }
    }

    private void renderHelix(VertexConsumer glow, Vector3f start, float head, int strands, float startRadius, float endRadius,
                             float turns, float spin, float[] color, float alpha) {
        int segments = 24;
        for (int k = 0; k < strands; k++) {
            float offset = k * Mth.TWO_PI / strands;
            Vector3f previous = null;
            for (int i = 0; i <= segments; i++) {
                float s = head * i / segments;
                float r = Mth.lerp(s, startRadius, endRadius);
                float angle = offset + s * turns * Mth.TWO_PI + spin;
                Vector3f axis = lerp(start, TIP, s);
                Vector3f point = new Vector3f(axis.x + Mth.cos(angle) * r, axis.y, axis.z + Mth.sin(angle) * r);
                if (previous != null) {
                    renderTube(glow, previous, point, 0.06F, 0.06F, color, alpha);
                }
                previous = point;
            }
        }
    }

    private void renderLightning(VertexConsumer glow, Vector3f from, Vector3f to, int seed, float[] color, float alpha) {
        int segments = 8;
        Vector3f previous = new Vector3f(from);
        for (int i = 1; i <= segments; i++) {
            float s = (float) i / segments;
            Vector3f point = lerp(from, to, s);
            if (i < segments) {
                float jitter = 0.45F * Mth.sin(s * Mth.PI);
                point.add(hash(seed + i * 3) * jitter, hash(seed + i * 3 + 1) * jitter, hash(seed + i * 3 + 2) * jitter);
            }
            renderTube(glow, previous, point, 0.05F, 0.05F, color, 0.9F * alpha);
            renderTube(glow, previous, point, 0.16F, 0.16F, color, 0.18F * alpha);
            previous = point;
        }
    }

    private void renderFlares(VertexConsumer glow, float radius, float time, float[] color, int tier) {
        int count = tier == 3 ? 7 : 5;
        for (int i = 0; i < count; i++) {
            float yaw = i * Mth.TWO_PI / count + time * 0.01F;
            float pitch = 0.6F * Mth.sin(time * 0.02F + i * 1.7F);
            Vector3f dir = new Vector3f(Mth.cos(yaw) * Mth.cos(pitch), Mth.sin(pitch), Mth.sin(yaw) * Mth.cos(pitch));
            float length = radius * (0.4F + 0.5F * Math.abs(Mth.sin(time * 0.08F + i * 2.3F)));
            Vector3f base = new Vector3f(dir).mul(radius * 0.9F).add(STAR);
            Vector3f tip = new Vector3f(dir).mul(radius + length).add(STAR);
            renderTube(glow, base, tip, 0.2F, 0.0F, color, 0.55F);
        }
    }

    private void renderRings(VertexConsumer glow, int tier, float time, float[] color) {
        float[] radii = {2.3F, 2.9F, 3.5F};
        float[] tilts = {0.5F, 1.0F, 1.35F};
        float[] speeds = {0.03F, -0.022F, 0.016F};
        int rings = Math.min(tier, 3);
        for (int i = 0; i < rings; i++) {
            renderRing(glow, radii[i], tilts[i], time * speeds[i] + i * 2.1F, color);
        }
    }

    private void renderRing(VertexConsumer buffer, float ringRadius, float tilt, float spin, float[] color) {
        int majorSegments = 48;
        int minorSegments = 12;
        float minorRadius = 0.12F;
        float cosSpin = Mth.cos(spin);
        float sinSpin = Mth.sin(spin);
        Vector3f a = new Vector3f(cosSpin, 0.0F, -sinSpin);
        Vector3f b = new Vector3f(Mth.cos(tilt) * sinSpin, Mth.sin(tilt), Mth.cos(tilt) * cosSpin);
        Vector3f n = new Vector3f(a).cross(b).normalize();
        for (int i = 0; i < majorSegments; i++) {
            float theta0 = i * Mth.TWO_PI / majorSegments;
            float theta1 = (i + 1) * Mth.TWO_PI / majorSegments;
            for (int j = 0; j < minorSegments; j++) {
                float phi0 = j * Mth.TWO_PI / minorSegments;
                float phi1 = (j + 1) * Mth.TWO_PI / minorSegments;
                Vector3f p00 = torusPoint(a, b, n, ringRadius, minorRadius, theta0, phi0);
                Vector3f p01 = torusPoint(a, b, n, ringRadius, minorRadius, theta0, phi1);
                Vector3f p11 = torusPoint(a, b, n, ringRadius, minorRadius, theta1, phi1);
                Vector3f p10 = torusPoint(a, b, n, ringRadius, minorRadius, theta1, phi0);
                quad(buffer, p00.x, p00.y, p00.z, p01.x, p01.y, p01.z, p11.x, p11.y, p11.z, p10.x, p10.y, p10.z, color, 1.0F);
                quad(buffer, p10.x, p10.y, p10.z, p11.x, p11.y, p11.z, p01.x, p01.y, p01.z, p00.x, p00.y, p00.z, color, 1.0F);
            }
        }
    }

    private static Vector3f torusPoint(Vector3f a, Vector3f b, Vector3f n, float majorRadius, float minorRadius,
                                       float theta, float phi) {
        float distance = majorRadius + minorRadius * Mth.cos(phi);
        float cosTheta = Mth.cos(theta);
        float sinTheta = Mth.sin(theta);
        return new Vector3f(
                STAR.x + (a.x * cosTheta + b.x * sinTheta) * distance + n.x * minorRadius * Mth.sin(phi),
                STAR.y + (a.y * cosTheta + b.y * sinTheta) * distance + n.y * minorRadius * Mth.sin(phi),
                STAR.z + (a.z * cosTheta + b.z * sinTheta) * distance + n.z * minorRadius * Mth.sin(phi));
    }

    private void renderStrike(VertexConsumer glow, int tier, float strike, int cycle, float[] color) {
        float fade = 1.0F - strike;
        renderGlowSphere(glow, TIP, 0.3F + 1.2F * strike, color, 0.8F * fade);
        renderGlowSphere(glow, TIP, 0.15F + 0.5F * strike, new float[]{1.0F, 1.0F, 1.0F}, 0.9F * fade);
        int sparks = 8 + tier * 4;
        for (int i = 0; i < sparks; i++) {
            int seed = cycle * 977 + i * 131;
            float yaw = (hash(seed) + 1.0F) * Mth.PI;
            float pitch = 0.15F + 0.6F * (hash(seed + 1) + 1.0F) * 0.5F;
            float speed = 1.5F + (hash(seed + 2) + 1.0F);
            Vector3f dir = new Vector3f(Mth.cos(yaw) * Mth.cos(pitch), Mth.sin(pitch), Mth.sin(yaw) * Mth.cos(pitch));
            float distance = speed * strike;
            Vector3f from = new Vector3f(dir).mul(distance).add(TIP);
            Vector3f to = new Vector3f(dir).mul(distance + 0.35F).add(TIP);
            to.y -= strike * strike * 0.8F;
            renderTube(glow, from, to, 0.04F, 0.02F, color, fade);
        }
        if (tier == 3) {
            renderShockwave(glow, 0.5F + 6.0F * strike, 0.35F, color, 0.7F * fade);
        }
    }

    private void renderShockwave(VertexConsumer glow, float ringRadius, float width, float[] color, float alpha) {
        int segments = 48;
        float y = TIP.y + 0.05F;
        float inner = Math.max(0.0F, ringRadius - width);
        for (int i = 0; i < segments; i++) {
            float a0 = i * Mth.TWO_PI / segments;
            float a1 = (i + 1) * Mth.TWO_PI / segments;
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0), c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            vertex(glow, TIP.x + c0 * inner, y, TIP.z + s0 * inner, color, 0.0F);
            vertex(glow, TIP.x + c0 * ringRadius, y, TIP.z + s0 * ringRadius, color, alpha);
            vertex(glow, TIP.x + c1 * ringRadius, y, TIP.z + s1 * ringRadius, color, alpha);
            vertex(glow, TIP.x + c1 * inner, y, TIP.z + s1 * inner, color, 0.0F);
        }
    }

    private void renderAnvilGlow(VertexConsumer glow, float alpha) {
        float[] color = {1.0F, 0.45F, 0.1F};
        float x0 = -0.53F, x1 = 0.53F, y0 = 10.47F, y1 = 12.53F, z0 = 10.47F, z1 = 11.53F;
        quad(glow, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, color, alpha);
        quad(glow, x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0, color, alpha);
        quad(glow, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, color, alpha);
        quad(glow, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, color, alpha);
        quad(glow, x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0, color, alpha);
    }

    private void quad(VertexConsumer glow, float ax, float ay, float az, float bx, float by, float bz,
                      float cx, float cy, float cz, float dx, float dy, float dz, float[] color, float alpha) {
        vertex(glow, ax, ay, az, color, alpha);
        vertex(glow, bx, by, bz, color, alpha);
        vertex(glow, cx, cy, cz, color, alpha);
        vertex(glow, dx, dy, dz, color, alpha);
    }

    private void renderTube(VertexConsumer glow, Vector3f from, Vector3f to, float fromRadius, float toRadius,
                            float[] color, float alpha) {
        Vector3f dir = new Vector3f(to).sub(from);
        if (dir.lengthSquared() < 1.0E-6F || alpha <= 0.0F) {
            return;
        }
        dir.normalize();
        Vector3f reference = Math.abs(dir.y) < 0.9F ? new Vector3f(0.0F, 1.0F, 0.0F) : new Vector3f(1.0F, 0.0F, 0.0F);
        Vector3f u = new Vector3f(dir).cross(reference).normalize();
        Vector3f v = new Vector3f(dir).cross(u).normalize();
        int sides = 4;
        for (int i = 0; i < sides; i++) {
            float a0 = i * Mth.TWO_PI / sides;
            float a1 = (i + 1) * Mth.TWO_PI / sides;
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0), c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            vertex(glow, from.x + (u.x * c0 + v.x * s0) * fromRadius, from.y + (u.y * c0 + v.y * s0) * fromRadius,
                    from.z + (u.z * c0 + v.z * s0) * fromRadius, color, alpha);
            vertex(glow, from.x + (u.x * c1 + v.x * s1) * fromRadius, from.y + (u.y * c1 + v.y * s1) * fromRadius,
                    from.z + (u.z * c1 + v.z * s1) * fromRadius, color, alpha);
            vertex(glow, to.x + (u.x * c1 + v.x * s1) * toRadius, to.y + (u.y * c1 + v.y * s1) * toRadius,
                    to.z + (u.z * c1 + v.z * s1) * toRadius, color, alpha);
            vertex(glow, to.x + (u.x * c0 + v.x * s0) * toRadius, to.y + (u.y * c0 + v.y * s0) * toRadius,
                    to.z + (u.z * c0 + v.z * s0) * toRadius, color, alpha);
        }
    }

    private void renderGlowSphere(VertexConsumer glow, Vector3f center, float radius, float[] color, float alpha) {
        if (alpha <= 0.0F) {
            return;
        }
        int latitudes = 12;
        int longitudes = 16;
        for (int i = 0; i < latitudes; i++) {
            float lat0 = Mth.PI * (-0.5F + (float) i / latitudes);
            float lat1 = Mth.PI * (-0.5F + (float) (i + 1) / latitudes);
            for (int j = 0; j < longitudes; j++) {
                float lng0 = Mth.TWO_PI * j / longitudes;
                float lng1 = Mth.TWO_PI * (j + 1) / longitudes;
                sphereVertex(glow, center, radius, lng0, lat0, color, alpha);
                sphereVertex(glow, center, radius, lng0, lat1, color, alpha);
                sphereVertex(glow, center, radius, lng1, lat1, color, alpha);
                sphereVertex(glow, center, radius, lng1, lat0, color, alpha);
            }
        }
    }

    private void sphereVertex(VertexConsumer glow, Vector3f center, float radius, float lng, float lat, float[] color, float alpha) {
        float cosLat = Mth.cos(lat);
        vertex(glow, center.x + Mth.cos(lng) * cosLat * radius, center.y + Mth.sin(lat) * radius,
                center.z + Mth.sin(lng) * cosLat * radius, color, alpha);
    }

    private void renderTexturedSphere(VertexConsumer buffer, Vector3f center, float radius, TextureAtlasSprite sprite,
                                      float r, float g, float b) {
        int latitudes = 20;
        int longitudes = 20;
        for (int i = 0; i < latitudes; i++) {
            float f0 = (float) i / latitudes;
            float f1 = (float) (i + 1) / latitudes;
            float lat0 = Mth.PI * (-0.5F + f0);
            float lat1 = Mth.PI * (-0.5F + f1);
            float v0 = sprite.getV(f0 * 16.0F);
            float v1 = sprite.getV(f1 * 16.0F);
            for (int j = 0; j < longitudes; j++) {
                float g0 = (float) j / longitudes;
                float g1 = (float) (j + 1) / longitudes;
                float lng0 = Mth.TWO_PI * g0;
                float lng1 = Mth.TWO_PI * g1;
                float u0 = sprite.getU(g0 * 16.0F);
                float u1 = sprite.getU(g1 * 16.0F);
                texturedVertex(buffer, center, radius, lng0, lat0, u0, v0, r, g, b);
                texturedVertex(buffer, center, radius, lng0, lat1, u0, v1, r, g, b);
                texturedVertex(buffer, center, radius, lng1, lat1, u1, v1, r, g, b);
                texturedVertex(buffer, center, radius, lng1, lat0, u1, v0, r, g, b);
            }
        }
    }

    private void texturedVertex(VertexConsumer buffer, Vector3f center, float radius, float lng, float lat,
                                float u, float v, float r, float g, float b) {
        float cosLat = Mth.cos(lat);
        float nx = Mth.cos(lng) * cosLat;
        float ny = Mth.sin(lat);
        float nz = Mth.sin(lng) * cosLat;
        if (hotCentre > 0.0F) {
            Vector3f view = new Vector3f(camera).sub(center);
            if (view.lengthSquared() > 1.0E-6F) {
                view.normalize();
                float facing = Math.max(0.0F, nx * view.x + ny * view.y + nz * view.z);
                float white = hotCentre * facing * facing * facing * facing;
                r = Mth.lerp(white, r, 1.0F);
                g = Mth.lerp(white, g, 1.0F);
                b = Mth.lerp(white, b, 1.0F);
            }
        }
        buffer.vertex(pose, center.x + nx * radius, center.y + ny * radius, center.z + nz * radius)
                .color(r, g, b, 1.0F)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(FULL_BRIGHT)
                .normal(normal, 0.0F, 1.0F, 0.0F)
                .endVertex();
    }

    private void vertex(VertexConsumer glow, float x, float y, float z, float[] color, float alpha) {
        glow.vertex(pose, x, y, z)
                .color(color[0], color[1], color[2], Mth.clamp(alpha, 0.0F, 1.0F))
                .uv(glowU, glowV)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(FULL_BRIGHT)
                .normal(normal, 0.0F, 1.0F, 0.0F)
                .endVertex();
    }

    private static Vector3f lerp(Vector3f from, Vector3f to, float t) {
        return new Vector3f(from).lerp(to, t);
    }

    @Override
    public boolean shouldRenderOffScreen(ArsFulguris machine) {
        return machine.isFormed();
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    @Override
    public AABB getRenderBoundingBox(ArsFulguris machine) {
        return new AABB(machine.getPos()).inflate(26.0D);
    }

    public static void init() {}
}
