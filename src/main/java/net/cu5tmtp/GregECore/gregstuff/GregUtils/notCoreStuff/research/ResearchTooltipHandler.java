package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.research;

import net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GregECore.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ResearchTooltipHandler {

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.getTag() == null || !stack.getTag().contains(ResearchMaterials.TESTS_TAG)) return;
        int tests = ResearchMaterials.getTests(stack);
        event.getToolTip().add(Component.translatable("gregecore.research.tested", String.valueOf(tests))
                .withStyle(ChatFormatting.DARK_PURPLE));
    }
}
