package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.crucible.gui;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible.DreamCell;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible.DreamZones;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class CrucibleMapDrawer {

    private static final ResourceLocation TEXTURE = GregECore.id("dynamic/dream_map");
    private static final int SIZE = DreamZones.SIZE;
    private static final int DASH = 4;

    private static DynamicTexture texture;
    private static CrucibleView shownView;
    private static int shownRevision;

    private CrucibleMapDrawer() {
    }

    static void drawMap(GuiGraphics graphics, CrucibleView view, double x, double y, double size) {
        if (texture == null) {
            texture = new DynamicTexture(SIZE, SIZE, false);
            Minecraft.getInstance().getTextureManager().register(TEXTURE, texture);
        }
        if (shownView != view || shownRevision != view.cellsRevision) {
            shownView = view;
            shownRevision = view.cellsRevision;
            paint(view, texture.getPixels());
            texture.upload();
        }
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x, y, 0);
        pose.scale((float) (size / SIZE), (float) (size / SIZE), 1);
        graphics.blit(TEXTURE, 0, 0, 0, 0, SIZE, SIZE, SIZE, SIZE);
        pose.popPose();
    }

    private static void paint(CrucibleView view, NativeImage image) {
        for (int cell = 0; cell < SIZE * SIZE; cell++) {
            image.setPixelRGBA(cell % SIZE, cell / SIZE, colorOf(view, cell));
        }
    }

    private static int colorOf(CrucibleView view, int cell) {
        double distance = Math.hypot(DreamZones.cellX(cell), DreamZones.cellY(cell));
        if (distance > DreamZones.RADIUS) {
            return 0xFF0A0405;
        }
        DreamCell kind = view.cell(cell);
        double noise = (DreamZones.mix(cell * 31L) >>> 56) / 255.0;
        double light = 0.88 + noise * (kind == DreamCell.HIDDEN ? 0.5 : 0.24);
        int color = kind.color;
        double ring = distance % DreamZones.RING_WIDTH;
        boolean onRing = ring < DreamZones.CELL * 0.6 || ring > DreamZones.RING_WIDTH - DreamZones.CELL * 0.6;
        int add = onRing && distance > DreamZones.CELL ? 22 : 0;
        int red = channel(FastColor.ARGB32.red(color), light, add);
        int green = channel(FastColor.ARGB32.green(color), light, add);
        int blue = channel(FastColor.ARGB32.blue(color), light, add + add / 3);
        return FastColor.ABGR32.color(255, blue, green, red);
    }

    private static int channel(int value, double light, int add) {
        return Mth.clamp((int) (value * light) + add, 0, 255);
    }

    static void drawLine(GuiGraphics graphics, double x1, double y1, double x2, double y2, int color) {
        drawSegment(graphics, x1, y1, x2, y2, 0, Math.hypot(x2 - x1, y2 - y1), color);
    }

    static void drawDashes(GuiGraphics graphics, double x1, double y1, double x2, double y2, int color) {
        double length = Math.min(Math.hypot(x2 - x1, y2 - y1), 600);
        double shift = Util.getMillis() / 60.0 % (DASH * 2);
        for (double start = shift - DASH * 2; start < length; start += DASH * 2) {
            drawSegment(graphics, x1, y1, x2, y2, Math.max(0, start), Math.min(length, start + DASH), color);
        }
    }

    private static void drawSegment(GuiGraphics graphics, double x1, double y1, double x2, double y2, double from, double to, int color) {
        if (to <= from) {
            return;
        }
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x1, y1, 0);
        pose.mulPose(Axis.ZP.rotation((float) Math.atan2(y2 - y1, x2 - x1)));
        pose.translate(from, -0.5, 0);
        pose.scale((float) (to - from), 1, 1);
        graphics.fill(0, 0, 1, 1, color);
        pose.popPose();
    }

    static void drawArrow(GuiGraphics graphics, double x, double y, double angle, int color) {
        double tipX = x + Math.cos(angle) * 5;
        double tipY = y + Math.sin(angle) * 5;
        drawLine(graphics, x - Math.cos(angle) * 5, y - Math.sin(angle) * 5, tipX, tipY, color);
        for (int side = -1; side <= 1; side += 2) {
            double wing = angle + Math.PI + side * 0.6;
            drawLine(graphics, tipX, tipY, tipX + Math.cos(wing) * 4, tipY + Math.sin(wing) * 4, color);
        }
    }

    static void drawCross(GuiGraphics graphics, double x, double y, int color) {
        drawLine(graphics, x - 3, y, x + 3, y, color);
        drawLine(graphics, x, y - 3, x, y + 3, color);
    }

    static void drawItem(GuiGraphics graphics, ItemStack item, double x, double y) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x - 6, y - 6, 0);
        pose.scale(0.75F, 0.75F, 0.75F);
        graphics.renderItem(item, 0, 0);
        pose.popPose();
    }

    static void drawMelt(GuiGraphics graphics, double x, double y, boolean hot) {
        double pulse = 0.5 + 0.5 * Math.sin(Util.getMillis() / 250.0);
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x, y, 200);
        pose.mulPose(Axis.ZP.rotationDegrees(45));
        if (hot) {
            graphics.fill(-4, -4, 4, 4, ((int) (60 + 90 * pulse) << 24) | 0xFF8A2A);
        }
        graphics.fill(-3, -3, 3, 3, 0xFF000000);
        graphics.fill(-2, -2, 2, 2, hot ? 0xFFFFF0B8 : 0xFF9A92B8);
        pose.popPose();
    }
}
