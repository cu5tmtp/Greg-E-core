package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.gui;

import com.lowdragmc.lowdraglib.gui.widget.DraggableScrollableWidgetGroup;
import com.lowdragmc.lowdraglib.utils.Position;
import com.lowdragmc.lowdraglib.utils.Size;

public class MasteryViewportGroup extends DraggableScrollableWidgetGroup {

    public MasteryViewportGroup(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    @Override
    public boolean isMouseOverElement(double mouseX, double mouseY) {
        Position position = getPosition();
        Size size = getSize();
        return isMouseOver(position.x, position.y, size.width, size.height, mouseX, mouseY);
    }
}
