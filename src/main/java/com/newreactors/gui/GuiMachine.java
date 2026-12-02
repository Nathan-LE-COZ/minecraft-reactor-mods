package com.newreactors.gui;

import com.newreactors.core.NewReactors;
import com.newreactors.sim.chem.MachineType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;

public class GuiMachine extends GuiContainer {

    private static final ResourceLocation TEX = new ResourceLocation(NewReactors.MODID, "textures/gui/machine.png");
    private final ContainerMachine container;
    private final MachineType type;

    public GuiMachine(ContainerMachine container, MachineType type) {
        super(container);
        this.container = container;
        this.type = type;
        this.xSize = 176;
        this.ySize = 166;
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
        // texture au format exact du fond (pas 256x256) : UV en pixels de l'image
        drawModalRectWithCustomSizedTexture(guiLeft, guiTop, 0, 0, xSize, ySize, xSize, ySize);

        int x = guiLeft, y = guiTop;
        // Progression : flèche horizontale entre les deux slots
        int w = (int) (22 * container.getProgressFraction());
        Gui.drawRect(x + 66, y + 40, x + 66 + w, y + 46, 0xFF55FF55);

        // Énergie : barre verticale à gauche
        int maxE = Math.max(1, container.getEnergyMax());
        int eh = (int) (60L * container.getEnergy() / maxE);
        Gui.drawRect(x + 8, y + 74 - eh, x + 14, y + 74, 0xFFFFAA00);

        // Réservoirs : entrée, sortie, queues (barres de 60 px pour 10 000 mB)
        drawTank(x + 152, y + 14, container.getTankIn(), 0xFF3399FF);
        drawTank(x + 160, y + 14, container.getTankOut(), 0xFF33FFAA);
        drawTank(x + 168, y + 14, container.getTankTails(), 0xFFAAAAAA);
    }

    private void drawTank(int x, int y, int amount, int color) {
        int h = (int) (56L * amount / 10000L);
        Gui.drawRect(x, y + 56 - h, x + 5, y + 56, color);
        Gui.drawRect(x - 1, y - 1, x + 6, y, 0xFF000000);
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
