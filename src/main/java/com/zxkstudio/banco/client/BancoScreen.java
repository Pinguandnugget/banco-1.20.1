package com.zxkstudio.banco.client;

import com.zxkstudio.banco.Banco;
import com.zxkstudio.banco.BancoMenu;
import com.zxkstudio.banco.BancoServer;
import com.zxkstudio.banco.Moneda;
import com.zxkstudio.banco.net.AccionPacket;
import com.zxkstudio.banco.net.BancoNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

/** GUI del banco. Coordenadas sacadas de layout_interfaz.json (relativas a la esquina de la GUI). */
public class BancoScreen extends AbstractContainerScreen<BancoMenu> {
    private static final ResourceLocation GUI = new ResourceLocation(Banco.MODID, "textures/gui/gui_banco.png");
    private static final ResourceLocation WIDGETS = new ResourceLocation(Banco.MODID, "textures/gui/widgets_banco.png");

    private static final int C_ETIQUETA = 0xFFE6CE78, C_SALDO = 0xFF48F284, C_TOTAL = 0xFFF0D27C, C_ERROR = 0xFFFF6B5A,
            C_BLANCO = 0xFFFFFFFF, C_GRIS = 0xFF8A8F80;

    // Filas de saldo: y del icono, y del nombre, y del saldo
    private static final int[][] FILAS = {{35, 34, 45}, {69, 68, 79}, {103, 102, 113}};
    private static final int[][] TAB = {{134, 31}, {187, 31}};          // retirar, depositar (51x16)
    private static final int[] SEL_X = {134, 170, 206};                  // selector de moneda (32x22, y=50)
    private static final int SEL_Y = 50;
    private static final int[] QUICK_X = {134, 161, 188, 215};           // botones rápidos (23x16, y=102)
    private static final int QUICK_Y = 102;
    private static final String[] QUICK_TXT = {"1", "10", "64", "MAX"};
    private static final int CAMPO_X = 134, CAMPO_Y = 83, CONF_X = 134, CONF_Y = 132;

    private boolean depositar = false;
    private int moneda = 0;
    private EditBox monto;

    public BancoScreen(BancoMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 248;
        imageHeight = 248;
    }

    @Override
    protected void init() {
        super.init();
        monto = new EditBox(font, leftPos + CAMPO_X + 5, topPos + CAMPO_Y + 4, 94, 10, Component.literal("Monto"));
        monto.setBordered(false);
        monto.setMaxLength(7);
        monto.setTextColor(C_SALDO);
        monto.setFilter(s -> s.isEmpty() || s.chars().allMatch(Character::isDigit));
        monto.setValue("1");
        addRenderableWidget(monto);
    }

    // ---------- datos ----------

    private Moneda sel() {
        return Moneda.values()[moneda];
    }

    private int cantidad() {
        try {
            return monto.getValue().isEmpty() ? 0 : Integer.parseInt(monto.getValue());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private int enInventario(Moneda m) {
        return minecraft == null || minecraft.player == null ? 0 : BancoServer.contar(minecraft.player.getInventory(), m.item());
    }

    /** Lo que retira/deposita el botón MAX: todo lo que tengo de esa moneda. */
    private long maximo() {
        return depositar ? enInventario(sel()) : sel().enSaldo(ClientBanco.total);
    }

    private boolean puedeConfirmar() {
        int n = cantidad();
        if (n <= 0) return false;
        return depositar ? enInventario(sel()) > 0 : ClientBanco.total / sel().valor > 0;
    }

    private void confirmar() {
        if (!puedeConfirmar()) return;
        BancoNetwork.sendToServer(new AccionPacket(depositar, moneda, cantidad()));
    }

    // ---------- dibujo ----------

    private static boolean dentro(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        super.render(g, mx, my, pt);
        double rx = mx - leftPos, ry = my - topPos;
        for (int i = 0; i < 3; i++) {
            if (dentro(rx, ry, SEL_X[i], SEL_Y, 32, 22)) {
                Moneda m = Moneda.values()[i];
                g.renderComponentTooltip(font, java.util.List.of(
                        Component.literal("Moneda de " + m.id),
                        Component.literal(switch (m) {
                            case COBRE -> "100 cobre = 1 plata";
                            case PLATA -> "1 plata = 100 cobre";
                            case ORO -> "1 oro = 100 plata";
                        }).withStyle(net.minecraft.ChatFormatting.GRAY)), mx, my);
            }
        }
        renderTooltip(g, mx, my);
    }

    @Override
    protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos;
        double rx = mx - x, ry = my - y;
        g.blit(GUI, x, y, 0, 0, imageWidth, imageHeight);

        // pestañas
        for (int i = 0; i < 2; i++) {
            boolean activa = (i == 1) == depositar;
            int v = activa ? (i == 0 ? 32 : 48) : (dentro(rx, ry, TAB[i][0], TAB[i][1], 51, 16) ? 16 : 0);
            g.blit(WIDGETS, x + TAB[i][0], y + TAB[i][1], 0, v, 51, 16);
        }
        // selector de moneda
        for (int i = 0; i < 3; i++) {
            int v = i == moneda ? 44 : (dentro(rx, ry, SEL_X[i], SEL_Y, 32, 22) ? 22 : 0);
            g.blit(WIDGETS, x + SEL_X[i], y + SEL_Y, 52, v, 32, 22);
        }
        // campo de monto
        g.blit(WIDGETS, x + CAMPO_X, y + CAMPO_Y, 0, monto.isFocused() ? 182 : 166, 104, 16);
        // botones rápidos
        for (int i = 0; i < 4; i++) {
            boolean off = i == 3 && maximo() <= 0;
            int v = off ? 32 : (dentro(rx, ry, QUICK_X[i], QUICK_Y, 23, 16) ? 16 : 0);
            g.blit(WIDGETS, x + QUICK_X[i], y + QUICK_Y, 86, v, 23, 16);
        }
        // confirmar
        int base = depositar ? 118 : 70;
        int v = !puedeConfirmar() ? base + 32 : (dentro(rx, ry, CONF_X, CONF_Y, 104, 16) ? base + 16 : base);
        g.blit(WIDGETS, x + CONF_X, y + CONF_Y, 0, v, 104, 16);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) {
        long total = ClientBanco.total;
        g.drawString(font, "BANCO MILITAR", 30, 10, C_ETIQUETA, false);

        // saldo por moneda (ya convertido)
        Moneda[] ms = Moneda.values();
        for (int i = 0; i < 3; i++) {
            g.renderItem(new ItemStack(ms[i].item()), 16, FILAS[i][0]);
            g.drawString(font, ms[i].nombre, 40, FILAS[i][1], C_ETIQUETA, false);
            ajustado(g, Moneda.formato(ms[i].enSaldo(total)), 40, FILAS[i][2], 84, C_SALDO, false);
        }

        // panel de info
        ajustado(g, "Total: " + Moneda.formato(total) + " en cobre", 12, 132, 112, C_TOTAL, false);
        ajustado(g, "Último: " + (ClientBanco.ultimo.isEmpty() ? "—" : ClientBanco.ultimo), 12, 141, 112, C_SALDO, false);

        // pestañas
        centrado(g, "Retirar", TAB[0][0], TAB[0][1] + 4, 51, depositar ? C_GRIS : C_BLANCO);
        centrado(g, "Depositar", TAB[1][0], TAB[1][1] + 4, 51, depositar ? C_BLANCO : C_GRIS);

        // iconos del selector
        for (int i = 0; i < 3; i++) g.renderItem(new ItemStack(ms[i].item()), SEL_X[i] + 8, SEL_Y + 3);

        // etiqueta del monto
        String disp = depositar ? "Tienes: " + Moneda.formato(enInventario(sel())) : "En banco: " + Moneda.formato(sel().enSaldo(total));
        ajustado(g, "Monto · " + disp, 134, 74, 104, C_ETIQUETA, false);

        // botones rápidos
        for (int i = 0; i < 4; i++)
            centrado(g, QUICK_TXT[i], QUICK_X[i], QUICK_Y + 4, 23, i == 3 && maximo() <= 0 ? C_GRIS : C_BLANCO);

        // vista previa / mensaje del servidor
        if (ClientBanco.hayMensaje()) {
            ajustado(g, ClientBanco.mensaje, 134, 121, 104, ClientBanco.error ? C_ERROR : C_SALDO, false);
        } else {
            vistaPrevia(g, total);
        }

        // confirmar
        centrado(g, depositar ? "DEPOSITAR" : "RETIRAR", CONF_X, CONF_Y + 4, 104, puedeConfirmar() ? C_BLANCO : C_GRIS);

        g.drawString(font, "Inventario", 43, 155, C_ETIQUETA, false);
    }

    private void vistaPrevia(GuiGraphics g, long total) {
        int n = cantidad();
        Moneda m = sel();
        if (n <= 0) {
            ajustado(g, "Escribe un monto", 134, 121, 104, C_GRIS, false);
            return;
        }
        if (depositar) {
            int tengo = enInventario(m);
            if (tengo <= 0) ajustado(g, "No tienes " + m.nombre.toLowerCase() + " encima", 134, 121, 104, C_ERROR, false);
            else ajustado(g, "+" + Moneda.formato((long) Math.min(n, tengo) * m.valor) + " cobre al saldo", 134, 121, 104, C_TOTAL, false);
        } else {
            long alcanza = total / m.valor;
            if (alcanza <= 0) ajustado(g, "Saldo insuficiente", 134, 121, 104, C_ERROR, false);
            else if (n > alcanza) ajustado(g, "Solo alcanza para " + Moneda.formato(alcanza), 134, 121, 104, C_ERROR, false);
            else if (n > m.enSaldo(total)) ajustado(g, "Se cambiará moneda mayor", 134, 121, 104, C_TOTAL, false);
            else ajustado(g, "Recibirás " + Moneda.formato(n) + " de " + m.id, 134, 121, 104, C_TOTAL, false);
        }
    }

    private void centrado(GuiGraphics g, String s, int x, int y, int w, int color) {
        int sw = font.width(s);
        if (sw <= w - 2) g.drawString(font, s, x + (w - sw) / 2, y, color, false);
        else ajustado(g, s, x + 1, y, w - 2, color, false);
    }

    /** Dibuja el texto; si no entra en maxW lo achica para que no se salga del panel. */
    private void ajustado(GuiGraphics g, String s, int x, int y, int maxW, int color, boolean sombra) {
        int w = font.width(s);
        if (w <= maxW) {
            g.drawString(font, s, x, y, color, sombra);
            return;
        }
        float k = (float) maxW / w;
        g.pose().pushPose();
        g.pose().translate(x, y + (8 - 8 * k) / 2f, 0);
        g.pose().scale(k, k, 1);
        g.drawString(font, s, 0, 0, color, sombra);
        g.pose().popPose();
    }

    // ---------- input ----------

    private void clic() {
        if (minecraft != null) minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        double rx = mx - leftPos, ry = my - topPos;
        if (!dentro(rx, ry, CAMPO_X, CAMPO_Y, 104, 16) && getFocused() == monto) setFocused(null);
        if (button == 0) {
            for (int i = 0; i < 2; i++) {
                if (dentro(rx, ry, TAB[i][0], TAB[i][1], 51, 16)) {
                    if (depositar != (i == 1)) { depositar = i == 1; clic(); }
                    return true;
                }
            }
            for (int i = 0; i < 3; i++) {
                if (dentro(rx, ry, SEL_X[i], SEL_Y, 32, 22)) {
                    if (moneda != i) { moneda = i; clic(); }
                    return true;
                }
            }
            for (int i = 0; i < 4; i++) {
                if (dentro(rx, ry, QUICK_X[i], QUICK_Y, 23, 16)) {
                    if (i < 3) monto.setValue(QUICK_TXT[i]);
                    else if (maximo() > 0) monto.setValue(String.valueOf(Math.min(maximo(), BancoServer.MAX_POR_OPERACION)));
                    else return true;
                    clic();
                    return true;
                }
            }
            if (dentro(rx, ry, CONF_X, CONF_Y, 104, 16)) {
                if (puedeConfirmar()) { clic(); confirmar(); }
                return true;
            }
            if (dentro(rx, ry, CAMPO_X, CAMPO_Y, 104, 16)) {
                setFocused(monto);
                monto.setFocused(true);
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            confirmar();
            return true;
        }
        if (monto.isFocused() && key != GLFW.GLFW_KEY_ESCAPE) {
            monto.keyPressed(key, scan, mods);
            return true; // que la "E" no cierre la GUI mientras escribes
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (monto.isFocused()) return monto.charTyped(c, mods);
        return super.charTyped(c, mods);
    }
}
