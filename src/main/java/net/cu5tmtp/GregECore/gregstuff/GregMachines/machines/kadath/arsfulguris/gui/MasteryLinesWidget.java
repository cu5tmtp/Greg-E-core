package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.gui;

import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.utils.Position;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.ArsFulguris;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.MasteryNode;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

public class MasteryLinesWidget extends Widget {

    private final ArsFulguris machine;

    public MasteryLinesWidget(ArsFulguris machine, int width, int height) {
        super(0, 0, width, height);
        this.machine = machine;
    }

    @Override
    public boolean isMouseOverElement(double mouseX, double mouseY) {
        return false;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void drawInBackground(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        Position origin = getPosition();
        int half = MasteryNodeWidget.SIZE / 2;
        for (MasteryNode node : MasteryNode.values()) {
            MasteryNode parent = node.parent();
            int fromX = origin.x + MasteryTreePage.nodeX(parent) + half;
            int fromY = origin.y + MasteryTreePage.nodeY(parent) + half;
            int toX = origin.x + MasteryTreePage.nodeX(node) + half;
            int toY = origin.y + MasteryTreePage.nodeY(node) + half;
            int midX = (fromX + toX) / 2;
            int color = machine.getMastery().owns(node) ? 0xFF000000 | node.branch.color : 0xFF3C3C46;
            line(graphics, fromX, fromY, midX, fromY, color);
            line(graphics, midX, fromY, midX, toY, color);
            line(graphics, midX, toY, toX, toY, color);
        }
    }

    @OnlyIn(Dist.CLIENT)
    private static void line(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color) {
        graphics.fill(Math.min(x1, x2) - 1, Math.min(y1, y2) - 1, Math.max(x1, x2) + 1, Math.max(y1, y2) + 1, color);
    }
}
