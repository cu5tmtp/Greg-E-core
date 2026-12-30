package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.Codec;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.nidavellir.Nidavellir;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.nidavellir.NidavellirLayout;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Axes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.LocalRender;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Shapes;
import net.minecraft.Util;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Random;

import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.hash;
import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.mix;
import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.rgb;
import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.smooth;

public class NidavellirRender extends LocalRender<Nidavellir, NidavellirRender> {

    public static final Codec<NidavellirRender> CODEC = Codec.unit(new NidavellirRender());
    public static final DynamicRenderType<Nidavellir, NidavellirRender> TYPE = new DynamicRenderType<>(NidavellirRender.CODEC);

    private static final int LATITUDES = 40;
    private static final int LONGITUDES = 64;
    private static final int DISC_SEGMENTS = 56;
    private static final int RAYS = 18;
    private static final int BOLTS = 4;
    private static final int BEAM_SIDES = 20;
    private static final int PULSES = 7;
    private static final int SPARKS = 18;
    private static final int IGNITION_SHOCK_TICKS = 22;
    private static final int FORGED_SHOCK_TICKS = 34;
    private static final float INNER_RING = 22.0F;
    private static final float GATE_EXIT = 3.8F;
    private static final float GATE_MARGIN = 0.4F;
    private static final float JET_LENGTH = 17.0F;
    private static final float JET_TILT = 0.42F;

    private static final float[] WHITE = {1.0F, 1.0F, 1.0F};
    private static final float[] CRUST = rgb(0x1A1226);
    private static final float[] EMBER = rgb(0xE8702C);
    private static final float[] EMBER_GLOW = rgb(0xB4482A);
    private static final float[] FIRE = rgb(0x4FA4FF);
    private static final float[] FLASH = rgb(0xF2FAFF);
    private static final float[] STAR_GLOW = rgb(0x8CC8FF);
    private static final float[] GOLD = rgb(0xFFD98A);
    private static final float[] RING_LIT = {1.45F, 1.6F, 1.95F};
    private static final float[] COIL_EMBER = {2.2F, 0.9F, 0.45F};
    private static final float[] COIL_LIT = {2.0F, 3.0F, 4.5F};
    private static final Vector3f CENTER = new Vector3f(0.0F, 0.0F, NidavellirLayout.CENTER_DISTANCE);
    private static final Vector3f UP = new Vector3f(0.0F, 1.0F, 0.0F);

    private final Random random = new Random();
    private final Vector3f[][] surface = new Vector3f[LATITUDES + 1][LONGITUDES + 1];
    private final float[][][] surfaceColor = new float[LATITUDES + 1][LONGITUDES + 1][];
    private final Vector3f viewRight = new Vector3f();
    private final Vector3f viewUp = new Vector3f();

    public NidavellirRender() {
        super(72.0D, 8, 28, 48);
    }

    @Override
    public DynamicRenderType<Nidavellir, NidavellirRender> getType() {
        return TYPE;
    }

    static TextureAtlasSprite atlasMarker() {
        return sprite(WHITE_CONCRETE);
    }

    @Override
    public void render(Nidavellir machine, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        NidavellirAnimation animation = NidavellirAnimation.of(machine);
        Axes axes = Axes.of(machine);
        float time = animation == null ? (Util.getMillis() % 3600000L) / 50.0F : animation.time(partialTick);
        float power = animation == null ? 0.0F : animation.power(partialTick);
        float radius = animation == null ? NidavellirAnimation.IDLE_RADIUS : animation.radius(partialTick);
        radius *= 1.0F + Mth.sin(time * 0.06F) * 0.02F + Mth.sin(time * 0.9F) * 0.012F * power;

        poseStack.pushPose();
        poseStack.mulPoseMatrix(axes.matrix());
        if (animation != null) {
            renderRings(animation, axes, partialTick, time, power, poseStack);
        }
        usePose(poseStack);
        findView();
        renderSurface(buffer.getBuffer(RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS)), radius, time, power);

        VertexConsumer glow = buffer.getBuffer(RenderType.entityTranslucentEmissive(InventoryMenu.BLOCK_ATLAS));
        renderHalo(glow, radius, time, power);
        renderJets(glow, radius, time, power);
        if (animation != null) {
            renderBolts(animation, poseStack, glow, radius, partialTick, time, power);
            renderBeam(animation, machine, axes, glow, radius, partialTick, time);
            renderShocks(animation, glow, radius, partialTick);
        }
        poseStack.popPose();
    }

    private void renderRings(NidavellirAnimation animation, Axes axes, float partialTick, float time, float power, PoseStack poseStack) {
        NidavellirAnimation.Meshes meshes = animation.meshes();
        if (meshes == null) {
            return;
        }
        Matrix3f local = new Matrix3f(axes.matrix());
        Matrix3f world = new Matrix3f(local).invert();
        float breath = 0.75F + 0.25F * Mth.sin(time * 0.05F);
        float[] lit = mix(WHITE, RING_LIT, power);
        float[] coils = mix(COIL_EMBER, COIL_LIT, power);
        float coilAlpha = Mth.lerp(power, 0.32F * breath, 0.9F);
        for (int ring = 0; ring < NidavellirLayout.RINGS; ring++) {
            Quaternionf rotation = animation.rotation(ring, partialTick);
            Matrix3f total = new Matrix3f(local).mul(new Matrix3f().rotation(rotation)).mul(world);
            poseStack.pushPose();
            poseStack.translate(CENTER.x, CENTER.y, CENTER.z);
            poseStack.mulPose(rotation);
            poseStack.mulPoseMatrix(new Matrix4f(world));
            poseStack.translate(-0.5F, -0.5F, -0.5F);
            meshes.solid()[ring].draw(poseStack, total, RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS), lit, 1.0F);
            meshes.glowing()[ring].draw(poseStack, total, RenderType.entityTranslucentEmissive(InventoryMenu.BLOCK_ATLAS), coils, coilAlpha);
            poseStack.popPose();
        }
    }

    private void findView() {
        Matrix3f toLocal = new Matrix3f(pose).transpose();
        toLocal.transform(1.0F, 0.0F, 0.0F, viewRight).normalize();
        toLocal.transform(0.0F, 1.0F, 0.0F, viewUp).normalize();
    }

    private void renderSurface(VertexConsumer solid, float radius, float time, float power) {
        float t = time * Mth.lerp(power, 0.02F, 0.09F);
        float sharpness = Mth.lerp(power, 7.0F, 0.8F);
        float[] base = mix(CRUST, FIRE, power);
        float[] vein = mix(EMBER, FLASH, power);
        for (int i = 0; i <= LATITUDES; i++) {
            float latitude = Mth.PI * ((float) i / LATITUDES - 0.5F);
            float y = Mth.sin(latitude);
            float ring = Mth.cos(latitude);
            for (int j = 0; j <= LONGITUDES; j++) {
                float longitude = Mth.TWO_PI * (j % LONGITUDES) / LONGITUDES;
                float x = Mth.cos(longitude) * ring;
                float z = Mth.sin(longitude) * ring;
                float ridge = ridge(x, y, z, t);
                float r = radius * (1.0F + (ridge - 0.5F) * 0.025F);
                surface[i][j] = new Vector3f(CENTER.x + x * r, CENTER.y + y * r, CENTER.z + z * r);
                surfaceColor[i][j] = mix(base, vein, (float) Math.pow(ridge, sharpness));
            }
        }
        for (int i = 0; i < LATITUDES; i++) {
            for (int j = 0; j < LONGITUDES; j++) {
                surfaceVertex(solid, i, j);
                surfaceVertex(solid, i + 1, j);
                surfaceVertex(solid, i + 1, j + 1);
                surfaceVertex(solid, i, j + 1);
            }
        }
    }

    private static float ridge(float x, float y, float z, float t) {
        float a = Mth.sin(x * 4.1F + 1.6F * Mth.sin(y * 3.3F + t) + t * 0.6F);
        float b = Mth.sin(z * 5.2F + 1.8F * Mth.sin(x * 2.9F - t * 0.8F) - t * 0.5F);
        float c = Mth.sin(y * 6.1F + 1.4F * Mth.sin(z * 4.3F + t * 0.7F));
        return Mth.clamp(1.0F - Math.abs(a + b + c) / 2.2F, 0.0F, 1.0F);
    }

    private void surfaceVertex(VertexConsumer solid, int latitude, int longitude) {
        solidVertex(solid, surface[latitude][longitude], UP, surfaceColor[latitude][longitude], whiteU, whiteV, FULL_BRIGHT);
    }

    private void renderHalo(VertexConsumer glow, float radius, float time, float power) {
        float flicker = 1.0F + 0.05F * Mth.sin(time * 0.7F) * power;
        float[] color = mix(EMBER_GLOW, STAR_GLOW, power);
        float reach = Mth.lerp(power, 1.75F, 2.9F) * flicker;
        disc(glow, CENTER, radius * 0.9F, radius * reach, color, Mth.lerp(power, 0.34F, 0.75F));
        disc(glow, CENTER, radius * 0.9F, radius * Mth.lerp(power, 1.15F, 1.5F), mix(EMBER, FLASH, power), Mth.lerp(power, 0.3F, 0.9F));
        if (power <= 0.05F) {
            return;
        }
        for (int i = 0; i < RAYS; i++) {
            float angle = Mth.TWO_PI * i / RAYS + time * (i % 2 == 0 ? 0.008F : -0.006F) + hash(i * 7 + 3) * 0.2F;
            float length = radius * (2.1F + hash(i * 13 + 5) * 0.6F + 0.35F * Mth.sin(time * 0.11F + i * 2.3F)) * power;
            float width = 0.045F + 0.02F * hash(i * 17 + 1);
            Vector3f left = around(CENTER, angle - width, radius * 0.92F);
            Vector3f right = around(CENTER, angle + width, radius * 0.92F);
            Vector3f tip = around(CENTER, angle, Math.max(radius, length));
            glowPoint(glow, left, FLASH, 0.5F * power);
            glowPoint(glow, right, FLASH, 0.5F * power);
            glowPoint(glow, tip, STAR_GLOW, 0.0F);
            glowPoint(glow, tip, STAR_GLOW, 0.0F);
        }
    }

    private void disc(VertexConsumer glow, Vector3f center, float from, float to, float[] color, float alpha) {
        float middle = Mth.lerp(0.4F, from, to);
        for (int i = 0; i < DISC_SEGMENTS; i++) {
            float a0 = Mth.TWO_PI * i / DISC_SEGMENTS;
            float a1 = Mth.TWO_PI * (i + 1) / DISC_SEGMENTS;
            band(glow, center, a0, a1, from, middle, color, alpha, alpha * 0.32F);
            band(glow, center, a0, a1, middle, to, color, alpha * 0.32F, 0.0F);
        }
    }

    private void band(VertexConsumer glow, Vector3f center, float a0, float a1, float from, float to,
                      float[] color, float fromAlpha, float toAlpha) {
        glowPoint(glow, around(center, a0, from), color, fromAlpha);
        glowPoint(glow, around(center, a1, from), color, fromAlpha);
        glowPoint(glow, around(center, a1, to), color, toAlpha);
        glowPoint(glow, around(center, a0, to), color, toAlpha);
    }

    private Vector3f around(Vector3f center, float angle, float distance) {
        float c = Mth.cos(angle) * distance;
        float s = Mth.sin(angle) * distance;
        return new Vector3f(center.x + viewRight.x * c + viewUp.x * s,
                center.y + viewRight.y * c + viewUp.y * s,
                center.z + viewRight.z * c + viewUp.z * s);
    }

    private void renderJets(VertexConsumer glow, float radius, float time, float power) {
        float strength = 1.0F - smooth(power * 2.5F);
        if (strength <= 0.01F) {
            return;
        }
        float spin = time * 0.035F;
        Vector3f axis = new Vector3f(Mth.sin(JET_TILT) * Mth.cos(spin), Mth.cos(JET_TILT), Mth.sin(JET_TILT) * Mth.sin(spin));
        float alpha = strength * (0.22F + 0.06F * Mth.sin(time * 0.13F));
        for (int side = -1; side <= 1; side += 2) {
            Vector3f from = new Vector3f(axis).mul(side * radius * 0.85F).add(CENTER);
            Vector3f to = new Vector3f(axis).mul(side * JET_LENGTH).add(CENTER);
            cone(glow, from, to, 0.35F, 1.1F, FIRE, alpha, 0.0F);
            cone(glow, from, to, 0.12F, 0.35F, STAR_GLOW, alpha * 2.2F, 0.0F);
        }
    }

    private void cone(VertexConsumer glow, Vector3f from, Vector3f to, float fromRadius, float toRadius,
                      float[] color, float fromAlpha, float toAlpha) {
        Vector3f direction = new Vector3f(to).sub(from);
        if (direction.lengthSquared() < 1.0E-6F) {
            return;
        }
        direction.normalize();
        Vector3f reference = Math.abs(direction.y) < 0.9F ? UP : new Vector3f(1.0F, 0.0F, 0.0F);
        Vector3f u = new Vector3f(direction).cross(reference).normalize();
        Vector3f v = new Vector3f(direction).cross(u).normalize();
        for (int i = 0; i < BEAM_SIDES; i++) {
            float a0 = Mth.TWO_PI * i / BEAM_SIDES;
            float a1 = Mth.TWO_PI * (i + 1) / BEAM_SIDES;
            conePoint(glow, from, u, v, a0, fromRadius, color, fromAlpha);
            conePoint(glow, from, u, v, a1, fromRadius, color, fromAlpha);
            conePoint(glow, to, u, v, a1, toRadius, color, toAlpha);
            conePoint(glow, to, u, v, a0, toRadius, color, toAlpha);
        }
    }

    private void conePoint(VertexConsumer glow, Vector3f center, Vector3f u, Vector3f v, float angle, float radius,
                           float[] color, float alpha) {
        float c = Mth.cos(angle) * radius;
        float s = Mth.sin(angle) * radius;
        glowVertex(glow, center.x + u.x * c + v.x * s, center.y + u.y * c + v.y * s, center.z + u.z * c + v.z * s, color, alpha);
    }

    private void renderBolts(NidavellirAnimation animation, PoseStack poseStack, VertexConsumer glow, float radius,
                             float partialTick, float time, float power) {
        if (power < 0.35F) {
            return;
        }
        Quaternionf rotation = animation.rotation(NidavellirLayout.RINGS - 1, partialTick);
        TextureAtlasSprite white = sprite(WHITE_CONCRETE);
        for (int i = 0; i < BOLTS; i++) {
            int step = (int) ((time + i * 1.7F) / 4.0F);
            if (hash(step * 31 + i * 101) < -0.35F) {
                continue;
            }
            float angle = hash(step * 53 + i * 211) * Mth.PI;
            Vector3f direction = rotation.transform(new Vector3f(Mth.cos(angle), 0.0F, Mth.sin(angle)));
            Vector3f from = new Vector3f(direction).mul(radius * 0.95F).add(CENTER);
            Vector3f to = new Vector3f(direction).mul(INNER_RING).add(CENTER);
            random.setSeed(step * 977L + i);
            Shapes.lightning(poseStack, glow, from, to, random, 2.6F, 0.35F, STAR_GLOW[0], STAR_GLOW[1], STAR_GLOW[2], 0.35F * power, white);
            random.setSeed(step * 977L + i);
            Shapes.lightning(poseStack, glow, from, to, random, 2.6F, 0.13F, 1.0F, 1.0F, 1.0F, 0.95F * power, white);
        }
    }

    private void renderBeam(NidavellirAnimation animation, Nidavellir machine, Axes axes, VertexConsumer glow, float radius,
                            float partialTick, float time) {
        float strength = animation.beam(partialTick);
        Vector3f target = victim(animation, machine, axes, partialTick);
        if (strength <= 0.01F || target == null) {
            return;
        }
        float reach = animation.beamReach(partialTick);
        Vector3f exit = gateExit(target);
        Vector3f from = new Vector3f(exit).sub(CENTER).normalize().mul(radius * 0.9F).add(CENTER);
        Vector3f direction = new Vector3f(target).sub(exit).normalize();
        float bend = from.distance(exit) / (from.distance(exit) + exit.distance(target));
        Vector3f to = along(from, exit, target, bend, reach);
        float flicker = 1.0F + 0.08F * Mth.sin(time * 2.3F) + 0.05F * Mth.sin(time * 5.1F);
        renderBeamPart(glow, from, reach < bend ? to : exit, flicker, strength);
        if (reach > bend) {
            renderBeamPart(glow, exit, to, flicker, strength);
            disc(glow, exit, 0.0F, 1.3F * flicker, STAR_GLOW, 0.5F * strength);
        }
        cone(glow, from, new Vector3f(from).lerp(to, 0.3F), radius * 0.42F, 1.05F, STAR_GLOW, 0.5F * strength, 0.0F);
        for (int i = 0; i < PULSES; i++) {
            float at = Mth.frac(time * 0.045F + (float) i / PULSES) * 1.1F - 0.05F;
            if (at < 0.02F || at + 0.05F > reach) {
                continue;
            }
            Vector3f start = along(from, exit, target, bend, at);
            Vector3f middle = along(from, exit, target, bend, at + 0.03F);
            Vector3f end = along(from, exit, target, bend, at + 0.05F);
            cone(glow, start, middle, 0.5F, 1.12F, STAR_GLOW, 0.0F, 0.6F * strength);
            cone(glow, middle, end, 1.12F, 0.5F, FLASH, 0.6F * strength, 0.0F);
        }
        disc(glow, to, 0.0F, 2.2F * flicker, STAR_GLOW, 0.75F * strength);
        disc(glow, to, 0.0F, 0.9F * flicker, WHITE, strength);
        if (reach >= 1.0F) {
            renderSparks(glow, target, direction, time, strength);
        }
    }

    private void renderBeamPart(VertexConsumer glow, Vector3f from, Vector3f to, float flicker, float strength) {
        cone(glow, from, to, 0.32F * flicker, 0.32F * flicker, FLASH, strength, strength);
        cone(glow, from, to, 0.58F * flicker, 0.58F * flicker, STAR_GLOW, 0.55F * strength, 0.55F * strength);
        cone(glow, from, to, 0.95F * flicker, 0.95F * flicker, FIRE, 0.28F * strength, 0.28F * strength);
    }

    private static Vector3f gateExit(Vector3f target) {
        float part = Math.min(0.95F, (CENTER.z - GATE_EXIT) / Math.max(1.0F, CENTER.z - target.z));
        Vector3f exit = new Vector3f(CENTER).lerp(target, part);
        exit.x = Mth.clamp(exit.x, -GATE_MARGIN, GATE_MARGIN);
        exit.y = Mth.clamp(exit.y, -GATE_MARGIN, GATE_MARGIN);
        return exit;
    }

    private static Vector3f along(Vector3f from, Vector3f exit, Vector3f target, float bend, float at) {
        return at < bend ? new Vector3f(from).lerp(exit, at / bend) :
                new Vector3f(exit).lerp(target, Math.min(1.0F, (at - bend) / (1.0F - bend)));
    }

    private void renderSparks(VertexConsumer glow, Vector3f target, Vector3f direction, float time, float strength) {
        for (int i = 0; i < SPARKS; i++) {
            float life = time * 0.09F + (float) i / SPARKS * 3.0F;
            int cycle = Mth.floor(life);
            float phase = life - cycle;
            int seed = i * 71 + cycle * 337;
            Vector3f velocity = new Vector3f(direction).mul(1.6F + hash(seed + 3))
                    .add(hash(seed) * 2.2F, hash(seed + 1) * 1.6F + 0.8F, hash(seed + 2) * 2.2F);
            Vector3f head = new Vector3f(velocity).mul(phase * 1.8F).add(target);
            head.y -= phase * phase * 1.5F;
            Vector3f tail = new Vector3f(velocity).mul(Math.max(0.0F, phase - 0.14F) * 1.8F).add(target);
            tail.y -= Math.max(0.0F, phase - 0.14F) * Math.max(0.0F, phase - 0.14F) * 1.5F;
            tube(glow, tail, head, 0.01F, 0.05F * (1.0F - phase), i % 3 == 0 ? GOLD : FLASH, strength * (1.0F - phase));
        }
    }

    @Nullable
    private static Vector3f victim(NidavellirAnimation animation, Nidavellir machine, Axes axes, float partialTick) {
        Vec3 position = animation.victimPosition(partialTick);
        if (position == null) {
            return null;
        }
        Vector3f relative = new Vector3f((float) (position.x - machine.getPos().getX()),
                (float) (position.y - machine.getPos().getY()), (float) (position.z - machine.getPos().getZ()));
        return axes.matrix().invert().transformPosition(relative);
    }

    private void renderShocks(NidavellirAnimation animation, VertexConsumer glow, float radius, float partialTick) {
        float ignition = animation.ignitionAge(partialTick) / IGNITION_SHOCK_TICKS;
        if (ignition < 1.0F) {
            float fade = (1.0F - ignition) * (1.0F - ignition);
            sphere(glow, CENTER, radius + smooth(ignition) * (INNER_RING - 1.0F - radius), STAR_GLOW, 0.4F * fade);
            disc(glow, CENTER, 0.0F, radius * (2.0F + 3.0F * ignition), FLASH, fade);
        }
        float forged = animation.forgedAge(partialTick) / FORGED_SHOCK_TICKS;
        if (forged < 1.0F) {
            float fade = (1.0F - forged) * (1.0F - forged);
            float wave = 1.0F - (1.0F - forged) * (1.0F - forged);
            sphere(glow, CENTER, radius + wave * 40.0F, STAR_GLOW, 0.35F * fade);
            sphere(glow, CENTER, radius + wave * 31.0F, GOLD, 0.3F * fade);
            disc(glow, CENTER, 0.0F, radius * (2.5F + 4.0F * wave), WHITE, fade);
        }
    }

    public static void init() {
    }
}
