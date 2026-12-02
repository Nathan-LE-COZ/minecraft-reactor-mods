"""Génère docs/TEXTURES_PROMPTS.md : un prompt d'image par texture du mod (hors GUI)."""
import os, sys, glob
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "tools"))
import importlib.util
spec = importlib.util.spec_from_file_location("gc", os.path.join(ROOT, "tools", "gen_content.py"))
gc = importlib.util.module_from_spec(spec); spec.loader.exec_module(gc)
TEX = os.path.join(ROOT, "src/main/resources/assets/newreactors/textures")

def hexc(c): return "#%02X%02X%02X" % tuple(c)
FR = {b[0]: b[2] for b in gc.BLOCKS}; FR.update({i[0]: i[2] for i in gc.ITEMS}); FR.update({f[0]: f[2] for f in gc.FLUIDS})
COL = {b[0]: b[3] for b in gc.BLOCKS}; COL.update({i[0]: i[3] for i in gc.ITEMS}); COL.update({f[0]: f[3] for f in gc.FLUIDS})

# ---------- minerais ----------
ORES = {
 "uranium_ore": "pitchblende (uraninite) inclusions: dense black-brown blobs with a faint sickly green-yellow rim and 2-3 tiny bright green specks (radioactive hint), NO glow",
 "zircon_ore": "small translucent zircon crystals, pale grey-violet with tiny white highlights, angular shards",
 "fluorite_ore": "cubic fluorite crystals, cyan-blue to light violet, little cubes with lighter top faces",
 "sulfur_ore": "bright lemon-yellow sulfur crusts and grains, slightly powdery, with darker ochre edges",
 "nickel_ore": "pentlandite veins: brassy pale bronze-grey metallic grains with darker grey outlines",
 "tin_ore": "cassiterite: pale silvery-white grains with light grey shadows, like vanilla iron ore pattern but cooler white",
 "chromium_ore": "chromite: dark steel-blue grains with small bright blue-grey metallic highlights",
 "silver_ore": "native silver flecks: very bright white-silver metallic grains with 1-pixel pure white highlights",
 "titanium_ore": "ilmenite: dark purple-black metallic grains with subtle violet-grey highlights",
 "baryte_ore": "baryte: chunky cream-white tabular crystals with light beige shading",
 "copper_ore": "copper ore: orange-brown copper grains with a few teal-green (malachite) pixels",
 "boron_ore": "borax: white chalky crystal clusters with very light blue-grey shading",
 "lead_ore": "galena: dark blue-grey cubic metallic grains with lighter grey highlights",
}
# ---------- blocs matériaux ----------
MATB = {
 "lead_block": "solid block of lead: dull blue-grey metal, 4 large bevelled plates (2x2), soft scratches, darker 1-pixel seams; like vanilla iron block but darker, bluish and matte",
 "shielding_block": "radiation shielding block: thick lead-lined steel panel, darker blue-grey frame 2 pixels wide with corner rivets, center plate with a small yellow-black radiation trefoil (5x5 pixels)",
 "baryte_concrete": "heavy baryte concrete: warm grey-beige concrete with scattered white and cream aggregate pebbles (1-2 px), subtle noise, NO frame",
 "graphite_block": "nuclear graphite moderator block: very dark matte charcoal-grey stacked bricks (2 rows) with a small round channel hole in the middle, faint lighter edges",
}
# ---------- machines ----------
MTYPE = {
 "crusher": "a heavy jaw crusher: two interlocking toothed steel rollers seen from the front behind a dark opening, a few green-grey rock fragments",
 "leacher": "a leaching vat: round tank window showing bubbling yellow-green acid solution, small pipe on top",
 "converter": "a fluorination column: vertical nickel-coloured pipe column with a small window showing pale green UF6 gas, two small valves",
 "centrifuge": "a gas centrifuge cascade: three tall thin vertical cylinders side by side with small blue status lights at the top",
 "sinter": "a sintering furnace: arched furnace mouth glowing orange-yellow with dark pellets on a tray, heat-darkened frame",
 "pool": "a spent-fuel pool: deep blue water window with a soft cyan Cherenkov glow and dark fuel rack grid inside",
 "purex": "a PUREX reprocessing unit: glass extraction column with three stacked liquid layers (pale yellow, green, purple), small pipes",
 "distiller": "a distiller: copper alembic flask with a coiled condensing tube going sideways, small drops",
 "mixer": "a chemical mixer: cylindrical tank window with a stirring paddle and swirling bluish liquid",
}
MTIER = {
 "mk1": ("MK1 (basic, experimental)", "rough rusty brown-orange steel casing, visible rivets, scratched paint, warm palette (#785A3C base)"),
 "mk2": ("MK2 (industrial)", "clean dark blue-grey steel casing, bolted panels, one yellow-black hazard stripe at the bottom, cool palette (#6E6E82 base)"),
 "mk3": ("MK3 (advanced, high-tech)", "bright silver-white polished casing, thin cyan glowing accent lines, rounded corners, clean palette (#9696AA base)"),
}
# ---------- réacteur / énergie ----------
REACT = {
 "reactor_casing": "reactor casing: thick dark grey steel armour plate, 1-pixel darker border, 4 corner bolts, subtle vertical brushed lines; must tile seamlessly when many are placed side by side (walls of a big multiblock)",
 "reactor_controller_mk1": "reactor controller MK1: rusty steel control panel with an old green CRT screen (small graph), 2 analog gauges and a big red SCRAM button, warm brown-grey palette",
 "reactor_controller_mk2": "reactor controller MK2: industrial blue-grey control panel with an amber screen, row of small indicator lights (green/yellow/red), red SCRAM button with yellow guard",
 "reactor_controller_mk3": "reactor controller MK3: modern silver-white control desk with a cyan touchscreen showing a core diagram, small status LEDs, red SCRAM button",
 "turbine_mk1": "steam turbine MK1: steel housing with a circular grille showing a fan of turbine blades, rusty-grey palette",
 "turbine_mk2": "steam turbine MK2: blue-grey steel housing with circular opening showing many curved blades, a small pressure gauge",
 "turbine_mk3": "steam turbine MK3: polished silver multi-stage turbine housing, circular window with dense titanium blades, thin cyan accents",
 "core_catcher": "core catcher: very thick refractory floor block, dark grey ceramic bricks with orange-brown heat stains, heavy steel frame",
 "steam_separator": "steam separator/dryer: steel vessel panel with chevron-shaped vanes (horizontal V lines) and white steam wisps, blue-grey steel",
 "pressurizer": "pressurizer: vertical high-pressure vessel seen from the side, purple-grey steel with a round pressure gauge and red heater band",
 "condenser": "condenser: heat exchanger panel with a grid of horizontal tube ends (small circles) and blue cooling water behind, teal-grey steel",
 "cooling_tower": "cooling tower wall: light grey weathered concrete with subtle vertical rain stains and faint horizontal formwork lines; must tile seamlessly (built as big walls)",
 "alternator_copper": "electric alternator with copper coil: steel housing with exposed orange copper windings (horizontal stripes) in the center",
 "alternator_electrum": "electric alternator with electrum coil: steel housing with exposed pale gold electrum windings, slight shine",
 "alternator_superconductor": "electric alternator with superconducting coil: steel housing with icy cyan windings, small frost pixels and a light blue glow",
 "substation": "electrical substation/transformer: dark steel box with 2 white ceramic insulators on top, orange copper bushings and a yellow high-voltage warning triangle",
}
# ---------- fluides ----------
FLU = {
 "uf6_natural": "uranium hexafluoride gas, natural: pale yellow-green translucent gas",
 "uf6_enriched": "uranium hexafluoride gas, enriched: slightly more saturated lime-green gas",
 "uf6_depleted": "uranium hexafluoride gas, depleted: dull greyish green gas",
 "sulfuric_acid": "sulfuric acid: oily dense yellow liquid",
 "hydrofluoric_acid": "hydrofluoric acid: very pale cyan almost clear liquid/vapour",
 "tbp_solvent": "TBP solvent: light amber, slightly oily organic liquid",
 "boric_acid": "boric acid solution: milky very light blue-white liquid",
 "demineralized_water": "demineralized water: clean bright blue water, clearer than vanilla water",
 "clean_steam": "clean steam: white-light grey puffy steam",
 "contaminated_steam": "contaminated radioactive steam: pale sickly green-white steam",
}
# ---------- items ----------
IT = {
 # minerais bruts / poudres
 "raw_uraninite": "a raw chunk of uraninite (pitchblende): black-brown lumpy rock with greenish-yellow crust spots",
 "raw_zircon": "a raw zircon chunk: cluster of pale violet-grey translucent crystals",
 "raw_lead": "a raw galena chunk: dark blue-grey cubic metallic rock",
 "fluorite_dust": "a small pile of cyan-blue fluorite powder",
 "sulfur_dust": "a small pile of bright yellow sulfur powder",
 "baryte_dust": "a small pile of cream-white baryte powder",
 "boron_dust": "a small pile of white-light grey boron (borax) powder",
 "graphite": "a small pile of black shiny graphite flakes/powder",
 "crushed_uraninite": "a small heap of crushed uraninite gravel: dark grey-green fragments",
 "yellowcake": "a small pile of bright yellow-orange yellowcake powder (U3O8)",
 "uo2_powder": "a small pile of dark charcoal-black uranium dioxide powder",
 "pu239_oxide_powder": "a small glass vial with olive-dark green plutonium oxide powder inside, yellow radiation label",
 "boron_carbide_powder": "a small pile of very dark grey-black boron carbide powder with a few shiny specks",
 "uo2_pellet": "a single uranium dioxide fuel pellet: small dark grey-black cylinder seen at 3/4 angle, matte ceramic",
 "mox_pellet": "a single MOX fuel pellet: small dark reddish-brown ceramic cylinder at 3/4 angle",
 "vitrified_waste": "a vitrified waste block: small dark green glass log with glossy highlights and a radiation symbol sticker",
 "corium": "a lump of corium: lava-like molten mass, black crust with glowing orange-yellow cracks",
 # lingots
 "zirconium_ingot": "an ingot of zirconium: pale grey metal with a faint blue tint",
 "zircaloy_ingot": "an ingot of zircaloy: light grey metal, slightly darker than zirconium",
 "steel_ingot": "an ingot of steel: neutral medium grey metal",
 "high_pressure_steel_ingot": "an ingot of high pressure steel: dark blue-grey dense steel with a stamped line",
 "alloy_steel_ingot": "an ingot of alloy steel: grey-blue metal with a slight violet tint",
 "titanium_ingot": "an ingot of titanium: bright light grey metal with subtle iridescent blue-violet edge",
 "inconel_ingot": "an ingot of Inconel superalloy: warm bronze-brown-grey metal",
 "electrum_ingot": "an ingot of electrum: pale gold-silver yellow metal, shiny",
 "boron_ingot": "an ingot of boron: dull dark brown-grey metalloid bar",
 "copper_ingot": "an ingot of copper: orange copper metal",
 "silver_ingot": "an ingot of silver: very bright white-silver metal",
 "nickel_ingot": "an ingot of nickel: pale warm grey-beige metal",
 "tin_ingot": "an ingot of tin: light whitish grey metal, matte",
 "chromium_ingot": "an ingot of chromium: bright bluish mirror-like metal",
 "lead_ingot": "an ingot of lead: dull dark blue-grey soft metal",
 "depleted_uranium_ingot": "an ingot of depleted uranium: dark grey-green metal, slightly oxidised",
 "reprocessed_uranium_ingot": "an ingot of reprocessed uranium: dark green-grey metal with a small yellow stamp",
 "zircaloy_tube": "an empty zircaloy fuel cladding tube: long thin light grey metal tube placed diagonally",
 # combustible
 "uo2_fuel_assembly": "a nuclear fuel assembly (UO2): square bundle of thin grey fuel rods held by spacer grids, drawn diagonally, metal top nozzle",
 "mox_fuel_assembly": "a MOX nuclear fuel assembly: same square rod bundle drawn diagonally but with reddish-brown rod tips and a purple stripe",
 "spent_fuel_hot": "a spent nuclear fuel assembly, HOT: rod bundle drawn diagonally, darkened, glowing orange-red heat and a faint blue Cherenkov edge",
 "spent_fuel_cooled": "a spent nuclear fuel assembly, cooled: rod bundle drawn diagonally, dull brownish-olive, no glow",
 "lead_cask_empty": "an empty lead waste cask: small heavy grey drum/barrel with open top and thick rim",
 "lead_cask_sealed": "a sealed lead waste cask: dark grey heavy drum with bolted lid and yellow radiation trefoil",
 # composants
 "control_rod_head": "a control rod head: black boron carbide rod cluster spider (star-shaped hub with thin black rods hanging)",
 "turbine_shaft": "a turbine shaft: long polished steel shaft placed diagonally with collars",
 "bearing_high_speed": "a high-speed ball bearing: steel ring seen from front with small balls visible",
 "turbine_blade_mk1": "a single turbine blade MK1: curved grey steel blade, slightly rusty",
 "turbine_blade_mk2": "a single turbine blade MK2: curved blue-grey alloy steel blade, clean",
 "turbine_blade_mk3": "a single turbine blade MK3: curved bright titanium blade with iridescent sheen",
 "alternator_coil_copper": "an alternator coil: spool wound with orange copper wire",
 "alternator_coil_electrum": "an alternator coil: spool wound with pale gold electrum wire",
 "alternator_coil_superconductor": "an alternator coil: spool wound with icy cyan superconducting tape, frost pixels",
 "transformer_winding": "a transformer winding: rectangular iron core with orange copper windings on both legs",
 "ceramic_insulator": "a ceramic insulator: white ribbed porcelain disc stack (high-voltage insulator)",
 "filter_hepa": "a HEPA filter cartridge: round white canister with pleated white filter visible, screw thread",
 "filter_iodine": "an iodine filter cartridge: round canister, violet band, black activated carbon visible",
 # outils
 "geiger_counter": "a Geiger counter: small dark grey handheld box with analog needle gauge and a probe on a cable",
 "dosimeter": "a personal dosimeter: small green-black badge/pen device with a tiny LCD screen",
 "reactor_wrench": "an engineer's wrench: yellow-handled steel wrench placed diagonally",
 "engineer_manual": "an engineer's manual: dark blue book with a small yellow radiation trefoil on the cover",
 "potassium_iodide": "potassium iodide tablets: small white blister pack with round white pills, red cross mark",
 "hazmat_helmet": "a yellow NRBC hazmat helmet with a full-face gas mask, clear visor and filter cartridge",
 "hazmat_chestplate": "a yellow NRBC hazmat suit jacket, rubbery, black zip",
 "hazmat_leggings": "yellow NRBC hazmat suit trousers, rubbery",
 "hazmat_boots": "black rubber NRBC boots with yellow cuffs",
}

GLOBAL = """You are a Minecraft texture artist. Make a single **Minecraft Java Edition 1.10 style pixel art** texture.

STRICT RULES:
- The final texture is **{W}×{H} pixels**. Draw it on a visible {W}×{H} grid: render the image at {SCALE} with every texture pixel as a perfectly square block of one flat colour ({CELL}).
- Hard pixel edges only: no anti-aliasing, no gradients inside a pixel, no blur, no text, no watermark, no border outside the texture.
- Vanilla Minecraft look: limited palette (8 to 16 colours), light from the TOP-LEFT, darker bottom-right shading, 1-pixel highlights.
- Readable at 16×16: one clear subject, strong silhouette, no tiny details that disappear.
"""

def bloc_prompt(desc, color, tile=True, extra=""):
    t = "It is a BLOCK face: fill the whole square, no transparency." + (" Make it **seamlessly tileable** (left/right and top/bottom edges must match)." if tile else "")
    return f"{desc}. Main colour around {hexc(color)}. {t} {extra}".strip()

def item_prompt(desc, color, extra=""):
    return (f"{desc}. Main colour around {hexc(color)}. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, "
            f"**transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), "
            f"1-pixel dark outline like vanilla items. {extra}").strip()

out = []
A = out.append
covered = set()
def entry(path, title, prompt, size="16×16", note=None):
    covered.add(path)
    A(f"#### `{path}` — {title}\n")
    A(f"- Taille : **{size}**" + (f" · {note}" if note else ""))
    target = path[len("textures/"):-4]
    A(f"- Import : `python3 tools/import_texture.py <image> {target}" + (" --size 64x32 --opaque" if size == "64×32" else "") + "`\n")
    A("```text\n" + prompt + "\n```\n")

A("""# Prompts textures — New Reactors (ChatGPT / générateur d'images)

Toutes les textures du mod : **{N} fichiers** (13 minerais, 4 blocs matériaux, 27 machines, 16 blocs réacteur/énergie,
20 textures de fluides, 73 items dont 10 seaux, 2 couches d'armure). Les GUI ne sont pas concernés : ils sont générés
par `tools/gui_layouts.py` (charte `docs/GUI_STYLE.md`).

## 0. Mode d'emploi

1. **Nouvelle conversation ChatGPT**, colle d'abord le *prompt de style* (§0.1) une seule fois.
2. Puis un prompt de texture à la fois (ou 3–4 de la même famille pour garder un style cohérent).
3. Télécharge l'image (ChatGPT sort du 1024×1024, pas du vrai 16×16 : c'est normal).
4. Convertis-la en vraie texture, au bon endroit :
   ```bash
   python3 tools/import_texture.py ~/Téléchargements/image.png items/steel_ingot
   ```
   Windows (PowerShell, depuis le dossier du repo) : `py tools/import_texture.py $HOME/Downloads/image.png items/steel_ingot`.
   Dépendances une fois : `pip install pillow numpy`.
   Le script retire le fond (items), recadre, réduit en 16×16 **sans flou** (couleur majoritaire par case),
   limite la palette (`--colors 24`) et écrit un aperçu ×16 dans `build/texture_preview/`.
5. Vérifie en jeu (F3+T recharge les textures). Si c'est flou ou décalé : redemande à ChatGPT
   « same image, but stricter 16×16 pixel grid, bigger flat pixels ».
6. `gen_content.py` **n'écrase jamais** une texture existante : tes textures restent en place.

Conseils :
- Familles à faire d'un coup pour la cohérence : 13 minerais (même pierre), 9 machines d'un même palier, lingots, poudres.
- Minerais : demande de **réutiliser exactement la même pierre** pour tous (garde la 1re image et dis « same stone background as before »).
- Machines : toutes les faces du bloc utilisent la même texture (modèle `cube_all`) → panneau lisible de tous côtés.
- Si ChatGPT refuse la transparence : fond magenta `#FF00FF` uni, le script le retire.

### 0.1 Prompt de style (à coller en premier)

```text
{G16}
Acknowledge these rules and wait for my texture requests. Each request gives the subject, the main colour and whether it is a block (opaque, tileable) or an item (transparent background).
```
""".replace("{G16}", GLOBAL.format(W=16, H=16, SCALE="1024×1024", CELL="64×64 screen pixels per texture pixel")))

A("## 1. Minerais (13) — `textures/blocks/`\n")
A("Base commune : pierre vanilla (gris #7F7F7F, taches gris foncé/clair), 4 à 6 amas de minerai de 2–4 pixels.\n")
for name, desc in ORES.items():
    entry(f"textures/blocks/{name}.png", FR[name],
          bloc_prompt(f"Minecraft ore block: vanilla-style grey stone background (like vanilla stone, #7F7F7F with light/dark speckles) with 4-6 small clusters of {desc}", COL[name]))

A("## 2. Blocs matériaux (4) — `textures/blocks/`\n")
for name, desc in MATB.items():
    entry(f"textures/blocks/{name}.png", FR[name], bloc_prompt(desc, COL[name]))

A("## 3. Machines du cycle combustible (9 types × 3 paliers = 27) — `textures/blocks/`\n")
A("Même cadre par palier, motif central propre au type. Fais les 9 MK1 d'affilée, puis MK2, puis MK3.\n")
A("| Palier | Style du boîtier |\n|---|---|")
for k, (t, s) in MTIER.items(): A(f"| {t} | {s} |")
A("")
for mid, mdesc in MTYPE.items():
    A(f"### 3.{list(MTYPE).index(mid)+1} {FR[mid+'_mk1'][:-4]}\n")
    for tier, (tname, tstyle) in MTIER.items():
        n = f"{mid}_{tier}"
        entry(f"textures/blocks/{n}.png", FR[n],
              bloc_prompt(f"Industrial machine block face, tier {tname}. Casing: {tstyle}. 2-pixel frame around the edge, center shows {mdesc}",
                          COL[n], tile=False, extra="Same frame on all machines of this tier."))

A("## 4. Réacteur, vapeur et électricité (16) — `textures/blocks/`\n")
for name, desc in REACT.items():
    tile = name in ("reactor_casing", "cooling_tower")
    entry(f"textures/blocks/{name}.png", FR[name], bloc_prompt(desc, COL[name], tile=tile))

A("## 5. Fluides (10 × 2 = 20) — `textures/blocks/fluids/`\n")
A("Pas de teinte appliquée par le code : la couleur est dans la texture. `_still` = surface au repos, `_flow` = écoulement.\n"
  "Textures statiques 16×16 (une animation 16×(16×N) + `.mcmeta` est possible plus tard).\n")
for name, desc in FLU.items():
    gas = [f for f in gc.FLUIDS if f[0] == name][0][4]
    kind = "gas (rises, puffy clouds, semi-transparent look but drawn opaque)" if gas else "liquid"
    entry(f"textures/blocks/fluids/{name}_still.png", FR[name] + " (repos)",
          bloc_prompt(f"Minecraft fluid texture, still surface of {desc}; {kind}; gentle wave/ripple pattern like vanilla water_still single frame", COL[name]))
    entry(f"textures/blocks/fluids/{name}_flow.png", FR[name] + " (écoulement)",
          bloc_prompt(f"Minecraft fluid texture, FLOWING {desc}; {kind}; diagonal streaks flowing downward like vanilla water_flow single frame", COL[name]))

GROUPS = [
 ("6. Minerais bruts, poudres, produits chimiques", ["raw_uraninite","raw_zircon","raw_lead","fluorite_dust","sulfur_dust","baryte_dust","boron_dust","graphite","crushed_uraninite","yellowcake","uo2_powder","pu239_oxide_powder","boron_carbide_powder","uo2_pellet","mox_pellet","vitrified_waste","corium"]),
 ("7. Lingots et tube", ["zirconium_ingot","zircaloy_ingot","steel_ingot","high_pressure_steel_ingot","alloy_steel_ingot","titanium_ingot","inconel_ingot","electrum_ingot","boron_ingot","copper_ingot","silver_ingot","nickel_ingot","tin_ingot","chromium_ingot","lead_ingot","depleted_uranium_ingot","reprocessed_uranium_ingot","zircaloy_tube"]),
 ("8. Combustible et déchets", ["uo2_fuel_assembly","mox_fuel_assembly","spent_fuel_hot","spent_fuel_cooled","lead_cask_empty","lead_cask_sealed"]),
 ("9. Composants", ["control_rod_head","turbine_shaft","bearing_high_speed","turbine_blade_mk1","turbine_blade_mk2","turbine_blade_mk3","alternator_coil_copper","alternator_coil_electrum","alternator_coil_superconductor","transformer_winding","ceramic_insulator","filter_hepa","filter_iodine"]),
 ("10. Outils, protection, manuel", ["geiger_counter","dosimeter","reactor_wrench","engineer_manual","potassium_iodide","hazmat_helmet","hazmat_chestplate","hazmat_leggings","hazmat_boots"]),
]
for title, names in GROUPS:
    A(f"## {title} — `textures/items/`\n")
    if "Lingots" in title:
        A("Forme commune : lingot vanilla (trapèze vu en 3/4, face du dessus plus claire). Seule la couleur change.\n")
    if "poudres" in title:
        A("Poudres : petit tas conique comme `redstone`/`glowstone_dust` vanilla.\n")
    for n in names:
        extra = "Same shape as the vanilla iron ingot (3/4 view trapezoid, lighter top face, 1-pixel highlight), only the colour changes." if n.endswith("_ingot") else ""
        entry(f"textures/items/{n}.png", FR[n], item_prompt(IT[n], COL[n], extra))

A("## 11. Seaux de fluides (10) — `textures/items/`\n")
A("Base : seau vanilla en fer, contenu visible en haut. Garde exactement le même seau pour les 10.\n")
for name, desc in FLU.items():
    entry(f"textures/items/{name}_bucket.png", f"Seau — {FR[name]}",
          item_prompt(f"a vanilla-style iron bucket filled with {desc} visible at the top (gas: pale cloud puffing out of the bucket)", COL[name],
                      "Same bucket shape as vanilla water_bucket."))

A("## 12. Couches d'armure NRBC (2) — `textures/models/armor/`\n")
A("Format armure vanilla 64×32 (même placement UV que `iron_layer_1.png` / `iron_layer_2.png`). Le plus fiable : "
  "donner à ChatGPT l'image vanilla correspondante en pièce jointe et demander de la repeindre.\n")
for n, part in ((1, "helmet, chestplate and arms, boots (layer 1)"), (2, "leggings (layer 2)")):
    entry(f"textures/models/armor/hazmat_layer_{n}.png", f"Armure NRBC couche {n}",
          f"Repaint the attached vanilla Minecraft armor texture iron_layer_{n}.png (64×32, keep EXACT same UV layout and transparent areas) "
          f"as a yellow NRBC hazmat suit: {part}. Rubbery yellow #E6C828 with darker yellow folds, black rubber seams, "
          + ("full-face gas mask with clear blue-grey visor and a round grey filter cartridge on the face, " if n == 1 else "")
          + "black boots. Pixel art, hard pixels, no anti-aliasing. Output exactly 64×32 layout (render at 1024×512, 16×16 screen pixels per texture pixel).",
          size="64×32", note="fond transparent conservé")

A("## 13. Checklist\n")
A("| # | Fichier | Fait |\n|---|---|---|")
for i, p in enumerate(sorted(covered), 1):
    A(f"| {i} | `{p}` | [ ] |")

text = "\n".join(out).replace("{N}", str(len(covered)))
with open(os.path.join(ROOT, "docs/TEXTURES_PROMPTS.md"), "w", encoding="utf-8") as fh:
    fh.write(text + "\n")

files = {os.path.relpath(f, os.path.dirname(TEX)).replace(os.sep, "/") for f in glob.glob(TEX + "/**/*.png", recursive=True)}
files = {f for f in files if not f.startswith("textures/gui/")}
print("couverts", len(covered), "fichiers", len(files))
print("manquants dans le MD :", sorted(files - covered))
print("en trop dans le MD :", sorted(covered - files))
