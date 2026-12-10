package com.zxkstudio.banco;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Comandos de admin (op nivel 2):
 *   /banco ver <jugador>
 *   /banco dar <jugador> <cantidad> <cobre|plata|oro>
 *   /banco quitar <jugador> <cantidad> <cobre|plata|oro>
 */
public final class BancoCommand {
    private BancoCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register(Commands.literal("banco")
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("ver")
                        .then(Commands.argument("jugador", EntityArgument.player())
                                .executes(BancoCommand::ver)))
                .then(Commands.literal("dar").then(argumentos(true)))
                .then(Commands.literal("quitar").then(argumentos(false))));
    }

    private static com.mojang.brigadier.builder.ArgumentBuilder<CommandSourceStack, ?> argumentos(boolean dar) {
        return Commands.argument("jugador", EntityArgument.player())
                .then(Commands.argument("cantidad", IntegerArgumentType.integer(1))
                        .then(Commands.argument("moneda", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(new String[]{"cobre", "plata", "oro"}, b))
                                .executes(c -> cambiar(c, dar))));
    }

    private static int ver(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(c, "jugador");
        long t = BancoData.get(p.server).saldo(p.getUUID());
        c.getSource().sendSuccess(() -> Component.literal("Saldo de " + p.getGameProfile().getName() + ": "
                + texto(t) + " (" + Moneda.formato(t) + " en cobre)"), false);
        return 1;
    }

    private static int cambiar(CommandContext<CommandSourceStack> c, boolean dar) throws CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(c, "jugador");
        int cant = IntegerArgumentType.getInteger(c, "cantidad");
        Moneda m = Moneda.porId(StringArgumentType.getString(c, "moneda"));
        if (m == null) {
            c.getSource().sendFailure(Component.literal("Moneda inválida: usa cobre, plata u oro"));
            return 0;
        }
        BancoData data = BancoData.get(p.server);
        long antes = data.saldo(p.getUUID());
        long delta = cant * m.valor;
        long despues = dar ? antes + delta : Math.max(0, antes - delta);
        data.fijar(p.getUUID(), despues);
        data.registrar(p.getUUID(), (dar ? "+" : "-") + Moneda.formato(cant) + " " + m.id + " (admin)");
        if (p.containerMenu instanceof BancoMenu) BancoServer.sincronizar(p, "", false);
        c.getSource().sendSuccess(() -> Component.literal("Nuevo saldo de " + p.getGameProfile().getName() + ": " + texto(despues)), true);
        return 1;
    }

    private static String texto(long t) {
        return Moneda.formato(Moneda.ORO.enSaldo(t)) + " oro, " + Moneda.PLATA.enSaldo(t) + " plata, " + Moneda.COBRE.enSaldo(t) + " cobre";
    }
}
