package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.solar.gui;

import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.fancy.ConfiguratorPanel;
import com.gregtechceu.gtceu.api.gui.fancy.FancyMachineUIWidget;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyUIProvider;
import com.gregtechceu.gtceu.api.gui.widget.SlotWidget;
import com.lowdragmc.lowdraglib.gui.texture.GuiTextureGroup;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ItemStackTexture;
import com.lowdragmc.lowdraglib.gui.texture.ResourceTexture;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.ComponentPanelWidget;
import com.lowdragmc.lowdraglib.gui.widget.DraggableScrollableWidgetGroup;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.TextFieldWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.solar.SolarDrill;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.misc.GregEGUITextures;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.misc.MarkedPage;
import net.cu5tmtp.GregECore.item.ModItems;
import net.cu5tmtp.GregECore.item.SolarDrillPartItem;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntSupplier;

public class SolarDrillPage implements IFancyUIProvider {

    private static final int WIDTH = 280;
    private static final int HEIGHT = 126;

    private final SolarDrill machine;

    public SolarDrillPage(SolarDrill machine) {
        this.machine = machine;
    }

    @Override
    public Widget createMainPage(FancyMachineUIWidget widget) {
        machine.clearClientSlots();
        WidgetGroup group = new MarkedPage("solar_drill", WIDTH, HEIGHT);
        addPartSlot(group, SolarDrill.HEAD_SLOT, 8, "gregecore.gui.solar_drill.head", GregEGUITextures.DRILL_HEAD_SLOT);
        addPartSlot(group, SolarDrill.CORE_SLOT, 100, "gregecore.gui.solar_drill.core", GregEGUITextures.DRILL_CORE_SLOT);
        addPartSlot(group, SolarDrill.COOLING_SLOT, 184, "gregecore.gui.solar_drill.cooling", GregEGUITextures.COOLING_PIPES_SLOT);
        addTextPanel(group, 28, 26).addWidget(createText(4, WIDTH - 20, machine::addStatusText));

        boolean[] cleared = {false};
        group.addWidget(new LabelWidget(8, 62, "gregecore.gui.solar_drill.rpm"));
        addRpmButton(group, cleared, 243, 58, 30, "MAX", machine::getRpmLimit);
        addRpmButton(group, cleared, 32, 58, 36, "-1000", () -> machine.getTargetRpm() - 1000);
        addRpmButton(group, cleared, 71, 58, 30, "-100", () -> machine.getTargetRpm() - 100);
        group.addWidget(new TextFieldWidget(104, 58, 64, 16,
                () -> cleared[0] ? "" : String.valueOf(machine.getTargetRpm()),
                text -> {
                    cleared[0] = text.isEmpty();
                    if (!cleared[0]) {
                        machine.setTargetRpm(Integer.parseInt(text));
                    }
                })
                .setValidator(this::validateRpm));
        addRpmButton(group, cleared, 171, 58, 30, "+100", () -> machine.getTargetRpm() + 100);
        addRpmButton(group, cleared, 204, 58, 36, "+1000", () -> machine.getTargetRpm() + 1000);

        addTextPanel(group, 78, HEIGHT - 82)
                .addWidget(createText(4, 106, machine::addSpeedText))
                .addWidget(createText(112, 156, machine::addUsageText));
        group.setBackground(GuiTextures.BACKGROUND_INVERSE);
        return group;
    }

    private WidgetGroup addTextPanel(WidgetGroup group, int y, int height) {
        DraggableScrollableWidgetGroup panel = new DraggableScrollableWidgetGroup(4, y, WIDTH - 8, height)
                .setBackground(machine.getScreenTexture());
        group.addWidget(panel);
        return panel;
    }

    private ComponentPanelWidget createText(int x, int width, Consumer<List<Component>> text) {
        boolean client = machine.getLevel() != null && machine.getLevel().isClientSide;
        return new ComponentPanelWidget(x, 4, text)
                .textSupplier(client ? null : text)
                .setMaxWidthLimit(width);
    }

    private void addPartSlot(WidgetGroup group, int slot, int x, String name, ResourceTexture ghost) {
        group.addWidget(new LabelWidget(x + 22, 11, name));
        group.addWidget(new SlotWidget(machine.getPartSlots(), slot, x, 7) {
            @Override
            public boolean canTakeStack(Player player) {
                return !machine.recipeLogic.isWorking() && super.canTakeStack(player);
            }
        }.setBackgroundTexture(new GuiTextureGroup(GuiTextures.SLOT, ghost)));
    }

    private String validateRpm(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        try {
            return String.valueOf(Mth.clamp(Integer.parseInt(text), SolarDrill.MIN_RPM, SolarDrillPartItem.HIGHEST_RPM));
        } catch (NumberFormatException exception) {
            return String.valueOf(machine.getTargetRpm());
        }
    }

    private void addRpmButton(WidgetGroup group, boolean[] cleared, int x, int y, int width, String text, IntSupplier rpm) {
        group.addWidget(new ButtonWidget(x, y, width, 16,
                new GuiTextureGroup(GuiTextures.VANILLA_BUTTON, new TextTexture(text)),
                clickData -> {
                    if (!clickData.isRemote) {
                        cleared[0] = false;
                        machine.setTargetRpm(rpm.getAsInt());
                    }
                }));
    }

    @Override
    public void attachConfigurators(ConfiguratorPanel configuratorPanel) {
        machine.attachConfigurators(configuratorPanel);
    }

    @Override
    public IGuiTexture getTabIcon() {
        return new ItemStackTexture(new ItemStack(ModItems.CONVECTIVE_DRILL_HEAD.get()));
    }

    @Override
    public Component getTitle() {
        return Component.translatable("gregecore.gui.solar_drill.title");
    }

    @Override
    public List<Component> getTabTooltips() {
        return List.of(getTitle());
    }
}
