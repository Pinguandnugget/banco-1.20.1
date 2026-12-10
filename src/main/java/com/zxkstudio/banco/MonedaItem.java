package com.zxkstudio.banco;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MonedaItem extends Item {
    private final Moneda moneda;

    public MonedaItem(Moneda moneda) {
        super(new Item.Properties());
        this.moneda = moneda;
    }

    public Moneda moneda() {
        return moneda;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        switch (moneda) {
            case COBRE -> tooltip.add(Component.literal("100 de cobre = 1 de plata").withStyle(ChatFormatting.GRAY));
            case PLATA -> tooltip.add(Component.literal("Vale 100 de cobre · 100 de plata = 1 de oro").withStyle(ChatFormatting.GRAY));
            case ORO -> tooltip.add(Component.literal("Vale 100 de plata (10.000 de cobre)").withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.literal("Deposítala en un Banco Militar").withStyle(ChatFormatting.DARK_GREEN));
    }
}
