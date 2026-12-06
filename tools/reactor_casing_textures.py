#!/usr/bin/env python3
"""Coque de réacteur assemblée (MK1/MK2/MK3), style industriel, mêmes teintes de palier.

- Faces (base) : MK1 plaques d'acier rivetées, MK2 panneaux d'acier brossé, MK3 béton banché.
- Variantes de face, tirées au hasard par position (blockstate pondéré, gen_content.CASING_FACE_VARIANTS) :
  grille d'aération, trappe boulonnée, panneau « radioactif » (trèfle jaune et noir), manomètre.
- Arêtes : bandes de danger diagonales (liseré du palier + noir) entre deux profilés d'acier ; motif continu
  d'un bloc à l'autre (période 8).
- Coins : sabot d'acier boulonné, carré au liseré du palier.
Les fonds des ports formés (pixels identiques à la face courante) prennent la nouvelle face : raccord.
Relançable. Usage : python3 tools/reactor_casing_textures.py  (puis python3 tools/gen_content.py)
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
VARIANTS = ("vent", "hatch", "sign", "gauge")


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


def variant(tier, kind):
    img = base_face(tier)
    p = Px(img)
    b, a, st = BASE[tier], ACCENT[tier], STEEL[tier]
    if kind == "vent":                      # grille à ailettes
        p.rect(2, 3, 13, 12, sh(st, -10))
        p.bevel(2, 3, 13, 12, st, 18)
        for y in range(5, 12, 2):
            for x in range(4, 12):
                p(x, y, sh(BLACK, 6))
                p(x, y - 1, sh(st, 22))
    elif kind == "hatch":                   # trappe d'accès boulonnée, charnières, poignée
        p.rect(3, 3, 12, 12, sh(st, 6))
        p.bevel(3, 3, 12, 12, st, 18)
        for y in (5, 9):
            p.rect(2, y, 4, y + 1, sh(st, 30))
            p(2, y + 1, sh(st, -20))
        p.rect(10, 6, 10, 9, a)
        p(11, 6, sh(a, -40))
        p(11, 9, sh(a, -40))
        for x, y in ((5, 4), (8, 4), (5, 10), (8, 10)):
            p(x, y, sh(st, 44))
            p(x + 1, y, sh(st, -24))
        for x in range(5, 10):
            p(x, 7, sh(st, -12))
    elif kind == "sign":                    # panneau radioactif : trèfle noir sur jaune
        p.rect(2, 2, 13, 13, YELLOW)
        p.bevel(2, 2, 13, 13, YELLOW, 18)
        tref = ["####..####",
                "####..####",
                ".###..###.",
                "..#....#..",
                "....##....",
                "....##....",
                "..........",
                "....##....",
                "...####...",
                "..######.."]
        for j, row in enumerate(tref):
            for i, ch in enumerate(row):
                if ch == "#":
                    p(3 + i, 3 + j, BLACK)
    elif kind == "gauge":                   # manomètre sur piquage
        p.rect(7, 11, 8, 15, sh(st, 10))
        p(7, 11, sh(st, 34))
        p(8, 15, sh(st, -24))
        circle = ["..####..",
                  ".#....#.",
                  "#......#",
                  "#......#",
                  "#......#",
                  "#......#",
                  ".#....#.",
                  "..####.."]
        for j, row in enumerate(circle):
            for i, ch in enumerate(row):
                if ch == "#":
                    p(4 + i, 3 + j, sh(st, -30))
            first, last = row.find("#"), row.rfind("#")
            for i in range(first + 1, last):
                p(4 + i, 3 + j, (226, 226, 214))
        p(5, 7, sh(st, 40))
        for x, y in ((6, 8), (7, 7), (8, 6), (9, 5)):  # aiguille rouge vers la zone haute
            p(x, y, (200, 40, 32))
        p(7, 7, BLACK)
        p(10, 5, a)
        p(10, 6, a)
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


def corner(tier):
    st, a = STEEL[tier], ACCENT[tier]
    img = Image.new("RGBA", (16, 16))
    p = Px(img)
    p.rect(0, 0, 15, 15, st)
    for i in range(16):
        p(i, 0, sh(st, -26)); p(i, 15, sh(st, -26)); p(0, i, sh(st, -26)); p(15, i, sh(st, -26))
    p.bevel(1, 1, 14, 14, st, 20)
    p.rect(4, 4, 11, 11, sh(st, -14))
    for i in range(4, 12):
        p(i, 4, a); p(i, 11, sh(a, -40)); p(4, i, a); p(11, i, sh(a, -40))
    p.rect(6, 6, 9, 9, sh(st, 8))
    p(6, 6, sh(st, 40)); p(9, 9, sh(st, -30))
    for x, y in ((2, 2), (12, 2), (2, 12), (12, 12)):
        rivet(p, x, y, st)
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
        for k in VARIANTS:
            variant(tier, k).save(os.path.join(B, "reactor_casing_%s_face_%s.png" % (tier, k)))
        frame(tier, True).save(os.path.join(B, "reactor_casing_%s_frame_h.png" % tier))
        frame(tier, False).save(os.path.join(B, "reactor_casing_%s_frame_v.png" % tier))
        corner(tier).save(os.path.join(B, "reactor_casing_%s_corner.png" % tier))
        print(tier, "ok")


if __name__ == "__main__":
    main()
