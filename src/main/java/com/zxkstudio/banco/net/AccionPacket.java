package com.zxkstudio.banco.net;

import com.zxkstudio.banco.BancoServer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Cliente -> servidor: depositar o retirar N monedas de un tipo. */
public record AccionPacket(boolean depositar, int moneda, int cantidad) {
    public static void encode(AccionPacket m, FriendlyByteBuf buf) {
        buf.writeBoolean(m.depositar);
        buf.writeVarInt(m.moneda);
        buf.writeVarInt(m.cantidad);
    }

    public static AccionPacket decode(FriendlyByteBuf buf) {
        return new AccionPacket(buf.readBoolean(), buf.readVarInt(), buf.readVarInt());
    }

    public static void handle(AccionPacket m, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context c = ctx.get();
        ServerPlayer sp = c.getSender();
        c.enqueueWork(() -> {
            if (sp != null) BancoServer.accion(sp, m.depositar, m.moneda, m.cantidad);
        });
        c.setPacketHandled(true);
    }
}
