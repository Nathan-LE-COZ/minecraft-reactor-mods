package com.newreactors.gui;

import com.newreactors.core.NewReactors;
import com.newreactors.sim.chem.MachineType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;

public class GuiMachine extends GuiContainer {

    private static final ResourceLocation TEX = new ResourceLocation(NewReactors.MODID, "textures/gui/machine.png");
    /** Texture 256×256 : fond en (0,0), sprites à droite (voir tools/gen_content.py). */
    private static final int TEX_SIZE = 256;
    private final ContainerMachine container;
    private final MachineType type;
    private GuiButton btnIn, btnOut;

    public GuiMachine(ContainerMachine container, MachineType type) {
        super(container);
        this.container = container;
        this.type = type;
        this.xSize = 176;
        this.ySize = 190; // ligne de faces à y 78 ; inventaire à y 108
    }

    @Override
    public void initGui() {
        super.initGui();
        btnIn = new GuiButton(ContainerMachine.BTN_FACE_IN, guiLeft + 34, guiTop + 78, 62, 16, "");
        btnOut = new GuiButton(ContainerMachine.BTN_FACE_OUT, guiLeft + 100, guiTop + 78, 62, 16, "");
        buttonList.add(btnIn);
        buttonList.add(btnOut);
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        btnIn.displayString = I18n.format("gui.newreactors.face_in", GuiReactor.faceName(container.getFaceIn()));
        btnOut.displayString = I18n.format("gui.newreactors.face_out", GuiReactor.faceName(container.getFaceOut()));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws java.io.IOException {
        super.actionPerformed(button);
        net.minecraft.client.Minecraft.getMinecraft().playerController.sendEnchantPacket(container.windowId, button.id);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
        // texture au format exact du fond (pas 256x256) : UV en pixels de l'image
        drawModalRectWithCustomSizedTexture(guiLeft, guiTop, 0, 0, xSize, ySize, TEX_SIZE, TEX_SIZE);

        int x = guiLeft, y = guiTop;
        // Progression : flèche pleine (sprite 176,0) découpée selon l'avancement
        int w = (int) (24 * container.getProgressFraction());
        if (w > 0) drawModalRectWithCustomSizedTexture(x + 66, y + 36, 176, 0, w, 16, TEX_SIZE, TEX_SIZE);

        // Énergie : barre verticale à gauche (sprite 176,16, rempli par le bas)
        int maxE = Math.max(1, container.getEnergyMax());
        int eh = (int) (60L * container.getEnergy() / maxE);
        if (eh > 0) drawModalRectWithCustomSizedTexture(x + 8, y + 74 - eh, 176, 16 + 60 - eh, 6, eh, TEX_SIZE, TEX_SIZE);

        // Réservoirs : entrée, sortie, queues (barres de 60 px pour 10 000 mB)
        drawTank(x + 152, y + 14, container.getTankIn(), 0xFF3399FF);
        drawTank(x + 160, y + 14, container.getTankOut(), 0xFF33FFAA);
        drawTank(x + 168, y + 14, container.getTankTails(), 0xFFAAAAAA);
    }

    private void drawTank(int x, int y, int amount, int color) {
        int h = (int) (56L * amount / 10000L);
        Gui.drawRect(x, y + 56 - h, x + 5, y + 56, color);
        if (h > 1) Gui.drawRect(x, y + 56 - h, x + 5, y + 57 - h, 0x60FFFFFF); // ménisque
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = I18n.format("gui.newreactors.machine." + type.id);
        fontRendererObj.drawString(title, xSize / 2 - fontRendererObj.getStringWidth(title) / 2, 6, 0xFFFFFF);
        // progression sous la flèche ; énergie et réservoirs en infobulle (plus de texte sur l'inventaire)
        fontRendererObj.drawString(String.format("%.0f %%", container.getProgressFraction() * 100), 66, 52, 0xFFFFFF);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(mouseX, mouseY, partialTicks);
        java.util.List<String> tip = null;
        if (isPointInRegion(8, 14, 6, 60, mouseX, mouseY)) {
            tip = java.util.Collections.singletonList(I18n.format("gui.newreactors.energy", container.getEnergy(), container.getEnergyMax()));
        } else if (isPointInRegion(152, 14, 5, 56, mouseX, mouseY)) {
            tip = java.util.Collections.singletonList(I18n.format("gui.newreactors.tank_in") + " : " + container.getTankIn() + " / 10000 mB");
        } else if (isPointInRegion(160, 14, 5, 56, mouseX, mouseY)) {
            tip = java.util.Collections.singletonList(I18n.format("gui.newreactors.tank_out") + " : " + container.getTankOut() + " / 10000 mB");
        } else if (isPointInRegion(168, 14, 5, 56, mouseX, mouseY)) {
            tip = java.util.Collections.singletonList(I18n.format("gui.newreactors.tank_tails") + " : " + container.getTankTails() + " / 10000 mB");
        }
        if (tip != null) drawHoveringText(tip, mouseX, mouseY);
    }
}
