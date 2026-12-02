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
    private GuiButton btnCoolant, btnBoron, btnSteam;

    public GuiReactor(ContainerReactor container) {
        super(container);
        this.container = container;
        this.xSize = 176;
        this.ySize = 220; // zone de contrôle + ligne faces ; inventaire à y 138
    }

    @Override
    public void initGui() {
        super.initGui();
        int x = guiLeft, y = guiTop;
        // rangée 1 (y 48..68) : SCRAM / RESET / barres
        buttonList.add(new GuiButton(ContainerReactor.BTN_SCRAM, x + 8, y + 48, 40, 20, I18n.format("gui.newreactors.scram")));
        buttonList.add(new GuiButton(ContainerReactor.BTN_RESET, x + 50, y + 48, 44, 20, I18n.format("gui.newreactors.reset")));
        buttonList.add(new GuiButton(ContainerReactor.BTN_RODS_DOWN, x + 96, y + 48, 36, 20, I18n.format("gui.newreactors.rod_minus")));
        buttonList.add(new GuiButton(ContainerReactor.BTN_RODS_UP, x + 134, y + 48, 34, 20, I18n.format("gui.newreactors.rod_plus")));
        // rangée 3 (y 116..134) : face eau / bore / vapeur, texte bore à y 104
        btnCoolant = new GuiButton(ContainerReactor.BTN_FACE_COOLANT, x + 7, y + 116, 53, 18, "");
        btnBoron = new GuiButton(ContainerReactor.BTN_FACE_BORON, x + 60, y + 116, 53, 18, "");
        btnSteam = new GuiButton(ContainerReactor.BTN_FACE_STEAM, x + 113, y + 116, 53, 18, "");
        buttonList.add(btnCoolant);
        buttonList.add(btnBoron);
        buttonList.add(btnSteam);
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        btnCoolant.displayString = I18n.format("gui.newreactors.face_coolant", faceName(container.getFaceCoolant()));
        btnBoron.displayString = I18n.format("gui.newreactors.face_boron", faceName(container.getFaceBoron()));
        btnSteam.displayString = I18n.format("gui.newreactors.face_steam", faceName(container.getFaceSteam()));
    }

    /** -1 = toutes, sinon EnumFacing ordinal (0 bas, 1 haut, 2 N, 3 S, 4 O, 5 E). */
    private static String faceName(int face) {
        switch (face) {
            case 0: return I18n.format("gui.newreactors.face.down");
            case 1: return I18n.format("gui.newreactors.face.up");
            case 2: return I18n.format("gui.newreactors.face.north");
            case 3: return I18n.format("gui.newreactors.face.south");
            case 4: return I18n.format("gui.newreactors.face.west");
            case 5: return I18n.format("gui.newreactors.face.east");
            default: return I18n.format("gui.newreactors.face.any");
        }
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
        // texture au format exact du fond (pas 256x256) : UV en pixels de l'image
        drawModalRectWithCustomSizedTexture(guiLeft, guiTop, 0, 0, xSize, ySize, 256, 256);
        // Jauge de chaleur sous l'écran (sprite 0,250 : vert -> rouge)
        int hw = (int) (160L * Math.min(10000, container.getHeatPercent100()) / 10000L);
        if (hw > 0) drawModalRectWithCustomSizedTexture(guiLeft + 8, guiTop + 96, 0, 250, hw, 3, 256, 256);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = I18n.format("gui.newreactors.reactor", container.getTile().getTier().name());
        fontRendererObj.drawString(title, xSize / 2 - fontRendererObj.getStringWidth(title) / 2, 6, 0xFFFFFF);

        int heatColor = heatColor(ReactorThermal.Alert.values()[container.getAlertOrdinal()]);
        fontRendererObj.drawString(I18n.format("gui.newreactors.heat", String.format("%.1f", container.getHeatPercent100() / 100.0)), 8, 74, heatColor);
        fontRendererObj.drawString(I18n.format("gui.newreactors.rods", String.format("%.0f", container.getRodsPercent100() / 1.0)), 8, 85, 0xFFFFFF);
        fontRendererObj.drawString(I18n.format("gui.newreactors.output", container.getOutput()), 90, 74, 0xFFFFFF);
        String status = I18n.format(container.isValid() ? "gui.newreactors.status.valid" : "gui.newreactors.status.invalid");
        fontRendererObj.drawString(status, 90, 85, container.isValid() ? 0x55FF55 : 0xFF5555);
        fontRendererObj.drawString(I18n.format("gui.newreactors.boron", container.getBoronMb()), 8, 104, 0x55FFFF);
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
