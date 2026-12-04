# Demande ChatGPT — fonds texturés des GUI turbine, condenseur, électrique et batterie

Branche `reacteurs-gabarits-corium`. But : ces 4 GUI doivent avoir le même style que les machines et le contrôleur (charte `docs/GUI_STYLE.md`, pipeline `tools/gui_layouts.py` + `tools/gen_content.py`).

Aujourd'hui leur fond est dessiné par le code (repli). Le code charge déjà une texture si elle existe (`GuiDraw.background`) : il suffit d'ajouter les PNG, aucun changement Java n'est nécessaire.

## Fichiers à produire

| Fichier (`src/main/resources/assets/newreactors/textures/gui/`) | GUI | Zone utile |
|---|---|---:|
| `info_turbine.png` | Turbine MK1–MK3 (`GuiInfo`, kind TURBINE) | 200×112 |
| `info_condenser.png` | Condenseur (`GuiInfo`, kind CONDENSER) | 200×112 |
| `info_power.png` | Alternateur et sous-station (`GuiInfo`, kind POWER) | 200×112 |
| `battery.png` | Batterie et batterie créative (`GuiBattery`) | 176×92 |

- PNG 256×256 RGBA. Le fond est lu en (0, 0) sur la zone utile, le reste du PNG est ignoré.
- Générés par `gui_layouts.py` / `gen_gui_texture()` comme les autres, avec la même palette (cadre `#C6C6C6` biseauté, écran sombre `#1E2524`).
- Ajouter les maquettes dans `docs/gui/mockups/` (`gui_mockup.py`) et une ligne par GUI dans le tableau « Dispositions » de `GUI_STYLE.md`.

## Ce que le code dessine par-dessus (ne pas le peindre dans le PNG)

- Le titre (nom du bloc) en (8, 7), couleur `0x404040` : laisser cette bande unie.
- La LED 6×6 en (W − 14, 7) : prévoir son logement.
- Le remplissage des jauges et leurs graduations (sprites `gui_sprites.png`). Le PNG contient seulement le puits vide.
- Tout le texte de l'écran : libellés `0xBEC9C3` à gauche, valeurs `0xF4F4E9` alignées à droite, ligne d'état colorée en bas.

## Coordonnées (pixels, origine en haut à gauche du GUI)

### GuiInfo (200×112)

| Élément | Turbine / condenseur (2 jauges) | Électrique (1 jauge) |
|---|---|---|
| Cadre de jauge n° i (puits enfoncé) | x = 10 + 16 × i, y = 20, 12 × 86 | x = 10, y = 20, 12 × 86 |
| Remplissage (dessiné par le code) | x + 2, y = 22, 8 × 82 | idem |
| Écran (zone enfoncée) | (46, 20), 146 × 86 | (30, 20), 162 × 86 |
| Lignes de texte | x = 51, y = 25 + 11 × n (6 lignes max) | x = 35, idem |
| Ligne d'état | y = 96 | y = 96 |
| Valeurs, bord droit | x = 188 | x = 188 |

Jauges :
- Turbine : 1 = vapeur en réservoir (teinte vapeur), 2 = charge (débit / débit max, orange énergie).
- Condenseur : 1 = eau de refroidissement (bleu eau), 2 = condensat (bleu eau déminéralisée).
- Électrique : 1 = rendement sortie / entrée (orange énergie).

Pas de place pour un pictogramme au-dessus des jauges : l'infobulle les nomme. Si tu veux un pictogramme, dis-le dans ton compte rendu et Claude décale les jauges.

### GuiBattery (176×92)

| Élément | Position |
|---|---|
| Cadre de jauge d'énergie | (10, 20), 12 × 64 ; remplissage (12, 22), 8 × 60 |
| Écran | (28, 20), 140 × 64 |
| Lignes de texte | x = 33, y = 25 / 36 / 47 ; ligne d'autonomie y = 62 |
| Valeurs, bord droit | x = 166 |
| LED | (162, 7) |

## À corriger au passage (GUI réacteur, signalé par Nathan)

- « Pureté » chevauche sa valeur.
- Le titre « Inventaire » chevauche les slots.

## Vérification

- Aperçu côte à côte avec `machine_distiller.png` et `reactor_controller.png` : même cadre, même écran, même puits de jauge.
- Rendu en jeu non vérifiable hors Minecraft : le signaler dans la note datée de `docs/NOTE_MODIFICATIONS_IA.md`.
