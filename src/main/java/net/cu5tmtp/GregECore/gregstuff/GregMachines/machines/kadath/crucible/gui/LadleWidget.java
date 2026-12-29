package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.crucible.gui;

import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.utils.Position;
import com.lowdragmc.lowdraglib.utils.Size;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.crucible.DreamersCrucible;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class LadleWidget extends Widget {

    private final DreamersCrucible machine;
    private final CrucibleView view;
    private final int ladle;

    public LadleWidget(DreamersCrucible machine, CrucibleView view, int ladle, int x, int y, int width, int height) {
        super(x, y, width, height);
        this.machine = machine;
        this.view = view;
        this.ladle = ladle;
    }

    private static Component metalName(CrucibleView.Metal metal) {
        ResourceLocation id = ResourceLocation.tryParse(metal.id());
        Fluid fluid = id == null ? null : ForgeRegistries.FLUIDS.getValue(id);
        return fluid == null ? Component.literal(metal.id()) : new FluidStack(fluid, 1).getDisplayName();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void drawInBackground(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        Position position = getPosition();
        Size size = getSize();
        int x = position.x;
        int y = position.y;
        GuiTextures.VANILLA_BUTTON.draw(graphics, mouseX, mouseY, x, y, size.width, size.height);
        CrucibleView.Metal metal = view.metalIn(ladle);
        if (metal == null) {
            return;
        }
        graphics.fill(x + 3, y + 3, x + 13, y + size.height - 3, 0xFF000000);
        graphics.fill(x + 4, y + 4, x + 12, y + size.height - 4, 0xFF000000 | metal.color());
        Font font = Minecraft.getInstance().font;
        String name = font.plainSubstrByWidth(metalName(metal).getString(), size.width - 32);
        graphics.drawString(font, name, x + 16, y + (size.height - 8) / 2, view.pouring == ladle ? 0xFF9A40 : 0xFFFFFF);
        double centerX = x + size.width - 9;
        double centerY = y + size.height / 2.0;
        if (metal.angle() == null) {
            graphics.drawString(font, "?", (int) centerX - 2, (int) centerY - 4, 0xFFB9AEE6);
        } else {
            CrucibleMapDrawer.drawArrow(graphics, centerX, centerY, metal.angle(), 0xFFFFFFFF);
        }
        if (isMouseOverElement(mouseX, mouseY)) {
            graphics.fill(x, y, x + size.width, y + size.height, 0x30FFFFFF);
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void drawInForeground(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        CrucibleView.Metal metal = view.metalIn(ladle);
        if (metal != null && isMouseOverElement(mouseX, mouseY) && gui != null && gui.getModularUIGui() != null) {
            gui.getModularUIGui().setHoverTooltip(List.of(metalName(metal),
                    Component.translatable("gregecore.gui.dreamers_crucible.change_metal").withStyle(ChatFormatting.GRAY),
                    Component.translatable(metal.angle() == null ? "gregecore.gui.dreamers_crucible.unknown_direction" :
                            "gregecore.gui.dreamers_crucible.direction").withStyle(ChatFormatting.LIGHT_PURPLE)), ItemStack.EMPTY, null, null);
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!isMouseOverElement(mouseX, mouseY) || button > 1) {
            return false;
        }
        writeClientAction(0, buffer -> buffer.writeBoolean(button == 0));
        playButtonClickSound();
        return true;
    }

    @Override
    public void handleClientAction(int id, FriendlyByteBuf buffer) {
        if (id == 0) {
            machine.changeMetal(ladle, buffer.readBoolean() ? 1 : -1);
        } else {
            super.handleClientAction(id, buffer);
        }
    }
}
