package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.crucible.DreamersCrucible;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.Axes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.BlockMesh;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.GregERender;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.mix;
import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.rgb;
import static net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath.smooth;

@Mod.EventBusSubscriber(modid = GregECore.MOD_ID, value = Dist.CLIENT)
public final class CrucibleAnimation {

    static final float FULL_HEIGHT = 5.6F;
    static final float LOWER_HEIGHT = 2.0F;
    static final int LOSS_TICKS = 50;

    private static final float LOWER_VOLUME = 9.0F * LOWER_HEIGHT;
    private static final float UPPER_AREA = 21.0F;
    private static final float FULL_VOLUME = LOWER_VOLUME + UPPER_AREA * (FULL_HEIGHT - LOWER_HEIGHT);
    private static final int COVER_TICKS = 4;
    private static final int LINGER_TICKS = 8;
    private static final float TILT_STEP = 1.0F / 11.0F;
    private static final float RETURN_STEP = 1.0F / 16.0F;
    private static final int LOSS_HOLD = 14;
    private static final int FORGET_TICKS = 100;
    private static final int LONGEST_FALL = 30;
    private static final int RESTORE_TICKS = 40;
    private static final int OLD = 100000;
    private static final float[] BURNT = rgb(0x15101A);
    private static final BlockState COVER = Blocks.BARRIER.defaultBlockState();

    private static final Map<DreamersCrucible, CrucibleAnimation> ANIMATIONS = new IdentityHashMap<>();

    private final DreamersCrucible machine;
    private final ClientLevel level;
    final Ladle[] ladles = {new Ladle(), new Ladle()};
    private float height;
    private float lastHeight;
    private float[] color;
    private final Clock flowClock;
    private final Clock castClock;
    private final Clock lossClock;
    private TextureAtlasSprite atlasMarker;
    private boolean burnt;
    private int unseenTicks;

    static class Ladle {
        @Nullable
        private BlockMesh mesh;
        private final Map<BlockPos, BlockState> hidden = new HashMap<>();
        private int covered;
        private final Map<BlockPos, BlockState> restored = new HashMap<>();
        private int restoredTicks;
        private int linger;
        private float tilt;
        private float lastTilt;
        private final List<Stream> streams = new ArrayList<>();
        private int color;

        @Nullable
        BlockMesh mesh() {
            return mesh;
        }

        int color() {
            return color;
        }

        float tilt(float partialTick) {
            return smooth(Mth.lerp(partialTick, lastTilt, tilt));
        }

        List<Stream> streams() {
            return streams;
        }
    }

    static class Stream {
        private int head;
        private int tail;

        float head(float partialTick) {
            return head == 0 ? 0.0F : head - 1 + partialTick;
        }

        float tail(float partialTick) {
            return tail == 0 ? 0.0F : tail - 1 + partialTick;
        }
    }

    private static class Clock {
        private long seen;
        private int age;

        private Clock(long since, long now) {
            seen = since;
            age = (int) Mth.clamp(now - since, 0L, OLD);
        }

        private void tick(long since) {
            if (since != seen) {
                seen = since;
                age = 0;
            } else if (age < OLD) {
                age++;
            }
        }
    }

    private CrucibleAnimation(DreamersCrucible machine, ClientLevel level) {
        this.machine = machine;
        this.level = level;
        height = targetHeight();
        lastHeight = height;
        color = rgb(machine.getMeltColor());
        long now = level.getGameTime();
        flowClock = new Clock(machine.getFlowedAt(), now);
        castClock = new Clock(machine.getCastAt(), now);
        lossClock = new Clock(machine.getLostAt(), now);
        atlasMarker = DreamersCrucibleRender.moltenSprite();
    }

    @Nullable
    static CrucibleAnimation of(DreamersCrucible machine) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || machine.getLevel() != level) {
            return null;
        }
        CrucibleAnimation animation = ANIMATIONS.computeIfAbsent(machine, key -> new CrucibleAnimation(key, level));
        animation.unseenTicks = 0;
        return animation;
    }

    float height(float partialTick) {
        return Mth.lerp(partialTick, lastHeight, height);
    }

    float castAge(float partialTick) {
        return castClock.age + partialTick;
    }

    float[] color() {
        return color;
    }

    static List<BlockPos> ladleBlocks(DreamersCrucible machine, int ladle) {
        Axes axes = Axes.of(machine);
        List<BlockPos> positions = new ArrayList<>();
        for (int y = 7; y <= 12; y++) {
            int distance = y == 7 ? 0 : y <= 9 ? 1 : 2;
            for (int x = -distance; x <= distance; x++) {
                for (int z = -distance; z <= distance; z++) {
                    if (Math.abs(x) + Math.abs(z) == distance) {
                        positions.add(machine.getPos()
                                .relative(axes.right(), DreamersCrucibleRender.ladleSide(ladle) * DreamersCrucibleRender.LADLE_DISTANCE + x)
                                .relative(axes.up(), y)
                                .relative(axes.back(), DreamersCrucibleRender.CENTER_Z + z));
                    }
                }
            }
        }
        return positions;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || ANIMATIONS.isEmpty() || minecraft.isPaused()) {
            return;
        }
        ANIMATIONS.values().removeIf(animation -> animation.level != minecraft.level || !animation.tick());
    }

    private boolean tick() {
        boolean present = machine.isFormed() && MetaMachine.getMachine(level, machine.getPos()) == machine;
        boolean busy = false;
        if (present) {
            flowClock.tick(machine.getFlowedAt());
            castClock.tick(machine.getCastAt());
            lossClock.tick(machine.getLostAt());
            checkAtlas();
        }
        for (int i = 0; i < ladles.length; i++) {
            if (present) {
                tickLadle(ladles[i], i);
            } else {
                uncover(ladles[i]);
            }
            checkRestored(ladles[i]);
            busy |= !ladles[i].hidden.isEmpty() || !ladles[i].restored.isEmpty();
        }
        if (!present) {
            return busy;
        }
        tickMelt();
        unseenTicks++;
        return busy || unseenTicks < FORGET_TICKS;
    }

    private void checkAtlas() {
        TextureAtlasSprite marker = DreamersCrucibleRender.moltenSprite();
        if (marker != atlasMarker) {
            atlasMarker = marker;
            for (Ladle ladle : ladles) {
                uncover(ladle);
                ladle.mesh = null;
            }
        }
    }

    private boolean isTooFar() {
        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        return !Vec3.atCenterOf(machine.getPos()).closerThan(camera, GregERender.VIEW_DISTANCE);
    }

    private void tickLadle(Ladle ladle, int index) {
        ladle.lastTilt = ladle.tilt;
        if (machine.getLadleColor(index) != DreamersCrucible.NO_COLOR) {
            ladle.color = machine.getLadleColor(index);
        }
        if (isTooFar()) {
            uncover(ladle);
        } else {
            hideAgain(ladle);
        }
        if (machine.isLadleTilted(index, flowClock.age)) {
            if (ladle.hidden.isEmpty() && !isTooFar()) {
                cover(ladle, index);
                ladle.covered = 0;
            }
            if (ladle.covered++ >= COVER_TICKS) {
                ladle.tilt = Math.min(1.0F, ladle.tilt + TILT_STEP);
            }
        } else {
            ladle.tilt = Math.max(0.0F, ladle.tilt - RETURN_STEP);
            if (ladle.tilt <= 0.0F && ladle.lastTilt <= 0.0F) {
                if (!ladle.hidden.isEmpty()) {
                    uncover(ladle);
                    ladle.linger = LINGER_TICKS;
                } else if (ladle.linger > 0 && --ladle.linger == 0) {
                    ladle.mesh = null;
                }
            }
        }
        tickStreams(ladle, machine.isFlowing(index, flowClock.age) && ladle.tilt >= 1.0F);
    }

    private static void tickStreams(Ladle ladle, boolean flowing) {
        boolean attached = false;
        for (Stream stream : ladle.streams) {
            stream.head++;
            if (stream.tail > 0 || !flowing) {
                stream.tail++;
            } else {
                attached = true;
            }
        }
        if (flowing && !attached) {
            Stream stream = new Stream();
            stream.head = 1;
            ladle.streams.add(stream);
        }
        ladle.streams.removeIf(stream -> stream.tail > LONGEST_FALL);
    }

    private void hideAgain(Ladle ladle) {
        ladle.hidden.forEach((pos, state) -> {
            if (level.getBlockState(pos) == state) {
                level.setBlock(pos, COVER, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        });
    }

    private void cover(Ladle ladle, int index) {
        List<BlockPos> positions = ladleBlocks(machine, index);
        ladle.mesh = BlockMesh.capture(level, machine.getPos(), positions);
        for (BlockPos pos : positions) {
            BlockState state = level.getBlockState(pos);
            if (!state.isAir() && !state.is(Blocks.BARRIER) && !state.hasBlockEntity()) {
                ladle.hidden.put(pos, state);
                level.setBlock(pos, COVER, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    private void uncover(Ladle ladle) {
        if (ladle.hidden.isEmpty()) {
            return;
        }
        restore(ladle.hidden);
        ladle.restored.putAll(ladle.hidden);
        ladle.restoredTicks = RESTORE_TICKS;
        ladle.hidden.clear();
    }

    private void restore(Map<BlockPos, BlockState> blocks) {
        blocks.forEach((pos, state) -> {
            if (level.getBlockState(pos).is(Blocks.BARRIER)) {
                level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        });
    }

    private void checkRestored(Ladle ladle) {
        if (ladle.restored.isEmpty()) {
            return;
        }
        if (!ladle.hidden.isEmpty()) {
            ladle.restored.keySet().removeAll(ladle.hidden.keySet());
        }
        restore(ladle.restored);
        if (--ladle.restoredTicks <= 0) {
            ladle.restored.clear();
        }
    }

    private float targetHeight() {
        float volume = machine.getMeltFill() * FULL_VOLUME;
        return volume <= LOWER_VOLUME ? volume / 9.0F : LOWER_HEIGHT + (volume - LOWER_VOLUME) / UPPER_AREA;
    }

    private void tickMelt() {
        lastHeight = height;
        int lossAge = lossClock.age;
        boolean lost = lossAge < LOSS_TICKS;
        burnt = (burnt || lost) && height > 0.02F;
        float target = targetHeight();
        if (target < height) {
            if (!lost || lossAge > LOSS_HOLD) {
                height = Math.max(target, height - 0.03F - height * 0.05F);
            }
        } else if (!isFalling()) {
            height = Math.min(target, height + 0.01F + (target - height) * 0.2F);
        }
        color = mix(color, burnt ? BURNT : rgb(machine.getMeltColor()), height <= 0.02F ? 1.0F : 0.15F);
        if (lost) {
            smoke();
        }
    }

    private boolean isFalling() {
        float fall = DreamersCrucibleRender.fallTicks(height);
        boolean falling = false;
        for (Ladle ladle : ladles) {
            for (Stream stream : ladle.streams) {
                if (stream.head >= fall) {
                    return false;
                }
                falling = true;
            }
        }
        return falling;
    }

    private void smoke() {
        Axes axes = Axes.of(machine);
        for (int i = 0; i < 4; i++) {
            Vector3f at = axes.at((level.random.nextFloat() - 0.5F) * 3.4F, 0.6F + height,
                    DreamersCrucibleRender.CENTER_Z + (level.random.nextFloat() - 0.5F) * 3.4F);
            level.addAlwaysVisibleParticle(i == 0 ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.LARGE_SMOKE, true,
                    machine.getPos().getX() + at.x, machine.getPos().getY() + at.y, machine.getPos().getZ() + at.z,
                    (level.random.nextFloat() - 0.5F) * 0.03F, 0.08F, (level.random.nextFloat() - 0.5F) * 0.03F);
        }
    }
}
