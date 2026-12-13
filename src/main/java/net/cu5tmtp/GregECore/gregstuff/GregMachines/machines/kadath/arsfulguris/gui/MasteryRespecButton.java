package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.gui;

import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.utils.Position;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.ArsFulguris;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class MasteryRespecButton extends Widget {

    private final ArsFulguris machine;

    public MasteryRespecButton(ArsFulguris machine, int x, int y, int width, int height) {
        super(x, y, width, height);
        this.machine = machine;
    }

    private boolean canRespec() {
        return machine.getMastery().spentPoints() > 0;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void drawInBackground(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        Position position = getPosition();
        int width = getSize().width;
        int height = getSize().height;
        GuiTextures.BUTTON.draw(graphics, mouseX, mouseY, position.x, position.y, width, height);
        boolean enabled = canRespec();
        if (enabled && isMouseOverElement(mouseX, mouseY)) {
            graphics.fill(position.x + 1, position.y + 1, position.x + width - 1, position.y + height - 1, 0x40FFFFFF);
        }
        Font font = Minecraft.getInstance().font;
        Component label = Component.translatable("gregecore.gui.ars_fulguris.respec");
        graphics.drawString(font, label, position.x + (width - font.width(label)) / 2,
                position.y + (height - font.lineHeight) / 2 + 1, enabled ? 0xFFFFFF : 0x777777, enabled);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void drawInForeground(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        if (isMouseOverElement(mouseX, mouseY) && gui != null && gui.getModularUIGui() != null) {
            Component line = canRespec()
                    ? Component.translatable("gregecore.gui.ars_fulguris.respec.tooltip",
                    String.valueOf(machine.getMastery().spentPoints())).withStyle(ChatFormatting.GRAY)
                    : Component.translatable("gregecore.gui.ars_fulguris.respec.nothing").withStyle(ChatFormatting.DARK_GRAY);
            gui.getModularUIGui().setHoverTooltip(List.of(line), ItemStack.EMPTY, null, null);
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!isMouseOverElement(mouseX, mouseY) || button != 0) {
            return false;
        }
        writeClientAction(0, buffer -> {});
        playButtonClickSound();
        return true;
    }

    @Override
    public void handleClientAction(int id, FriendlyByteBuf buffer) {
        if (id != 0) {
            super.handleClientAction(id, buffer);
            return;
        }
        int refunded = machine.respec();
        if (gui != null && gui.entityPlayer != null) {
            Component message = refunded > 0
                    ? Component.translatable("gregecore.ars_fulguris.respec.done", String.valueOf(refunded)).withStyle(ChatFormatting.AQUA)
                    : Component.translatable("gregecore.gui.ars_fulguris.respec.nothing").withStyle(ChatFormatting.GRAY);
            gui.entityPlayer.displayClientMessage(message, true);
        }
    }
}
