package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.gui;

import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.utils.Position;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.ArsFulguris;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.MasteryNode;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.MasteryState;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class MasteryNodeWidget extends Widget {

    public static final int SIZE = 22;

    private final ArsFulguris machine;
    @Nullable
    private final MasteryNode node;

    public MasteryNodeWidget(ArsFulguris machine, @Nullable MasteryNode node, int x, int y) {
        super(x, y, SIZE, SIZE);
        this.machine = machine;
        this.node = node;
    }

    private List<Component> tooltip() {
        MasteryState mastery = machine.getMastery();
        List<Component> lines = new ArrayList<>();
        if (node == null) {
            lines.add(Component.translatable("block.gregecore.ars_fulguris").withStyle(ChatFormatting.GOLD));
            lines.add(Component.translatable("gregecore.ars_fulguris.points",
                    String.valueOf(mastery.availablePoints())).withStyle(ChatFormatting.AQUA));
            lines.add(Component.translatable("gregecore.ars_fulguris.drag_hint").withStyle(ChatFormatting.GRAY));
            return lines;
        }
        lines.add(node.title().copy().withStyle(style -> style.withColor(node.branch.color)));
        lines.add(node.effect().copy().withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("gregecore.ars_fulguris.cost", String.valueOf(node.cost)).withStyle(ChatFormatting.GOLD));
        lines.add(switch (mastery.status(node)) {
            case OWNED -> Component.translatable("gregecore.ars_fulguris.status.owned").withStyle(ChatFormatting.GREEN);
            case AVAILABLE -> Component.translatable("gregecore.ars_fulguris.status.available").withStyle(ChatFormatting.YELLOW);
            case TOO_EXPENSIVE -> Component.translatable("gregecore.ars_fulguris.status.too_expensive").withStyle(ChatFormatting.RED);
            case LOCKED -> Component.translatable("gregecore.ars_fulguris.status.locked").withStyle(ChatFormatting.DARK_GRAY);
        });
        return lines;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void drawInBackground(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        Position position = getPosition();
        int x = position.x;
        int y = position.y;
        MasteryState.NodeStatus status = node == null ? MasteryState.NodeStatus.OWNED : machine.getMastery().status(node);
        int color = node == null ? 0xFFD700 : node.branch.color;
        int border = switch (status) {
            case OWNED -> 0xFF000000 | color;
            case AVAILABLE -> 0xFFFFFFFF;
            case TOO_EXPENSIVE -> 0xFF8A8A96;
            case LOCKED -> 0xFF3C3C46;
        };
        graphics.fill(x, y, x + SIZE, y + SIZE, border);
        graphics.fill(x + 1, y + 1, x + SIZE - 1, y + SIZE - 1, 0xFF15151C);
        if (status == MasteryState.NodeStatus.OWNED) {
            graphics.fill(x + 1, y + 1, x + SIZE - 1, y + SIZE - 1, 0x50000000 | color);
        }
        ItemStack icon = node == null ? new ItemStack(ArsFulguris.ARS_FULGURIS.getItem()) : node.icon();
        graphics.renderItem(icon, x + 3, y + 3);
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 200);
        if (status == MasteryState.NodeStatus.LOCKED) {
            graphics.fill(x + 1, y + 1, x + SIZE - 1, y + SIZE - 1, 0xB0000000);
        } else if (status == MasteryState.NodeStatus.TOO_EXPENSIVE) {
            graphics.fill(x + 1, y + 1, x + SIZE - 1, y + SIZE - 1, 0x70000000);
        }
        if (isMouseOverElement(mouseX, mouseY)) {
            graphics.fill(x + 1, y + 1, x + SIZE - 1, y + SIZE - 1, 0x30FFFFFF);
        }
        graphics.pose().popPose();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void drawInForeground(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        if (isMouseOverElement(mouseX, mouseY) && gui != null && gui.getModularUIGui() != null) {
            gui.getModularUIGui().setHoverTooltip(tooltip(), ItemStack.EMPTY, null, null);
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!isMouseOverElement(mouseX, mouseY) || node == null || button != 0) {
            return false;
        }
        if (machine.getMastery().status(node) != MasteryState.NodeStatus.AVAILABLE) {
            return false;
        }
        writeClientAction(0, buffer -> buffer.writeVarInt(node.ordinal()));
        playButtonClickSound();
        return true;
    }

    @Override
    public void handleClientAction(int id, FriendlyByteBuf buffer) {
        if (id == 0) {
            int ordinal = buffer.readVarInt();
            if (node != null && ordinal == node.ordinal()) {
                machine.purchase(node);
            }
        } else {
            super.handleClientAction(id, buffer);
        }
    }
}
