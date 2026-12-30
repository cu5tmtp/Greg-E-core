package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.Map;
import java.util.function.Predicate;

public final class ModelBuffer implements AutoCloseable {

    private final VertexBuffer buffer;

    private ModelBuffer(VertexBuffer buffer) {
        this.buffer = buffer;
    }

    @Nullable
    public static ModelBuffer build(ClientLevel level, Map<BlockPos, BlockState> blocks, Predicate<BlockPos> drawn,
                                    int blockLight, int skyLight) {
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        if (builder.building()) {
            return null;
        }
        Snapshot snapshot = new Snapshot(level, blocks, blockLight, skyLight);
        BlockRenderDispatcher renderer = Minecraft.getInstance().getBlockRenderer();
        RandomSource random = RandomSource.create();
        PoseStack poseStack = new PoseStack();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.NEW_ENTITY);
        blocks.forEach((pos, state) -> {
            if (!drawn.test(pos)) {
                return;
            }
            BakedModel model = renderer.getBlockModel(state);
            ModelData data = model.getModelData(snapshot, pos, state, ModelData.EMPTY);
            random.setSeed(state.getSeed(pos));
            for (RenderType type : model.getRenderTypes(state, random, data)) {
                random.setSeed(state.getSeed(pos));
                poseStack.pushPose();
                poseStack.translate(pos.getX(), pos.getY(), pos.getZ());
                renderer.renderBatched(state, pos, snapshot, poseStack, builder, true, random, data, type);
                poseStack.popPose();
            }
        });
        BufferBuilder.RenderedBuffer rendered = builder.endOrDiscardIfEmpty();
        if (rendered == null) {
            return null;
        }
        VertexBuffer buffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
        buffer.bind();
        buffer.upload(rendered);
        VertexBuffer.unbind();
        return new ModelBuffer(buffer);
    }

    public void draw(PoseStack poseStack, Matrix3f rotation, RenderType type, float[] color, float alpha) {
        Matrix3f inverseView = new Matrix3f(RenderSystem.getInverseViewRotationMatrix());
        type.setupRenderState();
        Minecraft.getInstance().getTextureManager().getTexture(InventoryMenu.BLOCK_ATLAS).setFilter(false, true);
        ShaderInstance shader = RenderSystem.getShader();
        if (shader != null) {
            setupLights(new Matrix4f(new Matrix3f(rotation).invert()));
            RenderSystem.setInverseViewRotationMatrix(new Matrix3f());
            RenderSystem.setShaderColor(color[0], color[1], color[2], alpha);
            buffer.bind();
            buffer.drawWithShader(new Matrix4f(RenderSystem.getModelViewMatrix()).mul(poseStack.last().pose()),
                    RenderSystem.getProjectionMatrix(), shader);
            VertexBuffer.unbind();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.setInverseViewRotationMatrix(inverseView);
            setupLights(new Matrix4f(new Matrix3f(inverseView).invert()));
        }
        type.clearRenderState();
    }

    private static void setupLights(Matrix4f matrix) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null && level.effects().constantAmbientLight()) {
            Lighting.setupNetherLevel(matrix);
        } else {
            Lighting.setupLevel(matrix);
        }
    }

    @Override
    public void close() {
        buffer.close();
    }

    private record Snapshot(ClientLevel level, Map<BlockPos, BlockState> blocks, int blockLight, int skyLight)
            implements BlockAndTintGetter {

        @Override
        public float getShade(@NotNull Direction direction, boolean shade) {
            return 1.0F;
        }

        @Override
        public @NotNull LevelLightEngine getLightEngine() {
            return level.getLightEngine();
        }

        @Override
        public int getBlockTint(@NotNull BlockPos pos, @NotNull ColorResolver resolver) {
            return -1;
        }

        @Override
        public int getBrightness(@NotNull LightLayer layer, @NotNull BlockPos pos) {
            return layer == LightLayer.SKY ? skyLight : blockLight;
        }

        @Override
        public @Nullable BlockEntity getBlockEntity(@NotNull BlockPos pos) {
            return null;
        }

        @Override
        public @NotNull BlockState getBlockState(@NotNull BlockPos pos) {
            return blocks.getOrDefault(pos, Blocks.AIR.defaultBlockState());
        }

        @Override
        public @NotNull FluidState getFluidState(@NotNull BlockPos pos) {
            return getBlockState(pos).getFluidState();
        }

        @Override
        public int getHeight() {
            return level.getHeight();
        }

        @Override
        public int getMinBuildHeight() {
            return level.getMinBuildHeight();
        }
    }
}
