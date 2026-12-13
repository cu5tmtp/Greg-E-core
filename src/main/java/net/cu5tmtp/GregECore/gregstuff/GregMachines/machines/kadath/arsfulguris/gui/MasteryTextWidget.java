package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.gui;

import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.utils.Position;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class MasteryTextWidget extends Widget {

    private final Supplier<Component> text;

    public MasteryTextWidget(int x, int y, int width, Supplier<Component> text) {
        super(x, y, width, 10);
        this.text = text;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void drawInBackground(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        Position position = getPosition();
        drawFitted(graphics, text.get(), position.x, position.y + 1, getSize().width, 0xFFFFFF);
    }

    @OnlyIn(Dist.CLIENT)
    public static void drawFitted(GuiGraphics graphics, Component component, int x, int y, int maxWidth, int color) {
        Font font = Minecraft.getInstance().font;
        int width = font.width(component);
        if (width <= maxWidth || width <= 0) {
            graphics.drawString(font, component, x, y, color, true);
            return;
        }
        float scale = (float) maxWidth / width;
        graphics.pose().pushPose();
        graphics.pose().translate(x, y + (font.lineHeight * (1 - scale)) / 2f, 0);
        graphics.pose().scale(scale, scale, 1);
        graphics.drawString(font, component, 0, 0, color, true);
        graphics.pose().popPose();
    }
}
