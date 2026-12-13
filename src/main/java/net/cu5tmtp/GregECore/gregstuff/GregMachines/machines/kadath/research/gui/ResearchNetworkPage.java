package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.research.gui;

import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.fancy.FancyMachineUIWidget;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyUIProvider;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ItemStackTexture;
import com.lowdragmc.lowdraglib.gui.widget.ComponentPanelWidget;
import com.lowdragmc.lowdraglib.gui.widget.DraggableScrollableWidgetGroup;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import net.cu5tmtp.GregECore.block.ModBlocks;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.research.KadathResearchBase;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.research.ResearchMaterials;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.research.ResearchNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class ResearchNetworkPage implements IFancyUIProvider {

    private static final int WIDTH = 220;
    private static final int HEIGHT = 170;

    private final KadathResearchBase machine;

    public ResearchNetworkPage(KadathResearchBase machine) {
        this.machine = machine;
    }

    @Override
    public Widget createMainPage(FancyMachineUIWidget widget) {
        WidgetGroup group = new WidgetGroup(0, 0, WIDTH + 8, HEIGHT + 8);
        DraggableScrollableWidgetGroup panel = new DraggableScrollableWidgetGroup(4, 4, WIDTH, HEIGHT)
                .setBackground(machine.getScreenTexture());
        panel.addWidget(new ComponentPanelWidget(4, 5, this::addNetworkText)
                .textSupplier(machine.getLevel() != null && machine.getLevel().isClientSide ? null : this::addNetworkText)
                .setMaxWidthLimit(WIDTH - 12));
        group.addWidget(panel);
        group.setBackground(GuiTextures.BACKGROUND_INVERSE);
        return group;
    }

    private void addNetworkText(List<Component> text) {
        text.add(Component.translatable("gregecore.research_tab.title").withStyle(ChatFormatting.WHITE, ChatFormatting.BOLD));
        if (!machine.isFormed()) {
            text.add(Component.translatable("gtceu.multiblock.invalid_structure").withStyle(ChatFormatting.RED));
            return;
        }
        ResearchNetwork.Result network = ResearchNetwork.scan(machine);
        int supercomputers = network.usableSupercomputers();
        int laboratories = network.usableLaboratories();

        text.add(Component.empty());
        text.add(Component.translatable("gregecore.research_tab.odds").withStyle(ChatFormatting.GOLD));
        text.add(Component.translatable("gregecore.research_tab.nothing",
                ResearchMaterials.percent(ResearchMaterials.nothingChance(supercomputers))).withStyle(ChatFormatting.GRAY));
        text.add(Component.translatable("gregecore.research_tab.range",
                ResearchMaterials.percent(ResearchMaterials.rangeChance(supercomputers))).withStyle(ChatFormatting.YELLOW));
        text.add(Component.translatable("gregecore.research_tab.exact",
                ResearchMaterials.percent(ResearchMaterials.exactChance(supercomputers))).withStyle(ChatFormatting.GREEN));
        text.add(Component.translatable("gregecore.research_tab.next_supercomputer",
                ResearchMaterials.percent(ResearchMaterials.rangeChance(supercomputers + 1)),
                ResearchMaterials.percent(ResearchMaterials.exactChance(supercomputers + 1))).withStyle(ChatFormatting.DARK_GRAY));

        text.add(Component.empty());
        text.add(Component.translatable("gregecore.research_tab.breaking").withStyle(ChatFormatting.GOLD));
        text.add(Component.translatable("gregecore.research_tab.break_step",
                ResearchMaterials.percent(ResearchMaterials.breakStep(laboratories))).withStyle(ChatFormatting.RED));
        text.add(Component.translatable("gregecore.research_tab.next_laboratory",
                ResearchMaterials.percent(ResearchMaterials.breakStep(laboratories + 1))).withStyle(ChatFormatting.DARK_GRAY));
        if (network.conflict()) {
            text.add(Component.translatable("gregecore.research_tab.bonuses_disabled").withStyle(ChatFormatting.RED));
        }

        text.add(Component.empty());
        text.add(Component.translatable("gregecore.research_tab.network").withStyle(ChatFormatting.GOLD));
        if (!network.hasPort()) {
            text.add(Component.translatable("gregecore.research_network.no_port").withStyle(ChatFormatting.GRAY));
        } else if (network.conflict()) {
            text.add(Component.translatable("gregecore.research_network.conflict").withStyle(ChatFormatting.RED));        } else {
            text.add(Component.translatable("gregecore.research_base.network",
                    String.valueOf(supercomputers), String.valueOf(laboratories)).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        if (network.hasPort()) {
            text.add(Component.translatable("gregecore.research_tab.conduits",
                    String.valueOf(network.conduits()), String.valueOf(ResearchNetwork.MAX_CONDUITS))
                    .withStyle(ChatFormatting.DARK_AQUA));
        }

        text.add(Component.empty());
        text.add(Component.translatable("gregecore.research_tab.devices").withStyle(ChatFormatting.GOLD));
        boolean any = false;
        for (ResearchNetwork.Device device : network.devices()) {
            if (device.controller() == machine) {
                continue;
            }
            any = true;
            text.add(deviceLine(device));
        }
        if (!any) {
            text.add(Component.translatable("gregecore.research_tab.no_devices").withStyle(ChatFormatting.GRAY));
        }
    }

    private Component deviceLine(ResearchNetwork.Device device) {
        BlockPos pos = device.pos();
        Component name = Component.translatable(device.controller().self().getBlockState().getBlock().getDescriptionId());
        MutableComponent status;
        if (device.type() == ResearchNetwork.DeviceType.BASE) {
            status = Component.translatable("gregecore.research_tab.status.extra_base").withStyle(ChatFormatting.RED);
        } else if (device.online()) {
            status = Component.translatable("gregecore.research_tab.status.online").withStyle(ChatFormatting.GREEN);
        } else {
            status = Component.translatable("gregecore.research_tab.status.offline").withStyle(ChatFormatting.RED);
        }
        return Component.translatable("gregecore.research_tab.device", name,
                String.valueOf(pos.getX()), String.valueOf(pos.getY()), String.valueOf(pos.getZ()), status)
                .withStyle(ChatFormatting.AQUA);
    }

    @Override
    public IGuiTexture getTabIcon() {
        return new ItemStackTexture(new ItemStack(ModBlocks.RESEARCH_CONDUIT.get()));
    }

    @Override
    public Component getTitle() {
        return Component.translatable("gregecore.research_tab.title");
    }

    @Override
    public boolean hasPlayerInventory() {
        return false;
    }

    @Override
    public List<Component> getTabTooltips() {
        return List.of(Component.translatable("gregecore.research_tab.title"));
    }
}
