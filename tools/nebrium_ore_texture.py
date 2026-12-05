#!/usr/bin/env python3
"""Minerai de Nébrium de l'End : veines rouges du minerai (lot 6) posées sur la pierre de l'End du jeu.

- nebrium_ore_overlay.png : veines seules + ombre sombre en bas à droite (modèle pierre de l'End + overlay, comme
  les autres minerais : suit le pack de ressources).
- nebrium_ore.png : composition sur la pierre de l'End vanilla 1.10.2 (particules, repli).
Source des veines : tools/ref/nebrium_ore_veins.png (copie du minerai du lot 6, créée au premier lancement).
Usage : python3 tools/nebrium_ore_texture.py <dossier contenant assets/minecraft/textures du jar 1.10.2>
"""
import os
import shutil
import sys
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
B = os.path.join(HERE, "..", "src/main/resources/assets/newreactors/textures/blocks")
REF = os.path.join(HERE, "ref", "nebrium_ore_veins.png")
SHADOW = (58, 22, 40)


def is_vein(p):
    return p[0] > 100 and p[0] > p[1] + 40


def main(vanilla):
    if not os.path.exists(REF):
        shutil.copy(os.path.join(B, "nebrium_ore.png"), REF)
    src = Image.open(REF).convert("RGBA")
    veins = {(x, y) for y in range(16) for x in range(16) if is_vein(src.getpixel((x, y)))}
    ov = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for (x, y) in veins:
        for dx, dy in ((1, 0), (0, 1), (1, 1)):
            n = (x + dx, y + dy)
            if n[0] < 16 and n[1] < 16 and n not in veins:
                ov.putpixel(n, SHADOW + (255,))
    for (x, y) in veins:
        ov.putpixel((x, y), src.getpixel((x, y))[:3] + (255,))
    ov.save(os.path.join(B, "nebrium_ore_overlay.png"))
    end = Image.open(os.path.join(vanilla, "assets/minecraft/textures/blocks/end_stone.png")).convert("RGBA")
    Image.alpha_composite(end, ov).save(os.path.join(B, "nebrium_ore.png"))


if __name__ == "__main__":
    main(sys.argv[1])
