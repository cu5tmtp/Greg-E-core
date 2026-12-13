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
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.MasteryNode;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.MasteryState;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MasteryTreePage implements IFancyUIProvider {

    public static final int STEP = 34;
    public static final int MARGIN = 24;
    public static final int MAP_SIZE = 2 * (4 * STEP + MARGIN) + MasteryNodeWidget.SIZE;
    public static final int ROOT = (MAP_SIZE - MasteryNodeWidget.SIZE) / 2;

    private static final int WIDTH = 256;
    private static final int HEIGHT = 186;
    private static final int MAP_X = 4;
    private static final int MAP_Y = 28;
    private static final int MAP_WIDTH = WIDTH - 8;
    private static final int MAP_HEIGHT = HEIGHT - MAP_Y - 4;

    private final ArsFulguris machine;

    public MasteryTreePage(ArsFulguris machine) {
        this.machine = machine;
    }

    public static int nodeX(@Nullable MasteryNode node) {
        return node == null ? ROOT : ROOT + node.branch.dx * STEP * node.level;
    }

    public static int nodeY(@Nullable MasteryNode node) {
        return node == null ? ROOT : ROOT + node.branch.dy * STEP * node.level;
    }

    @Override
    public Widget createMainPage(FancyMachineUIWidget widget) {
        WidgetGroup group = new WidgetGroup(0, 0, WIDTH, HEIGHT);
        group.setBackground(GuiTextures.BACKGROUND_INVERSE);
        group.addWidget(new MasterySyncWidget(machine));

        MasteryState mastery = machine.getMastery();
        group.addWidget(new MasteryTextWidget(6, 5, 186, () -> Component.translatable("gregecore.ars_fulguris.points",
                String.valueOf(mastery.availablePoints())).withStyle(ChatFormatting.AQUA)));
        group.addWidget(new MasteryTextWidget(6, 16, 186, () -> Component.translatable("gregecore.ars_fulguris.tier_line",
                String.valueOf(mastery.currentTier()), String.valueOf(MasteryState.MAX_TIER),
                String.valueOf(mastery.highestTier())).withStyle(ChatFormatting.GOLD)));
        group.addWidget(new MasteryRespecButton(machine, WIDTH - 62, 5, 56, 18));

        DraggableScrollableWidgetGroup map = new MasteryViewportGroup(MAP_X, MAP_Y, MAP_WIDTH, MAP_HEIGHT);
        map.setDraggable(true);
        map.setBackground(new ColorRectTexture(0xFF0B0B12));
        map.addWidget(new MasteryLinesWidget(machine, MAP_SIZE));
        map.addWidget(new MasteryNodeWidget(machine, null, nodeX(null), nodeY(null)));
        for (MasteryNode node : MasteryNode.values()) {
            map.addWidget(new MasteryNodeWidget(machine, node, nodeX(node), nodeY(node)));
        }
        map.setScrollXOffset(ROOT + MasteryNodeWidget.SIZE / 2 - MAP_WIDTH / 2);
        map.setScrollYOffset(ROOT + MasteryNodeWidget.SIZE / 2 - MAP_HEIGHT / 2);
        group.addWidget(map);
        return group;
    }

    @Override
    public IGuiTexture getTabIcon() {
        return new ItemStackTexture(Items.NETHER_STAR);
    }

    @Override
    public Component getTitle() {
        return Component.translatable("gregecore.gui.ars_fulguris.tree");
    }

    @Override
    public boolean hasPlayerInventory() {
        return false;
    }

    @Override
    public List<Component> getTabTooltips() {
        return List.of(Component.translatable("gregecore.gui.ars_fulguris.tree"));
    }
}
