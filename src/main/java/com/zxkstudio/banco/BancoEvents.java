package com.zxkstudio.banco;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class BancoEvents {
    private BancoEvents() {}

    /** Admin = operador nivel 2 o más. */
    public static boolean esAdmin(Player p) {
        return p.hasPermissions(2);
    }

    /** Ni en creativo lo rompe alguien que no sea admin. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void alRomper(BlockEvent.BreakEvent e) {
        if (!e.getState().is(Banco.BANCO_MILITAR.get())) return;
        Player p = e.getPlayer();
        if (p == null || !esAdmin(p) || !p.isCreative()) {
            e.setCanceled(true);
            if (p != null) p.displayClientMessage(Component.literal("El Banco Militar es irrompible.").withStyle(ChatFormatting.RED), true);
        }
    }

    /** Respaldo por si otro mod coloca el bloque por un jugador no admin. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void alColocar(BlockEvent.EntityPlaceEvent e) {
        if (!e.getPlacedBlock().is(Banco.BANCO_MILITAR.get())) return;
        if (e.getEntity() instanceof Player p && !esAdmin(p)) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void comandos(RegisterCommandsEvent e) {
        BancoCommand.register(e.getDispatcher());
    }
}
