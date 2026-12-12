package net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.wireless;

import com.gregtechceu.gtceu.api.gui.fancy.IFancyConfigurator;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyCustomMiddleClickAction;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyCustomMouseWheelAction;
import com.gregtechceu.gtceu.api.gui.widget.IntInputWidget;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ItemStackTexture;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class FrequencyFancyConfigurator implements IFancyConfigurator, IFancyCustomMouseWheelAction,
        IFancyCustomMiddleClickAction {

    private static final int SET_FREQUENCY = 1;
    private static final int RESET_FREQUENCY = 2;

    private final WirelessEnergyHatchPartMachine machine;

    public FrequencyFancyConfigurator(WirelessEnergyHatchPartMachine machine) {
        this.machine = machine;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("gregecore.gui.wireless_frequency.title");
    }

    @Override
    public IGuiTexture getIcon() {
        return new ItemStackTexture(GTItems.SENSOR_IV.asStack());
    }

    @Override
    public Widget createConfigurator() {
        var group = new WidgetGroup(0, 0, 130, 40);
        group.addWidget(new LabelWidget(4, 2, "gregecore.gui.wireless_frequency.label"));
        group.addWidget(new IntInputWidget(4, 14, 122, 20, machine::getFrequency, machine::setFrequency)
                .setMin(WirelessEnergyNetwork.MIN_FREQUENCY)
                .setMax(WirelessEnergyNetwork.MAX_FREQUENCY)
                .setHoverTooltips(Component.translatable("gregecore.gui.wireless_frequency.tooltip",
                        WirelessEnergyNetwork.MIN_FREQUENCY, WirelessEnergyNetwork.MAX_FREQUENCY)));
        return group;
    }

    @Override
    public List<Component> getTooltips() {
        var list = new ArrayList<>(IFancyConfigurator.super.getTooltips());
        list.add(Component.translatable("gregecore.gui.wireless_frequency.current", machine.getFrequency()));
        return list;
    }

    @Override
    public boolean mouseWheelMove(BiConsumer<Integer, Consumer<FriendlyByteBuf>> writeClientAction, double mouseX,
                                  double mouseY, double wheelDelta) {
        if (wheelDelta == 0) return false;
        int current = machine.getFrequency();
        int next;
        if (wheelDelta > 0) {
            next = current >= WirelessEnergyNetwork.MAX_FREQUENCY ? WirelessEnergyNetwork.MIN_FREQUENCY : current + 1;
        } else {
            next = current <= WirelessEnergyNetwork.MIN_FREQUENCY ? WirelessEnergyNetwork.MAX_FREQUENCY : current - 1;
        }
        writeClientAction.accept(SET_FREQUENCY, buf -> buf.writeVarInt(next));
        return true;
    }

    @Override
    public void onMiddleClick(BiConsumer<Integer, Consumer<FriendlyByteBuf>> writeClientAction) {
        writeClientAction.accept(RESET_FREQUENCY, buf -> {});
    }

    @Override
    public void handleClientAction(int id, FriendlyByteBuf buffer) {
        switch (id) {
            case SET_FREQUENCY -> machine.setFrequency(buffer.readVarInt());
            case RESET_FREQUENCY -> machine.setFrequency(WirelessEnergyNetwork.DEFAULT_FREQUENCY);
        }
    }
}
