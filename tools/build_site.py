#!/usr/bin/env python3
"""Génère les données du site statique `site/` à partir des sources du mod.

Usage :  python tools/build_site.py [--no-render] [--no-bundle] [--offline]

Étapes :
  1. noms FR/EN (lang), registre (init/Mod*.java), recettes (ModRecipes.java) -> site/data/recipes.json
  2. modèles / blockstates JSON résolus (parents intégrés), textures du mod -> atlas
  3. textures vanilla (jar 1.10.2 téléchargé dans tools/.cache, jamais commité ; seuls les dérivés recolorés le sont) et lingots / poudres recolorés
     comme `VanillaItemPalettes` -> atlas vanilla (site/data/vanilla.js, commité pour GitHub Pages)
  4. manuel FR/EN, index des objets, règles de gabarit des réacteurs
  5. (optionnel) bundle three.js avec esbuild, rendu des icônes et captures avec Playwright (tools/render_site.js)

Sortie : site/data/data.js (+ JSON séparés). Les données sont aussi embarquées en JS pour fonctionner en file://.
"""
import base64
import glob
import hashlib
import io
import json
import math
import os
import re
import shutil
import subprocess
import sys
import urllib.request
import zipfile

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "src/main/resources/assets/newreactors")
JAVA = os.path.join(ROOT, "src/main/java/com/newreactors")
SITE = os.path.join(ROOT, "site")
CACHE = os.path.join(ROOT, "tools/.cache")
MODID = "newreactors"
JAR_URL = "https://piston-data.mojang.com/v1/objects/dc8e75ac7274ff6af462b0dcec43c307de668e40/client.jar"
JAR_SHA1 = "dc8e75ac7274ff6af462b0dcec43c307de668e40"
JAR_NAMES = [
    os.path.expanduser("~/.gradle/caches/minecraft/net/minecraft/minecraft/1.10.2/minecraft-1.10.2.jar"),
    os.path.join(CACHE, "minecraft-1.10.2.jar"),
]


def read(p):
    with open(p, encoding="utf8") as f:
        return f.read()


def jload(p):
    with open(p, encoding="utf8") as f:
        return json.load(f)


def jdump(p, o):
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, "w", encoding="utf8", newline="\n") as f:
        json.dump(o, f, ensure_ascii=False, separators=(",", ":"))


# ------------------------------------------------------------------ jar vanilla
def find_jar(offline):
    for p in JAR_NAMES:
        if os.path.exists(p):
            return p
    if offline:
        return None
    os.makedirs(CACHE, exist_ok=True)
    dst = JAR_NAMES[1]
    try:
        print("  téléchargement du jar Minecraft 1.10.2 (cache local, non commité)…")
        urllib.request.urlretrieve(JAR_URL, dst)
        if hashlib.sha1(open(dst, "rb").read()).hexdigest() != JAR_SHA1:
            os.remove(dst)
            return None
        return dst
    except Exception as e:  # réseau absent : repli sur les PNG du mod
        print("  jar indisponible (%s) : repli sur les PNG du mod" % e)
        return None


# ------------------------------------------------------------------ lang / registre
def parse_lang(path):
    out = {}
    for line in read(path).splitlines():
        if "=" in line and not line.startswith("#"):
            k, v = line.split("=", 1)
            out[k.strip()] = v.strip()
    return out


def parse_registry():
    """CONSTANTE -> id de registre, pour chaque classe Mod*."""
    reg = {}
    for f in glob.glob(os.path.join(JAVA, "init/Mod*.java")):
        cls = os.path.basename(f)[:-5]
        src = read(f)
        for m in re.finditer(r"\b([A-Z][A-Z0-9_]+)\s*=\s*([^;]*?);", src, re.S):
            q = re.search(r'"([a-z0-9_]+)"', m.group(2))
            if q:
                reg[(cls, m.group(1))] = q.group(1)
    return reg


def const_id(reg, cls, name):
    if (cls, name) in reg:
        return reg[(cls, name)]
    for (c, n), v in reg.items():
        if n == name and c in ("ModItems", "ModBlocks", "ModReactors", "ModTransport"):
            return v
    return name.lower()


def parse_oredict():
    ores = {}
    for f in glob.glob(os.path.join(JAVA, "init/Mod*.java")):
        for m in re.finditer(r'registerOre\("(\w+)",\s*([A-Z0-9_]+)\)', read(f)):
            ores.setdefault(m.group(1), []).append(m.group(2))
    return ores


VANILLA_ORES = {
    "ingotIron": "minecraft:iron_ingot", "ingotGold": "minecraft:gold_ingot",
    "gemQuartz": "minecraft:quartz", "dustRedstone": "minecraft:redstone", "blockGlass": "minecraft:glass",
}

# nom FR / EN des objets vanilla utilisés (pas de fichier lang vanilla exploitable pour le FR)
VANILLA_NAMES = {
    "minecraft:iron_ingot": ("Lingot de fer", "Iron Ingot"), "minecraft:gold_ingot": ("Lingot d'or", "Gold Ingot"),
    "minecraft:quartz": ("Quartz du Nether", "Nether Quartz"), "minecraft:redstone": ("Poudre de redstone", "Redstone"),
    "minecraft:glass": ("Verre", "Glass"), "minecraft:glass_pane": ("Vitre", "Glass Pane"),
    "minecraft:iron_bars": ("Barreaux de fer", "Iron Bars"), "minecraft:hopper": ("Entonnoir", "Hopper"),
    "minecraft:piston": ("Piston", "Piston"), "minecraft:sticky_piston": ("Piston collant", "Sticky Piston"),
    "minecraft:cauldron": ("Chaudron", "Cauldron"), "minecraft:brewing_stand": ("Alambic", "Brewing Stand"),
    "minecraft:furnace": ("Four", "Furnace"), "minecraft:sand": ("Sable", "Sand"), "minecraft:gravel": ("Gravier", "Gravel"),
    "minecraft:wool@4": ("Laine jaune", "Yellow Wool"), "minecraft:wool": ("Laine", "Wool"),
    "minecraft:water_bucket": ("Seau d'eau", "Water Bucket"), "minecraft:bucket": ("Seau", "Bucket"),
    "minecraft:coal": ("Charbon", "Coal"), "minecraft:coal@1": ("Charbon de bois", "Charcoal"),
    "minecraft:book": ("Livre", "Book"), "minecraft:paper": ("Papier", "Paper"), "minecraft:sugar": ("Sucre", "Sugar"),
    "minecraft:waterlily": ("Nénuphar", "Lily Pad"), "minecraft:crafting_table": ("Établi", "Crafting Table"),
}

# icône des objets vanilla : flat = sprite 16x16, cube = bloc (top / front / side)
VANILLA_ICONS = {
    "minecraft:iron_ingot": {"flat": "minecraft:items/iron_ingot"},
    "minecraft:gold_ingot": {"flat": "minecraft:items/gold_ingot"},
    "minecraft:quartz": {"flat": "minecraft:items/quartz"},
    "minecraft:redstone": {"flat": "minecraft:items/redstone_dust"},
    "minecraft:glass": {"cube": {"all": "minecraft:blocks/glass"}},
    "minecraft:glass_pane": {"flat": "minecraft:blocks/glass"},
    "minecraft:iron_bars": {"flat": "minecraft:blocks/iron_bars"},
    "minecraft:hopper": {"flat": "minecraft:items/hopper"},
    "minecraft:piston": {"cube": {"top": "minecraft:blocks/piston_top_normal", "side": "minecraft:blocks/piston_side", "front": "minecraft:blocks/piston_side"}},
    "minecraft:sticky_piston": {"cube": {"top": "minecraft:blocks/piston_top_sticky", "side": "minecraft:blocks/piston_side", "front": "minecraft:blocks/piston_side"}},
    "minecraft:cauldron": {"flat": "minecraft:items/cauldron"},
    "minecraft:brewing_stand": {"flat": "minecraft:items/brewing_stand"},
    "minecraft:furnace": {"cube": {"top": "minecraft:blocks/furnace_top", "side": "minecraft:blocks/furnace_side", "front": "minecraft:blocks/furnace_front_off"}},
    "minecraft:sand": {"cube": {"all": "minecraft:blocks/sand"}},
    "minecraft:gravel": {"cube": {"all": "minecraft:blocks/gravel"}},
    "minecraft:wool": {"cube": {"all": "minecraft:blocks/wool_colored_white"}},
    "minecraft:wool@4": {"cube": {"all": "minecraft:blocks/wool_colored_yellow"}},
    "minecraft:water_bucket": {"flat": "minecraft:items/bucket_water"},
    "minecraft:bucket": {"flat": "minecraft:items/bucket_empty"},
    "minecraft:coal": {"flat": "minecraft:items/coal"},
    "minecraft:coal@1": {"flat": "minecraft:items/charcoal"},
    "minecraft:book": {"flat": "minecraft:items/book_normal"},
    "minecraft:paper": {"flat": "minecraft:items/paper"},
    "minecraft:sugar": {"flat": "minecraft:items/sugar"},
    "minecraft:waterlily": {"flat": "minecraft:blocks/waterlily"},
    "minecraft:crafting_table": {"cube": {"top": "minecraft:blocks/crafting_table_top", "side": "minecraft:blocks/crafting_table_side", "front": "minecraft:blocks/crafting_table_front"}},
}


# ------------------------------------------------------------------ recettes (ModRecipes.java)
def split_args(s):
    """Découpe une liste d'arguments Java au premier niveau (parenthèses, guillemets, apostrophes)."""
    out, depth, cur, i = [], 0, "", 0
    while i < len(s):
        c = s[i]
        if c == '"':
            j = i + 1
            while s[j] != '"':
                j += 2 if s[j] == "\\" else 1
            cur += s[i:j + 1]
            i = j + 1
            continue
        if c == "'":
            j = s.index("'", i + 1)
            cur += s[i:j + 1]
            i = j + 1
            continue
        if c == "(":
            depth += 1
        elif c == ")":
            depth -= 1
        if c == "," and depth == 0:
            out.append(cur.strip())
            cur = ""
        else:
            cur += c
        i += 1
    if cur.strip():
        out.append(cur.strip())
    return out


def find_calls(src, head):
    """Contenu (entre parenthèses) de chaque appel `head(`…`)` rencontré, dans l'ordre."""
    res, pos = [], 0
    while True:
        i = src.find(head, pos)
        if i < 0:
            return res
        j = i + len(head)
        depth, k = 1, j
        while depth:
            c = src[k]
            if c == '"':
                k += 1
                while src[k] != '"':
                    k += 2 if src[k] == "\\" else 1
            elif c == "'":
                k = src.index("'", k + 1)
            elif c == "(":
                depth += 1
            elif c == ")":
                depth -= 1
            k += 1
        res.append((i, src[j:k - 1]))
        pos = k


class RecipeParser:
    def __init__(self, reg, ores):
        self.reg = reg
        self.ores = ores
        self.env = {}
        self.vars = {}

    def ref(self, expr):
        """-> {'id': 'ns:name', 'meta': m} ou {'ore': 'name'}"""
        e = expr.strip()
        if e in self.env:
            return self.env[e]
        if e in self.vars:
            return self.vars[e]
        if e.startswith('"'):
            return {"ore": e.strip('"')}
        m = re.match(r"new\s+ItemStack\((.*)\)$", e, re.S)
        if m:
            a = split_args(m.group(1))
            r = dict(self.ref(a[0]))
            r["n"] = int(a[1]) if len(a) > 1 else 1
            if len(a) > 2:
                r["meta"] = -1 if "WILDCARD" in a[2] else int(a[2])
            return r
        m = re.match(r"(?:com\.newreactors\.init\.|net\.minecraft\.init\.)?(Mod\w+|Blocks|Items)\.([A-Z0-9_]+)$", e)
        if m:
            cls, name = m.groups()
            if cls in ("Blocks", "Items"):
                return {"id": "minecraft:" + name.lower()}
            return {"id": MODID + ":" + const_id(self.reg, cls, name)}
        raise ValueError("expression Java non gérée : " + e)

    def parse(self, src):
        recipes = []
        for m in re.finditer(r"ItemStack (\w+) = (new ItemStack\([^;]*\));", src):
            self.vars[m.group(1)] = self.ref(m.group(2))
        # machines : boucle sur MachineType, une recette par palier
        comp = {}
        for m in re.finditer(r"case (\w+): return ([^;]+);", src):
            comp[m.group(1)] = m.group(2).strip()
        types = [(m.group(1), m.group(2)) for m in re.finditer(r'^\s*([A-Z_]+)\("(\w+)",\s*\d+\)', read(os.path.join(JAVA, "sim/chem/MachineType.java")), re.M)]
        body = re.search(r"private static void registerMachines\(\) \{(.*?)\n    \}", src, re.S).group(1)
        calls = [a for _, a in find_calls(body, "new ShapedOreRecipe(")]
        for tname, tid in types:
            for tier, a in zip(("mk1", "mk2", "mk3"), calls):
                self.env = {"c": self.ref(comp[tname]) if tname in comp else {"ore": "ingotSteel"},
                            'machine(type, "%s")' % tier: {"id": "%s:%s_%s" % (MODID, tid, tier)}}
                recipes.append(self.shaped(split_args(a)))
        self.env = {}
        rest = re.sub(r"private static void registerMachines\(\) \{.*?\n    \}", "", src, flags=re.S)
        # tout appel d'ajout de recette, dans l'ordre du fichier
        events = []
        for head, kind in (("GameRegistry.addRecipe(new ShapedOreRecipe(", "shaped"),
                           ("GameRegistry.addRecipe(new ShapelessOreRecipe(", "shapeless"),
                           ("GameRegistry.addRecipe(new FuelAssemblyRecipe(", "shapeless"),
                           ("GameRegistry.addSmelting(", "smelting")):
            for pos, a in find_calls(rest, head):
                events.append((pos, kind, a))
        # variables locales `Object n = "ingotX", t = "ingotY";` : valables seulement dans leur méthode
        spans = []
        for mm in re.finditer(r"private static void \w+\(\) \{(.*?)\n    \}", rest, re.S):
            lv = {}
            for dm in re.finditer(r"Object ([^;=]+=[^;]+);", mm.group(1)):
                for part in split_args(dm.group(1)):
                    k, _, v = part.partition("=")
                    if v.strip().startswith('"'):
                        lv[k.strip()] = {"ore": v.strip().strip('"')}
            if lv:
                spans.append((mm.start(), mm.end(), lv))
        base_vars = dict(self.vars)
        for pos, kind, a in sorted(events):
            self.vars = dict(base_vars)
            for s0, s1, lv in spans:
                if s0 <= pos < s1:
                    self.vars.update(lv)
            args = split_args(a)
            if kind == "shaped":
                recipes.append(self.shaped(args))
            elif kind == "shapeless":
                recipes.append({"type": "shapeless", "out": self.ref(args[0]), "in": [self.ref(x) for x in args[1:]]})
            else:
                recipes.append({"type": "smelting", "out": self.ref(args[1]), "in": [self.ref(args[0])]})
        return recipes

    def shaped(self, args):
        out = self.ref(args[0])
        rows, i = [], 1
        while args[i].startswith('"'):
            rows.append(args[i].strip('"'))
            i += 1
        key = {}
        while i + 1 < len(args):
            key[args[i].strip("'")] = self.ref(args[i + 1])
            i += 2
        return {"type": "shaped", "out": out, "rows": rows, "key": key}


def to_grid(r):
    """Recette -> grille 3x3 (cases = None ou ingrédient)."""
    if r["type"] == "shaped":
        rows = r["rows"]
        w = max(len(x) for x in rows)
        cells = [None] * 9
        for y, row in enumerate(rows):
            for x, ch in enumerate(row.ljust(w)):
                if ch != " ":
                    cells[y * 3 + x] = r["key"][ch]
        return cells
    if r["type"] == "shapeless":
        cells = [None] * 9
        for i, ing in enumerate(r["in"]):
            cells[i] = ing
        return cells
    return [None, None, None, None, r["in"][0], None, None, None, None]


# ------------------------------------------------------------------ modèles
BUILTIN = {}


def _cube(faces):
    return [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": {d: {"texture": "#" + t} for d, t in faces.items()}}]


BUILTIN["block/block"] = {"textures": {}, "elements": []}
BUILTIN["block/cube_all"] = {"textures": {}, "elements": _cube({d: "all" for d in ("down", "up", "north", "south", "west", "east")})}
BUILTIN["block/cube_column"] = {"textures": {}, "elements": _cube({"down": "end", "up": "end", "north": "side", "south": "side", "west": "side", "east": "side"})}
BUILTIN["block/orientable"] = {"textures": {}, "elements": _cube({"down": "top", "up": "top", "north": "front", "south": "side", "west": "side", "east": "side"})}
BUILTIN["block/cube"] = {"textures": {}, "elements": _cube({d: d for d in ("down", "up", "north", "south", "west", "east")})}
BUILTIN["block/cube_bottom_top"] = {"textures": {}, "elements": _cube({"down": "bottom", "up": "top", "north": "side", "south": "side", "west": "side", "east": "side"})}
BUILTIN["item/generated"] = {"textures": {}, "elements": [], "generated": True}


def resolve_model(ref, cache, mods):
    """ref : 'newreactors:crusher_mk1', 'newreactors:block/x', 'block/orientable' -> modèle aplati."""
    if ref in cache:
        return cache[ref]
    name = ref.split(":", 1)[1] if ref.startswith(MODID + ":") else ref
    if name in BUILTIN:
        cache[ref] = BUILTIN[name]
        return cache[ref]
    path = os.path.join(RES, "models", name if "/" in name else "block/" + name) + ".json"
    if not os.path.exists(path):
        path2 = os.path.join(RES, "models/item", name) + ".json"
        path = path2 if os.path.exists(path2) else path
    d = jload(path)
    parent = {"textures": {}, "elements": []}
    if d.get("parent"):
        parent = resolve_model(d["parent"], cache, mods)
    tex = dict(parent["textures"])
    tex.update(d.get("textures", {}))
    out = {"textures": tex, "elements": d.get("elements", parent["elements"])}
    if parent.get("generated"):
        out["generated"] = True
    cache[ref] = out
    return out


def tex_ref(t):
    return t if ":" in t else "minecraft:" + t


def flatten_textures(tex):
    """Résout les références #cle -> chemin de texture."""
    out = {}
    for k, v in tex.items():
        seen = 0
        while v.startswith("#") and seen < 8:
            v = tex.get(v[1:], v)
            seen += 1
        out[k] = tex_ref(v) if not v.startswith("#") else v
    return out


# ------------------------------------------------------------------ recolor (port de VanillaItemPalettes.recolor)
def brightness(c):
    return max(c & 255, max((c >> 8) & 255, (c >> 16) & 255))


def recolor(img, palette, mask=None):
    """Port de VanillaItemPalettes.recolor ; mask : liste de bool alignée sur les pixels (sinon tout)."""
    px = list(img.convert("RGBA").getdata())
    vals = [brightness((p[2]) | (p[1] << 8) | (p[0] << 16)) for i, p in enumerate(px) if p[3] != 0 and (mask is None or mask[i])]
    mn, mx = (min(vals), max(vals)) if vals else (255, 0)
    rng = max(1, mx - mn)
    out = []
    for i, (r, g, b, a) in enumerate(px):
        if a == 0 or (mask is not None and not mask[i]):
            out.append((r, g, b, a))
            continue
        level = (brightness(b | (g << 8) | (r << 16)) - mn) * (len(palette) - 1)
        lo = level // rng
        hi = min(len(palette) - 1, lo + 1)
        w = level % rng
        col = []
        for shift in (16, 8, 0):
            x = (palette[lo] >> shift) & 255
            y = (palette[hi] >> shift) & 255
            col.append((x * (rng - w) + y * w + rng // 2) // rng)
        out.append((col[0], col[1], col[2], a))
    res = Image.new("RGBA", img.size)
    res.putdata(out)
    return res


def quantiles(img, n):
    """Port de VanillaItemPalettes.quantiles : n teintes de la 1re image, triées par luminosité."""
    w = img.size[0]
    c = [(p[0] << 16) | (p[1] << 8) | p[2] for p in img.convert("RGBA").crop((0, 0, w, w)).getdata() if p[3] != 0]
    if not c:
        c = [0x808080]
    c.sort(key=brightness)  # tri stable, comme List.sort de Java
    return [c[int(math.floor((0.05 + 0.9 * i / (n - 1)) * (len(c) - 1) + 0.5))] for i in range(n)]


def parse_buckets():
    """(fluides, gaz, volutes) lus dans VanillaItemPalettes.java : seaux = seau d'eau vanilla recoloré."""
    src = read(os.path.join(JAVA, "client/VanillaItemPalettes.java"))
    m = re.search(r"for \(String fluid : new String\[\] \{(.*?)\}\)", src, re.S)
    fluids = re.findall(r'"(\w+)"', m.group(1)) if m else []
    g = re.search(r"GASES = .*?asList\((.*?)\)\);", src, re.S)
    gases = set(re.findall(r'"(\w+)"', g.group(1))) if g else set()
    w = re.search(r"WISPS = \{(.*?)\};", src, re.S)
    wisps = [tuple(int(x) for x in t) for t in re.findall(r"\{(\d+),\s*(\d+),\s*(\d+)\}", w.group(1))] if w else []
    return fluids, gases, wisps


def bucket_sprite(water, empty, still, gas, wisps):
    """Port de BucketSprite.load : pixels d'eau (différents du seau vide) recolorés par 5 quantiles du fluide."""
    water, empty = water.convert("RGBA"), empty.convert("RGBA")
    size = water.size[0]
    px, base = list(water.getdata()), list(empty.getdata())
    mask = [px[i] != base[i] and px[i][3] != 0 for i in range(len(px))]
    palette = quantiles(still, 5)
    if gas:
        for i in range((size * 7 // 16) * size, len(px)):
            if mask[i]:
                px[i], mask[i] = base[i], False
    tmp = Image.new("RGBA", water.size)
    tmp.putdata(px)
    out = list(recolor(tmp, palette, mask).getdata())
    if gas:
        k = size // 16
        for x, y, a in wisps:
            for dy in range(k):
                for dx in range(k):
                    i = (y * k + dy) * size + x * k + dx
                    if out[i][3] == 0:
                        out[i] = ((palette[3] >> 16) & 255, (palette[3] >> 8) & 255, palette[3] & 255, a)
    res = Image.new("RGBA", water.size)
    res.putdata(out)
    return res


def parse_palettes():
    src = read(os.path.join(JAVA, "client/VanillaItemPalettes.java"))
    res = {}
    for m in re.finditer(r'\b(ingot|dust)\("(\w+)",\s*([^)]*)\)', src):
        kind, name, cols = m.groups()
        pal = [int(x, 16) for x in re.findall(r"0x([0-9A-Fa-f]+)", cols)]
        if kind == "ingot":
            res[name + "_ingot"] = ("iron_ingot", pal)
        else:
            res[name] = ("redstone_dust", pal)
    return res


# ------------------------------------------------------------------ atlas
def pack_atlas(images, width=512):
    """images : {clé: PIL.Image RGBA}  ->  (Image atlas, {clé: [x,y,w,h]}) par étagères, triées par hauteur."""
    keys = sorted(images, key=lambda k: (-images[k].height, k))
    x = y = shelf = 0
    rects = {}
    for k in keys:
        im = images[k]
        if x + im.width > width:
            x, y, shelf = 0, y + shelf, 0
        rects[k] = [x, y, im.width, im.height]
        x += im.width
        shelf = max(shelf, im.height)
    atlas = Image.new("RGBA", (width, max(1, y + shelf)), (0, 0, 0, 0))
    for k, (rx, ry, _, _) in rects.items():
        atlas.paste(images[k], (rx, ry))
    return atlas, rects


def png_b64(im):
    b = io.BytesIO()
    im.save(b, "PNG", optimize=True)
    return "data:image/png;base64," + base64.b64encode(b.getvalue()).decode()


# ------------------------------------------------------------------ principal
def categorize(i):
    if i.endswith("_ore"):
        return "ores"
    if re.search(r"(_ingot|_dust|_powder|raw_|crushed_|graphite|yellowcake|boron_carbide|corium|potassium|zircaloy_tube|sulfur)", i):
        return "materials"
    if re.search(r"(fuel_assembly|pellet|spent_fuel|vitrified|lead_cask|uo2|mox)", i):
        return "fuel"
    if i.endswith("_bucket"):
        return "buckets"
    if re.search(r"_mk[123]$", i) and not i.startswith(("reactor_", "turbine_")) and not re.search(r"_(blade)_", i) and not i.startswith(("turbine_blade",)):
        return "machines"
    if re.search(r"(reactor_|turbine_|steam_separator|pressurizer|condenser|cooling_tower|core_catcher)", i) and "blade" not in i:
        return "reactor"
    if re.search(r"(pipe|cable|drive_shaft|extractor|battery|alternator|substation|winding|bearing|insulator|shaft|blade|_tank$)", i):
        return "power"
    if re.search(r"(hazmat|geiger|dosimeter|filter|wrench|manual|shielding|concrete|lead_block|graphite_block|control_rod|nebrium_(pickaxe|axe|shovel|sword|hoe|helmet|chestplate|leggings|boots))", i):
        return "safety"
    return "other"


def fluid_color(f):
    """Couleur moyenne de la 1re image de la texture du fluide (jauges des process animés)."""
    from PIL import Image
    im = Image.open(os.path.join(RES, "textures/blocks/fluids/%s_still.png" % f)).convert("RGBA")
    w = im.size[0]
    px = [p for p in im.crop((0, 0, w, w)).getdata() if p[3] > 0]
    if not px:
        return "#888888"
    return "#%02x%02x%02x" % tuple(sum(p[k] for p in px) // len(px) for k in range(3))


def main():
    args = set(sys.argv[1:])
    offline = "--offline" in args
    os.makedirs(os.path.join(SITE, "data"), exist_ok=True)

    # 1. noms
    lang = {"fr": parse_lang(os.path.join(RES, "lang/fr_FR.lang")), "en": parse_lang(os.path.join(RES, "lang/en_US.lang"))}
    reg = parse_registry()
    ores = parse_oredict()

    def mod_name(i, lg):
        L = lang[lg]
        for k in ("tile", "item", "fluid"):
            key = "%s.%s.%s.name" % (k, MODID, i) if k != "fluid" else "fluid." + i
            if key in L:
                return L[key]
        return None

    # 2. catalogue des objets du mod
    item_ids = sorted(os.path.basename(p)[:-5] for p in glob.glob(os.path.join(RES, "models/item/*.json")))
    block_ids = {os.path.basename(p)[:-5] for p in glob.glob(os.path.join(RES, "blockstates/*.json"))}
    fluid_ids = sorted(os.path.basename(p)[:-10] for p in glob.glob(os.path.join(RES, "textures/blocks/fluids/*_still.png")))
    mcache, mods = {}, {}
    items = {}
    needed_tex = set()
    for i in item_ids:
        kind = "block" if i in block_ids else "item"
        e = {"id": MODID + ":" + i, "kind": kind, "cat": categorize(i),
             "fr": mod_name(i, "fr") or i, "en": mod_name(i, "en") or i}
        if kind == "block":
            bs = jload(os.path.join(RES, "blockstates", i + ".json"))
            e["blockstate"] = bs
            ij = jload(os.path.join(RES, "models/item", i + ".json"))
            if ij.get("parent", "").startswith(MODID + ":"):
                e["iconModel"] = ij["parent"].split(":", 1)[1].replace("block/", "", 1)
            elif ij.get("elements"):
                e["iconModel"] = "item/" + i
        else:
            m = resolve_model(MODID + ":item/" + i, mcache, mods) if False else None
            d = jload(os.path.join(RES, "models/item", i + ".json"))
            if d.get("parent", "").startswith(MODID + ":block/") or d.get("parent", "").startswith(MODID + ":"):
                e["kind"] = "block"
                e["model"] = d["parent"].split(":", 1)[1]
            else:
                e["tex"] = tex_ref(d.get("textures", {}).get("layer0", ""))
        items[e["id"]] = e
    for e in items.values():
        needed_tex.update([e["tex"]] if "tex" in e else [])

    # modèles de blocs référencés par les blockstates (et par les items-blocs)
    models = {}

    def add_model(name):
        if name in models:
            return
        mm = resolve_model(MODID + ":" + name, mcache, mods)
        tx = flatten_textures(mm["textures"])
        models[name] = {"t": tx, "e": mm["elements"]}
        needed_tex.update(v for v in tx.values() if not v.startswith("#"))

    blockstates = {}
    for e in items.values():
        if e["kind"] != "block":
            continue
        i = e["id"].split(":")[1]
        if "blockstate" in e:
            if e.get("iconModel"):
                add_model(e["iconModel"])
            bs = e.pop("blockstate")
            blockstates[i] = bs
            for v in (bs.get("variants") or {}).values():
                for vv in (v if isinstance(v, list) else [v]):
                    add_model(vv["model"].split(":")[-1])
            for part in bs.get("multipart", []):
                add_model(part["apply"]["model"].split(":")[-1])
        else:
            mname = e["model"]
            add_model(mname.replace("block/", "", 1) if mname.startswith("block/") else mname)
    # blocs fluides : pas de blockstate utile, ils restent des « fluides »
    for f in fluid_ids:
        key = MODID + ":" + f
        items[key] = {"id": key, "kind": "fluid", "cat": "fluids", "fr": mod_name(f, "fr") or f, "en": mod_name(f, "en") or f,
                      "tex": MODID + ":blocks/fluids/" + f + "_still", "color": fluid_color(f)}
        needed_tex.add(MODID + ":blocks/fluids/" + f + "_still")
        needed_tex.add(MODID + ":blocks/fluids/" + f + "_flow")
    # blocs « vivants » de la page 3D : ports etc. sont déjà dans les blockstates ; textures du réacteur
    for t in ("fuel_rod", "control_rod", "reactor_water", "reactor_steam"):
        needed_tex.add("%s:models/%s" % (MODID, t))
    for i in ("reactor_casing_mk%d_%s" % (k, p) for k in (1, 2, 3) for p in ("face", "corner")):
        pass

    # 3. recettes
    rp = RecipeParser(reg, ores)
    recipes = rp.parse(read(os.path.join(JAVA, "recipe/ModRecipes.java")))
    ore_map = {}
    for name, consts in ores.items():
        ids = []
        for c in consts:
            iid = MODID + ":" + const_id(reg, "ModItems" if ("ModItems", c) in reg else "ModBlocks", c)
            ids.append(iid)
        ore_map[name] = ids
    for k, v in VANILLA_ORES.items():
        ore_map[k] = [v]
    out_recipes = []
    vanilla_used = set()

    def key_of(r):
        if "ore" in r:
            return None
        meta = r.get("meta", 0)
        return r["id"] + ("@%d" % meta if meta > 0 else "")

    def norm(r):
        """Ingrédient -> {'alt': [ids], 'ore': nom?, 'n':..}"""
        if r is None:
            return None
        if "ore" in r:
            alts = ore_map.get(r["ore"], [])
            for a in alts:
                if a.startswith("minecraft:"):
                    vanilla_used.add(a)
            return {"ore": r["ore"], "alt": alts}
        k = key_of(r)
        if r["id"].startswith("minecraft:"):
            vanilla_used.add(k if k in VANILLA_ICONS else r["id"])
        return {"alt": [k if k in VANILLA_ICONS or r["id"].startswith(MODID) else r["id"]]}

    for r in recipes:
        o = r["out"]
        out_recipes.append({
            "type": r["type"], "out": {"id": key_of(o), "n": o.get("n", 1)},
            "grid": [norm(c) for c in to_grid(r)],
            "shapeless": r["type"] == "shapeless",
        })
    jdump(os.path.join(SITE, "data/recipes.json"), out_recipes)

    # objets vanilla référencés
    for vid in sorted(vanilla_used | {"minecraft:water_bucket", "minecraft:crafting_table"}):
        base = vid.split("@")[0]
        names = VANILLA_NAMES.get(vid) or VANILLA_NAMES.get(base) or (base.split(":")[1].replace("_", " ").title(),) * 2
        items[vid] = {"id": vid, "kind": "vanilla", "cat": "vanilla", "fr": names[0], "en": names[1],
                      "icon": VANILLA_ICONS.get(vid) or VANILLA_ICONS.get(base)}
        ic = items[vid]["icon"]
        if ic:
            needed_tex.update([ic["flat"]] if "flat" in ic else ic["cube"].values())
    # vanilla : crafting_table et water_bucket (manuel)
    # 4. textures -> atlas mod / atlas vanilla
    jar = find_jar(offline)
    zf = zipfile.ZipFile(jar) if jar else None
    palettes = parse_palettes()
    mod_imgs, van_imgs, meta = {}, {}, {}

    def load_tex(ref):
        ns, p = ref.split(":", 1)
        if ns == MODID:
            f = os.path.join(RES, "textures", p + ".png")
            if os.path.exists(f):
                return Image.open(f).convert("RGBA"), f
            return None, None
        if zf:
            try:
                return Image.open(io.BytesIO(zf.read("assets/minecraft/textures/%s.png" % p))).convert("RGBA"), "jar"
            except KeyError:
                return None, None
        return None, None

    for ref in sorted(needed_tex):
        if not ref or ref.startswith("#"):
            continue
        im, src = load_tex(ref)
        if im is None:
            continue
        # mcmeta : animation
        if src and src != "jar" and os.path.exists(src + ".mcmeta"):
            m = jload(src + ".mcmeta").get("animation", {})
            meta[ref] = {"ft": m.get("frametime", 1)}
        elif im.height > im.width and im.height % im.width == 0:
            meta[ref] = {"ft": 2}
        (van_imgs if ref.startswith("minecraft:") else mod_imgs)[ref] = im
    # lingots / poudres recolorés depuis le sprite vanilla (identique au jeu) ; sans jar : PNG du mod
    recolored = 0
    if zf:
        for name, (base, pal) in palettes.items():
            try:
                src_im = Image.open(io.BytesIO(zf.read("assets/minecraft/textures/items/%s.png" % base))).convert("RGBA")
            except KeyError:
                continue
            ref = "%s:items/%s" % (MODID, name)
            van_imgs[ref] = recolor(src_im, pal)
            recolored += 1
    # seaux du mod : seau d'eau vanilla recoloré par la texture du fluide (comme en jeu) ; sans jar : PNG du mod
    buckets = 0
    if zf:
        fluids, gases, wisps = parse_buckets()
        try:
            bw = Image.open(io.BytesIO(zf.read("assets/minecraft/textures/items/bucket_water.png")))
            be = Image.open(io.BytesIO(zf.read("assets/minecraft/textures/items/bucket_empty.png")))
        except KeyError:
            bw = be = None
        for fl in fluids if bw else []:
            f = os.path.join(RES, "textures/blocks/fluids/%s_still.png" % fl)
            if not os.path.exists(f):
                continue
            van_imgs["%s:items/%s_bucket" % (MODID, fl)] = bucket_sprite(bw, be, Image.open(f), fl in gases, wisps)
            buckets += 1
    atlas, rects = pack_atlas(mod_imgs)
    vatlas, vrects = pack_atlas(van_imgs) if van_imgs else (None, {})
    print("  textures : %d mod, %d vanilla/recolorées (%d lingots-poudres, %d seaux recolorés)" % (len(mod_imgs), len(van_imgs), recolored, buckets))

    # 5. manuel + règles
    manual = {}
    for lg, fn in (("fr", "fr_FR.json"), ("en", "en_US.json")):
        manual[lg] = jload(os.path.join(RES, "manual", fn))
    tiers = {}
    for m in re.finditer(r'(MK\d)\("(mk\d)",\s*(\d+),\s*([\d_]+),\s*([\d_]+)', read(os.path.join(JAVA, "sim/reactor/ReactorTier.java"))):
        tiers[m.group(2)] = {"maxDim": int(m.group(3)), "minRf": int(m.group(4).replace("_", "")), "maxRf": int(m.group(5).replace("_", ""))}
    rules = {"tiers": tiers, "topAux": {"mk2": "steam_separator", "mk3": "pressurizer"}, "coreCatcher": "mk3"}

    # index : où chaque objet apparaît dans le manuel (chapitre, page)
    appears = {}

    def note(i, cid, page):
        if i and i in items or (i and i.startswith("minecraft:")):
            lst = appears.setdefault(i, [])
            if [cid, page] not in lst:
                lst.append([cid, page])

    def strip(s):
        return re.sub(r"\*\d+$", "", s.split("|")[0])

    for c in manual["fr"]["chapters"]:
        page = 1
        for e in c["entries"]:
            if "pagebreak" in e:
                page += 1
            for i in e.get("items", []):
                note(strip(i), c["id"], page)
            if "recipe" in e:
                note(e["recipe"], c["id"], page)
            if "process" in e:
                p = e["process"]
                for i in p["in"] + p["out"] + [p["machine"]]:
                    note(strip(i), c["id"], page)

    data = {
        "items": items, "models": models, "blockstates": blockstates, "rects": rects, "meta": meta,
        "manual": manual, "rules": rules, "appears": appears,
        "lang": {lg: {k: v for k, v in lang[lg].items() if k.startswith("gui.") or k.startswith("fluid.")} for lg in lang},
        "icons": {k: v["icon"] for k, v in items.items() if v.get("icon")},
    }
    # GUI : maquettes
    gui_src = os.path.join(ROOT, "docs/gui/mockups")
    gui_dst = os.path.join(SITE, "img/gui")
    os.makedirs(gui_dst, exist_ok=True)
    gui = []
    for p in sorted(glob.glob(os.path.join(gui_src, "*.png"))):
        shutil.copy(p, gui_dst)
        gui.append(os.path.basename(p))
    data["gui"] = gui

    jdump(os.path.join(SITE, "data/items.json"), items)
    jdump(os.path.join(SITE, "data/models.json"), {"models": models, "blockstates": blockstates})
    jdump(os.path.join(SITE, "data/manual.fr.json"), manual["fr"])
    jdump(os.path.join(SITE, "data/manual.en.json"), manual["en"])
    jdump(os.path.join(SITE, "data/rules.json"), rules)
    atlas.save(os.path.join(SITE, "data/atlas.png"), optimize=True)
    with open(os.path.join(SITE, "data/data.js"), "w", encoding="utf8", newline="\n") as f:
        f.write("window.NR=" + json.dumps(data, ensure_ascii=False, separators=(",", ":")) + ";\n")
        f.write("window.NR.recipes=" + json.dumps(out_recipes, ensure_ascii=False, separators=(",", ":")) + ";\n")
        f.write("window.NR.atlas=" + json.dumps(png_b64(atlas)) + ";\n")
    with open(os.path.join(SITE, "data/vanilla.js"), "w", encoding="utf8", newline="\n") as f:
        if vatlas is not None:
            f.write("window.NRV={atlas:%s,rects:%s};\n" % (json.dumps(png_b64(vatlas)), json.dumps(vrects)))
        else:
            f.write("window.NRV=null;\n")
    print("  %d objets, %d blocs, %d modèles, %d recettes, %d apparitions" % (len(items), len(blockstates), len(models), len(out_recipes), len(appears)))

    # 6. bundle three.js + rendu
    if "--no-bundle" not in args:
        bundle()
    if "--no-render" not in args:
        render()


def bundle():
    node = shutil.which("node")
    if not node:
        print("  node absent : bundle ignoré (site/js/viewer.bundle.js conservé)")
        return
    ev = shutil.which("esbuild") or os.path.join(ROOT, "tools/node_modules/.bin/esbuild")
    if not os.path.exists(ev):
        print("  esbuild absent (cd tools && npm i) : bundle ignoré")
        return
    env = dict(os.environ, NODE_PATH=os.path.join(ROOT, "tools/node_modules"))
    subprocess.check_call([ev, os.path.join(SITE, "src/viewer.js"), "--bundle", "--minify", "--format=iife", "--global-name=NRViewer", "--log-level=warning",
                           "--outfile=" + os.path.join(SITE, "js/viewer.bundle.js")], env=env)


def render():
    node = shutil.which("node")
    script = os.path.join(ROOT, "tools/render_site.js")
    if not node or not os.path.exists(script):
        print("  rendu ignoré (node ou tools/render_site.js absent)")
        return
    subprocess.check_call([node, script])


if __name__ == "__main__":
    main()
