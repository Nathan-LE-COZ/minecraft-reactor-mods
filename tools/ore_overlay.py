#!/usr/bin/env python3
"""Minerais : extrait les éclats de blocks/<minerai>.png vers blocks/<minerai>_overlay.png (fond transparent).

En jeu, le modèle superpose cet overlay à la pierre du jeu (minecraft:blocks/stone, pack de ressources
compris), comme l'herbe vanilla. La pierre de référence est le pixel majoritaire des 13 minerais
(ils partagent tous la même pierre) : tout pixel qui s'en écarte est un éclat.
Le PNG complet <minerai>.png reste la source à retoucher et sert de particule de casse.

Usage : python3 tools/ore_overlay.py   (à relancer après chaque retouche d'un minerai)
"""
import os
from collections import Counter

from PIL import Image

BLOCKS = os.path.join(os.path.dirname(__file__), "..", "src/main/resources/assets/newreactors/textures/blocks")
ORES = ["uranium_ore", "zircon_ore", "fluorite_ore", "sulfur_ore", "nickel_ore", "tin_ore", "chromium_ore",
        "silver_ore", "titanium_ore", "baryte_ore", "copper_ore", "boron_ore", "lead_ore"]
TOLERANCE = 18  # écart RVB cumulé toléré avec la pierre de référence


def main():
    imgs = {n: Image.open(os.path.join(BLOCKS, n + ".png")).convert("RGBA") for n in ORES}
    stone = [[Counter(imgs[n].getpixel((x, y))[:3] for n in ORES).most_common(1)[0][0]
              for x in range(16)] for y in range(16)]
    for n, im in imgs.items():
        out = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        kept = 0
        for y in range(16):
            for x in range(16):
                p = im.getpixel((x, y))
                if sum(abs(p[i] - stone[y][x][i]) for i in range(3)) > TOLERANCE:
                    out.putpixel((x, y), p[:3] + (255,))
                    kept += 1
        out.save(os.path.join(BLOCKS, n + "_overlay.png"))
        print(f"{n}: {kept} px d'éclats")


if __name__ == "__main__":
    main()
