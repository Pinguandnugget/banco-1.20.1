package com.zxkstudio.banco;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Saldo global por jugador, guardado en el mundo (data/banco_saldos.dat).
 * Todo se guarda como un solo número en cobre: así la conversión 100/100 es automática.
 */
public class BancoData extends SavedData {
    private static final String NOMBRE = "banco_saldos";

    private final Map<UUID, Long> saldos = new HashMap<>();
    private final Map<UUID, String> ultimos = new HashMap<>();

    public static BancoData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(BancoData::load, BancoData::new, NOMBRE);
    }

    public long saldo(UUID jugador) {
        return saldos.getOrDefault(jugador, 0L);
    }

    public void fijar(UUID jugador, long totalCobre) {
        saldos.put(jugador, Math.max(0L, totalCobre));
        setDirty();
    }

    public String ultimo(UUID jugador) {
        return ultimos.getOrDefault(jugador, "");
    }

    public void registrar(UUID jugador, String movimiento) {
        ultimos.put(jugador, movimiento);
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        CompoundTag s = new CompoundTag();
        saldos.forEach((id, v) -> s.putLong(id.toString(), v));
        tag.put("saldos", s);
        CompoundTag u = new CompoundTag();
        ultimos.forEach((id, v) -> u.putString(id.toString(), v));
        tag.put("ultimos", u);
        return tag;
    }

    public static BancoData load(CompoundTag tag) {
        BancoData d = new BancoData();
        CompoundTag s = tag.getCompound("saldos");
        for (String k : s.getAllKeys()) {
            try { d.saldos.put(UUID.fromString(k), s.getLong(k)); } catch (IllegalArgumentException ignored) {}
        }
        CompoundTag u = tag.getCompound("ultimos");
        for (String k : u.getAllKeys()) {
            try { d.ultimos.put(UUID.fromString(k), u.getString(k)); } catch (IllegalArgumentException ignored) {}
        }
        return d;
    }
}
