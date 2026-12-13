package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.gui;

import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.utils.Position;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.ArsFulguris;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.MasteryQuest;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.MasteryState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MasteryQuestRowWidget extends Widget {

    public static final int HEADER_HEIGHT = 14;
    public static final int ROW_HEIGHT = 26;

    private final ArsFulguris machine;
    @Nullable
    private final MasteryQuest quest;
    private final int tier;

    public MasteryQuestRowWidget(ArsFulguris machine, int tier, int x, int y, int width) {
        super(x, y, width, HEADER_HEIGHT);
        this.machine = machine;
        this.quest = null;
        this.tier = tier;
    }

    public MasteryQuestRowWidget(ArsFulguris machine, MasteryQuest quest, int x, int y, int width) {
        super(x, y, width, ROW_HEIGHT);
        this.machine = machine;
        this.quest = quest;
        this.tier = quest.tier;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void drawInBackground(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        Position position = getPosition();
        int x = position.x;
        int y = position.y;
        int width = getSize().width;
        MasteryState mastery = machine.getMastery();
        boolean unlocked = tier <= mastery.highestTier();

        if (quest == null) {
            graphics.fill(x, y + 1, x + width, y + HEADER_HEIGHT - 1, 0xFF1C1C26);
            Component title = unlocked
                    ? Component.translatable("gregecore.ars_fulguris.quest_tier", String.valueOf(tier))
                    : Component.translatable("gregecore.ars_fulguris.quest_tier_locked", String.valueOf(tier));
            MasteryTextWidget.drawFitted(graphics, title, x + 4, y + 3, width - 8, unlocked ? 0xFFD700 : 0x777777);
            return;
        }

        Font font = Minecraft.getInstance().font;
        long progress = mastery.progress(quest);
        boolean complete = mastery.isComplete(quest);
        int textColor = complete ? 0x55FF55 : unlocked ? 0xFFFFFF : 0x777777;

        Component reward = Component.literal("+" + quest.reward);
        int rewardWidth = font.width(reward);
        MasteryTextWidget.drawFitted(graphics, quest.description(), x + 4, y + 3, width - rewardWidth - 14, textColor);
        graphics.drawString(font, reward, x + width - rewardWidth - 4, y + 3, complete ? 0x55FF55 : 0xFFAA00, true);

        int barX = x + 4;
        int barY = y + 15;
        int barWidth = 140;
        graphics.fill(barX, barY, barX + barWidth, barY + 6, 0xFF2A2A33);
        if (unlocked) {
            double ratio = quest.target <= 0 ? 1 : Math.min(1.0, (double) progress / quest.target);
            int filled = (int) Math.round(barWidth * ratio);
            graphics.fill(barX, barY, barX + filled, barY + 6, complete ? 0xFF3FBF3F : 0xFF3F7FD0);
        }
        Component status = complete
                ? Component.translatable("gregecore.ars_fulguris.quest_done")
                : Component.literal(quest.progressText(progress));
        MasteryTextWidget.drawFitted(graphics, status, barX + barWidth + 6, barY - 1, width - barWidth - 14,
                complete ? 0x55FF55 : 0xAAAAAA);
        graphics.fill(x, y + ROW_HEIGHT - 1, x + width, y + ROW_HEIGHT, 0xFF1E1E26);
    }
}
