package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.Codec;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.misc.AntiMassSpectrometer;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Axes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.GregERender;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Shapes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public class AMSRender extends GregERender<AntiMassSpectrometer, AMSRender> {

    public static final Codec<AMSRender> CODEC = Codec.unit(new AMSRender());
    public static final DynamicRenderType<AntiMassSpectrometer, AMSRender> TYPE = new DynamicRenderType<>(AMSRender.CODEC);

    public AMSRender() {
        super(24.0D);
    }

    @Override
    public DynamicRenderType<AntiMassSpectrometer, AMSRender> getType() {
        return TYPE;
    }

    @Override
    protected boolean isVisible(AntiMassSpectrometer machine) {
        return machine.getRecipeLogic().isWorking();
    }

    @Override
    public void render(AntiMassSpectrometer machine, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        VertexConsumer translucent = buffer.getBuffer(RenderType.translucent());
        TextureAtlasSprite white = sprite(WHITE_CONCRETE);
        long tick = machine.getOffsetTimer() / 3;
        Shapes.orbWithLightning(poseStack, translucent, Axes.of(machine).at(0.0F, 8.0F, 5.0F), tick, 0, 0.5F, 1.0F, 0.5F, white);
    }

    public static void init() {}
}
