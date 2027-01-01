package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.collider;

import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import net.cu5tmtp.GregECore.block.collider.ColliderBlocks;
import net.cu5tmtp.GregECore.block.collider.ColliderPipeBlock;
import net.cu5tmtp.GregECore.block.collider.ColliderPipeType;
import net.cu5tmtp.GregECore.block.collider.entity.SwitchPipeBlockEntity;
import net.cu5tmtp.GregECore.block.collider.entity.TargetingPipeBlockEntity;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderLinks;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderPipes;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderTrack;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.builder.TrackPlan;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.builder.TrackSurvey;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.level.BlockEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class TrackBuilder {

    public enum Job {
        NONE,
        BUILD,
        TAKE_APART
    }

    public enum Result {
        NONE,
        NOT_ALLOWED,
        PIPES_MISSING,
        NOT_LOADED,
        IN_FLIGHT;

        public String getKey() {
            return "gregecore.collider.builder.result." + name().toLowerCase(Locale.ROOT);
        }
    }

    private static final int PIPES_PER_TICK = 3;
    private static final int SOUND_INTERVAL = 2;
    private static final int REFUSAL_TICKS = 100;

    private final ColliderLauncher machine;
    private final Deque<BlockPos> queue = new ArrayDeque<>();
    @Nullable
    private TickableSubscription subscription;
    @Nullable
    private UUID playerId;
    private Result result = Result.NONE;
    private long refusedAt;
    private int total;
    private int ticks;

    public TrackBuilder(ColliderLauncher machine) {
        this.machine = machine;
    }

    public static Item getItem(ColliderPipeType type) {
        return getBlock(type).asItem();
    }

    private static ColliderPipeBlock getBlock(ColliderPipeType type) {
        return switch (type) {
            case BEAM -> ColliderBlocks.BEAM_PIPE.get();
            case ACCELERATOR -> ColliderBlocks.ACCELERATOR_PIPE.get();
            case TARGETING -> ColliderBlocks.TARGETING_PIPE.get();
            case SWITCH -> ColliderBlocks.SWITCH_PIPE.get();
            case REDSTONE -> ColliderBlocks.REDSTONE_PIPE.get();
        };
    }

    public Result getResult() {
        return result == Result.IN_FLIGHT && machine.getOffsetTimer() - refusedAt > REFUSAL_TICKS ? Result.NONE : result;
    }

    void clearResult() {
        result = Result.NONE;
    }

    public int getTotal() {
        return total;
    }

    public int getDone() {
        return total - queue.size();
    }

    public void build(ServerPlayer player) {
        TrackPlan plan = machine.getPlan();
        if (machine.getBuilderJob() != Job.NONE || !machine.isFormed() || plan.getFailure() != null) {
            return;
        }
        TrackSurvey survey = TrackSurvey.of(player.serverLevel(), plan);
        if (survey.blocked().isEmpty() && survey.unloaded().isEmpty() && survey.conflict() == null) {
            start(player, Job.BUILD, survey.missing());
        }
    }

    public void takeApart(ServerPlayer player) {
        if (machine.getBuilderJob() != Job.NONE || !machine.isFormed()) {
            return;
        }
        if (machine.getFlight().isFlying()) {
            result = Result.IN_FLIGHT;
            refusedAt = machine.getOffsetTimer();
            return;
        }
        ColliderPipes pipes = ColliderPipes.of(player.serverLevel());
        List<BlockPos> track = new ArrayList<>(findTrack(pipes));
        Collections.reverse(track);
        start(player, Job.TAKE_APART, track);
        if (!track.stream().allMatch(pos -> ColliderTrack.isAreaLoaded(pipes, pos))) {
            result = Result.NOT_LOADED;
        }
    }

    public void stop() {
        queue.clear();
        playerId = null;
        if (subscription != null) {
            subscription.unsubscribe();
            subscription = null;
        }
        machine.setBuilderJob(Job.NONE);
    }

    private void start(ServerPlayer player, Job job, Collection<BlockPos> positions) {
        result = Result.NONE;
        ticks = 0;
        playerId = player.getUUID();
        queue.clear();
        queue.addAll(positions);
        total = queue.size();
        machine.setBuilderJob(job);
        subscription = machine.subscribeServerTick(subscription, this::tick);
    }

    private void tick() {
        if (!(machine.getLevel() instanceof ServerLevel level) || playerId == null || !machine.isFormed()) {
            stop();
            return;
        }
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(playerId);
        if (player == null || player.level() != level || !player.isAlive()) {
            stop();
            return;
        }
        boolean building = machine.getBuilderJob() == Job.BUILD;
        BlockPos changed = null;
        for (int i = 0; i < PIPES_PER_TICK && !queue.isEmpty(); i++) {
            BlockPos pos = queue.poll();
            if (building ? place(level, player, pos) : remove(level, player, pos)) {
                changed = pos;
            }
            if (result == Result.NOT_ALLOWED) {
                stop();
                return;
            }
        }
        if (changed != null && ticks++ % SOUND_INTERVAL == 0) {
            SoundType sound = SoundType.METAL;
            level.playSound(null, changed, building ? sound.getPlaceSound() : sound.getBreakSound(), SoundSource.BLOCKS,
                    0.6F, sound.getPitch() * 0.8F);
        }
        if (queue.isEmpty()) {
            if (building) {
                setSwitches(level);
            }
            stop();
        }
    }

    private boolean place(ServerLevel level, ServerPlayer player, BlockPos pos) {
        ColliderPipeType type = machine.getPlan().getPipes().get(pos);
        if (type == null || !level.isLoaded(pos) || !TrackSurvey.isFree(level, pos)) {
            return false;
        }
        ItemStack stack = player.isCreative() ? ItemStack.EMPTY : findItem(player, getItem(type));
        if (stack == null) {
            result = Result.PIPES_MISSING;
            return false;
        }
        if (!player.mayBuild() || !level.mayInteract(player, pos)) {
            result = Result.NOT_ALLOWED;
            return false;
        }
        BlockSnapshot snapshot = BlockSnapshot.create(level.dimension(), level, pos);
        level.setBlock(pos, getBlock(type).defaultBlockState(), Block.UPDATE_ALL);
        if (ForgeEventFactory.onBlockPlace(player, snapshot, Direction.UP)) {
            snapshot.restore(true, false);
            result = Result.NOT_ALLOWED;
            return false;
        }
        if (!stack.isEmpty()) {
            stack.shrink(1);
        }
        return true;
    }

    private boolean remove(ServerLevel level, ServerPlayer player, BlockPos pos) {
        if (!level.isLoaded(pos)) {
            result = Result.NOT_LOADED;
            return false;
        }
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof ColliderPipeBlock pipe)) {
            return false;
        }
        if (!player.mayBuild() || !level.mayInteract(player, pos) ||
                MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, state, player))) {
            result = Result.NOT_ALLOWED;
            return false;
        }
        if (level.getBlockEntity(pos) instanceof TargetingPipeBlockEntity target) {
            give(player, target.takeTarget());
        }
        level.removeBlock(pos, false);
        if (!player.isCreative()) {
            give(player, new ItemStack(pipe));
        }
        return true;
    }

    private void setSwitches(ServerLevel level) {
        machine.getPlan().getExitSpeeds().forEach((pos, speed) -> {
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof SwitchPipeBlockEntity pipe) {
                pipe.setSpeed(speed);
            }
        });
    }

    private Set<BlockPos> findTrack(ColliderPipes pipes) {
        Set<BlockPos> found = new LinkedHashSet<>();
        Deque<BlockPos> open = new ArrayDeque<>();
        open.add(machine.getTunnel());
        open.add(ColliderLinks.relative(machine.getTunnel(), machine.getLaunchDirection()));
        open.add(ColliderLinks.relative(machine.getTunnel(), ColliderLinks.opposite(machine.getLaunchDirection())));
        while (!open.isEmpty() && found.size() < ColliderTrack.MAX_PIPES) {
            BlockPos pos = open.poll();
            ColliderPipeType type = pipes.isLoaded(pos) ? pipes.typeAt(pos) : null;
            if (type == null || !found.add(pos) || !ColliderTrack.isAreaLoaded(pipes, pos)) {
                continue;
            }
            int links = ColliderLinks.scan(pipes, pos, type);
            for (int direction = 0; direction < ColliderLinks.DIRECTIONS; direction++) {
                if (ColliderLinks.has(links, direction)) {
                    open.add(ColliderLinks.relative(pos, direction));
                }
            }
        }
        machine.getPlan().getPipes().forEach((pos, type) -> {
            if (pipes.isLoaded(pos) && pipes.typeAt(pos) == type) {
                found.add(pos);
            }
        });
        return found;
    }

    @Nullable
    private static ItemStack findItem(Player player, Item item) {
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (inventory.getItem(slot).is(item)) {
                return inventory.getItem(slot);
            }
        }
        return null;
    }

    private static void give(ServerPlayer player, ItemStack stack) {
        if (!stack.isEmpty() && !player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }
}
