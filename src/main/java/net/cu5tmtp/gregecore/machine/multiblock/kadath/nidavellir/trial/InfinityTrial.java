package net.cu5tmtp.gregecore.machine.multiblock.kadath.nidavellir.trial;

import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import net.cu5tmtp.gregecore.GregECore;
import net.cu5tmtp.gregecore.machine.multiblock.kadath.nidavellir.Nidavellir;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class InfinityTrial {

    public enum Stage {
        IDLE,
        ARMED,
        RUNNING
    }

    public static final int HEARTS = 65;
    public static final int LEAD_TICKS = 100;
    public static final int DRAIN_TICKS = 200;

    static final ResourceKey<DamageType> NEUTRON_STAR =
            ResourceKey.create(Registries.DAMAGE_TYPE, GregECore.id("neutron_star"));
    private static final int ARMED_TICKS = 300;
    private static final int HOLD_TIMEOUT = 40;
    private static final float VOLUME = 6.0F;
    private static final double MAX_DISTANCE = 8.0;
    private static final float DRAIN_PER_TICK = HEARTS * 2.0F / DRAIN_TICKS;
    private static final float EMPTY_HEALTH = 0.01F;

    private final Nidavellir machine;
    @Nullable
    private TickableSubscription subscription;
    @Nullable
    private UUID playerId;
    private int ticks;
    private int holdAge;
    private float healthLeft;

    public InfinityTrial(Nidavellir machine) {
        this.machine = machine;
    }

    public static boolean wearsArmor(Player player) {
        for (ItemStack stack : player.getArmorSlots()) {
            if (!stack.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    public String findProblem(Player player) {
        if (!machine.isFormed()) {
            return "not_formed";
        }
        boolean forged = true;
        for (int slot = 0; slot < InfinityArmor.SLOTS; slot++) {
            ItemStack stack = machine.getArmorSlots().getStackInSlot(slot);
            if (!InfinityArmor.isPiece(slot, stack)) {
                return "incomplete";
            }
            forged &= InfinityArmor.isStarforged(stack);
        }
        if (forged) {
            return "already_forged";
        }
        return wearsArmor(player) ? "wears_armor" : null;
    }

    public int getArmedSeconds() {
        return (ARMED_TICKS - ticks + 19) / 20;
    }

    public boolean arm(ServerPlayer player) {
        if (machine.getTrialStage() != Stage.IDLE || findProblem(player) != null) {
            return false;
        }
        playerId = player.getUUID();
        ticks = 0;
        machine.setTrial(Stage.ARMED, player.getId());
        subscription = machine.subscribeServerTick(subscription, this::tick);
        tell(player, "armed", ChatFormatting.LIGHT_PURPLE);
        return true;
    }

    public void start(ServerPlayer player) {
        if (machine.getTrialStage() != Stage.ARMED || !player.getUUID().equals(playerId)) {
            return;
        }
        String problem = findProblem(player);
        if (problem != null) {
            fail(player, problem);
            return;
        }
        ticks = 0;
        holdAge = 0;
        machine.setTrial(Stage.RUNNING, player.getId());
        tell(player, "waking", ChatFormatting.LIGHT_PURPLE);
        play(SoundEvents.BEACON_ACTIVATE, 0.5F);
    }

    public void hold(ServerPlayer player, boolean holding) {
        if (machine.getTrialStage() != Stage.RUNNING || !player.getUUID().equals(playerId)) {
            return;
        }
        if (holding) {
            holdAge = 0;
        } else {
            fail(player, "let_go");
        }
    }

    public void stop() {
        playerId = null;
        ticks = 0;
        if (subscription != null) {
            subscription.unsubscribe();
            subscription = null;
        }
        machine.setTrial(Stage.IDLE, Nidavellir.NO_PLAYER);
    }

    private void fail(@Nullable ServerPlayer player, String reason) {
        if (player != null) {
            tell(player, reason, ChatFormatting.RED);
        }
        if (machine.getTrialStage() == Stage.RUNNING) {
            play(SoundEvents.BEACON_DEACTIVATE, 0.5F);
        }
        stop();
    }

    private void tick() {
        ServerPlayer player = findPlayer();
        if (player == null || !player.isAlive()) {
            fail(null, "");
            return;
        }
        ticks++;
        if (machine.getTrialStage() == Stage.ARMED) {
            if (ticks >= ARMED_TICKS) {
                fail(player, "timed_out");
            }
            return;
        }
        String problem = findProblem(player);
        if (problem == null && player.position().distanceTo(Vec3.atCenterOf(machine.getPos())) > MAX_DISTANCE) {
            problem = "too_far";
        }
        if (problem == null && ++holdAge > HOLD_TIMEOUT) {
            problem = "let_go";
        }
        if (problem != null) {
            fail(player, problem);
            return;
        }
        if (ticks <= LEAD_TICKS) {
            healthLeft = player.getHealth();
            return;
        }
        drain(player, ticks - LEAD_TICKS);
    }

    @Nullable
    private ServerPlayer findPlayer() {
        return playerId != null && machine.getLevel() instanceof ServerLevel level &&
                level.getPlayerByUUID(playerId) instanceof ServerPlayer player ? player : null;
    }

    private void drain(ServerPlayer player, int drained) {
        if (drained % 20 == 1) {
            play(SoundEvents.WARDEN_HEARTBEAT, 0.8F);
            player.displayClientMessage(Component.translatable("gregecore.nidavellir.trial.draining",
                    String.valueOf((DRAIN_TICKS - drained) / 20 + 1)).withStyle(ChatFormatting.GOLD), true);
        }
        if (!player.isCreative()) {
            DamageSource source = new DamageSource(player.level().registryAccess()
                    .registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(NEUTRON_STAR));
            healthLeft = Math.min(healthLeft, player.getHealth()) - DRAIN_PER_TICK;
            if (healthLeft <= EMPTY_HEALTH) {
                fail(null, "");
                player.setHealth(EMPTY_HEALTH);
                player.hurt(source, Float.MAX_VALUE);
                return;
            }
            player.setHealth(healthLeft);
            if (drained % 10 == 0) {
                player.level().broadcastDamageEvent(player, source);
            }
        }
        if (drained >= DRAIN_TICKS) {
            finish(player);
        }
    }

    private void finish(ServerPlayer player) {
        for (int slot = 0; slot < InfinityArmor.SLOTS; slot++) {
            machine.getArmorSlots().setStackInSlot(slot,
                    InfinityArmor.starforge(machine.getArmorSlots().getStackInSlot(slot)));
        }
        machine.markDirty();
        tell(player, "finished", ChatFormatting.GOLD);
        machine.markForged(player.level().getGameTime());
        play(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0F);
        stop();
    }

    private void play(SoundEvent sound, float pitch) {
        if (machine.getLevel() != null) {
            machine.getLevel().playSound(null, machine.getPos(), sound, SoundSource.BLOCKS, VOLUME, pitch);
        }
    }

    private static void tell(ServerPlayer player, String key, ChatFormatting color) {
        player.displayClientMessage(Component.translatable("gregecore.nidavellir.trial." + key,
                String.valueOf(HEARTS)).withStyle(color), true);
    }
}
