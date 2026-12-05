#!/usr/bin/env python3
"""Textures du tuyau Nébrium et des réservoirs (acier, Nébrium).

- nebrium_pipe : tuyau en acier du mod recoloré en rampe rouge Nébrium (même dessin, raccords identiques).
- fluid_tank / nebrium_tank : cadre 2 px riveté, vitre transparente avec quelques reflets (rendu CUTOUT, comme le
  verre vanilla) ; le fluide est dessiné à l'intérieur par client/FluidTankRenderer.
Usage : python3 tools/tank_pipe_textures.py
"""
import os
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
B = os.path.join(HERE, "..", "src/main/resources/assets/newreactors/textures/blocks")
RED = [(52, 6, 9), (92, 12, 16), (132, 18, 22), (170, 26, 28), (205, 38, 36), (232, 62, 52), (255, 112, 92)]

STEEL = {"o": (40, 46, 50), "s": (84, 92, 98), "f": (122, 132, 138), "h": (172, 182, 188), "r": (205, 212, 214),
         "g": (196, 226, 236)}
NEB = {"o": (34, 8, 10), "s": (92, 12, 16), "f": (150, 24, 26), "h": (214, 48, 42), "r": (255, 120, 96),
       "g": (255, 170, 150)}

TANK = [
    "oooooooooooooooo",
    "ohhhhhhhhhhhhhfo",
    "ohrf........frso",
    "ohf..........sso",
    "oh.......g....so",
    "oh......g.....so",
    "oh.....g......so",
    "oh............so",
    "oh............so",
    "oh..g.........so",
    "oh.g..........so",
    "ohg...........so",
    "oh............so",
    "ohf..........sso",
    "ofrs........ssso",
    "oooooooooooooooo",
]


def lum(c):
    return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]


def nebrium_pipe():
    im = Image.open(os.path.join(B, "fluid_pipe.png")).convert("RGBA")
    cols = sorted({im.getpixel((x, y))[:3] for y in range(16) for x in range(16)}, key=lum)
    lo, hi = lum(cols[0]), lum(cols[-1])
    m = {c: RED[1 + round((lum(c) - lo) / max(1.0, hi - lo) * (len(RED) - 2))] for c in cols}
    out = im.copy()
    for y in range(16):
        for x in range(16):
            p = im.getpixel((x, y))
            out.putpixel((x, y), m[p[:3]] + (p[3],))
    out.save(os.path.join(B, "nebrium_pipe.png"))


def tank(pal, name):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(TANK):
        for x, ch in enumerate(row):
            if ch != ".":
                im.putpixel((x, y), pal[ch] + (255,))
    im.save(os.path.join(B, name + ".png"))


if __name__ == "__main__":
    nebrium_pipe()
    tank(STEEL, "fluid_tank")
    tank(NEB, "nebrium_tank")
