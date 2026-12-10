package com.zxkstudio.banco;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Formas de conseguir monedas de cobre: matar entidades y picar minerales. */
public final class BotinEvents {
    private BotinEvents() {}

    /** Matar cualquier entidad: 60% de soltar 3-5 de cobre (configurable). */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void alMorir(LivingDropsEvent e) {
        LivingEntity victima = e.getEntity();
        if (victima.level().isClientSide()) return;
        if (victima instanceof Player || victima instanceof ArmorStand) return;
        // Tiene que matarla un jugador real (cuenta flechas, tridentes, etc. porque getEntity() es el que disparó)
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || p instanceof FakePlayer) return;

        int n = tirada(victima.getRandom(), BancoConfig.ENTIDAD_PROBABILIDAD.get(),
                BancoConfig.ENTIDAD_MIN.get(), BancoConfig.ENTIDAD_MAX.get());
        if (n <= 0) return;
        e.getDrops().add(new ItemEntity(victima.level(), victima.getX(), victima.getY(), victima.getZ(),
                new ItemStack(Banco.MONEDA_COBRE.get(), n)));
    }

    /** Picar cualquier mineral: 40% de soltar 3-10 de cobre (configurable). */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void alPicar(BlockEvent.BreakEvent e) {
        if (!(e.getLevel() instanceof ServerLevel level)) return;
        Player p = e.getPlayer();
        if (p == null || p.isCreative() || p instanceof FakePlayer) return;

        BlockState estado = e.getState();
        if (!estado.is(Tags.Blocks.ORES)) return;
        // Si la herramienta no sirve para ese mineral (ej. diamante con pico de piedra), no da nada, igual que vanilla
        if (!estado.canHarvestBlock(level, e.getPos(), p)) return;
        // Con Toque de seda no: así no se puede colocar el mineral y volver a picarlo infinitas veces
        if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, p.getMainHandItem()) > 0) return;

        int n = tirada(level.getRandom(), BancoConfig.MINERAL_PROBABILIDAD.get(),
                BancoConfig.MINERAL_MIN.get(), BancoConfig.MINERAL_MAX.get());
        if (n <= 0) return;
        Block.popResource(level, e.getPos(), new ItemStack(Banco.MONEDA_COBRE.get(), n));
    }

    /** Devuelve cuántas monedas soltar (0 si falla la probabilidad). min y max incluidos. */
    private static int tirada(RandomSource r, double prob, int min, int max) {
        if (r.nextDouble() >= prob) return 0;
        int lo = Math.min(min, max), hi = Math.max(min, max);
        return lo + r.nextInt(hi - lo + 1);
    }
}
