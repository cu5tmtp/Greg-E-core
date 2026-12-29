package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.Codec;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.endgame.SpaceElevator;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Axes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.FadingVertexConsumer;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.GregERender;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Shapes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.SmoothProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.RenderTypeHelper;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public class SpaceElevatorRender extends GregERender<SpaceElevator, SpaceElevatorRender> {

    public static final Codec<SpaceElevatorRender> CODEC = Codec.unit(new SpaceElevatorRender());
    public static final DynamicRenderType<SpaceElevator, SpaceElevatorRender> TYPE = new DynamicRenderType<>(SpaceElevatorRender.CODEC);

    private static final SmoothProgress HEIGHT = new SmoothProgress(0.03F);

    private record CabinBlock(BlockState state, float x, float y, float z, List<Direction> visible) {}

    private static List<CabinBlock> cabin;

    private static final String[][] CABIN_LAYOUT = {
            {
                    "     ",
                    "     ",
                    "  C  ",
                    "     ",
                    "     "
            },
            {
                    "     ",
                    "     ",
                    "  C  ",
                    "     ",
                    "     "
            },
            {
                    "     ",
                    "  A  ",
                    " AAA ",
                    "  A  ",
                    "     ",
            },
            {
                    "     ",
                    "  A  ",
                    " AAA ",
                    "  A  ",
                    "     ",
            },
            {
                    "     ",
                    " AAA ",
                    " AAA ",
                    " AAA ",
                    "     ",
            },
            {
                    " AAA ",
                    "A   A",
                    "A   A",
                    "A   A",
                    " AAA ",
            },
            {
                    " ABA ",
                    "A   A",
                    "B   B",
                    "A   A",
                    " ABA ",
            },
            {
                    " ABA ",
                    "A   A",
                    "B   B",
                    "A   A",
                    " ABA ",
            },
            {
                    " AAA ",
                    "AAAAA",
                    "AAAAA",
                    "AAAAA",
                    " AAA ",
            },
            {
                    "     ",
                    " AAA ",
                    " AAA ",
                    " AAA ",
                    "     ",
            },
            {
                    "     ",
                    "  A  ",
                    " AAA ",
                    "  A  ",
                    "     ",
            },
            {
                    "     ",
                    "  A  ",
                    " AAA ",
                    "  A  ",
                    "     ",
            },
            {
                    "     ",
                    "     ",
                    "  C  ",
                    "     ",
                    "     "
            },
            {
                    "     ",
                    "     ",
                    "  C  ",
                    "     ",
                    "     "
            }
    };

    private static BlockState getModBlockState(String registryName, BlockState fallback) {
        try {
            ResourceLocation location = ResourceLocation.parse(registryName);
            Block block = ForgeRegistries.BLOCKS.getValue(location);
            if (block != null && block != Blocks.AIR) {
                return block.defaultBlockState();
            }
        } catch (Exception ignored) {
        }
        return fallback;
    }

    public SpaceElevatorRender() {
        super(0.0D);
    }

    @Override
    public DynamicRenderType<SpaceElevator, SpaceElevatorRender> getType() {
        return TYPE;
    }

    @Override
    public void render(SpaceElevator machine, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {

        Vector3f center = Axes.of(machine).at(0.0F, 1.0F, 15.0F);
        renderElevatorCableAndCrate(machine, partialTick, poseStack, buffer, center.x, center.y, center.z, packedLight, packedOverlay);
    }

    @OnlyIn(Dist.CLIENT)
    private void renderElevatorCableAndCrate(SpaceElevator machine, float partialTick, PoseStack stack,
                                             MultiBufferSource bufferSource, float x, float y, float z,
                                             int packedLight, int packedOverlay) {

        stack.pushPose();
        stack.translate(x, y, z);

        float cableRadius = 0.1F;
        VertexConsumer cableBuffer = bufferSource.getBuffer(RenderType.translucent());

        TextureAtlasSprite iron = sprite(IRON_BLOCK);

        RecipeLogic recipeLogic = machine.getRecipeLogic();
        boolean running = SmoothProgress.isRunning(recipeLogic);
        float phase = recipeLogic.getMaxProgress() > 0 ? SmoothProgress.target(recipeLogic, partialTick) : 0.0F;
        float target = Mth.sin(phase * Mth.PI);
        float visualProgress;
        if (running || SmoothProgress.isIdle(recipeLogic)) {
            boolean descending = phase < 0.5F && HEIGHT.get(machine.getPos()) - target > 0.2F;
            visualProgress = HEIGHT.update(machine.getPos(), running && !descending, target);
        } else {
            visualProgress = HEIGHT.hold(machine.getPos(), target);
        }

        float crateY = 3.5F + (visualProgress * 145.0F);

        int lightAtHeight = packedLight;
        if (machine.getLevel() != null) {
            BlockPos cabinPos = machine.getPos().above(Mth.clamp((int) crateY, 0, 255));
            lightAtHeight = LevelRenderer.getLightColor(machine.getLevel(), cabinPos);

            int blockLight = (lightAtHeight & 0xF0) >> 4;
            int skyLight = (lightAtHeight >> 16) & 0xF0;
            if (blockLight < 11) blockLight = 11;
            if (skyLight < 11) skyLight = 11;
            lightAtHeight = (skyLight << 16) | (blockLight << 4);
        }

        Shapes.box(stack, cableBuffer,
                -cableRadius, 0.0F, -cableRadius,
                cableRadius, 120.0F, cableRadius,
                0.8F, 0.8F, 0.8F, 1.0F, 1.0F, iron, lightAtHeight);

        int segments = 15;
        float fadeStart = 120.0F;
        float fadeEnd = 150.0F;
        float segmentHeight = (fadeEnd - fadeStart) / segments;

        for (int i = 0; i < segments; i++) {
            float yStart = fadeStart + (i * segmentHeight);
            float yEnd = yStart + segmentHeight;

            float progressStart = (yStart - fadeStart) / (fadeEnd - fadeStart);
            float progressEnd = (yEnd - fadeStart) / (fadeEnd - fadeStart);

            float alphaStart = Mth.cos(progressStart * (float) Math.PI / 2.0F);
            float alphaEnd = Mth.cos(progressEnd * (float) Math.PI / 2.0F);

            Shapes.box(stack, cableBuffer,
                    -cableRadius, yStart, -cableRadius,
                    cableRadius, yEnd, cableRadius,
                    0.8F, 0.8F, 0.8F, alphaStart, alphaEnd, iron, lightAtHeight);
        }

        float crateAlpha = 1.0F;
        if (crateY > 120.0F) {
            crateAlpha = Mth.clamp((140.0F - crateY) / 30.0F, 0.0F, 1.0F);
        }

        if(crateY > 142){
            stack.popPose();
            return;
        }

        stack.pushPose();
        stack.translate(0.0F, crateY, 0.0F);

        MultiBufferSource alphaBufferSource = FadingVertexConsumer.wrap(bufferSource, crateAlpha);

        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        if (cabin == null) {
            cabin = buildCabin();
        }

        for (CabinBlock block : cabin) {
            stack.pushPose();
            stack.translate(block.x, block.y, block.z);
            if (crateY < 120) {
                renderVisibleFaces(dispatcher, block, stack.last(), alphaBufferSource, lightAtHeight, packedOverlay);
            } else {
                dispatcher.renderSingleBlock(block.state, stack, alphaBufferSource, lightAtHeight, packedOverlay,
                        ModelData.EMPTY, RenderType.translucent());
            }
            stack.popPose();
        }

        stack.popPose();
        stack.popPose();
    }

    private static List<CabinBlock> buildCabin() {
        BlockState casing = getModBlockState("gtceu:atomic_casing", Blocks.SMOOTH_STONE.defaultBlockState());
        BlockState gearbox = getModBlockState("gtceu:tungstensteel_gearbox", Blocks.SMOOTH_STONE.defaultBlockState());
        BlockState glass = Blocks.GLASS.defaultBlockState();

        List<CabinBlock> blocks = new ArrayList<>();
        for (int y = 0; y < CABIN_LAYOUT.length; y++) {
            for (int z = 0; z < 5; z++) {
                for (int x = 0; x < 5; x++) {
                    BlockState state = switch (CABIN_LAYOUT[y][z].charAt(x)) {
                        case 'A' -> casing;
                        case 'B' -> glass;
                        case 'C' -> gearbox;
                        default -> null;
                    };
                    if (state == null) {
                        continue;
                    }
                    List<Direction> visible = new ArrayList<>();
                    for (Direction side : Direction.values()) {
                        if (!isOpaque(x + side.getStepX(), y + side.getStepY(), z + side.getStepZ())) {
                            visible.add(side);
                        }
                    }
                    blocks.add(new CabinBlock(state, x - 2.5F, y - 1.0F, z - 2.5F, visible));
                }
            }
        }
        return blocks;
    }

    private static boolean isOpaque(int x, int y, int z) {
        if (y < 0 || y >= CABIN_LAYOUT.length || z < 0 || z >= 5 || x < 0 || x >= 5) {
            return false;
        }
        char block = CABIN_LAYOUT[y][z].charAt(x);
        return block == 'A' || block == 'C';
    }

    @OnlyIn(Dist.CLIENT)
    private static void renderVisibleFaces(BlockRenderDispatcher dispatcher, CabinBlock block, PoseStack.Pose pose,
                                           MultiBufferSource buffers, int light, int overlay) {
        BakedModel model = dispatcher.getBlockModel(block.state);
        RandomSource random = RandomSource.create(42L);
        for (RenderType type : model.getRenderTypes(block.state, random, ModelData.EMPTY)) {
            VertexConsumer buffer = buffers.getBuffer(RenderTypeHelper.getEntityRenderType(type, false));
            for (Direction side : block.visible) {
                random.setSeed(42L);
                renderQuads(model.getQuads(block.state, side, random, ModelData.EMPTY, type), pose, buffer, light, overlay);
            }
            random.setSeed(42L);
            renderQuads(model.getQuads(block.state, null, random, ModelData.EMPTY, type), pose, buffer, light, overlay);
        }
    }

    @OnlyIn(Dist.CLIENT)
    private static void renderQuads(List<BakedQuad> quads, PoseStack.Pose pose, VertexConsumer buffer, int light, int overlay) {
        for (BakedQuad quad : quads) {
            buffer.putBulkData(pose, quad, 1.0F, 1.0F, 1.0F, light, overlay);
        }
    }

    @Override
    public AABB getRenderBoundingBox(SpaceElevator machine) {
        return new AABB(machine.getPos()).expandTowards(0.0D, 160.0D, 0.0D).inflate(18.0D, 0.0D, 18.0D);
    }

    public static void init(){}
}
