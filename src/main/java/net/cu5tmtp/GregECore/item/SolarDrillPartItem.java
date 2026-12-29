package net.cu5tmtp.GregECore.item;

import com.gregtechceu.gtceu.utils.FormattingUtil;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@Mod.EventBusSubscriber(modid = GregECore.MOD_ID)
public class SolarDrillPartItem extends Item {

    public enum Part {
        HEAD, CORE, COOLING
    }

    private static final int[] HEAD_DURABILITY = {900, 2700, 8100};
    private static final int[] COOLANT_PER_CYCLE = {200, 1000, 2000};
    private static final int[] MAX_RPM = {2500, 10000, 20000};

    public static final int COOLANT_CYCLE = 10;
    public static final int BASE_RPM = 2500;
    public static final int HIGHEST_RPM = MAX_RPM[MAX_RPM.length - 1];

    private final Part part;
    private final int tier;

    public SolarDrillPartItem(Part part, int tier) {
        super(part == Part.HEAD ? new Properties().durability(HEAD_DURABILITY[tier - 1]).setNoRepair() :
                new Properties().stacksTo(1));
        this.part = part;
        this.tier = tier;
    }

    @SubscribeEvent
    public static void preventAnvilMerge(AnvilUpdateEvent event) {
        if (getTier(event.getLeft(), Part.HEAD) > 0 && getTier(event.getRight(), Part.HEAD) > 0) {
            event.setCanceled(true);
            if (event.getPlayer().containerMenu instanceof AnvilMenu menu) {
                menu.getSlot(menu.getResultSlot()).set(ItemStack.EMPTY);
            }
        }
    }

    public static int getTier(ItemStack stack, Part part) {
        return stack.getItem() instanceof SolarDrillPartItem item && item.part == part ? item.tier : 0;
    }

    public static int getMaxRpm(int tier) {
        return tier <= 0 ? 0 : MAX_RPM[tier - 1];
    }

    public static int getCoolantFor(int tier, int rpm) {
        if (tier <= 0) return 0;
        return (int) Math.ceil(COOLANT_PER_CYCLE[tier - 1] * (double) rpm / MAX_RPM[tier - 1]);
    }

    public static int getRpmFor(int tier, int coolant) {
        if (tier <= 0) return 0;
        return (int) ((long) coolant * MAX_RPM[tier - 1] / COOLANT_PER_CYCLE[tier - 1]);
    }

    public static Component layerName(int layer) {
        return Component.translatable("gregecore.solar_drill.layer" + layer);
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (part == Part.COOLING) {
            tooltip.add(Component.translatable("gregecore.solar_drill.item.max_rpm",
                    FormattingUtil.formatNumbers(MAX_RPM[tier - 1])).withStyle(ChatFormatting.GOLD));
            tooltip.add(Component.translatable("gregecore.solar_drill.item.coolant",
                    FormattingUtil.formatNumbers(COOLANT_PER_CYCLE[tier - 1]), String.valueOf(COOLANT_CYCLE))
                    .withStyle(ChatFormatting.AQUA));
        } else {
            tooltip.add(Component.translatable("gregecore.solar_drill.item.layers").withStyle(ChatFormatting.GOLD));
            for (int layer = 1; layer <= tier; layer++) {
                tooltip.add(Component.literal(" - ").append(layerName(layer)).withStyle(ChatFormatting.YELLOW));
            }
        }
        if (part == Part.HEAD) {
            tooltip.add(Component.translatable("gregecore.solar_drill.item.durability",
                    FormattingUtil.formatNumbers(stack.getMaxDamage() - stack.getDamageValue()),
                    FormattingUtil.formatNumbers(stack.getMaxDamage())).withStyle(ChatFormatting.GREEN));
            tooltip.add(Component.translatable("gregecore.solar_drill.item.wear",
                    FormattingUtil.formatNumbers(BASE_RPM)).withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable("gregecore.solar_drill.item.usage").withStyle(ChatFormatting.DARK_GRAY));
    }
}
