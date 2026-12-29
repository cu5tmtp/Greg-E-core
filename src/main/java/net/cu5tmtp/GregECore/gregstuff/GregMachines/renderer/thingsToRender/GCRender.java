package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.euclid.GenesisCrucible;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Axes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.GregERender;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Shapes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import org.joml.Vector3f;

public class GCRender extends GregERender<GenesisCrucible, GCRender> {

    public static final Codec<GCRender> CODEC = Codec.unit(new GCRender());
    public static final DynamicRenderType<GenesisCrucible, GCRender> TYPE = new DynamicRenderType<>(GCRender.CODEC);

    private record CaseConfig(int forward, int above, int right, float[] color) {}

    private static final CaseConfig[] CASE_CONFIGS = {
            new CaseConfig(4, 17, 10, new float[]{0.05F, 0.05F, 0.05F}),
            new CaseConfig(4, 17, -10, new float[]{1.0F, 1.0F, 0.0F}),
            new CaseConfig(-16, 17, -10, new float[]{1.0F, 1.0F, 0.0F}),
            new CaseConfig(-16, 17, 10, new float[]{0.2F, 1.0F, 0.2F})
    };

    public GCRender() {
        super(40.0D);
    }

    @Override
    public DynamicRenderType<GenesisCrucible, GCRender> getType() {
        return TYPE;
    }

    @Override
    protected boolean isVisible(GenesisCrucible machine) {
        return machine.getRecipeLogic().isWorking();
    }

    @Override
    public void render(GenesisCrucible machine, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        Shapes.orbWithLightning(poseStack, buffer.getBuffer(RenderType.translucent()), Axes.of(machine).at(0.0F, 19.0F, 6.0F),
                machine.getOffsetTimer() / 3, 0, 1.0F, 1.0F, 1.0F, sprite(WHITE_CONCRETE));

        Direction forward = machine.getFrontFacing();
        Direction right = forward.getClockWise();
        float travel = (machine.getOffsetTimer() + partialTick) * 0.1F;
        for (int i = 0; i < CASE_CONFIGS.length; i++) {
            if ((machine.activeCasesMask & (1 << i)) == 0) {
                continue;
            }
            CaseConfig config = CASE_CONFIGS[i];
            Vector3f base = new Vector3f(0.5F + forward.getStepX() * config.forward + right.getStepX() * config.right,
                    config.above - 2.5F,
                    0.5F + forward.getStepZ() * config.forward + right.getStepZ() * config.right);
            Shapes.risingRings(poseStack, buffer, base, Direction.UP, travel, 10.0F, 3, 1.0F, 2.65F, 2.65F, 0.15F,
                    config.color, config.color);
        }
    }

    public static void init() {}
}
