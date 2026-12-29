package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.Codec;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.endgame.RealityFractureEngine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Axes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.GregERender;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Shapes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Random;

public class RealityFractureEngineRender extends GregERender<RealityFractureEngine, RealityFractureEngineRender> {

    public static final Codec<RealityFractureEngineRender> CODEC = Codec.unit(new RealityFractureEngineRender());
    public static final DynamicRenderType<RealityFractureEngine, RealityFractureEngineRender> TYPE = new DynamicRenderType<>(RealityFractureEngineRender.CODEC);

    private static final ResourceLocation RIFT_TEXTURE = ResourceLocation.parse("minecraft:textures/entity/end_portal.png");

    private record Eye(float x, float z, float scale, float[] color, float[] lightning) {}

    private static final Eye[] EYES = {
            new Eye(0.0F, 21.0F, 0.6F, new float[]{0.2F, 1.0F, 0.2F}, new float[]{0.4F, 1.0F, 0.4F}), // Center
            new Eye(-17.0F, 4.0F, 0.5F, new float[]{1.0F, 0.3F, 0.3F}, new float[]{1.0F, 0.3F, 0.3F}), // Left
            new Eye(17.0F, 4.0F, 0.5F, new float[]{0.6F, 0.6F, 1.0F}, new float[]{0.6F, 0.6F, 1.0F}) // Right
    };

    private final Random random = new Random();

    public RealityFractureEngineRender() {
        super(40.0D);
    }

    @Override
    public DynamicRenderType<RealityFractureEngine, RealityFractureEngineRender> getType() {
        return TYPE;
    }

    @Override
    public void render(RealityFractureEngine machine, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        VertexConsumer solid = buffer.getBuffer(RenderType.entitySolid(InventoryMenu.BLOCK_ATLAS));
        TextureAtlasSprite white = sprite(WHITE_CONCRETE);
        TextureAtlasSprite black = sprite(BLACK_CONCRETE);
        Axes axes = Axes.of(machine);
        boolean working = machine.getRecipeLogic().isWorking();

        if (working) {
            Shapes.sphere(poseStack, buffer.getBuffer(RenderType.entityTranslucentCull(RIFT_TEXTURE)), axes.at(0.0F, 15.0F, 4.0F),
                    1.0F, 16, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F, 4.0F, 0.0F, 4.0F, FULL_BRIGHT);
        }

        VertexConsumer lightning = null;
        if (working && machine.getOffsetTimer() % 8 < 3) {
            lightning = buffer.getBuffer(RenderType.lightning());
            random.setSeed(machine.getOffsetTimer() / 3);
        }

        for (int i = 0; i < EYES.length; i++) {
            if (!machine.areEyesIn[i]) {
                continue;
            }
            Eye eye = EYES[i];
            float side = -Math.signum(eye.x);
            Vector3f position = axes.at(eye.x, 15.0F, eye.z);
            Vector3f direction = axes.direction(side * 90.0F, 0.0F, -1.0F).normalize();
            renderEye(poseStack, solid, position, eye, side == 0.0F ? direction : new Vector3f(direction).negate(), white, black);
            if (lightning != null) {
                Vector3f start = new Vector3f(direction).mul(2.0F).add(position);
                Vector3f end = new Vector3f(direction).mul(14.0F).add(position);
                Shapes.lightning(poseStack, lightning, start, end, random, 0.65F, 0.18F,
                        eye.lightning[0], eye.lightning[1], eye.lightning[2], 1.0F, white);
            }
        }
    }

    private void renderEye(PoseStack poseStack, VertexConsumer buffer, Vector3f position, Eye eye, Vector3f look,
                           TextureAtlasSprite white, TextureAtlasSprite black) {
        float scale = eye.scale;
        Shapes.sphere(poseStack, buffer, position, scale, 16, eye.color[0], eye.color[1], eye.color[2], 1.0F, white, FULL_BRIGHT);

        poseStack.pushPose();
        poseStack.translate(position.x, position.y, position.z);
        poseStack.mulPose(new Quaternionf().lookAlong(look, new Vector3f(0.0F, 1.0F, 0.0F)));
        poseStack.translate(0, 0, scale * 0.95F);
        poseStack.scale(scale * 0.35F, scale * 0.35F, scale * 0.1F);
        Shapes.sphere(poseStack, buffer, 1.0F, 12, 0.01F, 0.01F, 0.01F, 1.0F, black, FULL_BRIGHT);
        poseStack.popPose();
    }

    public static void init() {}
}
