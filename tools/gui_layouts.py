"""Charte GUI commune (docs/GUI_STYLE.md) : palette, primitives pixel, layouts des machines et du réacteur.

Source unique utilisée par :
- tools/gen_content.py : fonds textures/gui/machine_<id>.png, reactor_controller.png, gui_sprites.png
  et src/main/java/com/newreactors/gui/GuiLayouts.java ;
- tools/gui_mockup.py : maquettes avec valeurs d'exemple.
"""
from PIL import Image, ImageDraw

# ---- Palette ------------------------------------------------------------------------------
P = {
    "out": (15, 19, 20), "steel": (168, 89, 41), "hi": (238, 172, 112), "lo": (82, 45, 27),
    "inset": (41, 47, 49), "inset_hi": (238, 172, 112), "inset_lo": (18, 23, 24),
    "slot": (86, 75, 67), "screen": (33, 41, 42), "screen_line": (60, 68, 68),
    "rack": (34, 40, 42), "header": (235, 186, 145), "inv": (53, 59, 59),
    "gauge_frame": (104, 120, 120), "gauge_bg": (22, 32, 40),
    "tick": (116, 135, 136), "tick_major": (172, 190, 186),
    "in": (139, 189, 255), "out_c": (242, 188, 100), "waste": (209, 167, 239), "cat": (145, 210, 163),
    "hazard": (224, 175, 87), "arrow_empty": (80, 105, 117), "arrow_full": (142, 229, 185),
    "btn": (200, 152, 115), "btn_hover": (245, 201, 158), "btn_dis": (137, 139, 138),
    "btn_hi": (247, 200, 153), "ok": (142, 229, 185), "wait": (255, 190, 90),
    "err": (255, 119, 108), "off": (145, 153, 148),
}

def rgb_int(c):
    return (c[0] << 16) | (c[1] << 8) | c[2]


# ---- Grille machine (176×222) --------------------------------------------------------------
MW, MH = 176, 222
PW, PH = 212, 240
P_INV_TOP, P_CONTROL_Y = 156, 126
P_BAR = (43, 69, 46, 5)
P_GAUGE_Y, P_GAUGE_H, P_ICON_Y = 38, 36, 24
P_GAUGE_X = (161, 185)
P_LED_X = PW - 15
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
R_FUEL = (5, 47, 156, 75)
R_FUEL_X, R_FUEL_Y = 11, 58
R_SCREEN = (5, 78, 156, 116)
R_RACK = (159, 47, 250, 116)   # 6 jauges : chaleur, barres, eau, vapeur, bore, Nébrium
R_METRIC_X = (5, 67, 129, 191)   # alignés sur la rangée A (SCRAM, réarmer, −, +)
R_METRIC_W = 59
R_GAUGE_X = (161, 176, 191, 206, 221, 236)
R_GAUGE_Y, R_GAUGE_H, R_ICON_Y = 64, 34, 51
R_ROW_A, R_ROW_B = 119, 135
R_INV_TOP = 160
R_TOGGLES = (172, 155, 250, 237)
R_SCREEN_COL_X = (9, 94)
R_SCREEN_VAL_X = (86, 152)
R_SCREEN_ROWS_Y = (82, 93, 104)
R_SCREEN_SEPS_Y = (91, 102)
R_TOGGLE_ROWS_Y = (170, 186, 202, 218)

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
         "boron": (142, 229, 185), "nebrium": (220, 30, 30)}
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
    "purex":     dict(slots=[(15, 49, "in"), (117, 33, "out"), (117, 51, "out"), (117, 69, "waste")], arrow=(0, 0),
                      gauges=[E, ("in", "fluid", FLUID["tbp"])], line2="tbp"),
    "distiller": dict(slots=[(22, 41, "cat"), None, None, None], arrow=(43, 42),
                      gauges=[E, ("in", "fluid", FLUID["h2so4"]), ("tails", "fluid", FLUID["water"]),
                              ("out", "fluid", FLUID["hf"])], line2="energy"),
    "mixer":     dict(slots=[(22, 41, "cat"), None, None, None], arrow=(43, 42),
                      gauges=[E, ("in", "fluid", FLUID["water"]), ("tails", "fluid", FLUID["tbp"]),
                              ("out", "fluid", FLUID["tbp"])], line2="energy"),
    "foundry":   dict(slots=[(22, 41, "in"), None, None, None], arrow=(43, 42),
                      gauges=[E, ("out", "fluid", FLUID["nebrium"])], line2="energy"),
}

# Réacteur : jauges fixes (5e bore et 6e Nébrium enrichi : MK3 seulement)
REACTOR_GAUGES = [("heat", "heat", (255, 120, 60)), ("rods", "rods", (170, 175, 185)),
                  ("coolant", "fluid", FLUID["water"]), ("steam", "steam", FLUID["steam"]),
                  ("boron", "fluid", FLUID["boron"]), ("nebrium", "fluid", FLUID["nebrium"])]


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


def rivet(d, cx, cy):
    d.ellipse((cx - 2, cy - 2, cx + 2, cy + 2), fill=P["lo"], outline=P["out"])
    d.line((cx - 1, cy, cx + 1, cy - 1), fill=P["hi"])


def panel(d, w, h):
    d.rectangle([0, 0, w - 1, h - 1], fill=P["out"])
    bevel(d, 1, 1, w - 2, h - 2, P["steel"], P["hi"], P["lo"])
    d.rectangle((2, 2, w - 3, h - 3), outline=P["lo"])
    for cx, cy in ((3, 3), (w - 4, 3), (3, h - 4), (w - 4, h - 4)):
        rivet(d, cx, cy)


def title_stripes(d, right, y):
    for x in range(right - 9, right + 1, 3):
        d.line((x, y + 3, x + 2, y), fill=(179, 128, 88))


def header(d, box):
    x, y, right, bottom = box
    inset(d, box, P["header"])
    # Le Java dessine le nom en blanc et le statut dans sa couleur de signal.
    bevel(d, x + 7, y + 1, (right - 29 if box == HEADER else right - 60), bottom - 1, P["screen"], P["lo"], P["hi"])
    inset(d, ((right - 13 if box == HEADER else right - 44), y + 1, right - 2, bottom - 1), P["screen"])
    title_stripes(d, right - (17 if box == HEADER else 49), y + 4)


def slot(d, x, y, role=None):
    tint = {"in": P["in"], "out": P["out_c"], "waste": P["waste"], "cat": P["cat"]}.get(role)
    bevel(d, x - 1, y - 1, x + 16, y + 16, P["slot"], P["inset_lo"], P["inset_hi"])
    if tint:
        d.line([x, y + 15, x + 15, y + 15], fill=tint)
        d.line([x, y, x + 3, y], fill=tint)
    if role == "waste":
        for i in range(3):
            d.point((x + 13 + i, y), fill=P["hazard"]); d.point((x + 15, y + i), fill=P["hazard"])


def icon(d, name, x, y, color):
    for j, row in enumerate(ICONS[name]):
        for i, ch in enumerate(row):
            if ch == "#":
                d.point((x + i, y + j), fill=color)


def gauge_frame(d, x, icon_name, icon_color, fill_y=FILL_Y0, fill_h=FILL_H, icon_y=ICON_Y):
    if icon_name is not None:
        icon(d, icon_name, x + 1, icon_y, icon_color)
    top, bottom = fill_y - 2, fill_y + fill_h + 1
    bevel(d, x, top, x + 11, bottom, P["gauge_bg"], P["gauge_frame"], (53, 68, 73))
    d.line([x, top, x + 2, top], fill=P["tick_major"])
    d.line([x + 9, top, x + 11, top], fill=P["tick_major"])


def arrow_shape(fill):
    img = Image.new("RGBA", (24, 16), (0, 0, 0, 0))
    td = ImageDraw.Draw(img)
    td.rectangle([0, 5, 15, 10], fill=fill)
    td.polygon([(15, 1), (23, 7), (23, 8), (15, 14)], fill=fill)
    return img


def inventory(d, top):
    d.rectangle((5, top - 11, 67, top - 3), fill=P["header"])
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
    for x in (ZONE_RACK[0] + 5, ZONE_RACK[2] - 5):
        rivet(d, x, CONTROL_Y + 6)
    inventory(d, INV_TOP)
    return img


def purex_background():
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    panel(d, PW, PH)
    header(d, (5, 4, PW - 6, 16))
    inset(d, (5, 20, 145, 92))
    d.line([(31, 57), (105, 57), (105, 41), (116, 41)], fill=P["arrow_empty"], width=2)
    d.line([(105, 57), (105, 77), (116, 77)], fill=P["arrow_empty"], width=2)
    d.line([105, 59, 116, 59], fill=P["arrow_empty"], width=2)
    d.rectangle([104, 56, 106, 58], fill=P["arrow_full"])
    for entry in LAYOUTS["purex"]["slots"]:
        slot(d, *entry)
    x, y, w, h = P_BAR
    bevel(d, x, y, x + w - 1, y + h - 1, (46, 66, 75), P["inset_lo"], P["gauge_frame"])
    inset(d, (149, 20, PW - 6, 92), P["rack"])
    for x, (_, name, col) in zip(P_GAUGE_X, LAYOUTS["purex"]["gauges"]):
        gauge_frame(d, x, name, col, P_GAUGE_Y, P_GAUGE_H, P_ICON_Y)
    for x in (5, 107):
        inset(d, (x, 97, x + 99, 122), P["screen"])
        d.line([x + 4, 102, x + 4, 117], fill=P["gauge_frame"])
    inventory(d, P_INV_TOP)
    inset(d, (173, P_INV_TOP - 3, PW - 6, P_INV_TOP + 77), P["rack"])
    for x in range(179, PW - 9, 7):
        for y in range(P_INV_TOP + 4, P_INV_TOP + 73, 5):
            d.line([x, y, x + 2, y], fill=P["gauge_frame"])
    return img


def reactor_background():
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    panel(d, RW, RH)
    header(d, R_HEADER)
    for x, accent in zip(R_METRIC_X, (P["ok"], P["hazard"], P["gauge_frame"], FLUID["nebrium"])):
        inset(d, (x, 20, x + R_METRIC_W, 43), P["screen"])
        d.line([x + 4, 24, x + 4, 39], fill=accent)
    inset(d, R_FUEL, P["rack"])
    for i in range(8):
        slot(d, R_FUEL_X + 18 * i, R_FUEL_Y, "in")
    inset(d, R_SCREEN, P["screen"])
    for y in R_SCREEN_SEPS_Y:
        d.line([8, y, R_SCREEN[2] - 3, y], fill=P["screen_line"])
    inset(d, R_RACK, P["rack"])
    for x, (_, name, col) in zip(R_GAUGE_X, REACTOR_GAUGES):
        gauge_frame(d, x, name, col, R_GAUGE_Y, R_GAUGE_H, R_ICON_Y)
    inventory(d, R_INV_TOP)
    inset(d, R_TOGGLES, P["rack"])
    for y in R_TOGGLE_ROWS_Y:
        bevel(d, 175, y - 1, 247, y + 11, P["inset"], P["steel"], P["out"])
        d.line((175, y - 1, 185, y - 1), fill=P["hi"])
    for x in range(88, 154, 6):
        d.line((x, 49, x - 3, 53), fill=(160, 133, 77), width=2)
    for x in R_METRIC_X:
        d.line((x + 1, 21, x + R_METRIC_W - 2, 21), fill=(162, 82, 35))
        d.line((x + 1, 22, x + 1, 40), fill=(233, 153, 87))
    for x in R_GAUGE_X:
        d.line((x, 100, x + 11, 100), fill=P["steel"])
    d.line((4, 76, R_FUEL[2], 76), fill=(101, 51, 26))
    for y in (45, 117):
        d.line((4, y, 251, y), fill=(101, 51, 26))
    return img


INFO_BACKGROUNDS = {
    "info_turbine": (200, 112, 2, 46, 86),
    "info_condenser": (200, 112, 2, 46, 86),
    "info_power": (200, 112, 1, 30, 86),
    "info_pressurizer": (200, 112, 2, 46, 86),
    "info_separator": (200, 112, 2, 46, 86),
    "battery": (176, 92, 1, 28, 64),
    "info_nebrium": (200, 112, 3, 62, 86),
}


def info_background(name):
    w, h, count, screen_x, screen_height = INFO_BACKGROUNDS[name]
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    panel(d, w, h)
    # Texte sombre dessiné à x=8 et voyant dessiné à x=W-14.
    inset(d, (5, 5, w - 6, 16), P["header"])
    title_stripes(d, w - 22, 8)
    inset(d, (w - 15, 6, w - 8, 13), P["rack"])
    inset(d, (screen_x, 20, w - 9, 19 + screen_height), (30, 37, 36))
    for y in range(34, 57 if name == "battery" else 90, 11):
        d.line((screen_x + 3, y, w - 12, y), fill=P["screen_line"])
    for i in range(count):
        gauge_frame(d, 10 + 16 * i, None, None, 22, screen_height - 4)
    return img


# Core catcher MK3 (176×166) : slots 2×2 de corium (ContainerCoreCatcher.SLOTS), écran, inventaire à 84.
CC_W, CC_H, CC_INV_TOP = 176, 166, 84
CC_SLOTS = ((13, 29), (31, 29), (13, 47), (31, 47))


def core_catcher_background():
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    panel(d, CC_W, CC_H)
    inset(d, (5, 5, CC_W - 6, 16), P["header"])
    title_stripes(d, CC_W - 22, 8)
    inset(d, (CC_W - 15, 6, CC_W - 8, 13), P["rack"])
    inset(d, (7, 21, 52, 69))
    # Bac blindé : rebords épais et marquage de manutention sous les quatre logements.
    bevel(d, 9, 23, 50, 26, P["gauge_frame"], P["inset_hi"], P["lo"])
    for x in range(13, 47, 6):
        d.line((x, 67, x + 2, 65), fill=P["hazard"])
    for x, y in CC_SLOTS:
        slot(d, x, y, "waste")
    inset(d, (56, 20, CC_W - 7, 70), (30, 37, 36))
    for y in (33, 44, 55):
        d.line((59, y, CC_W - 10, y), fill=P["screen_line"])
    inventory(d, CC_INV_TOP)
    return img


# Chaudière de démarrage (176×166) : foyer + slot combustible (ContainerBoiler.FUEL_X/Y), jauges eau / vapeur
# (GuiBoiler.WATER_X / STEAM_X, remplissage y 22, hauteur 44), écran, inventaire à 84.
BO_W, BO_H, BO_INV_TOP = 176, 166, 84
BO_FUEL = (22, 49)
BO_GAUGES = (58, 74)
BO_FLAME = (23, 29)


def boiler_background():
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    panel(d, BO_W, BO_H)
    inset(d, (5, 5, BO_W - 6, 16), P["header"])
    title_stripes(d, BO_W - 22, 8)
    inset(d, (BO_W - 15, 6, BO_W - 8, 13), P["rack"])
    # Foyer : porte en fonte (grille) au-dessus du slot combustible
    inset(d, (7, 21, 52, 69))
    fx, fy = BO_FLAME
    bevel(d, fx - 3, fy - 3, fx + 15, fy + 15, (52, 40, 34), P["lo"], P["hi"])
    d.rectangle((fx - 1, fy - 1, fx + 13, fy + 13), fill=(24, 18, 16))
    for x in range(fx + 1, fx + 13, 3):
        d.line((x, fy + 13, x, fy + 15), fill=P["gauge_frame"])
    slot(d, *BO_FUEL, "in")
    for x in range(11, 49, 6):
        d.line((x, 68, x + 2, 66), fill=P["hazard"])
    for gx in BO_GAUGES:
        gauge_frame(d, gx, None, None, 22, 44)
    inset(d, (90, 20, BO_W - 7, 70), (30, 37, 36))
    for y in (33, 44, 55):
        d.line((93, y, BO_W - 10, y), fill=P["screen_line"])
    inventory(d, BO_INV_TOP)
    return img


def _small_frame(d, w, h):
    panel(d, w, h)
    inset(d, (5, 5, w - 6, 16), P["header"])
    title_stripes(d, w - 22, 8)
    inset(d, (w - 15, 6, w - 8, 13), P["rack"])


# Ports combustible (176×166) : 8 emplacements 2×4 (ContainerFuelPort.slotX/slotY), écran, inventaire à 84.
FP_W, FP_H, FP_INV_TOP = 176, 166, 84


def fuel_port_background():
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    _small_frame(d, FP_W, FP_H)
    inset(d, (7, 21, 85, 63))
    # Deux glissières retiennent le magasin d’assemblages, en dehors des slots.
    for y in (22, 61):
        bevel(d, 10, y, 82, y + 1, P["gauge_frame"], P["gauge_frame"], P["inset_lo"])
        for x in (11, 80):
            d.point((x, y), fill=P["hi"])
    for i in range(8):
        slot(d, 11 + 18 * (i % 4), 26 + 18 * (i // 4), "in")
    d.rectangle((5, 64, 86, 73), fill=P["header"])
    inset(d, (89, 20, FP_W - 7, 70), (30, 37, 36))
    for y in (33, 44, 55):
        d.line((92, y, FP_W - 10, y), fill=P["screen_line"])
    inventory(d, FP_INV_TOP)
    return img


# Extracteur d'objets (176×174) : filtre 3×3 (ContainerExtractor.slotX/slotY), écran, bouton à (74, 64), inventaire à 92.
EX_W, EX_H, EX_INV_TOP = 176, 174, 92


def item_extractor_background():
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    _small_frame(d, EX_W, EX_H)
    inset(d, (7, 19, 69, 81))
    # Le filtre est une cassette à deux oreilles de fixation et poignée encastrée.
    for x in (9, 67):
        d.line((x, 24, x, 74), fill=P["gauge_frame"])
        for y in (25, 73):
            d.point((x, y), fill=P["btn_hi"])
    inset(d, (27, 77, 49, 80), P["rack"])
    d.line((30, 78, 46, 78), fill=P["gauge_frame"])
    for i in range(9):
        slot(d, 12 + 18 * (i % 3), 24 + 18 * (i // 3))
    inset(d, (74, 20, EX_W - 7, 60), (30, 37, 36))
    for y in (33, 44):
        d.line((77, y, EX_W - 10, y), fill=P["screen_line"])
    inventory(d, EX_INV_TOP)
    return img


# ---- Feuille de sprites (gui_sprites.png) -----------------------------------------------------
SPR_ARROW = (0, 0)
SPR_LED = (24, 0)            # 4 × 6×6 : arrêt, actif, attente, bloqué
SPR_TOGGLE_ON, SPR_TOGGLE_OFF = (48, 0), (48, 8)
SPR_FILL_ENERGY, SPR_FILL_HEAT, SPR_FILL_FLUID, SPR_FILL_RODS = (0, 16), (8, 16), (16, 16), (24, 16)
SPR_TICKS, SPR_NA = (32, 16), (40, 16)
SPR_BTN_Y = (100, 114, 128)  # normal, survol, désactivé : 200×14
SPR_DANGER_Y = (142, 156, 170)


def sprites():
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    img.alpha_composite(arrow_shape(P["arrow_full"]), SPR_ARROW)
    for i, st in enumerate(("off", "ok", "wait", "err")):
        x = SPR_LED[0] + 6 * i
        d.rectangle([x, 0, x + 5, 5], fill=P["out"])
        d.rectangle([x + 1, 1, x + 4, 4], fill=P[st])
        d.point((x + 1, 1), fill=(255, 255, 255))
    for (x, y), on in ((SPR_TOGGLE_ON, True), (SPR_TOGGLE_OFF, False)):
        d.rectangle([x, y, x + 15, y + 7], fill=P["out"])
        d.rectangle([x + 1, y + 1, x + 14, y + 6], fill=(48, 94, 76) if on else (87, 52, 48))
        knob = x + (8 if on else 2)
        d.rectangle([knob, y + 2, knob + 5, y + 5], fill=P["ok"] if on else P["err"])
        bevel(d, knob, y + 1, knob + 4, y + 6, P["btn"], P["hi"], P["lo"])
        d.line((knob + 2, y + 2, knob + 2, y + 4), fill=P["lo"])
    for i in range(FILL_H):
        y = SPR_FILL_ENERGY[1] + FILL_H - 1 - i
        t = round(11 * i / (FILL_H - 1)) / 11
        g = int(172 + 83 * t)
        fills = [(255, int(124 + 92 * t), int(28 + 66 * t)),
                 (int(216 + 39 * t), int(88 + 126 * t), int(40 + 54 * t)),
                 (g, g, g), (int(119 + 83*t), int(133 + 82*t), int(145 + 80*t))]
        for u, col in zip((0, 8, 16, 24), fills):
            d.line([u, y, u + 7, y], fill=col)
            d.point((u + 1, y), fill=tuple(min(255, v + 35) for v in col))
    for k in range(1, 4):
        y = SPR_TICKS[1] + FILL_H - 1 - 20 * k
        d.line([38, y, 39, y], fill=P["tick_major"] if k == 2 else P["tick"])
    for x in range(8):                                         # hachures « non disponible »
        for y in range(FILL_H):
            if (x + y) % 4 < 2:
                d.point((SPR_NA[0] + x, SPR_NA[1] + y), fill=(60, 64, 72, 200))
    faces = (P["btn"], P["btn_hover"], P["btn_dis"], (189, 24, 29), (222, 42, 42), (111, 55, 55))
    edges = (P["btn_hi"], (255, 230, 202), (159, 161, 160), (250, 94, 88), (255, 137, 121), (145, 92, 88))
    for y0, fill, hi in zip(SPR_BTN_Y + SPR_DANGER_Y, faces, edges):
        bevel(d, 1, y0 + 1, 198, y0 + 12, fill, hi, P["lo"])
        d.rectangle([0, y0, 199, y0 + 13], outline=P["out"])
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
             map(str, R_GAUGE_X)) + "};",
         f"    public static final int PUREX_W = {PW}, PUREX_H = {PH}, P_INV_TOP = {P_INV_TOP}, P_CONTROL_Y = {P_CONTROL_Y}, P_LED_X = {P_LED_X};",
         f"    public static final int P_GAUGE_Y = {P_GAUGE_Y}, P_GAUGE_H = {P_GAUGE_H}, P_ICON_Y = {P_ICON_Y};",
         f"    public static final int R_GAUGE_Y = {R_GAUGE_Y}, R_GAUGE_H = {R_GAUGE_H}, R_ICON_Y = {R_ICON_Y};",
         f"    public static final int R_FUEL_X = {R_FUEL_X}, R_FUEL_Y = {R_FUEL_Y};",
         "    public static final int[] R_METRIC_X = {" + ", ".join(map(str, R_METRIC_X)) + "};",
         f"    public static final int R_METRIC_W = {R_METRIC_W};",
         f"    public static final int R_RACK_X0 = {R_RACK[0]}, R_RACK_X1 = {R_RACK[2]};",
         "    public static final int[] P_BAR = {" + ", ".join(map(str, P_BAR)) + "};",
         "    public static final int[] SPR_DANGER_V = {" + ", ".join(map(str, SPR_DANGER_Y)) + "};",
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
        gx = ", ".join(map(str, P_GAUGE_X if mid == "purex" else [rack_x0(i, n) for i in range(n)]))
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
