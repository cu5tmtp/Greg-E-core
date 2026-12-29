package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.crucible.gui;

import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.fancy.FancyMachineUIWidget;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyUIProvider;
import com.gregtechceu.gtceu.utils.FormattingUtil;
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
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible.DreamMelt;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible.DreamMetal;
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
        if (machine.hasMelt()) {
            text.add(Component.translatable("gregecore.dreamers_crucible.journal.current").withStyle(ChatFormatting.LIGHT_PURPLE));
            addSteps(text, layout, machine.getMelt().steps());
            text.add(Component.empty());
        }
        long found = layout.alloys().stream().filter(alloy -> map.isDiscovered(alloy.id())).count();
        text.add(Component.translatable("gregecore.dreamers_crucible.journal.found",
                String.valueOf(found), String.valueOf(layout.alloys().size())).withStyle(ChatFormatting.AQUA));
        for (DreamAlloy alloy : layout.alloys()) {
            text.add(Component.empty());
            if (!map.isDiscovered(alloy.id())) {
                text.add(Component.translatable("gregecore.dreamers_crucible.journal.unknown", String.valueOf(alloy.ring()))
                        .withStyle(ChatFormatting.DARK_GRAY));
                continue;
            }
            List<DreamMelt.Step> steps = map.getSteps(alloy.id());
            text.add(Component.translatable("gregecore.dreamers_crucible.journal.alloy", alloy.item().getHoverName(),
                    FormattingUtil.formatNumbers(DreamMap.amountOf(steps))).withStyle(ChatFormatting.GOLD));
            if (steps.isEmpty()) {
                text.add(Component.translatable("gregecore.dreamers_crucible.journal.lost").withStyle(ChatFormatting.GRAY));
            }
            addSteps(text, layout, steps);
        }
    }

    private static void addSteps(List<Component> text, DreamLayout layout, List<DreamMelt.Step> steps) {
        int number = 1;
        for (DreamMelt.Step step : steps) {
            DreamMetal metal = layout.metal(step.metal());
            Component name = metal == null ? Component.literal(step.metal()) : DreamersCrucible.metalName(metal);
            text.add(Component.translatable("gregecore.dreamers_crucible.journal.step", String.valueOf(number++), name,
                    FormattingUtil.formatNumbers(step.amount())).withStyle(ChatFormatting.WHITE));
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
