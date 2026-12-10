package com.zxkstudio.banco;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BancoBlockItem extends BlockItem {
    public BancoBlockItem(Block block, Properties props) {
        super(block, props);
    }

    @Override
    public InteractionResult place(BlockPlaceContext ctx) {
        Player p = ctx.getPlayer();
        if (p == null || !BancoEvents.esAdmin(p)) {
            if (p != null && !ctx.getLevel().isClientSide)
                p.displayClientMessage(Component.literal("Solo un admin puede colocar el Banco Militar.").withStyle(ChatFormatting.RED), true);
            return InteractionResult.FAIL;
        }
        return super.place(ctx);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Clic derecho: abrir el banco").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Solo admins · Irrompible").withStyle(ChatFormatting.DARK_RED));
    }
}
