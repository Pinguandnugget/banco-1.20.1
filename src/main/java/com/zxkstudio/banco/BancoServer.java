package com.zxkstudio.banco;

import com.zxkstudio.banco.net.BancoNetwork;
import com.zxkstudio.banco.net.SaldoPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Lógica del lado servidor. El cliente solo pide; aquí se valida todo. */
public final class BancoServer {
    public static final int MAX_POR_OPERACION = 1_000_000;

    private BancoServer() {}

    public static void sincronizar(ServerPlayer sp, String mensaje, boolean error) {
        BancoData d = BancoData.get(sp.server);
        BancoNetwork.sendTo(sp, new SaldoPacket(d.saldo(sp.getUUID()), d.ultimo(sp.getUUID()), mensaje, error));
    }

    public static void accion(ServerPlayer sp, boolean depositar, int indiceMoneda, int cantidad) {
        if (!(sp.containerMenu instanceof BancoMenu menu) || !menu.stillValid(sp)) return; // tiene que estar frente al banco
        Moneda m = Moneda.porIndice(indiceMoneda);
        if (m == null) return;
        if (cantidad <= 0 || cantidad > MAX_POR_OPERACION) {
            fallo(sp, menu, "Monto inválido");
            return;
        }
        if (depositar) depositar(sp, menu, m, cantidad);
        else retirar(sp, menu, m, cantidad);
    }

    private static void depositar(ServerPlayer sp, BancoMenu menu, Moneda m, int pedido) {
        Inventory inv = sp.getInventory();
        Item item = m.item();
        int tengo = contar(inv, item);
        if (tengo <= 0) {
            fallo(sp, menu, "No tienes monedas de " + m.id);
            return;
        }
        int n = Math.min(pedido, tengo);
        quitar(inv, item, n);

        BancoData d = BancoData.get(sp.server);
        d.fijar(sp.getUUID(), d.saldo(sp.getUUID()) + n * m.valor); // al sumarse en cobre, se convierte solo
        d.registrar(sp.getUUID(), "+" + Moneda.formato(n) + " " + m.id);
        sp.containerMenu.broadcastChanges();
        sonido(sp, menu, Banco.SONIDO_DEPOSITAR.get());
        sincronizar(sp, "Depositaste " + Moneda.formato(n) + " " + m.plural(n), false);
    }

    private static void retirar(ServerPlayer sp, BancoMenu menu, Moneda m, int pedido) {
        BancoData d = BancoData.get(sp.server);
        long saldo = d.saldo(sp.getUUID());
        long alcanza = saldo / m.valor;
        if (alcanza <= 0) {
            fallo(sp, menu, "Saldo insuficiente");
            return;
        }
        Inventory inv = sp.getInventory();
        Item item = m.item();
        int espacio = espacio(inv, item);
        if (espacio <= 0) {
            fallo(sp, menu, "Inventario lleno");
            return;
        }
        // Solo retira lo que entra en el inventario (y lo que alcanza el saldo)
        int n = (int) Math.min(pedido, Math.min(alcanza, espacio));
        d.fijar(sp.getUUID(), saldo - n * m.valor);
        d.registrar(sp.getUUID(), "-" + Moneda.formato(n) + " " + m.id);
        dar(inv, item, n);
        sp.containerMenu.broadcastChanges();
        sonido(sp, menu, Banco.SONIDO_RETIRAR.get());

        String msg = "Retiraste " + Moneda.formato(n) + " " + m.plural(n);
        if (n < pedido) msg += n == espacio ? " (inventario lleno)" : " (saldo justo)";
        sincronizar(sp, msg, false);
    }

    private static void fallo(ServerPlayer sp, BancoMenu menu, String msg) {
        sonido(sp, menu, Banco.SONIDO_ERROR.get());
        sincronizar(sp, msg, true);
    }

    private static void sonido(ServerPlayer sp, BancoMenu menu, SoundEvent s) {
        sp.level().playSound(null, menu.pos(), s, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    // ---- inventario (solo los 36 slots principales) ----

    public static int contar(Inventory inv, Item item) {
        int c = 0;
        for (ItemStack s : inv.items) if (s.is(item) && !s.hasTag()) c += s.getCount();
        return c;
    }

    private static void quitar(Inventory inv, Item item, int n) {
        for (int i = 0; i < inv.items.size() && n > 0; i++) {
            ItemStack s = inv.items.get(i);
            if (!s.is(item) || s.hasTag()) continue;
            int q = Math.min(n, s.getCount());
            s.shrink(q);
            n -= q;
        }
        inv.setChanged();
    }

    public static int espacio(Inventory inv, Item item) {
        int max = new ItemStack(item).getMaxStackSize();
        int e = 0;
        for (ItemStack s : inv.items) {
            if (s.isEmpty()) e += max;
            else if (s.is(item) && !s.hasTag()) e += max - s.getCount();
        }
        return e;
    }

    private static void dar(Inventory inv, Item item, int n) {
        int max = new ItemStack(item).getMaxStackSize();
        // Primero completa pilas existentes, luego usa slots vacíos
        for (int i = 0; i < inv.items.size() && n > 0; i++) {
            ItemStack s = inv.items.get(i);
            if (s.is(item) && !s.hasTag() && s.getCount() < max) {
                int q = Math.min(n, max - s.getCount());
                s.grow(q);
                n -= q;
            }
        }
        for (int i = 0; i < inv.items.size() && n > 0; i++) {
            if (inv.items.get(i).isEmpty()) {
                int q = Math.min(n, max);
                inv.items.set(i, new ItemStack(item, q));
                n -= q;
            }
        }
        inv.setChanged();
    }
}
