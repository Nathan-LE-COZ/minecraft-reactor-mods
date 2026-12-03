# Demande ChatGPT : textures, lot 2 (les « chelou »)

Branche `reacteurs-gabarits-corium`. Nathan : « j'aime beaucoup les textures de Chat, s'il peut refaire celles que tu trouves chelou, go ».

Même méthode que le lot tuyaux et seaux (`DEMANDE_CHATGPT_TEXTURES_TUYAUX_SEAUX.md`) :
- script Python, PNG RGBA 16×16, style vanilla 1.10 (prompt de `docs/TEXTURES_PROMPTS.md` §0.1) ;
- aucun JSON modifié, noms de fichiers exacts ;
- pas de `gen_content.py --gui` ;
- note datée dans `docs/NOTE_MODIFICATIONS_IA.md` ;
- aperçu ×8 avant/après.

Les dossiers sont relatifs à `src/main/resources/assets/newreactors/textures/`.

## P1 — Signalés au lot précédent

| Fichier | Problème | Attendu |
|---|---|---|
| `blocks/drive_shaft.png` | Quadrillage : les stries sont coupées aux raccords | Arbre en acier poli avec des stries **dans l'axe** et un collier au centre. Mêmes règles qu'au §1.1 de la demande tuyaux, mais la section fait **4 px**, voir ci-dessous. |
| `items/control_rod_head.png` | Silhouette noire, illisible | Tête de grappe : moyeu central et 4 à 6 bras en étoile, acier clair avec des pointes de carbure de bore sombres. Elle doit se lire sur un fond d'inventaire gris. |
| `blocks/fluids/exhaust_steam_still.png`, `exhaust_steam_flow.png` | Les deux états se distinguent mal | Même gris `#CDD2D7`. *Still* : volutes rondes et lentes. *Flow* : traînées étirées dans le sens de l'écoulement. Garder le format des autres textures de fluides (hauteur et `.mcmeta` existants). |

Arbre de transmission (`drive_shaft_core` 6..10, bras de 6 px) :
- C = carré central u 6..9, v 6..9 : noyau et bout des bras (collier) ;
- A = lignes 6 à 9, colonnes 0..5 et 10..15 : flancs des bras, axe horizontal ;
- B = colonnes 6 à 9, lignes 0..5 et 10..15 : dessus et dessous des bras, axe vertical ;
- A = B tourné de 90°, comme pour les conduits.

## P2 — Items qu'on ne distingue pas entre eux

Garde la forme de chaque famille, mais **différencie-les par la teinte et un détail**.

| Famille | Fichiers (`items/`) | Différenciation proposée |
|---|---|---|
| Lingots gris | `steel_ingot`, `alloy_steel_ingot`, `high_pressure_steel_ingot`, `tin_ingot`, `silver_ingot`, `titanium_ingot`, `zirconium_ingot`, `zircaloy_ingot`, `chromium_ingot`, `lead_ingot` | acier gris moyen ; acier allié plus sombre avec reflet bleu ; acier HP sombre avec une rainure ; étain blanc terne ; argent blanc brillant ; titane gris violacé ; zirconium gris chaud ; zircaloy gris-vert pâle ; chrome très brillant et bleuté ; plomb gris-bleu mat |
| Aubes de turbine | `turbine_blade_mk1`, `turbine_blade_mk2`, `turbine_blade_mk3` | MK1 acier ; MK2 titane ; MK3 superalliage cuivré et liseré céramique |
| Poudres noires | `graphite`, `uo2_powder`, `boron_carbide_powder` | graphite gris anthracite brillant ; UO2 noir brun ; carbure de bore noir avec des grains gris |
| Pastilles | `uo2_pellet`, `mox_pellet` | cylindre vu de 3/4 (pas un galet) : UO2 noir mat, MOX brun-rouge |

## P3 — Minerais trop proches et blocs fades

| Fichier (`blocks/`) | Problème | Attendu |
|---|---|---|
| `silver_ore`, `tin_ore`, `zircon_ore`, `titanium_ore` | Mouchetures grises presque identiques | Garder la pierre commune. Couleur des éclats : argent blanc pur, étain gris crème, zircon brun-rouge translucide, titane noir violacé. |
| `cooling_tower` | Beige uni avec une grille à peine visible | Béton de tour aéroréfrigérante : coffrage horizontal et 1 ou 2 coulures, plus contrasté. |
| `baryte_concrete` | Ressemble à du sable | Béton lourd : granulats gris et blancs bien lisibles, joints de banche. |
| `reactor_casing` (non formé) | Gris plat | Plaque d'acier boulonnée, dans la même palette que la coque formée MK1. |

## Hors périmètre

- Ne pas toucher aux GUI, aux machines, à la coque formée, aux ports, ni aux textures refaites au lot précédent.
- Si d'autres textures te paraissent chelou, ajoute-les au compte rendu sans les refaire.

## Vérification

- Aperçu ×8 avant/après par famille, et l'arbre en droit, en coude et en T.
- Rendu en jeu non vérifiable hors Minecraft : le signaler dans la note.
