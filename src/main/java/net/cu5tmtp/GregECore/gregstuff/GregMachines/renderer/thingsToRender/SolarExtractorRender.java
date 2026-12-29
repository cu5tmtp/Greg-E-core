package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.Codec;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.solar.SolarExtractor;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Axes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.LocalRender;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;

import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.mix;
import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.rgb;
import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.smooth;

public class SolarExtractorRender extends LocalRender<SolarExtractor, SolarExtractorRender> {

    public static final Codec<SolarExtractorRender> CODEC = Codec.unit(new SolarExtractorRender());
    public static final DynamicRenderType<SolarExtractor, SolarExtractorRender> TYPE = new DynamicRenderType<>(SolarExtractorRender.CODEC);

    private static final ResourceLocation COIL = GregECore.id("block/coils/machine_coil_crepkium");
    private static final ResourceLocation COIL_CTM = GregECore.id("block/coils/machine_coil_crepkium_ctm");
    private static final ResourceLocation COIL_ACTIVE = GregECore.id("block/coils/machine_coil_crepkium_active");
    private static final ResourceLocation COIL_ACTIVE_CTM = GregECore.id("block/coils/machine_coil_crepkium_active_ctm");

    private static final float WORKING_GAP = 0.07F;
    private static final float WORKING_SCALE = 0.91F;
    private static final float WAITING_POWER = 0.3F;
    private static final float TURN_TICKS = 16.0F;
    private static final float SOLVE_TICKS = 5.0F;
    private static final int SCRAMBLE_TURNS = 9;

    private static final float LEG_DISTANCE = 8.0F;
    private static final float LEG_BOTTOM = 0.5F;
    private static final float LEG_LENGTH = 6.0F;
    private static final float ARM_OUTER = 8.5F;
    private static final float ARM_INNER = 2.5F;
    private static final float PATH_LENGTH = LEG_LENGTH + ARM_OUTER - ARM_INNER;
    private static final float PULSE_SPACING = 4.0F;
    private static final float PULSE_LENGTH = 1.9F;
    private static final float PULSE_HALF_WIDTH = 0.52F;

    private static final float[][] LAYER_COLORS = {rgb(0xFFC93C), rgb(0xFF7418), rgb(0xA8DCFF)};
    private static final float[] RED = rgb(0xFF2616);
    private static final float[] WHITE = {1.0F, 1.0F, 1.0F};
    private static final float[] INNER_METAL = rgb(0x2A1030);

    private static final Quaternionf CORNER = new Quaternionf().rotationTo(
            new Vector3f(1.0F, 1.0F, 1.0F).normalize(), new Vector3f(0.0F, 1.0F, 0.0F));

    private record Turn(int axis, int slice, int direction) {

        private Turn inverse() {
            return new Turn(axis, slice, -direction);
        }

        private boolean undoes(@Nullable Turn other) {
            return other != null && axis == other.axis && slice == other.slice && direction == -other.direction;
        }

        private Vector3f axisVector() {
            return new Vector3f(axis == 0 ? 1.0F : 0.0F, axis == 1 ? 1.0F : 0.0F, axis == 2 ? 1.0F : 0.0F);
        }
    }

    private static class Piece {
        private final Vector3f home;
        private final Vector3f position;
        private final Matrix3f rotation = new Matrix3f();

        private Piece(int x, int y, int z) {
            home = new Vector3f(x, y, z);
            position = new Vector3f(x, y, z);
        }

        private boolean isIn(@Nullable Turn turn) {
            return turn != null && Math.round(position.get(turn.axis)) == turn.slice;
        }
    }

    private static class State {
        private final List<Piece> pieces = new ArrayList<>(26);
        private final Deque<Turn> history = new ArrayDeque<>();
        private final Random random = new Random();
        private double lastTime = Double.NaN;
        private float power;
        private float flow;
        private float alarm;
        private float spin;
        private float clock;
        private float pulse;
        private float[] color;
        private boolean solving;
        @Nullable
        private Turn turn;
        private float turned;

        private State() {
            for (int x = -1; x <= 1; x++) {
                for (int y = -1; y <= 1; y++) {
                    for (int z = -1; z <= 1; z++) {
                        if (x != 0 || y != 0 || z != 0) {
                            pieces.add(new Piece(x, y, z));
                        }
                    }
                }
            }
        }
    }

    private final Map<SolarExtractor, State> states = new WeakHashMap<>();

    public SolarExtractorRender() {
        super(20.0D, 8, 12, 18);
    }

    @Override
    public DynamicRenderType<SolarExtractor, SolarExtractorRender> getType() {
        return TYPE;
    }

    @Override
    protected boolean isVisible(SolarExtractor machine) {
        if (!machine.isFormed()) {
            states.remove(machine);
            return false;
        }
        return true;
    }

    @Override
    public void render(SolarExtractor machine, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        Level level = machine.getLevel();
        if (level == null) {
            return;
        }
        RecipeLogic logic = machine.getRecipeLogic();
        float[] layerColor = LAYER_COLORS[Mth.clamp(machine.getActiveLayer(), 1, LAYER_COLORS.length) - 1];
        double now = level.getGameTime() + (double) partialTick;
        State state = states.computeIfAbsent(machine, key -> new State());
        advance(state, now, logic.isWorking(), logic.isWaiting(), layerColor);

        float flicker = 0.6F + 0.4F * Mth.sin((float) (now % 1000.0D) * 0.35F);
        float glowing = state.power * Mth.lerp(state.alarm, 1.0F, flicker);
        float[] color = mix(state.color, RED, state.alarm);

        Axes axes = Axes.of(machine);
        metalLight = cubeLight(level, SolarExtractor.cubeCenter(machine.getPos(), axes));
        Vector3f center = axes.at(0.0F, SolarExtractor.CUBE_HEIGHT, SolarExtractor.CUBE_DISTANCE);
        Matrix4f cube = cubeFrame(state);
        TextureAtlasSprite coil = sprite(COIL);
        TextureAtlasSprite coilCtm = sprite(COIL_CTM);
        TextureAtlasSprite active = sprite(COIL_ACTIVE);
        TextureAtlasSprite activeCtm = sprite(COIL_ACTIVE_CTM);

        poseStack.pushPose();
        poseStack.translate(center.x, center.y, center.z);
        usePose(poseStack);
        VertexConsumer solid = buffer.getBuffer(RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS));
        renderCube(solid, state, cube, coil, coilCtm, INNER_METAL, 1.0F, 0.0F, metalLight);
        if (glowing > 0.0F) {
            VertexConsumer glow = buffer.getBuffer(RenderType.entityTranslucentEmissive(InventoryMenu.BLOCK_ATLAS));
            renderCube(glow, state, cube, active, activeCtm, mix(color, WHITE, 0.25F), glowing, 0.01F, FULL_BRIGHT);
            sphere(glow, new Vector3f(), 1.9F, color, 0.06F * glowing);
            sphere(glow, new Vector3f(), 2.35F, color, 0.05F * glowing);
        }
        poseStack.popPose();

        if (state.flow > 0.0F) {
            poseStack.pushPose();
            poseStack.mulPoseMatrix(axes.matrix());
            poseStack.translate(0.0F, 0.0F, SolarExtractor.CUBE_DISTANCE);
            usePose(poseStack);
            renderFlow(buffer.getBuffer(RenderType.entityTranslucentEmissive(InventoryMenu.BLOCK_ATLAS)), state);
            poseStack.popPose();
        }
    }

    private static int cubeLight(Level level, BlockPos center) {
        int block = 0;
        int sky = 0;
        for (Direction direction : Direction.values()) {
            int light = LevelRenderer.getLightColor(level, center.relative(direction, 2));
            block = Math.max(block, LightTexture.block(light));
            sky = Math.max(sky, LightTexture.sky(light));
        }
        return LightTexture.pack(block, sky);
    }

    private static void advance(State state, double now, boolean working, boolean waiting, float[] layerColor) {
        float power = working ? 1.0F : waiting ? WAITING_POWER : 0.0F;
        float flow = working ? 1.0F : 0.0F;
        float alarm = waiting ? 1.0F : 0.0F;
        if (Double.isNaN(state.lastTime)) {
            state.power = power;
            state.flow = flow;
            state.alarm = alarm;
            state.color = layerColor;
        } else {
            float delta = (float) Mth.clamp(now - state.lastTime, 0.0D, 5.0D);
            state.power = Mth.approach(state.power, power, delta * 0.022F);
            state.flow = Mth.approach(state.flow, flow, delta * 0.04F);
            state.alarm = Mth.approach(state.alarm, alarm, delta * 0.08F);
            state.color = mix(state.color, layerColor, Math.min(1.0F, delta * 0.08F));
            state.spin = (state.spin + delta * Mth.lerp(state.power, 0.014F, 0.055F)) % Mth.TWO_PI;
            state.clock += delta * state.power;
            state.pulse = (state.pulse + delta * 0.15F * state.flow) % PULSE_SPACING;
            advanceTurn(state, delta, working, waiting);
        }
        state.lastTime = now;
    }

    private static void advanceTurn(State state, float delta, boolean working, boolean waiting) {
        if (state.turn == null) {
            state.turn = nextTurn(state, working, waiting);
            state.turned = 0.0F;
        }
        if (state.turn == null) {
            return;
        }
        state.turned += delta / (working || waiting ? TURN_TICKS : SOLVE_TICKS);
        if (state.turned >= 1.0F) {
            finishTurn(state, state.turn);
            state.turn = null;
        }
    }

    @Nullable
    private static Turn nextTurn(State state, boolean working, boolean waiting) {
        if (waiting) {
            return null;
        }
        if (state.history.isEmpty()) {
            state.solving = false;
        }
        if (!working || state.solving) {
            return state.history.isEmpty() ? null : state.history.pop().inverse();
        }
        Turn turn;
        do {
            turn = new Turn(state.random.nextInt(3), state.random.nextInt(3) - 1, state.random.nextBoolean() ? 1 : -1);
        } while (turn.undoes(state.history.peek()));
        state.history.push(turn);
        state.solving = state.history.size() >= SCRAMBLE_TURNS;
        return turn;
    }

    private static void finishTurn(State state, Turn turn) {
        Matrix3f quarter = new Matrix3f().rotation(turn.direction * Mth.HALF_PI, turn.axisVector());
        for (Piece piece : state.pieces) {
            if (piece.isIn(turn)) {
                quarter.transform(piece.position).round();
                quarter.mul(piece.rotation, piece.rotation);
                Vector3f column = new Vector3f();
                for (int i = 0; i < 3; i++) {
                    piece.rotation.setColumn(i, piece.rotation.getColumn(i, column).round());
                }
            }
        }
    }

    private static Matrix4f cubeFrame(State state) {
        float lean = smooth(state.power);
        return new Matrix4f()
                .rotateX(Mth.sin(state.clock * 0.023F) * 0.3F * lean)
                .rotateZ(Mth.sin(state.clock * 0.017F) * 0.3F * lean)
                .rotateY(state.spin)
                .rotate(new Quaternionf().slerp(CORNER, lean))
                .scale(Mth.lerp(lean, 1.0F, WORKING_SCALE));
    }

    private void renderCube(VertexConsumer buffer, State state, Matrix4f cube, TextureAtlasSprite single, TextureAtlasSprite connected,
                            float[] innerColor, float alpha, float offset, int light) {
        float spacing = 1.0F + WORKING_GAP * smooth(state.power);
        boolean closed = spacing <= 1.0F && state.turn == null;
        Matrix4f twisted = cube;
        if (state.turn != null) {
            float angle = smooth(state.turned * 1.2F) * Mth.HALF_PI * state.turn.direction;
            twisted = new Matrix4f(cube).rotate(angle, state.turn.axisVector());
        }
        for (Piece piece : state.pieces) {
            Matrix4f frame = new Matrix4f(piece.isIn(state.turn) ? twisted : cube)
                    .translate(piece.position.x * spacing, piece.position.y * spacing, piece.position.z * spacing)
                    .mul(new Matrix4f(piece.rotation));
            for (Direction side : Direction.values()) {
                Vector3f normal = side.step();
                Vector3f up = side.getAxis() == Direction.Axis.Y ? new Vector3f(0.0F, 0.0F, -normal.y) : new Vector3f(0.0F, 1.0F, 0.0F);
                Vector3f right = new Vector3f(up).cross(normal);
                if (piece.home.dot(normal) > 0.5F) {
                    renderCoilFace(buffer, frame, piece.home, normal, right, up, single, connected, alpha, offset, light);
                } else if (!closed) {
                    quad(buffer, frame, normal, right, up, -0.5F, 0.5F, -0.5F, 0.5F, offset,
                            innerColor, alpha, whiteU, whiteU, whiteV, whiteV, light);
                }
            }
        }
    }

    private void renderCoilFace(VertexConsumer buffer, Matrix4f frame, Vector3f home, Vector3f normal, Vector3f right, Vector3f up,
                                TextureAtlasSprite single, TextureAtlasSprite connected, float alpha, float offset, int light) {
        float column = home.dot(right);
        float row = home.dot(up);
        for (int i = 0; i < 4; i++) {
            int x = i & 1;
            int y = i >> 1;
            boolean horizontal = x == 0 ? column > -0.5F : column < 0.5F;
            boolean vertical = y == 0 ? row < 0.5F : row > -0.5F;
            float u = x * 8.0F;
            float v = y * 8.0F;
            float size = 8.0F;
            TextureAtlasSprite sprite = single;
            if (horizontal || vertical) {
                sprite = connected;
                u = (u + (horizontal ? 0.0F : 16.0F)) * 0.5F;
                v = (v + (vertical ? 0.0F : 16.0F)) * 0.5F;
                size = 4.0F;
            }
            float left = x * 0.5F - 0.5F;
            float top = 0.5F - y * 0.5F;
            quad(buffer, frame, normal, right, up, left, left + 0.5F, top, top - 0.5F, offset, WHITE, alpha,
                    sprite.getU(u), sprite.getU(u + size), sprite.getV(v), sprite.getV(v + size), light);
        }
    }

    private void quad(VertexConsumer buffer, Matrix4f frame, Vector3f normal, Vector3f right, Vector3f up,
                      float x0, float x1, float y0, float y1, float offset, float[] color, float alpha,
                      float u0, float u1, float v0, float v1, int light) {
        Vector3f n = frame.transformDirection(normal, new Vector3f()).normalize();
        Vector3f center = new Vector3f(normal).mul(0.5F + offset);
        corner(buffer, frame, center, right, up, x0, y0, n, color, alpha, u0, v0, light);
        corner(buffer, frame, center, right, up, x0, y1, n, color, alpha, u0, v1, light);
        corner(buffer, frame, center, right, up, x1, y1, n, color, alpha, u1, v1, light);
        corner(buffer, frame, center, right, up, x1, y0, n, color, alpha, u1, v0, light);
    }

    private void corner(VertexConsumer buffer, Matrix4f frame, Vector3f center, Vector3f right, Vector3f up, float x, float y,
                        Vector3f n, float[] color, float alpha, float u, float v, int light) {
        Vector3f p = frame.transformPosition(new Vector3f(center)
                .add(right.x * x + up.x * y, right.y * x + up.y * y, right.z * x + up.z * y));
        buffer.vertex(pose, p.x, p.y, p.z)
                .color(color[0], color[1], color[2], Mth.clamp(alpha, 0.0F, 1.0F))
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light)
                .normal(normal, n.x, n.y, n.z)
                .endVertex();
    }

    private void renderFlow(VertexConsumer glow, State state) {
        float[] bright = mix(state.color, WHITE, 0.45F);
        for (int arm = 0; arm < 4; arm++) {
            Vector3f out = new Vector3f(arm == 0 ? 1.0F : arm == 1 ? -1.0F : 0.0F, 0.0F, arm == 2 ? 1.0F : arm == 3 ? -1.0F : 0.0F);
            for (float head = state.pulse; head < PATH_LENGTH + PULSE_LENGTH; head += PULSE_SPACING) {
                renderPulse(glow, out, head, bright, 0.8F * state.flow);
            }
            Vector3f from = new Vector3f(out).mul(ARM_INNER).add(0.0F, SolarExtractor.CUBE_HEIGHT, 0.0F);
            Vector3f to = new Vector3f(out).mul(1.1F).add(0.0F, SolarExtractor.CUBE_HEIGHT, 0.0F);
            float beat = 0.75F + 0.25F * Mth.cos(state.pulse / PULSE_SPACING * Mth.TWO_PI);
            tube(glow, from, to, 0.34F * beat, 0.16F * beat, state.color, 0.35F * state.flow);
            tube(glow, from, to, 0.16F * beat, 0.07F * beat, WHITE, 0.7F * state.flow);
        }
    }

    private void renderPulse(VertexConsumer glow, Vector3f out, float head, float[] color, float alpha) {
        float tail = head - PULSE_LENGTH;
        renderPulsePart(glow, out, head, tail, 0.0F, LEG_LENGTH, color, alpha);
        renderPulsePart(glow, out, head, tail, LEG_LENGTH, PATH_LENGTH, color, alpha);
    }

    private void renderPulsePart(VertexConsumer glow, Vector3f out, float head, float tail, float start, float end,
                                 float[] color, float alpha) {
        float from = Math.max(tail, start);
        float to = Math.min(head, end);
        if (from >= to) {
            return;
        }
        boolean leg = end <= LEG_LENGTH;
        Vector3f a = pathPoint(out, from, leg);
        Vector3f b = pathPoint(out, to, leg);
        Vector3f side = new Vector3f(out.z, 0.0F, -out.x).mul(PULSE_HALF_WIDTH);
        Vector3f other = (leg ? new Vector3f(out) : new Vector3f(0.0F, 1.0F, 0.0F)).mul(PULSE_HALF_WIDTH);
        float fromAlpha = alpha * (from - tail) / PULSE_LENGTH;
        float toAlpha = alpha * (to - tail) / PULSE_LENGTH;
        for (int i = 0; i < 4; i++) {
            Vector3f first = edge(side, other, i);
            Vector3f second = edge(side, other, i + 1);
            glowPoint(glow, new Vector3f(a).add(first), color, fromAlpha);
            glowPoint(glow, new Vector3f(a).add(second), color, fromAlpha);
            glowPoint(glow, new Vector3f(b).add(second), color, toAlpha);
            glowPoint(glow, new Vector3f(b).add(first), color, toAlpha);
        }
    }

    private static Vector3f pathPoint(Vector3f out, float distance, boolean leg) {
        if (leg) {
            return new Vector3f(out).mul(LEG_DISTANCE).add(0.0F, LEG_BOTTOM + distance, 0.0F);
        }
        return new Vector3f(out).mul(ARM_OUTER - (distance - LEG_LENGTH)).add(0.0F, SolarExtractor.CUBE_HEIGHT, 0.0F);
    }

    private static Vector3f edge(Vector3f side, Vector3f other, int index) {
        int i = index & 3;
        float a = i == 0 || i == 3 ? -1.0F : 1.0F;
        float b = i < 2 ? -1.0F : 1.0F;
        return new Vector3f(side.x * a + other.x * b, side.y * a + other.y * b, side.z * a + other.z * b);
    }

    public static void init() {
    }
}
