package net.cu5tmtp.GregECore.client.collider;

import net.cu5tmtp.GregECore.block.collider.ColliderPipeBlock;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.collider.ColliderFlight;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.RenderMath;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

final class PipeGlow {

    private static final float[] HOT = {0.85F, 0.95F, 1.0F};
    private static final float[] STRAINED = {1.0F, 0.52F, 0.08F};
    private static final float[] BREAKING = {1.0F, 0.1F, 0.03F};
    private static final float[] BOLT = {0.65F, 0.85F, 1.0F};

    private static final float FLASH_TIME = 10;
    private static final float AFTERGLOW_TIME = 70;
    private static final float HEAT_TIME = 34;
    private static final float WAVE_TIME = 7;
    private static final float BOLT_TIME = 6;
    private static final float BOLT_LIFT = 0.52F;
    private static final double BOLT_REACH = 14;

    private static class Lit {
        private double flashedAt = Double.NEGATIVE_INFINITY;
        private float heat;
        private Vec3 direction = Vec3.ZERO;
        private double strainedAt = Double.NEGATIVE_INFINITY;
        private float strain;

        private boolean isDark(double now) {
            return now - flashedAt > Math.max(FLASH_TIME, AFTERGLOW_TIME * heat) && now - strainedAt > HEAT_TIME;
        }
    }

    private record Bolt(Vec3 from, Vec3 to, double startedAt, int seed) {}

    private final Map<BlockPos, Lit> pipes = new HashMap<>();
    private final List<Bolt> bolts = new ArrayList<>();
    private final Random random = new Random();

    boolean isEmpty() {
        return pipes.isEmpty() && bolts.isEmpty();
    }

    void clear() {
        pipes.clear();
        bolts.clear();
    }

    void flash(BlockPos pos, Vec3 direction, float heat, double now) {
        Lit lit = pipes.computeIfAbsent(pos, key -> new Lit());
        lit.flashedAt = now;
        lit.heat = heat;
        lit.direction = direction;
    }

    void strain(BlockPos pos, int strain, double now) {
        Lit lit = pipes.computeIfAbsent(pos, key -> new Lit());
        lit.strainedAt = now;
        lit.strain = (strain - 1F) / (ColliderFlight.MAX_STRAIN - 1);
    }

    void jump(BlockPos from, BlockPos to, double now) {
        if (!from.equals(to) && from.distSqr(to) <= BOLT_REACH * BOLT_REACH) {
            Vec3 lift = new Vec3(0, BOLT_LIFT, 0);
            bolts.add(new Bolt(Vec3.atCenterOf(from).add(lift), Vec3.atCenterOf(to).add(lift), now, random.nextInt()));
        }
    }

    void tick(ClientLevel level, double now) {
        pipes.entrySet().removeIf(entry -> entry.getValue().isDark(now) ||
                !(level.getBlockState(entry.getKey()).getBlock() instanceof ColliderPipeBlock));
        bolts.removeIf(bolt -> now - bolt.startedAt > BOLT_TIME);
    }

    void render(ClientLevel level, EffectCanvas canvas, double now) {
        pipes.forEach((pos, lit) -> {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof ColliderPipeBlock) {
                Vec3 center = Vec3.atCenterOf(pos);
                PipeQuads quads = PipeQuads.of(state);
                renderStrain(canvas, center, quads, lit, (float) (now - lit.strainedAt));
                renderFlash(canvas, center, quads, lit, (float) (now - lit.flashedAt));
            }
        });
        for (Bolt bolt : bolts) {
            float age = (float) (now - bolt.startedAt);
            if (age < BOLT_TIME) {
                canvas.bolt(bolt.from, bolt.to, new Random(bolt.seed + (int) (age / 2)), 0.55F, BOLT, 1 - age / BOLT_TIME);
            }
        }
    }

    private static void renderStrain(EffectCanvas canvas, Vec3 center, PipeQuads quads, Lit lit, float age) {
        float left = 1 - age / HEAT_TIME;
        if (left <= 0) {
            return;
        }
        float[] color = RenderMath.mix(STRAINED, BREAKING, lit.strain);
        float power = RenderMath.smooth(left * 1.3F) * Mth.lerp(lit.strain, 0.35F, 0.6F);
        canvas.quads(center, quads.surface(), color, power, false);
        canvas.quads(center, quads.surface(), color, power * 0.35F, true);
        canvas.disc(center, 1.1F, color, power * 0.6F);
    }

    private static void renderFlash(EffectCanvas canvas, Vec3 center, PipeQuads quads, Lit lit, float age) {
        float flash = Math.max(0, 1 - age / FLASH_TIME);
        float afterglow = Math.max(0, 1 - age / (AFTERGLOW_TIME * lit.heat + 1)) * lit.heat * 0.6F;
        float power = Math.max(flash * flash, afterglow);
        if (power <= 0) {
            return;
        }
        float[] color = RenderMath.mix(EffectCanvas.ACCELERATION, HOT, lit.heat * Math.max(flash, 0.4F));
        canvas.quads(center, quads.lights(), color, Math.min(1, power * 1.2F), true);
        canvas.disc(center, 0.95F + 0.25F * lit.heat, color, power * 0.5F);
        if (age < WAVE_TIME) {
            float part = age / WAVE_TIME;
            Vec3 side = new Vec3(-lit.direction.z, 0, lit.direction.x);
            canvas.wave(center, side, new Vec3(0, 1, 0), 0.5F + (0.35F + 0.35F * lit.heat) * part, 0.16F, color, (1 - part) * 0.8F);
        }
    }
}
