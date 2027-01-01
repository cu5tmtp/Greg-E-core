package net.cu5tmtp.GregECore.client.collider;

import net.cu5tmtp.GregECore.block.collider.ColliderPipeBlock;
import net.cu5tmtp.GregECore.block.collider.ColliderPipeType;
import net.cu5tmtp.GregECore.client.collider.ProjectileTrail.Point;
import net.cu5tmtp.GregECore.client.collider.impact.Impact;
import net.cu5tmtp.GregECore.network.ProjectilePacket;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Consumer;

final class LauncherView {

    private static final int TIMEOUT = 60;
    private static final double MAX_PASSED = 5;
    private static final int BOLT_SPEED = 80;
    private static final float BOLT_CHANCE = 0.35F;

    private final List<ProjectileTrail> trails = new ArrayList<>();
    private final Map<BlockPos, SwitchArrow> arrows = new HashMap<>();
    private final Random random = new Random();
    @Nullable
    private BlockPos lastAccelerator;
    private double advancedAt = Double.NaN;
    private int silence;

    void receive(ProjectilePacket packet, double now) {
        silence = 0;
        ProjectileTrail current = trails.isEmpty() ? null : trails.get(trails.size() - 1);
        if (current != null && !current.hasEnded()) {
            if (current.follow(packet, now)) {
                return;
            }
            current.finish();
        }
        ProjectileTrail trail = new ProjectileTrail(packet.from());
        trail.follow(packet, now);
        trails.add(trail);
    }

    void receive(ClientLevel level, Map<BlockPos, Integer> headings, double now) {
        arrows.keySet().retainAll(headings.keySet());
        headings.forEach((pos, heading) ->
                arrows.computeIfAbsent(pos, key -> new SwitchArrow(key, heading)).turn(level, heading, now));
    }

    private boolean isFlying() {
        return !trails.isEmpty() && !trails.get(trails.size() - 1).hasEnded();
    }

    boolean tick() {
        trails.removeIf(trail -> trail.isGone());
        if (++silence > TIMEOUT) {
            trails.clear();
        }
        return trails.isEmpty() && arrows.values().stream().noneMatch(SwitchArrow::isVisible);
    }

    void render(ClientLevel level, EffectCanvas canvas, PipeGlow pipes, Consumer<Impact> impacts, double now) {
        double passed = Double.isNaN(advancedAt) ? 0 : Mth.clamp(now - advancedAt, 0, MAX_PASSED);
        advancedAt = now;
        for (ProjectileTrail trail : trails) {
            for (Point point : trail.advance(now)) {
                light(level, pipes, trail, point, now);
            }
            if (trail.land()) {
                Impact impact = Impact.create(trail.getEnding(), level, trail.getEnd(), trail.getDirection(), trail.getSpeed(), now);
                if (impact != null) {
                    impacts.accept(impact);
                }
            }
            trail.render(canvas);
        }
        arrows.forEach((pos, arrow) -> {
            arrow.advance(isFlying() && isPipe(level, pos, ColliderPipeType.SWITCH), passed);
            if (arrow.isVisible()) {
                arrow.render(canvas, now);
            }
        });
    }

    private static boolean isPipe(ClientLevel level, BlockPos pos, ColliderPipeType type) {
        return level.getBlockState(pos).getBlock() instanceof ColliderPipeBlock pipe && pipe.getType() == type;
    }

    private void light(ClientLevel level, PipeGlow pipes, ProjectileTrail trail, Point point, double now) {
        if (point.strain() > 0) {
            pipes.strain(point.pos(), point.strain(), now);
        }
        if (isPipe(level, point.pos(), ColliderPipeType.ACCELERATOR)) {
            pipes.flash(point.pos(), trail.getDirection(point.distance()), trail.getHeat(), now);
            if (lastAccelerator != null && trail.getSpeed() >= BOLT_SPEED && random.nextFloat() < BOLT_CHANCE) {
                pipes.jump(lastAccelerator, point.pos(), now);
            }
            lastAccelerator = point.pos();
        }
    }
}
