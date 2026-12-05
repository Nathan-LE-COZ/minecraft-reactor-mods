#!/usr/bin/env python3
"""Maquettes ×4 des GUI (charte docs/GUI_STYLE.md), à partir des mêmes fonds et sprites que le jeu
(tools/gui_layouts.py) avec des valeurs d'exemple. Sortie : docs/gui/mockups/.
Textes en police système (indicatifs) : en jeu, police Minecraft.
"""
import os
import sys

from PIL import Image, ImageDraw, ImageFont

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gui_layouts as G  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT_DIR = os.path.join(ROOT, "docs", "gui", "mockups")
SCALE = 4
FONT = os.environ.get("GUI_MOCKUP_FONT") or (
    os.path.join(os.environ.get("WINDIR", "C:/Windows"), "Fonts", "consola.ttf")
    if os.name == "nt" else "/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf"
)
SPR = G.sprites()
STATE_TXT = {0: ("Arrêt", G.P["off"]), 1: ("Actif", G.P["ok"]), 2: ("Attente", G.P["wait"]), 3: ("Bloqué", G.P["err"])}
TITLES = {"crusher": "Concasseur", "leacher": "Unité de lixiviation", "converter": "Unité de conversion UF6",
          "centrifuge": "Centrifugeuse", "sinter": "Four de frittage", "pool": "Piscine de refroidissement",
          "purex": "Usine PUREX", "distiller": "Distillateur", "mixer": "Mélangeur chimique",
          "foundry": "Fonderie à induction"}
# valeurs d'exemple : état, progression, remplissage des jauges, ligne 2 de l'écran, temps restant
SAMPLES = {
    "purex": (1, 0.46, [0.72, 0.6], ("TBP/cycle", "1000 mB"), "16 s"),
    "crusher": (1, 0.3, [0.72], ("Énergie", "72 %"), "4 s"),
    "leacher": (2, 0.0, [1.0, 0.05], ("Acide/cycle", "100 mB"), "-"),
    "converter": (1, 0.8, [0.6, 0.5, 0.35], ("HF/cycle", "400 mB"), "2 s"),
    "centrifuge": (1, 0.55, [0.72, 0.7, 0.3, 0.45], ("U-235 max", "5.0 %"), "9 s"),
    "sinter": (3, 0.0, [0.9, 0.2], ("Énergie", "90 %"), "-"),
    "pool": (1, 0.12, [0.4], ("Burnup GWj/t", "42.0"), "4 min 24"),
    "distiller": (0, 0.0, [0.0, 0.0, 0.0, 0.0], ("Énergie", "0 %"), "-"),
    "mixer": (1, 0.62, [0.72, 0.5, 0.25, 0.4], ("Énergie", "72 %"), "3 s"),
    "foundry": (1, 0.40, [0.8, 0.55], ("Énergie", "80 %"), "12 s"),
}


def sprite(u, v, w, h):
    return SPR.crop((u, v, u + w, v + h))


def tinted(img, rgb):
    r, g, b, a = img.split()
    r = r.point(lambda x: x * rgb[0] // 255)
    g = g.point(lambda x: x * rgb[1] // 255)
    b = b.point(lambda x: x * rgb[2] // 255)
    return Image.merge("RGBA", (r, g, b, a))


def gauge(img, frame_x, fill_u, frac, tint=None, y=G.FILL_Y0, height=G.FILL_H):
    h = round(height * max(0.0, min(1.0, frac)))
    x = frame_x + 2
    d = ImageDraw.Draw(img)
    if h:
        src_h = max(1, round(h * G.FILL_H / height))
        part = sprite(fill_u, G.SPR_FILL_ENERGY[1] + G.FILL_H - src_h, 8, src_h)
        if tint:
            part = tinted(part, tint)
        img.alpha_composite(part.resize((8, h), Image.Resampling.NEAREST), (x, y + height - h))
        if h > 1:
            d.line([x, y + height - h, x + 7, y + height - h], fill=(238, 242, 240))
    for step in (1, 2, 3):
        tick_y = y + height - 1 - height * step // 4
        d.line([x + 6, tick_y, x + 8, tick_y], fill=G.P["tick_major" if step == 2 else "tick"])


def gauge_na(img, frame_x):
    img.alpha_composite(sprite(40, 16, 8, G.FILL_H), (frame_x + 2, G.FILL_Y0))


def led(img, x, y, state):
    img.alpha_composite(sprite(24 + 6 * state, 0, 6, 6), (x, y))


def button(img, x, y, w, chip, state=0, danger=False):
    v = (G.SPR_DANGER_Y if danger else G.SPR_BTN_Y)[state]
    half = w // 2
    img.alpha_composite(sprite(0, v, half, 14), (x, y))
    img.alpha_composite(sprite(200 - (w - half), v, w - half, 14), (x + half, y))
    if chip:
        ImageDraw.Draw(img).rectangle([x + 3, y + 3, x + 5, y + 10], fill=chip)


class Text:
    def __init__(self, big):
        self.d = ImageDraw.Draw(big)
        self.f = ImageFont.truetype(FONT, 26)
        self.s = ImageFont.truetype(FONT, 22)

    def __call__(self, x, y, s, color, small=False, anchor="la"):
        self.d.text((x * SCALE, y * SCALE), s, fill=color, font=self.s if small else self.f, anchor=anchor)


def machine(mid):
    if mid == "purex":
        return purex()
    L = G.LAYOUTS[mid]
    st, prog, fills, line2, cycle = SAMPLES[mid]
    img = G.machine_background(L).crop((0, 0, G.MW, G.MH))
    ax, ay = L["arrow"]
    w = int(24 * prog)
    if w:
        img.alpha_composite(sprite(0, 0, w, 16), (ax, ay))
    n = len(L["gauges"])
    for i, (src, _, col) in enumerate(L["gauges"]):
        if src == "energy":
            gauge(img, G.rack_x0(i, n), 0, fills[i])
        else:
            gauge(img, G.rack_x0(i, n), 16, fills[i], col)
    led(img, 160, 7, st)
    button(img, 5, G.CONTROL_Y, 49, G.P["in"])
    button(img, 56, G.CONTROL_Y, 49, G.P["out_c"], 1)
    big = img.resize((G.MW * SCALE, G.MH * SCALE), Image.NEAREST)
    t = Text(big)
    t(18, 6, TITLES[mid], (255, 255, 255))
    t(ax + 12, 60, f"{int(prog * 100)} %", (255, 255, 255), anchor="ma")
    rows = [("État",) + STATE_TXT[st], (line2[0], line2[1], (255, 255, 255)), ("Cycle", cycle, (255, 255, 255))]
    for i, (lab, val, col) in enumerate(rows):
        y = G.SCREEN_LINES_Y[i] - 1
        t(9, y, lab, (160, 166, 176), True)
        t(100, y, val, col, True, "ra")
    t(5 + 5 + 44 / 2, G.CONTROL_Y + 2.5, "E : Bas", (32, 40, 36), True, "ma")       # centré après la puce
    t(56 + 5 + 44 / 2, G.CONTROL_Y + 2.5, "S : Tous", (32, 40, 36), True, "ma")
    return big


def purex():
    img = G.purex_background().crop((0, 0, G.PW, G.PH))
    x, y, w, h = G.P_BAR
    ImageDraw.Draw(img).rectangle([x + 1, y + 1, x + round((w - 2) * 0.46), y + h - 2], fill=G.P["arrow_full"])
    gauge(img, G.P_GAUGE_X[0], 0, .72, y=G.P_GAUGE_Y, height=G.P_GAUGE_H)
    gauge(img, G.P_GAUGE_X[1], 16, .60, G.FLUID["tbp"], G.P_GAUGE_Y, G.P_GAUGE_H)
    led(img, G.P_LED_X, 7, 1)
    for x in (5, 107):
        button(img, x, G.P_CONTROL_Y, 99, None)
    big = img.resize((G.PW * SCALE, G.PH * SCALE), Image.Resampling.NEAREST)
    t = Text(big)
    value, label = (244, 244, 233), (190, 201, 195)
    t(18, 6, TITLES["purex"], value)
    t(G.P_LED_X - 4, 6, "Actif", G.P["ok"], True, "ra")
    t(12, 25, "Entrée", G.P["in"], True)
    t(99, 23, "Sorties", G.P["out_c"], True)
    t(66, 46, "46 %", value, False, "ma")
    t(66, 78, "Progression", label, True, "ma")
    for x, pct in zip(G.P_GAUGE_X, (72, 60)):
        t(x + 6, 79, f"{pct}%", value, True, "ma")
    for x, name, val, color in [(5, "TBP/cycle", "1000 mB", value), (107, "Cycle", "16 s", G.P["ok"])]:
        t(x + 8, 100, name, label, True)
        t(x + 8, 111, val, color)
    for x, name in [(5, "Entrée : Bas"), (107, "Sortie : Tous")]:
        t(x + 49.5, G.P_CONTROL_Y + 2.5, name, (32, 40, 36), True, "ma")
    t(7, 144, "Inventaire", (56, 56, 56), True)
    return big


def reactor():
    img = G.reactor_background().crop((0, 0, G.RW, G.RH))
    fills = [(8, .42, None), (24, .30, None), (16, .80, G.FLUID["water"]),
             (16, .35, G.FLUID["steam"]), (16, .12, G.FLUID["boron"]), (16, .62, G.FLUID["nebrium"])]
    for x, (u, amount, tint) in zip(G.R_GAUGE_X, fills):
        gauge(img, x, u, amount, tint, G.R_GAUGE_Y, G.R_GAUGE_H)
    led(img, 241, 7, 1)
    controls = [
        (5, G.R_ROW_A, 60, "SCRAM", None, True), (67, G.R_ROW_A, 60, "Réarmer", None, False),
        (129, G.R_ROW_A, 60, "-10%", None, False), (191, G.R_ROW_A, 60, "+10%", None, False),
        (5, G.R_ROW_B, 81, "Eau : Tous", G.FLUID["water"], False),
        (88, G.R_ROW_B, 81, "Bore : Haut", G.FLUID["boron"], False),
        (171, G.R_ROW_B, 80, "Vap : N", (176, 184, 196), False),
    ]
    for x, y, w, _, chip, danger in controls:
        button(img, x, y, w, chip, danger=danger)
    toggles = [("Réacteur", True), ("Pompe I", True), ("Pompe II", False), ("Pressur.", True)]
    for (_, on), y in zip(toggles, G.R_TOGGLE_ROWS_Y):
        img.alpha_composite(sprite(48, 0 if on else 8, 16, 8), (G.R_TOGGLES[0] + 58, y + 2))
    big = img.resize((G.RW * SCALE, G.RH * SCALE), Image.Resampling.NEAREST)
    t = Text(big)
    value, label = (244, 244, 233), (190, 201, 195)
    t(18, 6, "Réacteur MK3", value)
    t(237, 6, "Actif", G.P["ok"], True, "ra")
    t(10, 48, "Combustible", label, True)
    t(7, G.R_INV_TOP - 11, "Inventaire", (56, 56, 56), True)
    t(178, 160, "Équipements", label, True)
    metrics = [("Sortie", "4.20M RF", G.P["ok"]), ("Temp.", "1196 °C", (255, 192, 98)), ("Press.", "130 bar", value),
               ("Boost", "x2.50", (255, 90, 74))]
    for x, (name, val, color) in zip(G.R_METRIC_X, metrics):
        t(x + 8, 23, name, label, True)
        t(x + 8, 34, val, color)
    cells = [[("k_eff", "1.008", (255, 170, 0)), ("P th", "1890 MW", value), ("Pureté", "100.00%", value)],
             [("U-235", "4.50 %", value), ("GWj/t", "12.4", value), ("mSv/h", "38.2", (255, 255, 85))]]
    for col, entries in enumerate(cells):
        for row, (name, val, color) in enumerate(entries):
            y = G.R_SCREEN_ROWS_Y[row]
            t(G.R_SCREEN_COL_X[col], y, name, label, True)
            t(G.R_SCREEN_VAL_X[col], y, val, color, True, "ra")
    t(G.R_RACK[0] + 4, 104, "Bore", label, True)
    t(G.R_RACK[2] - 4, 104, "480 mB", G.FLUID["boron"], True, "ra")
    for x, y, w, name, chip, danger in controls:
        t(x + w / 2 + (2.5 if chip else 0), y + 2.5, name,
          (255, 244, 232) if danger else (32, 40, 36), True, "ma")
    for (name, _), y in zip(toggles, G.R_TOGGLE_ROWS_Y):
        t(178, y + 2, name, value, True)
    return big


INFO_SAMPLES = {
    "info_turbine": ("Turbine MK2", [(16, .69, G.FLUID["steam"]), (0, .56, None)],
        [("Palier", "MK2"), ("Vapeur en stock", "6.9k / 100k mB"), ("Débit", "5.6k / 10k mB/t"),
         ("Sortie", "11.2k RF/t"), ("Vers condenseur", "5.6k mB/t"), ("Réacteur", "Relié")], "Active"),
    "info_condenser": ("Condenseur", [(16, .48, G.FLUID["water"]), (16, .21, (106, 170, 239))],
        [("Tours", "1"), ("Sources d’eau", "2"), ("Capacité", "104 000 mB/t"),
         ("Vapeur reçue", "5 600 mB/t"), ("Vapeur condensée", "5 600 mB/t"), ("Condensat", "3 360 mB")], "Actif"),
    "info_power": ("Alternateur cuivre", [(0, .9, None)],
        [("Rôle", "Alternateur"), ("Bobine", "Cuivre"), ("Entrée", "11.2k RF/t"),
         ("Sortie", "10.1k RF/t"), ("Pertes", "1.1k RF/t")], "Actif"),
    "info_pressurizer": ("Pressuriseur", [(0, .62, None), (0, .5, None)],
        [("État", "Marche"), ("Pression", "155 bar"), ("Consigne", "155 bar"),
         ("Conso.", "200 RF/t"), ("Réacteur", "Relié")], "Pression régulée"),
    "info_separator": ("Séparateur de vapeur", [(16, .4, G.FLUID["steam"]), (16, .3, G.FLUID["water"])],
        [("Vapeur reçue", "5 600 mB/t"), ("Vapeur sèche", "5 300 mB/t"), ("Condensat", "300 mB/t"),
         ("Stock", "4 000 / 10 000 mB")], "Actif"),
    "info_nebrium": ("Port Nébrium", [(16, .55, G.FLUID["nebrium"]), (16, .2, (120, 70, 64)), (0, .8, None)],
        [("Enrichi", "2 200 / 4 000 mB"), ("Appauvri", "800 / 4 000 mB"), ("Conso.", "1 mB/s"),
         ("Boost", "x2.10")], "Boost actif : x2.10"),
    "battery": ("Batterie", [(0, .72, None)],
        [("Charge", "720 000 RF"), ("Entrée", "0 RF/t"), ("Sortie", "1 000 RF/t")], "Autonomie : 36 s"),
}


def info(name):
    title, gauges, rows, status = INFO_SAMPLES[name]
    w, h, _, screen_x, screen_height = G.INFO_BACKGROUNDS[name]
    img = G.info_background(name).crop((0, 0, w, h))
    for i, (fill, amount, tint) in enumerate(gauges):
        gauge(img, 10 + 16 * i, fill, amount, tint, 22, screen_height - 4)
    led(img, w - 14, 7, 1)
    big = img.resize((w * SCALE, h * SCALE), Image.Resampling.NEAREST)
    t = Text(big)
    t(8, 7, title, (64, 64, 64))
    for i, (label, value) in enumerate(rows):
        y = 25 + i * 11
        t(screen_x + 5, y, label, (190, 201, 195), True)
        t(w - (10 if name == "battery" else 12), y, value, (244, 244, 233), True, "ra")
    t(screen_x + 5, 62 if name == "battery" else 96, status, G.P["ok"], True)
    return big


def contact_sheet(images, cols=3):
    w = max(im.width for im in images)
    h = max(im.height for im in images)
    rows = (len(images) + cols - 1) // cols
    sheet = Image.new("RGBA", (cols * (w + 16) + 16, rows * (h + 16) + 16), (20, 22, 26, 255))
    for i, im in enumerate(images):
        left = 16 + (i % cols) * (w + 16) + (w - im.width) // 2
        sheet.alpha_composite(im, (left, 16 + (i // cols) * (h + 16)))
    return sheet.resize((sheet.width // 2, sheet.height // 2), Image.NEAREST)


if __name__ == "__main__":
    os.makedirs(OUT_DIR, exist_ok=True)
    imgs = []
    for mid in G.LAYOUTS:
        im = machine(mid)
        im.save(os.path.join(OUT_DIR, f"{mid}.png"))
        imgs.append(im)
    contact_sheet(imgs).save(os.path.join(OUT_DIR, "_toutes_machines.png"))
    reactor().save(os.path.join(OUT_DIR, "reactor.png"))
    for name in G.INFO_BACKGROUNDS:
        info(name).save(os.path.join(OUT_DIR, name + ".png"))
    print(f"{len(imgs)} machines + réacteur + {len(G.INFO_BACKGROUNDS)} interfaces de télémétrie -> {os.path.relpath(OUT_DIR, ROOT)}")
