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

    public MasteryLinesWidget(ArsFulguris machine, int size) {
        super(0, 0, size, size);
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
            MasteryNode previous = node.previous();
            int fromX = origin.x + MasteryTreePage.nodeX(previous) + half;
            int fromY = origin.y + MasteryTreePage.nodeY(previous) + half;
            int toX = origin.x + MasteryTreePage.nodeX(node) + half;
            int toY = origin.y + MasteryTreePage.nodeY(node) + half;
            int color = machine.getMastery().owns(node) ? 0xFF000000 | node.branch.color : 0xFF3C3C46;
            graphics.fill(Math.min(fromX, toX) - 1, Math.min(fromY, toY) - 1,
                    Math.max(fromX, toX) + 1, Math.max(fromY, toY) + 1, color);
        }
    }
}
