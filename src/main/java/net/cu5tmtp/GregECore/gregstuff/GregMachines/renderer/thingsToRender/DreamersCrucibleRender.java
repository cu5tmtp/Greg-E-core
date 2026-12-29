package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.crucible.DreamersCrucible;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Axes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.LocalRender;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.hash;
import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.mix;
import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.rgb;
import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.smooth;

public class DreamersCrucibleRender extends LocalRender<DreamersCrucible, DreamersCrucibleRender> {

    public static final Codec<DreamersCrucibleRender> CODEC = Codec.unit(new DreamersCrucibleRender());
    public static final DynamicRenderType<DreamersCrucible, DreamersCrucibleRender> TYPE = new DynamicRenderType<>(DreamersCrucibleRender.CODEC);

    static final int LADLE_DISTANCE = 6;
    static final int CENTER_Z = 2;

    private static final ResourceLocation MOLTEN = GTCEu.id("block/material_sets/dull/molten");

    private static final float PIVOT_Y = 11.0F;
    private static final float MAX_TILT = 43.0F * Mth.DEG_TO_RAD;
    private static final float LADLE_LEVEL = 1.0F;
    private static final float LADLE_RIM = 1.5F;
    private static final float LIP = 2.4F;
    private static final float LIP_Y = 10.52F;
    private static final float FLOOR = 0.5F;
    private static final float GRAVITY = 0.04F;
    private static final float THROW = 0.77F;
    private static final int STREAM_PARTS = 16;
    private static final int WAVE_PARTS = 4;
    private static final int BUBBLES = 9;
    private static final int SPARKS = 16;
    private static final int DROPS = 3;
    private static final int CAST_TICKS = 90;
    private static final int CAST_DROPS = 18;
    private static final float CAST_HEIGHT = 8.4F;
    private static final float CAST_SIZE = 1.8F;

    private static final float[] WHITE = {1.0F, 1.0F, 1.0F};
    private static final float[] HOT = rgb(0xFFE9B0);
    private static final float[] DREAM = rgb(0xB08CFF);
    private static final Vector3f UP = new Vector3f(0.0F, 1.0F, 0.0F);

    public DreamersCrucibleRender() {
        super(18.0D, 8, 8, 12);
    }

    @Override
    public DynamicRenderType<DreamersCrucible, DreamersCrucibleRender> getType() {
        return TYPE;
    }

    static int ladleSide(int ladle) {
        return ladle == 0 ? 1 : -1;
    }

    static float fallTicks(float height) {
        return Mth.sqrt((LIP_Y - FLOOR - height) / GRAVITY);
    }

    static TextureAtlasSprite moltenSprite() {
        return sprite(MOLTEN);
    }

    @Override
    public void render(DreamersCrucible machine, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        CrucibleAnimation animation = CrucibleAnimation.of(machine);
        Level level = machine.getLevel();
        if (animation == null || level == null) {
            return;
        }
        double now = level.getGameTime() + (double) partialTick;
        float clock = (float) (now % 24000.0D);
        float height = animation.height(partialTick);
        float[] color = animation.color();
        float castAge = animation.castAge(partialTick);
        Axes axes = Axes.of(machine);

        for (int i = 0; i < DreamersCrucible.LADLES; i++) {
            if (animation.ladles[i].mesh() != null) {
                poseStack.pushPose();
                poseStack.mulPoseMatrix(axes.matrix());
                poseStack.mulPoseMatrix(ladleFrame(i, animation.ladles[i].tilt(partialTick)));
                poseStack.translate(-ladleSide(i) * LADLE_DISTANCE, -PIVOT_Y, -CENTER_Z);
                poseStack.mulPoseMatrix(axes.matrix().invert());
                animation.ladles[i].mesh().draw(poseStack, buffer);
                poseStack.popPose();
            }
        }

        poseStack.pushPose();
        poseStack.mulPoseMatrix(axes.matrix());
        if (castAge < CAST_TICKS) {
            renderCast(machine, level, castAge, poseStack, buffer);
        }
        usePose(poseStack);
        TextureAtlasSprite molten = sprite(MOLTEN);
        VertexConsumer solid = buffer.getBuffer(RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS));
        for (int i = 0; i < DreamersCrucible.LADLES; i++) {
            int metal = machine.getLadleColor(i);
            if (metal != DreamersCrucible.NO_COLOR) {
                renderLadleMetal(solid, molten, i, animation.ladles[i].tilt(partialTick), rgb(metal));
            }
        }
        if (height > 0.02F) {
            renderSurface(solid, molten, height, clock, color);
        }

        VertexConsumer glow = buffer.getBuffer(RenderType.entityTranslucentEmissive(InventoryMenu.BLOCK_ATLAS));
        if (height > 0.02F) {
            renderHaze(glow, height, color);
            renderBubbles(glow, height, clock, color);
        }
        for (int i = 0; i < DreamersCrucible.LADLES; i++) {
            for (CrucibleAnimation.Stream stream : animation.ladles[i].streams()) {
                renderStream(glow, stream, animation.ladles[i].color(), i, partialTick, height, clock);
            }
        }
        if (castAge < CAST_TICKS) {
            renderCastGlow(glow, castAge, height, color);
        }
        poseStack.popPose();
    }

    private static Matrix4f ladleFrame(int ladle, float tilt) {
        int side = ladleSide(ladle);
        return new Matrix4f().translation(side * LADLE_DISTANCE, PIVOT_Y, CENTER_Z).rotateZ(side * MAX_TILT * tilt);
    }

    private void renderLadleMetal(VertexConsumer solid, TextureAtlasSprite molten, int ladle, float tilt, float[] color) {
        Matrix4f frame = ladleFrame(ladle, tilt);
        float slope = (float) Math.tan(MAX_TILT * tilt);
        float level = Math.min(LADLE_LEVEL, LADLE_RIM - LADLE_RIM * slope);
        int side = ladleSide(ladle);
        for (int z = -1; z <= 1; z++) {
            int reach = 1 - Math.abs(z);
            for (int x = -reach; x <= reach; x++) {
                float x0 = x - 0.5F;
                float x1 = x + 0.5F;
                float y0 = level - side * x0 * slope;
                float y1 = level - side * x1 * slope;
                metalVertex(solid, frame, molten, x0, y0, z - 0.5F, 0.0F, 0.0F, color);
                metalVertex(solid, frame, molten, x0, y0, z + 0.5F, 0.0F, 16.0F, color);
                metalVertex(solid, frame, molten, x1, y1, z + 0.5F, 16.0F, 16.0F, color);
                metalVertex(solid, frame, molten, x1, y1, z - 0.5F, 16.0F, 0.0F, color);
            }
        }
    }

    private void metalVertex(VertexConsumer solid, Matrix4f frame, TextureAtlasSprite molten, float x, float y, float z,
                             float u, float v, float[] color) {
        solidVertex(solid, frame.transformPosition(new Vector3f(x, y, z)), UP, color, molten.getU(u), molten.getV(v), FULL_BRIGHT);
    }

    private static boolean isInside(int x, int z, float height) {
        if (height < CrucibleAnimation.LOWER_HEIGHT + 0.07F) {
            return Math.abs(x) <= 1 && Math.abs(z) <= 1;
        }
        return Math.abs(x) + Math.abs(z) <= 3;
    }

    private void renderSurface(VertexConsumer solid, TextureAtlasSprite molten, float height, float clock, float[] color) {
        float size = 1.0F / WAVE_PARTS;
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (!isInside(x, z, height)) {
                    continue;
                }
                for (int i = 0; i < WAVE_PARTS; i++) {
                    for (int j = 0; j < WAVE_PARTS; j++) {
                        surfaceVertex(solid, molten, x, z, i * size, j * size, height, clock, color);
                        surfaceVertex(solid, molten, x, z, i * size, (j + 1) * size, height, clock, color);
                        surfaceVertex(solid, molten, x, z, (i + 1) * size, (j + 1) * size, height, clock, color);
                        surfaceVertex(solid, molten, x, z, (i + 1) * size, j * size, height, clock, color);
                    }
                }
            }
        }
    }

    private void surfaceVertex(VertexConsumer solid, TextureAtlasSprite molten, int cellX, int cellZ, float x, float z,
                               float height, float clock, float[] color) {
        float px = cellX - 0.5F + x;
        float pz = cellZ - 0.5F + z;
        float wave = wave(px, pz, clock) * Math.min(1.0F, height * 4.0F);
        float[] shaded = mix(color, WHITE, Mth.clamp(wave * 3.0F + 0.1F, 0.0F, 0.3F));
        solidVertex(solid, new Vector3f(px, FLOOR + height + wave, CENTER_Z + pz), UP, shaded,
                molten.getU(x * 16.0F), molten.getV(z * 16.0F), FULL_BRIGHT);
    }

    private static float wave(float x, float z, float clock) {
        return 0.03F * Mth.sin(x * 1.9F + clock * 0.09F) + 0.025F * Mth.sin(z * 2.4F - clock * 0.07F);
    }

    private void renderHaze(VertexConsumer glow, float height, float[] color) {
        float[] bright = mix(color, HOT, 0.4F);
        for (int layer = 1; layer <= 4; layer++) {
            float y = FLOOR + height + 0.05F + layer * 0.12F;
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    if (isInside(x, z, height)) {
                        float alpha = 0.1F / layer;
                        glowVertex(glow, x - 0.5F, y, CENTER_Z + z - 0.5F, bright, alpha);
                        glowVertex(glow, x - 0.5F, y, CENTER_Z + z + 0.5F, bright, alpha);
                        glowVertex(glow, x + 0.5F, y, CENTER_Z + z + 0.5F, bright, alpha);
                        glowVertex(glow, x + 0.5F, y, CENTER_Z + z - 0.5F, bright, alpha);
                    }
                }
            }
        }
    }

    private void renderBubbles(VertexConsumer glow, float height, float clock, float[] color) {
        float spread = height < CrucibleAnimation.LOWER_HEIGHT + 0.07F ? 1.2F : 2.0F;
        float[] bright = mix(color, HOT, 0.45F);
        for (int i = 0; i < BUBBLES; i++) {
            float life = 28.0F + 10.0F * hash(i * 7 + 1);
            float time = (clock + i * 11.0F) / life;
            int round = Mth.floor(time);
            float phase = time - round;
            float distance = Mth.sqrt(Math.abs(hash(round * 31 + i * 5 + 2))) * spread;
            float angle = hash(round * 17 + i * 13 + 3) * Mth.PI;
            float x = Mth.cos(angle) * distance;
            float z = Mth.sin(angle) * distance;
            float y = FLOOR + height + wave(x, z, clock);
            if (phase < 0.85F) {
                sphere(glow, new Vector3f(x, y, CENTER_Z + z), 0.05F + 0.15F * smooth(phase / 0.85F), bright, 0.9F);
            } else {
                float burst = (phase - 0.85F) / 0.15F;
                for (int drop = 0; drop < 5; drop++) {
                    float direction = drop * Mth.TWO_PI / 5.0F + angle;
                    sphere(glow, new Vector3f(x + Mth.cos(direction) * (0.15F + burst * 0.25F),
                            y + 0.1F + burst * (1.0F - burst) * 1.4F,
                            CENTER_Z + z + Mth.sin(direction) * (0.15F + burst * 0.25F)), 0.04F * (1.0F - burst), bright, 0.9F);
                }
            }
        }
    }

    private static Vector3f streamPoint(Vector3f lip, int side, float ticks) {
        float drop = GRAVITY * ticks * ticks;
        return new Vector3f(lip.x - side * THROW * Mth.sqrt(drop), lip.y - drop, lip.z);
    }

    private void renderStream(VertexConsumer glow, CrucibleAnimation.Stream stream, int metal, int index,
                              float partialTick, float height, float clock) {
        float head = stream.head(partialTick);
        if (head <= 0.0F) {
            return;
        }
        float tail = stream.tail(partialTick);
        float[] color = mix(rgb(metal), HOT, 0.15F);
        float[] halo = mix(color, HOT, 0.4F);
        int side = ladleSide(index);
        Matrix4f frame = ladleFrame(index, 1.0F);
        Vector3f lip = frame.transformPosition(new Vector3f(-side * LIP, LADLE_RIM + 0.08F, 0.0F));
        float fall = Mth.sqrt((lip.y - FLOOR - height) / GRAVITY);
        if (tail <= 0.0F) {
            Vector3f inner = frame.transformPosition(new Vector3f(-side * (LADLE_RIM - 0.2F), LADLE_RIM - 0.05F, 0.0F));
            tube(glow, inner, lip, 0.26F, 0.23F, color, 1.0F);
        }
        float from = Math.min(tail, fall);
        float to = Math.min(head, fall);
        for (int i = 0; i < STREAM_PARTS && to > from; i++) {
            float t0 = Mth.lerp(i / (float) STREAM_PARTS, from, to);
            float t1 = Mth.lerp((i + 1) / (float) STREAM_PARTS, from, to);
            float r0 = streamRadius(t0, fall, clock);
            float r1 = streamRadius(t1, fall, clock);
            Vector3f a = streamPoint(lip, side, t0);
            Vector3f b = streamPoint(lip, side, t1);
            tube(glow, a, b, r0, r1, color, 1.0F);
            tube(glow, a, b, r0 * 1.6F, r1 * 1.6F, halo, 0.22F);
        }
        if (tail > 0.0F) {
            for (int i = 0; i < DROPS; i++) {
                float dropAge = tail - 3.0F - i * 4.0F;
                if (dropAge > 0.0F && dropAge < fall) {
                    sphere(glow, streamPoint(lip, side, dropAge), 0.11F - i * 0.02F, color, 1.0F);
                }
            }
        }
        if (head >= fall && tail < fall) {
            renderSplash(glow, streamPoint(lip, side, fall), clock, halo);
        }
    }

    private static float streamRadius(float ticks, float fall, float clock) {
        return Mth.lerp(ticks / fall, 0.23F, 0.13F) * (1.0F + 0.12F * Mth.sin(ticks * 1.7F - clock * 1.1F));
    }

    private void renderSplash(VertexConsumer glow, Vector3f at, float clock, float[] color) {
        sphere(glow, new Vector3f(at.x, at.y, at.z), 0.3F + 0.04F * Mth.sin(clock * 0.9F), color, 0.5F);
        for (int i = 0; i < SPARKS; i++) {
            float life = 11.0F + 3.0F * hash(i * 3 + 5);
            float time = (clock + i * 2.3F) / life;
            int round = Mth.floor(time);
            float ticks = (time - round) * life;
            float angle = hash(round * 19 + i * 7) * Mth.PI;
            float speed = 0.05F + 0.04F * Math.abs(hash(round * 23 + i));
            float rise = 0.2F + 0.07F * hash(round * 29 + i * 3);
            Vector3f now = sparkPoint(at, angle, speed, rise, ticks);
            Vector3f before = sparkPoint(at, angle, speed, rise, Math.max(0.0F, ticks - 1.2F));
            tube(glow, before, now, 0.012F, 0.035F, HOT, 1.0F - ticks / life);
        }
    }

    private static Vector3f sparkPoint(Vector3f at, float angle, float speed, float rise, float ticks) {
        return new Vector3f(at.x + Mth.cos(angle) * speed * ticks, at.y + rise * ticks - 0.018F * ticks * ticks,
                at.z + Mth.sin(angle) * speed * ticks);
    }

    private static float castY(float age) {
        return Mth.lerp(smooth(age / 28.0F), 4.0F, CAST_HEIGHT) + 0.08F * Mth.sin(age * 0.15F);
    }

    private static float castSize(float age) {
        return smooth((age - 10.0F) / 16.0F) * (1.0F - smooth((age - CAST_TICKS + 16.0F) / 15.0F));
    }

    private void renderCast(DreamersCrucible machine, Level level, float age, PoseStack poseStack, MultiBufferSource buffer) {
        float size = CAST_SIZE * castSize(age);
        if (size <= 0.01F || machine.getCastItem().isEmpty()) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.0F, castY(age), CENTER_Z);
        poseStack.mulPose(Axis.YP.rotation(age * 0.09F));
        poseStack.scale(size, size, size);
        renderItem(machine.getCastItem(), ItemDisplayContext.FIXED, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, poseStack, buffer, level);
        if (buffer instanceof MultiBufferSource.BufferSource source) {
            source.endBatch(Sheets.translucentCullBlockSheet());
        }
        poseStack.popPose();
    }

    private void renderCastGlow(VertexConsumer glow, float age, float height, float[] color) {
        Vector3f center = new Vector3f(0.0F, castY(age), CENTER_Z);
        float size = castSize(age);
        sphere(glow, center, 1.1F * size, DREAM, 0.1F * size);
        sphere(glow, center, 1.5F * size, DREAM, 0.06F * size);
        float[] bright = mix(color, HOT, 0.3F);
        for (int i = 0; i < CAST_DROPS; i++) {
            float progress = (age - i * 0.7F) / 20.0F;
            if (progress <= 0.0F || progress >= 1.0F) {
                continue;
            }
            float eased = smooth(progress);
            float angle = i * 2.4F + progress * 5.0F;
            float distance = Mth.lerp(eased, 1.8F, 0.1F);
            sphere(glow, new Vector3f(Mth.cos(angle) * distance, Mth.lerp(eased, FLOOR + height, center.y),
                    CENTER_Z + Mth.sin(angle) * distance), 0.12F * (1.0F - 0.5F * eased), bright, 1.0F);
        }
        float flash = (age - 24.0F) / 16.0F;
        if (flash > 0.0F && flash < 1.0F) {
            sphere(glow, center, 0.6F + 3.0F * smooth(flash), DREAM, 0.35F * (1.0F - flash));
            sphere(glow, center, 0.4F + 1.6F * smooth(flash), WHITE, 0.3F * (1.0F - flash));
        }
    }

    public static void init() {
    }
}
