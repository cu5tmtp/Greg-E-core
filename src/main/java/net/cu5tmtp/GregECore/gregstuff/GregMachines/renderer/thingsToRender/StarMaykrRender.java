package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.endgame.StarMaykr;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Axes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.GregERender;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Shapes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import org.joml.Vector3f;

public class StarMaykrRender extends GregERender<StarMaykr, StarMaykrRender> {

    public static final Codec<StarMaykrRender> CODEC = Codec.unit(new StarMaykrRender());
    public static final DynamicRenderType<StarMaykr, StarMaykrRender> TYPE = new DynamicRenderType<>(StarMaykrRender.CODEC);

    public StarMaykrRender() {
        super(12.0D);
    }

    @Override
    public DynamicRenderType<StarMaykr, StarMaykrRender> getType() {
        return TYPE;
    }

    @Override
    public void render(StarMaykr machine, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        TextureAtlasSprite lava = sprite(IClientFluidTypeExtensions.of(Fluids.LAVA).getStillTexture());
        TextureAtlasSprite white = sprite(WHITE_CONCRETE);
        VertexConsumer cutout = buffer.getBuffer(RenderType.cutout());
        Vector3f center = Axes.of(machine).at(0.0F, 5.0F, 5.0F);
        float time = machine.getOffsetTimer() + partialTick;

        Shapes.sphere(poseStack, cutout, center, 1.2F, 24, 1.0F, 1.0F, 1.0F, 1.0F, lava, FULL_BRIGHT);

        poseStack.pushPose();
        poseStack.translate(center.x, center.y, center.z);
        poseStack.mulPose(Axis.YP.rotationDegrees(time * 2.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(45.0F));
        Shapes.torus(poseStack, cutout, 2.5F, 0.15F, Mth.TWO_PI, 32, 16, 0.15F, 0.15F, 0.15F, white, packedLight);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(center.x, center.y, center.z);
        poseStack.mulPose(Axis.ZP.rotationDegrees(time * -1.5F));
        poseStack.mulPose(Axis.XP.rotationDegrees(-45.0F));
        Shapes.torus(poseStack, cutout, 3.2F, 0.12F, Mth.TWO_PI, 32, 16, 0.15F, 0.15F, 0.15F, white, packedLight);
        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(StarMaykr machine) {
        return machine.getRecipeLogic().isWorking();
    }

    public static void init() {}
}
