#!/usr/bin/env python3
"""Anime les fluides posés : chaque *_still.png / *_flow.png 16×16 devient une bande verticale de frames + .mcmeta.

- Repos (_still) : ondulation qui boucle (décalage sinusoïdal des lignes et des colonnes, en entier et avec
  bouclage, donc la texture reste raccordable). 32 frames.
- Écoulement (_flow) : défilement vers le bas de 1 px par frame. 16 frames, boucle parfaite.
- Fluides visqueux (Nébrium fondu) plus lents, vapeurs plus rapides.
- Transparence : alpha de base par fluide (ALPHA, même table que sim/fluid/FluidLook.java), reflets clairs un peu
  plus opaques. Calculé depuis les couleurs seules.
La frame 0 est toujours l'image d'origine : relancer le script ne change rien (il repart de la frame 0).
Usage : python3 tools/fluid_animation.py
"""
import json
import math
import os
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
DIR = os.path.join(HERE, "..", "src/main/resources/assets/newreactors/textures/blocks/fluids")

N_STILL, N_FLOW = 32, 16
# ticks par frame (repos, écoulement)
SPEED = {"default": (3, 2), "viscous": (5, 4), "gas": (2, 1)}
KIND = {"molten_nebrium": "viscous", "enriched_nebrium": "viscous", "depleted_nebrium": "viscous",
        "clean_steam": "gas", "contaminated_steam": "gas", "exhaust_steam": "gas"}
# Alpha de base (0..255) ; absent = opaque. Garder identique à FluidLook.java.
ALPHA = {"demineralized_water": 140, "boric_acid": 165, "sulfuric_acid": 185, "tbp_solvent": 185,
         "hydrofluoric_acid": 150, "clean_steam": 120, "exhaust_steam": 120, "contaminated_steam": 150}


def first_frame(im):
    return im.crop((0, 0, 16, 16))


def apply_alpha(im, base):
    """Alpha = base, +/- l'écart de luminance à la moyenne (reflets plus opaques, creux plus clairs)."""
    px = [im.getpixel((x, y)) for y in range(16) for x in range(16)]
    lum = [0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2] for p in px]
    mean = sum(lum) / len(lum)
    out = im.copy()
    for i, p in enumerate(px):
        a = 255 if base >= 255 else max(60, min(235, round(base + 0.8 * (lum[i] - mean))))
        out.putpixel((i % 16, i // 16), p[:3] + (a,))
    return out


def wobble(d, k, n, amp, phase):
    return round(amp * (math.sin(2 * math.pi * (d / 16 + k / n) + phase) - math.sin(2 * math.pi * d / 16 + phase)))


def still_frames(src):
    out = []
    for k in range(N_STILL):
        row = Image.new("RGBA", (16, 16))
        for y in range(16):          # lignes décalées horizontalement
            dx = wobble(y, k, N_STILL, 1.2, 0.0)
            for x in range(16):
                row.putpixel((x, y), src.getpixel(((x - dx) % 16, y)))
        f = Image.new("RGBA", (16, 16))
        for x in range(16):          # puis colonnes décalées verticalement, en sens opposé
            dy = wobble(x, -k, N_STILL, 1.0, 1.3)
            for y in range(16):
                f.putpixel((x, y), row.getpixel((x, (y - dy) % 16)))
        out.append(f)
    return out


def flow_frames(src):
    out = []
    for k in range(N_FLOW):
        f = Image.new("RGBA", (16, 16))
        for y in range(16):
            for x in range(16):
                f.putpixel((x, y), src.getpixel((x, (y - k) % 16)))
        out.append(f)
    return out


def save(path, frames, frametime):
    strip = Image.new("RGBA", (16, 16 * len(frames)))
    for i, f in enumerate(frames):
        strip.paste(f, (0, 16 * i))
    strip.save(path)
    with open(path + ".mcmeta", "w") as fh:
        json.dump({"animation": {"frametime": frametime, "interpolate": False}}, fh, indent=2)
        fh.write("\n")


def main():
    names = sorted(f for f in os.listdir(DIR) if f.endswith(".png"))
    for f in names:
        fluid, kind = f[:-4].rsplit("_", 1)
        t_still, t_flow = SPEED[KIND.get(fluid, "default")]
        src = apply_alpha(first_frame(Image.open(os.path.join(DIR, f)).convert("RGBA")), ALPHA.get(fluid, 255))
        if kind == "still":
            save(os.path.join(DIR, f), still_frames(src), t_still)
        elif kind == "flow":
            save(os.path.join(DIR, f), flow_frames(src), t_flow)
    print(len(names), "textures animées")


if __name__ == "__main__":
    main()
