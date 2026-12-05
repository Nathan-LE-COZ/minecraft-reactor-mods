package com.newreactors.gui;

// GÉNÉRÉ par tools/gen_content.py (tools/gui_layouts.py) : ne pas éditer à la main.

/** Positions de la charte GUI (docs/GUI_STYLE.md), relatives au coin du GUI. */
public final class GuiLayouts {

    private GuiLayouts() {}

    public static final int MACHINE_W = 176, MACHINE_H = 222, INV_TOP = 140, CONTROL_Y = 120;
    public static final int REACTOR_W = 256, REACTOR_H = 240, R_INV_TOP = 160;
    public static final int R_ROW_A = 119, R_ROW_B = 135;
    public static final int GAUGE_Y0 = 32, GAUGE_Y1 = 115, FILL_Y0 = 34, FILL_H = 80, ICON_Y = 21;
    /** Coordonnée des slots cachés (hors écran). */
    public static final int HIDDEN = -2000;
    public static final int SRC_ENERGY = 0, SRC_IN = 1, SRC_OUT = 2, SRC_TAILS = 3;
    public static final int ROLE_IN = 0, ROLE_OUT = 1, ROLE_WASTE = 2, ROLE_CAT = 3;
    public static final int LINE_ENERGY = 0, LINE_TBP = 1, LINE_ACID = 2, LINE_HF = 3, LINE_ENRICH = 4, LINE_BURNUP = 5;
    public static final int[] SCREEN_LINES_Y = {85, 96, 107};
    public static final int[] R_SCREEN_ROWS_Y = {82, 93, 104};
    public static final int[] R_SCREEN_COL_X = {9, 94};
    public static final int[] R_SCREEN_VAL_X = {86, 152};
    public static final int[] R_TOGGLE_ROWS_Y = {170, 186, 202, 218};
    public static final int R_TOGGLE_X = 176;
    /** x des cadres de jauge du réacteur : chaleur, barres, eau, vapeur, bore. */
    public static final int[] R_GAUGE_X = {161, 176, 191, 206, 221, 236};
    public static final int PUREX_W = 212, PUREX_H = 240, P_INV_TOP = 156, P_CONTROL_Y = 126, P_LED_X = 197;
    public static final int P_GAUGE_Y = 38, P_GAUGE_H = 36, P_ICON_Y = 24;
    public static final int R_GAUGE_Y = 64, R_GAUGE_H = 34, R_ICON_Y = 51;
    public static final int R_FUEL_X = 11, R_FUEL_Y = 58;
    public static final int[] R_METRIC_X = {5, 67, 129, 191};
    public static final int R_METRIC_W = 59;
    public static final int R_RACK_X0 = 159, R_RACK_X1 = 250;
    public static final int[] P_BAR = {43, 69, 46, 5};
    public static final int[] SPR_DANGER_V = {142, 156, 170};
    // sprites (gui_sprites.png)
    public static final int SPR_ARROW_U = 0, SPR_ARROW_V = 0;
    public static final int SPR_LED_U = 24, SPR_TOGGLE_U = 48, SPR_TOGGLE_ON_V = 0, SPR_TOGGLE_OFF_V = 8;
    public static final int SPR_FILL_V = 16, SPR_FILL_ENERGY_U = 0, SPR_FILL_HEAT_U = 8, SPR_FILL_FLUID_U = 16, SPR_FILL_RODS_U = 24;
    public static final int SPR_TICKS_U = 32, SPR_NA_U = 40;
    public static final int[] SPR_BTN_V = {100, 114, 128};

    /** Layout d'une machine. slots[i] = {x, y, rôle} (x = HIDDEN si caché) ; gauges = sources ; gaugeX = x des cadres. */
    public static final class Machine {
        public final int[][] slots;
        public final int arrowX, arrowY, line2;
        public final int[] gauges, gaugeX;

        Machine(int[][] slots, int arrowX, int arrowY, int[] gauges, int[] gaugeX, int line2) {
            this.slots = slots; this.arrowX = arrowX; this.arrowY = arrowY;
            this.gauges = gauges; this.gaugeX = gaugeX; this.line2 = line2;
        }
    }

    public static Machine machine(String typeId) {
        switch (typeId) {
            case "crusher": return new Machine(new int[][] {{22, 41, 0}, {72, 41, 1}, {HIDDEN, HIDDEN, -1}, {HIDDEN, HIDDEN, -1}}, 43, 42,
                    new int[] {0}, new int[] {132}, 0);
            case "leacher": return new Machine(new int[][] {{22, 41, 0}, {72, 41, 1}, {HIDDEN, HIDDEN, -1}, {HIDDEN, HIDDEN, -1}}, 43, 42,
                    new int[] {0, 1}, new int[] {124, 140}, 2);
            case "converter": return new Machine(new int[][] {{22, 41, 0}, {72, 41, 1}, {HIDDEN, HIDDEN, -1}, {HIDDEN, HIDDEN, -1}}, 43, 42,
                    new int[] {0, 1, 2}, new int[] {116, 132, 148}, 3);
            case "centrifuge": return new Machine(new int[][] {{HIDDEN, HIDDEN, -1}, {HIDDEN, HIDDEN, -1}, {HIDDEN, HIDDEN, -1}, {HIDDEN, HIDDEN, -1}}, 42, 42,
                    new int[] {0, 1, 2, 3}, new int[] {108, 124, 140, 156}, 4);
            case "sinter": return new Machine(new int[][] {{22, 41, 0}, {72, 41, 1}, {HIDDEN, HIDDEN, -1}, {HIDDEN, HIDDEN, -1}}, 43, 42,
                    new int[] {0, 1}, new int[] {124, 140}, 0);
            case "pool": return new Machine(new int[][] {{22, 41, 0}, {72, 41, 1}, {HIDDEN, HIDDEN, -1}, {HIDDEN, HIDDEN, -1}}, 43, 42,
                    new int[] {0}, new int[] {132}, 5);
            case "purex": return new Machine(new int[][] {{15, 49, 0}, {117, 33, 1}, {117, 51, 1}, {117, 69, 2}}, 0, 0,
                    new int[] {0, 1}, new int[] {161, 185}, 1);
            case "distiller": return new Machine(new int[][] {{22, 41, 3}, {HIDDEN, HIDDEN, -1}, {HIDDEN, HIDDEN, -1}, {HIDDEN, HIDDEN, -1}}, 43, 42,
                    new int[] {0, 1, 3, 2}, new int[] {108, 124, 140, 156}, 0);
            case "mixer": return new Machine(new int[][] {{22, 41, 3}, {HIDDEN, HIDDEN, -1}, {HIDDEN, HIDDEN, -1}, {HIDDEN, HIDDEN, -1}}, 43, 42,
                    new int[] {0, 1, 3, 2}, new int[] {108, 124, 140, 156}, 0);
            case "foundry": return new Machine(new int[][] {{22, 41, 0}, {HIDDEN, HIDDEN, -1}, {HIDDEN, HIDDEN, -1}, {HIDDEN, HIDDEN, -1}}, 43, 42,
                    new int[] {0, 2}, new int[] {124, 140}, 0);
            default: return machine("crusher");
        }
    }

    /** Couleur d'affichage d'un fluide (jauges), 0xRRGGBB ; gris si inconnu. */
    public static int fluidColor(String name) {
        if (name == null) return 0x808080;
        switch (name) {
            case "uf6_natural": return 0xC8E678;
            case "uf6_enriched": return 0xB4DC5A;
            case "uf6_depleted": return 0xA0C86E;
            case "sulfuric_acid": return 0xE6D23C;
            case "hydrofluoric_acid": return 0xA0E6E6;
            case "tbp_solvent": return 0xC8B478;
            case "boric_acid": return 0xE6F0FA;
            case "demineralized_water": return 0x3C78E6;
            case "clean_steam": return 0xE6F0FA;
            case "contaminated_steam": return 0xB4E678;
            case "exhaust_steam": return 0xCDD2D7;
            case "molten_nebrium": return 0xDC1E1E;
            case "enriched_nebrium": return 0xFF4632;
            case "depleted_nebrium": return 0x783C2D;
            case "water": return 0x3F76E4;
            case "lava": return 0xE06010;
            default: return 0xA0A0A0;
        }
    }
}
