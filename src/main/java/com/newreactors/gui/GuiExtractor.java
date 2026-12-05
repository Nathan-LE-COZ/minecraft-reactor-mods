package com.newreactors.gui;

import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;

/** Extracteur : filtre 3×3 à gauche, écran (mode, face avant, débit) et bouton liste blanche / noire à droite. */
public class GuiExtractor extends GuiContainer {

    private static final int W = 176, H = 174, TX = 78, TY = 24, LINE = 11;
    private static final String[] FACES = {"down", "up", "north", "south", "west", "east"};
    private final ContainerExtractor c;
    private FlatButton mode;

    public GuiExtractor(ContainerExtractor container) {
        super(container);
        this.c = container;
        this.xSize = W;
        this.ySize = H;
    }

    @Override
    public void initGui() {
        super.initGui();
        mode = new FlatButton(ContainerExtractor.BTN_MODE, guiLeft + 74, guiTop + 64, 96, "", 0);
        buttonList.add(mode);
    }

    @Override
    protected void actionPerformed(net.minecraft.client.gui.GuiButton button) throws IOException {
        super.actionPerformed(button);
        Minecraft.getMinecraft().playerController.sendEnchantPacket(inventorySlots.windowId, button.id);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        mode.displayString = I18n.format(c.isWhitelist() ? "gui.newreactors.extractor.whitelist" : "gui.newreactors.extractor.blacklist");
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        if (mc.thePlayer.inventory.getItemStack() == null && getSlotUnderMouse() != null && getSlotUnderMouse().getHasStack()) {
            renderToolTip(getSlotUnderMouse().getStack(), mouseX, mouseY);
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        int x = guiLeft, y = guiTop;
        if (!GuiDraw.background("item_extractor", x, y, W, H)) {
            drawRect(x, y, x + W, y + H, 0xFF000000);
            drawRect(x + 1, y + 1, x + W - 1, y + H - 1, 0xFFC6C6C6);
            drawRect(x + 74, y + 20, x + 170, y + 60, 0xFF1E2524);
        }
        GlStateManager.color(1f, 1f, 1f, 1f);
        GuiDraw.led(this, x + W - 14, y + 7, c.getMoved() > 0 ? 1 : 2);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        fontRendererObj.drawString(I18n.format("tile.newreactors.item_extractor.name"), 8, 7, 0x404040);
        row(I18n.format("gui.newreactors.extractor.mode"),
                I18n.format(c.isWhitelist() ? "gui.newreactors.extractor.only" : "gui.newreactors.extractor.except"), TY);
        row(I18n.format("gui.newreactors.extractor.front"), I18n.format("gui.newreactors.face." + FACES[Math.max(0, Math.min(5, c.getFace()))]), TY + LINE);
        row(I18n.format("gui.newreactors.extractor.moved"), c.getMoved() + " / " + com.newreactors.block.ItemExtractorTile.BATCH, TY + 2 * LINE);
        fontRendererObj.drawString(I18n.format("container.inventory"), 7, ContainerExtractor.INV_TOP - 10, 0x383838);
    }

    private void row(String label, String value, int y) {
        fontRendererObj.drawString(label, TX, y, GuiDraw.LABEL);
        fontRendererObj.drawString(value, W - 10 - fontRendererObj.getStringWidth(value), y, GuiDraw.VALUE);
    }
}
