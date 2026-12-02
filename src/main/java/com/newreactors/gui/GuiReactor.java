package com.newreactors.gui;

import com.newreactors.sim.reactor.ReactorThermal;
import com.newreactors.core.NewReactors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import com.newreactors.sim.reactor.ReactorTier;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;

public class GuiReactor extends GuiContainer {

    private static final ResourceLocation TEX = new ResourceLocation(NewReactors.MODID, "textures/gui/reactor_controller.png");
    private final ContainerReactor container;
    private GuiButton btnCoolant, btnBoron, btnSteam;
    private GuiButton btnRun, btnPrimary, btnSecondary, btnPressurizer;
    /** Largeur du fond texturé ; le panneau latéral (télémétrie + commandes) est dessiné à droite. */
    private static final int MAIN_W = 176, PANEL_W = 120;

    public GuiReactor(ContainerReactor container) {
        super(container);
        this.container = container;
        this.xSize = MAIN_W + PANEL_W; // panneau inclus : un clic dedans ne lâche pas l'item tenu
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
        // panneau latéral : commandes
        int px = x + MAIN_W + 6;
        btnRun = new GuiButton(ContainerReactor.BTN_RUN, px, y + 124, PANEL_W - 12, 20, "");
        btnPrimary = new GuiButton(ContainerReactor.BTN_PRIMARY, px, y + 146, PANEL_W - 12, 20, "");
        btnSecondary = new GuiButton(ContainerReactor.BTN_SECONDARY, px, y + 168, PANEL_W - 12, 20, "");
        btnPressurizer = new GuiButton(ContainerReactor.BTN_PRESSURIZER, px, y + 190, PANEL_W - 12, 20, "");
        btnPressurizer.visible = container.getTile().getTier() == ReactorTier.MK3;
        buttonList.add(btnRun);
        buttonList.add(btnPrimary);
        buttonList.add(btnSecondary);
        buttonList.add(btnPressurizer);
    }

    private static void toggle(GuiButton b, String key, boolean on) {
        b.displayString = I18n.format(key, I18n.format(on ? "gui.newreactors.on" : "gui.newreactors.off"));
        b.packedFGColour = on ? 0x55FF55 : 0xFF5555;
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        btnCoolant.displayString = I18n.format("gui.newreactors.face_coolant", faceName(container.getFaceCoolant()));
        btnBoron.displayString = I18n.format("gui.newreactors.face_boron", faceName(container.getFaceBoron()));
        btnSteam.displayString = I18n.format("gui.newreactors.face_steam", faceName(container.getFaceSteam()));
        toggle(btnRun, "gui.newreactors.btn.run", container.isRunning());
        toggle(btnPrimary, "gui.newreactors.btn.primary", container.isPrimaryPump());
        toggle(btnSecondary, "gui.newreactors.btn.secondary", container.isSecondaryPump());
        toggle(btnPressurizer, "gui.newreactors.btn.pressurizer", container.isPressurizerOn());
    }

    /** -1 = toutes, sinon EnumFacing ordinal (0 bas, 1 haut, 2 N, 3 S, 4 O, 5 E). */
    static String faceName(int face) {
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
        GlStateManager.color(1f, 1f, 1f, 1f);
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
        // texture au format exact du fond (pas 256x256) : UV en pixels de l'image
        drawModalRectWithCustomSizedTexture(guiLeft, guiTop, 0, 0, MAIN_W, ySize, 256, 256);
        // Jauge de chaleur sous l'écran (sprite 0,250 : vert -> rouge)
        int hw = (int) (160L * Math.min(10000, container.getHeatPercent100()) / 10000L);
        if (hw > 0) drawModalRectWithCustomSizedTexture(guiLeft + 8, guiTop + 96, 0, 250, hw, 3, 256, 256);

        // panneau latéral, même palette que la texture (acier sombre)
        int x0 = guiLeft + MAIN_W, y0 = guiTop, x1 = x0 + PANEL_W, y1 = guiTop + ySize;
        drawRect(x0, y0, x1, y1, 0xFF08090B);
        drawRect(x0 + 1, y0 + 1, x1 - 1, y1 - 1, 0xFF6C737E);
        drawRect(x0 + 2, y0 + 2, x1 - 1, y1 - 1, 0xFF1C1F24);
        drawRect(x0 + 2, y0 + 2, x1 - 2, y1 - 2, 0xFF3A3F47);
        drawRect(x0 + 5, y0 + 16, x1 - 5, y0 + 106, 0xFF22262C); // zone télémétrie
        GlStateManager.color(1f, 1f, 1f, 1f);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = I18n.format("gui.newreactors.reactor", container.getTile().getTier().name());
        fontRendererObj.drawString(title, MAIN_W / 2 - fontRendererObj.getStringWidth(title) / 2, 6, 0xFFFFFF);

        int heatColor = heatColor(ReactorThermal.Alert.values()[container.getAlertOrdinal()]);
        fontRendererObj.drawString(I18n.format("gui.newreactors.heat", String.format("%.1f", container.getHeatPercent100() / 100.0)), 8, 74, heatColor);
        fontRendererObj.drawString(I18n.format("gui.newreactors.rods", String.format("%.0f", container.getRodsPercent100() / 1.0)), 8, 85, 0xFFFFFF);
        fontRendererObj.drawString(I18n.format("gui.newreactors.output", container.getOutput()), 90, 74, 0xFFFFFF);
        String status = I18n.format(container.isValid() ? "gui.newreactors.status.valid" : "gui.newreactors.status.invalid");
        fontRendererObj.drawString(status, 90, 85, container.isValid() ? 0x55FF55 : 0xFF5555);
        fontRendererObj.drawString(I18n.format("gui.newreactors.boron", container.getBoronMb()), 8, 104, 0x55FFFF);
        drawTelemetry();
    }

    /** Panneau de télémétrie (coordonnées relatives au GUI). */
    private void drawTelemetry() {
        int left = MAIN_W + 8, right = MAIN_W + PANEL_W - 8;
        fontRendererObj.drawString(I18n.format("gui.newreactors.telemetry"), MAIN_W + 6, 5, 0xFFFFFF);
        fontRendererObj.drawString(I18n.format("gui.newreactors.commands"), MAIN_W + 6, 112, 0xFFFFFF);

        double k = container.getKEff();
        int kColor = k <= 0 ? 0xAAAAAA : k > 1.0005 ? 0xFFAA00 : k >= 0.9995 ? 0x55FF55 : 0x55FFFF;
        double mw = container.getThermalMw();
        String fuelNone = "-";
        double pur = container.getPurityPercent(), enr = container.getEnrichment(), bu = container.getBurnup();
        double dose = container.getDoseRate();
        String[][] rows = {
                {"keff", String.format("%.3f", k)},
                {"power", String.format(mw >= 100 ? "%.0f MWth" : "%.2f MWth", mw)},
                {"temp", String.format("%.0f \u00B0C", container.getCoreTemperature())},
                {"pressure", String.format("%.1f bar", container.getPressure())},
                {"purity", pur < 0 ? fuelNone : String.format("%.2f %%", pur)},
                {"enrich", enr < 0 ? fuelNone : String.format("%.2f %%", enr)},
                {"burnup", bu < 0 ? fuelNone : String.format("%.1f ", bu) + I18n.format("gui.newreactors.unit.burnup")},
                {"dose", String.format("%.1f mSv/h", dose)},
        };
        int[] colors = {kColor, 0xFFFFFF, heatColor(ReactorThermal.Alert.values()[container.getAlertOrdinal()]),
                0xFFFFFF, 0xFFFFFF, 0xFFFFFF, 0xFFFFFF, dose >= 100 ? 0xFF5555 : dose >= 10 ? 0xFFFF55 : 0x55FF55};
        for (int i = 0; i < rows.length; i++) {
            int y = 20 + 11 * i;
            fontRendererObj.drawString(I18n.format("gui.newreactors.tel." + rows[i][0]), left, y, 0xAAAAAA);
            fontRendererObj.drawString(rows[i][1], right - fontRendererObj.getStringWidth(rows[i][1]), y, colors[i]);
        }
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
