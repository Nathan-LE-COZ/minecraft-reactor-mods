#!/usr/bin/env python3
"""Port de sortie Nébrium : même coque que le port combustible usé (flèche vers le haut = sortie),
flèche et voyant recoloriés aux teintes du Nébrium appauvri (texture fluids/depleted_nebrium_still.png).
Le port d'entrée garde sa gemme rouge. Usage : python3 tools/nebrium_output_port_texture.py
"""
import colorsys
import os
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
B = os.path.join(HERE, "..", "src/main/resources/assets/newreactors/textures/blocks")


def palette(n=5):
    im = Image.open(os.path.join(B, "fluids/depleted_nebrium_still.png")).convert("RGBA").crop((0, 0, 16, 16))
    px = sorted((p[:3] for p in im.getdata() if p[3]), key=max)
    # un peu plus clair et saturé que le fluide pour rester lisible sur la coque
    out = []
    for i in range(n):
        r, g, b = px[round((0.05 + 0.9 * i / (n - 1)) * (len(px) - 1))]
        h, l, s = colorsys.rgb_to_hls(r / 255, g / 255, b / 255)
        r, g, b = colorsys.hls_to_rgb(h, min(1, 0.12 + l * 1.25), min(1, s * 1.2))
        out.append((round(r * 255), round(g * 255), round(b * 255)))
    return out


def is_accent(p):
    r, g, b, a = p
    if a == 0:
        return False
    h, l, s = colorsys.rgb_to_hls(r / 255, g / 255, b / 255)
    return s > 0.25 and 0.70 <= h <= 0.90  # violet du port combustible usé


def recolor(src, dst, pal):
    im = Image.open(src).convert("RGBA")
    pts = [(x, y) for y in range(im.height) for x in range(im.width) if is_accent(im.getpixel((x, y)))]
    lum = [max(im.getpixel(p)[:3]) for p in pts]
    lo, hi = min(lum), max(lum)
    for p, v in zip(pts, lum):
        k = round((v - lo) / max(1, hi - lo) * (len(pal) - 1))
        im.putpixel(p, pal[k] + (im.getpixel(p)[3],))
    im.save(dst)
    return len(pts)


def main():
    pal = palette()
    for t in ("", "_mk1", "_mk2", "_mk3"):
        n = recolor(os.path.join(B, "reactor_fuel_output_port%s.png" % t),
                    os.path.join(B, "reactor_nebrium_output_port%s.png" % t), pal)
        print("reactor_nebrium_output_port%s.png : %d px" % (t, n))


if __name__ == "__main__":
    main()
