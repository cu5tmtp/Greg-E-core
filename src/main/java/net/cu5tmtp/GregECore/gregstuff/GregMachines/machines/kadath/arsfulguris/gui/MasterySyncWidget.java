package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.gui;

import com.lowdragmc.lowdraglib.gui.widget.Widget;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.arsfulguris.ArsFulguris;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

public class MasterySyncWidget extends Widget {

    private final ArsFulguris machine;
    private CompoundTag lastSent;

    public MasterySyncWidget(ArsFulguris machine) {
        super(0, 0, 0, 0);
        this.machine = machine;
    }

    @Override
    public void writeInitialData(FriendlyByteBuf buffer) {
        super.writeInitialData(buffer);
        lastSent = machine.getMastery().save();
        buffer.writeNbt(lastSent);
    }

    @Override
    public void readInitialData(FriendlyByteBuf buffer) {
        super.readInitialData(buffer);
        machine.getMastery().load(buffer.readNbt());
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        CompoundTag current = machine.getMastery().save();
        if (!current.equals(lastSent)) {
            lastSent = current;
            writeUpdateInfo(0, buffer -> buffer.writeNbt(current));
        }
    }

    @Override
    public void readUpdateInfo(int id, FriendlyByteBuf buffer) {
        if (id == 0) {
            machine.getMastery().load(buffer.readNbt());
        } else {
            super.readUpdateInfo(id, buffer);
        }
    }
}
