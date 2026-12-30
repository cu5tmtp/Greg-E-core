package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.nidavellir.InfinityTrial;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.nidavellir.Nidavellir;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.nidavellir.NidavellirLayout;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Axes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.GregERender;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.ModelBuffer;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.smooth;

@Mod.EventBusSubscriber(modid = GregECore.MOD_ID, value = Dist.CLIENT)
public final class NidavellirAnimation {

    static final int IGNITION_TICKS = 45;
    static final int BEAM_TICKS = InfinityTrial.LEAD_TICKS - 20;
    static final int OLD = 100000;
    static final float IDLE_RADIUS = 4.6F;

    private static final int COVER_TICKS = 5;
    private static final int FORGET_TICKS = 100;
    private static final int RESTORE_TICKS = 40;
    private static final int SPIN_UP_TICKS = 80;
    private static final int FORGED_FADE_TICKS = 200;
    private static final int RING_BLOCK_LIGHT = 10;
    private static final int LIGHT_INTERVAL = 100;
    private static final int[][] LIGHT_POINTS = {{0, 8, 0}, {20, 4, 0}, {-20, 4, 0}, {0, 4, 20}, {0, 4, -20}};
    private static final float COLLAPSED_RADIUS = 3.2F;
    private static final float IGNITED_RADIUS = 7.2F;
    private static final float ALIGN_STIFFNESS = 0.07F;
    private static final float LOCKED_STIFFNESS = 0.25F;
    private static final float RELEASE_STIFFNESS = 0.05F;
    private static final float[] IDLE_SPEEDS = {0.45F, 0.7F, 1.0F};
    private static final float[] TRIAL_SPEEDS = {1.2F, -1.7F, 2.4F};
    private static final BlockState COVER = Blocks.BARRIER.defaultBlockState();

    private static final Map<Nidavellir, NidavellirAnimation> ANIMATIONS = new IdentityHashMap<>();
    private static final Map<Look, Meshes> MESHES = new HashMap<>();
    private static TextureAtlasSprite atlasMarker;

    private final Nidavellir machine;
    private final ClientLevel level;
    private final Ring[] rings = {new Ring(), new Ring(), new Ring()};
    private final Map<BlockPos, BlockState> hidden = new HashMap<>();
    private final Map<BlockPos, BlockState> restored = new HashMap<>();
    private Axes axes;
    private Look look;
    private List<Spot> spots = List.of();
    private int restoredTicks;
    private int coverAge;
    private float idleTime;
    private int age;
    private int unseenTicks;
    private int trialTicks;
    private boolean running;
    private boolean ignited;
    private int ignitionAge = OLD;
    private int forgedAge = OLD;
    private long forgedAt;
    private float power;
    private float lastPower;
    private float radius = IDLE_RADIUS;
    private float lastRadius = IDLE_RADIUS;
    private float beam;
    private float lastBeam;
    private int victim = Nidavellir.NO_PLAYER;
    @Nullable
    private Vec3 victimPosition;

    private record Spot(BlockPos pos, Block block) {
    }

    private record Look(Axes axes, int skyLight) {
    }

    record Meshes(ModelBuffer[] solid, ModelBuffer[] glowing) {

        private boolean isComplete() {
            for (int ring = 0; ring < NidavellirLayout.RINGS; ring++) {
                if (solid[ring] == null || glowing[ring] == null) {
                    return false;
                }
            }
            return true;
        }

        private void close() {
            for (int ring = 0; ring < NidavellirLayout.RINGS; ring++) {
                closeBuffer(solid[ring]);
                closeBuffer(glowing[ring]);
            }
        }

        private static void closeBuffer(@Nullable ModelBuffer buffer) {
            if (buffer != null) {
                buffer.close();
            }
        }
    }

    private static class Ring {
        private final Quaternionf rotation = new Quaternionf();
        private final Quaternionf last = new Quaternionf();
        private final Vector3f spin = new Vector3f();
        private float phase;

        private void reset() {
            rotation.identity();
            last.identity();
            spin.zero();
        }

        private void follow(Quaternionf target, Quaternionf next, float stiffness) {
            Vector3f targetSpin = turn(target, next);
            spin.add(turn(rotation, target).mul(stiffness * stiffness))
                    .add(targetSpin.sub(spin).mul(2.0F * stiffness));
            last.set(rotation);
            float angle = spin.length();
            if (angle > 1.0E-6F) {
                rotation.premul(new Quaternionf().rotationAxis(angle, spin.x / angle, spin.y / angle, spin.z / angle)).normalize();
            }
        }

        private static Vector3f turn(Quaternionf from, Quaternionf to) {
            Quaternionf step = new Quaternionf(to).mul(new Quaternionf(from).conjugate());
            if (step.w < 0.0F) {
                step.set(-step.x, -step.y, -step.z, -step.w);
            }
            Vector3f axis = new Vector3f(step.x, step.y, step.z);
            float length = axis.length();
            return length < 1.0E-6F ? axis.zero() : axis.mul(2.0F * (float) Math.atan2(length, step.w) / length);
        }
    }

    private NidavellirAnimation(Nidavellir machine, ClientLevel level) {
        this.machine = machine;
        this.level = level;
        forgedAt = machine.getForgedAt();
    }

    @Nullable
    static NidavellirAnimation of(Nidavellir machine) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || machine.getLevel() != level) {
            return null;
        }
        NidavellirAnimation animation = ANIMATIONS.computeIfAbsent(machine, key -> new NidavellirAnimation(key, level));
        animation.unseenTicks = 0;
        return animation;
    }

    @Nullable
    Meshes meshes() {
        return hidden.isEmpty() ? null : MESHES.get(look);
    }

    Quaternionf rotation(int ring, float partialTick) {
        return new Quaternionf(rings[ring].last).slerp(rings[ring].rotation, partialTick);
    }

    float time(float partialTick) {
        return age + partialTick;
    }

    float power(float partialTick) {
        return Mth.lerp(partialTick, lastPower, power);
    }

    float radius(float partialTick) {
        return Mth.lerp(partialTick, lastRadius, radius);
    }

    float beam(float partialTick) {
        return Mth.lerp(partialTick, lastBeam, beam);
    }

    float beamReach(float partialTick) {
        float ticks = running ? trialTicks + partialTick : trialTicks;
        return smooth((ticks - BEAM_TICKS) / (InfinityTrial.LEAD_TICKS - BEAM_TICKS));
    }

    float ignitionAge(float partialTick) {
        return ignitionAge + partialTick;
    }

    float forgedAge(float partialTick) {
        return forgedAge + partialTick;
    }

    @Nullable
    Vec3 victimPosition(float partialTick) {
        Entity entity = victim == Nidavellir.NO_PLAYER ? null : level.getEntity(victim);
        if (entity != null && running) {
            victimPosition = entity.getPosition(partialTick).add(0.0D, entity.getBbHeight() * 0.6D, 0.0D);
        }
        return victimPosition;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || ANIMATIONS.isEmpty() && MESHES.isEmpty()) {
            return;
        }
        checkAtlas();
        if (minecraft.isPaused()) {
            return;
        }
        ANIMATIONS.values().removeIf(animation -> animation.level != minecraft.level || !animation.tick());
        if (ANIMATIONS.isEmpty()) {
            closeMeshes();
        }
    }

    private static void checkAtlas() {
        TextureAtlasSprite marker = NidavellirRender.atlasMarker();
        if (marker != atlasMarker) {
            atlasMarker = marker;
            closeMeshes();
        }
    }

    private static void closeMeshes() {
        MESHES.values().forEach(Meshes::close);
        MESHES.clear();
    }

    private boolean tick() {
        boolean present = machine.isFormed() && MetaMachine.getMachine(level, machine.getPos()) == machine;
        if (present && !isTooFar() && prepareMeshes()) {
            hide();
        } else {
            uncover();
        }
        checkRestored();
        if (!present) {
            return !restored.isEmpty();
        }
        age++;
        tickStar();
        tickRings();
        unseenTicks++;
        return !hidden.isEmpty() || !restored.isEmpty() || unseenTicks < FORGET_TICKS;
    }

    private boolean isTooFar() {
        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        return !Vec3.atCenterOf(machine.getPos()).closerThan(camera, GregERender.VIEW_DISTANCE);
    }

    private static BlockPos offset(Axes axes, int x, int y, int z) {
        Vector3f offset = axes.direction(x, y, z);
        return new BlockPos(Math.round(offset.x), Math.round(offset.y), Math.round(offset.z));
    }

    private boolean prepareMeshes() {
        Axes current = Axes.of(machine);
        if (!current.equals(axes)) {
            uncover();
            axes = current;
            spots = new ArrayList<>();
            for (NidavellirLayout.RingBlock block : NidavellirLayout.ringBlocks()) {
                Vec3i offset = offset(axes, block.x(), block.y(), block.z() + NidavellirLayout.CENTER_DISTANCE);
                spots.add(new Spot(machine.getPos().offset(offset), NidavellirLayout.ringBlock(block.symbol())));
            }
        }
        if (hidden.isEmpty() || coverAge % LIGHT_INTERVAL == 0) {
            look = new Look(axes, findSkyLight());
        }
        if (!MESHES.containsKey(look)) {
            Meshes meshes = buildMeshes();
            if (!meshes.isComplete()) {
                meshes.close();
                return false;
            }
            MESHES.put(look, meshes);
        }
        return true;
    }

    private int findSkyLight() {
        int light = level.getBrightness(LightLayer.SKY, machine.getPos().above());
        for (int[] point : LIGHT_POINTS) {
            light = Math.max(light, level.getBrightness(LightLayer.SKY, machine.getPos()
                    .offset(offset(axes, point[0], point[1], NidavellirLayout.CENTER_DISTANCE + point[2]))));
        }
        return light;
    }

    private Meshes buildMeshes() {
        ModelBuffer[] solid = new ModelBuffer[NidavellirLayout.RINGS];
        ModelBuffer[] glowing = new ModelBuffer[NidavellirLayout.RINGS];
        for (int ring = 0; ring < NidavellirLayout.RINGS; ring++) {
            Map<BlockPos, BlockState> blocks = new HashMap<>();
            Set<BlockPos> lights = new HashSet<>();
            for (NidavellirLayout.RingBlock block : NidavellirLayout.ringBlocks()) {
                if (block.ring() == ring) {
                    BlockPos pos = offset(axes, block.x(), block.y(), block.z());
                    blocks.put(pos, NidavellirLayout.ringBlock(block.symbol()).defaultBlockState());
                    if (block.glows()) {
                        lights.add(pos);
                    }
                }
            }
            solid[ring] = ModelBuffer.build(level, blocks, pos -> true, RING_BLOCK_LIGHT, look.skyLight());
            glowing[ring] = ModelBuffer.build(level, blocks, lights::contains, RING_BLOCK_LIGHT, look.skyLight());
        }
        return new Meshes(solid, glowing);
    }

    private void hide() {
        if (hidden.isEmpty()) {
            coverAge = 0;
            idleTime = 0.0F;
            for (Ring ring : rings) {
                ring.reset();
            }
        }
        boolean changed = false;
        for (Spot spot : spots) {
            BlockState state = level.getBlockState(spot.pos());
            if (state.is(spot.block())) {
                changed = true;
                hidden.put(spot.pos(), state);
                level.setBlock(spot.pos(), COVER, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
        if (changed) {
            ANIMATIONS.values().forEach(animation -> animation.restored.keySet().removeAll(hidden.keySet()));
        }
        coverAge++;
    }

    private void uncover() {
        if (hidden.isEmpty()) {
            return;
        }
        restore(hidden);
        restored.putAll(hidden);
        restoredTicks = RESTORE_TICKS;
        hidden.clear();
    }

    private void restore(Map<BlockPos, BlockState> blocks) {
        blocks.forEach((pos, state) -> {
            if (level.getBlockState(pos).is(Blocks.BARRIER)) {
                level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        });
    }

    private void checkRestored() {
        if (restored.isEmpty()) {
            return;
        }
        restore(restored);
        if (--restoredTicks <= 0) {
            restored.clear();
        }
    }

    private void tickStar() {
        InfinityTrial.Stage stage = machine.getTrialStage();
        boolean nowRunning = stage == InfinityTrial.Stage.RUNNING;
        if (nowRunning && !running) {
            trialTicks = 0;
            ignited = false;
            victim = machine.getTrialPlayer();
            victimPosition = null;
            for (Ring ring : rings) {
                ring.phase = 2.0F * (float) Math.atan2(ring.rotation.z, ring.rotation.w);
            }
        }
        running = nowRunning;
        ignitionAge = Math.min(OLD, ignitionAge + 1);
        forgedAge = Math.min(OLD, forgedAge + 1);
        if (machine.getForgedAt() != forgedAt) {
            forgedAt = machine.getForgedAt();
            forgedAge = 0;
        }
        if (running) {
            trialTicks++;
            if (trialTicks >= IGNITION_TICKS && !ignited) {
                ignited = true;
                ignitionAge = 0;
            }
        }
        lastPower = power;
        lastRadius = radius;
        lastBeam = beam;
        if (running) {
            power += ((ignited ? 1.0F : 0.0F) - power) * (ignited ? 0.12F : 0.06F);
            radius += ((ignited ? IGNITED_RADIUS : COLLAPSED_RADIUS) - radius) * (ignited ? 0.2F : 0.07F);
            beam = trialTicks >= BEAM_TICKS ? Math.min(1.0F, beam + 0.2F) : 0.0F;
        } else {
            power += ((stage == InfinityTrial.Stage.ARMED ? 0.12F : 0.0F) - power) * (forgedAge < FORGED_FADE_TICKS ? 0.04F : 0.07F);
            radius += (IDLE_RADIUS - radius) * 0.05F;
            beam = Math.max(0.0F, beam - 0.12F);
        }
    }

    private void tickRings() {
        if (hidden.isEmpty() || coverAge <= COVER_TICKS) {
            return;
        }
        float step = smooth((float) (coverAge - COVER_TICKS) / SPIN_UP_TICKS);
        float lock = smooth((float) trialTicks / SPIN_UP_TICKS);
        for (int i = 0; i < rings.length; i++) {
            if (running) {
                float next = rings[i].phase + TRIAL_SPEEDS[i] * Mth.DEG_TO_RAD * lock;
                rings[i].follow(new Quaternionf().rotationZ(rings[i].phase), new Quaternionf().rotationZ(next),
                        Mth.lerp(lock, ALIGN_STIFFNESS, LOCKED_STIFFNESS));
                rings[i].phase = next % Mth.TWO_PI;
            } else {
                rings[i].follow(gyroscope(i, idleTime), gyroscope(i, idleTime + step), RELEASE_STIFFNESS);
            }
        }
        idleTime += step;
    }

    private static Quaternionf gyroscope(int ring, float time) {
        Quaternionf rotation = new Quaternionf().rotationX(angle(0, time));
        if (ring > 0) {
            rotation.rotateZ(angle(1, time));
        }
        if (ring > 1) {
            rotation.rotateX(angle(2, time));
        }
        return rotation;
    }

    private static float angle(int ring, float time) {
        return IDLE_SPEEDS[ring] * time % 360.0F * Mth.DEG_TO_RAD;
    }
}
