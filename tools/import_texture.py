#!/usr/bin/env python3
"""Importe une image générée (ChatGPT, etc.) comme texture du mod, en vrai pixel art.

  python3 tools/import_texture.py image.png items/steel_ingot
  python3 tools/import_texture.py image.png blocks/uranium_ore
  python3 tools/import_texture.py image.png blocks/fluids/sulfuric_acid_still
  python3 tools/import_texture.py image.png models/armor/hazmat_layer_1 --size 64x32 --opaque
  python3 tools/import_texture.py verre.png blocks/reactor_glass --cutout

Étapes : fond uni retiré (items, si l'image n'a pas de transparence), recadrage sur le sujet (items),
réduction par « couleur majoritaire par case » (pas de flou), palette limitée (--colors, défaut 24).
Écrit src/main/resources/assets/newreactors/textures/<cible>.png et un aperçu ×16 dans build/texture_preview/.
"""
import argparse
import os
import sys

import numpy as np
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TEX = os.path.join(ROOT, "src", "main", "resources", "assets", "newreactors", "textures")


def remove_flat_background(img, tol=40):
    """Rend transparent le fond uni (couleur des coins) relié aux bords."""
    a = np.array(img.convert("RGBA")).astype(int)
    h, w = a.shape[:2]
    corners = np.array([a[0, 0, :3], a[0, w - 1, :3], a[h - 1, 0, :3], a[h - 1, w - 1, :3]])
    bg = np.median(corners, axis=0)
    close = (np.abs(a[:, :, :3] - bg).sum(axis=2) <= tol)
    # remplissage depuis les bords
    mask = np.zeros((h, w), bool)
    stack = [(y, x) for x in range(w) for y in (0, h - 1)] + [(y, x) for y in range(h) for x in (0, w - 1)]
    while stack:
        y, x = stack.pop()
        if mask[y, x] or not close[y, x]:
            continue
        mask[y, x] = True
        if y > 0: stack.append((y - 1, x))
        if y < h - 1: stack.append((y + 1, x))
        if x > 0: stack.append((y, x - 1))
        if x < w - 1: stack.append((y, x + 1))
    a[mask, 3] = 0
    return Image.fromarray(a.astype(np.uint8), "RGBA")


def crop_square(img):
    bbox = img.getchannel("A").point(lambda v: 255 if v > 32 else 0).getbbox()
    if not bbox:
        return img
    img = img.crop(bbox)
    side = max(img.size)
    out = Image.new("RGBA", (side, side), (0, 0, 0, 0))
    out.paste(img, ((side - img.width) // 2, (side - img.height) // 2))
    return out


def majority_downscale(img, w, h):
    """Chaque pixel de sortie = couleur la plus fréquente de sa case (pas de mélange de couleurs)."""
    k = max(1, round(min(img.width / w, img.height / h)))
    big = np.array(img.resize((w * k, h * k), Image.NEAREST))
    cells = big.reshape(h, k, w, k, 4).transpose(0, 2, 1, 3, 4).reshape(h, w, k * k, 4)
    out = np.zeros((h, w, 4), np.uint8)
    for y in range(h):
        for x in range(w):
            px = cells[y, x]
            px = np.where(px[:, 3:4] < 128, 0, px)  # semi-transparent → transparent
            px[:, :3] = (px[:, :3] // 8) * 8        # regroupe les teintes très proches
            vals, counts = np.unique(px, axis=0, return_counts=True)
            out[y, x] = vals[counts.argmax()]
    out[out[:, :, 3] < 128] = 0
    out[out[:, :, 3] >= 128, 3] = 255
    return Image.fromarray(out, "RGBA")


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("image")
    ap.add_argument("target", help="ex. items/steel_ingot, blocks/uranium_ore, blocks/fluids/x_still")
    ap.add_argument("--size", default="16", help="16 (défaut) ou LxH, ex. 64x32")
    ap.add_argument("--colors", type=int, default=24, help="palette max (0 = pas de réduction)")
    ap.add_argument("--opaque", action="store_true", help="garder le fond (blocs, fluides : automatique)")
    ap.add_argument("--cutout", action="store_true",
                    help="bloc avec trous (verre) : garde la transparence, alpha binaire 0/255 (rendu cutout)")
    args = ap.parse_args()

    w, h = (int(v) for v in (args.size.split("x") if "x" in args.size else (args.size, args.size)))
    target = args.target[:-4] if args.target.endswith(".png") else args.target
    is_item = target.startswith("items/")
    img = Image.open(args.image).convert("RGBA")

    if is_item and not args.opaque:
        if img.getchannel("A").getextrema()[0] == 255:  # pas de transparence : retirer le fond uni
            img = remove_flat_background(img)
        img = crop_square(img)
    out = majority_downscale(img, w, h)
    if args.cutout:
        out.putalpha(out.getchannel("A").point(lambda a: 255 if a >= 128 else 0))
    elif not is_item or args.opaque:
        out.putalpha(255)
    if args.colors:
        alpha = out.getchannel("A")
        q = out.convert("RGB").quantize(colors=args.colors, method=Image.MEDIANCUT).convert("RGBA")
        q.putalpha(alpha)
        out = q

    dest = os.path.join(TEX, target + ".png")
    if not os.path.isdir(os.path.dirname(dest)):
        sys.exit(f"Dossier inconnu : {os.path.dirname(dest)}")
    out.save(dest)
    prev = os.path.join(ROOT, "build", "texture_preview")
    os.makedirs(prev, exist_ok=True)
    out.resize((w * 16, h * 16), Image.NEAREST).save(os.path.join(prev, target.replace("/", "_") + ".png"))
    print(f"OK {os.path.relpath(dest, ROOT)} ({w}x{h}) ; aperçu build/texture_preview/")


if __name__ == "__main__":
    main()
