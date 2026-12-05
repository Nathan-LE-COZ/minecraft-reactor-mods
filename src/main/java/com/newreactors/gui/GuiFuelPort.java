package com.newreactors.gui;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;

/**
 * Ports combustible : 8 emplacements du contrôleur à gauche, écran (palier, neufs, usés, corium, état) à droite.
 * Fond textures/gui/fuel_port.png (tools/gui_layouts.py, fuel_port_background).
 */
public class GuiFuelPort extends GuiContainer {

    private static final int W = 176, H = 166;
    private static final int TX = 93, TY = 24, LINE = 11;
    private final ContainerFuelPort c;
    private final String title;

    public GuiFuelPort(ContainerFuelPort container, String titleKey) {
        super(container);
        this.c = container;
        this.title = titleKey;
        this.xSize = W;
        this.ySize = H;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        if (mc.thePlayer.inventory.getItemStack() == null && getSlotUnderMouse() != null && getSlotUnderMouse().getHasStack()) {
            renderToolTip(getSlotUnderMouse().getStack(), mouseX, mouseY);
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        int x = guiLeft, y = guiTop;
        if (!GuiDraw.background("fuel_port", x, y, W, H)) {
            drawRect(x, y, x + W, y + H, 0xFF000000);
            drawRect(x + 1, y + 1, x + W - 1, y + H - 1, 0xFFC6C6C6);
            drawRect(x + 89, y + 20, x + 170, y + 70, 0xFF1E2524);
        }
        GlStateManager.color(1f, 1f, 1f, 1f);
        GuiDraw.led(this, x + W - 14, y + 7, state());
    }

    /** 0 vide, 1 en production, 2 à l'arrêt ou déchets en attente, 3 non relié. */
    private int state() {
        if (!c.isLinked()) return 3;
        if (c.isOutput() && c.count(1) + c.count(2) > 0) return 2;
        if (c.isRunning()) return 1;
        return c.count(0) > 0 ? 2 : 0;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        fontRendererObj.drawString(fontRendererObj.trimStringToWidth(I18n.format(title), W - 30), 8, 7, 0x404040);
        row(t("reactor"), c.isLinked() ? "MK" + (c.getTier() + 1) : "-", TY);
        row(t("fresh"), String.valueOf(c.count(0)), TY + LINE);
        row(t("spent"), String.valueOf(c.count(1)), TY + 2 * LINE);
        row(t("corium"), String.valueOf(c.count(2)), TY + 3 * LINE);
        String hint = I18n.format(c.isOutput() ? "gui.newreactors.fuel_port.hint_out" : "gui.newreactors.fuel_port.hint_in");
        fontRendererObj.drawString(fontRendererObj.trimStringToWidth(hint, 80), 8, 66, 0x404040);
        fontRendererObj.drawString(I18n.format("container.inventory"), 7, ContainerFuelPort.INV_TOP - 10, 0x383838);
    }

    private void row(String label, String value, int y) {
        fontRendererObj.drawString(label, TX, y, GuiDraw.LABEL);
        fontRendererObj.drawString(value, W - 10 - fontRendererObj.getStringWidth(value), y, GuiDraw.VALUE);
    }

    private static String t(String key) { return I18n.format("gui.newreactors.info." + key); }
}
