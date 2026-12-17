#!/usr/bin/env python3
"""Textures 16×16 de la chaudière de démarrage (fuel_boiler_{front,front_on,side,top}).

Même palette que les machines MK1 (cadre acier sombre, rivets clairs), cuve en cuivre, foyer en façade.
    python3 tools/boiler_textures.py
"""
import os
from PIL import Image

OUT = os.path.join(os.path.dirname(__file__), "..", "src/main/resources/assets/newreactors/textures/blocks")
C = {
    "o": 0x222929, "f": 0x737f79, "d": 0x394443, "p": 0x4c5755, "r": 0xa5aba0, "q": 0x596461,
    "k": 0x30383a, "g": 0x737f79, "x": 0x343d42,
    "c": 0xc87533, "C": 0xe8a35c, "n": 0x8a4a22, "w": 0xdce0d4, "l": 0x50c878,
    "1": 0x98402a, "2": 0xd65c26, "3": 0xfa8d2c, "4": 0xffc055, "5": 0xffe5a0,
}

def base(top_stripe=None):
    rows = ["oooooooooooooooo", "offfffffffffffdo"]
    if top_stripe:
        rows[1] = "of" + top_stripe * 12 + "do"
    rows.append("ofrppppppppppr" + "do")
    for _ in range(10):
        rows.append("ofpppppppppppp" + "do")
    rows.append("ofrppppppppppr" + "do")
    rows.append("oddddddddddddddo")
    rows.append("oooooooooooooooo")
    return [list(r) for r in rows]


def paint(g, x, y, s):
    for i, ch in enumerate(s):
        if ch != ".":
            g[y][x + i] = ch


def save(g, name):
    img = Image.new("RGBA", (16, 16))
    for y, row in enumerate(g):
        for x, ch in enumerate(row):
            v = C[ch]
            img.putpixel((x, y), ((v >> 16) & 255, (v >> 8) & 255, v & 255, 255))
    img.save(os.path.join(OUT, name + ".png"))


def front(on):
    g = base()
    # cuve cuivre + manomètre
    paint(g, 2, 3, "nccccccccccn")
    paint(g, 2, 4, "cCCC.www.CCc")
    paint(g, 2, 5, "ccc.wwkww.cc")
    paint(g, 2, 6, "nccc.www.ccn")
    for x in (6, 7, 8):
        g[4][x] = "w"
    g[5][6], g[5][7], g[5][8] = "w", "k", "w"
    paint(g, 2, 3, "nccccccccccn")
    # porte du foyer
    paint(g, 3, 7, "qqqqqqqqqq")
    fire = ["k1k2k1k2", "23432343", "34543454", "22222222"] if on else ["kkkkkkkk"] * 4
    for j in range(4):
        row = "q" + fire[j] + "q"
        paint(g, 3, 8 + j, row[:10] if len(row) >= 10 else row + "q")
    for x in (5, 8, 11):  # barreaux de grille
        for y in range(8, 12):
            if not on or y == 8:
                g[y][x] = "g"
    paint(g, 3, 12, "qqqqqqqqqq")
    if on:
        g[13][7], g[13][8] = "l", "l"
    return g


def side():
    g = base()
    for y in (4, 10):
        paint(g, 2, y, "nccccccccccn")
        paint(g, 2, y + 1, "cCCCCCCCCCCc")
        paint(g, 2, y + 2, "nccccccccccn")
    for x in (3, 7, 11):
        g[5][x + 1] = "r"
        g[11][x + 1] = "r"
    return g


def top():
    g = base(top_stripe="l")
    paint(g, 5, 5, ".nccn.")
    paint(g, 4, 6, "ncCCcn")
    paint(g, 4, 7, "cCxxCc")
    paint(g, 4, 8, "cCxxCc")
    paint(g, 4, 9, "ncccnn")
    paint(g, 5, 10, ".nn..")
    paint(g, 11, 4, "ww")
    paint(g, 11, 5, "kk")
    return g


if __name__ == "__main__":
    save(front(False), "fuel_boiler_front")
    save(front(True), "fuel_boiler_front_on")
    save(side(), "fuel_boiler_side")
    save(top(), "fuel_boiler_top")
    print("ok")
