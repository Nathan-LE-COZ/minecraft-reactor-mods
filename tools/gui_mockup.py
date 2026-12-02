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
FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf"
SPR = G.sprites()
STATE_TXT = {0: ("Arrêt", G.P["off"]), 1: ("Actif", G.P["ok"]), 2: ("Attente", G.P["wait"]), 3: ("Bloqué", G.P["err"])}
TITLES = {"crusher": "Concasseur", "leacher": "Unité de lixiviation", "converter": "Unité de conversion UF6",
          "centrifuge": "Centrifugeuse", "sinter": "Four de frittage", "pool": "Piscine de refroidissement",
          "purex": "Usine PUREX", "distiller": "Distillateur", "mixer": "Mélangeur chimique"}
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
}


def sprite(u, v, w, h):
    return SPR.crop((u, v, u + w, v + h))


def tinted(img, rgb):
    r, g, b, a = img.split()
    r = r.point(lambda x: x * rgb[0] // 255)
    g = g.point(lambda x: x * rgb[1] // 255)
    b = b.point(lambda x: x * rgb[2] // 255)
    return Image.merge("RGBA", (r, g, b, a))


def gauge(img, frame_x, fill_u, frac, tint=None):
    h = int(round(G.FILL_H * max(0.0, min(1.0, frac))))
    x, y = frame_x + 2, G.FILL_Y0
    if h > 0:
        part = sprite(fill_u, 16 + G.FILL_H - h, 8, h)
        if tint:
            part = tinted(part, tint)
        img.alpha_composite(part, (x, y + G.FILL_H - h))
        if h > 1:
            ImageDraw.Draw(img).line([x, y + G.FILL_H - h, x + 7, y + G.FILL_H - h], fill=(255, 255, 255))
    img.alpha_composite(sprite(32, 16, 8, G.FILL_H), (x, y))


def gauge_na(img, frame_x):
    img.alpha_composite(sprite(40, 16, 8, G.FILL_H), (frame_x + 2, G.FILL_Y0))


def led(img, x, y, state):
    img.alpha_composite(sprite(24 + 6 * state, 0, 6, 6), (x, y))


def button(img, x, y, w, chip, state=0):
    v = G.SPR_BTN_Y[state]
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
    t(5 + 5 + 44 / 2, G.CONTROL_Y + 2.5, "E : Bas", (255, 255, 255), True, "ma")       # centré après la puce
    t(56 + 5 + 44 / 2, G.CONTROL_Y + 2.5, "S : Tous", (255, 255, 160), True, "ma")
    return big


def reactor():
    img = G.reactor_background().crop((0, 0, G.RW, G.RH))
    xs = [G.rack_x0(i, 5, G.R_RACK_INNER) for i in range(5)]
    gauge(img, xs[0], 8, 0.42)
    gauge(img, xs[1], 24, 0.3)
    gauge(img, xs[2], 16, 0.8, G.FLUID["water"])
    gauge(img, xs[3], 16, 0.35, G.FLUID["steam"])
    gauge(img, xs[4], 16, 0.12, G.FLUID["boron"])
    led(img, 241, 7, 1)
    a, b = G.R_ROW_A, G.R_ROW_B
    button(img, 5, a, 60, (255, 64, 64)); button(img, 67, a, 60, None)
    button(img, 129, a, 60, None); button(img, 191, a, 60, None, 1)
    button(img, 5, b, 81, (60, 120, 230)); button(img, 88, b, 81, (230, 240, 250)); button(img, 171, b, 80, (176, 184, 196))
    toggles = [("Réacteur", True), ("Pompe I", True), ("Pompe II", False), ("Pressur.", True)]
    for (lab, on), y in zip(toggles, G.R_TOGGLE_ROWS_Y):
        img.alpha_composite(sprite(48, 0 if on else 8, 16, 8), (G.R_TOGGLES[0] + 4, y + 2))
    big = img.resize((G.RW * SCALE, G.RH * SCALE), Image.NEAREST)
    t = Text(big)
    t(18, 6, "Réacteur MK3", (255, 255, 255))
    cells = [[("Sortie", "4.20M RF", None), ("k_eff", "1.008", (255, 170, 0)), ("P th", "1890 MW", None),
              ("Temp.", "1196 °C", (85, 255, 85)), ("Press.", "130 bar", None)],
             [("Pureté", "99.99 %", None), ("U-235", "4.50 %", None), ("GWj/t", "12.4", None),
              ("mSv/h", "38.2", (255, 255, 85)), ("Bore", "480 mB", (85, 255, 255))]]
    for c, col in enumerate(cells):
        for r, (lab, val, color) in enumerate(col):
            y = G.R_SCREEN_ROWS_Y[r] - 1
            t(G.R_SCREEN_COL_X[c], y, lab, (160, 166, 176), True)
            t(G.R_SCREEN_VAL_X[c], y, val, color or (255, 255, 255), True, "ra")
    for x, w, s in [(5, 60, "SCRAM"), (67, 60, "Réarmer"), (129, 60, "-10%"), (191, 60, "+10%")]:
        t(x + 5 + (w - 5) / 2, a + 2.5, s, (255, 255, 255), True, "ma")
    for x, w, s in [(5, 81, "Eau : Tous"), (88, 81, "Bore : Haut"), (171, 80, "Vapeur : N")]:
        t(x + 5 + (w - 5) / 2, b + 2.5, s, (255, 255, 255), True, "ma")
    for (lab, on), y in zip(toggles, G.R_TOGGLE_ROWS_Y):
        t(G.R_TOGGLES[0] + 24, y + 1.5, lab, (85, 255, 85) if on else (255, 85, 85), True)
    return big


def contact_sheet(images, cols=3):
    w, h = images[0].size
    rows = (len(images) + cols - 1) // cols
    sheet = Image.new("RGBA", (cols * (w + 16) + 16, rows * (h + 16) + 16), (20, 22, 26, 255))
    for i, im in enumerate(images):
        sheet.alpha_composite(im, (16 + (i % cols) * (w + 16), 16 + (i // cols) * (h + 16)))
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
    print(f"{len(imgs)} machines + réacteur -> {os.path.relpath(OUT_DIR, ROOT)}")
