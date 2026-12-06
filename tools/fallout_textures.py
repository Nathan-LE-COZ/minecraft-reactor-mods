#!/usr/bin/env python3
"""Textures des retombées de fusion : terre contaminée (terre sombre, cendres, éclats jaune-vert) et trinitite
(verre de fusion vert olive, bulles, reflets). Relançable. Usage : python3 tools/fallout_textures.py
"""
import os
import random
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
B = os.path.join(HERE, "..", "src/main/resources/assets/newreactors/textures/blocks")


def sh(c, d):
    return tuple(max(0, min(255, v + d)) for v in c)


def soil():
    rnd = random.Random("fallout_soil")
    img = Image.new("RGBA", (16, 16))
    base = (92, 70, 48)
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), sh(base, rnd.choice((-18, -10, -4, 0, 0, 6, 12))) + (255,))
    # cendres grises
    for _ in range(14):
        x, y = rnd.randrange(16), rnd.randrange(16)
        img.putpixel((x, y), sh((96, 94, 88), rnd.choice((-10, 0, 10))) + (255,))
    # éclats radioactifs jaune-vert (paires de pixels)
    for _ in range(7):
        x, y = rnd.randrange(15), rnd.randrange(15)
        img.putpixel((x, y), (190, 220, 60, 255))
        img.putpixel((x + 1, y), (130, 170, 40, 255))
        if rnd.random() < 0.5:
            img.putpixel((x, y + 1), (110, 140, 36, 255))
    return img


def trinitite():
    rnd = random.Random("trinitite")
    img = Image.new("RGBA", (16, 16))
    base = (78, 112, 58)
    for y in range(16):
        for x in range(16):
            # marbrure diagonale du verre fondu
            band = ((x + 2 * y) // 3) % 4
            img.putpixel((x, y), sh(base, (-14, -4, 6, -8)[band] + rnd.choice((-6, 0, 0, 6))) + (255,))
    # bulles (creux sombres + reflet)
    for _ in range(6):
        x, y = rnd.randrange(1, 14), rnd.randrange(1, 14)
        img.putpixel((x, y), sh(base, -42) + (255,))
        img.putpixel((x + 1, y), sh(base, -28) + (255,))
        img.putpixel((x, y - 1), sh(base, 40) + (255,))
    # reflets vitreux
    for _ in range(10):
        x, y = rnd.randrange(16), rnd.randrange(16)
        img.putpixel((x, y), sh((150, 190, 110), rnd.choice((0, 15))) + (255,))
    # inclusions noires (sable fondu)
    for _ in range(5):
        x, y = rnd.randrange(16), rnd.randrange(16)
        img.putpixel((x, y), (34, 40, 30, 255))
    return img


if __name__ == "__main__":
    soil().save(os.path.join(B, "fallout_soil.png"))
    trinitite().save(os.path.join(B, "trinitite.png"))
    print("ok")
