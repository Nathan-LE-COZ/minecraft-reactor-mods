"""Charte GUI commune (docs/GUI_STYLE.md) : palette, primitives pixel, layouts des machines et du réacteur.

Source unique utilisée par :
- tools/gen_content.py : fonds textures/gui/machine_<id>.png, reactor_controller.png, gui_sprites.png
  et src/main/java/com/newreactors/gui/GuiLayouts.java ;
- tools/gui_mockup.py : maquettes avec valeurs d'exemple.
"""
from PIL import Image, ImageDraw

# ---- Palette ------------------------------------------------------------------------------
P = {
    "out": (8, 9, 11), "steel": (58, 63, 71), "hi": (108, 115, 126), "lo": (28, 31, 36),
    "inset": (34, 38, 44), "inset_hi": (74, 80, 90), "inset_lo": (16, 18, 21),
    "slot": (44, 48, 55), "screen": (14, 24, 18), "screen_line": (24, 38, 30),
    "rack": (26, 29, 34), "header": (36, 40, 47), "inv": (48, 52, 60),
    "gauge_frame": (200, 205, 212), "gauge_bg": (11, 12, 14), "tick": (122, 26, 26), "tick_major": (192, 48, 48),
    "in": (51, 153, 255), "out_c": (230, 150, 46), "waste": (192, 80, 224), "cat": (80, 200, 120),
    "hazard": (230, 180, 30), "arrow_empty": (24, 27, 32), "arrow_full": (90, 220, 120),
    "btn": (42, 46, 53), "btn_hover": (56, 62, 72), "btn_dis": (34, 37, 42), "btn_hi": (74, 80, 90),
    "ok": (85, 255, 85), "wait": (255, 170, 0), "err": (255, 85, 85), "off": (128, 128, 128),
}


def rgb_int(c):
    return (c[0] << 16) | (c[1] << 8) | c[2]


# ---- Grille machine (176×222) --------------------------------------------------------------
MW, MH = 176, 222
HEADER = (5, 4, 170, 16)
ZONE_PROCESS = (5, 19, 103, 79)
ZONE_SCREEN = (5, 82, 103, 117)
ZONE_RACK = (106, 19, 170, 117)
RACK_INNER = (107, 63)              # x intérieur, largeur intérieure
CONTROL_Y = 120
INV_TOP = 140
SCREEN_LINES_Y = (85, 96, 107)
SCREEN_SEPS_Y = (94, 105)

# Jauges : cadre 12 px de large (x0..x0+11), y 32..115 ; remplissage 8×80 (x0+2.., y 34..113) ; icône y 21
GAUGE_PITCH = 16
GAUGE_Y0, GAUGE_Y1 = 32, 115
FILL_Y0, FILL_H = 34, 80
ICON_Y = 21

# ---- Grille réacteur (256×240) --------------------------------------------------------------
RW, RH = 256, 240
R_HEADER = (5, 4, 250, 16)
R_FUEL = (5, 19, 170, 44)
R_SCREEN = (5, 47, 170, 117)
R_RACK = (173, 19, 250, 117)
R_RACK_INNER = (174, 76)
R_ROW_A, R_ROW_B = 120, 136
R_INV_TOP = 158
R_TOGGLES = (172, 155, 250, 235)
R_SCREEN_COL_X = (9, 91)            # x des libellés des 2 colonnes ; valeurs alignées à droite à 85 / 166
R_SCREEN_VAL_X = (85, 166)
R_SCREEN_ROWS_Y = (50, 63, 76, 89, 102)
R_SCREEN_SEPS_Y = (60, 73, 86, 99)
R_TOGGLE_ROWS_Y = (160, 178, 196, 214)

# ---- Icônes 9×9 ----------------------------------------------------------------------------
ICONS = {
    "energy": [".....##..", "....##...", "...##....", "..######.", "....##...", "...##....",
               "..##.....", ".##......", "........."],
    "fluid":  ["....#....", "....#....", "...###...", "...###...", "..#####..", "..#####..",
               "..#####..", "...###...", "........."],
    "tails":  ["....#....", "....#....", "...#.#...", "...#.#...", "..#...#..", "..#...#..",
               "..#...#..", "...###...", "........."],
    "heat":   ["...##....", "...#.#...", "...#.#...", "...###...", "...###...", "..#####..",
               "..#####..", "...###...", "........."],
    "rods":   ["#.#.#.#..", "#.#.#.#..", "#.#.#.#..", "#.#.#.#..", "#.#.#.#..", "#.#.#.#..",
               ".........", "#######..", "........."],
    "steam":  ["..#..#...", ".#..#....", "..#..#...", ".#..#....", ".........", ".#######.",
               "#########", ".#######.", "........."],
}

# Fluides attendus (couleur des icônes et des maquettes) ; en jeu la couleur suit le fluide réel
FLUID = {"tbp": (200, 180, 120), "h2so4": (230, 210, 60), "hf": (160, 230, 230), "uf6n": (200, 230, 120),
         "uf6e": (180, 220, 90), "uf6d": (160, 200, 110), "water": (60, 120, 230), "steam": (230, 240, 250),
         "boron": (230, 240, 250)}
ENERGY_ICON = (255, 200, 60)

# ---- Layouts machines -------------------------------------------------------------------------
# slots : 4 slots du conteneur (0 entrée, 1..3 sorties) -> (x, y, rôle) ou None (caché)
# gauges : (source, icône, couleur icône) ; source = energy | in | out | tails
# line2 : 2e ligne de l'écran (energy | tbp | acid | hf | enrich | burnup)
SLOT_1TO1 = [(22, 41, "in"), (72, 41, "out"), None, None]
E = ("energy", "energy", ENERGY_ICON)
LAYOUTS = {
    "crusher":   dict(slots=SLOT_1TO1, arrow=(43, 42), gauges=[E], line2="energy"),
    "leacher":   dict(slots=SLOT_1TO1, arrow=(43, 42), gauges=[E, ("in", "fluid", FLUID["h2so4"])], line2="acid"),
    "converter": dict(slots=SLOT_1TO1, arrow=(43, 42),
                      gauges=[E, ("in", "fluid", FLUID["hf"]), ("out", "fluid", FLUID["uf6n"])], line2="hf"),
    "centrifuge": dict(slots=[None, None, None, None], arrow=(42, 42),
                       gauges=[E, ("in", "fluid", FLUID["uf6n"]), ("out", "fluid", FLUID["uf6e"]),
                               ("tails", "tails", FLUID["uf6d"])], line2="enrich"),
    "sinter":    dict(slots=SLOT_1TO1, arrow=(43, 42), gauges=[E, ("in", "fluid", FLUID["uf6d"])], line2="energy"),
    "pool":      dict(slots=SLOT_1TO1, arrow=(43, 42), gauges=[E], line2="burnup"),
    "purex":     dict(slots=[(22, 41, "in"), (76, 23, "out"), (76, 41, "out"), (76, 59, "waste")], arrow=(45, 42),
                      gauges=[E, ("in", "fluid", FLUID["tbp"])], line2="tbp"),
    "distiller": dict(slots=[(22, 41, "cat"), None, None, None], arrow=(43, 42),
                      gauges=[E, ("in", "fluid", FLUID["h2so4"]), ("tails", "fluid", FLUID["water"]),
                              ("out", "fluid", FLUID["hf"])], line2="energy"),
    "mixer":     dict(slots=[(22, 41, "cat"), None, None, None], arrow=(43, 42),
                      gauges=[E, ("in", "fluid", FLUID["water"]), ("tails", "fluid", FLUID["tbp"]),
                              ("out", "fluid", FLUID["tbp"])], line2="energy"),
}

# Réacteur : jauges fixes (la 5e, bore, n'est active qu'en MK3)
REACTOR_GAUGES = [("heat", "heat", (255, 120, 60)), ("rods", "rods", (170, 175, 185)),
                  ("coolant", "fluid", FLUID["water"]), ("steam", "steam", FLUID["steam"]),
                  ("boron", "fluid", FLUID["boron"])]


def rack_x0(col, n, inner=RACK_INNER):
    """x du cadre de la colonne {col} sur {n}, colonnes centrées dans le rack."""
    x, w = inner
    return x + (w - (GAUGE_PITCH * n - 4)) // 2 + GAUGE_PITCH * col


# ---- Primitives -------------------------------------------------------------------------------
def bevel(d, x0, y0, x1, y1, fill, hi, lo):
    d.rectangle([x0, y0, x1, y1], fill=fill)
    d.line([x0, y0, x1 - 1, y0], fill=hi); d.line([x0, y0, x0, y1 - 1], fill=hi)
    d.line([x0 + 1, y1, x1, y1], fill=lo); d.line([x1, y0 + 1, x1, y1], fill=lo)


def inset(d, box, fill=None):
    x0, y0, x1, y1 = box
    bevel(d, x0, y0, x1, y1, fill or P["inset"], P["inset_lo"], P["inset_hi"])


def panel(d, w, h):
    d.rectangle([0, 0, w - 1, h - 1], fill=P["out"])
    bevel(d, 1, 1, w - 2, h - 2, P["steel"], P["hi"], P["lo"])
    for cx, cy in [(3, 3), (w - 4, 3), (3, h - 4), (w - 4, h - 4)]:
        d.point((cx, cy), fill=P["hi"]); d.point((cx + 1, cy + 1), fill=P["lo"])


def header(d, box):
    inset(d, box, P["header"])
    x0, y0 = box[0], box[1]
    for x in range(x0 + 3, x0 + 9):
        for y in range(y0 + 3, y0 + 10):
            d.point((x, y), fill=P["hazard"] if ((x + y) // 2) % 2 == 0 else (25, 25, 25))


def slot(d, x, y, role=None):
    tint = {"in": P["in"], "out": P["out_c"], "waste": P["waste"], "cat": P["cat"]}.get(role)
    lo = tuple(c // 2 for c in tint) if tint else P["inset_lo"]
    hi = tint or P["inset_hi"]
    bevel(d, x - 1, y - 1, x + 16, y + 16, P["slot"], lo, hi)
    if role == "waste":
        for i in range(3):
            d.point((x + 13 + i, y), fill=P["hazard"]); d.point((x + 15, y + i), fill=P["hazard"])


def icon(d, name, x, y, color):
    for j, row in enumerate(ICONS[name]):
        for i, ch in enumerate(row):
            if ch == "#":
                d.point((x + i, y + j), fill=color)


def gauge_frame(d, x0, icon_name, icon_color):
    icon(d, icon_name, x0 + 1, ICON_Y, icon_color)
    d.rectangle([x0, GAUGE_Y0, x0 + 11, GAUGE_Y1], fill=P["gauge_frame"])
    d.rectangle([x0 + 1, GAUGE_Y0 + 1, x0 + 10, GAUGE_Y1 - 1], fill=P["gauge_bg"])


def arrow_shape(fill):
    img = Image.new("RGBA", (24, 16), (0, 0, 0, 0))
    td = ImageDraw.Draw(img)
    td.rectangle([0, 5, 15, 10], fill=fill)
    td.polygon([(15, 1), (23, 7), (23, 8), (15, 14)], fill=fill)
    return img


def inventory(d, top):
    inset(d, (6, top - 3, 169, top + 77), P["inv"])
    for r in range(3):
        for c in range(9):
            slot(d, 8 + 18 * c, top + 18 * r)
    for c in range(9):
        slot(d, 8 + 18 * c, top + 58)


# ---- Fonds ----------------------------------------------------------------------------------
def machine_background(L):
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    panel(d, MW, MH)
    header(d, HEADER)
    inset(d, ZONE_PROCESS)
    inset(d, ZONE_SCREEN, P["screen"])
    for y in SCREEN_SEPS_Y:
        d.line([7, y, 101, y], fill=P["screen_line"])
    inset(d, ZONE_RACK, P["rack"])
    for s in L["slots"]:
        if s:
            slot(d, *s)
    img.alpha_composite(arrow_shape(P["arrow_empty"]), L["arrow"])
    n = len(L["gauges"])
    for i, (_, ic, col) in enumerate(L["gauges"]):
        gauge_frame(d, rack_x0(i, n), ic, col)
    inventory(d, INV_TOP)
    return img


def reactor_background():
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    panel(d, RW, RH)
    header(d, R_HEADER)
    inset(d, R_FUEL, (30, 34, 40))
    for x in range(R_FUEL[0] + 2, R_FUEL[2] - 1):              # bande de danger au-dessus de la baie
        for y in (R_FUEL[1] + 2, R_FUEL[1] + 3):
            d.point((x, y), fill=P["hazard"] if ((x + y) // 3) % 2 == 0 else (25, 25, 25))
    for i in range(8):
        slot(d, 16 + 18 * i, 24, "in")
    inset(d, R_SCREEN, P["screen"])
    for y in R_SCREEN_SEPS_Y:
        d.line([7, y, 168, y], fill=P["screen_line"])
    d.line([88, 49, 88, 115], fill=P["screen_line"])           # séparateur de colonnes
    inset(d, R_RACK, P["rack"])
    n = len(REACTOR_GAUGES)
    for i, (_, ic, col) in enumerate(REACTOR_GAUGES):
        gauge_frame(d, rack_x0(i, n, R_RACK_INNER), ic, col)
    inventory(d, R_INV_TOP)
    inset(d, R_TOGGLES, P["inv"])
    return img


# ---- Feuille de sprites (gui_sprites.png) -----------------------------------------------------
SPR_ARROW = (0, 0)
SPR_LED = (24, 0)            # 4 × 6×6 : arrêt, actif, attente, bloqué
SPR_TOGGLE_ON, SPR_TOGGLE_OFF = (48, 0), (48, 8)
SPR_FILL_ENERGY, SPR_FILL_HEAT, SPR_FILL_FLUID, SPR_FILL_RODS = (0, 16), (8, 16), (16, 16), (24, 16)
SPR_TICKS, SPR_NA = (32, 16), (40, 16)
SPR_BTN_Y = (100, 114, 128)  # normal, survol, désactivé : 200×14


def sprites():
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    img.alpha_composite(arrow_shape(P["arrow_full"]), SPR_ARROW)
    for i, st in enumerate(("off", "ok", "wait", "err")):
        x = SPR_LED[0] + 6 * i
        d.rectangle([x, 0, x + 5, 5], fill=P["out"])
        d.rectangle([x + 1, 1, x + 4, 4], fill=P[st])
        d.point((x + 1, 1), fill=(255, 255, 255))
    # bascule à la Reactor Info : 2 cases ; marche = case droite verte, arrêt = case gauche rouge
    for (x, y), on in ((SPR_TOGGLE_ON, True), (SPR_TOGGLE_OFF, False)):
        d.rectangle([x, y, x + 15, y + 7], fill=P["out"])
        d.rectangle([x + 1, y + 1, x + 7, y + 6], fill=(70, 74, 82) if on else (200, 60, 60))
        d.rectangle([x + 8, y + 1, x + 14, y + 6], fill=(60, 170, 80) if on else (70, 74, 82))
    for i in range(FILL_H):                                    # remplissages 8×80, segmentés (2 px)
        y = SPR_FILL_ENERGY[1] + FILL_H - 1 - i
        t = i / (FILL_H - 1)
        dim = 0.82 if (i // 2) % 2 == 1 else 1.0

        def c(rgb):
            return tuple(int(v * dim) for v in rgb)
        d.line([0, y, 7, y], fill=c((255, int(120 + 110 * t), int(20 + 40 * t))))                       # énergie
        d.line([8, y, 15, y], fill=c((int(60 + 195 * min(1, t * 2)), int(200 - 170 * max(0, t * 2 - 1)), 40)))  # chaleur
        g = 255 if dim == 1.0 else 210
        d.line([16, y, 23, y], fill=(g, g, g))                                                            # fluide (teinté)
        d.line([24, y, 31, y], fill=c((150, 156, 168)))                                                   # barres
    for k in range(1, 8):                                      # graduations (par-dessus le remplissage)
        y = SPR_TICKS[1] + FILL_H - 1 - 10 * k
        major = k % 2 == 0
        d.line([32, y, 32 + (4 if major else 2), y], fill=P["tick_major"] if major else P["tick"])
    for x in range(8):                                         # hachures « non disponible »
        for y in range(FILL_H):
            if (x + y) % 4 < 2:
                d.point((SPR_NA[0] + x, SPR_NA[1] + y), fill=(60, 64, 72, 200))
    for y0, fill, hi in zip(SPR_BTN_Y, (P["btn"], P["btn_hover"], P["btn_dis"]),
                            (P["btn_hi"], (110, 118, 130), (48, 52, 58))):
        bevel(d, 0, y0, 199, y0 + 13, fill, hi, P["inset_lo"])
        d.line([0, y0, 0, y0 + 13], fill=P["out"]); d.line([199, y0, 199, y0 + 13], fill=P["out"])
        d.line([0, y0 + 13, 199, y0 + 13], fill=P["out"])
    return img


# ---- Java (GuiLayouts.java) -------------------------------------------------------------------
GAUGE_SRC = {"energy": 0, "in": 1, "out": 2, "tails": 3}
ROLE = {"in": 0, "out": 1, "waste": 2, "cat": 3}
LINE2 = ["energy", "tbp", "acid", "hf", "enrich", "burnup"]


def java_layouts(fluids):
    """fluids : liste (nom, couleur RGB) pour la teinte des jauges selon le fluide réel."""
    L = ["package com.newreactors.gui;", "",
         "// GÉNÉRÉ par tools/gen_content.py (tools/gui_layouts.py) : ne pas éditer à la main.", "",
         "/** Positions de la charte GUI (docs/GUI_STYLE.md), relatives au coin du GUI. */",
         "public final class GuiLayouts {", "",
         "    private GuiLayouts() {}", "",
         f"    public static final int MACHINE_W = {MW}, MACHINE_H = {MH}, INV_TOP = {INV_TOP}, CONTROL_Y = {CONTROL_Y};",
         f"    public static final int REACTOR_W = {RW}, REACTOR_H = {RH}, R_INV_TOP = {R_INV_TOP};",
         f"    public static final int R_ROW_A = {R_ROW_A}, R_ROW_B = {R_ROW_B};",
         f"    public static final int GAUGE_Y0 = {GAUGE_Y0}, GAUGE_Y1 = {GAUGE_Y1}, FILL_Y0 = {FILL_Y0}, FILL_H = {FILL_H}, ICON_Y = {ICON_Y};",
         "    /** Coordonnée des slots cachés (hors écran). */",
         "    public static final int HIDDEN = -2000;",
         "    public static final int SRC_ENERGY = 0, SRC_IN = 1, SRC_OUT = 2, SRC_TAILS = 3;",
         "    public static final int ROLE_IN = 0, ROLE_OUT = 1, ROLE_WASTE = 2, ROLE_CAT = 3;",
         "    public static final int LINE_ENERGY = 0, LINE_TBP = 1, LINE_ACID = 2, LINE_HF = 3, LINE_ENRICH = 4, LINE_BURNUP = 5;",
         f"    public static final int[] SCREEN_LINES_Y = {{{', '.join(map(str, SCREEN_LINES_Y))}}};",
         f"    public static final int[] R_SCREEN_ROWS_Y = {{{', '.join(map(str, R_SCREEN_ROWS_Y))}}};",
         f"    public static final int[] R_SCREEN_COL_X = {{{', '.join(map(str, R_SCREEN_COL_X))}}};",
         f"    public static final int[] R_SCREEN_VAL_X = {{{', '.join(map(str, R_SCREEN_VAL_X))}}};",
         f"    public static final int[] R_TOGGLE_ROWS_Y = {{{', '.join(map(str, R_TOGGLE_ROWS_Y))}}};",
         f"    public static final int R_TOGGLE_X = {R_TOGGLES[0] + 4};",
         f"    /** x des cadres de jauge du réacteur : chaleur, barres, eau, vapeur, bore. */",
         "    public static final int[] R_GAUGE_X = {" + ", ".join(
             str(rack_x0(i, len(REACTOR_GAUGES), R_RACK_INNER)) for i in range(len(REACTOR_GAUGES))) + "};",
         "    // sprites (gui_sprites.png)",
         f"    public static final int SPR_ARROW_U = {SPR_ARROW[0]}, SPR_ARROW_V = {SPR_ARROW[1]};",
         f"    public static final int SPR_LED_U = {SPR_LED[0]}, SPR_TOGGLE_U = {SPR_TOGGLE_ON[0]}, SPR_TOGGLE_ON_V = {SPR_TOGGLE_ON[1]}, SPR_TOGGLE_OFF_V = {SPR_TOGGLE_OFF[1]};",
         f"    public static final int SPR_FILL_V = {SPR_FILL_ENERGY[1]}, SPR_FILL_ENERGY_U = {SPR_FILL_ENERGY[0]}, SPR_FILL_HEAT_U = {SPR_FILL_HEAT[0]}, SPR_FILL_FLUID_U = {SPR_FILL_FLUID[0]}, SPR_FILL_RODS_U = {SPR_FILL_RODS[0]};",
         f"    public static final int SPR_TICKS_U = {SPR_TICKS[0]}, SPR_NA_U = {SPR_NA[0]};",
         f"    public static final int[] SPR_BTN_V = {{{', '.join(map(str, SPR_BTN_Y))}}};",
         "",
         "    /** Layout d'une machine. slots[i] = {x, y, rôle} (x = HIDDEN si caché) ; gauges = sources ; gaugeX = x des cadres. */",
         "    public static final class Machine {",
         "        public final int[][] slots;",
         "        public final int arrowX, arrowY, line2;",
         "        public final int[] gauges, gaugeX;",
         "",
         "        Machine(int[][] slots, int arrowX, int arrowY, int[] gauges, int[] gaugeX, int line2) {",
         "            this.slots = slots; this.arrowX = arrowX; this.arrowY = arrowY;",
         "            this.gauges = gauges; this.gaugeX = gaugeX; this.line2 = line2;",
         "        }",
         "    }", "",
         "    public static Machine machine(String typeId) {",
         "        switch (typeId) {"]
    for mid, Lm in LAYOUTS.items():
        slots = ", ".join("{%d, %d, %d}" % (s[0], s[1], ROLE[s[2]]) if s else "{HIDDEN, HIDDEN, -1}" for s in Lm["slots"])
        n = len(Lm["gauges"])
        gs = ", ".join(str(GAUGE_SRC[g[0]]) for g in Lm["gauges"])
        gx = ", ".join(str(rack_x0(i, n)) for i in range(n))
        L.append(f'            case "{mid}": return new Machine(new int[][] {{{slots}}}, {Lm["arrow"][0]}, {Lm["arrow"][1]},')
        L.append(f'                    new int[] {{{gs}}}, new int[] {{{gx}}}, {LINE2.index(Lm["line2"])});')
    L += ["            default: return machine(\"crusher\");",
          "        }",
          "    }", "",
          "    /** Couleur d'affichage d'un fluide (jauges), 0xRRGGBB ; gris si inconnu. */",
          "    public static int fluidColor(String name) {",
          "        if (name == null) return 0x808080;",
          "        switch (name) {"]
    for name, col in fluids:
        L.append(f'            case "{name}": return 0x{rgb_int(col):06X};')
    L += ['            case "water": return 0x3F76E4;',
          '            case "lava": return 0xE06010;',
          "            default: return 0xA0A0A0;",
          "        }",
          "    }",
          "}"]
    return "\n".join(L) + "\n"
