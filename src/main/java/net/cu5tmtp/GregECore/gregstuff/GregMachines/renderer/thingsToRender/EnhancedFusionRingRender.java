package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.client.renderer.GTRenderTypes;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.gregtechceu.gtceu.client.util.RenderBufferHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.Codec;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.reactors.EnhancedFusionReactor;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Axes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.GregERender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;
import static net.minecraft.util.FastColor.ARGB32.*;

public class EnhancedFusionRingRender extends GregERender<EnhancedFusionReactor, EnhancedFusionRingRender> {

    public static final Codec<EnhancedFusionRingRender> CODEC = Codec.unit(EnhancedFusionRingRender::new);
    public static final DynamicRenderType<EnhancedFusionReactor, EnhancedFusionRingRender> TYPE = new DynamicRenderType<>(EnhancedFusionRingRender.CODEC);

    public static final float FADEOUT = 60;
    protected float delta = 0;
    protected int lastColor = -1;

    //Modified render file from GTCEu fusion reactor arc renderer, thanks for making it public!
    public EnhancedFusionRingRender() {
        super(8.0D);
    }

    @Override
    public DynamicRenderType<EnhancedFusionReactor, EnhancedFusionRingRender> getType() {
        return TYPE;
    }

    @Override
    protected boolean isVisible(EnhancedFusionReactor machine) {
        return machine.getRecipeLogic().isWorking();
    }

    @Override
    public void render(EnhancedFusionReactor machine, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        if (!machine.getRecipeLogic().isWorking() && delta <= 0) {
            return;
        }

        renderLightRing(machine, partialTick, poseStack, buffer.getBuffer(GTRenderTypes.getLightRing()));
    }

    @OnlyIn(Dist.CLIENT)
    private void renderLightRing(EnhancedFusionReactor machine, float partialTicks, PoseStack stack,
                                 VertexConsumer buffer) {
        var color = machine.getColor();
        var alpha = 1f;
        if (machine.getRecipeLogic().isWorking()) {
            lastColor = color;
            delta = FADEOUT;
        } else {
            alpha = delta / FADEOUT;
            lastColor = color(Mth.floor(alpha * 255), red(lastColor), green(lastColor), blue(lastColor));
            delta -= Minecraft.getInstance().getDeltaFrameTime();
        }

        final var lerpFactor = Math.abs((Math.abs(machine.getOffsetTimer() % 50) + partialTicks) - 25) / 25;
        Axes axes = Axes.of(machine);
        Vector3f center = axes.at(0.0F, 1.0F, 6.0F);

        var r = Mth.lerp(lerpFactor, red(lastColor), 255) / 255f;
        var g = Mth.lerp(lerpFactor, green(lastColor), 255) / 255f;
        var b = Mth.lerp(lerpFactor, blue(lastColor), 255) / 255f;

        RenderBufferHelper.renderRing(stack, buffer,
                center.x, center.y, center.z,
                4.2F, 0.2F, 10, 20,
                r, g, b, alpha, axes.up().getAxis());
    }

    @Override
    public boolean shouldRenderOffScreen(EnhancedFusionReactor machine) {
        return machine.getRecipeLogic().isWorking();
    }

    public static void init(){}
}
