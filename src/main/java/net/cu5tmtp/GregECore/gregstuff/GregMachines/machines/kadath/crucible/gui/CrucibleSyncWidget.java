package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.crucible.gui;

import com.lowdragmc.lowdraglib.gui.widget.Widget;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.crucible.DreamersCrucible;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible.DreamLayout;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.crucible.DreamMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;

import java.util.BitSet;

public class CrucibleSyncWidget extends Widget {

    private static final int STATE = 0;
    private static final int CELLS = 1;

    private final DreamersCrucible machine;
    private final CrucibleView view;
    private CompoundTag lastState = new CompoundTag();
    private BitSet lastSeen = new BitSet();
    private int lastRevision = -1;

    public CrucibleSyncWidget(DreamersCrucible machine, CrucibleView view) {
        super(0, 0, 0, 0);
        this.machine = machine;
        this.view = view;
    }

    private CompoundTag createState() {
        CompoundTag tag = new CompoundTag();
        if (machine.getLevel() instanceof ServerLevel level) {
            machine.writeView(level, tag);
        }
        return tag;
    }

    private void writeNewCells(FriendlyByteBuf buffer) {
        BitSet fresh = new BitSet();
        DreamLayout layout = null;
        if (machine.getLevel() instanceof ServerLevel level) {
            DreamMap map = DreamMap.get(level);
            layout = map.getLayout(level);
            BitSet seen = map.getSeen();
            fresh = (BitSet) seen.clone();
            fresh.andNot(lastSeen);
            lastSeen = seen;
            lastRevision = map.getRevision();
        }
        buffer.writeVarInt(fresh.cardinality());
        for (int cell = fresh.nextSetBit(0); cell >= 0; cell = fresh.nextSetBit(cell + 1)) {
            buffer.writeVarInt(cell);
            buffer.writeByte(DreamMap.cellAt(layout, cell).ordinal());
        }
    }

    private void readNewCells(FriendlyByteBuf buffer) {
        int count = buffer.readVarInt();
        for (int i = 0; i < count; i++) {
            int cell = buffer.readVarInt();
            view.cells[cell] = buffer.readByte();
        }
        view.cellsRevision++;
    }

    @Override
    public void writeInitialData(FriendlyByteBuf buffer) {
        super.writeInitialData(buffer);
        lastState = createState();
        buffer.writeNbt(lastState);
        lastSeen = new BitSet();
        writeNewCells(buffer);
    }

    @Override
    public void readInitialData(FriendlyByteBuf buffer) {
        super.readInitialData(buffer);
        view.load(buffer.readNbt());
        readNewCells(buffer);
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        CompoundTag state = createState();
        if (!state.equals(lastState)) {
            lastState = state;
            writeUpdateInfo(STATE, buffer -> buffer.writeNbt(state));
        }
        if (machine.getLevel() instanceof ServerLevel level && DreamMap.get(level).getRevision() != lastRevision) {
            writeUpdateInfo(CELLS, this::writeNewCells);
        }
    }

    @Override
    public void readUpdateInfo(int id, FriendlyByteBuf buffer) {
        switch (id) {
            case STATE -> view.load(buffer.readNbt());
            case CELLS -> readNewCells(buffer);
            default -> super.readUpdateInfo(id, buffer);
        }
    }
}
