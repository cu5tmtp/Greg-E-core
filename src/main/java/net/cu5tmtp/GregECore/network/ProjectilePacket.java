package net.cu5tmtp.GregECore.network;

import net.cu5tmtp.GregECore.client.collider.ProjectileView;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record ProjectilePacket(BlockPos launcher, BlockPos from, byte[] headings, float rest, int speed, boolean ended) {

    public static ProjectilePacket read(FriendlyByteBuf buffer) {
        return new ProjectilePacket(buffer.readBlockPos(), buffer.readBlockPos(), buffer.readByteArray(), buffer.readFloat(),
                buffer.readByte(), buffer.readBoolean());
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeBlockPos(launcher);
        buffer.writeBlockPos(from);
        buffer.writeByteArray(headings);
        buffer.writeFloat(rest);
        buffer.writeByte(speed);
        buffer.writeBoolean(ended);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ProjectileView.receive(this)));
        context.setPacketHandled(true);
    }
}
