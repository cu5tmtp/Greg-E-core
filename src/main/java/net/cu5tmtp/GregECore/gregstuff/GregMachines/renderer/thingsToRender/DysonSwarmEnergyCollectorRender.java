package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.dyson.DysonSwarmEnergyCollector;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Axes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.GregERender;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Shapes;
import net.minecraft.client.renderer.MultiBufferSource;

public class DysonSwarmEnergyCollectorRender extends GregERender<DysonSwarmEnergyCollector, DysonSwarmEnergyCollectorRender> {

    public static final Codec<DysonSwarmEnergyCollectorRender> CODEC = Codec.unit(DysonSwarmEnergyCollectorRender::new);
    public static final DynamicRenderType<DysonSwarmEnergyCollector, DysonSwarmEnergyCollectorRender> TYPE = new DynamicRenderType<>(DysonSwarmEnergyCollectorRender.CODEC);

    private static final float[] START_COLOR = {1.0F, 1.0F, 1.0F};
    private static final float[] TARGET_COLOR = {0.7F, 0.65F, 0.2F};

    public DysonSwarmEnergyCollectorRender() {
        super(32.0D);
    }

    @Override
    public DynamicRenderType<DysonSwarmEnergyCollector, DysonSwarmEnergyCollectorRender> getType() {
        return TYPE;
    }

    @Override
    protected boolean isVisible(DysonSwarmEnergyCollector machine) {
        return machine.getRecipeLogic().isWorking();
    }

    @Override
    public void render(DysonSwarmEnergyCollector machine, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        Axes axes = Axes.of(machine);
        float travel = (machine.getOffsetTimer() + partialTick) * 0.15F;
        Shapes.risingRings(poseStack, buffer, axes.at(-3.0F, 16.0F, 4.0F), axes.up().getOpposite(), travel, 10.0F, 4, 1.5F,
                0.5F, 4.5F, 0.2F, START_COLOR, TARGET_COLOR);
    }

    @Override
    public boolean shouldRenderOffScreen(DysonSwarmEnergyCollector machine) {
        return machine.getRecipeLogic().isWorking();
    }

    public static void init() {}
}
