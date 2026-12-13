package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.gui;

import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.fancy.FancyMachineUIWidget;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyUIProvider;
import com.lowdragmc.lowdraglib.gui.texture.ColorRectTexture;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ItemStackTexture;
import com.lowdragmc.lowdraglib.gui.widget.DraggableScrollableWidgetGroup;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.ArsFulguris;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.MasteryQuest;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.MasteryState;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;

import java.util.List;

public class MasteryQuestPage implements IFancyUIProvider {

    private static final int WIDTH = 256;
    private static final int HEIGHT = 186;
    private static final int LIST_Y = 20;
    private static final int BAR_WIDTH = 4;

    private final ArsFulguris machine;

    public MasteryQuestPage(ArsFulguris machine) {
        this.machine = machine;
    }

    @Override
    public Widget createMainPage(FancyMachineUIWidget widget) {
        WidgetGroup group = new WidgetGroup(0, 0, WIDTH, HEIGHT);
        group.setBackground(GuiTextures.BACKGROUND_INVERSE);
        group.addWidget(new MasterySyncWidget(machine));

        MasteryState mastery = machine.getMastery();
        group.addWidget(new MasteryTextWidget(6, 6, WIDTH - 12, () -> Component.translatable("gregecore.ars_fulguris.quest_summary",
                String.valueOf(mastery.completedQuests()), String.valueOf(mastery.unlockedQuests()),
                String.valueOf(mastery.earnedPoints())).withStyle(ChatFormatting.AQUA)));

        int listWidth = WIDTH - 8;
        DraggableScrollableWidgetGroup list = new MasteryViewportGroup(4, LIST_Y, listWidth, HEIGHT - LIST_Y - 4);
        list.setDraggable(true);
        list.setBackground(new ColorRectTexture(0xFF0B0B12));
        list.setYScrollBarWidth(BAR_WIDTH);
        list.setYBarStyle(new ColorRectTexture(0xFF1C1C26), new ColorRectTexture(0xFF8888AA));

        int rowWidth = listWidth - BAR_WIDTH - 2;
        int y = 0;
        for (int tier = 0; tier <= MasteryState.MAX_TIER; tier++) {
            list.addWidget(new MasteryQuestRowWidget(machine, tier, 0, y, rowWidth));
            y += MasteryQuestRowWidget.HEADER_HEIGHT;
            for (MasteryQuest quest : MasteryQuest.values()) {
                if (quest.tier == tier) {
                    list.addWidget(new MasteryQuestRowWidget(machine, quest, 0, y, rowWidth));
                    y += MasteryQuestRowWidget.ROW_HEIGHT;
                }
            }
        }
        group.addWidget(list);
        return group;
    }

    @Override
    public IGuiTexture getTabIcon() {
        return new ItemStackTexture(Items.WRITABLE_BOOK);
    }

    @Override
    public Component getTitle() {
        return Component.translatable("gregecore.gui.ars_fulguris.quests");
    }

    @Override
    public boolean hasPlayerInventory() {
        return false;
    }

    @Override
    public List<Component> getTabTooltips() {
        return List.of(Component.translatable("gregecore.gui.ars_fulguris.quests"));
    }
}
