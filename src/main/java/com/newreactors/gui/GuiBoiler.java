package com.newreactors.gui;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;

import java.util.Arrays;

/**
 * Chaudière de démarrage (176×166) : foyer + slot combustible à gauche, jauges eau / vapeur, écran, inventaire.
 * Fond textures/gui/fuel_boiler.png (tools/gui_layouts.py, boiler_background).
 */
public class GuiBoiler extends GuiContainer {

    private static final int W = 176, H = 166;
    public static final int GAUGE_Y = 22, GAUGE_H = 44, WATER_X = 58, STEAM_X = 74;
    public static final int FLAME_X = 23, FLAME_Y = 29;
    private static final int TX = 94, TY = 24, LINE = 11;
    private final ContainerBoiler c;

    public GuiBoiler(ContainerBoiler container) {
        super(container);
        this.c = container;
        this.xSize = W;
        this.ySize = H;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        if (GuiDraw.in(mouseX, mouseY, guiLeft, guiTop, WATER_X, GAUGE_Y, 12, GAUGE_H)) {
            drawHoveringText(Arrays.asList(t("boiler_water"), c.get(ContainerBoiler.WATER) + " / " + c.get(ContainerBoiler.WATER_CAP) + " mB"), mouseX, mouseY);
        } else if (GuiDraw.in(mouseX, mouseY, guiLeft, guiTop, STEAM_X, GAUGE_Y, 12, GAUGE_H)) {
            drawHoveringText(Arrays.asList(t("boiler_steam"), c.get(ContainerBoiler.STEAM) + " / " + c.get(ContainerBoiler.STEAM_CAP) + " mB"), mouseX, mouseY);
        } else if (mc.thePlayer.inventory.getItemStack() == null && getSlotUnderMouse() != null && getSlotUnderMouse().getHasStack()) {
            renderToolTip(getSlotUnderMouse().getStack(), mouseX, mouseY);
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        int x = guiLeft, y = guiTop;
        if (!GuiDraw.background("fuel_boiler", x, y, W, H)) {
            drawRect(x, y, x + W, y + H, 0xFF000000);
            drawRect(x + 1, y + 1, x + W - 1, y + H - 1, 0xFFC6C6C6);
            drawRect(x + TX - 4, y + 20, x + W - 7, y + 70, 0xFF1E2524);
            drawRect(x + WATER_X, y + GAUGE_Y - 2, x + WATER_X + 12, y + GAUGE_Y + GAUGE_H + 2, 0xFF162028);
            drawRect(x + STEAM_X, y + GAUGE_Y - 2, x + STEAM_X + 12, y + GAUGE_Y + GAUGE_H + 2, 0xFF162028);
        }
        // flamme : hauteur = chauffe restante (comme le four vanilla)
        int max = c.get(ContainerBoiler.BURN_MAX), burn = c.get(ContainerBoiler.BURN);
        if (max > 0 && burn > 0) {
            int h = Math.max(1, Math.round(13f * burn / max));
            boolean lit = c.get(ContainerBoiler.LAST) > 0;
            drawRect(x + FLAME_X, y + FLAME_Y + 13 - h, x + FLAME_X + 13, y + FLAME_Y + 13, lit ? 0xFFFF9A2E : 0xFF7A5A3A);
            if (lit && h > 3) drawRect(x + FLAME_X + 4, y + FLAME_Y + 13 - h + 3, x + FLAME_X + 9, y + FLAME_Y + 13, 0xFFFFE07A);
        }
        GuiDraw.gauge(x + WATER_X, y + GAUGE_Y, GAUGE_H, GuiLayouts.SPR_FILL_FLUID_U, frac(ContainerBoiler.WATER, ContainerBoiler.WATER_CAP),
                GuiLayouts.fluidColor("water"));
        GuiDraw.gauge(x + STEAM_X, y + GAUGE_Y, GAUGE_H, GuiLayouts.SPR_FILL_FLUID_U, frac(ContainerBoiler.STEAM, ContainerBoiler.STEAM_CAP),
                GuiLayouts.fluidColor("clean_steam"));
        GlStateManager.color(1f, 1f, 1f, 1f);
        GuiDraw.led(this, x + W - 14, y + 7, state());
    }

    private double frac(int v, int cap) {
        return c.get(cap) <= 0 ? 0 : (double) c.get(v) / c.get(cap);
    }

    /** 0 éteinte, 1 chauffe, 2 en veille (pas d'eau ou vapeur pleine), 3 sans combustible. */
    private int state() {
        if (c.get(ContainerBoiler.LAST) > 0) return 1;
        if (c.get(ContainerBoiler.BURN) > 0) return 2;
        return c.getSlot(0).getHasStack() ? 2 : 0;
    }

    private String message() {
        if (c.get(ContainerBoiler.LAST) > 0) return t("boiler_running", c.get(ContainerBoiler.LAST));
        if (c.get(ContainerBoiler.WATER) < com.newreactors.sim.power.BoilerModel.WATER_PER_TICK) return t("boiler_no_water");
        if (c.get(ContainerBoiler.STEAM_CAP) - c.get(ContainerBoiler.STEAM) < com.newreactors.sim.power.BoilerModel.STEAM_PER_TICK) return t("boiler_steam_full");
        return t("boiler_no_fuel");
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        fontRendererObj.drawString(I18n.format("tile.newreactors.fuel_boiler.name"), 8, 7, 0x404040);
        row(t("boiler_water"), GuiDraw.compact(c.get(ContainerBoiler.WATER)) + " mB", TY);
        row(t("boiler_steam"), GuiDraw.compact(c.get(ContainerBoiler.STEAM)) + " mB", TY + LINE);
        row(t("boiler_burn"), GuiDraw.duration(c.get(ContainerBoiler.BURN)), TY + 2 * LINE);
        String msg = fontRendererObj.trimStringToWidth(message(), W - TX - 9);
        fontRendererObj.drawString(msg, TX, TY + 3 * LINE + 2, GuiDraw.STATE_COLORS[state()]);
        fontRendererObj.drawString(I18n.format("container.inventory"), 7, ContainerBoiler.INV_TOP - 10, 0x383838);
    }

    private void row(String label, String value, int y) {
        fontRendererObj.drawString(label, TX, y, GuiDraw.LABEL);
        fontRendererObj.drawString(value, W - 10 - fontRendererObj.getStringWidth(value), y, GuiDraw.VALUE);
    }

    private static String t(String key, Object... args) { return I18n.format("gui.newreactors.info." + key, args); }
}
