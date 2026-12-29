package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.reactors.FissionReactor;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Axes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.GregERender;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

public class FissionReactorRender extends GregERender<FissionReactor, FissionReactorRender> {

    public static final Codec<FissionReactorRender> CODEC = Codec.unit(FissionReactorRender::new);
    public static final DynamicRenderType<FissionReactor, FissionReactorRender> TYPE = new DynamicRenderType<>(FissionReactorRender.CODEC);

    private static final ResourceLocation CONTROL_ROD_TEXTURE = ResourceLocation.parse("minecraft:block/stone");
    private static final ResourceLocation URANIUM_TEXTURE = ResourceLocation.parse("minecraft:block/emerald_block");

    private static final float CONTROL_ROD_SHADE = 180.5F / 255.0F;
    private static final int QUAD_SIZE = 23;

    private record Rods(float[] fuel, float[] casing, float[] control) {}

    private final Map<Axes, Rods> rods = new HashMap<>();
    private TextureAtlasSprite uranium;
    private TextureAtlasSprite iron;
    private TextureAtlasSprite controlRod;

    public FissionReactorRender() {
        super(12.0D);
    }

    @Override
    public DynamicRenderType<FissionReactor, FissionReactorRender> getType() {
        return TYPE;
    }

    @Override
    public void render(FissionReactor machine, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {

        refreshSprites();
        Rods model = rods.computeIfAbsent(Axes.of(machine), this::buildRods);

        float heatLevel = machine.getRecipeLogic().isWorking() ? 1.0F : 0.2F;
        int skyLight = (packedLight >> 16) & 0xFFFF;
        int glowBlockLight = Math.max(packedLight & 0xFFFF, (int) (15.0F * heatLevel) << 4);

        VertexConsumer builder = buffer.getBuffer(RenderType.solid());
        PoseStack.Pose pose = poseStack.last();
        draw(builder, pose, model.fuel, 1.0F, (skyLight << 16) | glowBlockLight);
        draw(builder, pose, model.casing, 1.0F, packedLight);
        draw(builder, pose, model.control, CONTROL_ROD_SHADE, FULL_BRIGHT);
    }

    private void refreshSprites() {
        TextureAtlasSprite current = sprite(URANIUM_TEXTURE);
        if (current == uranium) {
            return;
        }
        uranium = current;
        iron = sprite(IRON_BLOCK);
        controlRod = sprite(CONTROL_ROD_TEXTURE);
        rods.clear();
    }

    @OnlyIn(Dist.CLIENT)
    private static void draw(VertexConsumer buffer, PoseStack.Pose pose, float[] quads, float shade, int light) {
        Vector3f normal = new Vector3f();
        Vector3f position = new Vector3f();
        for (int quad = 0; quad < quads.length; quad += QUAD_SIZE) {
            pose.normal().transform(normal.set(quads[quad], quads[quad + 1], quads[quad + 2]));
            for (int i = quad + 3; i < quad + QUAD_SIZE; i += 5) {
                pose.pose().transformPosition(position.set(quads[i], quads[i + 1], quads[i + 2]));
                buffer.vertex(position.x, position.y, position.z, shade, shade, shade, 1.0F, quads[i + 3], quads[i + 4],
                        OverlayTexture.NO_OVERLAY, light, normal.x, normal.y, normal.z);
            }
        }
    }

    private Rods buildRods(Axes axes) {
        Direction back = axes.back();
        Direction up = axes.up();
        Direction right = axes.right();
        Vector3f base = axes.at(0.0F, 1.0F, 2.0F).sub(0.0F, 0.5F, 0.0F);

        FloatArrayList fuel = new FloatArrayList();
        FloatArrayList casing = new FloatArrayList();
        FloatArrayList control = new FloatArrayList();

        float fuelRodWidth = 0.20f;
        float fuelRodHeight = 5.0f;
        float controlRodWidth = 0.10f;
        float controlRodHeight = 8.0f;

        float[] blockOffsets = {-1.0f, 0.0f, 1.0f};
        float[] rodOffsets = {-0.25f, 0.25f};

        for (float bx : blockOffsets) {
            for (float bz : blockOffsets) {
                float blockCenterX = base.x + right.getStepX() * bx + back.getStepX() * bz;
                float blockCenterY = base.y + right.getStepY() * bx + back.getStepY() * bz;
                float blockCenterZ = base.z + right.getStepZ() * bx + back.getStepZ() * bz;

                for (float rx : rodOffsets) {
                    for (float rz : rodOffsets) {
                        float rodCenterX = blockCenterX + right.getStepX() * rx + back.getStepX() * rz;
                        float rodCenterY = blockCenterY + right.getStepY() * rx + back.getStepY() * rz;
                        float rodCenterZ = blockCenterZ + right.getStepZ() * rx + back.getStepZ() * rz;

                        addOrientedBox(fuel, rodCenterX, rodCenterY, rodCenterZ,
                                fuelRodWidth - 0.02f, fuelRodHeight, fuelRodWidth - 0.02f, 0.0f,
                                right, up, back, uranium, 0);

                        addCasing(casing, rodCenterX, rodCenterY, rodCenterZ,
                                fuelRodWidth, fuelRodHeight, fuelRodWidth, 0.0f,
                                right, up, back, iron);

                        int variant = Math.abs((int)(rodCenterX * 1000 + rodCenterZ * 1000));
                        addOrientedBox(control, rodCenterX, rodCenterY, rodCenterZ,
                                controlRodWidth, controlRodHeight, controlRodWidth, 0.0f,
                                right, up, back, controlRod, variant);
                    }
                }
            }
        }
        return new Rods(fuel.toFloatArray(), casing.toFloatArray(), control.toFloatArray());
    }

    private static void addCasing(FloatArrayList quads,
                                  float cx, float cy, float cz,
                                  float w, float h, float d, float lyOffset,
                                  Direction right, Direction up, Direction back, TextureAtlasSprite sprite) {
        float strutThick = 0.04f;
        float w2 = w / 2.0f;
        float d2 = d / 2.0f;

        float edgeH = h + 0.02f;
        float edgeYOff = lyOffset - 0.01f;

        addOrientedBox(quads, cx + w2, cy, cz + d2, strutThick, edgeH, strutThick, edgeYOff, right, up, back, sprite, 0);
        addOrientedBox(quads, cx - w2, cy, cz + d2, strutThick, edgeH, strutThick, edgeYOff, right, up, back, sprite, 0);
        addOrientedBox(quads, cx + w2, cy, cz - d2, strutThick, edgeH, strutThick, edgeYOff, right, up, back, sprite, 0);
        addOrientedBox(quads, cx - w2, cy, cz - d2, strutThick, edgeH, strutThick, edgeYOff, right, up, back, sprite, 0);

        int segments = (int) Math.ceil(h);
        for (int i = 0; i <= segments; i++) {
            float ringY;
            if (i == 0) {
                ringY = lyOffset - 0.001f;
            } else if (i == segments) {
                ringY = lyOffset + h - strutThick + 0.001f;
            } else {
                ringY = lyOffset + (i * (h / segments)) - (strutThick / 2.0f);
            }

            addOrientedBox(quads, cx, cy, cz, w + 0.004f, strutThick, d + 0.004f, ringY, right, up, back, sprite, 0);
        }
    }

    private static void addOrientedBox(FloatArrayList quads,
                                       float cx, float cy, float cz,
                                       float w, float h, float d,
                                       float lyOffset,
                                       Direction right, Direction up, Direction back,
                                       TextureAtlasSprite sprite, int variant) {
        float w2 = w / 2.0f;
        float d2 = d / 2.0f;

        boolean flipU = (variant & 1) != 0;
        boolean flipV = (variant & 2) != 0;

        float baseU = flipU ? sprite.getU1() : sprite.getU0();
        float baseV = flipV ? sprite.getV1() : sprite.getV0();

        float du = flipU ? (sprite.getU0() - sprite.getU1()) : (sprite.getU1() - sprite.getU0());
        float dv = flipV ? (sprite.getV0() - sprite.getV1()) : (sprite.getV1() - sprite.getV0());

        float maxU_w = baseU + du * Math.min(1.0f, w);
        float maxU_d = baseU + du * Math.min(1.0f, d);
        float maxV_d = baseV + dv * Math.min(1.0f, d);

        addFace(quads, cx, cy, cz, right, up, back,
                -w2, lyOffset, -d2, baseU, baseV, w2, lyOffset, -d2, maxU_w, baseV, w2, lyOffset, d2, maxU_w, maxV_d, -w2, lyOffset, d2, baseU, maxV_d,
                0, -1, 0);

        addFace(quads, cx, cy, cz, right, up, back,
                -w2, h + lyOffset, -d2, baseU, baseV, -w2, h + lyOffset, d2, baseU, maxV_d, w2, h + lyOffset, d2, maxU_w, maxV_d, w2, h + lyOffset, -d2, maxU_w, baseV,
                up.getStepX(), up.getStepY(), up.getStepZ());

        float currentY = 0;
        while (currentY < h) {
            float segmentH = Math.min(1.0f, h - currentY);
            float startY = lyOffset + currentY;
            float endY = startY + segmentH;

            float maxV_h = baseV + dv * segmentH;

            addFace(quads, cx, cy, cz, right, up, back,
                    w2, startY, -d2, maxU_w, maxV_h, -w2, startY, -d2, baseU, maxV_h, -w2, endY, -d2, baseU, baseV, w2, endY, -d2, maxU_w, baseV,
                    -back.getStepX(), -back.getStepY(), -back.getStepZ());

            addFace(quads, cx, cy, cz, right, up, back,
                    -w2, startY, d2, maxU_w, maxV_h, w2, startY, d2, baseU, maxV_h, w2, endY, d2, baseU, baseV, -w2, endY, d2, maxU_w, baseV,
                    back.getStepX(), back.getStepY(), back.getStepZ());

            addFace(quads, cx, cy, cz, right, up, back,
                    -w2, startY, -d2, baseU, maxV_h, -w2, startY, d2, maxU_d, maxV_h, -w2, endY, d2, maxU_d, baseV, -w2, endY, -d2, baseU, baseV,
                    -right.getStepX(), -right.getStepY(), -right.getStepZ());

            addFace(quads, cx, cy, cz, right, up, back,
                    w2, startY, d2, baseU, maxV_h, w2, startY, -d2, maxU_d, maxV_h, w2, endY, -d2, maxU_d, baseV, w2, endY, d2, baseU, baseV,
                    right.getStepX(), right.getStepY(), right.getStepZ());

            currentY += segmentH;
        }
    }

    private static void addFace(FloatArrayList quads,
                                float cx, float cy, float cz,
                                Direction right, Direction up, Direction back,
                                float lx1, float ly1, float lz1, float u1, float v1,
                                float lx2, float ly2, float lz2, float u2, float v2,
                                float lx3, float ly3, float lz3, float u3, float v3,
                                float lx4, float ly4, float lz4, float u4, float v4,
                                float nx, float ny, float nz) {

        quads.add(nx);
        quads.add(ny);
        quads.add(nz);
        addVertex(quads, cx, cy, cz, right, up, back, lx1, ly1, lz1, u1, v1);
        addVertex(quads, cx, cy, cz, right, up, back, lx2, ly2, lz2, u2, v2);
        addVertex(quads, cx, cy, cz, right, up, back, lx3, ly3, lz3, u3, v3);
        addVertex(quads, cx, cy, cz, right, up, back, lx4, ly4, lz4, u4, v4);
    }

    private static void addVertex(FloatArrayList quads,
                                  float cx, float cy, float cz,
                                  Direction right, Direction up, Direction back,
                                  float lx, float ly, float lz,
                                  float u, float v) {

        float x = cx + right.getStepX() * lx + up.getStepX() * ly + back.getStepX() * lz;
        float y = cy + right.getStepY() * lx + up.getStepY() * ly + back.getStepY() * lz;
        float z = cz + right.getStepZ() * lx + up.getStepZ() * ly + back.getStepZ() * lz;

        quads.add(x);
        quads.add(y);
        quads.add(z);
        quads.add(u);
        quads.add(v);
    }

    public static void init(){}
}
