package net.cu5tmtp.GregECore.client.collider;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.cu5tmtp.GregECore.block.collider.ColliderPipeBlock;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.collider.ColliderLauncher;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.collider.TrackBuilder;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.ModelBuffer;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderLinks;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.builder.TrackPlan;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.builder.TrackSurvey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Mod.EventBusSubscriber(modid = GregECore.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class TrackPreview {

    private static final int SURVEY_INTERVAL = 5;
    private static final int FULL_LIGHT = 15;
    private static final int COMET_SPACING = 26;
    private static final int COMET_PARTS = 9;
    private static final float COMET_SPEED = 0.7F;
    private static final float COMET_STEP = 0.32F;
    private static final float[] GHOST_COLOR = {0.7F, 0.95F, 1.0F};

    @Nullable
    private static BlockPos shown;
    @Nullable
    private static ClientLevel level;
    @Nullable
    private static TrackPlan plan;
    @Nullable
    private static TrackSurvey survey;
    @Nullable
    private static ModelBuffer ghost;
    @Nullable
    private static BakedModel atlasMarker;
    private static BlockPos origin = BlockPos.ZERO;
    private static int ticks;

    public static boolean isShown(BlockPos pos) {
        return pos.equals(shown);
    }

    public static void toggle(BlockPos pos) {
        boolean show = !isShown(pos);
        clear();
        if (show) {
            shown = pos.immutable();
            level = Minecraft.getInstance().level;
            update();
        }
    }

    private static void clear() {
        shown = null;
        level = null;
        plan = null;
        survey = null;
        closeGhost();
    }

    private static void closeGhost() {
        if (ghost != null) {
            ghost.close();
            ghost = null;
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || shown == null) {
            return;
        }
        if (level != Minecraft.getInstance().level) {
            clear();
        } else if (++ticks % SURVEY_INTERVAL == 0) {
            update();
        }
    }

    private static void update() {
        if (level == null || shown == null || !level.isLoaded(shown)) {
            return;
        }
        if (!(MetaMachine.getMachine(level, shown) instanceof ColliderLauncher machine)) {
            clear();
            return;
        }
        BakedModel marker = Minecraft.getInstance().getModelManager().getMissingModel();
        TrackPlan currentPlan = machine.getPlan();
        TrackSurvey current = TrackSurvey.of(level, currentPlan);
        if (currentPlan != plan || survey == null || marker != atlasMarker || !current.missing().equals(survey.missing())) {
            origin = machine.getTunnel();
            closeGhost();
            ghost = createGhost(level, currentPlan, current.missing());
        }
        atlasMarker = marker;
        plan = currentPlan;
        survey = current;
    }

    @Nullable
    private static ModelBuffer createGhost(ClientLevel level, TrackPlan plan, Set<BlockPos> missing) {
        if (missing.isEmpty()) {
            return null;
        }
        Map<BlockPos, BlockState> blocks = new HashMap<>();
        plan.getPipes().forEach((pos, type) -> {
            ColliderPipeBlock block = (ColliderPipeBlock) Block.byItem(TrackBuilder.getItem(type));
            blocks.put(pos.subtract(origin), block.getLinked(ColliderLinks.scan(plan.getPipes()::get, pos, type)));
        });
        return ModelBuffer.build(level, blocks, pos -> missing.contains(pos.offset(origin)), FULL_LIGHT, FULL_LIGHT);
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || plan == null || survey == null ||
                level == null || level != Minecraft.getInstance().level) {
            return;
        }
        float time = ticks + event.getPartialTick();
        Vec3 camera = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(origin.getX() - camera.x, origin.getY() - camera.y, origin.getZ() - camera.z);
        if (ghost != null) {
            ghost.draw(poseStack, new Matrix3f(), RenderType.entityTranslucentEmissive(InventoryMenu.BLOCK_ATLAS),
                    GHOST_COLOR, 0.6F + 0.1F * Mth.sin(time * 0.15F));
        }
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        Matrix4f pose = poseStack.last().pose();
        VertexConsumer glow = buffers.getBuffer(RenderType.lightning());
        for (List<BlockPos> line : plan.getLines()) {
            renderComets(glow, pose, line, time);
        }
        buffers.endBatch(RenderType.lightning());
        renderMarks(buffers, pose, survey, 0.4F + 0.15F * Mth.sin(time * 0.3F));
        poseStack.popPose();
    }

    private static void renderMarks(MultiBufferSource.BufferSource buffers, Matrix4f pose, TrackSurvey survey, float alpha) {
        VertexConsumer marks = buffers.getBuffer(ColliderRenderTypes.OBSTACLE);
        for (BlockPos pos : survey.different()) {
            GlowShapes.box(marks, pose, center(pos), 0.5F, 1.0F, 0.8F, 0.1F, alpha * 0.7F);
        }
        for (BlockPos pos : survey.blocked()) {
            GlowShapes.box(marks, pose, center(pos), 0.51F, 1.0F, 0.1F, 0.05F, alpha);
        }
        if (survey.conflict() != null) {
            GlowShapes.box(marks, pose, center(survey.conflict()), 0.52F, 1.0F, 0.1F, 0.05F, alpha);
        }
        buffers.endBatch(ColliderRenderTypes.OBSTACLE);
    }

    private static void renderComets(VertexConsumer buffer, Matrix4f pose, List<BlockPos> line, float time) {
        int count = Math.max(1, line.size() / COMET_SPACING);
        for (int comet = 0; comet < count; comet++) {
            float head = time * COMET_SPEED + comet * (float) line.size() / count;
            for (int part = 0; part < COMET_PARTS; part++) {
                float strength = 1.0F - (float) part / COMET_PARTS;
                Vector3f center = pointAt(line, head - part * COMET_STEP);
                GlowShapes.box(buffer, pose, center, 0.05F + 0.13F * strength, 0.45F, 0.85F, 1.0F, 0.75F * strength * strength);
            }
        }
    }

    private static Vector3f pointAt(List<BlockPos> line, float distance) {
        int index = Mth.floor(distance);
        Vector3f from = center(line.get(Math.floorMod(index, line.size())));
        Vector3f to = center(line.get(Math.floorMod(index + 1, line.size())));
        return from.distanceSquared(to) > 4.0F ? from : from.lerp(to, distance - index);
    }

    private static Vector3f center(BlockPos pos) {
        return new Vector3f(pos.getX() - origin.getX() + 0.5F, pos.getY() - origin.getY() + 0.5F, pos.getZ() - origin.getZ() + 0.5F);
    }
}
