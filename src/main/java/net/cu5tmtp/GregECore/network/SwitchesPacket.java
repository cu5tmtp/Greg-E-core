package net.cu5tmtp.GregECore.network;

import net.cu5tmtp.GregECore.client.collider.ColliderEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.Map;
import java.util.function.Supplier;

public record SwitchesPacket(BlockPos launcher, Map<BlockPos, Integer> headings) {

    public static SwitchesPacket read(FriendlyByteBuf buffer) {
        return new SwitchesPacket(buffer.readBlockPos(), buffer.readMap(FriendlyByteBuf::readBlockPos, data -> data.readByte() & 7));
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeBlockPos(launcher);
        buffer.writeMap(headings, FriendlyByteBuf::writeBlockPos, (data, heading) -> data.writeByte(heading));
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ColliderEffects.receive(this)));
        context.setPacketHandled(true);
    }
}
