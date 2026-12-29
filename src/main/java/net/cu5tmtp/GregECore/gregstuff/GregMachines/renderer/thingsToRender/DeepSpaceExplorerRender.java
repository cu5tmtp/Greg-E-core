package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.endgame.DeepSpaceExplorer;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Axes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.FadingVertexConsumer;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.LocalRender;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Shapes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.SmoothProgress;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.List;

import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.hash;
import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.mix;
import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.rgb;
import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.smooth;

public class DeepSpaceExplorerRender extends LocalRender<DeepSpaceExplorer, DeepSpaceExplorerRender> {

    public static final Codec<DeepSpaceExplorerRender> CODEC = Codec.unit(new DeepSpaceExplorerRender());
    public static final DynamicRenderType<DeepSpaceExplorer, DeepSpaceExplorerRender> TYPE = new DynamicRenderType<>(DeepSpaceExplorerRender.CODEC);

    private static final SmoothProgress PROGRESS = new SmoothProgress(0.05F);
    private static ItemStack cachedRocket;

    private static final float RETURN_START = 0.65F;

    private static final float CHUTE_OPEN = 0.2F;
    private static final float CHUTE_RELEASE = 0.6F;
    private static final float CHUTE_GONE = 0.7F;
    private static final float RETRO_START = 0.57F;
    private static final float TOUCHDOWN = 0.74F;
    private static final float HATCH_OPEN = 0.78F;
    private static final float CARGO_OUT = 0.82F;
    private static final float CARGO_GONE = 0.96F;
    private static final float CARGO_RISE = 7.2F;
    private static final float BEAM_LENGTH = 11.0F;
    private static final int BEAM_PARTS = 14;
    private static final float FADE_START = 0.95F;

    private static final float GROUND = 0.5F;
    private static final float ENTRY_OFFSET = 34.0F;
    private static final float[][] HEIGHT = {
            {0.0F, 140.0F, -330.0F}, {0.2F, 80.0F, -240.0F}, {0.3F, 62.0F, -155.0F},
            {0.62F, 13.5F, -145.0F}, {TOUCHDOWN, GROUND, 0.0F}
    };

    private static final int PANELS = 6;
    private static final int PANEL_STEPS = 5;
    private static final float PANEL_ANGLE = Mth.TWO_PI / PANELS;
    private static final float SEAM = 0.022F;
    private static final float HULL_BOTTOM = 0.36F;
    private static final float HULL_TOP = 1.05F;
    private static final float BASE_RADIUS = 1.1F;
    private static final float HINGE_RADIUS = 0.78F;
    private static final float NOSE = 1.95F;
    private static final float PETAL_THICKNESS = 0.05F;
    private static final float[][] PETAL = {
            {HINGE_RADIUS, HULL_TOP}, {0.61F, 1.42F}, {0.42F, 1.76F}, {0.2F, 1.9F}, {0.0F, NOSE}
    };

    private static final int CHUTES = 3;
    private static final int GORES = 12;
    private static final int CHUTE_ROWS = 6;
    private static final float CHUTE_RADIUS = 1.9F;
    private static final float CHUTE_DISTANCE = 6.4F;

    private static final float[] HULL = rgb(0xDDE0E5);
    private static final float[] HULL_ALT = rgb(0xC6CAD2);
    private static final float[] SCORCHED = rgb(0x8E7F75);
    private static final float[] SEAM_COLOR = rgb(0x5A606A);
    private static final float[] ACCENT = rgb(0xE8641B);
    private static final float[] SHIELD = rgb(0x46332A);
    private static final float[] SHIELD_HOT = rgb(0xFF8A2E);
    private static final float[] METAL = rgb(0x7D848F);
    private static final float[] DARK = rgb(0x2A2E35);
    private static final float[] WINDOW = rgb(0x1B4C70);
    private static final float[] INSIDE = rgb(0x4A4038);
    private static final float[] CHUTE_ORANGE = rgb(0xF0661A);
    private static final float[] CHUTE_WHITE = rgb(0xF6F3EC);
    private static final float[] LINE = rgb(0xCFCABD);

    private static final int PLASMA_LAYERS = 5;
    private static final float[] PLASMA_HOT = rgb(0xFFF6DC);
    private static final float[] PLASMA = rgb(0xFFA63C);
    private static final float[] PLASMA_EDGE = rgb(0xFF4A14);
    private static final float[] FLAME = rgb(0x6FB4FF);
    private static final float[] FLAME_HOT = rgb(0xF2F8FF);
    private static final float[] STEAM = rgb(0xE6E9EE);
    private static final float[] CARGO_LIGHT = rgb(0xFFD070);

    public DeepSpaceExplorerRender() {
        super(0.0D, 10, 12, 18);
    }

    @Override
    public DynamicRenderType<DeepSpaceExplorer, DeepSpaceExplorerRender> getType() {
        return TYPE;
    }

    private static ItemStack getModRocketItem(String registryName) {
        try {
            ResourceLocation location = ResourceLocation.parse(registryName);
            net.minecraft.world.item.Item item = ForgeRegistries.ITEMS.getValue(location);
            if (item != null && item != net.minecraft.world.item.Items.AIR) {
                return new ItemStack(item);
            }
        } catch (Exception ignored) {
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void render(DeepSpaceExplorer machine, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {

        Vector3f center = Axes.of(machine).at(0.0F, 0.0F, 2.0F);
        renderRocketAndSatelliteCycle(machine, partialTick, poseStack, buffer, center.x, center.y, center.z, packedLight, packedOverlay);
    }

    @OnlyIn(Dist.CLIENT)
    private void renderRocketAndSatelliteCycle(DeepSpaceExplorer machine, float partialTick, PoseStack stack,
                                               MultiBufferSource bufferSource, float x, float y, float z,
                                               int packedLight, int packedOverlay) {
        if (machine.getLevel() == null) return;

        RecipeLogic logic = machine.getRecipeLogic();
        if (!logic.isWorking() && logic.getProgress() <= 0) {
            PROGRESS.remove(machine.getPos());
            return;
        }
        float visualProgress = PROGRESS.forward(machine.getPos(), logic, partialTick);
        if (visualProgress >= RETURN_START) {
            renderCapsule(machine, Math.min(1.0F, (visualProgress - RETURN_START) / (1.0F - RETURN_START)),
                    machine.getOffsetTimer() + partialTick, stack, bufferSource, new Vector3f(x, y, z), packedOverlay);
            return;
        }

        TextureAtlasSprite iron = sprite(IRON_BLOCK);

        int lightAtHeight = packedLight;
        int blockLight = (lightAtHeight & 0xF0) >> 4;
        int skyLight = (lightAtHeight >> 16) & 0xF0;
        if (blockLight < 12) blockLight = 12;
        if (skyLight < 12) skyLight = 12;
        lightAtHeight = (skyLight << 16) | (blockLight << 4);

        stack.pushPose();
        stack.translate(x, y, z);

        VertexConsumer transBuffer = bufferSource.getBuffer(RenderType.translucent());

        if (visualProgress <= 0.5F) {
            float phaseT = visualProgress * 4.0F;
            float rocketY = 0.0F;
            float rocketAlpha = 1.0F;
            boolean showFlame = false;

            if (phaseT < 0.15F) {
                rocketAlpha = phaseT / 0.15F;
                rocketY = 0.0F;
            } else if (phaseT < 0.85F) {
                float t = (phaseT - 0.15F) / 0.70F;
                rocketY = 130.0F * (t * t);
                rocketAlpha = 1.0F;
                showFlame = true;
            } else {
                float t = (phaseT - 0.85F) / 0.15F;
                rocketY = 130.0F + (t * 15.0F);
                rocketAlpha = Mth.clamp(1.0F - t, 0.0F, 1.0F);
                showFlame = true;
            }

            stack.pushPose();
            stack.translate(0.0F, rocketY, 0.0F);

            MultiBufferSource alphaBufferSource = FadingVertexConsumer.wrap(bufferSource, rocketAlpha);

            if (cachedRocket == null) {
                cachedRocket = getModRocketItem("ad_extendra:tier_11_rocket");
            }
            ItemStack rocketStack = cachedRocket;

            if (rocketStack.isEmpty()) {
                Shapes.box(stack, transBuffer, -0.4F, 0.0F, -0.4F, 0.4F, 3.2F, 0.4F, 0.9F, 0.9F, 0.9F, rocketAlpha, rocketAlpha, iron, lightAtHeight);

                Shapes.box(stack, transBuffer, -0.3F, 3.2F, -0.3F, 0.3F, 4.0F, 0.3F, 0.9F, 0.15F, 0.15F, rocketAlpha, rocketAlpha, iron, lightAtHeight);

                Shapes.box(stack, transBuffer, -0.41F, 1.8F, -0.41F, 0.41F, 2.2F, 0.41F, 0.9F, 0.15F, 0.15F, rocketAlpha, rocketAlpha, iron, lightAtHeight);

                Shapes.box(stack, transBuffer, -0.7F, 0.0F, -0.1F, -0.4F, 1.0F, 0.1F, 0.9F, 0.15F, 0.15F, rocketAlpha, rocketAlpha, iron, lightAtHeight);
                Shapes.box(stack, transBuffer, 0.4F, 0.0F, -0.1F, 0.7F, 1.0F, 0.1F, 0.9F, 0.15F, 0.15F, rocketAlpha, rocketAlpha, iron, lightAtHeight);
                Shapes.box(stack, transBuffer, -0.1F, 0.0F, -0.7F, 0.1F, 1.0F, -0.4F, 0.9F, 0.15F, 0.15F, rocketAlpha, rocketAlpha, iron, lightAtHeight);
                Shapes.box(stack, transBuffer, -0.1F, 0.0F, 0.4F, 0.1F, 1.0F, 0.7F, 0.9F, 0.15F, 0.15F, rocketAlpha, rocketAlpha, iron, lightAtHeight);
            } else {
                stack.pushPose();
                stack.translate(0.0F, 1.5F, 0.0F);
                stack.scale(3.0F, 3.0F, 3.0F);

                renderItem(rocketStack, ItemDisplayContext.FIXED, lightAtHeight, packedOverlay, stack, alphaBufferSource, machine.getLevel());
                stack.popPose();
            }

            if (showFlame) {
                float flicker = 0.85F + 0.3F * (float) Math.sin((machine.getLevel().getGameTime() + partialTick) * 2.5F);
                Shapes.box(stack, transBuffer,
                        -0.2F * flicker, -1.2F * flicker, -0.2F * flicker,
                        0.2F * flicker, 0.0F, 0.2F * flicker,
                        1.0F, 0.9F, 0.3F, rocketAlpha, 0.0F, iron, FULL_BRIGHT);

                Shapes.box(stack, transBuffer,
                        -0.38F * flicker, -2.4F * flicker, -0.38F * flicker,
                        0.38F * flicker, 0.0F, 0.38F * flicker,
                        1.0F, 0.3F, 0.0F, rocketAlpha, 0.0F, iron, FULL_BRIGHT);
            }

            stack.popPose();

        }

        stack.popPose();
    }

    @OnlyIn(Dist.CLIENT)
    private void renderCapsule(DeepSpaceExplorer machine, float t, float time, PoseStack poseStack, MultiBufferSource buffers,
                               Vector3f center, int overlay) {
        Direction back = Axes.of(machine).back();
        Vector3f position = position(t);
        float fade = Math.min(t / 0.03F, 1.0F - smooth((t - FADE_START) / (1.0F - FADE_START)));

        int light = LevelRenderer.getLightColor(machine.getLevel(), 
                machine.getPos().relative(back, 2).above(Math.max(1, Mth.floor(position.y + 1.0F))));
        metalLight = LightTexture.pack(Math.max(LightTexture.block(light), 9), LightTexture.sky(light));

        poseStack.pushPose();
        poseStack.translate(center.x, center.y, center.z);
        poseStack.mulPose(Axis.YP.rotation(yaw(back)));
        usePose(poseStack);

        Matrix4f frame = capsuleFrame(t, time);
        VertexConsumer solid = fadingSolid(buffers, fade);
        renderHull(solid, frame, t);
        renderPetals(solid, frame, hatch(t));
        if (t > CHUTE_OPEN && t < CHUTE_GONE) {
            renderChutes(buffers, t, time);
        }
        renderCargo(machine, t, time, poseStack, buffers, overlay);

        VertexConsumer glow = buffers.getBuffer(RenderType.entityTranslucentEmissive(InventoryMenu.BLOCK_ATLAS));
        renderPlasma(glow, t, time);
        renderRetro(glow, frame, t, time);
        renderSteam(glow, t);
        renderCargoLight(glow, t, time, fade);
        poseStack.popPose();
    }

    private static VertexConsumer fadingSolid(MultiBufferSource buffers, float alpha) {
        if (alpha >= 1.0F) {
            return buffers.getBuffer(RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS));
        }
        return new FadingVertexConsumer(buffers.getBuffer(RenderType.entityTranslucent(InventoryMenu.BLOCK_ATLAS)), alpha);
    }

    private static float yaw(Direction back) {
        return back.getAxis().isVertical() ? 0.0F : (float) Mth.atan2(back.getStepX(), back.getStepZ());
    }

    private static float height(float t) {
        for (int i = 1; i < HEIGHT.length; i++) {
            float[] from = HEIGHT[i - 1];
            float[] to = HEIGHT[i];
            if (t <= to[0]) {
                float length = to[0] - from[0];
                float s = (t - from[0]) / length;
                float s2 = s * s;
                float s3 = s2 * s;
                return (2.0F * s3 - 3.0F * s2 + 1.0F) * from[1] + (s3 - 2.0F * s2 + s) * length * from[2] +
                        (3.0F * s2 - 2.0F * s3) * to[1] + (s3 - s2) * length * to[2];
            }
        }
        return GROUND;
    }

    private static Vector3f position(float t) {
        float side = Math.max(0.0F, 1.0F - t / 0.32F);
        return new Vector3f(ENTRY_OFFSET * side * side, height(t), 0.0F);
    }

    private static Matrix4f capsuleFrame(float t, float time) {
        Vector3f position = position(t);
        Vector3f back = position(Math.max(0.0F, t - 0.004F)).sub(position(Math.max(0.004F, t)));
        float tilt = back.lengthSquared() < 1.0E-6F ? 0.0F : -(float) Mth.atan2(back.x, back.y);
        float swing = smooth((t - 0.28F) / 0.08F) * (1.0F - smooth((t - 0.5F) / 0.08F)) * 0.09F;
        return new Matrix4f().translate(position)
                .rotateZ(tilt + swing * Mth.sin(time * 0.055F))
                .rotateX(swing * Mth.sin(time * 0.041F + 1.0F));
    }

    private static float hatch(float t) {
        return smooth((t - HATCH_OPEN) / 0.07F);
    }

    private static float heat(float t) {
        return 1.0F - smooth((t - 0.13F) / 0.08F);
    }

    private void renderHull(VertexConsumer solid, Matrix4f frame, float t) {
        float[] shield = mix(SHIELD, SHIELD_HOT, 1.0F - smooth((t - 0.12F) / 0.3F));
        lathe(solid, frame, 0.0F, 0.0F, 0.55F, 0.03F, shield);
        lathe(solid, frame, 0.55F, 0.03F, 0.9F, 0.11F, shield);
        lathe(solid, frame, 0.9F, 0.11F, 1.12F, 0.24F, shield);
        lathe(solid, frame, 1.12F, 0.24F, 1.15F, 0.31F, METAL);
        lathe(solid, frame, 1.15F, 0.31F, BASE_RADIUS, HULL_BOTTOM, METAL);
        lathe(solid, frame, HINGE_RADIUS, HULL_TOP, 0.7F, HULL_TOP, METAL);
        lathe(solid, frame, 0.7F, HULL_TOP, 0.66F, 0.82F, INSIDE);
        lathe(solid, frame, 0.66F, 0.82F, 0.0F, 0.82F, DARK);

        for (int panel = 0; panel < PANELS; panel++) {
            float from = panel * PANEL_ANGLE;
            float[] base = (panel & 1) == 0 ? HULL : HULL_ALT;
            hullBand(solid, frame, from, 0.0F, 0.22F, mix(base, SCORCHED, 0.75F));
            hullBand(solid, frame, from, 0.22F, 0.74F, base);
            hullBand(solid, frame, from, 0.74F, 0.88F, ACCENT);
            hullBand(solid, frame, from, 0.88F, 1.0F, base);
            Matrix4f side = new Matrix4f(frame).rotateY(-(from + PANEL_ANGLE * 0.5F));
            if ((panel & 1) == 0) {
                renderWindow(solid, side);
            } else {
                renderPod(solid, side);
            }
        }
    }

    private void lathe(VertexConsumer solid, Matrix4f frame, float r0, float y0, float r1, float y1, float[] color) {
        for (int i = 0; i < PANELS * PANEL_STEPS; i++) {
            float step = PANEL_ANGLE / PANEL_STEPS;
            band(solid, frame, i * step, (i + 1) * step, r0, y0, r1, y1, color);
        }
    }

    private void hullBand(VertexConsumer solid, Matrix4f frame, float from, float h0, float h1, float[] color) {
        float r0 = Mth.lerp(h0, BASE_RADIUS, HINGE_RADIUS);
        float r1 = Mth.lerp(h1, BASE_RADIUS, HINGE_RADIUS);
        float y0 = Mth.lerp(h0, HULL_BOTTOM, HULL_TOP);
        float y1 = Mth.lerp(h1, HULL_BOTTOM, HULL_TOP);
        float to = from + PANEL_ANGLE;
        band(solid, frame, from, from + SEAM, r0, y0, r1, y1, SEAM_COLOR);
        band(solid, frame, to - SEAM, to, r0, y0, r1, y1, SEAM_COLOR);
        float step = (PANEL_ANGLE - 2.0F * SEAM) / PANEL_STEPS;
        for (int i = 0; i < PANEL_STEPS; i++) {
            band(solid, frame, from + SEAM + i * step, from + SEAM + (i + 1) * step, r0, y0, r1, y1, color);
        }
    }

    private void band(VertexConsumer solid, Matrix4f frame, float a0, float a1, float r0, float y0, float r1, float y1, float[] color) {
        float middle = (a0 + a1) * 0.5F;
        Vector3f faceNormal = new Vector3f(Mth.cos(middle) * (y1 - y0), r0 - r1, Mth.sin(middle) * (y1 - y0)).normalize(Math.signum(a1 - a0));
        face(solid, frame, around(a0, r0, y0), around(a0, r1, y1), around(a1, r1, y1), around(a1, r0, y0), faceNormal, color);
    }

    private static Vector3f around(float angle, float radius, float y) {
        return new Vector3f(Mth.cos(angle) * radius, y, Mth.sin(angle) * radius);
    }

    private static Matrix4f onHull(Matrix4f side, float h) {
        return new Matrix4f(side)
                .translate(Mth.lerp(h, BASE_RADIUS, HINGE_RADIUS), Mth.lerp(h, HULL_BOTTOM, HULL_TOP), 0.0F)
                .rotateZ((float) Mth.atan2(BASE_RADIUS - HINGE_RADIUS, HULL_TOP - HULL_BOTTOM));
    }

    private void renderWindow(VertexConsumer solid, Matrix4f side) {
        Matrix4f frame = onHull(side, 0.48F);
        box(solid, frame, -0.01F, 0.0F, 0.0F, 0.035F, 0.15F, 0.19F, METAL);
        box(solid, frame, 0.0F, 0.0F, 0.0F, 0.035F, 0.11F, 0.15F, DARK);
        box(solid, frame, 0.005F, 0.0F, 0.0F, 0.035F, 0.09F, 0.13F, WINDOW);
        box(solid, frame, 0.008F, 0.035F, 0.05F, 0.035F, 0.03F, 0.045F, CHUTE_WHITE);
    }

    private void renderPod(VertexConsumer solid, Matrix4f side) {
        Matrix4f frame = onHull(side, 0.26F);
        box(solid, frame, 0.03F, 0.02F, 0.0F, 0.08F, 0.17F, 0.15F, METAL);
        box(solid, frame, 0.03F, 0.05F, 0.0F, 0.1F, 0.05F, 0.12F, ACCENT);
        box(solid, frame, 0.05F, -0.17F, 0.0F, 0.055F, 0.05F, 0.08F, DARK);
    }

    private void renderPetals(VertexConsumer solid, Matrix4f frame, float open) {
        for (int petal = 0; petal < PANELS; petal++) {
            Matrix4f hinge = new Matrix4f(frame).rotateY(-(petal + 0.5F) * PANEL_ANGLE)
                    .translate(HINGE_RADIUS, HULL_TOP, 0.0F).rotateZ(-1.12F * open).translate(-HINGE_RADIUS, -HULL_TOP, 0.0F);
            float half = PANEL_ANGLE * 0.5F - SEAM * 0.5F;
            for (int row = 1; row < PETAL.length; row++) {
                float r0 = PETAL[row - 1][0];
                float y0 = PETAL[row - 1][1];
                float r1 = PETAL[row][0];
                float y1 = PETAL[row][1];
                float[] color = row == 1 ? ((petal & 1) == 0 ? HULL : HULL_ALT) : row == 2 ? HULL : row == 3 ? ACCENT : DARK;
                float in0 = Math.max(0.0F, r0 - PETAL_THICKNESS);
                float in1 = Math.max(0.0F, r1 - PETAL_THICKNESS);
                float inY = row == PETAL.length - 1 ? y1 - PETAL_THICKNESS : y1;
                float step = half * 2.0F / PANEL_STEPS;
                for (int i = 0; i < PANEL_STEPS; i++) {
                    band(solid, hinge, -half + i * step, -half + (i + 1) * step, r0, y0, r1, y1, color);
                    if (open > 0.0F) {
                        band(solid, hinge, -half + (i + 1) * step, -half + i * step, in0, y0, in1, inY, INSIDE);
                    }
                }
                if (open > 0.0F) {
                    petalEdge(solid, hinge, -half, r0, y0, r1, y1, in0, in1, inY, -1.0F);
                    petalEdge(solid, hinge, half, r0, y0, r1, y1, in0, in1, inY, 1.0F);
                }
            }
        }
    }

    private void petalEdge(VertexConsumer solid, Matrix4f frame, float angle, float r0, float y0, float r1, float y1,
                           float in0, float in1, float inY, float side) {
        Vector3f faceNormal = new Vector3f(-Mth.sin(angle) * side, 0.0F, Mth.cos(angle) * side);
        face(solid, frame, around(angle, r0, y0), around(angle, r1, y1), around(angle, in1, inY), around(angle, in0, y0), faceNormal, METAL);
    }

    private void renderChutes(MultiBufferSource buffers, float t, float time) {
        float opened = (t - CHUTE_OPEN) / 0.09F;
        float inflation = smooth(opened) + (opened < 1.6F ? 0.12F * Mth.sin(Mth.clamp(opened - 0.8F, 0.0F, 0.8F) * 3.927F) : 0.0F);
        float released = Mth.clamp((t - CHUTE_RELEASE) / (CHUTE_GONE - CHUTE_RELEASE), 0.0F, 1.0F);
        float reach = smooth(opened * 1.4F);
        inflation *= 1.0F - 0.55F * smooth(released);

        VertexConsumer solid = fadingSolid(buffers, 1.0F - smooth((released - 0.35F) / 0.65F));
        for (int chute = 0; chute < CHUTES; chute++) {
            float angle = chute * Mth.TWO_PI / CHUTES + 0.5F;
            float lean = Mth.lerp(reach, 0.05F, 0.34F) + 0.025F * Mth.sin(time * 0.07F + chute * 2.1F) + released * 0.35F;
            Matrix4f frame = capsuleFrame(Math.min(t, CHUTE_RELEASE), time);
            if (released > 0.0F) {
                frame = new Matrix4f().translate(Mth.cos(angle) * released * 5.0F, released * 6.0F, Mth.sin(angle) * released * 5.0F).mul(frame);
            }
            frame.translate(0.0F, NOSE, 0.0F).rotateY(-angle).rotateZ(-lean);
            renderChute(solid, frame, inflation, Math.max(0.05F, reach), time + chute * 17.0F);
        }
    }

    private void renderChute(VertexConsumer solid, Matrix4f frame, float inflation, float reach, float time) {
        float width = CHUTE_RADIUS * Math.max(0.1F, inflation) * (1.0F + 0.025F * Mth.sin(time * 0.13F));
        float depth = Mth.lerp(Math.min(1.0F, inflation), 1.9F, 1.25F) * reach;
        float rim = CHUTE_DISTANCE * reach - depth;
        for (int row = 0; row < CHUTE_ROWS; row++) {
            for (int gore = 0; gore < GORES; gore++) {
                float[] color = row == 3 ? CHUTE_WHITE : (gore & 1) == 0 ? CHUTE_ORANGE : CHUTE_WHITE;
                for (int half = 0; half < 2; half++) {
                    Vector3f a = canopy(row, gore * 2 + half, width, depth, rim);
                    Vector3f b = canopy(row + 1, gore * 2 + half, width, depth, rim);
                    Vector3f c = canopy(row + 1, gore * 2 + half + 1, width, depth, rim);
                    Vector3f d = canopy(row, gore * 2 + half + 1, width, depth, rim);
                    Vector3f faceNormal = new Vector3f(d).sub(b).cross(new Vector3f(c).sub(a)).normalize();
                    if (faceNormal.y < 0.0F && row < CHUTE_ROWS - 1) {
                        faceNormal.negate();
                    }
                    face(solid, frame, a, b, c, d, faceNormal, color);
                }
            }
        }
        Vector3f knot = new Vector3f(0.0F, rim * 0.22F, 0.0F);
        strand(solid, frame, new Vector3f(), knot, 0.03F);
        for (int gore = 0; gore < GORES; gore++) {
            strand(solid, frame, knot, canopy(CHUTE_ROWS, gore * 2, width, depth, rim), 0.012F);
        }
    }

    private static Vector3f canopy(int row, int column, float width, float depth, float rim) {
        float polar = Mth.lerp((float) row / CHUTE_ROWS, 0.12F, 1.62F);
        float bulge = (column & 1) == 0 ? 1.0F : 1.0F + 0.07F * row / CHUTE_ROWS;
        float radius = width * Mth.sin(polar) * bulge;
        float lift = row == CHUTE_ROWS && (column & 1) == 1 ? 0.1F : 0.0F;
        return around(column * Mth.PI / GORES, radius, rim + depth * Mth.cos(polar) + lift);
    }

    private void strand(VertexConsumer solid, Matrix4f frame, Vector3f from, Vector3f to, float radius) {
        Vector3f direction = new Vector3f(to).sub(from).normalize();
        Vector3f reference = Math.abs(direction.y) < 0.9F ? new Vector3f(0.0F, 1.0F, 0.0F) : new Vector3f(1.0F, 0.0F, 0.0F);
        Vector3f u = new Vector3f(direction).cross(reference).normalize(radius);
        Vector3f v = new Vector3f(direction).cross(u).normalize(radius);
        for (int i = 0; i < 2; i++) {
            Vector3f side = i == 0 ? u : v;
            face(solid, frame, new Vector3f(from).add(side), new Vector3f(to).add(side), new Vector3f(to).sub(side),
                    new Vector3f(from).sub(side), new Vector3f(0.0F, 1.0F, 0.0F), LINE);
        }
    }

    private void renderPlasma(VertexConsumer glow, float t, float time) {
        float heat = heat(t) * Math.min(1.0F, t / 0.03F);
        if (heat <= 0.0F) {
            return;
        }
        Vector3f front = capsuleFrame(t, time).transformPosition(new Vector3f(0.0F, 0.35F, 0.0F));
        float flicker = 1.0F + 0.06F * Mth.sin(time * 1.9F) + 0.04F * Mth.sin(time * 3.1F);
        for (int i = 0; i < PLASMA_LAYERS; i++) {
            float layer = (float) i / (PLASMA_LAYERS - 1);
            sphere(glow, front, Mth.lerp(layer, 1.2F, 2.3F) * flicker, plasmaColor(layer), Mth.lerp(layer, 0.32F, 0.08F) * heat);
        }

        int parts = 22;
        float length = 0.075F;
        for (int i = 0; i < parts; i++) {
            float s0 = (float) i / parts;
            float s1 = (float) (i + 1) / parts;
            Vector3f from = trailPoint(t, s0 * length, time, i);
            Vector3f to = trailPoint(t, s1 * length, time, i + 1);
            float strength = heat * (1.0F - s0);
            for (int j = 0; j < PLASMA_LAYERS; j++) {
                float layer = (float) j / (PLASMA_LAYERS - 1);
                float radius = Mth.lerp(layer, 0.45F, 2.1F);
                float taper = Mth.lerp(layer, 1.0F, 0.8F);
                tube(glow, from, to, radius * (1.0F - s0 * taper), radius * (1.0F - s1 * taper), plasmaColor(layer),
                        Mth.lerp(layer, 0.42F, 0.09F) * strength);
            }
        }
        for (int i = 0; i < 36; i++) {
            float age = (time * 0.06F + i / 36.0F) % 1.0F;
            Vector3f spark = trailPoint(t, age * length * 1.3F, time, 0);
            float spread = 0.8F + age * 2.2F;
            spark.add(hash(i * 7 + 1) * spread, hash(i * 7 + 2) * spread, hash(i * 7 + 3) * spread);
            sphereSpark(glow, spark, 0.1F * (1.0F - age) + 0.03F, PLASMA_HOT, heat * (1.0F - age));
        }
    }

    private static float[] plasmaColor(float layer) {
        return layer < 0.5F ? mix(PLASMA_HOT, PLASMA, layer * 2.0F) : mix(PLASMA, PLASMA_EDGE, layer * 2.0F - 1.0F);
    }

    private static Vector3f trailPoint(float t, float behind, float time, int index) {
        float at = t - behind;
        Vector3f point = position(Math.max(0.0F, at));
        if (at < 0.0F) {
            point.add(ENTRY_OFFSET * 2.0F / 0.32F * -at, 330.0F * -at, 0.0F);
        }
        float wobble = Math.min(1.0F, index * 0.12F) * 0.1F;
        return point.add(Mth.sin(time * 0.9F + index * 1.3F) * wobble, 0.5F, Mth.cos(time * 0.7F + index * 1.7F) * wobble);
    }

    private void sphereSpark(VertexConsumer glow, Vector3f center, float size, float[] color, float alpha) {
        tube(glow, new Vector3f(center).sub(0.0F, size, 0.0F), center, 0.0F, size, color, alpha);
        tube(glow, center, new Vector3f(center).add(0.0F, size, 0.0F), size, 0.0F, color, alpha);
    }

    private void renderRetro(VertexConsumer glow, Matrix4f frame, float t, float time) {
        float power = smooth((t - RETRO_START) / 0.03F) * (1.0F - smooth((t - TOUCHDOWN + 0.012F) / 0.015F));
        if (power <= 0.0F) {
            return;
        }
        for (int panel = 1; panel < PANELS; panel += 2) {
            float angle = (panel + 0.5F) * PANEL_ANGLE;
            Vector3f nozzle = frame.transformPosition(around(angle, 1.13F, 0.33F));
            float flicker = 0.9F + 0.12F * Mth.sin(time * 2.7F + panel) + 0.08F * Mth.sin(time * 4.3F + panel * 2.0F);
            float length = Math.min(2.6F * flicker * power, nozzle.y - GROUND);
            if (length <= 0.02F) {
                continue;
            }
            Vector3f end = new Vector3f(nozzle).add(around(angle, 0.05F, -length));
            Vector3f middle = new Vector3f(nozzle).lerp(end, 0.3F);
            tube(glow, nozzle, middle, 0.06F, 0.1F, FLAME_HOT, 0.9F * power);
            tube(glow, middle, new Vector3f(nozzle).lerp(end, 0.75F), 0.1F, 0.0F, FLAME_HOT, 0.7F * power);
            tube(glow, nozzle, middle, 0.09F, 0.19F, FLAME, 0.5F * power);
            tube(glow, middle, end, 0.19F, 0.04F, FLAME, 0.4F * power);
            sphere(glow, nozzle, 0.2F * flicker, FLAME, 0.3F * power);
        }
    }

    private void renderSteam(VertexConsumer glow, float t) {
        float start = TOUCHDOWN - 0.05F;
        float span = 0.16F;
        for (int i = 0; i < 26; i++) {
            float age = (t - start - (i % 13) / 13.0F * 0.05F) / (span - 0.05F);
            if (age <= 0.0F || age >= 1.0F) {
                continue;
            }
            float angle = i * 2.4F + hash(i * 3 + 5) * 0.4F;
            float size = 0.18F + 0.3F * age;
            float distance = Math.min(1.45F - size, 0.5F + age * 1.2F);
            float rise = GROUND + size * 0.7F + age * age * (1.6F + hash(i * 5 + 2)) * (0.6F + (i & 3) * 0.35F);
            sphere(glow, around(angle, distance, rise), size, STEAM, 0.16F * Mth.sin(Mth.PI * Math.min(1.0F, age * 1.4F + 0.05F) * 0.5F) * (1.0F - age));
        }
    }

    @OnlyIn(Dist.CLIENT)
    private void renderCargo(DeepSpaceExplorer machine, float t, float time, PoseStack poseStack, MultiBufferSource buffers, int overlay) {
        List<ItemStack> cargo = machine.cargo;
        if (t <= CARGO_OUT || t >= CARGO_GONE) {
            return;
        }
        for (int i = 0; i < cargo.size(); i++) {
            float age = (t - CARGO_OUT - i * 0.008F) / 0.06F;
            float out = smooth(age);
            float rise = smooth((t - 0.885F - i * 0.003F) / 0.05F);
            float gone = smooth((t - 0.935F - i * 0.003F) / 0.01F);
            float scale = 0.62F * out * (1.0F - gone);
            if (scale <= 0.01F) {
                continue;
            }
            float angle = time * 0.05F + i * Mth.TWO_PI / cargo.size();
            float radius = cargo.size() == 1 ? 0.0F : 0.75F * out;
            Vector3f place = around(angle, radius, GROUND + 1.0F + 1.9F * out + 0.07F * Mth.sin(time * 0.1F + i) + rise * CARGO_RISE);
            poseStack.pushPose();
            poseStack.translate(place.x, place.y, place.z);
            poseStack.mulPose(Axis.YP.rotation(time * 0.07F + i));
            poseStack.scale(scale, scale, scale);
            renderItem(cargo.get(i), ItemDisplayContext.FIXED, FULL_BRIGHT, overlay, poseStack, buffers, machine.getLevel());
            poseStack.popPose();
        }
    }

    private void renderCargoLight(VertexConsumer glow, float t, float time, float fade) {
        float power = hatch(t) * fade;
        if (power <= 0.0F) {
            return;
        }
        float pulse = 1.0F + 0.06F * Mth.sin(time * 0.15F);
        float bottom = GROUND + 0.84F;
        Vector3f core = new Vector3f(0.0F, GROUND + 1.0F, 0.0F);
        sphere(glow, core, 0.3F * pulse, PLASMA_HOT, 0.75F * power);
        sphere(glow, core, 0.48F * pulse, CARGO_LIGHT, 0.35F * power);
        float length = BEAM_LENGTH * power;
        for (int i = 0; i < BEAM_PARTS; i++) {
            float s0 = (float) i / BEAM_PARTS;
            float s1 = (float) (i + 1) / BEAM_PARTS;
            Vector3f from = new Vector3f(0.0F, bottom + length * s0, 0.0F);
            Vector3f to = new Vector3f(0.0F, bottom + length * s1, 0.0F);
            float alpha = (1.0F - s1) * power;
            tube(glow, from, to, Mth.lerp(s0, 0.6F, 1.2F), Mth.lerp(s1, 0.6F, 1.2F), CARGO_LIGHT, 0.18F * alpha);
            tube(glow, from, to, Mth.lerp(s0, 0.3F, 0.7F), Mth.lerp(s1, 0.3F, 0.7F), PLASMA_HOT, 0.12F * alpha);
        }
        for (int i = 0; i < 48; i++) {
            float age = (time * 0.009F + i / 48.0F) % 1.0F;
            float angle = i * 2.4F + age * 2.0F;
            Vector3f spark = around(angle, 0.25F + 0.6F * age + 0.15F * hash(i), bottom + age * length);
            sphereSpark(glow, spark, 0.035F, CARGO_LIGHT, Mth.sin(age * Mth.PI) * power);
        }
    }

    @Override
    public AABB getRenderBoundingBox(DeepSpaceExplorer machine) {
        return new AABB(machine.getPos()).expandTowards(0.0D, 150.0D, 0.0D).inflate(40.0D, 0.0D, 40.0D);
    }

    public static void init(){}
}
