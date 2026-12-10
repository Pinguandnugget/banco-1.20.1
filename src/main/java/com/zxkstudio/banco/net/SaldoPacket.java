package com.zxkstudio.banco.net;

import com.zxkstudio.banco.client.ClientBanco;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Servidor -> cliente: saldo total en cobre, último movimiento y mensaje de la operación. */
public record SaldoPacket(long total, String ultimo, String mensaje, boolean error) {
    public static void encode(SaldoPacket m, FriendlyByteBuf buf) {
        buf.writeVarLong(m.total);
        buf.writeUtf(m.ultimo, 128);
        buf.writeUtf(m.mensaje, 256);
        buf.writeBoolean(m.error);
    }

    public static SaldoPacket decode(FriendlyByteBuf buf) {
        return new SaldoPacket(buf.readVarLong(), buf.readUtf(128), buf.readUtf(256), buf.readBoolean());
    }

    public static void handle(SaldoPacket m, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context c = ctx.get();
        c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientBanco.aplicar(m.total, m.ultimo, m.mensaje, m.error)));
        c.setPacketHandled(true);
    }
}
