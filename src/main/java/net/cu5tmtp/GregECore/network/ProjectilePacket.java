package net.cu5tmtp.GregECore.network;

import net.cu5tmtp.GregECore.client.collider.ColliderEffects;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.collider.ColliderFlight.Ending;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

public record ProjectilePacket(BlockPos launcher, BlockPos from, List<Hop> hops, float rest, int speed, @Nullable Ending ending) {

    public record Hop(int heading, int strain) {

        private static Hop read(FriendlyByteBuf buffer) {
            int value = buffer.readByte();
            return new Hop(value & 7, value >> 3 & 7);
        }

        private static void write(FriendlyByteBuf buffer, Hop hop) {
            buffer.writeByte(hop.heading | hop.strain << 3);
        }
    }

    public static ProjectilePacket read(FriendlyByteBuf buffer) {
        return new ProjectilePacket(buffer.readBlockPos(), buffer.readBlockPos(), buffer.readList(Hop::read), buffer.readFloat(),
                buffer.readByte(), buffer.readNullable(data -> data.readEnum(Ending.class)));
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeBlockPos(launcher);
        buffer.writeBlockPos(from);
        buffer.writeCollection(hops, Hop::write);
        buffer.writeFloat(rest);
        buffer.writeByte(speed);
        buffer.writeNullable(ending, FriendlyByteBuf::writeEnum);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ColliderEffects.receive(this)));
        context.setPacketHandled(true);
    }
}
