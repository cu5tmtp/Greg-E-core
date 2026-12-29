package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.solar.SolarDrill;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.LocalRender;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Shapes;
import net.cu5tmtp.GregECore.item.ModItems;
import net.cu5tmtp.GregECore.item.SolarDrillPartItem;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.Map;
import java.util.WeakHashMap;

import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.hash;
import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.mix;
import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.rgb;
import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.smooth;

public class SolarDrillRender extends LocalRender<SolarDrill, SolarDrillRender> {

    public static final Codec<SolarDrillRender> CODEC = Codec.unit(new SolarDrillRender());
    public static final DynamicRenderType<SolarDrill, SolarDrillRender> TYPE = new DynamicRenderType<>(SolarDrillRender.CODEC);

    private static final float SURFACE = -0.5F;
    private static final float PARKED_TIP = 1.4F;
    private static final float HEAD_SIZE = 3.0F;
    private static final float STRING_TOP = 19.4F;
    private static final float STRING_RADIUS = 0.39F;
    private static final int STRING_SIDES = 8;
    private static final float STRING_SECTION = 8.0F;
    private static final float THREAD_STEP = 0.25F;
    private static final float THREAD_PITCH = 1.1F;
    private static final float THREAD_DEPTH = 16.0F;
    private static final float MOTOR_BOTTOM = 12.6F;
    private static final float MOTOR_TOP = 15.4F;
    private static final float LOWER_RING_HEIGHT = 14.9F;
    private static final float LOWER_RING_RADIUS = 4.2F;
    private static final float UPPER_RING_HEIGHT = 17.0F;
    private static final float UPPER_RING_RADIUS = 3.2F;
    private static final int RING_SEGMENTS = 48;
    private static final float SHAFT_RADIUS = 1.4F;
    private static final float GRAVITY = 0.013F;
    private static final float LINGER_TICKS = 50.0F;
    private static final float BREAK_TICKS = 36.0F;
    private static final int MAX_SPARKS = 56;
    private static final int MAX_CHUNKS = 10;
    private static final int SHARDS = 22;

    private static final float[][] LAYER_COLORS = {rgb(0xFFC93C), rgb(0xFF7418), rgb(0xA8DCFF)};
    private static final float[][] HEAD_COLORS = {rgb(0xC98A3A), rgb(0xD8562A), rgb(0xBFD8E8)};
    private static final float[] METAL = rgb(0x4A4652);
    private static final float[] METAL_ALT = rgb(0x5F5A69);
    private static final float[] METAL_LIGHT = rgb(0x9C96A8);
    private static final float[] METAL_DARK = rgb(0x2B2830);
    private static final float[] WHITE = {1.0F, 1.0F, 1.0F};

    private static class State {
        private double lastTime = Double.NaN;
        private float tip = PARKED_TIP;
        private float speed;
        private float spin;
        private float ringSpin;
        private float clock;
        private float power;
        private float idleTicks = LINGER_TICKS;
        private float[] color = LAYER_COLORS[0];
    }

    private final Map<SolarDrill, State> states = new WeakHashMap<>();

    public SolarDrillRender() {
        super(26.0D, 6, 10, 16);
    }

    @Override
    public DynamicRenderType<SolarDrill, SolarDrillRender> getType() {
        return TYPE;
    }

    @Override
    protected boolean isVisible(SolarDrill machine) {
        if (!machine.isFormed()) {
            states.remove(machine);
            return false;
        }
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(SolarDrill machine) {
        AABB box = super.getRenderBoundingBox(machine);
        return machine.getLevel() == null ? box : box.setMinY(Math.min(box.minY, machine.getLevel().getMinBuildHeight()));
    }

    @Override
    public void render(SolarDrill machine, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        Level level = machine.getLevel();
        if (level == null) {
            return;
        }
        State state = states.computeIfAbsent(machine, key -> new State());
        double now = level.getGameTime() + (double) partialTick;
        advance(state, machine, now, partialTick);

        int headTier = machine.getHeadTier();
        float breakAge = age(now, machine.getHeadBrokenAt());
        boolean breaking = breakAge < BREAK_TICKS;
        Direction back = machine.getFrontFacing().getOpposite();
        BlockPos axis = machine.getPos().relative(back, SolarDrill.SHAFT_DISTANCE);
        int towerLight = light(level, axis, 5.0F);

        poseStack.pushPose();
        poseStack.translate(0.5F + back.getStepX() * SolarDrill.SHAFT_DISTANCE, 0.5F,
                0.5F + back.getStepZ() * SolarDrill.SHAFT_DISTANCE);

        if (headTier > 0) {
            float shake = state.power * 0.012F;
            poseStack.pushPose();
            poseStack.translate(Mth.sin(state.clock * 2.3F) * shake, state.tip, Mth.cos(state.clock * 2.9F) * shake);
            poseStack.mulPose(Axis.YP.rotation(state.spin));
            poseStack.scale(HEAD_SIZE, HEAD_SIZE, HEAD_SIZE);
            poseStack.translate(0.0F, 0.5F, 0.0F);
            renderItem(headStack(headTier), ItemDisplayContext.NONE, heatedLight(light(level, axis, state.tip + HEAD_SIZE), state.power),
                    OverlayTexture.NO_OVERLAY, poseStack, buffer, level);
            if (buffer instanceof MultiBufferSource.BufferSource source) {
                source.endBatch(Sheets.translucentCullBlockSheet());
            }
            poseStack.popPose();
        }

        usePose(poseStack);
        VertexConsumer solid = buffer.getBuffer(RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS));
        renderString(solid, state, level, axis);
        metalLight = towerLight;
        renderMotor(solid, state);
        if (state.power > 0.0F) {
            renderChunks(solid, state);
        }
        if (breaking) {
            renderShards(solid, breakAge, HEAD_COLORS[Mth.clamp(machine.getBrokenHeadTier(), 1, 3) - 1]);
        }

        VertexConsumer glow = buffer.getBuffer(RenderType.entityTranslucentEmissive(InventoryMenu.BLOCK_ATLAS));
        renderRings(glow, state);
        if (state.power > 0.0F) {
            renderThreads(glow, state);
            renderShaftGlow(glow, state);
            renderSparks(glow, state);
            renderLightning(poseStack, glow, state, now);
        }
        if (breaking) {
            renderBreakFlash(glow, breakAge);
        }
        poseStack.popPose();
    }

    private static ItemStack headStack(int tier) {
        return new ItemStack(switch (tier) {
            case 1 -> ModItems.CONVECTIVE_DRILL_HEAD.get();
            case 2 -> ModItems.RADIATIVE_DRILL_HEAD.get();
            default -> ModItems.CORE_MATTER_DRILL_HEAD.get();
        });
    }

    private static int light(Level level, BlockPos axis, float height) {
        return LevelRenderer.getLightColor(level, axis.above(Math.round(height)));
    }

    private static int heatedLight(int light, float power) {
        return LightTexture.pack(Math.max(LightTexture.block(light), Math.round(12.0F * power)), LightTexture.sky(light));
    }

    private static float age(double now, long since) {
        double age = now - since;
        if (age < 0.0D) {
            return age > -5.0D ? 0.0F : Float.MAX_VALUE;
        }
        return (float) Math.min(age, 1.0E6D);
    }

    private static float rotationSpeed(int rpm) {
        return 0.26F * Mth.sqrt(rpm / (float) SolarDrillPartItem.BASE_RPM);
    }

    private static void advance(State state, SolarDrill machine, double now, float partialTick) {
        int layer = machine.getDrilledLayer();
        boolean working = machine.getRecipeLogic().isWorking();
        boolean drilling = working && layer > 0;
        float power = drilling ? 1.0F : 0.0F;
        float speed = drilling ? rotationSpeed(machine.getCurrentRpm()) : 0.0F;
        boolean first = Double.isNaN(state.lastTime);
        float delta = first ? 0.0F : (float) Mth.clamp(now - state.lastTime, 0.0D, 5.0D);
        state.lastTime = now;
        state.idleTicks = drilling ? 0.0F : state.idleTicks + delta;

        float target = PARKED_TIP;
        if (layer > 0 && state.idleTicks < LINGER_TICKS) {
            int duration = machine.getRecipeLogic().getDuration();
            float progress = duration <= 0 ? 0.0F : Mth.clamp((machine.getRecipeLogic().getProgress() +
                    (drilling ? partialTick : 0.0F)) / duration, 0.0F, 1.0F);
            target = SURFACE - machine.getDrillDepth() - progress;
        }
        if (first) {
            state.tip = target;
            state.power = power;
            state.speed = speed;
            state.color = LAYER_COLORS[Mth.clamp(layer, 1, LAYER_COLORS.length) - 1];
            return;
        }
        float distance = Math.abs(target - state.tip);
        state.tip = Mth.approach(state.tip, target, delta * Math.max(0.06F, distance * 0.09F));
        state.power = Mth.approach(state.power, power, delta * 0.03F);
        state.speed += (speed - state.speed) * (1.0F - (float) Math.exp(-delta * 0.05F));
        if (layer > 0) {
            state.color = mix(state.color, LAYER_COLORS[Mth.clamp(layer, 1, LAYER_COLORS.length) - 1], Math.min(1.0F, delta * 0.06F));
        }
        state.spin = (state.spin + delta * state.speed) % Mth.TWO_PI;
        state.ringSpin = (state.ringSpin + delta * (0.008F + state.speed * 0.35F)) % Mth.TWO_PI;
        state.clock = (state.clock + delta) % 72000.0F;
    }

    private static float heat(State state) {
        return Mth.clamp(state.speed / rotationSpeed(SolarDrillPartItem.HIGHEST_RPM), 0.0F, 1.0F);
    }

    private void renderString(VertexConsumer solid, State state, Level level, BlockPos axis) {
        float bottom = state.tip + HEAD_SIZE * 0.9F;
        for (float top = STRING_TOP; top > bottom; top -= STRING_SECTION) {
            float low = Math.max(bottom, top - STRING_SECTION);
            metalLight = light(level, axis, (top + low) * 0.5F);
            cylinder(solid, low, top, STRING_RADIUS, STRING_SIDES, state.spin, METAL, METAL_ALT);
        }
        metalLight = light(level, axis, bottom + 1.0F);
        cylinder(solid, bottom - 0.1F, bottom + 0.45F, 0.6F, STRING_SIDES, state.spin, METAL_LIGHT, METAL);
        disc(solid, bottom + 0.45F, 0.6F, STRING_SIDES, state.spin, METAL_DARK);
    }

    private void renderMotor(VertexConsumer solid, State state) {
        cylinder(solid, MOTOR_BOTTOM, MOTOR_TOP, 0.78F, 12, 0.0F, METAL_DARK, METAL);
        disc(solid, MOTOR_BOTTOM, 0.78F, 12, 0.0F, METAL_DARK);
        disc(solid, MOTOR_TOP, 0.78F, 12, 0.0F, METAL_DARK);
        for (int i = 0; i < 3; i++) {
            float y = MOTOR_BOTTOM + 0.5F + i * 0.9F;
            float turn = i % 2 == 0 ? state.spin : -state.ringSpin;
            cylinder(solid, y - 0.18F, y + 0.18F, 0.92F, 12, turn, METAL_LIGHT, METAL_ALT);
            disc(solid, y - 0.18F, 0.92F, 12, turn, METAL);
            disc(solid, y + 0.18F, 0.92F, 12, turn, METAL);
        }
    }

    private void cylinder(VertexConsumer solid, float bottom, float top, float radius, int sides, float turn, float[] color, float[] alternate) {
        for (int i = 0; i < sides; i++) {
            Vector3f from = ring(turn + i * Mth.TWO_PI / sides, radius, 0.0F);
            Vector3f to = ring(turn + (i + 1) * Mth.TWO_PI / sides, radius, 0.0F);
            Vector3f normal = ring(turn + (i + 0.5F) * Mth.TWO_PI / sides, 1.0F, 0.0F);
            float[] shade = i % 2 == 0 ? color : alternate;
            solidVertex(solid, new Vector3f(from.x, bottom, from.z), normal, shade, whiteU, whiteV, metalLight);
            solidVertex(solid, new Vector3f(from.x, top, from.z), normal, shade, whiteU, whiteV, metalLight);
            solidVertex(solid, new Vector3f(to.x, top, to.z), normal, shade, whiteU, whiteV, metalLight);
            solidVertex(solid, new Vector3f(to.x, bottom, to.z), normal, shade, whiteU, whiteV, metalLight);
        }
    }

    private void disc(VertexConsumer solid, float y, float radius, int sides, float turn, float[] color) {
        Vector3f center = new Vector3f(0.0F, y, 0.0F);
        Vector3f up = new Vector3f(0.0F, 1.0F, 0.0F);
        for (int i = 0; i < sides; i += 2) {
            float step = Mth.TWO_PI / sides;
            solidVertex(solid, center, up, color, whiteU, whiteV, metalLight);
            solidVertex(solid, ring(turn + i * step, radius, y), up, color, whiteU, whiteV, metalLight);
            solidVertex(solid, ring(turn + (i + 1) * step, radius, y), up, color, whiteU, whiteV, metalLight);
            solidVertex(solid, ring(turn + (i + 2) * step, radius, y), up, color, whiteU, whiteV, metalLight);
        }
    }

    private static Vector3f ring(float angle, float radius, float y) {
        return new Vector3f(Mth.cos(angle) * radius, y, -Mth.sin(angle) * radius);
    }

    private void renderThreads(VertexConsumer glow, State state) {
        float low = Math.max(state.tip + HEAD_SIZE, SURFACE - THREAD_DEPTH);
        float[] color = mix(state.color, WHITE, 0.35F * heat(state));
        float alpha = state.power * (0.45F + 0.45F * heat(state));
        for (int strand = 0; strand < 2; strand++) {
            float offset = state.spin + strand * Mth.PI;
            for (float y = low; y < MOTOR_BOTTOM; y += THREAD_STEP) {
                float next = Math.min(MOTOR_BOTTOM, y + THREAD_STEP);
                Vector3f a = ring(offset + y * THREAD_PITCH, STRING_RADIUS + 0.025F, y);
                Vector3f b = ring(offset + next * THREAD_PITCH, STRING_RADIUS + 0.025F, next);
                glowPoint(glow, new Vector3f(a).add(0.0F, -0.07F, 0.0F), color, alpha);
                glowPoint(glow, new Vector3f(a).add(0.0F, 0.07F, 0.0F), color, alpha);
                glowPoint(glow, new Vector3f(b).add(0.0F, 0.07F, 0.0F), color, alpha);
                glowPoint(glow, new Vector3f(b).add(0.0F, -0.07F, 0.0F), color, alpha);
            }
        }
    }

    private void renderShaftGlow(VertexConsumer glow, State state) {
        float flicker = 0.88F + 0.12F * Mth.sin(state.clock * 0.6F) * Mth.sin(state.clock * 0.23F);
        float strength = state.power * flicker * (0.7F + 0.3F * heat(state));
        float bottom = Math.max(state.tip + 0.5F, SURFACE - 40.0F);
        if (bottom < SURFACE) {
            column(glow, bottom, SURFACE, 1.38F, 1.38F, state.color, 0.34F * strength, 0.2F * strength);
        }
        column(glow, SURFACE, 6.5F, 1.38F, 2.1F, state.color, 0.2F * strength, 0.0F);
        column(glow, SURFACE, 4.0F, 0.95F, 1.2F, mix(state.color, WHITE, 0.4F), 0.2F * strength, 0.0F);
        Vector3f tip = new Vector3f(0.0F, state.tip + 0.25F, 0.0F);
        sphere(glow, tip, 0.8F, mix(state.color, WHITE, 0.6F), 0.5F * strength);
        sphere(glow, tip, 1.35F, state.color, 0.25F * strength);
    }

    private void column(VertexConsumer glow, float bottom, float top, float lowRadius, float highRadius, float[] color, float lowAlpha, float highAlpha) {
        int sides = 20;
        for (int i = 0; i < sides; i++) {
            float a0 = i * Mth.TWO_PI / sides;
            float a1 = (i + 1) * Mth.TWO_PI / sides;
            glowPoint(glow, ring(a0, lowRadius, bottom), color, lowAlpha);
            glowPoint(glow, ring(a1, lowRadius, bottom), color, lowAlpha);
            glowPoint(glow, ring(a1, highRadius, top), color, highAlpha);
            glowPoint(glow, ring(a0, highRadius, top), color, highAlpha);
        }
    }

    private static Vector3f flight(int seed, float time, float strength) {
        float angle = hash(seed) * Mth.PI;
        float start = 0.5F + 0.6F * Math.abs(hash(seed + 7919));
        float outward = (0.04F + 0.07F * Math.abs(hash(seed + 104729))) * strength;
        float upward = (0.22F + 0.14F * Math.abs(hash(seed + 1299709))) * strength;
        return ring(angle, start + outward * time, SURFACE + upward * time - GRAVITY * time * time);
    }

    @Nullable
    private static Vector3f shaftFlight(State state, int seed, float time, float strength) {
        float base = state.tip + HEAD_SIZE * 0.7F;
        float angle = hash(seed) * Mth.PI;
        float start = 0.95F + 0.35F * Math.abs(hash(seed + 7919));
        float outward = (0.06F + 0.1F * Math.abs(hash(seed + 104729))) * strength;
        float upward = (0.28F + 0.2F * Math.abs(hash(seed + 1299709))) * strength;
        float y = base + upward * time - GRAVITY * time * time;
        float depth = Math.max(0.0F, SURFACE - base);
        float reach = upward * upward - 4.0F * GRAVITY * depth;
        float exit = reach < 0.0F ? Float.MAX_VALUE : (upward - Mth.sqrt(reach)) / (2.0F * GRAVITY);
        if (y < (time > exit ? SURFACE : base)) {
            return null;
        }
        float radius = Math.min(SHAFT_RADIUS, start + outward * 0.3F * Math.min(time, exit)) + outward * Math.max(0.0F, time - exit);
        return ring(angle, radius, y);
    }

    private void renderSparks(VertexConsumer glow, State state) {
        float heat = heat(state);
        int count = Math.round(Mth.lerp(heat, 18.0F, MAX_SPARKS));
        float strength = 0.85F + 0.45F * heat;
        for (int i = 0; i < count; i++) {
            float life = 34.0F + 14.0F * Math.abs(hash(i + 31));
            float position = state.clock / life + Math.abs(hash(i * 13 + 5));
            int cycle = Mth.floor(position);
            float time = (position - cycle) * life;
            int seed = i * 977 + cycle * 31337;
            Vector3f head = shaftFlight(state, seed, time, strength);
            Vector3f tail = shaftFlight(state, seed, Math.max(0.0F, time - 1.8F), strength);
            if (head == null || tail == null) {
                continue;
            }
            float fade = state.power * (1.0F - smooth(time / life));
            tube(glow, tail, head, 0.01F, 0.045F, mix(state.color, WHITE, 0.55F), 0.95F * fade);
        }
    }

    private void renderChunks(VertexConsumer solid, State state) {
        int light = metalLight;
        metalLight = FULL_BRIGHT;
        int count = Math.round(Mth.lerp(heat(state), 4.0F, MAX_CHUNKS));
        for (int i = 0; i < count; i++) {
            float life = 46.0F + 12.0F * Math.abs(hash(i + 577));
            float position = state.clock / life + Math.abs(hash(i * 17 + 3));
            int cycle = Mth.floor(position);
            float time = (position - cycle) * life;
            int seed = i * 1433 + cycle * 7193 + 99991;
            Vector3f p = shaftFlight(state, seed, time, 0.9F);
            float size = 0.11F * state.power * (1.0F - smooth(time / life));
            if (p == null || size < 0.01F) {
                continue;
            }
            Matrix4f frame = new Matrix4f().translate(p).rotateY(time * 0.21F + i).rotateX(time * 0.17F);
            box(solid, frame, 0.0F, 0.0F, 0.0F, size, size, size, state.color);
        }
        metalLight = light;
    }

    private void renderRings(VertexConsumer glow, State state) {
        float heat = heat(state);
        float[] color = mix(state.color, WHITE, 0.3F * heat);
        float alpha = 0.12F + state.power * (0.5F + 0.35F * heat);
        energyRing(glow, LOWER_RING_HEIGHT, LOWER_RING_RADIUS, 0.06F + 0.04F * heat, state.ringSpin, 4, color, alpha);
        energyRing(glow, UPPER_RING_HEIGHT, UPPER_RING_RADIUS, 0.05F + 0.03F * heat, -state.ringSpin, 3, color, alpha);
    }

    private void energyRing(VertexConsumer glow, float y, float radius, float width, float turn, int waves, float[] color, float alpha) {
        for (int i = 0; i < RING_SEGMENTS; i++) {
            float middle = (i + 0.5F) / RING_SEGMENTS;
            float wave = (middle * waves) % 1.0F;
            float strength = 0.25F + 0.75F * wave * wave;
            float thickness = width * (0.5F + wave);
            Vector3f from = ring(turn + i * Mth.TWO_PI / RING_SEGMENTS, radius, y);
            Vector3f to = ring(turn + (i + 1) * Mth.TWO_PI / RING_SEGMENTS, radius, y);
            tube(glow, from, to, thickness, thickness, color, alpha * strength);
            tube(glow, from, to, thickness * 2.2F, thickness * 2.2F, color, alpha * strength * 0.25F);
        }
    }

    private void renderLightning(PoseStack poseStack, VertexConsumer glow, State state, double now) {
        float heat = heat(state);
        if (heat < 0.8F || state.power < 0.5F) {
            return;
        }
        int step = (int) ((long) Math.floor(now / 3.0D) % 100000L);
        float[] color = mix(state.color, WHITE, 0.5F);
        int bolts = heat > 0.93F ? 4 : 2;
        for (int i = 0; i < bolts; i++) {
            float angle = hash(step * 7 + i * 131) * Mth.PI;
            Vector3f from = ring(angle, LOWER_RING_RADIUS, LOWER_RING_HEIGHT);
            Vector3f to = i % 2 == 0 ? ring(angle + 0.5F * hash(step + i), 0.9F, MOTOR_BOTTOM + 1.0F) :
                    ring(angle + 0.8F * hash(step + i), 5.0F, 13.4F);
            Shapes.lightning(poseStack, glow, from, to, (float) (now % 24000.0D), i, color[0], color[1], color[2], sprite(WHITE_CONCRETE));
        }
    }

    private void renderShards(VertexConsumer solid, float age, float[] color) {
        float fade = 1.0F - smooth(age / BREAK_TICKS);
        for (int i = 0; i < SHARDS; i++) {
            Vector3f p = flight(i * 6151 + 17, age, 1.25F);
            float size = (0.1F + 0.1F * Math.abs(hash(i + 211))) * fade;
            Matrix4f frame = new Matrix4f().translate(p).rotateY(age * 0.3F + i).rotateZ(age * 0.23F * hash(i + 5));
            box(solid, frame, 0.0F, 0.0F, 0.0F, size, size * 0.5F, size * 0.8F, i % 3 == 0 ? METAL_LIGHT : color);
        }
    }

    private void renderBreakFlash(VertexConsumer glow, float age) {
        float flash = 1.0F - smooth(age / 12.0F);
        if (flash <= 0.0F) {
            return;
        }
        Vector3f center = new Vector3f(0.0F, 0.4F, 0.0F);
        sphere(glow, center, 1.0F + age * 0.22F, WHITE, 0.7F * flash);
        sphere(glow, center, 1.5F + age * 0.32F, LAYER_COLORS[1], 0.35F * flash);
        column(glow, SURFACE, 9.0F, 1.3F, 1.8F, WHITE, 0.5F * flash, 0.0F);
    }

    public static void init() {
    }
}
