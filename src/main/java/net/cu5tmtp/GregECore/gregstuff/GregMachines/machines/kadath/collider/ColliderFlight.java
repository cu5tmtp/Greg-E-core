package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.collider;

import net.cu5tmtp.GregECore.block.collider.ColliderPipeBlock;
import net.cu5tmtp.GregECore.block.collider.ColliderPipeType;
import net.cu5tmtp.GregECore.block.collider.entity.RedstonePipeBlockEntity;
import net.cu5tmtp.GregECore.block.collider.entity.SwitchPipeBlockEntity;
import net.cu5tmtp.GregECore.block.collider.entity.TargetingPipeBlockEntity;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderCurve;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderLinks;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderPipes;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderRecipe;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderTrack;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderTrack.Step;
import net.cu5tmtp.GregECore.network.ModNetwork;
import net.cu5tmtp.GregECore.network.ProjectilePacket;
import net.cu5tmtp.GregECore.network.ProjectilePacket.Hop;
import net.cu5tmtp.GregECore.network.SwitchesPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class ColliderFlight {

    public enum Progress {
        FLYING,
        HIT,
        LOST
    }

    public enum Ending {
        HIT,
        TOO_SLOW,
        TOO_FAST,
        WRONG_ITEM,
        BURST,
        CANCELLED;

        public String getKey() {
            return "gregecore.collider.flight.ending." + name().toLowerCase(Locale.ROOT);
        }
    }

    private record Blast(BlockPos pos, int speed, boolean burst) {}

    private static final double MIN_PACE = 0.4;
    private static final double PACE_PER_SPEED = 0.026;
    private static final double DIAGONAL = Math.sqrt(2);
    private static final int SCAN_RETRY = 20;
    private static final int SHOW_INTERVAL = 20;
    private static final int STRAIN_MARGIN = 5;
    public static final int MAX_STRAIN = STRAIN_MARGIN + 1;

    private final ColliderLauncher machine;
    private final Map<BlockPos, Integer> targetSpeeds = new LinkedHashMap<>();
    private final Set<BlockPos> signals = new HashSet<>();
    @Nullable
    private Step step;
    private double travelled;
    private int speed;
    @Nullable
    private Step exit;
    private int exitLeft;
    @Nullable
    private Ending ending;
    private int endingSpeed;
    @Nullable
    private Blast blast;
    @Nullable
    private ColliderTrack track;
    private int trackChanges;
    private long nextScan;
    private boolean unloadedTrack;
    @Nullable
    private BlockPos unloadedPipe;
    private final List<Hop> route = new ArrayList<>();
    private int ahead;
    private float rest;
    private Map<BlockPos, Integer> shownSwitches = Map.of();

    public ColliderFlight(ColliderLauncher machine) {
        this.machine = machine;
    }

    public static double getPace(int speed) {
        return MIN_PACE + speed * PACE_PER_SPEED;
    }

    public static double getLength(int heading) {
        return (heading & 1) == 0 ? 1 : DIAGONAL;
    }

    public boolean isFlying() {
        return step != null;
    }

    public int getSpeed() {
        return speed;
    }

    @Nullable
    public Ending getEnding() {
        return ending;
    }

    public int getEndingSpeed() {
        return endingSpeed;
    }

    public Map<BlockPos, Integer> getTargetSpeeds() {
        return Collections.unmodifiableMap(targetSpeeds);
    }

    public void launch(ServerLevel level) {
        step = new Step(machine.getTunnel(), machine.getLaunchDirection());
        travelled = 0;
        speed = 0;
        track = machine.getTrack();
        trackChanges = ColliderPipeBlock.getChanges();
        unloadedPipe = null;
        rest = 0;
        shownSwitches = Map.of();
        targetSpeeds.keySet().removeIf(pos -> !track.getPipes().containsKey(pos));
        follow(step);
        playSound(level, SoundEvents.FIREWORK_ROCKET_LAUNCH, 0.6F);
    }

    public void cancel() {
        if (isFlying()) {
            if (machine.getLevel() instanceof ServerLevel level) {
                route.clear();
                rest = 0;
                show(level, step.pos(), Ending.CANCELLED);
            }
            end(Ending.CANCELLED);
        }
    }

    private void follow(Step from) {
        exit = from;
        exitLeft = Math.max(0, track.getExitLimits(from).size() - 1);
    }

    @Nullable
    public Component getDelay(ServerLevel level) {
        ColliderPipes pipes = ColliderPipes.of((Level) level);
        if (!ColliderTrack.isAreaLoaded(pipes, step.pos()) ||
                unloadedPipe != null && !ColliderTrack.isAreaLoaded(pipes, unloadedPipe)) {
            return Component.translatable("gregecore.collider.flight.not_loaded");
        }
        unloadedPipe = null;
        updateTrack(level);
        if (track != null && (track.contains(step) || isTrackCurrent()) || pipes.typeAt(step.pos()) == null) {
            return null;
        }
        return Component.translatable("gregecore.collider.flight." + (unloadedTrack ? "not_loaded" : "faulty"));
    }

    private boolean isTrackCurrent() {
        return track != null && trackChanges == ColliderPipeBlock.getChanges();
    }

    private void updateTrack(ServerLevel level) {
        long time = level.getGameTime();
        if (isTrackCurrent() || time < nextScan && nextScan - time <= SCAN_RETRY) {
            return;
        }
        ColliderTrack scanned = ColliderTrack.scan(ColliderPipes.of((Level) level), machine.getTunnel(), machine.getLaunchDirection());
        nextScan = time + SCAN_RETRY;
        unloadedTrack = scanned.getFaults().stream().anyMatch(fault -> fault.problem() == ColliderTrack.Problem.NOT_LOADED);
        if (scanned.isValid()) {
            track = scanned;
            trackChanges = ColliderPipeBlock.getChanges();
        }
    }

    public Progress tick(ServerLevel level, CompoundTag recipe) {
        BlockPos from = step.pos();
        route.clear();
        rest = 0;
        Progress progress = move(level, recipe);
        show(level, from, progress == Progress.FLYING ? null : ending);
        showSwitches(level);
        return progress;
    }

    private Progress move(ServerLevel level, CompoundTag recipe) {
        ColliderPipes pipes = ColliderPipes.of((Level) level);
        travelled += getPace(speed);
        while (true) {
            ColliderPipeType type = pipes.typeAt(step.pos());
            int links = type == null ? 0 : ColliderLinks.scan(pipes, step.pos(), type);
            if (type == null || ColliderTrack.findProblem(type, links) != null) {
                return burst();
            }
            if (!track.contains(step)) {
                return isTrackCurrent() ? burst() : Progress.FLYING;
            }
            boolean leave = type == ColliderPipeType.SWITCH && ColliderTrack.canLeave(step, new ColliderTrack.Pipe(type, links)) &&
                    level.getBlockEntity(step.pos()) instanceof SwitchPipeBlockEntity pipe && speed >= pipe.getSpeed();
            Step next = ColliderTrack.next(step, links, leave);
            double length = getLength(next.heading());
            if (travelled >= length && !ColliderTrack.isAreaLoaded(pipes, next.pos())) {
                unloadedPipe = next.pos();
                travelled = length;
                return Progress.FLYING;
            }
            if (travelled < length) {
                ahead = next.heading();
                rest = (float) (length - travelled);
                route.add(new Hop(ahead, 0));
                return Progress.FLYING;
            }
            travelled -= length;
            if (leave) {
                if (speed > track.getExitLimits(step).getOrDefault(step, ColliderCurve.MAX_SPEED)) {
                    return burst();
                }
                follow(step);
            } else if (exitLeft > 0) {
                exitLeft--;
            }
            step = next;
            Progress progress = enter(level, recipe);
            route.add(new Hop(next.heading(), getStrain(next)));
            if (progress != Progress.FLYING) {
                return progress;
            }
        }
    }

    private Progress enter(ServerLevel level, CompoundTag recipe) {
        BlockPos pos = step.pos();
        if (ColliderPipes.of((Level) level).typeAt(pos) == ColliderPipeType.ACCELERATOR) {
            speed = Math.min(ColliderCurve.MAX_SPEED, speed + 1);
        } else if (level.getBlockEntity(pos) instanceof RedstonePipeBlockEntity pipe) {
            signals.add(pos);
            pipe.setSpeed(speed);
        } else if (level.getBlockEntity(pos) instanceof TargetingPipeBlockEntity pipe) {
            targetSpeeds.put(pos, speed);
            ItemStack target = pipe.takeTarget();
            if (!target.isEmpty()) {
                return hit(level, target, recipe);
            }
        }
        return speed > getLimit(step) ? burst() : Progress.FLYING;
    }

    private int getLimit(Step at) {
        int limit = track.getLimit(at);
        return exitLeft > 0 && exit != null ?
                Math.min(limit, track.getExitLimits(exit).getOrDefault(at, ColliderCurve.MAX_SPEED)) : limit;
    }

    private int getStrain(Step at) {
        int limit = getLimit(at);
        return limit >= ColliderCurve.MAX_SPEED ? 0 : Mth.clamp(MAX_STRAIN - limit + speed, 0, MAX_STRAIN);
    }

    private Progress hit(ServerLevel level, ItemStack target, CompoundTag recipe) {
        boolean wrong = !target.is(ColliderRecipe.getTarget(recipe));
        if (wrong || speed > ColliderRecipe.getMaxSpeed(recipe)) {
            blast = new Blast(step.pos(), speed, false);
            end(wrong ? Ending.WRONG_ITEM : Ending.TOO_FAST);
            return Progress.LOST;
        }
        boolean slow = speed < ColliderRecipe.getMinSpeed(recipe);
        playSound(level, slow ? SoundEvents.FIRE_EXTINGUISH : SoundEvents.BEACON_POWER_SELECT, slow ? 0.8F : 1.4F);
        end(slow ? Ending.TOO_SLOW : Ending.HIT);
        return slow ? Progress.LOST : Progress.HIT;
    }

    private Progress burst() {
        blast = new Blast(step.pos(), speed, true);
        end(Ending.BURST);
        return Progress.LOST;
    }

    private void end(Ending how) {
        ending = how;
        endingSpeed = speed;
        step = null;
        if (machine.getLevel() instanceof ServerLevel level) {
            for (BlockPos pos : Set.copyOf(signals)) {
                if (level.getBlockEntity(pos) instanceof RedstonePipeBlockEntity pipe) {
                    pipe.setSpeed(0);
                }
            }
        }
        signals.clear();
    }

    public void explode(ServerLevel level) {
        Blast current = blast;
        blast = null;
        if (current == null) {
            return;
        }
        if (ColliderPipes.of((Level) level).typeAt(current.pos()) != null) {
            level.destroyBlock(current.pos(), false);
        }
        Vec3 center = Vec3.atCenterOf(current.pos());
        if (current.burst()) {
            level.explode(null, center.x, center.y, center.z, 1.5F + current.speed() * 0.02F, Level.ExplosionInteraction.NONE);
        } else {
            level.explode(null, center.x, center.y, center.z, 3F + current.speed() * 0.07F, Level.ExplosionInteraction.BLOCK);
        }
    }

    private void show(ServerLevel level, BlockPos from, @Nullable Ending how) {
        ModNetwork.sendToTracking(level, machine.getPos(),
                new ProjectilePacket(machine.getPos(), from, List.copyOf(route), rest, speed, how));
    }

    private void showSwitches(ServerLevel level) {
        if (track == null) {
            return;
        }
        Map<BlockPos, Integer> switches = new HashMap<>();
        for (Step at : track.getSwitches()) {
            boolean leave = track.canLeave(at) && level.isLoaded(at.pos()) &&
                    level.getBlockEntity(at.pos()) instanceof SwitchPipeBlockEntity pipe && speed >= pipe.getSpeed();
            switches.put(at.pos(), track.next(at, leave).heading());
        }
        boolean changed = !switches.equals(shownSwitches);
        if (changed || !switches.isEmpty() && level.getGameTime() % SHOW_INTERVAL == 0) {
            shownSwitches = switches;
            ModNetwork.sendToTracking(level, machine.getPos(), new SwitchesPacket(machine.getPos(), switches));
        }
    }

    public void showWaiting(ServerLevel level) {
        if (level.getGameTime() % SHOW_INTERVAL == 0) {
            route.clear();
            if (rest > 0) {
                route.add(new Hop(ahead, 0));
            }
            show(level, step.pos(), null);
            showSwitches(level);
        }
    }

    private void playSound(ServerLevel level, SoundEvent sound, float pitch) {
        level.playSound(null, step.pos(), sound, SoundSource.BLOCKS, 1.5F, pitch);
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        if (step != null) {
            saveStep(tag, "Step", step);
            tag.putDouble("Travelled", travelled);
            tag.putInt("Speed", speed);
            tag.putLongArray("Signals", signals.stream().mapToLong(BlockPos::asLong).toArray());
            if (exit != null && exitLeft > 0) {
                saveStep(tag, "Exit", exit);
                tag.putInt("ExitLeft", exitLeft);
            }
        }
        if (ending != null) {
            tag.putString("Ending", ending.name());
            tag.putInt("EndingSpeed", endingSpeed);
        }
        ListTag targets = new ListTag();
        targetSpeeds.forEach((pos, value) -> {
            CompoundTag target = new CompoundTag();
            target.putLong("Pos", pos.asLong());
            target.putInt("Speed", value);
            targets.add(target);
        });
        tag.put("Targets", targets);
        return tag;
    }

    public void load(CompoundTag tag) {
        step = loadStep(tag, "Step");
        travelled = tag.getDouble("Travelled");
        speed = tag.getInt("Speed");
        signals.clear();
        for (long pos : tag.getLongArray("Signals")) {
            signals.add(BlockPos.of(pos));
        }
        exit = loadStep(tag, "Exit");
        exitLeft = exit == null ? 0 : tag.getInt("ExitLeft");
        ending = null;
        for (Ending value : Ending.values()) {
            if (value.name().equals(tag.getString("Ending"))) {
                ending = value;
            }
        }
        endingSpeed = tag.getInt("EndingSpeed");
        targetSpeeds.clear();
        ListTag targets = tag.getList("Targets", Tag.TAG_COMPOUND);
        for (int i = 0; i < targets.size(); i++) {
            CompoundTag target = targets.getCompound(i);
            targetSpeeds.put(BlockPos.of(target.getLong("Pos")), target.getInt("Speed"));
        }
        track = null;
        nextScan = 0;
        unloadedPipe = null;
    }

    private static void saveStep(CompoundTag tag, String name, Step step) {
        tag.putLong(name + "Pos", step.pos().asLong());
        tag.putInt(name + "Heading", step.heading());
    }

    @Nullable
    private static Step loadStep(CompoundTag tag, String name) {
        return tag.contains(name + "Pos") ?
                new Step(BlockPos.of(tag.getLong(name + "Pos")), tag.getInt(name + "Heading") & 7) : null;
    }
}
