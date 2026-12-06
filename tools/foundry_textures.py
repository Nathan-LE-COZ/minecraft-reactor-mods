#!/usr/bin/env python3
"""Fonderie à induction MK1/MK2/MK3 : même coque que les autres machines (on part du mélangeur du palier).

- Avant : creuset entouré d'une bobine d'induction en cuivre ; éteint = scorie sombre, allumé = Nébrium en fusion.
- Côté : carter commun des machines (copie du mélangeur). Dessus : grille d'évent sur la plaque du palier.
Usage : python3 tools/foundry_textures.py
"""
import os
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
B = os.path.join(HERE, "..", "src/main/resources/assets/newreactors/textures/blocks")

CU = {"c": (214, 136, 78), "C": (140, 78, 44)}            # bobine cuivre (clair / ombre)
OFF = [(58, 40, 40), (46, 32, 33), (38, 28, 30)]         # scorie refroidie (haut -> bas)
ON = [(255, 196, 110), (255, 112, 64), (226, 48, 36), (170, 26, 28)]

FRONT = [  # colonnes 3..12, lignes 3..10
    "..IHHHHI..",
    ".cGm00mGc.",
    ".CGm11mGC.",
    ".cGm12mGc.",
    ".CGm22mGC.",
    ".cGm33mGc.",
    "..GGGGGG..",
    "...KKKK...",
]
TOP = [  # colonnes 4..11, lignes 5..9
    "KKKKKKKK",
    "KJGJGJGK",
    "KJGJGJGK",
    "KJGJGJGK",
    "KKKKKKKK",
]


def ld(n):
    return Image.open(os.path.join(B, n)).convert("RGBA")


def tier_palette(front):
    p = lambda x, y: front.getpixel((x, y))
    return {"E": p(4, 11), "G": p(8, 4), "H": p(6, 4), "I": p(7, 4),
            "J": p(5, 5), "K": p(6, 5)}


def draw(im, rows, x0, y0, pal):
    for j, row in enumerate(rows):
        for i, ch in enumerate(row):
            c = pal.get(ch, pal["E"]) if ch != "." else pal["E"]
            im.putpixel((x0 + i, y0 + j), tuple(c[:3]) + (255,))


def main():
    for t in (1, 2, 3):
        base = ld(f"mixer_mk{t}_front.png")
        pal = tier_palette(base)
        pal.update(CU)
        for on in (False, True):
            src = ld(f"mixer_mk{t}_front{'_on' if on else ''}.png")  # garde la rangée de LED du palier
            im = src.copy()
            lava = ON if on else OFF + [OFF[-1]]
            p = dict(pal)
            p.update({"0": lava[0], "1": lava[1], "2": lava[2], "3": lava[3],
                      "m": lava[2] if on else OFF[1]})
            draw(im, FRONT, 3, 3, p)
            im.save(os.path.join(B, f"foundry_mk{t}_front{'_on' if on else ''}.png"))
        ld(f"mixer_mk{t}_side.png").save(os.path.join(B, f"foundry_mk{t}_side.png"))
        top = ld(f"mixer_mk{t}_top.png")
        tp = dict(pal)
        tp["E"] = top.getpixel((4, 11))
        for y in range(5, 11):
            for x in range(4, 12):
                top.putpixel((x, y), tuple(tp["E"][:3]) + (255,))
        draw(top, TOP, 4, 5, tp)
        top.save(os.path.join(B, f"foundry_mk{t}_top.png"))


if __name__ == "__main__":
    main()
