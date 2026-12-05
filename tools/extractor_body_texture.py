#!/usr/bin/env python3
"""Corps de l'extracteur réduit (8×8×7) : flèche nette vers l'arrière (le câble), pixel pour pixel.

item_extractor_body.png : zone 7×8 en (0,0) flèche vers la droite (faces ouest / est), zone 8×7 en (0,8) flèche vers
le bas (faces dessus / dessous). Le modèle choisit le sens par l'ordre des UV. Palette du carter de l'extracteur.
Usage : python3 tools/extractor_body_texture.py
"""
import os
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "..", "src/main/resources/assets/newreactors/textures/blocks/item_extractor_body.png")
PAL = {".": (88, 107, 116), "h": (147, 164, 170), "s": (55, 59, 60),
       "a": (118, 170, 176), "l": (170, 210, 212), "d": (70, 118, 124)}

RIGHT = [  # 7 × 8, vers la droite
    "hhhhhhh",
    "....l..",
    "....al.",
    "llllaal",
    "aaaaaad",
    "....ad.",
    "....d..",
    "sssssss",
]


def down_from_right(rows):
    """Transposée : la flèche vers la droite devient vers le bas (8 × 7), liserés sur les côtés."""
    w, h = len(rows[0]), len(rows)
    return ["".join(rows[y][x] for y in range(h)) for x in range(w)]


def main():
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(RIGHT):
        for x, c in enumerate(row):
            im.putpixel((x, y), PAL[c] + (255,))
    for y, row in enumerate(down_from_right(RIGHT)):
        for x, c in enumerate(row):
            im.putpixel((x, 8 + y), PAL[c] + (255,))
    im.save(OUT)


if __name__ == "__main__":
    main()
