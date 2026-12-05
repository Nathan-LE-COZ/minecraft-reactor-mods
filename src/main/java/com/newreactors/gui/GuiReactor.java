package com.newreactors.gui;

import com.newreactors.core.NewReactors;
import com.newreactors.init.ModFluids;
import com.newreactors.sim.reactor.ReactorThermal;
import com.newreactors.sim.reactor.ReactorTier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * GUI du contrôleur, charte commune (docs/GUI_STYLE.md) — 256×240 :
 * bandeau de télémétrie, baie combustible, écran secondaire et rack de jauges,
 * rangée A (SCRAM, réarmer, barres), rangée B (faces), bascules (marche, pompes, pressuriseur), inventaire.
 */
public class GuiReactor extends GuiContainer {

    private static final ResourceLocation TEX = new ResourceLocation(NewReactors.MODID, "textures/gui/reactor_controller.png");
    private static final int LED_X = 241, LED_Y = 7;
    private final ContainerReactor container;
    private final boolean mk3;
    private FlatButton btnCoolant, btnBoron, btnSteam, btnScram, btnReset, btnRodsDown, btnRodsUp;
    private FlatToggle tRun, tPrimary, tSecondary, tPressurizer;

    public GuiReactor(ContainerReactor container) {
        super(container);
        this.container = container;
        this.mk3 = container.getTile().getTier() == ReactorTier.MK3;
        this.xSize = GuiLayouts.REACTOR_W;
        this.ySize = GuiLayouts.REACTOR_H;
    }

    @Override
    public void initGui() {
        super.initGui();
        int x = guiLeft, a = guiTop + GuiLayouts.R_ROW_A, b = guiTop + GuiLayouts.R_ROW_B;
        btnScram = add(new FlatButton(ContainerReactor.BTN_SCRAM, x + 5, a, 60, I18n.format("gui.newreactors.scram"), 0));
        btnScram.danger = true;
        btnReset = add(new FlatButton(ContainerReactor.BTN_RESET, x + 67, a, 60, I18n.format("gui.newreactors.reset"), 0));
        btnRodsDown = add(new FlatButton(ContainerReactor.BTN_RODS_DOWN, x + 129, a, 60, I18n.format("gui.newreactors.rod_minus"), 0));
        btnRodsUp = add(new FlatButton(ContainerReactor.BTN_RODS_UP, x + 191, a, 60, I18n.format("gui.newreactors.rod_plus"), 0));
        btnCoolant = add(new FlatButton(ContainerReactor.BTN_FACE_COOLANT, x + 5, b, 81, "", 0x3C78E6));
        btnBoron = add(new FlatButton(ContainerReactor.BTN_FACE_BORON, x + 88, b, 81, "", 0x8EE5B9));
        btnSteam = add(new FlatButton(ContainerReactor.BTN_FACE_STEAM, x + 171, b, 80, "", 0xB0B8C4));
        btnBoron.enabled = mk3;
        btnScram.tooltip = I18n.format("gui.newreactors.scram.tip");
        btnReset.tooltip = I18n.format("gui.newreactors.reset.tip");
        btnRodsDown.tooltip = I18n.format("gui.newreactors.rods.tip");
        btnRodsUp.tooltip = btnRodsDown.tooltip;

        int tx = guiLeft + GuiLayouts.R_TOGGLE_X;
        int[] ty = GuiLayouts.R_TOGGLE_ROWS_Y;
        tRun = add(new FlatToggle(ContainerReactor.BTN_RUN, tx, guiTop + ty[0], 72, I18n.format("gui.newreactors.tg.run")));
        tPrimary = add(new FlatToggle(ContainerReactor.BTN_PRIMARY, tx, guiTop + ty[1], 72, I18n.format("gui.newreactors.tg.primary")));
        tSecondary = add(new FlatToggle(ContainerReactor.BTN_SECONDARY, tx, guiTop + ty[2], 72, I18n.format("gui.newreactors.tg.secondary")));
        tPressurizer = add(new FlatToggle(ContainerReactor.BTN_PRESSURIZER, tx, guiTop + ty[3], 72, I18n.format("gui.newreactors.tg.pressurizer")));
        tPressurizer.visible = mk3;
        tRun.tooltip = I18n.format("gui.newreactors.tg.run.tip");
        tPrimary.tooltip = I18n.format("gui.newreactors.tg.primary.tip");
        tSecondary.tooltip = I18n.format("gui.newreactors.tg.secondary.tip");
        tPressurizer.tooltip = I18n.format("gui.newreactors.tg.pressurizer.tip");
    }

    private <T extends GuiButton> T add(T b) {
        buttonList.add(b);
        return b;
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        String c = faceName(container.getFaceCoolant()), bo = faceName(container.getFaceBoron()), s = faceName(container.getFaceSteam());
        btnCoolant.displayString = I18n.format("gui.newreactors.face_coolant", c);
        btnBoron.displayString = I18n.format("gui.newreactors.face_boron", bo);
        btnSteam.displayString = I18n.format("gui.newreactors.face_steam", s);
        btnCoolant.tooltip = I18n.format("gui.newreactors.face_coolant.tip", c);
        btnBoron.tooltip = mk3 ? I18n.format("gui.newreactors.face_boron.tip", bo) : I18n.format("gui.newreactors.na");
        btnSteam.tooltip = I18n.format("gui.newreactors.face_steam.tip", s);
        boolean scram = container.isScrammed();
        btnRodsDown.enabled = !scram;
        btnRodsUp.enabled = !scram;
        tRun.on = container.isRunning();
        tPrimary.on = container.isPrimaryPump();
        tSecondary.on = container.isSecondaryPump();
        tPressurizer.on = container.isPressurizerOn();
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
        Minecraft.getMinecraft().playerController.sendEnchantPacket(container.windowId, button.id);
    }

    /** 0 arrêt, 1 actif, 2 attente, 3 bloqué (structure invalide ou SCRAM). */
    private int state() {
        if (!container.isValid() || container.isScrammed()) return 3;
        if (!container.isRunning()) return 0;
        return container.getOutput() > 0 ? 1 : 2;
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1f, 1f, 1f, 1f);
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
        drawModalRectWithCustomSizedTexture(guiLeft, guiTop, 0, 0, xSize, ySize, 256, 256);

        int[] gx = GuiLayouts.R_GAUGE_X;
        GuiDraw.gauge(guiLeft + gx[0], guiTop + GuiLayouts.R_GAUGE_Y, GuiLayouts.R_GAUGE_H, GuiLayouts.SPR_FILL_HEAT_U, container.getHeatPercent100() / 10000.0, -1);
        GuiDraw.gauge(guiLeft + gx[1], guiTop + GuiLayouts.R_GAUGE_Y, GuiLayouts.R_GAUGE_H, GuiLayouts.SPR_FILL_RODS_U, container.getRodsPercent100() / 100.0, -1);
        GuiDraw.gauge(guiLeft + gx[2], guiTop + GuiLayouts.R_GAUGE_Y, GuiLayouts.R_GAUGE_H, GuiLayouts.SPR_FILL_FLUID_U,
                container.getCoolantMb() / (double) container.getTile().getCoolantCapacity(), color(ModFluids.DEMINERALIZED_WATER));
        GuiDraw.gauge(guiLeft + gx[3], guiTop + GuiLayouts.R_GAUGE_Y, GuiLayouts.R_GAUGE_H, GuiLayouts.SPR_FILL_FLUID_U,
                container.getSteamMb() / (double) container.getSteamCapacity(), color(ModFluids.CLEAN_STEAM));
        if (mk3) {
            GuiDraw.gauge(guiLeft + gx[4], guiTop + GuiLayouts.R_GAUGE_Y, GuiLayouts.R_GAUGE_H, GuiLayouts.SPR_FILL_FLUID_U,
                    container.getBoronMb() / (double) container.getTile().getBoronCapacity(), 0x8EE5B9);
        } else {
            GuiDraw.gaugeNA(guiLeft + gx[4], guiTop + GuiLayouts.R_GAUGE_Y, GuiLayouts.R_GAUGE_H);
        }
        if (mk3) {
            GuiDraw.gauge(guiLeft + gx[5], guiTop + GuiLayouts.R_GAUGE_Y, GuiLayouts.R_GAUGE_H, GuiLayouts.SPR_FILL_FLUID_U,
                    container.getNebriumEnrichedMb() / (double) com.newreactors.sim.reactor.NebriumBoost.CAPACITY_MB,
                    color(ModFluids.ENRICHED_NEBRIUM));
        } else {
            GuiDraw.gaugeNA(guiLeft + gx[5], guiTop + GuiLayouts.R_GAUGE_Y, GuiLayouts.R_GAUGE_H);
        }
        GuiDraw.led(this, guiLeft + LED_X, guiTop + LED_Y, state());
    }

    private static int color(Fluid f) {
        return GuiLayouts.fluidColor(f == null ? null : f.getName());
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        fontRendererObj.drawString(I18n.format("gui.newreactors.reactor", container.getTile().getTier().name()), 18, 6, 0xFFFFFF);
        int state = state();
        String status = I18n.format(!container.isValid() ? "gui.newreactors.status.invalid"
                : container.isContained() ? "gui.newreactors.status.contained"
                : container.isScrammed() ? "gui.newreactors.scram" : "gui.newreactors.state." + state);
        fontRendererObj.drawString(status, LED_X - 4 - fontRendererObj.getStringWidth(status),
                6, GuiDraw.STATE_COLORS[state]);
        fontRendererObj.drawString(I18n.format("gui.newreactors.fuel"), 10, 48, GuiDraw.LABEL);
        fontRendererObj.drawString(I18n.format("container.inventory"), 7, GuiLayouts.R_INV_TOP - 11, 0x383838);
        fontRendererObj.drawString(I18n.format("gui.newreactors.equipment"), GuiLayouts.R_TOGGLE_X + 2, 160, GuiDraw.LABEL);

        double k = container.getKEff();
        int kColor = k <= 0 ? GuiDraw.LABEL : k > 1.0005 ? 0xFFAA00 : k >= 0.9995 ? 0x55FF55 : 0x55FFFF;
        double mw = container.getThermalMw();
        int alert = heatColor(ReactorThermal.Alert.values()[Math.max(0, Math.min(3, container.getAlertOrdinal()))]);
        double pur = container.getPurityPercent(), enr = container.getEnrichment(), bu = container.getBurnup();
        double dose = container.getDoseRate();
        metric(0, "output", GuiDraw.compact(container.getOutput()) + " RF", GuiDraw.STATE_COLORS[1]);
        metric(1, "temp", String.format("%.0f °C", container.getCoreTemperature()), alert);
        metric(2, "pressure", String.format("%.0f bar", container.getPressure()), GuiDraw.VALUE);
        double boost = container.getBoost();
        metric(3, "boost", mk3 ? String.format("x%.2f", boost) : "-",
                !mk3 ? GuiDraw.LABEL : boost > 1.0 ? NEBRIUM : GuiDraw.VALUE);

        cell(0, 0, "keff", String.format("%.3f", k), kColor);
        cell(0, 1, "power", String.format(mw >= 100 ? "%.0f MW" : "%.2f MW", mw), GuiDraw.VALUE);
        cell(0, 2, "purity", pur < 0 ? "-" : String.format("%.2f%%", pur), GuiDraw.VALUE);
        cell(1, 0, "enrich", enr < 0 ? "-" : String.format("%.2f %%", enr), GuiDraw.VALUE);
        cell(1, 1, "burnup", bu < 0 ? "-" : String.format("%.1f", bu), GuiDraw.VALUE);
        cell(1, 2, "dose", String.format("%.1f", dose), dose >= 100 ? 0xFF5555 : dose >= 10 ? 0xFFFF55 : 0x55FF55);
        String boron = mk3 ? container.getBoronMb() + " mB" : "-";
        fontRendererObj.drawString(I18n.format("gui.newreactors.r.boron"), GuiLayouts.R_RACK_X0 + 4, 104, GuiDraw.LABEL);
        fontRendererObj.drawString(boron, GuiLayouts.R_RACK_X1 - 4 - fontRendererObj.getStringWidth(boron), 104, 0x8EE5B9);
    }

    private static final int NEBRIUM = 0xFF5A4A;

    /** Cadran Boost : stocks du port Nébrium et marche à suivre selon l'état. */
    private List<String> boostTip() {
        List<String> t = new java.util.ArrayList<>();
        t.add(I18n.format("gui.newreactors.r.boost.title"));
        if (!mk3) {
            t.add(I18n.format("gui.newreactors.info.nebrium_mk3_only"));
            return t;
        }
        int cap = com.newreactors.sim.reactor.NebriumBoost.CAPACITY_MB;
        t.add(I18n.format("gui.newreactors.info.enriched") + " : " + container.getNebriumEnrichedMb() + " / " + cap + " mB");
        t.add(I18n.format("gui.newreactors.info.depleted") + " : " + container.getNebriumDepletedMb() + " / " + cap + " mB");
        String hint = !container.hasNebriumPort() ? "no_port"
                : container.getNebriumDepletedMb() >= cap ? "full"
                : container.getNebriumEnrichedMb() <= 0 ? "empty"
                : container.getBoost() > 1.0 ? "active" : "idle";
        t.add(I18n.format("gui.newreactors.r.boost." + hint + ".1"));
        t.add(I18n.format("gui.newreactors.r.boost." + hint + ".2"));
        return t;
    }

    private void metric(int index, String key, String value, int color) {
        int x = GuiLayouts.R_METRIC_X[index] + 8;
        fontRendererObj.drawString(I18n.format("gui.newreactors.r." + key), x, 23, GuiDraw.LABEL);
        fontRendererObj.drawString(value, x, 34, color);
    }

    private void cell(int col, int row, String key, String value, int color) {
        int y = GuiLayouts.R_SCREEN_ROWS_Y[row];
        int labelX = GuiLayouts.R_SCREEN_COL_X[col];
        int valueX = GuiLayouts.R_SCREEN_VAL_X[col] - fontRendererObj.getStringWidth(value);
        String label = I18n.format("gui.newreactors.r." + key);
        int labelWidth = Math.max(0, valueX - labelX - 4);
        fontRendererObj.drawString(fontRendererObj.trimStringToWidth(label, labelWidth), labelX, y, GuiDraw.LABEL);
        fontRendererObj.drawString(value, valueX, y, color);
    }

    private static int heatColor(ReactorThermal.Alert alert) {
        switch (alert) {
            case WARNING: return 0xFFFF55;
            case DAMAGE: return 0xFF8800;
            case MELTDOWN: return 0xFF2222;
            default: return 0x55FF55;
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(mouseX, mouseY, partialTicks);
        List<String> tip = gaugeTip(mouseX, mouseY);
        if (tip == null && GuiDraw.in(mouseX, mouseY, guiLeft, guiTop, GuiLayouts.R_METRIC_X[3], 20, GuiLayouts.R_METRIC_W, 24)) {
            tip = boostTip();
        }
        if (tip == null && GuiDraw.in(mouseX, mouseY, guiLeft, guiTop, LED_X, LED_Y, 6, 6)) {
            tip = Collections.singletonList(I18n.format("gui.newreactors.state." + state()));
        }
        if (tip == null) {
            for (GuiButton b : buttonList) {
                if (!b.visible || !b.isMouseOver()) continue;
                String t = b instanceof FlatButton ? ((FlatButton) b).tooltip : b instanceof FlatToggle ? ((FlatToggle) b).tooltip : null;
                if (t != null) tip = Collections.singletonList(t);
            }
        }
        if (tip != null) drawHoveringText(tip, mouseX, mouseY);
    }

    private List<String> gaugeTip(int mx, int my) {
        int[] gx = GuiLayouts.R_GAUGE_X;
        int h = GuiLayouts.R_GAUGE_Y + GuiLayouts.R_GAUGE_H + 2 - GuiLayouts.R_ICON_Y;
        for (int i = 0; i < gx.length; i++) {
            if (!GuiDraw.in(mx, my, guiLeft, guiTop, gx[i], GuiLayouts.R_ICON_Y, 12, h)) continue;
            switch (i) {
                case 0: return Collections.singletonList(I18n.format("gui.newreactors.heat", String.format("%.1f", container.getHeatPercent100() / 100.0)));
                case 1: return Collections.singletonList(I18n.format("gui.newreactors.rods", String.valueOf(container.getRodsPercent100())));
                case 2: return tank(ModFluids.DEMINERALIZED_WATER, container.getCoolantMb(), container.getTile().getCoolantCapacity());
                case 3: return tank(ModFluids.CLEAN_STEAM, container.getSteamMb(), container.getSteamCapacity());
                case 4: return mk3 ? tank(ModFluids.BORIC_ACID, container.getBoronMb(), container.getTile().getBoronCapacity())
                        : Collections.singletonList(I18n.format("gui.newreactors.na"));
                default: return boostTip();
            }
        }
        return null;
    }

    private static List<String> tank(Fluid f, int amount, int cap) {
        String name = f == null ? "?" : f.getLocalizedName(new FluidStack(f, 1));
        return java.util.Arrays.asList(name, amount + " / " + cap + " mB");
    }
}
