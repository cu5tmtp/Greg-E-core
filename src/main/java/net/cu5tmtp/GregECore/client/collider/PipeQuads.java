package net.cu5tmtp.GregECore.client.collider;

import it.unimi.dsi.fastutil.floats.FloatArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.IQuadTransformer;
import net.minecraftforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

record PipeQuads(float[] surface, float[] lights) {

    private static final float LIFT = 0.004F;
    private static final String LIGHT_SPRITE = "/glow_";

    private static final Map<BlockState, PipeQuads> CACHE = new HashMap<>();
    @Nullable
    private static BakedModel cachedFor;

    static PipeQuads of(BlockState state) {
        BakedModel marker = Minecraft.getInstance().getModelManager().getMissingModel();
        if (marker != cachedFor) {
            CACHE.clear();
            cachedFor = marker;
        }
        return CACHE.computeIfAbsent(state, PipeQuads::create);
    }

    private static PipeQuads create(BlockState state) {
        BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
        RandomSource random = RandomSource.create(0);
        List<BakedQuad> quads = new ArrayList<>(model.getQuads(state, null, random, ModelData.EMPTY, null));
        for (Direction side : Direction.values()) {
            quads.addAll(model.getQuads(state, side, random, ModelData.EMPTY, null));
        }
        FloatArrayList surface = new FloatArrayList();
        FloatArrayList lights = new FloatArrayList();
        for (BakedQuad quad : quads) {
            addCorners(surface, quad);
            if (quad.getSprite().contents().name().getPath().contains(LIGHT_SPRITE)) {
                addCorners(lights, quad);
            }
        }
        return new PipeQuads(surface.toFloatArray(), lights.toFloatArray());
    }

    private static void addCorners(FloatArrayList corners, BakedQuad quad) {
        Vector3f[] points = new Vector3f[4];
        for (int i = 0; i < 4; i++) {
            int offset = i * IQuadTransformer.STRIDE + IQuadTransformer.POSITION;
            points[i] = new Vector3f(read(quad, offset), read(quad, offset + 1), read(quad, offset + 2)).sub(0.5F, 0.5F, 0.5F);
        }
        Vector3f lift = new Vector3f(points[2]).sub(points[0]).cross(new Vector3f(points[3]).sub(points[1]));
        if (lift.lengthSquared() > 0) {
            lift.normalize(LIFT);
        }
        for (Vector3f point : points) {
            point.add(lift);
            corners.add(point.x);
            corners.add(point.y);
            corners.add(point.z);
        }
    }

    private static float read(BakedQuad quad, int index) {
        return Float.intBitsToFloat(quad.getVertices()[index]);
    }
}
