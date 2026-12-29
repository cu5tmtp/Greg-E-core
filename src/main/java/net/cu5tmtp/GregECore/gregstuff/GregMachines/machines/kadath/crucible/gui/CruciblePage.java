package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.crucible.gui;

import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.widget.SlotWidget;
import com.lowdragmc.lowdraglib.gui.texture.DynamicTexture;
import com.lowdragmc.lowdraglib.gui.texture.GuiTextureGroup;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.ComponentPanelWidget;
import com.lowdragmc.lowdraglib.gui.widget.DraggableScrollableWidgetGroup;
import com.lowdragmc.lowdraglib.gui.widget.TextFieldWidget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.crucible.DreamersCrucible;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.misc.GregEGUITextures;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.misc.MarkedPage;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.structure.StructureErrorText;
import net.cu5tmtp.GregECore.item.CrucibleLiningItem;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

public final class CruciblePage {

    private static final int WIDTH = 306;
    private static final int HEIGHT = 146;
    private static final int MAP_SIZE = 138;
    private static final int RIGHT = 152;
    private static final int RIGHT_WIDTH = 150;

    private CruciblePage() {
    }

    public static WidgetGroup create(DreamersCrucible machine) {
        machine.clearClientSlot();
        CrucibleView view = new CrucibleView();
        boolean client = machine.getLevel() != null && machine.getLevel().isClientSide;
        WidgetGroup group = new MarkedPage("dreamers_crucible", WIDTH, HEIGHT);
        group.addWidget(new CrucibleSyncWidget(machine, view));
        group.addWidget(new CrucibleMapWidget(machine, view, 4, 4, MAP_SIZE));
        group.addWidget(new DraggableScrollableWidgetGroup(RIGHT, 3, RIGHT_WIDTH, 60).setBackground(machine.getScreenTexture())
                .addWidget(new ComponentPanelWidget(4, 4, machine::addStatusText)
                        .textSupplier(client ? null : textList -> {
                            machine.addStatusText(textList);
                            StructureErrorText.append(machine, textList);
                        })
                        .setMaxWidthLimit(RIGHT_WIDTH - 12)));
        for (int ladle = 0; ladle < DreamersCrucible.LADLES; ladle++) {
            addLadle(group, machine, view, ladle, 66 + ladle * 19);
        }
        addAmountRow(group, machine, 104);
        addButton(group, RIGHT, 125, 48, "sample", machine::takeSample, String.valueOf(DreamersCrucible.SAMPLE_VOLUME));
        addButton(group, RIGHT + 51, 125, 48, "cast", machine::cast);
        addButton(group, RIGHT + 102, 125, 48, "dump", machine::dump);
        group.setBackground(GuiTextures.BACKGROUND_INVERSE);
        return group;
    }

    private static void addLadle(WidgetGroup group, DreamersCrucible machine, CrucibleView view, int ladle, int y) {
        group.addWidget(new LadleWidget(machine, view, ladle, RIGHT, y, 112, 17));
        IGuiTexture pour = new TextTexture("gregecore.gui.dreamers_crucible.pour");
        IGuiTexture stop = new TextTexture("gregecore.gui.dreamers_crucible.stop", 0xFFFF9A40);
        group.addWidget(new ButtonWidget(RIGHT + 114, y, 36, 17,
                new GuiTextureGroup(GuiTextures.VANILLA_BUTTON, new DynamicTexture(() -> view.pouring == ladle ? stop : pour)),
                clickData -> {
                    if (!clickData.isRemote) {
                        machine.pour(ladle);
                    }
                }));
    }

    private static void addAmountRow(WidgetGroup group, DreamersCrucible machine, int y) {
        group.addWidget(new SlotWidget(machine.getLiningSlot(), 0, RIGHT, y) {
            @Override
            public boolean canTakeStack(Player player) {
                return !machine.hasMelt() && !machine.isPouring() && super.canTakeStack(player);
            }
        }.setBackgroundTexture(new GuiTextureGroup(GuiTextures.SLOT, GregEGUITextures.CRUCIBLE_LINING_SLOT))
                .setHoverTooltips(Component.translatable("gregecore.gui.dreamers_crucible.lining")));
        boolean[] cleared = {false};
        addAmountButton(group, machine, cleared, RIGHT + 20, y, 25, -100);
        addAmountButton(group, machine, cleared, RIGHT + 46, y, 19, -10);
        group.addWidget(new TextFieldWidget(RIGHT + 66, y + 1, 40, 16,
                () -> cleared[0] ? "" : String.valueOf(machine.getAmount()),
                text -> {
                    cleared[0] = text.isEmpty();
                    if (!cleared[0]) {
                        machine.setAmount(Integer.parseInt(text));
                    }
                })
                .setValidator(text -> validateAmount(machine, text))
                .setHoverTooltips(Component.translatable("gregecore.gui.dreamers_crucible.amount")));
        addAmountButton(group, machine, cleared, RIGHT + 107, y, 18, 10);
        addAmountButton(group, machine, cleared, RIGHT + 126, y, 24, 100);
    }

    private static String validateAmount(DreamersCrucible machine, String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        try {
            return String.valueOf(Mth.clamp(Integer.parseInt(text), 1, CrucibleLiningItem.HIGHEST_CAPACITY));
        } catch (NumberFormatException exception) {
            return String.valueOf(machine.getAmount());
        }
    }

    private static void addAmountButton(WidgetGroup group, DreamersCrucible machine, boolean[] cleared, int x, int y, int width, int change) {
        group.addWidget(new ButtonWidget(x, y + 1, width, 16,
                new GuiTextureGroup(GuiTextures.VANILLA_BUTTON, new TextTexture(change > 0 ? "+" + change : String.valueOf(change))),
                clickData -> {
                    if (!clickData.isRemote) {
                        cleared[0] = false;
                        machine.setAmount(machine.getAmount() + change);
                    }
                }));
    }

    private static void addButton(WidgetGroup group, int x, int y, int width, String name, Runnable action, Object... args) {
        String key = "gregecore.gui.dreamers_crucible." + name;
        group.addWidget(new ButtonWidget(x, y, width, 17,
                new GuiTextureGroup(GuiTextures.VANILLA_BUTTON, new TextTexture(key)),
                clickData -> {
                    if (!clickData.isRemote) {
                        action.run();
                    }
                }).setHoverTooltips(Component.translatable(key + ".info", args)));
    }
}
