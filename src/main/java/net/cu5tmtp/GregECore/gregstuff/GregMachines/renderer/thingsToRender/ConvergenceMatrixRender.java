package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.Codec;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.euclid.ConvergenceMatrix;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Axes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.GregERender;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Shapes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public class ConvergenceMatrixRender extends GregERender<ConvergenceMatrix, ConvergenceMatrixRender> {

    public static final Codec<ConvergenceMatrixRender> CODEC = Codec.unit(new ConvergenceMatrixRender());
    public static final DynamicRenderType<ConvergenceMatrix, ConvergenceMatrixRender> TYPE = new DynamicRenderType<>(ConvergenceMatrixRender.CODEC);

    public ConvergenceMatrixRender() {
        super(24.0D);
    }

    @Override
    public DynamicRenderType<ConvergenceMatrix, ConvergenceMatrixRender> getType() {
        return TYPE;
    }

    @Override
    protected boolean isVisible(ConvergenceMatrix machine) {
        return machine.getRecipeLogic().isWorking();
    }

    @Override
    public void render(ConvergenceMatrix machine, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        VertexConsumer translucent = buffer.getBuffer(RenderType.translucent());
        TextureAtlasSprite white = sprite(WHITE_CONCRETE);
        long tick = machine.getOffsetTimer() / 3;
        Shapes.orbWithLightning(poseStack, translucent, Axes.of(machine).at(0.0F, 0.0F, 6.0F), tick, 0, 0.8F, 0.7F, 1.0F, white);
    }

    public static void init() {}
}
