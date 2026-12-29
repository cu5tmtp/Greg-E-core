package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.Codec;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.endgame.SubatomicAntimatterSyntheticator;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Axes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.GregERender;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Shapes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public class SASRender extends GregERender<SubatomicAntimatterSyntheticator, SASRender> {

    public static final Codec<SASRender> CODEC = Codec.unit(new SASRender());
    public static final DynamicRenderType<SubatomicAntimatterSyntheticator, SASRender> TYPE = new DynamicRenderType<>(SASRender.CODEC);

    public SASRender() {
        super(24.0D);
    }

    @Override
    public DynamicRenderType<SubatomicAntimatterSyntheticator, SASRender> getType() {
        return TYPE;
    }

    @Override
    protected boolean isVisible(SubatomicAntimatterSyntheticator machine) {
        return machine.getRecipeLogic().isWorking();
    }

    @Override
    public void render(SubatomicAntimatterSyntheticator machine, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        VertexConsumer translucent = buffer.getBuffer(RenderType.translucent());
        TextureAtlasSprite white = sprite(WHITE_CONCRETE);
        long tick = machine.getOffsetTimer() / 3;
        Axes axes = Axes.of(machine);
        Shapes.orbWithLightning(poseStack, translucent, axes.at(8.0F, 9.0F, 0.0F), tick, 0, 1.0F, 1.0F, 1.0F, white);
        Shapes.orbWithLightning(poseStack, translucent, axes.at(-8.0F, 9.0F, 0.0F), tick, 100, 1.0F, 1.0F, 1.0F, white);
    }

    public static void init() {}
}
