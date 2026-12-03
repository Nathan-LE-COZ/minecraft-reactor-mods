package com.newreactors.gui;

import com.newreactors.core.NewReactors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

/**
 * Bouton plat de la charte GUI (14 px de haut) : fond tiré de gui_sprites.png (normal / survol / désactivé),
 * puce de couleur optionnelle à gauche (bleu = entrée, orange = sortie, rouge = SCRAM…).
 */
public class FlatButton extends GuiButton {

    public static final ResourceLocation SPRITES = new ResourceLocation(NewReactors.MODID, "textures/gui/gui_sprites.png");
    public static final int HEIGHT = 14;

    /** Couleur de la puce (0xRRGGBB), 0 = pas de puce. */
    public int chip;
    public boolean danger;
    /** Infobulle (texte déjà traduit), null = aucune. */
    public String tooltip;

    public FlatButton(int id, int x, int y, int width, String text, int chip) {
        super(id, x, y, width, HEIGHT, text);
        this.chip = chip;
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY) {
        if (!visible) return;
        hovered = mouseX >= xPosition && mouseY >= yPosition && mouseX < xPosition + width && mouseY < yPosition + height;
        int state = !enabled ? 2 : hovered ? 1 : 0;
        int v = (danger ? GuiLayouts.SPR_DANGER_V : GuiLayouts.SPR_BTN_V)[state];
        mc.getTextureManager().bindTexture(SPRITES);
        GlStateManager.color(1f, 1f, 1f, 1f);
        GlStateManager.enableBlend();
        int half = width / 2;
        drawTexturedModalRect(xPosition, yPosition, 0, v, half, HEIGHT);
        drawTexturedModalRect(xPosition + half, yPosition, 200 - (width - half), v, width - half, HEIGHT);
        int textLeft = xPosition;
        if (chip != 0) {
            drawRect(xPosition + 3, yPosition + 3, xPosition + 6, yPosition + 11, 0xFF000000 | chip);
            textLeft += 5;
        }
        FontRenderer fr = mc.fontRendererObj;
        int color = !enabled ? 0x343B37 : packedFGColour != 0 ? packedFGColour : danger ? 0xFFF4E8 : 0x202824;
        int areaW = xPosition + width - textLeft;
        fr.drawString(displayString, textLeft + (areaW - fr.getStringWidth(displayString)) / 2, yPosition + 3, color);
        GlStateManager.color(1f, 1f, 1f, 1f);
    }
}
