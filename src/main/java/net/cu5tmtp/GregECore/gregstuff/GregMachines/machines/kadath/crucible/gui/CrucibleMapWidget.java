package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.crucible.gui;

import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.utils.Position;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.crucible.DreamersCrucible;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible.DreamCell;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible.DreamMelt;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible.DreamZones;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class CrucibleMapWidget extends Widget {

    private static final double MIN_ZOOM = 1;
    private static final double MAX_ZOOM = 12;
    private static final double START_ZOOM = 2.5;
    private static final double ZOOM_STEP = 1.25;
    private static final double HINT_SPREAD = Math.toRadians(20);

    private final DreamersCrucible machine;
    private final CrucibleView view;
    private double zoom = START_ZOOM;
    private double centerX;
    private double centerY;
    private boolean following = true;
    private boolean dragging;

    public CrucibleMapWidget(DreamersCrucible machine, CrucibleView view, int x, int y, int size) {
        super(x, y, size, size);
        this.machine = machine;
        this.view = view;
    }

    private double scale() {
        return getSize().width / (2.0 * DreamZones.RADIUS) * zoom;
    }

    private double screenX(double x) {
        return getPosition().x + getSize().width / 2.0 + (x - centerX) * scale();
    }

    private double screenY(double y) {
        return getPosition().y + getSize().height / 2.0 + (y - centerY) * scale();
    }

    private double mapX(double screenX) {
        return centerX + (screenX - getPosition().x - getSize().width / 2.0) / scale();
    }

    private double mapY(double screenY) {
        return centerY + (screenY - getPosition().y - getSize().height / 2.0) / scale();
    }

    private void moveTo(double x, double y) {
        double limit = DreamZones.RADIUS * (1 - 1 / zoom);
        centerX = Mth.clamp(x, -limit, limit);
        centerY = Mth.clamp(y, -limit, limit);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void drawInBackground(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        if (!isMouseDown(0)) {
            dragging = false;
        }
        if (following) {
            moveTo(view.melt.x(), view.melt.y());
        }
        Position position = getPosition();
        int size = getSize().width;
        graphics.fill(position.x - 1, position.y - 1, position.x + size + 1, position.y + size + 1, 0xFF6B5AA8);
        graphics.fill(position.x, position.y, position.x + size, position.y + size, 0xFF05040A);
        graphics.enableScissor(position.x, position.y, position.x + size, position.y + size);
        CrucibleMapDrawer.drawMap(graphics, view, screenX(-DreamZones.RADIUS), screenY(-DreamZones.RADIUS),
                2 * DreamZones.RADIUS * scale());
        drawHint(graphics);
        drawTrail(graphics);
        drawPreview(graphics);
        CrucibleMapDrawer.drawCross(graphics, screenX(0), screenY(0), 0xFFB9AEE6);
        for (CrucibleView.Alloy alloy : view.alloys) {
            CrucibleMapDrawer.drawItem(graphics, alloy.item(), screenX(alloy.x()), screenY(alloy.y()));
        }
        CrucibleMapDrawer.drawMelt(graphics, screenX(view.melt.x()), screenY(view.melt.y()), !view.melt.isEmpty());
        graphics.disableScissor();
    }

    @OnlyIn(Dist.CLIENT)
    private void drawHint(GuiGraphics graphics) {
        if (view.hint == null) {
            return;
        }
        double x = screenX(view.hint.x());
        double y = screenY(view.hint.y());
        double length = getSize().width * 2.0;
        for (int side = -1; side <= 1; side += 2) {
            double angle = view.hint.angle() + HINT_SPREAD * side;
            CrucibleMapDrawer.drawDashes(graphics, x, y, x + Math.cos(angle) * length, y + Math.sin(angle) * length, 0xB0FFE27A);
        }
    }

    @OnlyIn(Dist.CLIENT)
    private void drawTrail(GuiGraphics graphics) {
        if (view.melt.isEmpty()) {
            return;
        }
        int[] trail = view.melt.trail();
        double lastX = 0;
        double lastY = 0;
        for (int i = 0; i + 1 < trail.length; i += 2) {
            CrucibleMapDrawer.drawLine(graphics, screenX(lastX), screenY(lastY), screenX(trail[i]), screenY(trail[i + 1]), 0xFFFFC46B);
            lastX = trail[i];
            lastY = trail[i + 1];
        }
        CrucibleMapDrawer.drawLine(graphics, screenX(lastX), screenY(lastY), screenX(view.melt.x()), screenY(view.melt.y()), 0xFFFFC46B);
    }

    @OnlyIn(Dist.CLIENT)
    private void drawPreview(GuiGraphics graphics) {
        double length = machine.getAmount() * DreamMelt.UNITS_PER_MB;
        for (int ladle = 0; ladle < DreamersCrucible.LADLES; ladle++) {
            CrucibleView.Metal metal = view.metalIn(ladle);
            if (metal != null && metal.angle() != null) {
                double x = view.melt.x() + Math.cos(metal.angle()) * length;
                double y = view.melt.y() + Math.sin(metal.angle()) * length;
                CrucibleMapDrawer.drawDashes(graphics, screenX(view.melt.x()), screenY(view.melt.y()), screenX(x), screenY(y),
                        0xFF000000 | metal.color());
            }
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void drawInForeground(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        if (dragging || !isMouseOverElement(mouseX, mouseY) || gui == null || gui.getModularUIGui() == null) {
            return;
        }
        double x = mapX(mouseX);
        double y = mapY(mouseY);
        List<Component> lines = new ArrayList<>();
        for (CrucibleView.Alloy alloy : view.alloys) {
            if (Math.hypot(screenX(alloy.x()) - mouseX, screenY(alloy.y()) - mouseY) <= 8) {
                lines.add(alloy.item().getHoverName().copy().withStyle(ChatFormatting.GOLD));
            }
        }
        int index = DreamZones.cellIndex(x, y);
        if (lines.isEmpty() && index >= 0 && DreamZones.isInside(x, y)) {
            DreamCell cell = view.cell(index);
            lines.add(cell.title().copy().withStyle(cell == DreamCell.HIDDEN ? ChatFormatting.GRAY : ChatFormatting.WHITE));
            if (cell != DreamCell.HIDDEN) {
                lines.add(cell.info().copy().withStyle(ChatFormatting.GRAY));
            }
        }
        if (!lines.isEmpty()) {
            lines.add(Component.translatable("gregecore.gui.dreamers_crucible.map").withStyle(ChatFormatting.DARK_GRAY));
            gui.getModularUIGui().setHoverTooltip(lines, ItemStack.EMPTY, null, null);
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public boolean mouseWheelMove(double mouseX, double mouseY, double wheelDelta) {
        if (!isMouseOverElement(mouseX, mouseY)) {
            return false;
        }
        double x = mapX(mouseX);
        double y = mapY(mouseY);
        zoom = Mth.clamp(wheelDelta > 0 ? zoom * ZOOM_STEP : zoom / ZOOM_STEP, MIN_ZOOM, MAX_ZOOM);
        if (!following) {
            moveTo(centerX + x - mapX(mouseX), centerY + y - mapY(mouseY));
        }
        return true;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!isMouseOverElement(mouseX, mouseY)) {
            return false;
        }
        if (button == 0) {
            dragging = true;
        } else {
            following = true;
        }
        return true;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (!dragging) {
            return false;
        }
        following = false;
        moveTo(centerX - dragX / scale(), centerY - dragY / scale());
        return true;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        boolean wasDragging = dragging;
        dragging = false;
        return wasDragging;
    }
}
