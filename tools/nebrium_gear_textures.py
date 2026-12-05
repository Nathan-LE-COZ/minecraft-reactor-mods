#!/usr/bin/env python3
"""Outils et armure en Nébrium, rouge dominant (demande de Nathan) : silhouettes Minecraft par défaut.

- Pioche, hache, pelle, houe et couches d'armure portée : sprites vanilla diamant 1.10.2, matière recolorée
  en rampe rouge (manche en bois vanilla gardé).
- Icônes d'armure : modèles 16×16 fournis par Nathan (tools/ref/nebrium_<pièce>_ref.png), recolorés en rouge.
- Épée : modèle fourni par Nathan (tools/ref/nebrium_sword_ref.png, lame sombre à gemme), recoloré en rouge ;
  la gemme devient du Nébrium incandescent.
Usage : python3 tools/nebrium_gear_textures.py <dossier contenant assets/minecraft/textures du jar 1.10.2>
"""
import os
import sys
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "..", "src/main/resources/assets/newreactors/textures")

# Rampe Nébrium, du plus sombre au plus clair
RED = [(52, 6, 9), (92, 12, 16), (132, 18, 22), (170, 26, 28), (205, 38, 36), (232, 62, 52), (255, 112, 92)]
GEM = [(255, 150, 120), (255, 96, 70), (214, 40, 34)]


def lum(c):
    return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]


def is_diamond(c):
    r, g, b = c[:3]
    return (g > r + 15 and b > r + 10) or c[:3] == (255, 255, 255)


def is_grey(c):
    r, g, b = c[:3]
    return max(r, g, b) - min(r, g, b) <= 6


def is_gem(c):
    r, g, b = c[:3]
    return g > r + 20 or b > r + 20


def ramp_map(colors):
    """Couleurs triées par luminance -> rampe rouge (étalée sur toute la rampe)."""
    cols = sorted(set(colors), key=lum)
    lo, hi = lum(cols[0]), lum(cols[-1])
    return {c: RED[round((lum(c) - lo) / max(1.0, hi - lo) * (len(RED) - 1))] for c in cols}


def recolor(src, match):
    im = src.convert("RGBA")
    px = [(x, y, im.getpixel((x, y))) for y in range(im.height) for x in range(im.width)]
    mat = [p[:3] for _, _, p in px if p[3] and match(p)]
    if not mat:
        return im
    m = ramp_map(mat)
    out = im.copy()
    for x, y, p in px:
        if p[3] and p[:3] in m:
            out.putpixel((x, y), m[p[:3]] + (p[3],))
    return out


def sword():
    im = Image.open(os.path.join(HERE, "ref", "nebrium_sword_ref.png")).convert("RGBA")
    gem = sorted({im.getpixel((x, y))[:3] for y in range(16) for x in range(16)
                  if im.getpixel((x, y))[3] and is_gem(im.getpixel((x, y)))}, key=lum, reverse=True)
    gm = {c: GEM[min(i, len(GEM) - 1)] for i, c in enumerate(gem)}
    out = recolor(im, lambda p: not is_gem(p))
    for y in range(16):
        for x in range(16):
            p = im.getpixel((x, y))
            if p[3] and p[:3] in gm:
                out.putpixel((x, y), gm[p[:3]] + (255,))
    return out


def main(vanilla):
    items = os.path.join(vanilla, "assets/minecraft/textures/items")
    armor = os.path.join(vanilla, "assets/minecraft/textures/models/armor")
    for n in ("pickaxe", "axe", "shovel", "hoe"):
        recolor(Image.open(os.path.join(items, f"diamond_{n}.png")), is_diamond).save(
            os.path.join(RES, "items", f"nebrium_{n}.png"))
    for n in ("helmet", "chestplate", "leggings", "boots"):
        recolor(Image.open(os.path.join(HERE, "ref", f"nebrium_{n}_ref.png")), lambda p: True).save(
            os.path.join(RES, "items", f"nebrium_{n}.png"))
    sword().save(os.path.join(RES, "items", "nebrium_sword.png"))
    for n in (1, 2):
        recolor(Image.open(os.path.join(armor, f"diamond_layer_{n}.png")), is_diamond).save(
            os.path.join(RES, "models/armor", f"nebrium_layer_{n}.png"))


if __name__ == "__main__":
    main(sys.argv[1])
