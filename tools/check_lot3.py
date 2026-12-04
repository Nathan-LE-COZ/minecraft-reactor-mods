#!/usr/bin/env python3
"""Contrôle automatique des textures du lot 3 (machines et blocs en colonne).

Usage : python3 tools/check_lot3.py [dossier]   (par défaut : textures/blocks du mod)
Lumière en haut à gauche permise (pas de test de symétrie pixel à pixel).
Code de sortie 1 si une règle de docs/DEMANDE_CHATGPT_TEXTURES_LOT3.md §2.2 est violée.
"""
import os
import sys

from PIL import Image

ROOT = os.path.join(os.path.dirname(__file__), "..", "src/main/resources/assets/newreactors/textures/blocks")
MACHINES = ["crusher", "leacher", "converter", "centrifuge", "sinter", "pool", "purex", "distiller", "mixer"]
TIERS = ["mk1", "mk2", "mk3"]
COLUMN = ["turbine_mk1", "turbine_mk2", "turbine_mk3", "condenser", "alternator_copper", "alternator_electrum",
          "alternator_superconductor", "substation", "battery", "creative_battery", "steam_separator",
          "pressurizer", "core_catcher"]
PORTS = ["reactor_water_port", "reactor_steam_port", "reactor_power_port", "reactor_access_port"]


def lum(p):
    return (p[0] * 299 + p[1] * 587 + p[2] * 114) // 1000


def check(path, kind):
    errs = []
    im = Image.open(path)
    if im.size != (16, 16):
        return [f"taille {im.size}"]
    im = im.convert("RGBA")
    px = [[im.getpixel((x, y)) for x in range(16)] for y in range(16)]
    if any(p[3] != 255 for row in px for p in row):
        errs.append("pixels non opaques")
    L = [[lum(p) for p in row] for row in px]
    # 2. détail centré : barycentre des pixels qui s'écartent de la carrosserie (mode du cadre)
    frame = [px[y][x] for y in range(16) for x in range(16) if x < 2 or x > 13 or y < 2 or y > 13]
    base = max(set(frame), key=frame.count)
    det = [(x, y) for y in range(2, 14) for x in range(2, 14)
           if sum(abs(px[y][x][i] - base[i]) for i in range(3)) > 60]
    if det:
        cx = sum(x for x, _ in det) / len(det)
        cy = sum(y for _, y in det) / len(det)
        if abs(cx - 7.5) > 1.0:
            errs.append(f"détail décentré en x (barycentre {cx:.1f}, attendu 7.5 ± 1)")
        if kind in ("top", "port") and abs(cy - 7.5) > 1.0:
            errs.append(f"détail décentré en y (barycentre {cy:.1f}, attendu 7.5 ± 1)")
    # 3. pas de « bloc noir » : au plus 45 % de pixels très sombres sur les faces avant et côtés
    dark = sum(1 for row in L for v in row if v < 45)
    if kind in ("front", "side") and dark > 0.45 * 256:
        errs.append(f"trop sombre ({dark * 100 // 256} % de pixels < 45)")
    # 4. contraste minimal (sinon texture plate)
    flat = max(max(r) for r in L) - min(min(r) for r in L)
    if flat < 60:
        errs.append(f"contraste trop faible ({flat})")
    return errs


def main():
    root = sys.argv[1] if len(sys.argv) > 1 else ROOT
    targets = [(f"{m}_{t}_{f}", f) for m in MACHINES for t in TIERS for f in ("front", "side", "top")]
    targets += [(f"{n}_{f}", f) for n in COLUMN for f in ("side", "top")]
    targets += [(p, "port") for p in PORTS]
    bad = 0
    for name, kind in targets:
        path = os.path.join(root, name + ".png")
        if not os.path.exists(path):
            print(f"MANQUANT  {name}")
            bad += 1
            continue
        errs = check(path, kind)
        if errs:
            bad += 1
            print(f"KO  {name}: " + " ; ".join(errs))
    print(f"{len(targets) - bad}/{len(targets)} OK")
    sys.exit(1 if bad else 0)


if __name__ == "__main__":
    main()
