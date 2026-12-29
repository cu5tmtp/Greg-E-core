package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.crucible.gui;

import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.fancy.FancyMachineUIWidget;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyUIProvider;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ItemStackTexture;
import com.lowdragmc.lowdraglib.gui.widget.ComponentPanelWidget;
import com.lowdragmc.lowdraglib.gui.widget.DraggableScrollableWidgetGroup;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.crucible.DreamersCrucible;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible.DreamAlloy;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible.DreamLayout;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible.DreamMap;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.misc.MarkedPage;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

public class JournalPage implements IFancyUIProvider {

    private static final int WIDTH = 230;
    private static final int HEIGHT = 170;

    private final DreamersCrucible machine;

    public JournalPage(DreamersCrucible machine) {
        this.machine = machine;
    }

    @Override
    public Widget createMainPage(FancyMachineUIWidget widget) {
        boolean client = machine.getLevel() != null && machine.getLevel().isClientSide;
        WidgetGroup group = new MarkedPage("dreamers_crucible_journal", WIDTH, HEIGHT);
        group.addWidget(new DraggableScrollableWidgetGroup(4, 4, WIDTH - 8, HEIGHT - 8).setBackground(machine.getScreenTexture())
                .addWidget(new ComponentPanelWidget(4, 5, this::addText)
                        .textSupplier(client ? null : this::addText)
                        .setMaxWidthLimit(WIDTH - 20)));
        group.setBackground(GuiTextures.BACKGROUND_INVERSE);
        return group;
    }

    private void addText(List<Component> text) {
        if (!(machine.getLevel() instanceof ServerLevel level)) {
            return;
        }
        DreamMap map = DreamMap.get(level);
        DreamLayout layout = map.getLayout(level);
        long found = layout.alloys().stream().filter(alloy -> map.isDiscovered(alloy.id())).count();
        text.add(Component.translatable("gregecore.dreamers_crucible.journal.found",
                String.valueOf(found), String.valueOf(layout.alloys().size())).withStyle(ChatFormatting.AQUA));
        text.add(Component.empty());
        for (DreamAlloy alloy : layout.alloys()) {
            text.add(map.isDiscovered(alloy.id()) ? alloy.item().getHoverName().copy().withStyle(ChatFormatting.GOLD) :
                    Component.translatable("gregecore.dreamers_crucible.journal.unknown", String.valueOf(alloy.ring()))
                            .withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    @Override
    public IGuiTexture getTabIcon() {
        return new ItemStackTexture(new ItemStack(Items.WRITABLE_BOOK));
    }

    @Override
    public Component getTitle() {
        return Component.translatable("gregecore.dreamers_crucible.journal.title");
    }

    @Override
    public boolean hasPlayerInventory() {
        return false;
    }

    @Override
    public List<Component> getTabTooltips() {
        return List.of(getTitle());
    }
}
