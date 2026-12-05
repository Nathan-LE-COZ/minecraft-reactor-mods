# Demande ChatGPT : textures, lot 5 (logistique combustible, eau et vapeur de la cuve, GUI)

Branche **`correctifs-reacteur`**. Nathan veut faire entrer et sortir le combustible automatiquement, avoir un câble de transfert d'objets avec des interfaces propres, et voir l'eau et la vapeur dans le réacteur.

Le code, les modèles et des placeholders sont faits par Claude. **Tu ne refais que les PNG listés.**

**Ne pas committer avant le « go » de Nathan.** Livre **une étape à la fois** (§5).

## 0. Ne pas toucher

- Tout ce qui est sorti des lots 1 à 4 et de la refonte des GUI en cuivre massif.
- Les JSON (blockstates, modèles), le Java, `GuiLayouts.java`.

## 1. Règles communes (mêmes que les lots 2 à 4)

- Script Python, **une carte ASCII de 16 lignes de 16 caractères par texture**, une palette par matière.
- PNG RGBA 16×16, noms exacts, opaques sauf mention.
- Même famille que les ports du lot 3 : plaque avec biseau, 4 rivets, contour sombre, liseré du palier pour les variantes `_mk1/_mk2/_mk3` (MK1 graphite / vert `#50C878`, MK2 acier bleu / cyan `#5ABEE6`, MK3 gris clair / jaune `#E6BE32`).

## 2. Étape A : ports combustible (8) — **FAITE par Claude le 5 décembre, ne pas refaire**

Construits pixel pour pixel sur le port d'accès du lot 3 (même coque, même trappe à crans), flèche pleine 6×6 dans la trappe, LED verte (entrée) / violette (sortie). Planche : `docs/gui/lot5_ports_combustible.png`.


| Fichier (`textures/blocks/`) | Attendu |
|---|---|
| `reactor_fuel_input_port` + `_mk1`, `_mk2`, `_mk3` | Port du lot 3 avec une trappe d'assemblage : ouverture carrée sombre et flèche **vers l'intérieur**, en vert. Il doit se distinguer du port d'accès (`reactor_access_port`, trémie ocre) au premier coup d'œil. |
| `reactor_fuel_output_port` + `_mk1`, `_mk2`, `_mk3` | Même trappe, flèche **vers l'extérieur**, violet, plus un petit trèfle ou un liseré de danger : il sort du combustible usé. |

Placeholders actuels : le port d'accès avec une flèche verte ou violette dessinée par-dessus.

## 3. Étape B : câble d'objets et extracteur (4)

| Fichier (`textures/blocks/`) | Attendu |
|---|---|
| `item_cable` | Texture plaquée sur un tube de 6×6 px (modèle du tuyau de fluide). Gaine en acier avec une **fenêtre vitrée** au centre (on devine le transport) ; distincte du tuyau de fluide (gris uni) et du câble BT (cuivre). |
| `item_extractor_front` | Face qui touche l'inventaire : bouche d'aspiration sombre avec un cadre jaune d'avertissement. |
| `item_extractor_back` | Face de sortie : raccord du câble d'objets avec la même fenêtre vitrée. |
| `item_extractor_side` | Carter de la machine, flèche discrète de l'avant vers l'arrière. Sert aussi au dessus et au dessous. |

## 4. Étape C : eau et vapeur dans la cuve (2) + GUI (3)

| Fichier | Attendu |
|---|---|
| `textures/models/reactor_water.png` | 16×16, **presque blanc et bleuté clair**, tuilable dans les deux sens. Le code la teinte en bleu (×0,62 / ×0,8 / ×1), la rend translucide à 55 % et la fait défiler verticalement. Des reflets et des ondulations, pas de bord. |
| `textures/models/reactor_steam.png` | 16×16, blanc et gris très clair, **alpha variable** de 120 à 230, volutes douces, tuilable. Rendu à 35 % par-dessus. |
| `textures/gui/fuel_port.png` | Fond 176×166 dans une texture de 256×256 : ports combustible. Généré par `tools/gui_layouts.py` (`fuel_port_background`). Retouche seulement le décor, avec la méthode de `DEMANDE_CHATGPT_GUI_REFONTE.md` (§2). |
| `textures/gui/item_extractor.png` | Fond 176×174 : extracteur, avec le filtre 3×3 et le bouton à (74, 64). Fonction `item_extractor_background`. |
| `textures/gui/core_catcher.png` | Fond 176×166 : core catcher, 4 slots déchet. Fonction `core_catcher_background`. |

Pour les GUI, **les coordonnées ne bougent pas** : les slots sont placés par le Java (`ContainerFuelPort.slotX/slotY`, `ContainerExtractor.slotX/slotY`, `ContainerCoreCatcher.SLOTS`).

## 5. Livraison

- Une étape à la fois, avec une planche avant / après agrandie ×8.
- Les ports : planche avec les 4 variantes côte à côte et le port d'accès du lot 3 pour comparer.
- Eau et vapeur : une planche 3×3 tuiles, pour vérifier que les raccords ne se voient pas.
- `git diff --stat`, qui ne doit lister que les PNG cités (et `tools/gui_layouts.py` pour l'étape C).
- Le rendu en jeu n'est pas vérifiable hors Minecraft : le signaler.
- Après le « go » : commit sur `correctifs-reacteur` et note datée dans `docs/NOTE_MODIFICATIONS_IA.md`.
