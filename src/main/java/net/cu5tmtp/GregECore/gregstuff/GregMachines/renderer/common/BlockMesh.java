package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class BlockMesh implements VertexConsumer {

    private final List<Vertex> vertices = new ArrayList<>();
    private Vertex current = new Vertex();

    private static class Vertex {
        private float x;
        private float y;
        private float z;
        private int red;
        private int green;
        private int blue;
        private int alpha;
        private float u;
        private float v;
        private int blockLight;
        private int skyLight;
    }

    private BlockMesh() {
    }

    public static BlockMesh capture(Level level, BlockPos origin, Collection<BlockPos> positions) {
        BlockMesh mesh = new BlockMesh();
        BlockRenderDispatcher renderer = Minecraft.getInstance().getBlockRenderer();
        RandomSource random = RandomSource.create();
        PoseStack poseStack = new PoseStack();
        for (BlockPos pos : positions) {
            BlockState state = level.getBlockState(pos);
            if (state.getRenderShape() != RenderShape.MODEL) {
                continue;
            }
            BakedModel model = renderer.getBlockModel(state);
            ModelData data = model.getModelData(level, pos, state, ModelData.EMPTY);
            random.setSeed(state.getSeed(pos));
            for (RenderType type : model.getRenderTypes(state, random, data)) {
                random.setSeed(state.getSeed(pos));
                poseStack.pushPose();
                poseStack.translate(pos.getX() - origin.getX(), pos.getY() - origin.getY(), pos.getZ() - origin.getZ());
                renderer.renderBatched(state, pos, level, poseStack, mesh, false, random, data, type);
                poseStack.popPose();
            }
        }
        return mesh;
    }

    public void draw(PoseStack poseStack, MultiBufferSource buffer) {
        if (vertices.isEmpty()) {
            return;
        }
        VertexConsumer consumer = buffer.getBuffer(RenderType.cutoutMipped());
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        for (Vertex vertex : vertices) {
            consumer.vertex(pose, vertex.x, vertex.y, vertex.z)
                    .color(vertex.red, vertex.green, vertex.blue, vertex.alpha)
                    .uv(vertex.u, vertex.v)
                    .uv2(vertex.blockLight, vertex.skyLight)
                    .normal(normal, 0.0F, 1.0F, 0.0F)
                    .endVertex();
        }
    }

    @Override
    public @NotNull VertexConsumer vertex(double x, double y, double z) {
        current.x = (float) x;
        current.y = (float) y;
        current.z = (float) z;
        return this;
    }

    @Override
    public @NotNull VertexConsumer color(int red, int green, int blue, int alpha) {
        current.red = red;
        current.green = green;
        current.blue = blue;
        current.alpha = alpha;
        return this;
    }

    @Override
    public @NotNull VertexConsumer uv(float u, float v) {
        current.u = u;
        current.v = v;
        return this;
    }

    @Override
    public @NotNull VertexConsumer overlayCoords(int u, int v) {
        return this;
    }

    @Override
    public @NotNull VertexConsumer uv2(int u, int v) {
        current.blockLight = u;
        current.skyLight = v;
        return this;
    }

    @Override
    public @NotNull VertexConsumer normal(float x, float y, float z) {
        return this;
    }

    @Override
    public void endVertex() {
        vertices.add(current);
        current = new Vertex();
    }

    @Override
    public void defaultColor(int red, int green, int blue, int alpha) {
    }

    @Override
    public void unsetDefaultColor() {
    }
}
