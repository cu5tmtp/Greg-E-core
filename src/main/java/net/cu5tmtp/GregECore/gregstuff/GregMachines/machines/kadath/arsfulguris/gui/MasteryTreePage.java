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
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.misc.MarkedPage;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class MasteryTreePage implements IFancyUIProvider {

    public static final int COLUMN = 40;
    public static final int ROW = 26;
    public static final int MARGIN = 16;

    private static final Map<MasteryNode, Integer> DEPTH = new EnumMap<>(MasteryNode.class);
    private static final Map<MasteryNode, Float> ROWS = new EnumMap<>(MasteryNode.class);
    private static final float ROOT_ROW;
    private static final int MAX_DEPTH;
    private static final int LEAVES;
    public static final int MAP_WIDTH_TOTAL;
    public static final int MAP_HEIGHT_TOTAL;

    static {
        int[] leaves = {0};
        ROOT_ROW = layout(null, 0, leaves);
        LEAVES = leaves[0];
        int maxDepth = 0;
        for (int depth : DEPTH.values()) {
            maxDepth = Math.max(maxDepth, depth);
        }
        MAX_DEPTH = maxDepth;
        MAP_WIDTH_TOTAL = 2 * MARGIN + MAX_DEPTH * COLUMN + MasteryNodeWidget.SIZE;
        MAP_HEIGHT_TOTAL = 2 * MARGIN + Math.max(0, LEAVES - 1) * ROW + MasteryNodeWidget.SIZE;
    }

    private static float layout(@Nullable MasteryNode node, int depth, int[] leaves) {
        List<MasteryNode> children = MasteryNode.childrenOf(node);
        float row;
        if (children.isEmpty()) {
            row = leaves[0]++;
        } else {
            float total = 0;
            for (MasteryNode child : children) {
                total += layout(child, depth + 1, leaves);
            }
            row = total / children.size();
        }
        if (node != null) {
            DEPTH.put(node, depth);
            ROWS.put(node, row);
        }
        return row;
    }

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
        return MARGIN + (node == null ? 0 : DEPTH.get(node)) * COLUMN;
    }

    public static int nodeY(@Nullable MasteryNode node) {
        return MARGIN + Math.round((node == null ? ROOT_ROW : ROWS.get(node)) * ROW);
    }

    @Override
    public Widget createMainPage(FancyMachineUIWidget widget) {
        WidgetGroup group = new MarkedPage("mastery_tree", WIDTH, HEIGHT);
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
        map.addWidget(new MasteryLinesWidget(machine, MAP_WIDTH_TOTAL, MAP_HEIGHT_TOTAL));
        map.addWidget(new MasteryNodeWidget(machine, null, nodeX(null), nodeY(null)));
        for (MasteryNode node : MasteryNode.values()) {
            map.addWidget(new MasteryNodeWidget(machine, node, nodeX(node), nodeY(node)));
        }
        map.setScrollXOffset(0);
        map.setScrollYOffset(Math.max(0, nodeY(null) + MasteryNodeWidget.SIZE / 2 - MAP_HEIGHT / 2));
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
