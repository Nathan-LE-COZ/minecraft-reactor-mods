package com.newreactors.gui;

import com.newreactors.sim.reactor.ReactorAuxRules;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;

/**
 * Core catcher MK3 : 4 slots de corium à gauche, écran de télémétrie du cœur à droite, inventaire en bas.
 * Fond textures/gui/core_catcher.png (tools/gui_layouts.py, core_catcher_background).
 */
public class GuiCoreCatcher extends GuiContainer {

    private static final int W = 176, H = 166;
    private static final int TX = 60, TY = 24, LINE = 11;
    private final ContainerCoreCatcher c;

    public GuiCoreCatcher(ContainerCoreCatcher container) {
        super(container);
        this.c = container;
        this.xSize = W;
        this.ySize = H;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        renderHoveredToolTip(mouseX, mouseY);
    }

    private void renderHoveredToolTip(int mouseX, int mouseY) {
        if (mc.thePlayer.inventory.getItemStack() == null && getSlotUnderMouse() != null && getSlotUnderMouse().getHasStack()) {
            renderToolTip(getSlotUnderMouse().getStack(), mouseX, mouseY);
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        int x = guiLeft, y = guiTop;
        if (!GuiDraw.background("core_catcher", x, y, W, H)) {
            drawRect(x, y, x + W, y + H, 0xFF000000);
            drawRect(x + 1, y + 1, x + W - 1, y + H - 1, 0xFFC6C6C6);
            drawRect(x + 56, y + 20, x + 170, y + 70, 0xFF1E2524);
        }
        GlStateManager.color(1f, 1f, 1f, 1f);
        GuiDraw.led(this, x + W - 14, y + 7, state());
    }

    /** 0 vide, 1 corium récupérable, 2 corium en refroidissement, 3 réacteur absent. */
    private int state() {
        if (!c.isLinked()) return 3;
        if (c.coriumCount() == 0) return 0;
        return c.canExtract() ? 1 : 2;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        fontRendererObj.drawString(I18n.format("tile.newreactors.core_catcher.name"), 8, 7, 0x404040);
        row(t("corium"), c.coriumCount() + " / " + ReactorAuxRules.CATCHER_SLOTS * 64, TY);
        row(t("heat"), c.isLinked() ? String.format("%.1f %%", c.getHeat10() / 10.0) : "-", TY + LINE);
        row(t("core_temp"), c.isLinked() ? c.getTemp() + " °C" : "-", TY + 2 * LINE);
        String msg;
        if (!c.isLinked()) msg = t("reactor_invalid");
        else if (c.coriumCount() == 0) msg = t("catcher_ready");
        else if (c.canExtract()) msg = t("corium_extractable");
        else msg = t("corium_cooling", (int) ReactorAuxRules.CORIUM_EXTRACT_MAX_HEAT);
        fontRendererObj.drawString(fontRendererObj.trimStringToWidth(msg, W - TX - 10), TX, TY + 3 * LINE + 2, GuiDraw.STATE_COLORS[state()]);
        fontRendererObj.drawString(I18n.format("container.inventory"), 7, ContainerCoreCatcher.INV_TOP - 10, 0x383838);
    }

    private void row(String label, String value, int y) {
        fontRendererObj.drawString(label, TX, y, GuiDraw.LABEL);
        fontRendererObj.drawString(value, W - 10 - fontRendererObj.getStringWidth(value), y, GuiDraw.VALUE);
    }

    private static String t(String key, Object... args) { return I18n.format("gui.newreactors.info." + key, args); }
}
