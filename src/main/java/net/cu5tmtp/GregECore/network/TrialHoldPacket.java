package net.cu5tmtp.GregECore.network;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.nidavellir.Nidavellir;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record TrialHoldPacket(BlockPos pos, boolean holding) {

    public static TrialHoldPacket read(FriendlyByteBuf buffer) {
        return new TrialHoldPacket(buffer.readBlockPos(), buffer.readBoolean());
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeBlockPos(pos);
        buffer.writeBoolean(holding);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null && player.level().isLoaded(pos) &&
                    MetaMachine.getMachine(player.level(), pos) instanceof Nidavellir machine) {
                machine.getTrial().hold(player, holding);
            }
        });
        context.setPacketHandled(true);
    }
}
