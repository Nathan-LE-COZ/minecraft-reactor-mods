package com.newreactors.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;

/** Bascule à 2 cases (style Reactor Info) + libellé : marche = case droite verte, arrêt = case gauche rouge. */
public class FlatToggle extends GuiButton {

    public boolean on;
    public String tooltip;

    public FlatToggle(int id, int x, int y, int width, String label) {
        super(id, x, y, width, 12, label);
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY) {
        if (!visible) return;
        hovered = mouseX >= xPosition && mouseY >= yPosition && mouseX < xPosition + width && mouseY < yPosition + height;
        mc.getTextureManager().bindTexture(FlatButton.SPRITES);
        GlStateManager.color(1f, 1f, 1f, 1f);
        drawTexturedModalRect(xPosition, yPosition + 2, GuiLayouts.SPR_TOGGLE_U,
                on ? GuiLayouts.SPR_TOGGLE_ON_V : GuiLayouts.SPR_TOGGLE_OFF_V, 16, 8);
        int color = !enabled ? 0x707070 : hovered ? 0xFFFFA0 : on ? 0x55FF55 : 0xFF5555;
        mc.fontRendererObj.drawString(displayString, xPosition + 20, yPosition + 2, color);
    }
}
