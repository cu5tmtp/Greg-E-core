package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.misc;

import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import net.minecraft.network.FriendlyByteBuf;

public class MarkedPage extends WidgetGroup {

    private final int marker;
    private boolean shown;

    public MarkedPage(String name, int width, int height) {
        super(0, 0, width, height);
        this.marker = name.hashCode();
    }

    @Override
    public void writeInitialData(FriendlyByteBuf buffer) {
        buffer.writeInt(marker);
        super.writeInitialData(buffer);
    }

    @Override
    public void readInitialData(FriendlyByteBuf buffer) {
        if (buffer.readableBytes() >= Integer.BYTES && buffer.readInt() == marker) {
            super.readInitialData(buffer);
        }
    }

    @Override
    public void updateScreen() {
        shown = true;
        super.updateScreen();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return shown && super.mouseClicked(mouseX, mouseY, button);
    }
}
