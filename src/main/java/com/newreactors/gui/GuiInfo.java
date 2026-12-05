package com.newreactors.gui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;

/**
 * GUI d'information commun (turbine, condenseur, alternateur, sous-station), charte docs/GUI_STYLE.md :
 * cadre biseauté gris clair, jauges à gauche, écran sombre avec lignes libellé / valeur, LED et ligne d'état.
 * Fond dessiné par le code (pas de texture dédiée).
 */
public class GuiInfo extends GuiContainer {

    public enum Kind {
        TURBINE(8), CONDENSER(9), POWER(4),
        PRESSURIZER(10, "pressurizer"), SEPARATOR(7, "steam_separator"), NEBRIUM(9, "reactor_nebrium_port");

        public final int count;
        /** Titre fixe (GUI d'équipement ouverte sur le contrôleur), null = nom du bloc. */
        public final String titleKey;

        Kind(int count) { this(count, null); }

        Kind(int count, String block) {
            this.count = count;
            this.titleKey = block == null ? null : "tile.newreactors." + block + ".name";
        }
    }

    // ---- Indices des valeurs (ordre de InfoTile.guiValues) ----
    public static final int T_STEAM = 0, T_STEAM_CAP = 1, T_FLOW = 2, T_FLOW_MAX = 3, T_RF = 4, T_CONDENSED = 5,
            T_TIER = 6, T_LINKED = 7;
    public static final int C_TOWERS = 0, C_SOURCES = 1, C_CAPACITY = 2, C_COOL = 3, C_COOL_CAP = 4, C_WATER = 5,
            C_WATER_CAP = 6, C_OFFERED = 7, C_ACCEPTED = 8;
    public static final int P_ROLE = 0, P_COIL = 1, P_IN = 2, P_OUT = 3;
    /** Équipement réacteur : valeurs communes en fin de tableau (palier, structure valide). */
    public static final int R_TIER = 5, R_VALID = 6;
    public static final int PZ_BAR10 = 0, PZ_NOMINAL10 = 1, PZ_ON = 2, PZ_HEAT10 = 3, PZ_TEMP = 4;
    /** Pressuriseur : énergie des résistances (RF), réserve, régulation effective (allumé et alimenté). */
    public static final int PZ_RF = 7, PZ_RF_CAP = 8, PZ_ACTIVE = 9;
    /** Port Nébrium : enrichi, appauvri (mB), boost ×100, chaleur ×10, réacteur en production. */
    public static final int NB_ENR = 0, NB_ENR_CAP = 1, NB_DEP = 2, NB_DEP_CAP = 3, NB_BOOST100 = 4, NB_HEAT10 = 7, NB_RUNNING = 8;
    public static final int SP_STEAM = 0, SP_STEAM_CAP = 1, SP_FLOW = 2, SP_RF = 3, SP_HEAT10 = 4;

    private static final int W = 200, H = 112;
    private static final int GAUGE_Y = 22, GAUGE_H = 82, LINE = 11;

    private final ContainerInfo c;
    private final Kind kind;
    private final String title;

    /** Jauge : remplissage, sprite, teinte (-1 = aucune), infobulle. */
    private static final class Gauge {
        final double frac; final int fillU, tint; final List<String> tip;
        Gauge(double frac, int fillU, int tint, String... tip) {
            this.frac = frac; this.fillU = fillU; this.tint = tint; this.tip = Arrays.asList(tip);
        }
    }

    public GuiInfo(ContainerInfo container, Kind kind, String titleKey) {
        super(container);
        this.c = container;
        this.kind = kind;
        this.title = titleKey;
        this.xSize = W;
        this.ySize = H;
    }

    private int v(int i) { return c.get(i); }

    private static double frac(int a, int b) { return b <= 0 ? 0 : a / (double) b; }

    private static String t(String key, Object... args) { return I18n.format("gui.newreactors.info." + key, args); }

    // ---- Contenu par type ----

    private List<Gauge> gauges() {
        List<Gauge> g = new ArrayList<>();
        switch (kind) {
            case TURBINE:
                g.add(new Gauge(frac(v(T_STEAM), v(T_STEAM_CAP)), GuiLayouts.SPR_FILL_FLUID_U, GuiLayouts.fluidColor("clean_steam"),
                        t("steam_tank"), String.format("%,d / %,d mB", v(T_STEAM), v(T_STEAM_CAP))));
                g.add(new Gauge(frac(v(T_FLOW), v(T_FLOW_MAX)), GuiLayouts.SPR_FILL_ENERGY_U, -1,
                        t("load"), String.format("%,d / %,d mB/t", v(T_FLOW), v(T_FLOW_MAX))));
                break;
            case CONDENSER:
                g.add(new Gauge(frac(v(C_COOL), v(C_COOL_CAP)), GuiLayouts.SPR_FILL_FLUID_U, GuiLayouts.fluidColor("water"),
                        t("cooling_water"), String.format("%,d / %,d mB", v(C_COOL), v(C_COOL_CAP))));
                g.add(new Gauge(frac(v(C_WATER), v(C_WATER_CAP)), GuiLayouts.SPR_FILL_FLUID_U, GuiLayouts.fluidColor("demineralized_water"),
                        t("condensate"), String.format("%,d / %,d mB", v(C_WATER), v(C_WATER_CAP))));
                break;
            case PRESSURIZER:
                g.add(new Gauge(frac(v(PZ_BAR10), 2 * v(PZ_NOMINAL10)), GuiLayouts.SPR_FILL_ENERGY_U, -1,
                        t("pressure"), String.format("%.1f / %.0f bar", v(PZ_BAR10) / 10.0, 2 * v(PZ_NOMINAL10) / 10.0)));
                g.add(new Gauge(frac(v(PZ_RF), v(PZ_RF_CAP)), GuiLayouts.SPR_FILL_ENERGY_U, 0xE6BE32,
                        t("heaters"), String.format("%,d / %,d RF", v(PZ_RF), v(PZ_RF_CAP))));
                break;
            case SEPARATOR:
                g.add(new Gauge(frac(v(SP_STEAM), v(SP_STEAM_CAP)), GuiLayouts.SPR_FILL_FLUID_U, GuiLayouts.fluidColor("clean_steam"),
                        t("steam_tank"), String.format("%,d / %,d mB", v(SP_STEAM), v(SP_STEAM_CAP))));
                g.add(new Gauge(v(SP_HEAT10) / 1000.0, GuiLayouts.SPR_FILL_ENERGY_U, 0xD04020,
                        t("heat"), String.format("%.1f %%", v(SP_HEAT10) / 10.0)));
                break;
            case NEBRIUM:
                g.add(new Gauge(frac(v(NB_ENR), v(NB_ENR_CAP)), GuiLayouts.SPR_FILL_FLUID_U, GuiLayouts.fluidColor("enriched_nebrium"),
                        t("enriched"), String.format("%,d / %,d mB", v(NB_ENR), v(NB_ENR_CAP))));
                g.add(new Gauge(frac(v(NB_DEP), v(NB_DEP_CAP)), GuiLayouts.SPR_FILL_FLUID_U, GuiLayouts.fluidColor("depleted_nebrium"),
                        t("depleted"), String.format("%,d / %,d mB", v(NB_DEP), v(NB_DEP_CAP))));
                g.add(new Gauge(v(NB_HEAT10) / 1000.0, GuiLayouts.SPR_FILL_ENERGY_U, 0xD04020,
                        t("heat"), String.format("%.1f %%", v(NB_HEAT10) / 10.0)));
                break;
            case POWER:
                g.add(new Gauge(frac(v(P_OUT), v(P_IN)), GuiLayouts.SPR_FILL_ENERGY_U, -1,
                        t("efficiency"), v(P_IN) > 0 ? String.format("%.1f %%", 100.0 * v(P_OUT) / v(P_IN)) : "-"));
                break;
            default: break;
        }
        return g;
    }

    /** Lignes {libellé, valeur}. */
    private List<String[]> rows() {
        List<String[]> r = new ArrayList<>();
        switch (kind) {
            case TURBINE:
                r.add(new String[] {t("tier"), "MK" + (v(T_TIER) + 1)});
                r.add(new String[] {t("steam_tank"), GuiDraw.compact(v(T_STEAM)) + " / " + GuiDraw.compact(v(T_STEAM_CAP)) + " mB"});
                r.add(new String[] {t("steam_flow"), GuiDraw.compact(v(T_FLOW)) + " / " + GuiDraw.compact(v(T_FLOW_MAX)) + " mB/t"});
                r.add(new String[] {t("output"), GuiDraw.compact(v(T_RF)) + " RF/t"});
                r.add(new String[] {t("to_condenser"), GuiDraw.compact(v(T_CONDENSED)) + " mB/t"});
                r.add(new String[] {t("reactor"), t(v(T_LINKED) != 0 ? "linked" : "not_linked")});
                break;
            case CONDENSER:
                r.add(new String[] {t("towers"), String.valueOf(v(C_TOWERS))});
                r.add(new String[] {t("sources"), String.valueOf(v(C_SOURCES))});
                r.add(new String[] {t("capacity"), GuiDraw.compact(v(C_CAPACITY)) + " mB/t"});
                r.add(new String[] {t("steam_in"), GuiDraw.compact(v(C_OFFERED)) + " mB/t"});
                r.add(new String[] {t("condensed"), GuiDraw.compact(v(C_ACCEPTED)) + " mB/t"});
                r.add(new String[] {t("condensate"), GuiDraw.compact(v(C_WATER)) + " mB"});
                break;
            case POWER:
                boolean alt = v(P_ROLE) == 0;
                r.add(new String[] {t("role"), t(alt ? "alternator" : "substation")});
                if (alt) r.add(new String[] {t("coil"), t("coil_" + v(P_COIL))});
                r.add(new String[] {t("input"), GuiDraw.compact(v(P_IN)) + " RF/t"});
                r.add(new String[] {t("output"), GuiDraw.compact(v(P_OUT)) + " RF/t"});
                r.add(new String[] {t("losses"), GuiDraw.compact(Math.max(0, v(P_IN) - v(P_OUT))) + " RF/t"});
                break;
            case PRESSURIZER:
                r.add(new String[] {t("reactor"), "MK" + (v(R_TIER) + 1)});
                r.add(new String[] {t("pressure"), String.format("%.1f bar", v(PZ_BAR10) / 10.0)});
                r.add(new String[] {t("nominal"), String.format("%.0f bar", v(PZ_NOMINAL10) / 10.0)});
                r.add(new String[] {t("regulation"), t(v(PZ_ON) != 0 ? "on" : "off")});
                r.add(new String[] {t("core_temp"), v(PZ_TEMP) + " °C"});
                r.add(new String[] {t("heaters"), GuiDraw.compact(v(PZ_RF)) + " RF"});
                break;
            case NEBRIUM:
                r.add(new String[] {t("reactor"), "MK" + (v(R_TIER) + 1)});
                r.add(new String[] {t("boost"), String.format("x%.2f", v(NB_BOOST100) / 100.0)});
                r.add(new String[] {t("enriched"), GuiDraw.compact(v(NB_ENR)) + " mB"});
                r.add(new String[] {t("depleted"), GuiDraw.compact(v(NB_DEP)) + " mB"});
                r.add(new String[] {t("nebrium_rate"), v(NB_BOOST100) > 100 ? "1 mB/s" : "-"});
                r.add(new String[] {t("heat"), String.format("%.1f %%", v(NB_HEAT10) / 10.0)});
                break;
            case SEPARATOR:
                r.add(new String[] {t("reactor"), "MK" + (v(R_TIER) + 1)});
                r.add(new String[] {t("steam_tank"), GuiDraw.compact(v(SP_STEAM)) + " / " + GuiDraw.compact(v(SP_STEAM_CAP)) + " mB"});
                r.add(new String[] {t("steam_out"), GuiDraw.compact(v(SP_FLOW)) + " mB/t"});
                r.add(new String[] {t("output"), GuiDraw.compact(v(SP_RF)) + " RF/t"});
                break;
            default: break;
        }
        return r;
    }

    /** {état LED 0..3, message}. */
    private Object[] status() {
        switch (kind) {
            case TURBINE:
                if (v(T_FLOW) <= 0) return new Object[] {0, t("turbine_idle")};
                if (v(T_RF) <= 0) return new Object[] {3, t("turbine_blocked")};
                if (v(T_TIER) > 0 && v(T_CONDENSED) < v(T_FLOW)) return new Object[] {2, t("turbine_no_condenser")};
                return new Object[] {1, t("running")};
            case CONDENSER:
                if (v(C_OFFERED) <= 0) return new Object[] {0, t("condenser_idle")};
                if (v(C_ACCEPTED) < v(C_OFFERED)) return new Object[] {3, t("condenser_saturated")};
                return new Object[] {1, t("running")};
            case POWER:
                if (v(P_IN) <= 0) return new Object[] {0, t("power_idle")};
                if (v(P_OUT) <= 0) return new Object[] {3, t("power_blocked")};
                return new Object[] {1, t("running")};
            case PRESSURIZER:
                if (v(R_VALID) == 0) return new Object[] {3, t("reactor_invalid")};
                if (v(PZ_ON) == 0) return new Object[] {2, t("pressurizer_off")};
                if (v(PZ_ACTIVE) == 0) return new Object[] {3, t("pressurizer_unpowered")};
                if (v(PZ_BAR10) > 15 * v(PZ_NOMINAL10) / 10) return new Object[] {3, t("pressure_high")};
                return new Object[] {1, t("pressure_regulated")};
            case NEBRIUM:
                if (v(R_VALID) == 0) return new Object[] {3, t("reactor_invalid")};
                if (v(R_TIER) != 2) return new Object[] {3, t("nebrium_mk3_only")};
                if (v(NB_DEP) >= v(NB_DEP_CAP)) return new Object[] {3, t("nebrium_full")};
                if (v(NB_ENR) <= 0) return new Object[] {0, t("nebrium_empty")};
                if (v(NB_RUNNING) == 0) return new Object[] {2, t("nebrium_idle")};
                return new Object[] {1, t("nebrium_active", String.format("%.2f", v(NB_BOOST100) / 100.0))};
            case SEPARATOR:
                if (v(R_VALID) == 0) return new Object[] {3, t("reactor_invalid")};
                if (v(SP_FLOW) <= 0) return new Object[] {0, t("separator_idle")};
                if (v(SP_STEAM) >= v(SP_STEAM_CAP)) return new Object[] {3, t("separator_full")};
                return new Object[] {1, t("running")};
            default:
                return new Object[] {0, ""};
        }
    }

    private int screenX(int n) { return n == 0 ? 8 : 10 + 16 * n + 4; }

    // ---- Dessin ----

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        List<Gauge> g = gauges();
        for (int i = 0; i < g.size(); i++) {
            if (GuiDraw.in(mouseX, mouseY, guiLeft, guiTop, 10 + 16 * i, GAUGE_Y, 12, GAUGE_H)) {
                drawHoveringText(g.get(i).tip, mouseX, mouseY);
            }
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        int x = guiLeft, y = guiTop;
        List<Gauge> g = gauges();
        int sx = screenX(g.size());
        if (!GuiDraw.background(texture(), x, y, W, H)) {
            frame(x, y);
            inset(x + sx, y + 20, W - sx - 8, H - 26, 0xFF1E2524);
            for (int i = 0; i < g.size(); i++) inset(x + 10 + 16 * i, y + GAUGE_Y - 2, 12, GAUGE_H + 4, 0xFF1E2524);
        }
        for (int i = 0; i < g.size(); i++) {
            GuiDraw.gauge(x + 10 + 16 * i, y + GAUGE_Y, GAUGE_H, g.get(i).fillU, g.get(i).frac, g.get(i).tint);
        }
        GlStateManager.color(1f, 1f, 1f, 1f);
        GuiDraw.led(this, x + W - 14, y + 7, (Integer) status()[0]);
    }

    /** Fond texturé : textures/gui/info_turbine.png, info_condenser.png, info_power.png (voir DEMANDE_CHATGPT_GUI_INFO.md). */
    private String texture() {
        return "info_" + kind.name().toLowerCase(java.util.Locale.ROOT);
    }

    /** Cadre biseauté gris clair (repli sans texture). */
    private static void frame(int x, int y) {
        drawRect(x, y, x + W, y + H, 0xFF000000);
        drawRect(x + 1, y + 1, x + W - 1, y + H - 1, 0xFFC6C6C6);
        drawRect(x + 1, y + 1, x + W - 2, y + 2, 0xFFFFFFFF);
        drawRect(x + 1, y + 1, x + 2, y + H - 2, 0xFFFFFFFF);
        drawRect(x + 2, y + H - 2, x + W - 1, y + H - 1, 0xFF555555);
        drawRect(x + W - 2, y + 2, x + W - 1, y + H - 1, 0xFF555555);
    }

    private static void inset(int x, int y, int w, int h, int fill) {
        drawRect(x, y, x + w, y + h, 0xFFFFFFFF);
        drawRect(x, y, x + w - 1, y + h - 1, 0xFF373737);
        drawRect(x + 1, y + 1, x + w - 1, y + h - 1, fill);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        fontRendererObj.drawString(I18n.format(title), 8, 7, 0x404040);
        int tx = screenX(gauges().size()) + 5, ty = 25;
        List<String[]> r = rows();
        for (int i = 0; i < r.size(); i++) {
            fontRendererObj.drawString(r.get(i)[0], tx, ty + i * LINE, GuiDraw.LABEL);
            String val = r.get(i)[1];
            fontRendererObj.drawString(val, W - 12 - fontRendererObj.getStringWidth(val), ty + i * LINE, GuiDraw.VALUE);
        }
        Object[] s = status();
        String msg = fontRendererObj.trimStringToWidth((String) s[1], W - tx - 12);
        fontRendererObj.drawString(msg, tx, H - 16, GuiDraw.STATE_COLORS[(Integer) s[0]]);
    }
}
