package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.dyson.DysonSwarmLauncher;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Axes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.GregERender;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Shapes;
import net.minecraft.client.renderer.MultiBufferSource;

public class DysonSwarmLauncherRender extends GregERender<DysonSwarmLauncher, DysonSwarmLauncherRender> {

    public static final Codec<DysonSwarmLauncherRender> CODEC = Codec.unit(DysonSwarmLauncherRender::new);
    public static final DynamicRenderType<DysonSwarmLauncher, DysonSwarmLauncherRender> TYPE = new DynamicRenderType<>(DysonSwarmLauncherRender.CODEC);

    private static final float[] COLOR = {0.53F, 0.81F, 0.92F};

    public DysonSwarmLauncherRender() {
        super(32.0D);
    }

    @Override
    public DynamicRenderType<DysonSwarmLauncher, DysonSwarmLauncherRender> getType() {
        return TYPE;
    }

    @Override
    protected boolean isVisible(DysonSwarmLauncher machine) {
        return machine.getRecipeLogic().isWorking();
    }

    @Override
    public void render(DysonSwarmLauncher machine, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        Axes axes = Axes.of(machine);
        float travel = (machine.getOffsetTimer() + partialTick) * 0.2F;
        Shapes.risingRings(poseStack, buffer, axes.at(-1.0F, 5.0F, 5.0F), axes.up(), travel, 15.0F, 3, 2.0F,
                2.5F, 2.5F, 0.2F, COLOR, COLOR);
    }

    @Override
    public boolean shouldRenderOffScreen(DysonSwarmLauncher machine) {
        return machine.getRecipeLogic().isWorking();
    }

    public static void init() {}
}
