# Charte GUI — New Reactors

Langage visuel commun à toutes les machines et au réacteur, inspiré de *Reactor Info* (jauges graduées à icône,
écran de valeurs, statut explicite) et décliné dans le thème acier sombre du mod.

**Implémenté.** Source unique : `tools/gui_layouts.py` → `gen_content.py` génère les fonds
(`textures/gui/machine_<id>.png`, `reactor_controller.png`), la feuille `gui_sprites.png` et
`gui/GuiLayouts.java`. Maquettes : `docs/gui/mockups/` (`tools/gui_mockup.py`, mêmes fonds et sprites,
police système indicative ; en jeu, police Minecraft). **Non testé en jeu.**

## 1. Règles communes

### 1.1 Palette (jetons)

| Jeton | RGB | Usage |
|---|---|---|
| `out` | 8,9,11 | contour extérieur 1 px |
| `steel` / `hi` / `lo` | 58,63,71 / 108,115,126 / 28,31,36 | surface du panneau, relief (lumière en haut à gauche) |
| `inset` / `inset_hi` / `inset_lo` | 34,38,44 / 74,80,90 / 16,18,21 | zones en creux (relief inversé) |
| `screen` / `screen_line` | 14,24,18 / 24,38,30 | écran de télémétrie (phosphore), séparateurs de lignes |
| `gauge_frame` / `gauge_bg` | 200,205,212 / 11,12,14 | cadre clair 1 px des jauges (repris de *Reactor Info*), fond |
| `tick` / `tick_major` | 122,26,26 / 192,48,48 | graduations rouges : mineures, quarts |
| `in` | 51,153,255 | entrée (slot, puce de bouton) |
| `out_c` | 230,150,46 | sortie |
| `waste` | 192,80,224 | sortie déchet radioactif (+ coin hachuré jaune) |
| `cat` | 80,200,120 | slot catalyseur / optionnel |
| `hazard` | 230,180,30 | bande de danger (en-tête, une seule à gauche) |
| `arrow_full` | 90,220,120 | progression |

États (texte et LED) : **ACTIF** 85,255,85 · **ATTENTE** 255,170,0 · **BLOQUÉ** 255,85,85 · **ARRÊT** 128,128,128 · info 85,255,255.

Une seule palette pour tout le mod. Pas de dégradé de fond, pas d'ombre portée, pas de transparence.

### 1.2 Cadres et relief

- Panneau : contour `out` 1 px, puis biseau 1 px (`hi` haut/gauche, `lo` bas/droite), surface `steel`, rivets 2 px aux coins.
- Zone en creux (process, écran, rack, inventaire) : biseau inversé (`inset_lo` haut/gauche, `inset_hi` bas/droite).
- Slot 18×18 (vanilla) : biseau inversé ; slot typé = biseau teinté par son rôle (`in`, `out_c`, `waste`, `cat`).
- Marge de 4 px entre les zones, 5 px entre le bord du panneau et les zones.

### 1.3 Jauges verticales

| Élément | Règle |
|---|---|
| Colonne | pas 16 px ; cadre 12×84 (`gauge_frame` 1 px + fond) ; remplissage 8×80 px |
| Icône | 9×9 au-dessus du cadre (y 21) : éclair = énergie, goutte teintée = fluide (couleur du fluide), goutte vide = queues, trèfle = déchet |
| Remplissage | par le bas, segmenté (2 px plein / 2 px à 82 %), ménisque blanc 1 px en haut |
| Couleurs | énergie : dégradé rouge → jaune ; fluide : couleur du fluide ; chaleur (réacteur) : vert → jaune → rouge |
| Graduations | tous les 10 px (80 px = 8 pas), mineures 3 px `tick`, quarts 5 px `tick_major`, côté gauche, par-dessus le remplissage |
| Ordre | énergie toujours en 1re colonne, puis entrées, puis sorties, puis queues |
| Placement | colonnes centrées dans le rack (1 à 4 colonnes) |
| Infobulle | survol : nom, `quantité / capacité` en mB ou RF, nom du fluide |

### 1.4 Typographie et alignement

- Police Minecraft uniquement, sans ombre. Une ligne = 11 px.
- Titre : blanc, aligné à gauche après la bande de danger (x 18), 18 caractères max. Au-delà, raccourcir le nom en lang (`gui.newreactors.machine.<id>`).
- Écran de télémétrie : 3 lignes, libellé gris `label` (160,166,176) aligné à gauche, valeur alignée à droite. Valeur blanche, ou couleur d'état.
- Valeurs : 7 caractères max, suffixes `k` / `M`, unité collée à la valeur (`100 mB`, `16 s`, `72 %`).
- Ligne 1 de l'écran = **État** en clair (même couleur que la LED de l'en-tête).

### 1.5 Statut

- En-tête : LED 6×6 à droite (x 160, y 7), couleur d'état, reflet blanc 1 px.
- États machine : ACTIF (cycle qui avance), ATTENTE (entrée présente, manque énergie ou fluide), BLOQUÉ (sortie pleine), ARRÊT (rien à traiter).
- Interrupteur (commandes on/off, réacteur) : bascule 2 cases 16×8 à la *Reactor Info* (case grise + case colorée) + libellé `Nom : ON/OFF`.

### 1.6 Contrôles

- Boutons plats (pas le bouton pierre vanilla) : 14 px de haut, fond `btn` 42,46,53, biseau `btn_hi` 74,80,90, survol plus clair.
- Puce de couleur 3×8 à gauche du libellé : bleue = entrée, orange = sortie.
- Libellés courts (`E : Bas`, `S : Tous`), le sens complet est dans l'infobulle. Cela corrige le débordement actuel (« Entrée : Bas Sortie : Tous »).

## 2. Déclinaison PUREX

Maquette : `docs/gui/mockups/purex.png`.

| Zone | Contenu | Coordonnées (relatives) |
|---|---|---|
| En-tête | bande de danger, « Usine PUREX », LED d'état | 5,4 → 170,16 |
| Process | slot assemblage refroidi (entrée bleue) → flèche + % → 3 sorties en colonne : U retraité (orange), PuO₂ (orange), déchets vitrifiés (violet + coin hachuré) | entrée 22,41 ; flèche 45,42 ; sorties 76,23 / 76,41 / 76,59 ; % centré sous la flèche y 60 |
| Écran | État · TBP/cycle (1 000 mB, `ChemEngine.TBP_PER_PUREX_MB`) · Cycle restant | 5,82 → 103,117 |
| Rack | Énergie + Solvant TBP (2 colonnes centrées) | 106,19 → 170,117 |
| Contrôles | `E : <face>` (puce bleue), `S : <face>` (puce orange) | 5,120 (49×14) ; 56,120 (49×14) |
| Inventaire | 3 rangées + barre rapide | haut 140 ; barre 198 |

Taille : 176×222.

## 3. Modèle reproductible

### 3.1 Grille (176×222, identique pour toutes les machines)

```
y   0 ┌──────────────────────────────────────────────┐
  4-16│ ▨ TITRE                                    ● │ en-tête
 19   ├──────────────── 99 ──────────┬────── 65 ─────┤
      │ PROCESS (slots, flèche, %)   │ RACK          │
 79   ├──────────────────────────────┤ jauges 1..4   │
 82   │ ÉCRAN : État / ligne 2 / 3   │ (icône y 21,  │
117   ├──────────────────────────────┴ cadre 32-115) ┤
120   │ [■ E : Bas] [■ S : Tous]   (x 106+ : libre)  │ contrôles
137   ├──────────────────────────────────────────────┤
140   │ inventaire 3×9                               │
198   │ barre rapide                                 │
221   └──────────────────────────────────────────────┘
```

Variantes de la zone process (slots 18 px, flèche 24×16) :

| Gabarit | Machines | Slots | Flèche |
|---|---|---|---|
| 1 → 1 | concasseur, lixiviation, conversion, frittage, piscine | entrée 22,41 ; sortie 72,41 | 43,42 |
| 1 → 3 | PUREX | entrée 22,41 ; sorties 76,23 / 76,41 / 76,59 | 45,42 |
| fluide → fluide | centrifugeuse | aucun (la flèche pointe vers le rack) | 42,42 |
| catalyseur → fluide | distillateur, mélangeur | catalyseur 22,41 (vert) | 43,42 |

Les slots inutilisés du conteneur sont placés hors écran (x, y = −2000), pour garder 4 slots fixes côté serveur.

### 3.2 Table des machines (implémentée)

| Machine | Jauges (après énergie) | Écran ligne 2 |
|---|---|---|
| Concasseur | — | Énergie % |
| Lixiviation | entrée (H₂SO₄) | Acide/cycle (100 mB) |
| Conversion | entrée (HF ou UF₆), sortie (UF₆) | HF/cycle (400 mB) |
| Centrifugeuse | UF₆ naturel, UF₆ enrichi, queues | U-235 max du palier |
| Frittage | entrée (UF₆ appauvri, MOX) | Énergie % |
| Piscine | — | Burnup de l'assemblage (GWj/t) |
| PUREX | TBP | TBP/cycle (1 000 mB) |
| Distillateur / Mélangeur | entrée A, entrée B, sortie | Énergie % |

Ligne 1 = État (Arrêt / Actif / Attente / Bloqué, `MachineStatus`), ligne 3 = temps restant du cycle.
La couleur des jauges de fluide suit le fluide réel (id Forge synchronisé, couleurs de `FLUIDS` dans gen_content).

### 3.3 Méthode de génération

1. **Données** : `tools/gui_layouts.py` (`LAYOUTS` : slots, flèche, jauges, ligne 2 ; palette ; primitives).
2. **Génération** : `python3 tools/gen_content.py` → fonds par machine, réacteur, `gui_sprites.png`, `GuiLayouts.java`.
3. **Java** : `ContainerMachine` place les slots d'après `GuiLayouts.machine(id)` (slots inutilisés à −2000),
   `GuiMachine` / `GuiReactor` dessinent le dynamique (flèche, jauges teintées + graduations, LED, textes),
   `FlatButton` / `FlatToggle` pour les contrôles, `GuiDraw` pour le commun.
4. **Synchro** : `PROP_STATUS`, `PROP_REMAINING`, ids des fluides des 3 réservoirs (machines) ;
   eau, vapeur et capacité vapeur (réacteur).
5. **Nouvelle machine** : une entrée dans `LAYOUTS`, relancer le générateur. `GuiLayoutsTest` vérifie zones,
   chevauchements et rack.

Feuille `gui_sprites.png` (256×256) : flèche pleine (0,0) 24×16 ; LED (24,0) 4×6×6 ; bascule (48,0)/(48,8) 16×8 ;
remplissages 8×80 en y 16 : énergie (0), chaleur (8), fluide gris à teinter (16), barres (24) ; graduations (32) ;
hachures « indisponible » (40) ; bouton plat 200×14 en y 100 / 114 / 128 (normal / survol / désactivé).

## 4. Réacteur (256×240)

Maquette : `docs/gui/mockups/reactor.png`.

| Zone | Contenu | Coordonnées |
|---|---|---|
| En-tête | titre « Réacteur MKx », alerte texte (structure invalide / SCRAM), LED | 5,4 → 250,16 ; LED 241,7 |
| Baie combustible | bande de danger, 8 slots d'entrée | 5,19 → 170,44 ; slots 16+18i, 24 |
| Écran 2×5 | Sortie, k_eff, P th, Temp., Press. / Pureté, U-235, GWj/t, mSv/h, Bore | 5,47 → 170,117 |
| Rack | chaleur (dégradé), barres, eau, vapeur, bore (hachuré hors MK3) | 173,19 → 250,117 |
| Rangée A | SCRAM (puce rouge), Réarmer, −10 %, +10 % | y 120, 4 × 60 px |
| Rangée B | faces Eau / Bore / Vapeur (puces couleur du fluide) | y 136, 3 × 80 px |
| Bascules | Réacteur, Pompe I, Pompe II, Pressur. (MK3) | 172,155 → 250,235 |
| Inventaire | 3 rangées + barre rapide | haut 158 ; barre 216 |

LED réacteur : bloqué = structure invalide ou SCRAM ; arrêt = réacteur coupé ; actif = sortie > 0 ; attente sinon.

Prompt type pour une texture IA (Pixellab), si tu veux remplacer le fond généré :
> GUI pixel art Minecraft 176×222, panneau industriel acier sombre (#3A3F47), contour noir 1 px, biseau clair en haut à gauche, rivets aux coins. Zones en creux : process en haut à gauche (99×61), écran de télémétrie vert très sombre en dessous (99×36), rack de jauges à droite (65×99) avec cadres verticaux clairs 12×84 et graduations rouges. Inventaire joueur 9×4 en bas. Aucun texte, aucun dégradé, pixels nets.
