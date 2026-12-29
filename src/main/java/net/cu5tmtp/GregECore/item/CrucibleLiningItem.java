package net.cu5tmtp.GregECore.item;

import com.gregtechceu.gtceu.utils.FormattingUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class CrucibleLiningItem extends Item {

    private static final int[] CAPACITY = {6000, 12000, 20000};

    public static final int HIGHEST_CAPACITY = CAPACITY[CAPACITY.length - 1];

    private final int tier;

    public CrucibleLiningItem(int tier) {
        super(new Properties().stacksTo(1));
        this.tier = tier;
    }

    public static int getCapacity(ItemStack stack) {
        return stack.getItem() instanceof CrucibleLiningItem item ? CAPACITY[item.tier - 1] : 0;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("gregecore.dreamers_crucible.item.capacity",
                FormattingUtil.formatNumbers(CAPACITY[tier - 1])).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("gregecore.dreamers_crucible.item.usage").withStyle(ChatFormatting.DARK_GRAY));
    }
}
