package com.zxkstudio.banco;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** El menú solo muestra el inventario del jugador; el dinero vive en BancoData, no en slots. */
public class BancoMenu extends AbstractContainerMenu {
    // Posiciones del layout_interfaz.json (esquina del item, 16x16)
    public static final int INV_X = 43, INV_Y = 164, HOTBAR_Y = 222;

    private final BlockPos pos;
    private final ContainerLevelAccess access;

    /** Cliente */
    public BancoMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, buf.readBlockPos());
    }

    /** Servidor */
    public BancoMenu(int id, Inventory inv, BlockPos pos) {
        super(Banco.BANCO_MENU.get(), id);
        this.pos = pos;
        this.access = ContainerLevelAccess.create(inv.player.level(), pos);
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, 9 + row * 9 + col, INV_X + col * 18, INV_Y + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inv, col, INV_X + col * 18, HOTBAR_Y));
    }

    public BlockPos pos() {
        return pos;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY; // no hay a dónde mover con shift-clic
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, Banco.BANCO_MILITAR.get());
    }
}
