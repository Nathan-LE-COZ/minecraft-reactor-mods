#!/usr/bin/env python3
"""Coque de réacteur assemblée (MK1/MK2/MK3), style industriel, mêmes teintes de palier.

- Faces (base) : MK1 plaques d'acier rivetées, MK2 panneaux d'acier brossé, MK3 béton banché.
- Arêtes : bandes de danger diagonales (liseré du palier + noir) entre deux profilés d'acier ; motif continu
  d'un bloc à l'autre (période 8).
- Coins : sabot d'acier avec panneau radioactif (trèfle noir sur jaune) cerclé du liseré du palier.
Les fonds des ports formés (pixels identiques à la face courante) prennent la nouvelle face : raccord.
Relançable. Usage : python3 tools/reactor_casing_textures.py
"""
import glob
import os
import random
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
B = os.path.join(HERE, "..", "src/main/resources/assets/newreactors/textures/blocks")

BASE = {"mk1": (56, 64, 64), "mk2": (64, 88, 104), "mk3": (160, 160, 144)}
ACCENT = {"mk1": (104, 152, 64), "mk2": (64, 184, 200), "mk3": (224, 184, 56)}
# acier des profilés (arêtes, coins) : plus sombre que la face pour le béton MK3
STEEL = {"mk1": (60, 66, 68), "mk2": (58, 74, 86), "mk3": (104, 106, 100)}
BLACK = (28, 28, 26)
YELLOW = (232, 190, 40)


def sh(c, d):
    return tuple(max(0, min(255, v + d)) for v in c)


class Px:
    def __init__(self, img):
        self.img = img

    def __call__(self, x, y, c):
        if 0 <= x < 16 and 0 <= y < 16:
            self.img.putpixel((x, y), tuple(c[:3]) + (255,))

    def get(self, x, y):
        return self.img.getpixel((x, y))[:3]

    def rect(self, x0, y0, x1, y1, c):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                self(x, y, c)

    def bevel(self, x0, y0, x1, y1, base, d=16):
        """Cadre en relief : clair en haut / à gauche, sombre en bas / à droite."""
        for x in range(x0, x1 + 1):
            self(x, y0, sh(base, d))
            self(x, y1, sh(base, -d - 8))
        for y in range(y0, y1 + 1):
            self(x0, y, sh(base, d))
            self(x1, y, sh(base, -d - 8))


def rivet(p, x, y, base):
    p(x, y, sh(base, 44))
    p(x + 1, y, sh(base, 16))
    p(x, y + 1, sh(base, 16))
    p(x + 1, y + 1, sh(base, -30))


def noise(p, base, rnd, amp):
    for y in range(16):
        for x in range(16):
            p(x, y, sh(base, rnd.choice(amp)))


def base_face(tier):
    b = BASE[tier]
    rnd = random.Random("face" + tier)
    img = Image.new("RGBA", (16, 16))
    p = Px(img)
    if tier == "mk1":
        noise(p, b, rnd, (-8, 0, 0, 0, 8))
        p.bevel(0, 0, 15, 15, b, 14)
        for x, y in ((2, 2), (12, 2), (2, 12), (12, 12)):
            rivet(p, x, y, b)
    elif tier == "mk2":
        noise(p, b, rnd, (-6, 0, 0, 6))
        for x in range(1, 15, 3):
            for y in range(16):
                p(x, y, sh(p.get(x, y), 6))
        p.bevel(0, 0, 15, 7, b, 14)
        p.bevel(0, 8, 15, 15, b, 14)
        for x, y in ((2, 2), (12, 2), (2, 10), (12, 10)):
            rivet(p, x, y, b)
    else:
        noise(p, b, rnd, (-16, -8, -8, 0, 0, 0, 0, 8, 8))
        for x in range(16):
            p(x, 15, sh(b, -20))
            p(x, 14, sh(b, 8))
        for x, y in ((3, 4), (11, 10)):
            p(x, y, sh(b, -50))
            p(x + 1, y, sh(b, -38))
            p(x, y + 1, sh(b, -32))
            p(x + 1, y + 1, sh(b, 18))
    return img


def frame(tier, horizontal):
    st, a = STEEL[tier], ACCENT[tier]
    img = Image.new("RGBA", (16, 16))
    p = Px(img)
    for y in range(16):
        for x in range(16):
            u, v = (x, y) if horizontal else (y, x)   # v = travers du profilé
            if v in (0, 15):
                c = sh(st, -26)
            elif v == 1:
                c = sh(st, 22)
            elif v == 14:
                c = sh(st, -8)
            elif v in (2, 13):
                c = sh(BLACK, 4)
            else:
                c = a if (x + y) % 8 < 4 else BLACK
                if v == 3:
                    c = sh(c, 18)
                if v == 12:
                    c = sh(c, -18)
            p(x, y, c)
    return img


TREFOIL = ["##....##",
           "###..###",
           ".##..##.",
           "...##...",
           "...##...",
           "........",
           "..####..",
           ".######."]


def corner(tier):
    """Sabot d'acier : panneau radioactif (trèfle noir sur jaune) cerclé du liseré du palier."""
    st, a = STEEL[tier], ACCENT[tier]
    img = Image.new("RGBA", (16, 16))
    p = Px(img)
    p.rect(0, 0, 15, 15, st)
    for i in range(16):
        p(i, 0, sh(st, -26)); p(i, 15, sh(st, -26)); p(0, i, sh(st, -26)); p(15, i, sh(st, -26))
    for i in range(1, 15):
        p(i, 1, sh(st, 20)); p(1, i, sh(st, 20)); p(i, 14, sh(st, -16)); p(14, i, sh(st, -16))
    for i in range(2, 14):
        p(i, 2, a); p(2, i, a); p(i, 13, sh(a, -40)); p(13, i, sh(a, -40))
    p.rect(3, 3, 12, 12, YELLOW)
    for i in range(3, 13):
        p(i, 3, sh(YELLOW, 18)); p(3, i, sh(YELLOW, 18)); p(i, 12, sh(YELLOW, -34)); p(12, i, sh(YELLOW, -34))
    for j, row in enumerate(TREFOIL):
        for i, ch in enumerate(row):
            if ch == "#":
                p(4 + i, 4 + j, BLACK)
    return img


def main():
    for tier in ("mk1", "mk2", "mk3"):
        fp = os.path.join(B, "reactor_casing_%s_face.png" % tier)
        old = Image.open(fp).convert("RGBA")
        new = base_face(tier)
        for path in glob.glob(os.path.join(B, "reactor_*_port_%s.png" % tier)):
            im = Image.open(path).convert("RGBA")
            for y in range(16):
                for x in range(16):
                    if im.getpixel((x, y)) == old.getpixel((x, y)):
                        im.putpixel((x, y), new.getpixel((x, y)))
            im.save(path)
        new.save(fp)
        frame(tier, True).save(os.path.join(B, "reactor_casing_%s_frame_h.png" % tier))
        frame(tier, False).save(os.path.join(B, "reactor_casing_%s_frame_v.png" % tier))
        corner(tier).save(os.path.join(B, "reactor_casing_%s_corner.png" % tier))
        print(tier, "ok")


if __name__ == "__main__":
    main()
