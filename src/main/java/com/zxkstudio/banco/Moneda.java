package com.zxkstudio.banco;

import net.minecraft.world.item.Item;

/** Las tres monedas y su valor en cobre. 100 cobre = 1 plata, 100 plata = 1 oro. */
public enum Moneda {
    COBRE("cobre", "Cobre", 1L),
    PLATA("plata", "Plata", 100L),
    ORO("oro", "Oro", 10_000L);

    public final String id;
    public final String nombre;
    public final long valor;

    Moneda(String id, String nombre, long valor) {
        this.id = id;
        this.nombre = nombre;
        this.valor = valor;
    }

    public Item item() {
        return switch (this) {
            case COBRE -> Banco.MONEDA_COBRE.get();
            case PLATA -> Banco.MONEDA_PLATA.get();
            case ORO -> Banco.MONEDA_ORO.get();
        };
    }

    /** Cuántas monedas de este tipo muestra el saldo ya convertido (ej: 15.020 cobre -> 1 oro, 50 plata, 20 cobre). */
    public long enSaldo(long totalCobre) {
        return this == ORO ? totalCobre / ORO.valor : (totalCobre / valor) % 100L;
    }

    public static Moneda porIndice(int i) {
        Moneda[] v = values();
        return i >= 0 && i < v.length ? v[i] : null;
    }

    public static Moneda porId(String id) {
        for (Moneda m : values()) if (m.id.equalsIgnoreCase(id)) return m;
        return null;
    }

    public String plural(long n) {
        return n == 1 ? "moneda de " + id : "monedas de " + id;
    }

    public static String formato(long n) {
        return String.format(java.util.Locale.ROOT, "%,d", n).replace(',', '.');
    }
}
