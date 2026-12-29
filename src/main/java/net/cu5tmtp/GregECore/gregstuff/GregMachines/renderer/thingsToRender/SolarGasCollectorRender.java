package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.Codec;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.solar.SolarGasCollector;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Axes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.LocalRender;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.Map;
import java.util.WeakHashMap;

import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.hash;
import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.mix;
import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.rgb;
import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.smooth;

public class SolarGasCollectorRender extends LocalRender<SolarGasCollector, SolarGasCollectorRender> {

    public static final Codec<SolarGasCollectorRender> CODEC = Codec.unit(new SolarGasCollectorRender());
    public static final DynamicRenderType<SolarGasCollector, SolarGasCollectorRender> TYPE = new DynamicRenderType<>(SolarGasCollectorRender.CODEC);

    private static final float AXIS_Z = 9.0F;
    private static final float TIP_Y = 11.9F;
    private static final float SPIKE_BOTTOM = 12.6F;
    private static final float SPIKE_TOP = 15.4F;
    private static final float RIB_HALF_WIDTH = 1.55F;
    private static final float SAIL_BOTTOM = 0.7F;
    private static final float SAIL_TOP = 16.2F;
    private static final float[] RIB_HEIGHTS = {0.0F, 1.0F, 4.0F, 8.0F, 12.0F, 15.0F, 17.0F};
    private static final float[] RIB_RADII = {9.0F, 9.0F, 10.0F, 11.0F, 10.0F, 9.0F, 7.0F};
    private static final float[] LINE_HEIGHTS = {1.0F, 4.0F, 8.0F, 12.0F, 15.0F};

    private static final int SAIL_COLUMNS = 24;
    private static final int SAIL_ROWS = 10;
    private static final int LINE_SEGMENTS = 18;
    private static final int MAX_PARTICLES = 130;
    private static final int TRAIL_SEGMENTS = 6;

    private static final float[][] SAIL_LOW = {rgb(0x4B22E0), rgb(0xC4186A), rgb(0xB40808)};
    private static final float[][] SAIL_HIGH = {rgb(0x12B4CC), rgb(0xD8302A), rgb(0x4A0010)};
    private static final float[][] LINE = {rgb(0xFFFBEA), rgb(0xFFE6C4), rgb(0xFFB8A8)};
    private static final float[] WHITE = {1.0F, 1.0F, 1.0F};
    private static final float[] DEFAULT_GAS = rgb(0xFF7A1E);
    private static final float[] METAL = rgb(0x3A3344);
    private static final float[] METAL_LIGHT = rgb(0x9C90AA);

    private static class State {
        private double lastTime = Double.NaN;
        private float power;
        private float fill;
        private float clock;
        private GTRecipe recipe;
        private float[] gas = DEFAULT_GAS;
    }

    private final Map<SolarGasCollector, State> states = new WeakHashMap<>();

    public SolarGasCollectorRender() {
        super(32.0D, 3, 10, 14);
    }

    @Override
    public DynamicRenderType<SolarGasCollector, SolarGasCollectorRender> getType() {
        return TYPE;
    }

    @Override
    public void render(SolarGasCollector machine, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        Level level = machine.getLevel();
        if (level == null) {
            return;
        }
        State state = states.computeIfAbsent(machine, key -> new State());
        advance(state, level.getGameTime() + (double) partialTick, machine.getRecipeLogic().isWorking(),
                machine.getExhaustPercent() / 100.0F);
        updateGas(state, machine.getRecipeLogic().getLastRecipe());

        Axes axes = Axes.of(machine);
        metalLight = LevelRenderer.getLightColor(level, machine.getPos().relative(axes.up(), 11).relative(axes.back(), 9));

        poseStack.pushPose();
        poseStack.mulPoseMatrix(axes.matrix());
        poseStack.translate(0.0F, 0.0F, AXIS_Z);
        usePose(poseStack);

        renderMetal(buffer.getBuffer(RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS)), state);
        renderGlow(buffer.getBuffer(RenderType.entityTranslucentEmissive(InventoryMenu.BLOCK_ATLAS)), state);
        poseStack.popPose();
    }

    private static void advance(State state, double now, boolean working, float fill) {
        float target = working ? 1.0F : 0.0F;
        if (Double.isNaN(state.lastTime)) {
            state.power = target;
            state.fill = fill;
            state.clock = (float) (now % 1000.0D);
        } else {
            float delta = (float) Mth.clamp(now - state.lastTime, 0.0D, 5.0D);
            float step = delta * 0.04F;
            state.power += Mth.clamp(target - state.power, -step, step);
            state.fill += Mth.clamp(fill - state.fill, -delta * 0.01F, delta * 0.01F);
            state.clock += delta * (0.25F + state.power * (0.75F + state.fill));
        }
        state.lastTime = now;
    }

    private static void updateGas(State state, @Nullable GTRecipe recipe) {
        if (recipe == null || recipe == state.recipe) {
            return;
        }
        state.recipe = recipe;
        state.gas = DEFAULT_GAS;
        for (Content content : recipe.getOutputContents(FluidRecipeCapability.CAP)) {
            FluidStack[] stacks = FluidRecipeCapability.CAP.of(content.getContent()).getStacks();
            if (stacks.length > 0 && !stacks[0].isEmpty()) {
                int tint = IClientFluidTypeExtensions.of(stacks[0].getFluid()).getTintColor(stacks[0]);
                if ((tint & 0xFFFFFF) != 0xFFFFFF) {
                    state.gas = rgb(tint);
                }
                return;
            }
        }
    }

    private static float[] stage(float[][] colors, float fill) {
        float[] warm = mix(colors[0], colors[1], smooth((fill - 0.35F) / 0.35F));
        return mix(warm, colors[2], danger(fill));
    }

    private static float danger(float fill) {
        return smooth((fill - 0.82F) / 0.1F);
    }

    private static float ribRadius(float y) {
        for (int i = 1; i < RIB_HEIGHTS.length; i++) {
            if (y <= RIB_HEIGHTS[i]) {
                float t = (y - RIB_HEIGHTS[i - 1]) / (RIB_HEIGHTS[i] - RIB_HEIGHTS[i - 1]);
                return Mth.lerp(Mth.clamp(t, 0.0F, 1.0F), RIB_RADII[i - 1], RIB_RADII[i]);
            }
        }
        return RIB_RADII[RIB_RADII.length - 1];
    }

    private static Vector3f sailPoint(State state, int sail, float s, float y) {
        float radius = ribRadius(y);
        float inset = (float) Math.asin(RIB_HALF_WIDTH / radius);
        float angle = sail * Mth.HALF_PI + Mth.lerp(s, inset, Mth.HALF_PI - inset);
        float slack = Mth.sin(s * Mth.PI);
        float time = state.clock;
        float flutter = Mth.sin(s * 9.0F + time * 0.11F + sail * 1.7F + y * 0.25F) * 0.5F +
                Mth.sin(s * 4.0F - time * 0.07F + y * 0.45F + sail) * 0.5F;
        flutter += danger(state.fill) * 0.6F * Mth.sin(s * 23.0F + time * 0.9F + y * 1.7F);
        float distance = radius * (1.0F - 0.17F * slack) + flutter * slack * (0.3F + state.power * (0.25F + 0.55F * state.fill));
        return new Vector3f(Mth.cos(angle) * distance, y, Mth.sin(angle) * distance);
    }

    private void renderMetal(VertexConsumer solid, State state) {
        for (int rib = 0; rib < 4; rib++) {
            for (float height : LINE_HEIGHTS) {
                Matrix4f frame = new Matrix4f().rotateY(-rib * Mth.HALF_PI).translate(ribRadius(height), height, 0.0F);
                for (int side = -1; side <= 1; side += 2) {
                    box(solid, frame, 0.0F, 0.0F, side * 1.6F, 0.26F, 0.26F, 0.14F, METAL);
                    box(solid, frame, 0.0F, 0.0F, side * 1.7F, 0.14F, 0.14F, 0.12F, METAL_LIGHT);
                }
            }
        }
        renderCrown(solid, state, 1.55F, 13.3F, 8, 0.03F);
        renderCrown(solid, state, 1.1F, 12.3F, 6, -0.045F);
    }

    private void renderCrown(VertexConsumer solid, State state, float radius, float height, int plates, float speed) {
        for (int i = 0; i < plates; i++) {
            Matrix4f frame = crownFrame(state, radius, height, plates, speed, i);
            float half = radius * Mth.PI / plates * 0.72F;
            box(solid, frame, 0.0F, 0.0F, 0.0F, 0.12F, 0.2F, half, METAL);
            box(solid, frame, 0.0F, 0.2F, 0.0F, 0.15F, 0.04F, half, METAL_LIGHT);
            box(solid, frame, 0.0F, -0.2F, 0.0F, 0.15F, 0.04F, half, METAL_LIGHT);
        }
    }

    private static Matrix4f crownFrame(State state, float radius, float height, int plates, float speed, int index) {
        float bob = 0.06F * Mth.sin(state.clock * 0.08F + height);
        return new Matrix4f().rotateY(state.clock * speed + index * Mth.TWO_PI / plates).translate(radius, height + bob, 0.0F);
    }

    private void renderGlow(VertexConsumer glow, State state) {
        for (int sail = 0; sail < 4; sail++) {
            renderSail(glow, state, sail);
            renderLines(glow, state, sail);
        }
        if (state.power > 0.0F) {
            renderFunnel(glow, state);
            renderWind(glow, state);
            renderSpike(glow, state);
        }
        renderTip(glow, state);
        float danger = danger(state.fill) * Math.max(0.35F, state.power);
        if (danger > 0.0F) {
            renderLightning(glow, state, danger);
        }
    }

    private void renderSail(VertexConsumer glow, State state, int sail) {
        float[] low = stage(SAIL_LOW, state.fill);
        float[] high = stage(SAIL_HIGH, state.fill);
        Vector3f[][] points = new Vector3f[SAIL_COLUMNS + 1][SAIL_ROWS + 1];
        float[][] alphas = new float[SAIL_COLUMNS + 1][SAIL_ROWS + 1];
        float[][] rows = new float[SAIL_ROWS + 1][];
        for (int j = 0; j <= SAIL_ROWS; j++) {
            float v = (float) j / SAIL_ROWS;
            rows[j] = mix(low, high, v);
            for (int i = 0; i <= SAIL_COLUMNS; i++) {
                float s = (float) i / SAIL_COLUMNS;
                points[i][j] = sailPoint(state, sail, s, Mth.lerp(v, SAIL_BOTTOM, SAIL_TOP));
                alphas[i][j] = sailAlpha(state, sail, s, v);
            }
        }
        for (int i = 0; i < SAIL_COLUMNS; i++) {
            for (int j = 0; j < SAIL_ROWS; j++) {
                glowPoint(glow, points[i][j], rows[j], alphas[i][j]);
                glowPoint(glow, points[i][j + 1], rows[j + 1], alphas[i][j + 1]);
                glowPoint(glow, points[i + 1][j + 1], rows[j + 1], alphas[i + 1][j + 1]);
                glowPoint(glow, points[i + 1][j], rows[j], alphas[i + 1][j]);
            }
        }
    }

    private static float sailAlpha(State state, int sail, float s, float v) {
        float time = state.clock;
        float curtain = 0.5F + 0.25F * Mth.sin(s * 17.0F + time * 0.06F + sail * 2.1F + v * 1.5F) +
                0.25F * Mth.sin(s * 29.0F - time * 0.09F + sail);
        float edge = smooth(v / 0.15F) * smooth((1.0F - v) / 0.3F);
        float alpha = (0.22F + 0.5F * curtain * curtain) * edge;
        alpha *= 0.35F + 0.65F * state.power;
        alpha *= 1.0F + 0.35F * state.fill;
        float danger = danger(state.fill);
        if (danger > 0.0F) {
            float tear = Mth.sin(s * 13.0F + v * 7.0F + time * 0.21F + sail) * Mth.sin(s * 5.0F - v * 11.0F + time * 0.13F);
            alpha *= 1.0F - 0.9F * danger * smooth((tear - 0.15F) / 0.3F);
            alpha *= 1.0F + 0.35F * danger * hash((int) (time * 0.5F) + sail * 31);
        }
        return alpha;
    }

    private void renderLines(VertexConsumer glow, State state, int sail) {
        float[] color = stage(LINE, state.fill);
        float[] halo = stage(SAIL_LOW, state.fill);
        float strength = 0.25F + 0.55F * state.power;
        for (int l = 0; l < LINE_HEIGHTS.length; l++) {
            Vector3f previous = sailPoint(state, sail, 0.0F, LINE_HEIGHTS[l]);
            float before = linePulse(state, sail, l, 0.0F);
            for (int i = 1; i <= LINE_SEGMENTS; i++) {
                float s = (float) i / LINE_SEGMENTS;
                Vector3f point = sailPoint(state, sail, s, LINE_HEIGHTS[l]);
                float pulse = linePulse(state, sail, l, s);
                float middle = (before + pulse) * 0.5F;
                tube(glow, previous, point, 0.035F + 0.035F * before, 0.035F + 0.035F * pulse, color, strength * (0.6F + 0.4F * middle));
                tube(glow, previous, point, 0.12F + 0.07F * before, 0.12F + 0.07F * pulse, halo, strength * (0.25F + 0.3F * middle));
                previous = point;
                before = pulse;
            }
        }
    }

    private static float linePulse(State state, int sail, int line, float s) {
        float fromEdge = 1.0F - Math.abs(2.0F * s - 1.0F);
        float wave = 0.5F + 0.5F * Mth.sin((fromEdge - state.clock * 0.02F + line * 0.37F + sail * 0.21F) * Mth.TWO_PI);
        return wave * wave * wave * wave * state.power;
    }

    private static Vector3f windPoint(State state, int index, int cycle, float t) {
        int seed = index * 131 + cycle * 977;
        float start = Mth.HALF_PI * (index % 4) + Mth.HALF_PI * 0.5F + hash(seed) * 0.42F;
        float height = 7.5F + hash(seed + 1) * 5.5F;
        float radius = 0.3F + 17.7F * (1.0F - (float) Math.pow(t, 1.35F));
        float inside = Mth.clamp(1.0F - radius / 8.4F, 0.0F, 1.0F);
        float angle = start + 4.6F * (float) Math.pow(inside, 1.4F);
        float shake = danger(state.fill) * 0.2F * Mth.sin(state.clock * 1.3F + index);
        float y = Mth.lerp(smooth(inside), height, TIP_Y) + 0.25F * Mth.sin(radius * 0.7F + index) * (1.0F - inside) + shake * (1.0F - inside);
        return new Vector3f(Mth.cos(angle) * radius, y, Mth.sin(angle) * radius);
    }

    private void renderWind(VertexConsumer glow, State state) {
        float amount = (70.0F + 60.0F * state.fill) * state.power;
        float[] hot = stage(LINE, state.fill);
        for (int i = 0; i < MAX_PARTICLES; i++) {
            float strength = Mth.clamp(amount - i, 0.0F, 1.0F);
            if (strength <= 0.0F) {
                break;
            }
            float phase = state.clock / 85.0F + (hash(i * 53 + 7) + 1.0F) * 0.5F;
            int cycle = Mth.floor(phase);
            float t = phase - cycle;
            float size = 0.065F + 0.025F * hash(i * 17 + 3);
            Vector3f previous = windPoint(state, i, cycle, t);
            for (int k = 1; k <= TRAIL_SEGMENTS; k++) {
                float past = t - k * 0.013F * (1.0F + 1.8F * (1.0F - t));
                if (past <= 0.0F) {
                    break;
                }
                Vector3f point = windPoint(state, i, cycle, past);
                float fade = 1.0F - (float) (k - 1) / TRAIL_SEGMENTS;
                float close = smooth((8.0F - Mth.sqrt(point.x * point.x + point.z * point.z)) / 6.0F);
                float alpha = strength * fade * smooth(past / 0.12F);
                tube(glow, previous, point, size * fade, size * fade * 0.85F, mix(hot, state.gas, close * 0.55F), 0.95F * alpha);
                tube(glow, previous, point, size * 2.6F * fade, size * 2.4F * fade, mix(stage(SAIL_LOW, state.fill), state.gas, close), 0.3F * alpha);
                previous = point;
            }
        }
    }

    private void renderFunnel(VertexConsumer glow, State state) {
        int segments = 26;
        int arms = 4;
        for (int arm = 0; arm < arms; arm++) {
            Vector3f previous = null;
            float previousWidth = 0.0F;
            float previousAlpha = 0.0F;
            for (int i = 0; i <= segments; i++) {
                float u = (float) i / segments;
                float radius = 0.3F + (4.4F + 0.8F * state.fill) * (float) Math.pow(1.0F - u, 1.3F);
                float angle = arm * Mth.TWO_PI / arms + state.clock * 0.05F + u * 4.6F;
                Vector3f point = new Vector3f(Mth.cos(angle) * radius,
                        8.2F + (TIP_Y - 8.2F) * smooth(u) + 0.15F * Mth.sin(state.clock * 0.1F + arm), Mth.sin(angle) * radius);
                float width = Mth.lerp(u, 0.75F, 0.12F);
                float alpha = smooth(u / 0.35F) * (0.35F + 0.35F * u) * state.power;
                if (previous != null) {
                    ribbon(glow, previous, point, previousWidth, width, state.gas, previousAlpha, alpha);
                    ribbon(glow, previous, point, previousWidth * 0.25F, width * 0.25F, WHITE, previousAlpha * 0.8F, alpha * 0.8F);
                }
                previous = point;
                previousWidth = width;
                previousAlpha = alpha;
            }
        }
    }

    private void ribbon(VertexConsumer glow, Vector3f from, Vector3f to, float fromWidth, float toWidth, float[] color,
                        float fromAlpha, float toAlpha) {
        glowVertex(glow, from.x, from.y - fromWidth, from.z, color, 0.0F);
        glowVertex(glow, from.x, from.y, from.z, color, fromAlpha);
        glowVertex(glow, to.x, to.y, to.z, color, toAlpha);
        glowVertex(glow, to.x, to.y - toWidth, to.z, color, 0.0F);
        glowVertex(glow, from.x, from.y, from.z, color, fromAlpha);
        glowVertex(glow, from.x, from.y + fromWidth, from.z, color, 0.0F);
        glowVertex(glow, to.x, to.y + toWidth, to.z, color, 0.0F);
        glowVertex(glow, to.x, to.y, to.z, color, toAlpha);
    }

    private void renderTip(VertexConsumer glow, State state) {
        Vector3f tip = new Vector3f(0.0F, TIP_Y, 0.0F);
        float danger = danger(state.fill);
        float beat = 0.5F + 0.5F * Mth.sin(state.clock * (0.15F + 0.35F * danger));
        float size = 0.16F + state.power * (0.16F + 0.2F * state.fill + 0.06F * beat);
        sphere(glow, tip, size, WHITE, 0.3F + 0.6F * state.power);
        sphere(glow, tip, size * 1.7F, state.gas, 0.2F + 0.35F * state.power);
        sphere(glow, tip, size * 2.7F, state.gas, 0.18F * state.power);
        crownGlow(glow, state, 1.55F, 13.3F, 8, 0.03F);
        crownGlow(glow, state, 1.1F, 12.3F, 6, -0.045F);
    }

    private void crownGlow(VertexConsumer glow, State state, float radius, float height, int plates, float speed) {
        float half = radius * Mth.PI / plates * 0.72F;
        float alpha = 0.35F + 0.6F * state.power;
        for (int i = 0; i < plates; i++) {
            Matrix4f frame = crownFrame(state, radius, height, plates, speed, i);
            for (int side = -1; side <= 1; side += 2) {
                float x = side * 0.135F;
                glowPoint(glow, frame.transformPosition(new Vector3f(x, -0.05F, -half)), state.gas, alpha);
                glowPoint(glow, frame.transformPosition(new Vector3f(x, 0.05F, -half)), state.gas, alpha);
                glowPoint(glow, frame.transformPosition(new Vector3f(x, 0.05F, half)), state.gas, alpha);
                glowPoint(glow, frame.transformPosition(new Vector3f(x, -0.05F, half)), state.gas, alpha);
            }
        }
    }

    private void renderSpike(VertexConsumer glow, State state) {
        int pulses = 4;
        float half = 0.53F;
        for (int i = 0; i < pulses; i++) {
            float phase = state.clock * 0.022F + (float) i / pulses;
            phase -= Mth.floor(phase);
            float y = Mth.lerp(phase, SPIKE_BOTTOM, SPIKE_TOP - 0.45F);
            float alpha = 0.9F * Mth.sin(phase * Mth.PI) * state.power;
            for (int side = 0; side < 4; side++) {
                float angle = side * Mth.HALF_PI;
                float nx = Mth.cos(angle) * half;
                float nz = Mth.sin(angle) * half;
                glowVertex(glow, nx - nz, y, nz + nx, state.gas, 0.0F);
                glowVertex(glow, nx + nz, y, nz - nx, state.gas, 0.0F);
                glowVertex(glow, nx + nz, y + 0.45F, nz - nx, mix(state.gas, WHITE, 0.4F), alpha);
                glowVertex(glow, nx - nz, y + 0.45F, nz + nx, mix(state.gas, WHITE, 0.4F), alpha);
            }
        }
    }

    private void renderLightning(VertexConsumer glow, State state, float strength) {
        int tick = (int) (state.clock / 3.0F);
        Vector3f tip = new Vector3f(0.0F, TIP_Y, 0.0F);
        for (int rib = 0; rib < 4; rib++) {
            for (int side = -1; side <= 1; side += 2) {
                int seed = tick * 389 + rib * 7919 + side * 53;
                if (hash(seed) < 0.1F) {
                    continue;
                }
                float height = LINE_HEIGHTS[2 + (seed & 1)];
                float radius = ribRadius(height);
                float angle = rib * Mth.HALF_PI;
                Vector3f from = new Vector3f(Mth.cos(angle) * radius - Mth.sin(angle) * side * 1.7F, height,
                        Mth.sin(angle) * radius + Mth.cos(angle) * side * 1.7F);
                Vector3f previous = from;
                int segments = 11;
                for (int i = 1; i <= segments; i++) {
                    float t = (float) i / segments;
                    float jitter = 0.75F * Mth.sin(t * Mth.PI);
                    Vector3f point = new Vector3f(from).lerp(tip, t)
                            .add(hash(seed + i * 3) * jitter, hash(seed + i * 3 + 1) * jitter, hash(seed + i * 3 + 2) * jitter);
                    tube(glow, previous, point, 0.045F, 0.045F, WHITE, 0.95F * strength);
                    tube(glow, previous, point, 0.15F, 0.15F, SAIL_LOW[2], 0.4F * strength);
                    previous = point;
                }
            }
        }
    }

    public static void init() {}
}
