#!/usr/bin/env python3
"""Maquettes des GUI machines (langage visuel commun, cf. docs/GUI_STYLE.md).

Une seule table LAYOUTS décrit chaque machine (slots, jauges, télémétrie) sur la grille commune
176×222. Le script rend une maquette ×4 par machine dans docs/gui/mockups/, avec des valeurs d'exemple.
Les textes sont rendus en police système (indicatifs) : en jeu, c'est la police Minecraft.

Étape suivante prévue : gen_content.py lit la même table pour produire textures/gui/machine_<id>.png
et un GuiLayouts.java (positions des slots et jauges pour ContainerMachine / GuiMachine).
"""
import os
from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT_DIR = os.path.join(ROOT, "docs", "gui", "mockups")
SCALE = 4

# ---- Palette (jetons) -------------------------------------------------------------------
P = {
    "out": (8, 9, 11), "steel": (58, 63, 71), "hi": (108, 115, 126), "lo": (28, 31, 36),
    "inset": (34, 38, 44), "inset_hi": (74, 80, 90), "inset_lo": (16, 18, 21),
    "slot": (44, 48, 55), "screen": (14, 24, 18), "screen_line": (24, 38, 30),
    "gauge_frame": (200, 205, 212), "gauge_bg": (11, 12, 14), "tick": (122, 26, 26), "tick_major": (192, 48, 48),
    "in": (51, 153, 255), "out_c": (230, 150, 46), "waste": (192, 80, 224), "cat": (80, 200, 120),
    "hazard": (230, 180, 30), "arrow_empty": (24, 27, 32), "arrow_full": (90, 220, 120),
    "btn": (42, 46, 53), "btn_hi": (74, 80, 90),
    "txt": (255, 255, 255), "label": (160, 166, 176),
    "ok": (85, 255, 85), "wait": (255, 170, 0), "err": (255, 85, 85), "off": (128, 128, 128), "info": (85, 255, 255),
}
FLUID = {"tbp": (200, 180, 120), "h2so4": (230, 210, 60), "hf": (160, 230, 230), "uf6n": (200, 230, 120),
         "uf6e": (180, 220, 90), "uf6d": (160, 200, 110), "water": (60, 120, 230)}

# ---- Grille commune (coordonnées relatives au GUI, px) ----------------------------------
W, H = 176, 222
HEADER = (5, 4, 170, 16)
ZONE_PROCESS = (5, 19, 103, 79)
ZONE_SCREEN = (5, 82, 103, 117)
ZONE_RACK = (106, 19, 170, 117)
CONTROL_Y = 120
INV_TOP = 140                      # 3 rangées : 140/158/176, barre rapide : 198
RACK_PITCH = 16                    # colonne : cadre 12 px (x0..x0+11), remplissage x0+2..x0+9 (8 px)
GAUGE_Y0, GAUGE_Y1 = 32, 115       # cadre ; remplissage y 34..113 (80 px, quarts à 20 px)
ICON_Y = 21                        # icône 9×9 en tête de colonne

# ---- Icônes 9×9 ------------------------------------------------------------------------
ICONS = {
    "energy": [".....##..", "....##...", "...##....", "..######.", "....##...", "...##....",
               "..##.....", ".##......", "........."],
    "fluid":  ["....#....", "....#....", "...###...", "...###...", "..#####..", "..#####..",
               "..#####..", "...###...", "........."],
    "waste":  [".##...##.", ".###.###.", "..##.##..", "....#....", "...###...", "..#####..",
               "..##.##..", ".##...##.", "........."],
    "tails":  ["....#....", "....#....", "...#.#...", "...#.#...", "..#...#..", "..#...#..",
               "..#...#..", "...###...", "........."],
}

# ---- Layouts par machine ------------------------------------------------------------------
# slots : (x, y, rôle)  rôle = in | out | waste | cat
# gauges : (icône, couleur, remplissage 0..1, libellé infobulle)
# screen : 3 lignes (libellé, valeur, couleur de la valeur)
E = ("energy", None, 0.72, "Énergie")
STD_SCREEN = [("État", "Actif", "ok"), ("Énergie", "72 %", "txt"), ("Cycle", "12 s", "txt")]

LAYOUTS = {
    "purex": dict(title="Usine PUREX", status="ok", progress=0.46,
                  slots=[(22, 41, "in"), (76, 23, "out"), (76, 41, "out"), (76, 59, "waste")],
                  arrow=(45, 42),
                  gauges=[E, ("fluid", FLUID["tbp"], 0.6, "Solvant TBP")],
                  screen=[("État", "Actif", "ok"), ("TBP/cycle", "100 mB", "txt"), ("Cycle", "16 s", "txt")]),
    "crusher": dict(title="Concasseur", status="ok", progress=0.3,
                    slots=[(22, 41, "in"), (72, 41, "out")], arrow=(43, 42), gauges=[E], screen=STD_SCREEN),
    "leacher": dict(title="Unité de lixiviation", status="wait", progress=0.0,
                    slots=[(22, 41, "in"), (72, 41, "out")], arrow=(43, 42),
                    gauges=[E, ("fluid", FLUID["h2so4"], 0.08, "Acide sulfurique")],
                    screen=[("État", "Attente acide", "wait"), ("Énergie", "100 %", "txt"), ("Cycle", "-", "txt")]),
    "converter": dict(title="Unité de conversion UF6", status="ok", progress=0.8,
                      slots=[(22, 41, "in"), (72, 41, "out")], arrow=(43, 42),
                      gauges=[E, ("fluid", FLUID["hf"], 0.5, "Entrée"), ("fluid", FLUID["uf6n"], 0.35, "Sortie")],
                      screen=STD_SCREEN),
    "centrifuge": dict(title="Centrifugeuse", status="ok", progress=0.55,
                       slots=[], arrow=(42, 42),
                       gauges=[E, ("fluid", FLUID["uf6n"], 0.7, "UF6 naturel"),
                               ("fluid", FLUID["uf6e"], 0.3, "UF6 enrichi"), ("tails", FLUID["uf6d"], 0.45, "Queues")],
                       screen=STD_SCREEN),
    "sinter": dict(title="Four de frittage", status="err", progress=0.99,
                   slots=[(22, 41, "in"), (72, 41, "out")], arrow=(43, 42),
                   gauges=[E, ("fluid", FLUID["uf6d"], 0.2, "UF6 appauvri (MOX)")],
                   screen=[("État", "Sortie pleine", "err"), ("Énergie", "90 %", "txt"), ("Cycle", "0 s", "txt")]),
    "pool": dict(title="Piscine de refroidissement", status="ok", progress=0.12,
                 slots=[(22, 41, "in"), (72, 41, "out")], arrow=(43, 42), gauges=[E],
                 screen=[("État", "Actif", "ok"), ("Énergie", "40 %", "txt"), ("Cycle", "4 min 24", "txt")]),
    "distiller": dict(title="Distillateur", status="off", progress=0.0,
                      slots=[(22, 41, "cat")], arrow=(43, 42),
                      gauges=[E, ("fluid", FLUID["h2so4"], 0.0, "Entrée A"), ("fluid", FLUID["water"], 0.0, "Entrée B"),
                              ("fluid", FLUID["hf"], 0.0, "Sortie")],
                      screen=[("État", "Arrêt", "off"), ("Énergie", "0 %", "txt"), ("Cycle", "-", "txt")]),
    "mixer": dict(title="Mélangeur chimique", status="ok", progress=0.62,
                  slots=[(22, 41, "cat")], arrow=(43, 42),
                  gauges=[E, ("fluid", FLUID["water"], 0.5, "Entrée A"), ("fluid", FLUID["tbp"], 0.25, "Entrée B"),
                          ("fluid", FLUID["tbp"], 0.4, "Sortie")],
                  screen=STD_SCREEN),
}
STATUS_TEXT = {"ok": "ACTIF", "wait": "ATTENTE", "err": "BLOQUÉ", "off": "ARRÊT"}


# ---- Primitives pixel (×1) ------------------------------------------------------------------
def bevel(d, x0, y0, x1, y1, fill, hi, lo):
    d.rectangle([x0, y0, x1, y1], fill=fill)
    d.line([x0, y0, x1 - 1, y0], fill=hi); d.line([x0, y0, x0, y1 - 1], fill=hi)
    d.line([x0 + 1, y1, x1, y1], fill=lo); d.line([x1, y0 + 1, x1, y1], fill=lo)


def inset(d, box, fill=None):
    x0, y0, x1, y1 = box
    bevel(d, x0, y0, x1, y1, fill or P["inset"], P["inset_lo"], P["inset_hi"])


def slot(d, x, y, role):
    tint = {"in": P["in"], "out": P["out_c"], "waste": P["waste"], "cat": P["cat"]}.get(role)
    lo = tuple(c // 2 for c in tint) if tint else P["inset_lo"]
    hi = tint or P["inset_hi"]
    bevel(d, x - 1, y - 1, x + 16, y + 16, P["slot"], lo, hi)
    if role == "waste":                               # coin hachuré : déchet radioactif
        for i in range(3):
            d.point((x + 13 + i, y), fill=P["hazard"]); d.point((x + 15, y + i), fill=P["hazard"])


def icon(d, name, x, y, color):
    for j, row in enumerate(ICONS[name]):
        for i, ch in enumerate(row):
            if ch == "#":
                d.point((x + i, y + j), fill=color)


def rack_x0(col, n):
    """Colonnes centrées dans le rack (intérieur x 107..169, 63 px)."""
    return 107 + (63 - (RACK_PITCH * n - 4)) // 2 + RACK_PITCH * col


def gauge(d, col, n, kind, color, fill):
    x0 = rack_x0(col, n)
    icon(d, "fluid" if kind == "fluid" else kind, x0 + 1, ICON_Y,
         (255, 200, 60) if kind == "energy" else color)
    d.rectangle([x0, GAUGE_Y0, x0 + 11, GAUGE_Y1], fill=P["gauge_frame"])           # cadre clair 1 px
    d.rectangle([x0 + 1, GAUGE_Y0 + 1, x0 + 10, GAUGE_Y1 - 1], fill=P["gauge_bg"])
    h = int(round(80 * max(0.0, min(1.0, fill))))
    for i in range(h):                                                              # remplissage segmenté
        y = 113 - i
        if kind == "energy":
            t = i / 79
            c = (255, int(120 + 110 * t), int(20 + 40 * t))
        else:
            c = color
        if (i // 2) % 2 == 1:
            c = tuple(int(v * 0.82) for v in c)
        d.line([x0 + 2, y, x0 + 9, y], fill=c)
    if h > 1:
        d.line([x0 + 2, 113 - h + 1, x0 + 9, 113 - h + 1], fill=(255, 255, 255))       # ménisque
    for k in range(1, 8):                                                           # ticks (10 px), quarts marqués
        y = 113 - 10 * k
        major = k % 2 == 0
        d.line([x0 + 2, y, x0 + (6 if major else 4), y], fill=P["tick_major"] if major else P["tick"])


def arrow(d, x, y, frac):
    def shape(fill, clip):
        tmp = Image.new("RGBA", (24, 16), (0, 0, 0, 0))
        td = ImageDraw.Draw(tmp)
        td.rectangle([0, 5, 15, 10], fill=fill)
        td.polygon([(15, 1), (23, 7), (23, 8), (15, 14)], fill=fill)
        return tmp.crop((0, 0, clip, 16)) if clip < 24 else tmp
    img = d._image
    img.alpha_composite(shape(P["arrow_empty"], 24), (x, y))
    w = int(24 * frac)
    if w > 0:
        img.alpha_composite(shape(P["arrow_full"], w), (x, y))


def flat_button(d, x, y, w, chip):
    bevel(d, x, y, x + w - 1, y + 13, P["btn"], P["btn_hi"], P["inset_lo"])
    d.rectangle([x + 3, y + 3, x + 5, y + 10], fill=chip)


def status_led(d, x, y, state):
    c = P[state]
    d.rectangle([x, y, x + 5, y + 5], fill=P["out"])
    d.rectangle([x + 1, y + 1, x + 4, y + 4], fill=c)
    d.point((x + 1, y + 1), fill=(255, 255, 255))


def render(mid, L):
    img = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d._image = img
    # panneau
    d.rectangle([0, 0, W - 1, H - 1], fill=P["out"])
    bevel(d, 1, 1, W - 2, H - 2, P["steel"], P["hi"], P["lo"])
    inset(d, HEADER, (36, 40, 47))
    for hx in (8,):                                            # bande de danger (gauche ; statut à droite)
        for x in range(hx, hx + 6):
            for y in range(7, 14):
                d.point((x, y), fill=P["hazard"] if ((x + y) // 2) % 2 == 0 else (25, 25, 25))
    status_led(d, 160, 7, L["status"])
    inset(d, ZONE_PROCESS)
    inset(d, ZONE_SCREEN, P["screen"])
    for ly in (93, 104):
        d.line([7, ly, 101, ly], fill=P["screen_line"])
    inset(d, ZONE_RACK, (26, 29, 34))
    for (sx, sy, role) in L["slots"]:
        slot(d, sx, sy, role)
    ax, ay = L["arrow"]
    arrow(d, ax, ay, L["progress"])
    for i, (kind, color, fill, _) in enumerate(L["gauges"]):
        gauge(d, i, len(L["gauges"]), kind, color, fill)
    flat_button(d, 5, CONTROL_Y, 49, P["in"])
    flat_button(d, 56, CONTROL_Y, 49, P["out_c"])
    inset(d, (6, INV_TOP - 3, 169, INV_TOP + 77), (48, 52, 60))
    for r in range(3):
        for c in range(9):
            slot(d, 8 + 18 * c, INV_TOP + 18 * r, None)
    for c in range(9):
        slot(d, 8 + 18 * c, INV_TOP + 58, None)

    # agrandissement ×4 puis textes (police système, indicative)
    big = img.resize((W * SCALE, H * SCALE), Image.NEAREST)
    bd = ImageDraw.Draw(big)
    font = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf", 26)
    small = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf", 22)

    def text(x, y, s, color, f=font, anchor="la"):
        bd.text((x * SCALE, y * SCALE), s, fill=color, font=f, anchor=anchor)

    text(18, 6, L["title"], P["txt"])          # titre à gauche ; l'état en clair est sur l'écran (ligne 1)
    text(ax + 12, 60, f"{int(L['progress'] * 100)} %", P["txt"], anchor="ma")
    for i, (lab, val, col) in enumerate(L["screen"]):
        y = 84 + 11 * i
        text(9, y, lab, P["label"], small)
        text(100, y, val, P[col], small, anchor="ra")
    text(9, CONTROL_Y + 2.5, "  E : Bas", P["txt"], small)
    text(60, CONTROL_Y + 2.5, "  S : Tous", P["txt"], small)
    os.makedirs(OUT_DIR, exist_ok=True)
    big.save(os.path.join(OUT_DIR, f"{mid}.png"))
    return big


def contact_sheet(images, cols=3):
    w, h = images[0].size
    rows = (len(images) + cols - 1) // cols
    sheet = Image.new("RGBA", (cols * (w + 16) + 16, rows * (h + 16) + 16), (20, 22, 26, 255))
    for i, im in enumerate(images):
        sheet.alpha_composite(im, (16 + (i % cols) * (w + 16), 16 + (i // cols) * (h + 16)))
    sheet = sheet.resize((sheet.width // 2, sheet.height // 2), Image.NEAREST)
    sheet.save(os.path.join(OUT_DIR, "_toutes_machines.png"))


if __name__ == "__main__":
    imgs = [render(mid, L) for mid, L in LAYOUTS.items()]
    contact_sheet(imgs)
    print(f"{len(imgs)} maquettes -> {os.path.relpath(OUT_DIR, ROOT)}")
