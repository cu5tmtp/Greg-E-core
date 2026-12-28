package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.pattern.util.RelativeDirection;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.Codec;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.research.UmbralConstructor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.ForgeHooksClient;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public class UmbralConstructorRender extends DynamicRender<UmbralConstructor, UmbralConstructorRender> {

    public static final Codec<UmbralConstructorRender> CODEC = Codec.unit(new UmbralConstructorRender());
    public static final DynamicRenderType<UmbralConstructor, UmbralConstructorRender> TYPE = new DynamicRenderType<>(UmbralConstructorRender.CODEC);

    private static final int FULL_BRIGHT = 15728880;
    private static final float FINISH_TICKS = 14.0F;
    private static final float FAIL_TICKS = 32.0F;
    private static final float ITEM_SIZE = 1.5F;

    private static final Vector3f CENTER = new Vector3f(0.0F, 4.5F, 4.0F);
    private static final float TOWER_OFFSET = 3.5F;
    private static final float TOWER_HEIGHT = 5.6F;

    private static final Ring OUTER = new Ring(3.35F, 0.22F, 0.28F, 14);
    private static final Ring INNER = new Ring(2.45F, 0.16F, 0.2F, 10);
    private static final int PLATE_SEGMENTS = 6;
    private static final float LENS_RADIUS = 1.44F;

    private static final float[] METAL = rgb(0x3A3344);
    private static final float[] METAL_ALT = rgb(0x322C3B);
    private static final float[] EDGE = rgb(0x8A7C9E);
    private static final float[] GROOVE = rgb(0x17131D);
    private static final float[] HOLDER = rgb(0x54495F);
    private static final float[] HOLDER_LIGHT = rgb(0x9C90AA);
    private static final float[] VIOLET = rgb(0xB25CFF);
    private static final float[] VIOLET_LIGHT = rgb(0xEBD2FF);
    private static final float[] ORANGE = rgb(0xFF8A2A);
    private static final float[] ORANGE_LIGHT = rgb(0xFFE6BE);
    private static final float[] RED = rgb(0xFF2616);
    private static final float[] WHITE = {1.0F, 1.0F, 1.0F};

    private static TextureAtlasSprite WHITE_SPRITE;

    private record Ring(float radius, float halfWidth, float halfHeight, int plates) {}

    private record Poly(List<float[]> points, float[] color, Vector3f normal, TextureAtlasSprite sprite) {}

    private static class State {
        private double lastTime = Double.NaN;
        private float power;
        private float spin;
        private float clock;
        private ItemStack stack = ItemStack.EMPTY;
        private BakedModel model;
        private List<Poly> mesh = List.of();
        private float bottom;
        private float top;
    }

    private final Map<UmbralConstructor, State> states = new WeakHashMap<>();

    private Matrix4f pose;
    private Matrix3f normal;
    private float whiteU;
    private float whiteV;
    private int metalLight = FULL_BRIGHT;

    private final Matrix4f outerFrame = new Matrix4f();
    private final Matrix4f innerFrame = new Matrix4f();
    private final Matrix4f itemFrame = new Matrix4f();

    private static float[] rgb(int color) {
        return new float[]{((color >> 16) & 0xFF) / 255.0F, ((color >> 8) & 0xFF) / 255.0F, (color & 0xFF) / 255.0F};
    }

    public UmbralConstructorRender() {}

    @Override
    public DynamicRenderType<UmbralConstructor, UmbralConstructorRender> getType() {
        return TYPE;
    }

    @Override
    public boolean shouldRender(UmbralConstructor machine, Vec3 cameraPos) {
        return machine.isFormed();
    }

    @Override
    public void render(UmbralConstructor machine, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        Level level = machine.getLevel();
        if (level == null) {
            return;
        }
        if (WHITE_SPRITE == null) {
            WHITE_SPRITE = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                    .apply(ResourceLocation.parse("minecraft:block/white_concrete"));
        }
        whiteU = WHITE_SPRITE.getU(8.0D);
        whiteV = WHITE_SPRITE.getV(8.0D);

        RecipeLogic logic = machine.getRecipeLogic();
        boolean working = logic.isWorking();
        double now = level.getGameTime() + (double) partialTick;
        State state = states.computeIfAbsent(machine, key -> new State());
        advance(state, now, working);

        float finishAge = age(now, machine.getFinishedAt());
        float failAge = age(now, machine.getFailedAt());
        boolean failing = failAge < FAIL_TICKS;
        boolean finishing = !failing && finishAge < FINISH_TICKS;
        float failHeat = failing ? 1.0F - failAge / FAIL_TICKS : 0.0F;

        float progress = -1.0F;
        if (failing) {
            progress = machine.getFailedProgress();
        } else if (finishing) {
            progress = 1.0F;
        } else if (logic.getDuration() > 0 && (working || logic.getProgress() > 0)) {
            progress = Mth.clamp((logic.getProgress() + (working ? partialTick : 0.0F)) / logic.getDuration(), 0.0F, 1.0F);
        }
        ItemStack stack = machine.getDisplayItem();
        boolean showItem = progress >= 0.0F && !stack.isEmpty();

        var front = machine.getFrontFacing();
        var upwards = machine.getUpwardsFacing();
        var flipped = machine.isFlipped();
        Direction right = RelativeDirection.RIGHT.getRelative(front, upwards, flipped);
        Direction up = RelativeDirection.UP.getRelative(front, upwards, flipped);
        Direction back = RelativeDirection.BACK.getRelative(front, upwards, flipped);

        BlockPos lightPos = machine.getPos().relative(up, 4).relative(back, 4);
        int light = LevelRenderer.getLightColor(level, lightPos);
        int blockLight = Math.max(LightTexture.block(light), Math.round(4.0F + 7.0F * state.power));
        metalLight = LightTexture.pack(blockLight, LightTexture.sky(light));

        poseStack.pushPose();
        poseStack.mulPoseMatrix(new Matrix4f(
                right.getStepX(), right.getStepY(), right.getStepZ(), 0.0F,
                up.getStepX(), up.getStepY(), up.getStepZ(), 0.0F,
                back.getStepX(), back.getStepY(), back.getStepZ(), 0.0F,
                0.5F, 0.5F, 0.5F, 1.0F));
        updateFrames(state);

        if (showItem) {
            updateMesh(state, stack, level);
            if (state.mesh.isEmpty() && !failing) {
                renderWholeItem(stack, level, state, progress, poseStack, buffer);
            }
        }

        pose = poseStack.last().pose();
        normal = poseStack.last().normal();

        List<Poly> ghost = new ArrayList<>();
        List<Vector3f[]> cut = new ArrayList<>();
        VertexConsumer solid = buffer.getBuffer(RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS));
        renderMetal(solid, state.clock);
        if (showItem && !state.mesh.isEmpty()) {
            float edge = Mth.lerp(progress, state.bottom, state.top);
            if (failing) {
                renderShatter(solid, state.mesh, edge, failAge);
            } else {
                splitItem(solid, state.mesh, edge, progress < 1.0F, ghost, cut);
            }
        }

        VertexConsumer glow = buffer.getBuffer(RenderType.entityTranslucentEmissive(InventoryMenu.BLOCK_ATLAS));
        renderGhost(glow, ghost, now);
        renderGlow(glow, state, now, failHeat);
        if (failing) {
            renderFailure(glow, failAge);
        } else if (finishing) {
            renderFinish(glow, finishAge);
        } else if (showItem) {
            float edge = state.mesh.isEmpty() ? 0.0F : Mth.lerp(progress, state.bottom, state.top);
            renderBuild(glow, state, cut, edge);
        }
        poseStack.popPose();
    }

    private static float age(double now, long since) {
        double age = now - since;
        if (age < 0.0D) {
            return age > -5.0D ? 0.0F : Float.MAX_VALUE;
        }
        return (float) Math.min(age, 1.0E6D);
    }

    private static void advance(State state, double now, boolean working) {
        float target = working ? 1.0F : 0.0F;
        if (Double.isNaN(state.lastTime)) {
            state.power = target;
            state.spin = (float) (now % 1000.0D) * 0.01F;
        } else {
            float delta = (float) Mth.clamp(now - state.lastTime, 0.0D, 5.0D);
            float step = delta * 0.05F;
            state.power += Mth.clamp(target - state.power, -step, step);
            state.spin += delta * Mth.lerp(state.power, 0.004F, 0.032F);
            state.clock += delta * state.power;
        }
        state.lastTime = now;
    }

    private void updateFrames(State state) {
        float spin = state.spin;
        outerFrame.identity().translate(CENTER)
                .rotateY(spin * 0.55F).rotateX(0.5F + spin).rotateY(spin * 0.4F);
        innerFrame.identity().translate(CENTER)
                .rotateY(-spin * 0.8F).rotateZ(0.9F - spin * 1.25F).rotateY(slide(state.clock));
        itemFrame.identity().translate(CENTER).rotateY(state.clock * 0.025F);
    }

    private static float slide(float clock) {
        float step = clock / 70.0F;
        float whole = Mth.floor(step);
        return (whole + smooth(Math.min(1.0F, (step - whole) * 2.5F))) * 1.25F;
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

    private static float[] mix(float[] from, float[] to, float t) {
        return new float[]{Mth.lerp(t, from[0], to[0]), Mth.lerp(t, from[1], to[1]), Mth.lerp(t, from[2], to[2])};
    }

    private static float[] shade(float[] color, float factor) {
        return new float[]{Math.min(1.0F, color[0] * factor), Math.min(1.0F, color[1] * factor), Math.min(1.0F, color[2] * factor)};
    }

    private void renderMetal(VertexConsumer solid, float clock) {
        renderRing(solid, outerFrame, OUTER);
        renderRing(solid, innerFrame, INNER);
        renderHolder(solid, 0.0F);
        renderHolder(solid, Mth.PI);
        for (Vector3f mount : mounts()) {
            Matrix4f frame = new Matrix4f().translate(mount).rotateY(Mth.HALF_PI * 0.5F);
            box(solid, frame, 0.0F, 0.0F, 0.0F, 0.2F, 0.26F, 0.2F, HOLDER);
            box(solid, frame, 0.0F, 0.0F, 0.0F, 0.23F, 0.07F, 0.23F, HOLDER_LIGHT);
        }
    }

    private static List<Vector3f> mounts() {
        List<Vector3f> mounts = new ArrayList<>(4);
        for (int i = 0; i < 4; i++) {
            float x = (i & 1) == 0 ? -TOWER_OFFSET : TOWER_OFFSET;
            float z = (i & 2) == 0 ? -TOWER_OFFSET : TOWER_OFFSET;
            mounts.add(new Vector3f(x, TOWER_HEIGHT, CENTER.z + z));
        }
        return mounts;
    }

    private static float[][] profile(Ring ring, float scale) {
        float w = ring.halfWidth * scale;
        float h = ring.halfHeight * scale;
        float c = Math.min(w, h) * 0.3F;
        return new float[][]{
                {w, -h + c}, {w, h - c}, {w - c, h}, {-w + c, h},
                {-w, h - c}, {-w, -h + c}, {-w + c, -h}, {w - c, -h}
        };
    }

    private static Vector3f ringPoint(Ring ring, float[] point, float angle) {
        float distance = ring.radius + point[0];
        return new Vector3f(Mth.cos(angle) * distance, point[1], Mth.sin(angle) * distance);
    }

    private void renderRing(VertexConsumer solid, Matrix4f frame, Ring ring) {
        int segments = ring.plates * PLATE_SEGMENTS;
        float[][] plate = profile(ring, 1.0F);
        float[][] groove = profile(ring, 0.78F);
        for (int i = 0; i < segments; i++) {
            boolean isGroove = i % PLATE_SEGMENTS == 0;
            float a0 = i * Mth.TWO_PI / segments;
            float a1 = (i + 1) * Mth.TWO_PI / segments;
            float middle = (a0 + a1) * 0.5F;
            float[][] shape = isGroove ? groove : plate;
            float[] base = (i / PLATE_SEGMENTS) % 2 == 0 ? METAL : METAL_ALT;
            for (int e = 0; e < 8; e++) {
                float[] from = shape[e];
                float[] to = shape[(e + 1) % 8];
                float radial = to[1] - from[1];
                float axial = from[0] - to[0];
                Vector3f faceNormal = new Vector3f(Mth.cos(middle) * radial, axial, Mth.sin(middle) * radial).normalize();
                float[] color = isGroove ? GROOVE : e % 2 == 1 ? EDGE : base;
                face(solid, frame, ringPoint(ring, from, a0), ringPoint(ring, to, a0),
                        ringPoint(ring, to, a1), ringPoint(ring, from, a1), faceNormal, color);
                if (isGroove) {
                    Vector3f along = new Vector3f(-Mth.sin(a0), 0.0F, Mth.cos(a0));
                    face(solid, frame, ringPoint(ring, plate[e], a0), ringPoint(ring, plate[(e + 1) % 8], a0),
                            ringPoint(ring, to, a0), ringPoint(ring, from, a0), along, HOLDER);
                    Vector3f against = new Vector3f(Mth.sin(a1), 0.0F, -Mth.cos(a1));
                    face(solid, frame, ringPoint(ring, plate[e], a1), ringPoint(ring, plate[(e + 1) % 8], a1),
                            ringPoint(ring, to, a1), ringPoint(ring, from, a1), against, HOLDER);
                }
            }
        }
    }

    private void renderHolder(VertexConsumer solid, float angle) {
        Matrix4f frame = new Matrix4f(innerFrame).rotateY(angle);
        float r = INNER.radius;
        box(solid, frame, r, 0.0F, 0.0F, INNER.halfWidth + 0.06F, INNER.halfHeight + 0.06F, 0.3F, HOLDER);
        box(solid, frame, r, 0.0F, 0.24F, INNER.halfWidth + 0.09F, INNER.halfHeight + 0.09F, 0.04F, HOLDER_LIGHT);
        box(solid, frame, r, 0.0F, -0.24F, INNER.halfWidth + 0.09F, INNER.halfHeight + 0.09F, 0.04F, HOLDER_LIGHT);
        box(solid, frame, r - 0.42F, 0.0F, 0.0F, 0.22F, 0.1F, 0.1F, METAL);
        box(solid, frame, r - 0.7F, 0.0F, 0.0F, 0.18F, 0.17F, 0.17F, HOLDER);
        box(solid, frame, r - 0.66F, 0.21F, 0.0F, 0.12F, 0.05F, 0.05F, HOLDER_LIGHT);
        box(solid, frame, r - 0.66F, -0.21F, 0.0F, 0.12F, 0.05F, 0.05F, HOLDER_LIGHT);
        box(solid, frame, r - 0.66F, 0.0F, 0.21F, 0.12F, 0.05F, 0.05F, HOLDER_LIGHT);
        box(solid, frame, r - 0.66F, 0.0F, -0.21F, 0.12F, 0.05F, 0.05F, HOLDER_LIGHT);
        box(solid, frame, r - 0.93F, 0.0F, 0.0F, 0.06F, 0.1F, 0.1F, HOLDER_LIGHT);
    }

    private void box(VertexConsumer solid, Matrix4f frame, float x, float y, float z, float hx, float hy, float hz, float[] color) {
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

    private void face(VertexConsumer solid, Matrix4f frame, Vector3f a, Vector3f b, Vector3f c, Vector3f d,
                      Vector3f faceNormal, float[] color) {
        Vector3f n = frame.transformDirection(faceNormal, new Vector3f());
        solidVertex(solid, frame.transformPosition(a), n, color, whiteU, whiteV, metalLight);
        solidVertex(solid, frame.transformPosition(b), n, color, whiteU, whiteV, metalLight);
        solidVertex(solid, frame.transformPosition(c), n, color, whiteU, whiteV, metalLight);
        solidVertex(solid, frame.transformPosition(d), n, color, whiteU, whiteV, metalLight);
    }

    private void solidVertex(VertexConsumer solid, Vector3f p, Vector3f n, float[] color, float u, float v, int light) {
        solid.vertex(pose, p.x, p.y, p.z)
                .color(color[0], color[1], color[2], 1.0F)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light)
                .normal(normal, n.x, n.y, n.z)
                .endVertex();
    }

    private void updateMesh(State state, ItemStack stack, Level level) {
        Minecraft minecraft = Minecraft.getInstance();
        BakedModel model = minecraft.getItemRenderer().getModel(stack, level, null, 0);
        if (model == state.model && ItemStack.isSameItemSameTags(stack, state.stack)) {
            return;
        }
        state.model = model;
        state.stack = stack.copy();
        state.mesh = List.of();
        state.bottom = -ITEM_SIZE * 0.5F;
        state.top = ITEM_SIZE * 0.5F;
        if (model.isCustomRenderer()) {
            return;
        }
        PoseStack itemPose = new PoseStack();
        BakedModel transformed = ForgeHooksClient.handleCameraTransforms(itemPose, model, ItemDisplayContext.FIXED, false);
        if (transformed.isCustomRenderer()) {
            return;
        }
        itemPose.translate(-0.5F, -0.5F, -0.5F);
        Matrix4f matrix = itemPose.last().pose();
        Matrix3f normalMatrix = itemPose.last().normal();
        List<Poly> mesh = new ArrayList<>();
        RandomSource random = RandomSource.create();
        for (BakedModel pass : transformed.getRenderPasses(stack, true)) {
            for (int side = 0; side <= 6; side++) {
                random.setSeed(42L);
                Direction direction = side == 6 ? null : Direction.values()[side];
                for (BakedQuad quad : pass.getQuads(null, direction, random)) {
                    mesh.add(readQuad(quad, stack, matrix, normalMatrix));
                }
            }
        }
        if (mesh.isEmpty()) {
            return;
        }
        float minY = Float.MAX_VALUE;
        float maxY = -Float.MAX_VALUE;
        float reach = 0.0F;
        for (Poly poly : mesh) {
            for (float[] p : poly.points) {
                minY = Math.min(minY, p[1]);
                maxY = Math.max(maxY, p[1]);
                reach = Math.max(reach, Mth.sqrt(p[0] * p[0] + p[2] * p[2]));
            }
        }
        float scale = ITEM_SIZE / Math.max(0.05F, Math.max(maxY - minY, reach * 2.0F));
        float middle = (minY + maxY) * 0.5F;
        for (Poly poly : mesh) {
            for (float[] p : poly.points) {
                p[0] *= scale;
                p[1] = (p[1] - middle) * scale;
                p[2] *= scale;
            }
        }
        state.mesh = mesh;
        state.bottom = (minY - middle) * scale;
        state.top = (maxY - middle) * scale;
    }

    private static Poly readQuad(BakedQuad quad, ItemStack stack, Matrix4f matrix, Matrix3f normalMatrix) {
        int[] data = quad.getVertices();
        int stride = data.length / 4;
        List<float[]> points = new ArrayList<>(4);
        for (int i = 0; i < 4; i++) {
            int o = i * stride;
            Vector3f p = matrix.transformPosition(new Vector3f(Float.intBitsToFloat(data[o]),
                    Float.intBitsToFloat(data[o + 1]), Float.intBitsToFloat(data[o + 2])));
            points.add(new float[]{p.x, p.y, p.z, Float.intBitsToFloat(data[o + 4]), Float.intBitsToFloat(data[o + 5])});
        }
        float[] color = WHITE;
        if (quad.isTinted()) {
            color = rgb(Minecraft.getInstance().getItemColors().getColor(stack, quad.getTintIndex()));
        }
        Vector3f n = normalMatrix.transform(quad.getDirection().step()).normalize();
        return new Poly(points, color, n, quad.getSprite());
    }

    private void renderWholeItem(ItemStack stack, Level level, State state, float progress, PoseStack poseStack, MultiBufferSource buffer) {
        float scale = ITEM_SIZE * Math.max(0.05F, progress);
        poseStack.pushPose();
        poseStack.translate(CENTER.x, CENTER.y, CENTER.z);
        poseStack.mulPose(new Quaternionf().rotateY(state.clock * 0.025F));
        poseStack.scale(scale, scale, scale);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, poseStack, buffer, level, 0);
        poseStack.popPose();
    }

    private static List<float[]> clip(List<float[]> points, int axis, float limit, boolean below, List<float[]> crossings) {
        List<float[]> result = new ArrayList<>(points.size() + 1);
        for (int i = 0; i < points.size(); i++) {
            float[] current = points.get(i);
            float[] next = points.get((i + 1) % points.size());
            float d0 = below ? limit - current[axis] : current[axis] - limit;
            float d1 = below ? limit - next[axis] : next[axis] - limit;
            if (d0 >= 0.0F) {
                result.add(current);
            }
            if ((d0 > 0.0F && d1 < 0.0F) || (d0 < 0.0F && d1 > 0.0F)) {
                float t = d0 / (d0 - d1);
                float[] crossing = new float[5];
                for (int k = 0; k < 5; k++) {
                    crossing[k] = Mth.lerp(t, current[k], next[k]);
                }
                result.add(crossing);
                if (crossings != null) {
                    crossings.add(crossing);
                }
            }
        }
        return result;
    }

    private void splitItem(VertexConsumer solid, List<Poly> mesh, float edge, boolean building, List<Poly> ghost, List<Vector3f[]> cut) {
        for (Poly poly : mesh) {
            if (!building) {
                emit(solid, poly, poly.points, itemFrame, 1.0F);
                continue;
            }
            List<float[]> crossings = new ArrayList<>(2);
            List<float[]> built = clip(poly.points, 1, edge, true, crossings);
            if (built.size() >= 3) {
                emit(solid, poly, built, itemFrame, 1.0F);
            }
            List<float[]> missing = clip(poly.points, 1, edge, false, null);
            if (missing.size() >= 3) {
                ghost.add(new Poly(missing, poly.color, poly.normal, poly.sprite));
            }
            if (crossings.size() == 2) {
                traceCut(poly.sprite, crossings.get(0), crossings.get(1), cut);
            }
        }
    }

    private static void traceCut(TextureAtlasSprite sprite, float[] from, float[] to, List<Vector3f[]> cut) {
        float dx = to[0] - from[0];
        float dz = to[2] - from[2];
        int steps = Mth.clamp(Mth.ceil(Mth.sqrt(dx * dx + dz * dz) / (ITEM_SIZE / 16.0F)), 1, 24);
        for (int i = 0; i < steps; i++) {
            float t0 = (float) i / steps;
            float t1 = (float) (i + 1) / steps;
            float middle = (t0 + t1) * 0.5F;
            if (isOpaque(sprite, Mth.lerp(middle, from[3], to[3]), Mth.lerp(middle, from[4], to[4]))) {
                cut.add(new Vector3f[]{
                        new Vector3f(from[0] + dx * t0, from[1], from[2] + dz * t0),
                        new Vector3f(from[0] + dx * t1, from[1], from[2] + dz * t1)});
            }
        }
    }

    private static boolean isOpaque(TextureAtlasSprite sprite, float u, float v) {
        int width = sprite.contents().width();
        int height = sprite.contents().height();
        int x = Mth.clamp((int) ((u - sprite.getU0()) / (sprite.getU1() - sprite.getU0()) * width), 0, width - 1);
        int y = Mth.clamp((int) ((v - sprite.getV0()) / (sprite.getV1() - sprite.getV0()) * height), 0, height - 1);
        return !sprite.contents().isTransparent(0, x, y);
    }

    private void emit(VertexConsumer solid, Poly poly, List<float[]> points, Matrix4f frame, float brightness) {
        Vector3f n = frame.transformDirection(poly.normal, new Vector3f());
        float[] color = brightness == 1.0F ? poly.color : shade(poly.color, brightness);
        for (int i = 1; i + 1 < points.size(); i += 2) {
            int last = Math.min(i + 2, points.size() - 1);
            emitPoint(solid, points.get(0), n, color, frame);
            emitPoint(solid, points.get(i), n, color, frame);
            emitPoint(solid, points.get(i + 1), n, color, frame);
            emitPoint(solid, points.get(last), n, color, frame);
        }
    }

    private void emitPoint(VertexConsumer solid, float[] p, Vector3f n, float[] color, Matrix4f frame) {
        solidVertex(solid, frame.transformPosition(new Vector3f(p[0], p[1], p[2])), n, color, p[3], p[4], FULL_BRIGHT);
    }

    private void renderShatter(VertexConsumer solid, List<Poly> mesh, float edge, float age) {
        float t = age / FAIL_TICKS;
        int cells = 4;
        float size = ITEM_SIZE / cells;
        Matrix4f[] frames = new Matrix4f[cells * cells * cells];
        for (Poly poly : mesh) {
            List<float[]> built = clip(poly.points, 1, edge, true, null);
            for (int cx = 0; cx < cells; cx++) {
                List<float[]> sliceX = slice(built, 0, cx, cells, size);
                if (sliceX.size() < 3) continue;
                for (int cy = 0; cy < cells; cy++) {
                    List<float[]> sliceY = slice(sliceX, 1, cy, cells, size);
                    if (sliceY.size() < 3) continue;
                    for (int cz = 0; cz < cells; cz++) {
                        List<float[]> piece = slice(sliceY, 2, cz, cells, size);
                        if (piece.size() < 3) continue;
                        int id = (cx * cells + cy) * cells + cz;
                        if (frames[id] == null) {
                            frames[id] = shardFrame(id, new Vector3f((cx + 0.5F) * size - ITEM_SIZE * 0.5F,
                                    (cy + 0.5F) * size - ITEM_SIZE * 0.5F, (cz + 0.5F) * size - ITEM_SIZE * 0.5F), age, t);
                        }
                        emit(solid, poly, piece, frames[id], 1.0F - 0.75F * t);
                    }
                }
            }
        }
    }

    private static List<float[]> slice(List<float[]> points, int axis, int cell, int cells, float size) {
        List<float[]> result = points;
        if (cell > 0) {
            result = clip(result, axis, cell * size - ITEM_SIZE * 0.5F, false, null);
        }
        if (cell < cells - 1 && result.size() >= 3) {
            result = clip(result, axis, (cell + 1) * size - ITEM_SIZE * 0.5F, true, null);
        }
        return result;
    }

    private Matrix4f shardFrame(int id, Vector3f center, float age, float t) {
        Vector3f push = new Vector3f(center).add(hash(id * 3) * 0.35F, hash(id * 3 + 1) * 0.35F, hash(id * 3 + 2) * 0.35F);
        float speed = 0.05F + 0.02F * hash(id * 7 + 5);
        float scale = 1.0F - t * t;
        return new Matrix4f(itemFrame)
                .translate(push.x * speed * age, push.y * speed * age - 0.0012F * age * age, push.z * speed * age)
                .translate(center)
                .rotateXYZ(hash(id + 11) * age * 0.12F, hash(id + 23) * age * 0.12F, hash(id + 37) * age * 0.12F)
                .scale(scale)
                .translate(-center.x, -center.y, -center.z);
    }

    private void renderGhost(VertexConsumer glow, List<Poly> ghost, double now) {
        float flicker = 0.3F + 0.05F * Mth.sin((float) (now % 1000.0D) * 0.25F);
        for (Poly poly : ghost) {
            float[] color = mix(poly.color, VIOLET, 0.65F);
            for (int i = 1; i + 1 < poly.points.size(); i += 2) {
                int last = Math.min(i + 2, poly.points.size() - 1);
                ghostPoint(glow, poly.points.get(0), color, flicker);
                ghostPoint(glow, poly.points.get(i), color, flicker);
                ghostPoint(glow, poly.points.get(i + 1), color, flicker);
                ghostPoint(glow, poly.points.get(last), color, flicker);
            }
        }
    }

    private void ghostPoint(VertexConsumer glow, float[] point, float[] color, float alpha) {
        Vector3f p = itemFrame.transformPosition(new Vector3f(point[0], point[1], point[2]));
        glowVertex(glow, p.x, p.y, p.z, color, alpha, point[3], point[4]);
    }

    private void renderGlow(VertexConsumer glow, State state, double now, float failHeat) {
        float idle = 0.5F + 0.5F * Mth.sin((float) (now % 10000.0D) * 0.05F);
        float base = Mth.lerp(state.power, 0.25F + 0.1F * idle, 0.5F);
        float[] line = mix(VIOLET, RED, failHeat);
        float[] lineLight = mix(VIOLET_LIGHT, RED, failHeat);
        renderStripes(glow, outerFrame, OUTER, base, state.power, state.clock * 0.05F, 3, line, lineLight);
        renderStripes(glow, innerFrame, INNER, base, state.power, state.clock * -0.07F, 2, line, lineLight);

        float hold = 0.25F + 0.45F * state.power;
        for (Vector3f mount : mounts()) {
            renderTether(glow, mount, hold, line, lineLight, state.clock);
        }
        float heat = Math.max(state.power, failHeat);
        if (heat > 0.0F) {
            float[] lens = mix(ORANGE, RED, failHeat);
            sphere(glow, lens(0.0F), 0.12F, lens, 0.7F * heat);
            sphere(glow, lens(Mth.PI), 0.12F, lens, 0.7F * heat);
        }
    }

    private Vector3f lens(float angle) {
        return innerFrame.transformPosition(new Vector3f(Mth.cos(angle) * LENS_RADIUS, 0.0F, Mth.sin(angle) * LENS_RADIUS));
    }

    private void renderStripes(VertexConsumer glow, Matrix4f frame, Ring ring, float base, float power, float travel,
                               int pulses, float[] color, float[] light) {
        int segments = ring.plates * PLATE_SEGMENTS;
        float gap = 0.012F;
        float half = ring.halfHeight * 0.14F;
        for (int i = 0; i < segments; i++) {
            float a0 = i * Mth.TWO_PI / segments;
            float a1 = (i + 1) * Mth.TWO_PI / segments;
            float p0 = pulse(a0, travel, pulses) * power;
            float p1 = pulse(a1, travel, pulses) * power;
            for (int side = 0; side < 3; side++) {
                stripe(glow, frame, ring, side, half, gap, a0, a1, mix(color, light, p0), mix(color, light, p1),
                        Math.min(1.0F, base + 0.5F * p0 + 0.1F), Math.min(1.0F, base + 0.5F * p1 + 0.1F));
                stripe(glow, frame, ring, side, half * 2.6F, gap * 0.5F, a0, a1, color, color,
                        0.18F * base + 0.3F * p0, 0.18F * base + 0.3F * p1);
            }
        }
    }

    private static float pulse(float angle, float travel, int count) {
        float phase = (angle - travel) * count / Mth.TWO_PI;
        phase -= Mth.floor(phase);
        return phase * phase * phase * phase;
    }

    private void stripe(VertexConsumer glow, Matrix4f frame, Ring ring, int side, float half, float gap, float a0, float a1,
                        float[] color0, float[] color1, float alpha0, float alpha1) {
        float[] low;
        float[] high;
        if (side == 0) {
            low = new float[]{ring.halfWidth + gap, -half};
            high = new float[]{ring.halfWidth + gap, half};
        } else {
            float y = side == 1 ? ring.halfHeight + gap : -ring.halfHeight - gap;
            low = new float[]{-half, y};
            high = new float[]{half, y};
        }
        glowPoint(glow, frame.transformPosition(ringPoint(ring, low, a0)), color0, alpha0);
        glowPoint(glow, frame.transformPosition(ringPoint(ring, high, a0)), color0, alpha0);
        glowPoint(glow, frame.transformPosition(ringPoint(ring, high, a1)), color1, alpha1);
        glowPoint(glow, frame.transformPosition(ringPoint(ring, low, a1)), color1, alpha1);
    }

    private void renderTether(VertexConsumer glow, Vector3f mount, float strength, float[] color, float[] light, float clock) {
        Vector3f inward = new Vector3f(CENTER.x - mount.x, 0.0F, CENTER.z - mount.z).normalize();
        Vector3f source = new Vector3f(inward).mul(0.24F).add(mount);
        sphere(glow, source, 0.1F, light, 0.5F * strength + 0.2F);
        sphere(glow, source, 0.17F, color, 0.35F * strength);

        Vector3f axis = outerFrame.transformDirection(new Vector3f(0.0F, 1.0F, 0.0F));
        Vector3f offset = new Vector3f(source).sub(CENTER);
        float distance = offset.length();
        offset.sub(new Vector3f(axis).mul(axis.dot(offset)));
        float flat = offset.length();
        if (flat < 1.0E-3F) {
            return;
        }
        float fade = smooth(Mth.clamp((flat / distance - 0.15F) / 0.35F, 0.0F, 1.0F));
        Vector3f target = offset.mul((OUTER.radius + OUTER.halfWidth) / flat).add(CENTER);
        float wave = 0.85F + 0.15F * Mth.sin(clock * 0.4F + mount.x + mount.z);
        tube(glow, source, target, 0.02F, 0.02F, light, 0.9F * strength * fade * wave);
        tube(glow, source, target, 0.06F, 0.06F, color, 0.35F * strength * fade * wave);
        sphere(glow, target, 0.13F, color, 0.35F * strength * fade);
    }

    private void renderBuild(VertexConsumer glow, State state, List<Vector3f[]> cut, float edge) {
        for (Vector3f[] line : cut) {
            Vector3f from = itemFrame.transformPosition(new Vector3f(line[0]));
            Vector3f to = itemFrame.transformPosition(new Vector3f(line[1]));
            tube(glow, from, to, 0.014F, 0.014F, ORANGE_LIGHT, 0.35F + 0.6F * state.power);
            tube(glow, from, to, 0.04F, 0.04F, ORANGE, 0.15F + 0.25F * state.power);
        }
        if (state.power <= 0.02F) {
            return;
        }
        for (int k = 0; k < 2; k++) {
            float aim = state.clock * 0.3F + k * Mth.PI;
            Vector3f hit = nearestCut(cut, Mth.cos(aim) * ITEM_SIZE * 0.5F, Mth.sin(aim) * ITEM_SIZE * 0.5F, edge);
            hit = itemFrame.transformPosition(hit);
            Vector3f source = lens(k * Mth.PI);
            beam(glow, source, hit, ORANGE, ORANGE_LIGHT, state.power, state.clock);
            renderSparks(glow, hit, state.clock, k, state.power);
        }
    }

    private static Vector3f nearestCut(List<Vector3f[]> cut, float x, float z, float edge) {
        Vector3f best = new Vector3f(0.0F, edge, 0.0F);
        float bestDistance = Float.MAX_VALUE;
        for (Vector3f[] line : cut) {
            float mx = (line[0].x + line[1].x) * 0.5F;
            float mz = (line[0].z + line[1].z) * 0.5F;
            float distance = (mx - x) * (mx - x) + (mz - z) * (mz - z);
            if (distance < bestDistance) {
                bestDistance = distance;
                best.set(mx, edge, mz);
            }
        }
        return best;
    }

    private void beam(VertexConsumer glow, Vector3f from, Vector3f to, float[] color, float[] light, float strength, float clock) {
        float flicker = 0.85F + 0.15F * hash((int) clock);
        tube(glow, from, to, 0.02F, 0.012F, light, strength);
        tube(glow, from, to, 0.05F, 0.035F, color, 0.55F * strength * flicker);
        tube(glow, from, to, 0.1F, 0.07F, color, 0.18F * strength * flicker);
        sphere(glow, to, 0.05F, light, 0.9F * strength);
        sphere(glow, to, 0.13F * flicker, color, 0.45F * strength);
    }

    private void renderSparks(VertexConsumer glow, Vector3f hit, float clock, int laser, float strength) {
        int count = 9;
        for (int i = 0; i < count; i++) {
            float phase = clock / 11.0F + (float) i / count;
            int cycle = Mth.floor(phase);
            float t = phase - cycle;
            int seed = cycle * 977 + i * 131 + laser * 7919;
            Vector3f velocity = new Vector3f(hash(seed) * 0.8F, 0.35F + 0.45F * Math.abs(hash(seed + 1)), hash(seed + 2) * 0.8F);
            Vector3f from = spark(hit, velocity, t);
            Vector3f to = spark(hit, velocity, t + 0.12F);
            tube(glow, from, to, 0.016F, 0.006F, mix(ORANGE_LIGHT, ORANGE, t), (1.0F - t) * strength);
        }
    }

    private static Vector3f spark(Vector3f origin, Vector3f velocity, float t) {
        return new Vector3f(velocity).mul(t).add(origin).sub(0.0F, 0.9F * t * t, 0.0F);
    }

    private void renderFinish(VertexConsumer glow, float age) {
        float t = age / FINISH_TICKS;
        float fade = (1.0F - t) * (1.0F - t);
        sphere(glow, CENTER, 0.4F + 1.5F * smooth(t), VIOLET, 0.4F * fade);
        sphere(glow, CENTER, 0.3F + 1.0F * smooth(t), WHITE, 0.75F * fade);
        for (int i = 0; i < 18; i++) {
            Vector3f direction = new Vector3f(hash(i * 5 + 1), hash(i * 5 + 2), hash(i * 5 + 3));
            if (direction.lengthSquared() < 0.01F) {
                continue;
            }
            direction.normalize();
            Vector3f from = new Vector3f(direction).mul(0.6F + 1.4F * t).add(CENTER);
            Vector3f to = new Vector3f(direction).mul(0.8F + 1.8F * t).add(CENTER);
            tube(glow, from, to, 0.03F, 0.005F, VIOLET_LIGHT, 1.0F - t);
        }
    }

    private void renderFailure(VertexConsumer glow, float age) {
        float burn = Math.max(0.0F, 1.0F - age / 9.0F);
        if (burn > 0.0F) {
            beam(glow, lens(0.0F), CENTER, RED, WHITE, burn, age);
            beam(glow, lens(Mth.PI), CENTER, RED, WHITE, burn, age);
            sphere(glow, CENTER, 0.3F + 0.09F * age, RED, 0.3F * burn);
        }
        float t = age / FAIL_TICKS;
        for (int i = 0; i < 22; i++) {
            Vector3f velocity = new Vector3f(hash(i * 5 + 71), 0.2F + 0.8F * hash(i * 5 + 72), hash(i * 5 + 73)).mul(1.8F);
            Vector3f from = spark(CENTER, velocity, t);
            Vector3f to = spark(CENTER, velocity, t + 0.06F);
            tube(glow, from, to, 0.025F, 0.008F, mix(ORANGE, RED, t), 1.0F - t);
        }
    }

    private void tube(VertexConsumer glow, Vector3f from, Vector3f to, float fromRadius, float toRadius, float[] color, float alpha) {
        Vector3f direction = new Vector3f(to).sub(from);
        if (alpha <= 0.0F || direction.lengthSquared() < 1.0E-8F) {
            return;
        }
        direction.normalize();
        Vector3f reference = Math.abs(direction.y) < 0.9F ? new Vector3f(0.0F, 1.0F, 0.0F) : new Vector3f(1.0F, 0.0F, 0.0F);
        Vector3f u = new Vector3f(direction).cross(reference).normalize();
        Vector3f v = new Vector3f(direction).cross(u).normalize();
        for (int i = 0; i < 4; i++) {
            float a0 = i * Mth.HALF_PI;
            float a1 = (i + 1) * Mth.HALF_PI;
            tubePoint(glow, from, u, v, a0, fromRadius, color, alpha);
            tubePoint(glow, from, u, v, a1, fromRadius, color, alpha);
            tubePoint(glow, to, u, v, a1, toRadius, color, alpha);
            tubePoint(glow, to, u, v, a0, toRadius, color, alpha);
        }
    }

    private void tubePoint(VertexConsumer glow, Vector3f center, Vector3f u, Vector3f v, float angle, float radius, float[] color, float alpha) {
        float c = Mth.cos(angle) * radius;
        float s = Mth.sin(angle) * radius;
        glowVertex(glow, center.x + u.x * c + v.x * s, center.y + u.y * c + v.y * s, center.z + u.z * c + v.z * s,
                color, alpha, whiteU, whiteV);
    }

    private void sphere(VertexConsumer glow, Vector3f center, float radius, float[] color, float alpha) {
        if (alpha <= 0.0F) {
            return;
        }
        int latitudes = 8;
        int longitudes = 12;
        for (int i = 0; i < latitudes; i++) {
            float lat0 = Mth.PI * ((float) i / latitudes - 0.5F);
            float lat1 = Mth.PI * ((float) (i + 1) / latitudes - 0.5F);
            for (int j = 0; j < longitudes; j++) {
                float lng0 = Mth.TWO_PI * j / longitudes;
                float lng1 = Mth.TWO_PI * (j + 1) / longitudes;
                spherePoint(glow, center, radius, lng0, lat0, color, alpha);
                spherePoint(glow, center, radius, lng0, lat1, color, alpha);
                spherePoint(glow, center, radius, lng1, lat1, color, alpha);
                spherePoint(glow, center, radius, lng1, lat0, color, alpha);
            }
        }
    }

    private void spherePoint(VertexConsumer glow, Vector3f center, float radius, float lng, float lat, float[] color, float alpha) {
        float c = Mth.cos(lat) * radius;
        glowVertex(glow, center.x + Mth.cos(lng) * c, center.y + Mth.sin(lat) * radius, center.z + Mth.sin(lng) * c,
                color, alpha, whiteU, whiteV);
    }

    private void glowPoint(VertexConsumer glow, Vector3f p, float[] color, float alpha) {
        glowVertex(glow, p.x, p.y, p.z, color, alpha, whiteU, whiteV);
    }

    private void glowVertex(VertexConsumer glow, float x, float y, float z, float[] color, float alpha, float u, float v) {
        glow.vertex(pose, x, y, z)
                .color(color[0], color[1], color[2], Mth.clamp(alpha, 0.0F, 1.0F))
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(FULL_BRIGHT)
                .normal(normal, 0.0F, 1.0F, 0.0F)
                .endVertex();
    }

    @Override
    public boolean shouldRenderOffScreen(UmbralConstructor machine) {
        return machine.isFormed();
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    @Override
    public AABB getRenderBoundingBox(UmbralConstructor machine) {
        return new AABB(machine.getPos()).inflate(12.0D);
    }

    public static void init() {}
}
