package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.Codec;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.euclid.QuantumSynergizer;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Axes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.GregERender;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Shapes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.joml.Vector3f;

public class QuantumSynergizerRender extends GregERender<QuantumSynergizer, QuantumSynergizerRender> {

    public static final Codec<QuantumSynergizerRender> CODEC = Codec.unit(new QuantumSynergizerRender());
    public static final DynamicRenderType<QuantumSynergizer, QuantumSynergizerRender> TYPE = new DynamicRenderType<>(QuantumSynergizerRender.CODEC);

    public QuantumSynergizerRender() {
        super(64.0D);
    }

    @Override
    public DynamicRenderType<QuantumSynergizer, QuantumSynergizerRender> getType() {
        return TYPE;
    }

    @Override
    protected boolean isVisible(QuantumSynergizer machine) {
        return machine.getRecipeLogic().isWorking();
    }

    @Override
    public void render(QuantumSynergizer machine, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        VertexConsumer translucent = buffer.getBuffer(RenderType.translucent());
        TextureAtlasSprite white = sprite(WHITE_CONCRETE);
        long tick = machine.getOffsetTimer() / 3;
        Axes axes = Axes.of(machine);
        int combo = machine.getComboCount();
        if (combo >= 1) {
            Shapes.orbWithLightning(poseStack, translucent, axes.at(-8.0F, 4.0F, 4.0F), tick, 100, 1.0F, 1.0F, 1.0F, white);
        }
        if (combo >= 2) {
            Shapes.orbWithLightning(poseStack, translucent, axes.at(0.0F, 4.0F, 4.0F), tick, 0, 1.0F, 1.0F, 1.0F, white);
        }
        if (combo >= 3) {
            Shapes.orbWithLightning(poseStack, translucent, axes.at(8.0F, 4.0F, 4.0F), tick, 200, 1.0F, 1.0F, 1.0F, white);
        }

        Vector3f leftBottom = axes.at(-8.0F, 7.0F, 4.0F);
        Vector3f leftTop = axes.at(-8.0F, 14.0F, 4.0F);
        Vector3f centerBottom = axes.at(0.0F, 7.0F, 4.0F);
        Vector3f centerTop = axes.at(0.0F, 14.0F, 4.0F);
        Vector3f rightBottom = axes.at(8.0F, 7.0F, 4.0F);
        Vector3f rightTop = axes.at(8.0F, 14.0F, 4.0F);
        for (int i = 0; i < combo; i++) {
            int seed = i * 10;
            Shapes.lightning(poseStack, translucent, leftBottom, leftTop, tick, seed + 1, 1.0F, 1.0F, 1.0F, white);
            Shapes.lightning(poseStack, translucent, leftTop, centerTop, tick, seed + 2, 0.8F, 1.0F, 1.0F, white);
            if (combo >= 2) {
                Shapes.lightning(poseStack, translucent, centerBottom, centerTop, tick, seed, 1.0F, 1.0F, 1.0F, white);
            }
            if (combo >= 3) {
                Shapes.lightning(poseStack, translucent, rightBottom, rightTop, tick, seed + 3, 1.0F, 1.0F, 1.0F, white);
                Shapes.lightning(poseStack, translucent, rightTop, centerTop, tick, seed + 4, 0.8F, 1.0F, 1.0F, white);
            }
        }
    }

    public static void init() {}
}
