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
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;

import java.util.Map;
import java.util.WeakHashMap;

import static net.minecraft.util.FastColor.ARGB32.*;

public class EnhancedFusionRingRender extends GregERender<EnhancedFusionReactor, EnhancedFusionRingRender> {

    public static final Codec<EnhancedFusionRingRender> CODEC = Codec.unit(EnhancedFusionRingRender::new);
    public static final DynamicRenderType<EnhancedFusionReactor, EnhancedFusionRingRender> TYPE = new DynamicRenderType<>(EnhancedFusionRingRender.CODEC);

    public static final float FADEOUT = 60;
    private final Map<EnhancedFusionReactor, Long> lastWorking = new WeakHashMap<>();

    //Modified render file from GTCEu fusion reactor arc renderer, thanks for making it public!
    public EnhancedFusionRingRender() {
        super(12.0D);
    }

    @Override
    public DynamicRenderType<EnhancedFusionReactor, EnhancedFusionRingRender> getType() {
        return TYPE;
    }

    @Override
    protected boolean isVisible(EnhancedFusionReactor machine) {
        if (machine.getRecipeLogic().isWorking()) {
            lastWorking.put(machine, machine.getOffsetTimer());
        }
        return alpha(machine, 0.0F) > 0.0F;
    }

    private float alpha(EnhancedFusionReactor machine, float partialTick) {
        Long last = lastWorking.get(machine);
        if (last == null || !machine.isFormed()) {
            return 0.0F;
        }
        return machine.getRecipeLogic().isWorking() ? 1.0F :
                Mth.clamp(1.0F - (machine.getOffsetTimer() - last + partialTick) / FADEOUT, 0.0F, 1.0F);
    }

    @Override
    public void render(EnhancedFusionReactor machine, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        renderLightRing(machine, partialTick, poseStack, buffer.getBuffer(GTRenderTypes.getLightRing()));
    }

    @OnlyIn(Dist.CLIENT)
    private void renderLightRing(EnhancedFusionReactor machine, float partialTicks, PoseStack stack,
                                 VertexConsumer buffer) {
        var color = machine.getColor();
        var alpha = alpha(machine, partialTicks);

        final var lerpFactor = Math.abs((Math.abs(machine.getOffsetTimer() % 50) + partialTicks) - 25) / 25;
        Axes axes = Axes.of(machine);
        Vector3f center = axes.at(0.0F, 1.0F, 6.0F);

        var r = Mth.lerp(lerpFactor, red(color), 255) / 255f;
        var g = Mth.lerp(lerpFactor, green(color), 255) / 255f;
        var b = Mth.lerp(lerpFactor, blue(color), 255) / 255f;

        RenderBufferHelper.renderRing(stack, buffer,
                center.x, center.y, center.z,
                4.2F, 0.2F, 10, 20,
                r, g, b, alpha, axes.up().getAxis());
    }

    public static void init(){}
}
