#!/usr/bin/env python3
"""Importe en lot les images de textures_ia/ (nom du fichier = id de la texture) via import_texture.py.

  python3 tools/import_folder.py            # tout importer
  python3 tools/import_folder.py --dry-run  # voir sans écrire
Rapport : fichiers importés, inconnus (nom non reconnu), textures du mod encore sans image.
"""
import argparse
import glob
import os
import subprocess
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TEX = os.path.join(ROOT, "src", "main", "resources", "assets", "newreactors", "textures")
SRC = os.path.join(ROOT, "textures_ia")


def known():
    out = {}
    for f in glob.glob(os.path.join(TEX, "**", "*.png"), recursive=True):
        rel = os.path.relpath(f, TEX).replace(os.sep, "/")[:-4]
        if rel.startswith("gui/"):
            continue
        out[os.path.basename(rel)] = rel
    return out


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--dry-run", action="store_true")
    ap.add_argument("--colors", default="24")
    args = ap.parse_args()
    table = known()
    files = sorted(f for f in glob.glob(os.path.join(SRC, "**", "*.*"), recursive=True)
                   if f.lower().endswith((".png", ".webp", ".jpg", ".jpeg")))
    done, unknown = [], []
    for f in files:
        stem = os.path.splitext(os.path.basename(f))[0].strip().lower().replace(" ", "_")
        target = table.get(stem)
        if not target:
            unknown.append(os.path.relpath(f, ROOT))
            continue
        cmd = [sys.executable, os.path.join(ROOT, "tools", "import_texture.py"), f, target, "--colors", args.colors]
        if target.startswith("models/armor/"):
            cmd += ["--size", "64x32", "--opaque"]
        if not args.dry_run:
            subprocess.check_call(cmd, stdout=subprocess.DEVNULL)
        done.append(target)
    print(f"{'(simulation) ' if args.dry_run else ''}importées : {len(done)}")
    if unknown:
        print("nom non reconnu :", *unknown, sep="\n  ")
    missing = sorted(set(table.values()) - set(done))
    print(f"textures du mod sans image : {len(missing)}")


if __name__ == "__main__":
    main()
