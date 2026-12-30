package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.nidavellir.gui;

import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.fancy.ConfiguratorPanel;
import com.gregtechceu.gtceu.api.gui.fancy.FancyMachineUIWidget;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyUIProvider;
import com.gregtechceu.gtceu.api.gui.widget.SlotWidget;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.lowdragmc.lowdraglib.gui.texture.GuiTextureGroup;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ItemStackTexture;
import com.lowdragmc.lowdraglib.gui.texture.ResourceTexture;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.ComponentPanelWidget;
import com.lowdragmc.lowdraglib.gui.widget.DraggableScrollableWidgetGroup;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.nidavellir.InfinityArmor;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.nidavellir.InfinityTrial;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.nidavellir.Nidavellir;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.misc.MarkedPage;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Consumer;

public class TrialPage implements IFancyUIProvider {

    private static final int WIDTH = 220;
    private static final int HEIGHT = 128;
    private static final int SLOT_GAP = 26;
    private static final String[] GHOSTS = {"helmet", "chestplate", "leggings", "boots"};

    private final Nidavellir machine;

    public TrialPage(Nidavellir machine) {
        this.machine = machine;
    }

    @Override
    public Widget createMainPage(FancyMachineUIWidget widget) {
        machine.clearClientSlots();
        WidgetGroup group = new MarkedPage("nidavellir_trial", WIDTH, HEIGHT);
        int left = (WIDTH - SLOT_GAP * (InfinityArmor.SLOTS - 1) - 18) / 2;
        for (int slot = 0; slot < InfinityArmor.SLOTS; slot++) {
            group.addWidget(createSlot(slot, left + slot * SLOT_GAP));
        }
        boolean client = machine.getLevel() != null && machine.getLevel().isClientSide;
        Consumer<List<Component>> text = lines -> {
            if (group.getGui() != null) {
                addText(lines, group.getGui().entityPlayer);
            }
        };
        group.addWidget(new DraggableScrollableWidgetGroup(4, 30, WIDTH - 8, 72)
                .setBackground(machine.getScreenTexture())
                .addWidget(new ComponentPanelWidget(4, 4, text)
                        .textSupplier(client ? null : text)
                        .setMaxWidthLimit(WIDTH - 18)));
        group.addWidget(new ButtonWidget(50, 106, WIDTH - 100, 18,
                new GuiTextureGroup(GuiTextures.VANILLA_BUTTON, new TextTexture("gregecore.gui.nidavellir.begin")),
                clickData -> {
                    if (!clickData.isRemote && group.getGui().entityPlayer instanceof ServerPlayer player &&
                            machine.getTrial().arm(player)) {
                        player.closeContainer();
                    }
                }));
        group.setBackground(GuiTextures.BACKGROUND_INVERSE);
        return group;
    }

    private Widget createSlot(int slot, int x) {
        ResourceTexture ghost = new ResourceTexture("minecraft:textures/item/empty_armor_slot_" + GHOSTS[slot] + ".png");
        return new SlotWidget(machine.getArmorSlots(), slot, x, 7) {
            @Override
            public boolean canTakeStack(Player player) {
                return machine.getTrialStage() != InfinityTrial.Stage.RUNNING && super.canTakeStack(player);
            }
        }.setBackgroundTexture(new GuiTextureGroup(GuiTextures.SLOT, ghost));
    }

    private void addText(List<Component> text, Player player) {
        text.add(getStatus(player));
        text.add(Component.empty());
        text.add(Component.translatable("gregecore.gui.nidavellir.cost", String.valueOf(InfinityTrial.HEARTS),
                String.valueOf(InfinityTrial.DRAIN_TICKS / 20)).withStyle(ChatFormatting.WHITE));
        boolean enough = player.getHealth() > InfinityTrial.HEARTS * 2;
        text.add(Component.translatable("gregecore.gui.nidavellir.hearts",
                FormattingUtil.formatNumbers(player.getHealth() / 2)).withStyle(enough ? ChatFormatting.GREEN : ChatFormatting.RED));
        text.add(Component.translatable("gregecore.gui.nidavellir.hint").withStyle(ChatFormatting.GRAY));
    }

    private Component getStatus(Player player) {
        InfinityTrial.Stage stage = machine.getTrialStage();
        if (stage == InfinityTrial.Stage.RUNNING) {
            return Component.translatable("gregecore.gui.nidavellir.running").withStyle(ChatFormatting.LIGHT_PURPLE);
        }
        if (stage == InfinityTrial.Stage.ARMED) {
            return Component.translatable("gregecore.gui.nidavellir.armed",
                    String.valueOf(machine.getTrial().getArmedSeconds())).withStyle(ChatFormatting.LIGHT_PURPLE);
        }
        String problem = machine.getTrial().findProblem(player);
        if (problem == null) {
            return Component.translatable("gregecore.gui.nidavellir.ready").withStyle(ChatFormatting.GREEN);
        }
        return Component.translatable("gregecore.nidavellir.trial." + problem)
                .withStyle(problem.equals("already_forged") ? ChatFormatting.GOLD : ChatFormatting.RED);
    }

    @Override
    public void attachConfigurators(ConfiguratorPanel configuratorPanel) {
        machine.attachConfigurators(configuratorPanel);
    }

    @Override
    public IGuiTexture getTabIcon() {
        return new ItemStackTexture(new ItemStack(InfinityArmor.getPiece(1)));
    }

    @Override
    public Component getTitle() {
        return Component.translatable("gregecore.gui.nidavellir.title");
    }

    @Override
    public List<Component> getTabTooltips() {
        return List.of(getTitle());
    }
}
