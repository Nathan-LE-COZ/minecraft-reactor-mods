#!/usr/bin/env python3
"""Fond du manuel en livre ouvert (2 pages) : textures/gui/engineer_manual_book.png (512×256, livre 400×226).

Dessin original (pas de texture Mojang) : couverture cuir bleu nuit comme l'icône du manuel, coins laiton,
deux pages crème ombrées vers la reliure, tranche des feuilles visible. Positions reprises par GuiManual
(W, H, PAGE_L, PAGE_R, CX_L, CX_R).
    python3 tools/manual_book_texture.py
"""
import os
import random
from PIL import Image, ImageDraw

OUT = os.path.join(os.path.dirname(__file__), "..", "src/main/resources/assets/newreactors/textures/gui/engineer_manual_book.png")
W, H = 400, 226
SPINE = W // 2
PAGE_TOP, PAGE_BOTTOM = 6, 214
PAGE_L = (8, SPINE - 2)        # x0, x1 page gauche
PAGE_R = (SPINE + 2, W - 9)    # x0, x1 page droite

LINE = (18, 22, 30)
COVER = (31, 58, 96)
COVER_HI = (58, 92, 140)
COVER_LO = (19, 36, 62)
BRASS = (201, 162, 74)
BRASS_HI = (240, 214, 140)
BRASS_LO = (128, 96, 38)
PAPER = (243, 233, 207)
PAPER_EDGE = (226, 213, 182)
PAPER_SHADOW = (205, 189, 152)
LEAF = (232, 220, 190)
LEAF_LINE = (196, 180, 142)


def lerp(a, b, t):
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3))


def main():
    img = Image.new("RGBA", (512, 256), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(1210)
    # couverture : grain de cuir discret, biseau clair en haut / sombre en bas
    d.rounded_rectangle((0, 0, W - 1, H - 1), radius=4, fill=LINE)
    d.rounded_rectangle((1, 1, W - 2, H - 2), radius=3, fill=COVER)
    for _ in range(1400):
        x, y = rnd.randrange(3, W - 3), rnd.randrange(3, H - 3)
        d.point((x, y), fill=lerp(COVER, COVER_LO if rnd.random() < 0.6 else COVER_HI, 0.45))
    d.line((4, 1, W - 5, 1), fill=COVER_HI)
    d.line((4, H - 2, W - 5, H - 2), fill=COVER_LO)
    # couture le long du bord
    for x in range(8, W - 8, 4):
        d.point((x, 3), fill=lerp(COVER, BRASS, 0.55))
        d.point((x, H - 4), fill=lerp(COVER, BRASS, 0.55))
    # tranche des feuilles (épaisseur sous et sur les côtés des pages)
    for i in range(4):
        y = PAGE_BOTTOM + 1 + i
        d.line((PAGE_L[0] + 1 + i, y, SPINE - 3, y), fill=LEAF if i % 2 == 0 else LEAF_LINE)
        d.line((SPINE + 3, y, PAGE_R[1] - 1 - i, y), fill=LEAF if i % 2 == 0 else LEAF_LINE)
    for i in range(3):
        d.line((PAGE_L[0] - 1 - i, PAGE_TOP + 2 + i, PAGE_L[0] - 1 - i, PAGE_BOTTOM + 2 - i), fill=LEAF if i % 2 == 0 else LEAF_LINE)
        d.line((PAGE_R[1] + 1 + i, PAGE_TOP + 2 + i, PAGE_R[1] + 1 + i, PAGE_BOTTOM + 2 - i), fill=LEAF if i % 2 == 0 else LEAF_LINE)
    # pages
    for x0, x1, inner_right in ((PAGE_L[0], PAGE_L[1], True), (PAGE_R[0], PAGE_R[1], False)):
        d.rectangle((x0, PAGE_TOP, x1, PAGE_BOTTOM), fill=PAPER)
        width = x1 - x0
        for k in range(14):  # ombre vers la reliure
            t = (14 - k) / 14.0
            x = x1 - k if inner_right else x0 + k
            d.line((x, PAGE_TOP, x, PAGE_BOTTOM), fill=lerp(PAPER, PAPER_SHADOW, t * t))
        ox = x0 if inner_right else x1
        d.line((ox, PAGE_TOP, ox, PAGE_BOTTOM), fill=PAPER_EDGE)
        d.line((x0, PAGE_TOP, x1, PAGE_TOP), fill=PAPER_EDGE)
        d.line((x0, PAGE_BOTTOM, x1, PAGE_BOTTOM), fill=PAPER_EDGE)
        for _ in range(width * 2):  # fibres du papier
            x, y = rnd.randrange(x0 + 2, x1 - 1), rnd.randrange(PAGE_TOP + 2, PAGE_BOTTOM - 1)
            c = img.getpixel((x, y))[:3]
            d.point((x, y), fill=lerp(c, PAPER_EDGE, 0.35))
    # reliure
    d.rectangle((SPINE - 1, PAGE_TOP - 2, SPINE, PAGE_BOTTOM + 5), fill=COVER_LO)
    d.line((SPINE - 2, PAGE_TOP, SPINE - 2, PAGE_BOTTOM), fill=PAPER_SHADOW)
    d.line((SPINE + 1, PAGE_TOP, SPINE + 1, PAGE_BOTTOM), fill=PAPER_SHADOW)
    # coins laiton
    for cx, cy, sx, sy in ((0, 0, 1, 1), (W - 1, 0, -1, 1), (0, H - 1, 1, -1), (W - 1, H - 1, -1, -1)):
        pts = [(cx, cy), (cx + sx * 11, cy), (cx, cy + sy * 11)]
        d.polygon(pts, fill=BRASS, outline=BRASS_LO)
        d.line((cx + sx * 2, cy + sy * 1, cx + sx * 8, cy + sy * 1), fill=BRASS_HI)
        d.point((cx + sx * 3, cy + sy * 3), fill=BRASS_LO)
    img.save(OUT)
    print("ok", OUT)


if __name__ == "__main__":
    main()
