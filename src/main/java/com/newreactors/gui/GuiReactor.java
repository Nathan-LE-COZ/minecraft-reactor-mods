package com.newreactors.gui;

import com.newreactors.sim.reactor.ReactorThermal;
import com.newreactors.core.NewReactors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;

public class GuiReactor extends GuiContainer {

    private static final ResourceLocation TEX = new ResourceLocation(NewReactors.MODID, "textures/gui/reactor_controller.png");
    private final ContainerReactor container;

    public GuiReactor(ContainerReactor container) {
        super(container);
        this.container = container;
        this.xSize = 176;
        this.ySize = 166;
    }

    @Override
    public void initGui() {
        super.initGui();
        int x = guiLeft, y = guiTop;
        buttonList.add(new GuiButton(ContainerReactor.BTN_SCRAM, x + 16, y + 52, 70, 20, I18n.format("gui.newreactors.scram")));
        buttonList.add(new GuiButton(ContainerReactor.BTN_RESET, x + 90, y + 52, 70, 20, I18n.format("gui.newreactors.reset")));
        buttonList.add(new GuiButton(ContainerReactor.BTN_RODS_DOWN, x + 16, y + 80, 70, 20, I18n.format("gui.newreactors.rod_minus")));
        buttonList.add(new GuiButton(ContainerReactor.BTN_RODS_UP, x + 90, y + 80, 70, 20, I18n.format("gui.newreactors.rod_plus")));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        super.actionPerformed(button);
        // envoie l'ID du bouton au serveur (Container.enchantItem)
        Minecraft.getMinecraft().playerController.sendEnchantPacket(container.windowId, button.id);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = I18n.format("gui.newreactors.reactor");
        fontRendererObj.drawString(title, xSize / 2 - fontRendererObj.getStringWidth(title) / 2, 6, 0xFFFFFF);

        int heatColor = heatColor(ReactorThermal.Alert.values()[container.getAlertOrdinal()]);
        fontRendererObj.drawString(I18n.format("gui.newreactors.heat", String.format("%.1f", container.getHeatPercent100() / 100.0)), 16, 110, heatColor);
        fontRendererObj.drawString(I18n.format("gui.newreactors.rods", String.format("%.0f", container.getRodsPercent100() / 1.0)), 16, 120, 0xFFFFFF);
        fontRendererObj.drawString(I18n.format("gui.newreactors.output", container.getOutput()), 90, 110, 0xFFFFFF);
        String status = I18n.format(container.isValid() ? "gui.newreactors.status.valid" : "gui.newreactors.status.invalid");
        fontRendererObj.drawString(status, 90, 120, container.isValid() ? 0x55FF55 : 0xFF5555);
    }

    private static int heatColor(ReactorThermal.Alert alert) {
        switch (alert) {
            case WARNING: return 0xFFFF55;
            case DAMAGE: return 0xFF8800;
            case MELTDOWN: return 0xFF2222;
            default: return 0x55FF55;
        }
    }
}
