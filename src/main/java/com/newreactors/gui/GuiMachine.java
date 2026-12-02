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
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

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
        fontRendererObj.drawString(I18n.format("gui.newreactors.progress", String.format("%.0f", container.getProgressFraction() * 100)), 8, 20, 0xFFFFFF);
        fontRendererObj.drawString(I18n.format("gui.newreactors.energy", container.getEnergy(), container.getEnergyMax()), 8, 76 + 4, 0xFFFFFF);
        fontRendererObj.drawString(I18n.format("gui.newreactors.tank_in"), 150, 74, 0xFFFFFF);
        fontRendererObj.drawString(I18n.format("gui.newreactors.tank_out"), 150, 84, 0xFFFFFF);
        fontRendererObj.drawString(I18n.format("gui.newreactors.tank_tails"), 150, 94, 0xFFFFFF);
    }
}
