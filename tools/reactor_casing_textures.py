#!/usr/bin/env python3
"""Coque de réacteur assemblée (MK1/MK2/MK3) : faces, cadres et coins plus détaillés, mêmes teintes qu'avant.

- MK1 : plaques d'acier sombre rivetées (une plaque par bloc, joint en bas / à droite, 4 rivets).
- MK2 : panneaux d'acier bleu (deux panneaux par bloc, joint horizontal rivé, stries verticales).
- MK3 : béton banché (grain, joint de coffrage, deux trous d'entretoise).
- Cadres (arêtes) et coins : liseré du palier conservé, boulons ajoutés.
Les fonds des ports formés (pixels identiques à l'ancienne face) prennent la nouvelle face : ports et coque
restent raccord. Relançable : l'ancienne face lue est la face courante.
Usage : python3 tools/reactor_casing_textures.py
"""
import glob
import os
import random
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
B = os.path.join(HERE, "..", "src/main/resources/assets/newreactors/textures/blocks")

# teinte de base (couleur dominante de l'ancienne face) et liseré du palier
BASE = {"mk1": (56, 64, 64), "mk2": (64, 88, 104), "mk3": (160, 160, 144)}
ACCENT = {"mk1": (104, 152, 64), "mk2": (64, 184, 200), "mk3": (224, 184, 56)}


def sh(c, d):
    return tuple(max(0, min(255, v + d)) for v in c)


def noise(img, base, rnd, amp=(-8, 0, 0, 0, 8)):
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), sh(base, rnd.choice(amp)) + (255,))


def rivet(img, x, y, base):
    img.putpixel((x, y), sh(base, 40) + (255,))
    img.putpixel((x + 1, y), sh(base, 16) + (255,))
    img.putpixel((x, y + 1), sh(base, 16) + (255,))
    img.putpixel((x + 1, y + 1), sh(base, -24) + (255,))


def face(tier):
    b = BASE[tier]
    rnd = random.Random("face" + tier)
    img = Image.new("RGBA", (16, 16))
    if tier == "mk1":
        noise(img, b, rnd)
        for i in range(16):                      # joint de plaque + biseau
            img.putpixel((i, 15), sh(b, -24) + (255,))
            img.putpixel((15, i), sh(b, -24) + (255,))
            if i < 15:
                img.putpixel((i, 0), sh(b, 14) + (255,))
                img.putpixel((0, i), sh(b, 14) + (255,))
            if 0 < i < 15:
                img.putpixel((i, 14), sh(b, -10) + (255,))
                img.putpixel((14, i), sh(b, -10) + (255,))
        for x, y in ((2, 2), (12, 2), (2, 12), (12, 12)):
            rivet(img, x, y, b)
    elif tier == "mk2":
        noise(img, b, rnd, (-6, 0, 0, 6))
        for x in range(16):                      # stries verticales (acier brossé)
            if x % 3 == 1:
                for y in range(16):
                    img.putpixel((x, y), sh(img.getpixel((x, y))[:3], 6) + (255,))
        for x in range(16):                      # deux panneaux : joints en y=7 et y=15, biseaux
            img.putpixel((x, 7), sh(b, -26) + (255,))
            img.putpixel((x, 15), sh(b, -26) + (255,))
            img.putpixel((x, 8), sh(b, 14) + (255,))
            img.putpixel((x, 0), sh(b, 14) + (255,))
            img.putpixel((x, 6), sh(b, -10) + (255,))
            img.putpixel((x, 14), sh(b, -10) + (255,))
        for y in range(16):
            img.putpixel((15, y), sh(b, -18) + (255,))
        for x, y in ((3, 3), (11, 3), (3, 11), (11, 11)):
            rivet(img, x, y, b)
    else:
        noise(img, b, rnd, (-16, -8, -8, 0, 0, 0, 0, 8, 8))
        for x in range(16):                      # joint de coffrage
            img.putpixel((x, 15), sh(b, -18) + (255,))
            img.putpixel((x, 14), sh(b, 8) + (255,))
        for x, y in ((4, 5), (11, 10)):          # trous d'entretoise : creux, bord clair en bas
            img.putpixel((x, y), sh(b, -48) + (255,))
            img.putpixel((x + 1, y), sh(b, -36) + (255,))
            img.putpixel((x, y + 1), sh(b, -30) + (255,))
            img.putpixel((x + 1, y + 1), sh(b, 18) + (255,))
    return img


def bolt_frame(path, tier, horizontal):
    """Ajoute deux boulons au centre de la bande du cadre (sur la couleur de base)."""
    img = Image.open(path).convert("RGBA")
    b = BASE[tier]
    # centre de la bande : la ligne / colonne la plus proche du milieu qui est de couleur de base
    for c in (3, 11):
        if horizontal:
            rivet(img, c, 7, b)
        else:
            rivet(img, 7, c, b)
    return img


def corner(path, tier):
    img = Image.open(path).convert("RGBA")
    b = sh(BASE[tier], -16)
    for x, y in ((1, 1), (13, 1), (1, 13), (13, 13)):
        rivet(img, x, y, b)
    return img


def main():
    for tier in ("mk1", "mk2", "mk3"):
        fp = os.path.join(B, "reactor_casing_%s_face.png" % tier)
        old = Image.open(fp).convert("RGBA")
        new = face(tier)
        for p in glob.glob(os.path.join(B, "reactor_*_port_%s.png" % tier)):
            im = Image.open(p).convert("RGBA")
            n = 0
            for y in range(16):
                for x in range(16):
                    if im.getpixel((x, y)) == old.getpixel((x, y)):
                        im.putpixel((x, y), new.getpixel((x, y)))
                        n += 1
            im.save(p)
            print(os.path.basename(p), n, "px de fond")
        new.save(fp)
        # cadres et coins : partir d'une base sans boulons (fichiers suivis par git = référence)
        for part, fn in (("frame_h", lambda p: bolt_frame(p, tier, True)),
                         ("frame_v", lambda p: bolt_frame(p, tier, False)),
                         ("corner", lambda p: corner(p, tier))):
            p = os.path.join(B, "reactor_casing_%s_%s.png" % (tier, part))
            ref = os.path.join(HERE, "ref", "casing", os.path.basename(p))
            if not os.path.exists(ref):
                os.makedirs(os.path.dirname(ref), exist_ok=True)
                Image.open(p).save(ref)
            fn(ref).save(p)


if __name__ == "__main__":
    main()
