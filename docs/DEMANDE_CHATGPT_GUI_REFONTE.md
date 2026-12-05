# Demande ChatGPT : refonte des GUI dans la DA des blocs

Branche **`correctifs-reacteur`**, à jour, contenant les lots de textures 1 à 4.

Nathan : « retravailler toutes les interfaces qui ne sont plus dans la DA des blocs ».

**Ne pas committer avant le « go » de Nathan.** Livre **une étape à la fois** (§5).

## 0. Constat

- Les blocs ont été refaits aux lots 3 et 4 :
  - carrosserie en plaques avec biseau, 4 rivets et contour sombre ;
  - teintes de palier : MK1 graphite et vert `#50C878`, MK2 acier bleu et cyan `#5ABEE6`, MK3 gris clair et jaune `#E6BE32` ;
  - mécanisme lisible au centre.
- Les GUI sont restées sur la première charte (`docs/GUI_STYLE.md`) : cadre gris clair `#C6C6C6` façon vanilla, puits sombres. Elles fonctionnent mais ne ressemblent plus aux blocs.
- 3 nouvelles GUI d'information ont été codées par Claude, avec un fond provisoire dans l'ancien style :
  - `info_pressurizer` (pressuriseur) ;
  - `info_separator` (séparateur de vapeur) ;
  - ~~`info_core_catcher`~~ remplacé le 5 décembre par `core_catcher.png` (GUI à slots 176×166, déjà dans le style cuivre).

## 1. Périmètre (`src/main/resources/assets/newreactors/textures/gui/`)

| Fichier | GUI | Zone utile |
|---|---|---:|
| `machine_<id>.png` × 9 (`crusher`, `leacher`, `converter`, `centrifuge`, `sinter`, `pool`, `purex`, `distiller`, `mixer`) | Machines (PUREX : disposition propre) | 176×222, PUREX 212×240 |
| `reactor_controller.png` | Pupitre du réacteur MK1 à MK3 | 256×240 |
| `info_turbine`, `info_condenser`, `info_power` | Turbine, condenseur, alternateur et sous-station | 200×112 |
| `info_pressurizer`, `info_separator`, `info_core_catcher` | **Nouvelles** : pressuriseur, séparateur, core catcher | 200×112, 2 jauges, écran à x 46 |
| `battery.png` | Batterie et batterie créative | 176×92 |
| `gui_sprites.png` | Jauges, LED, flèches, boutons, interrupteurs | Feuille partagée |

Hors périmètre :
- `engineer_manual.png` et `manual_reactors.png` (manuel) : demande séparée, avec la mise à jour du contenu du manuel ;
- tout fichier Java.

## 2. Méthode : le pipeline existant, rien d'autre

- Tout se fait dans **`tools/gui_layouts.py`** : la palette `P`, et les primitives `panel`, `bevel`, `inset`, `header`, `slot`, `gauge_frame`, `inventory`, `sprites`. Les fonds `*_background` sont à retoucher seulement pour le décor.
- Régénère avec :
  ```
  python -c "import sys; sys.path.insert(0, 'tools'); import gen_content; gen_content.gen_gui_texture()"
  ```
- **Les coordonnées ne bougent pas.** Les constantes de position (`HEADER`, `ZONE_*`, `R_*`, `P_*`, `INV_TOP`, `CONTROL_Y`, `LAYOUTS`, `INFO_BACKGROUNDS`…) restent identiques, et `src/main/java/com/newreactors/gui/GuiLayouts.java` doit sortir **identique** de la génération (`git diff` vide).
- Le code dessine par-dessus le fond : titres, textes de l'écran, remplissage des jauges, LED, objets des slots, boutons. Ne peins rien de tout ça dans les fonds.

## 3. Direction artistique

- **Même famille que les blocs.** Le cadre devient une carrosserie de machine :
  - plaques en acier ou graphite avec biseau (clair en haut à gauche, sombre en bas à droite) ;
  - **4 rivets aux coins** du cadre ;
  - 1 ou 2 joints de plaque au maximum, pas de bruit de pixels.
- **Neutre par défaut.** Un même fond sert aux 3 paliers, donc pas de couleur de palier dans le fond. Un liseré d'accent neutre est permis : vert MK1 discret ou gris.
  - Si tu veux un accent par palier, décris-le dans le compte rendu sans le faire : Claude ajoutera une teinte dessinée par le code.
- **Lisibilité d'abord.** Le texte reste lisible sur tous les fonds :
  - titre en `0x404040` sur la bande d'en-tête : cette bande reste **claire** ;
  - libellés `0xBEC9C3`, valeurs `0xF4F4E9` et couleurs d'état `0x919994` / `0x8EE5B9` / `0xFFBE5A` / `0xFF776C` sur les écrans : les écrans restent **sombres**.
  - Si tu veux changer ces couleurs, liste les valeurs dans le compte rendu : Claude modifie `GuiDraw.java`.
- **Slots 18×18.** Le contour est enfoncé, et la couleur de rôle reste à la même place : entrée bleue, sortie ambre, déchet violet, catalyseur vert.
- **Jauges.** Le puits et les graduations s'accordent au nouveau cadre. Les sprites de remplissage gardent leur taille et leur position dans `gui_sprites.png`.
- **Boutons et interrupteurs** dans le même métal que le cadre, avec 3 états lisibles (normal, survol, désactivé). Le SCRAM reste rouge et bien distinct.
- **Inventaire du joueur** : même cadre que le reste, et le titre « Inventaire » ne doit pas toucher les slots.

## 4. Points à corriger au passage

- Pupitre du réacteur : vérifie que le libellé « Pureté » ne chevauche pas sa valeur, ni le titre « Inventaire » les slots. Retour de Nathan non confirmé corrigé : regarde la maquette.
- Nouvelles GUI d'équipement. Le contenu est dessiné par le code (`GuiInfo`, types `PRESSURIZER`, `SEPARATOR`, `CORE_CATCHER`) :

| GUI | Jauge 1 | Jauge 2 | Lignes |
|---|---|---|---|
| Pressuriseur | pression / 2 × nominale (orange) | chaleur du cœur (rouge) | réacteur, pression, nominale, régulation, temp. cœur |
| Séparateur | vapeur en réservoir | chaleur du cœur | réacteur, vapeur, sortie mB/t, RF/t |
| Core catcher | chaleur du cœur | corium (0 à 4) | réacteur, chaleur, temp. cœur, corium |

  Un pictogramme discret dans l'en-tête de chacune est bienvenu, à gauche de la LED et sans toucher le titre.

## 5. Livraison, étape par étape

1. **Étape A, choix de la DA** : palette et primitives, puis 3 fonds (`machine_crusher`, `reactor_controller`, `info_turbine`) et `gui_sprites.png`. Nathan valide la direction avant la suite.
2. **Étape B, tout le reste** : 8 autres machines, batterie, 5 autres `info_*`.

Pour chaque étape :
- les maquettes de `python tools/gui_mockup.py` (valeurs d'exemple), avant / après côte à côte ;
- une planche « bloc + GUI » : chaque GUI à côté de la face avant de son bloc MK1 du lot 3, pour juger la cohérence ;
- à coller dans le compte rendu :
  - `git diff --stat`, qui ne doit lister que `tools/gui_layouts.py`, les PNG de `textures/gui/` et `docs/gui/mockups/` ;
  - `git diff src/main/java/com/newreactors/gui/GuiLayouts.java`, qui doit être vide ;
  - les tailles des PNG (256×256 RGBA).
- Pas de commit avant le « go » de Nathan. Ensuite, commit sur `correctifs-reacteur`, mise à jour du tableau « Dispositions » et de la palette dans `docs/GUI_STYLE.md`, et note datée dans `docs/NOTE_MODIFICATIONS_IA.md`.
- Le rendu en jeu n'est pas vérifiable hors Minecraft : le signaler.
