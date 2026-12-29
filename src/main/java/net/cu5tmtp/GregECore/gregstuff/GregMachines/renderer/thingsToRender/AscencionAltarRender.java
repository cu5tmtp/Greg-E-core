package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.endgame.AscencionAltar;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Axes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.GregERender;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Shapes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.SmoothProgress;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

public class AscencionAltarRender extends GregERender<AscencionAltar, AscencionAltarRender> {

    public static final Codec<AscencionAltarRender> CODEC = Codec.unit(new AscencionAltarRender());
    public static final DynamicRenderType<AscencionAltar, AscencionAltarRender> TYPE = new DynamicRenderType<>(AscencionAltarRender.CODEC);

    private static final float MAX_OFFSET = 2.25F;
    private static final SmoothProgress PROGRESS = new SmoothProgress(0.05F);

    private static final float[][] FINGER_POSITIONS = {
            {0.45F, 0.0F, 0.32F},
            {0.15F, 0.0F, 0.45F},
            {0.0F, 0.0F, 0.48F},
            {-0.15F, 0.0F, 0.45F},
            {-0.35F, 0.0F, 0.35F}
    };

    public AscencionAltarRender() {
        super(16.0D);
    }

    @Override
    public DynamicRenderType<AscencionAltar, AscencionAltarRender> getType() {
        return TYPE;
    }

    @Override
    protected boolean isVisible(AscencionAltar machine) {
        return machine.getRecipeLogic().isWorking() || PROGRESS.get(machine.getPos()) > 0.0F;
    }

    @Override
    public void render(AscencionAltar machine, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        TextureAtlasSprite white = sprite(WHITE_CONCRETE);
        TextureAtlasSprite black = sprite(BLACK_CONCRETE);
        VertexConsumer solid = buffer.getBuffer(RenderType.cutout());
        Axes axes = Axes.of(machine);
        Vector3f portal = axes.at(0.0F, 7.0F, -5.0F);
        float time = machine.getOffsetTimer() + partialTick;
        float progress = PROGRESS.update(machine.getPos(), machine.getRecipeLogic(), partialTick);

        float portalScale = 1.0F;
        float handOffset = 0.0F;
        boolean fireLasers = false;
        if (progress < 0.2F) {
            portalScale = progress / 0.2F;
        } else if (progress < 0.4F) {
            handOffset = ((progress - 0.2F) / 0.2F) * MAX_OFFSET;
        } else if (progress < 0.6F) {
            handOffset = MAX_OFFSET;
            fireLasers = true;
        } else if (progress < 0.8F) {
            handOffset = MAX_OFFSET * (1.0F - ((progress - 0.6F) / 0.2F));
        } else {
            portalScale = Math.max(0.0F, 1.0F - ((progress - 0.8F) / 0.2F));
        }

        if (portalScale > 0.0F) {
            poseStack.pushPose();
            poseStack.translate(portal.x, portal.y, portal.z);
            poseStack.scale(portalScale * 1.5F, portalScale * 1.5F, portalScale * 1.5F);
            poseStack.mulPose(Axis.YP.rotationDegrees(time * 3.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(time * 1.5F));
            Shapes.sphere(poseStack, solid, 1.0F, 24, 0.1F, 0.1F, 0.1F, 1.0F, black, FULL_BRIGHT);
            poseStack.popPose();
        }

        Vector3f hand = axes.at(0.0F, 7.0F, -5.0F + handOffset);
        if (handOffset > 0.01F) {
            renderHand(poseStack, solid, hand, axes.back().step(), time, white, black);
        }

        if (fireLasers) {
            Vector3f[] sources = {
                    axes.at(0.0F, 5.0F, 6.0F),
                    axes.at(2.0F, 4.0F, 5.0F),
                    axes.at(-2.0F, 4.0F, 6.0F),
                    axes.at(-3.0F, 4.0F, 3.0F),
                    axes.at(-5.0F, 2.0F, -1.0F)
            };
            VertexConsumer lasers = buffer.getBuffer(RenderType.lightning());
            for (int i = 0; i < sources.length; i++) {
                Shapes.lightning(poseStack, lasers, sources[i], hand, time, i, 1.0F, 0.2F, 0.2F, white);
            }
        }
    }

    private void renderHand(PoseStack poseStack, VertexConsumer buffer, Vector3f position, Vector3f forward, float time,
                            TextureAtlasSprite white, TextureAtlasSprite black) {
        poseStack.pushPose();
        poseStack.translate(position.x, position.y, position.z);
        poseStack.mulPose(Axis.YP.rotation((float) Mth.atan2(forward.x, forward.z)));
        poseStack.mulPose(Axis.XP.rotationDegrees(-90));

        poseStack.pushPose();
        poseStack.scale(0.5F, 0.15F, 0.5F);
        Shapes.sphere(poseStack, buffer, 1.0F, 12, 1.0F, 1.0F, 1.0F, 1.0F, white, FULL_BRIGHT);
        poseStack.popPose();

        float fingerMovement = Mth.sin(time * 0.15F) * 12.0F;
        for (int i = 0; i < FINGER_POSITIONS.length; i++) {
            poseStack.pushPose();
            poseStack.translate(FINGER_POSITIONS[i][0], FINGER_POSITIONS[i][1], FINGER_POSITIONS[i][2]);
            poseStack.mulPose(Axis.XP.rotationDegrees((i == 0 ? 45 : 25) + fingerMovement));

            poseStack.pushPose();
            poseStack.scale(0.07F, 0.09F, 0.22F);
            poseStack.translate(0, 0, 0.5);
            Shapes.sphere(poseStack, buffer, 1.0F, 8, 1.0F, 1.0F, 1.0F, 1.0F, white, FULL_BRIGHT);
            poseStack.popPose();

            poseStack.translate(0, 0, 0.25);
            poseStack.mulPose(Axis.XP.rotationDegrees(20 + fingerMovement * 0.5F));
            poseStack.scale(0.05F, 0.07F, 0.18F);
            poseStack.translate(0, 0, 0.5);
            Shapes.sphere(poseStack, buffer, 1.0F, 8, 0.1F, 0.1F, 0.1F, 1.0F, black, FULL_BRIGHT);
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    public static void init() {}
}
