package com.zxkstudio.banco.client;

import net.minecraft.Util;

/** Copia en el cliente del saldo que manda el servidor. */
public final class ClientBanco {
    public static long total = 0L;
    public static String ultimo = "";
    public static String mensaje = "";
    public static boolean error = false;
    public static long mensajeHasta = 0L;

    private ClientBanco() {}

    public static void aplicar(long total, String ultimo, String mensaje, boolean error) {
        ClientBanco.total = total;
        ClientBanco.ultimo = ultimo;
        if (!mensaje.isEmpty()) {
            ClientBanco.mensaje = mensaje;
            ClientBanco.error = error;
            ClientBanco.mensajeHasta = Util.getMillis() + 3500L;
        }
    }

    public static boolean hayMensaje() {
        return !mensaje.isEmpty() && Util.getMillis() < mensajeHasta;
    }
}
