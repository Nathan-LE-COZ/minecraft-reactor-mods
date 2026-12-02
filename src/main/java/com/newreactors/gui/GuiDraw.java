package com.newreactors.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

/** Dessin commun de la charte GUI : jauges verticales, LED d'état, formats numériques. */
public final class GuiDraw {

    /** Couleurs d'état (texte) : arrêt, actif, attente, bloqué — même ordre que MachineStatus et les LED. */
    public static final int[] STATE_COLORS = {0x808080, 0x55FF55, 0xFFAA00, 0xFF5555};
    public static final int LABEL = 0xA0A6B0, VALUE = 0xFFFFFF;

    private GuiDraw() {}

    /**
     * Remplissage d'une jauge (cadre déjà dans le fond) : sprite 8×80 rempli par le bas, ménisque, graduations.
     * @param frameX x absolu du cadre (12 px) ; frameTop y absolu du haut du GUI
     * @param fillU  colonne du sprite (GuiLayouts.SPR_FILL_*_U)
     * @param tint   0xRRGGBB pour le sprite fluide (gris), -1 sinon
     */
    public static void gauge(Gui gui, int frameX, int guiTop, int fillU, double fraction, int tint) {
        int h = (int) Math.round(GuiLayouts.FILL_H * Math.max(0, Math.min(1, fraction)));
        int x = frameX + 2, y = guiTop + GuiLayouts.FILL_Y0;
        Minecraft.getMinecraft().getTextureManager().bindTexture(FlatButton.SPRITES);
        GlStateManager.enableBlend();
        if (h > 0) {
            if (tint >= 0) {
                GlStateManager.color(((tint >> 16) & 255) / 255f, ((tint >> 8) & 255) / 255f, (tint & 255) / 255f, 1f);
            } else {
                GlStateManager.color(1f, 1f, 1f, 1f);
            }
            gui.drawTexturedModalRect(x, y + GuiLayouts.FILL_H - h, fillU,
                    GuiLayouts.SPR_FILL_V + GuiLayouts.FILL_H - h, 8, h);
            GlStateManager.color(1f, 1f, 1f, 1f);
            if (h > 1) Gui.drawRect(x, y + GuiLayouts.FILL_H - h, x + 8, y + GuiLayouts.FILL_H - h + 1, 0xC0FFFFFF);
            Minecraft.getMinecraft().getTextureManager().bindTexture(FlatButton.SPRITES);
        }
        GlStateManager.color(1f, 1f, 1f, 1f);
        gui.drawTexturedModalRect(x, y, GuiLayouts.SPR_TICKS_U, GuiLayouts.SPR_FILL_V, 8, GuiLayouts.FILL_H);
    }

    /** Hachures « indisponible » sur une jauge. */
    public static void gaugeNA(Gui gui, int frameX, int guiTop) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(FlatButton.SPRITES);
        GlStateManager.enableBlend();
        GlStateManager.color(1f, 1f, 1f, 1f);
        gui.drawTexturedModalRect(frameX + 2, guiTop + GuiLayouts.FILL_Y0, GuiLayouts.SPR_NA_U, GuiLayouts.SPR_FILL_V, 8, GuiLayouts.FILL_H);
    }

    /** LED 6×6 : 0 arrêt, 1 actif, 2 attente, 3 bloqué. */
    public static void led(Gui gui, int x, int y, int state) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(FlatButton.SPRITES);
        GlStateManager.color(1f, 1f, 1f, 1f);
        int s = Math.max(0, Math.min(3, state));
        gui.drawTexturedModalRect(x, y, GuiLayouts.SPR_LED_U + 6 * s, 0, 6, 6);
    }

    /** Couleur d'un fluide par id Forge (-1 = aucun). */
    public static int fluidColor(int fluidId) {
        Fluid f = fluidId < 0 ? null : FluidRegistry.getFluid(fluidId);
        return GuiLayouts.fluidColor(f == null ? null : f.getName());
    }

    /** Nom traduit d'un fluide par id Forge, null si aucun. */
    public static String fluidName(int fluidId) {
        Fluid f = fluidId < 0 ? null : FluidRegistry.getFluid(fluidId);
        return f == null ? null : f.getLocalizedName(new net.minecraftforge.fluids.FluidStack(f, 1));
    }

    /** Nombre compact : 950, 12.3k, 4.50M. */
    public static String compact(double v) {
        double a = Math.abs(v);
        if (a >= 10_000_000) return String.format("%.1fM", v / 1_000_000);
        if (a >= 1_000_000) return String.format("%.2fM", v / 1_000_000);
        if (a >= 10_000) return String.format("%.1fk", v / 1_000);
        return String.format("%.0f", v);
    }

    /** Durée en ticks : « 16 s », « 4 min 05 », « - » si négative. */
    public static String duration(int ticks) {
        if (ticks < 0) return "-";
        int s = (ticks + 19) / 20;
        return s < 60 ? s + " s" : String.format("%d min %02d", s / 60, s % 60);
    }

    /** Point dans un rectangle relatif au GUI. */
    public static boolean in(int mx, int my, int left, int top, int x, int y, int w, int h) {
        return mx >= left + x && mx < left + x + w && my >= top + y && my < top + y + h;
    }
}
