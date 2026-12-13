package net.cu5tmtp.GregECore.item;

import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.sun.SunAccess;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ChronoStasisAnchorItem extends Item {

    public ChronoStasisAnchorItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        if (SunAccess.isUnlocked(player)) {
            player.displayClientMessage(Component.translatable("gregecore.chrono_stasis_anchor.already")
                    .withStyle(ChatFormatting.GOLD), true);
            return InteractionResultHolder.fail(stack);
        }
        if (!SunAccess.MERCURY_ORBIT.equals(level.dimension().location())) {
            player.displayClientMessage(Component.translatable("gregecore.chrono_stasis_anchor.wrong_place")
                    .withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        SunAccess.unlock(player);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0f, 0.5f);
        level.playSound(null, player.blockPosition(), SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 0.6f, 1.5f);
        player.sendSystemMessage(Component.translatable("gregecore.chrono_stasis_anchor.success")
                .withStyle(ChatFormatting.GOLD));
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("gregecore.chrono_stasis_anchor.tooltip1").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("gregecore.chrono_stasis_anchor.tooltip2").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
