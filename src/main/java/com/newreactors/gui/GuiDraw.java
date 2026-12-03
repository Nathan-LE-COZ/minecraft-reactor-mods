package com.newreactors.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

/** Dessin commun de la charte GUI : jauges verticales, LED d'état, formats numériques. */
public final class GuiDraw {

    /** Couleurs d'état (texte) : arrêt, actif, attente, bloqué — même ordre que MachineStatus et les LED. */
    public static final int[] STATE_COLORS = {0x919994, 0x8EE5B9, 0xFFBE5A, 0xFF776C};
    public static final int LABEL = 0xBEC9C3, VALUE = 0xF4F4E9;

    private GuiDraw() {}

    /** Jauge compacte ou pleine hauteur, alimentée par la même feuille de sprites. */
    public static void gauge(int frameX, int y, int height, int fillU, double fraction, int tint) {
        int h = (int) Math.round(height * Math.max(0, Math.min(1, fraction)));
        int x = frameX + 2;
        Minecraft.getMinecraft().getTextureManager().bindTexture(FlatButton.SPRITES);
        GlStateManager.enableBlend();
        if (h > 0) {
            if (tint >= 0) {
                GlStateManager.color(((tint >> 16) & 255) / 255f, ((tint >> 8) & 255) / 255f, (tint & 255) / 255f, 1f);
            } else {
                GlStateManager.color(1f, 1f, 1f, 1f);
            }
            int sourceHeight = Math.max(1, Math.round(h * GuiLayouts.FILL_H / (float) height));
            int top = y + height - h;
            Gui.drawScaledCustomSizeModalRect(x, top, fillU, GuiLayouts.SPR_FILL_V + GuiLayouts.FILL_H - sourceHeight,
                    8, sourceHeight, 8, h, 256, 256);
            GlStateManager.color(1f, 1f, 1f, 1f);
            if (h > 1) Gui.drawRect(x, top, x + 8, top + 1, 0xC0FFFFFF);
        }
        for (int step = 1; step <= 3; step++) {
            int tickY = y + height - 1 - height * step / 4;
            Gui.drawRect(x + 6, tickY, x + 9, tickY + 1, step == 2 ? 0xFFACBEBA : 0xFF748788);
        }
    }

    /** Hachures « indisponible » sur une jauge. */
    public static void gaugeNA(int frameX, int y, int height) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(FlatButton.SPRITES);
        GlStateManager.enableBlend();
        GlStateManager.color(1f, 1f, 1f, 1f);
        Gui.drawScaledCustomSizeModalRect(frameX + 2, y, GuiLayouts.SPR_NA_U, GuiLayouts.SPR_FILL_V,
                8, GuiLayouts.FILL_H, 8, height, 256, 256);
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

    /**
     * Fond texturé optionnel (textures/gui/{name}.png, 256×256) : dessiné s'il existe, sinon renvoie false
     * et le GUI dessine son fond par le code. Le résultat est mis en cache par nom.
     */
    public static boolean background(String name, int x, int y, int w, int h) {
        Boolean ok = BG_CACHE.get(name);
        net.minecraft.util.ResourceLocation loc = new net.minecraft.util.ResourceLocation(com.newreactors.core.NewReactors.MODID, "textures/gui/" + name + ".png");
        if (ok == null) {
            try {
                Minecraft.getMinecraft().getResourceManager().getResource(loc);
                ok = Boolean.TRUE;
            } catch (java.io.IOException e) {
                ok = Boolean.FALSE;
            }
            BG_CACHE.put(name, ok);
        }
        if (!ok) return false;
        Minecraft.getMinecraft().getTextureManager().bindTexture(loc);
        GlStateManager.color(1f, 1f, 1f, 1f);
        Gui.drawModalRectWithCustomSizedTexture(x, y, 0, 0, w, h, 256, 256);
        return true;
    }

    private static final java.util.Map<String, Boolean> BG_CACHE = new java.util.HashMap<>();

    /** Point dans un rectangle relatif au GUI. */
    public static boolean in(int mx, int my, int left, int top, int x, int y, int w, int h) {
        return mx >= left + x && mx < left + x + w && my >= top + y && my < top + y + h;
    }
}
