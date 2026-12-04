# Demande ChatGPT : textures, lot 3 (machines)

Branche **`textures-lot3`**. Nathan : « refaire les textures des machines en général, les poudres, lingots et seaux c'est fait, mais les machines c'est pas ouf ».

**Ne pas committer.** Prépare les PNG, montre les aperçus à Nathan, puis attends son « go » : Claude et lui regardent avant le commit.

## 0 bis. Mets-toi à jour d'abord : déjà fait et validé en jeu, NE PAS TOUCHER

Récupère la dernière version de `textures-lot3` (partie de `main`, qui contient tout) avant de commencer. Ne pars pas d'une ancienne copie ou de l'archive `textures.zip`.

| Déjà fait | Comment | Conséquence pour toi |
|---|---|---|
| **17 lingots** | Lot 2 b : sprite vanilla du lingot de fer recoloré au chargement (`client/VanillaItemPalettes.java`) | Les PNG `items/*_ingot.png` ne servent que de repli : les modifier ne change rien en jeu. N'y touche pas. |
| **9 poudres** (graphite, UO2, B4C, PuO2, yellowcake, bore, fluorine, soufre, baryte) | Lot 2 b : sprite vanilla de la redstone recoloré, même classe | Idem : n'y touche pas. |
| **11 seaux** | Lot tuyaux / seaux : silhouette unique, contenu coloré | N'y touche pas. |
| Tuyau, câbles HT et BT, arbre de transmission, vapeur détendue | Lots précédents | N'y touche pas. |
| Aubes, pastilles, tête de barre de contrôle, minerais, béton baryté, tour, coque non formée | Lot 2 | N'y touche pas. |

Validé en jeu par Nathan (inventaire créatif). Ce lot ne concerne **que les blocs machines, les blocs énergie et annexes, les 4 ports non formés et les 2 items du §5**.

## 0. Ce qui ne va pas aujourd'hui

- Les machines ont un pictogramme (fiole, éclair, poire…) posé sur une caisse, et la même texture sur les 6 faces : on dirait des icônes, pas des machines.
- Le MK1 est en marron façon bois, alors que la coque du réacteur MK1 est graphite avec un liseré vert.
- Les 4 ports non formés ont encore l'ancienne teinte de coque. La coque non formée a été refaite au lot 2.

## 1. Ce que Claude a déjà fait (code et modèles, sur `textures-lot3`)

- **Machines (27)** : bloc orienté. La face avant est tournée vers le joueur à la pose (`facing`), avec le modèle `block/orientable`.
  - Textures `<machine>_<palier>_front`, `_side`, `_top`.
  - `top` sert aussi pour le **dessous**.
  - Sur le PNG `top`, le **bord haut est le côté de la face avant**.
- **Blocs en colonne (13)** : modèle `block/cube_column`, textures `<nom>_side` (les 4 côtés) et `<nom>_top` (dessus et dessous).
- Les anciens PNG ont été renommés ou copiés vers ces noms : ce sont des placeholders identiques sur toutes les faces. Tu les remplaces tous.

## 2. Règles

- Même méthode que les lots 2 et 2 b : script Python, PNG RGBA 16×16 opaques pour les blocs, style vanilla 1.10 (prompt de `docs/TEXTURES_PROMPTS.md` §0.1).
- Noms de fichiers exacts. Aucun JSON ni Java à modifier. Pas de `gen_content.py --gui`.
- **Style machine vanilla**, comme le four, le distributeur ou le piston : des panneaux, des rivets, des grilles et des hublots.
  - Pas de pictogramme ni de symbole d'icône.
  - Ce que fait la machine doit se voir sur la face avant : un mécanisme, un hublot ou une trappe.
- Lumière en haut à gauche, contour de 1 px plus sombre, 4 à 6 tons par matière.

### 2.1 Paliers : mêmes teintes que la coque du réacteur

| Palier | Carrosserie | Liseré / voyant |
|---|---|---|
| MK1 | graphite (`reactor_casing.png`, `reactor_casing_mk1_face.png`) | vert `#50C878` |
| MK2 | acier bleu (`reactor_casing_mk2_face.png`) | cyan `#5ABEE6` |
| MK3 | béton clair / acier clair (`reactor_casing_mk3_face.png`) | jaune `#E6BE32` |

- Le palier se lit aussi par **1, 2 ou 3 voyants** du liseré, au même endroit sur toutes les faces avant.
- Pour une machine donnée, les 3 paliers ont le même dessin : seuls la carrosserie, le liseré et les voyants changent. Le MK3 peut avoir un détail de finition en plus (vis, plaque).

### 2.2 Grille obligatoire (retour de Nathan : « pas centré, pas ouf, pas d'effort »)

**La 1re livraison est refusée.** Repars de zéro, ne retouche pas. Dans le script, **chaque texture est une carte ASCII de 16 lignes de 16 caractères**, un caractère par pixel et une palette par palier. Pas de rectangles générés à la volée : c'est ce qui donnait des détails décalés et des faces vides.

Coordonnées en pixels, de 0 à 15. L'axe central passe entre les pixels 7 et 8.

| Élément | Position exacte |
|---|---|
| Contour | ligne/colonne 0 et 15, ton le plus sombre |
| Biseau | ligne 1 et colonne 1 claires ; ligne 14 et colonne 14 sombres |
| Rivets | (2,2) (13,2) (2,13) (13,13), sur toutes les faces |
| **Face avant : zone du mécanisme** | x 3..12, y 3..10 (10×8, centrée). La carrosserie reste visible autour : cadre + rivets + ligne des voyants |
| Voyants de palier, ligne 12 | MK1 : x 7..8 ; MK2 : x 5..6 et 9..10 ; MK3 : x 4..5, 7..8 et 10..11 (symétriques) |
| **Raccords de tuyau / câble** (côtés des machines, condenseur, sous-station, ports) | Bride x 4..11, y 4..11 ; ouverture x 5..10, y 5..10, **exactement la section du tuyau et des câbles**. Un tuyau posé contre le bloc doit tomber pile dans la bride |
| **Raccords d'arbre** (turbines, alternateurs : `_top`) | Moyeu x 6..9, y 6..9, **section de l'arbre de transmission**, bride x 5..10 |
| Dessus `_top` des machines | Barre d'accent du palier ligne 1, x 2..13 (côté avant) ; détail centré dans x 4..11, y 4..11 |
| Motifs répétés (grilles, nervures, tubes, cylindres) | Nombre et espacement symétriques par rapport à l'axe central. Pas de barre isolée d'un seul côté |

- Lumière en haut à gauche : c'est la seule asymétrie permise.
- 4 tons au moins par matière, aucune grande surface unie de plus de 6×6 px.
- Avant de livrer : lance `python3 tools/check_lot3.py <dossier>` et colle la sortie. **0 KO exigé.** Le script vérifie la taille, l'opacité, le centrage du détail, les faces trop sombres et le contraste.
- Ajoute aux aperçus une planche ×16 avec la grille de pixels et l'axe central tracés, pour 3 machines MK1, la turbine MK1 et un port.

### 2.3 Lisibilité : simple avant tout (Nathan : « trop fouillis, en regardant un bloc on comprend rien »)

On reste en **16×16**, comme vanilla 1.10.2. Le problème vient du nombre de détails, pas de la résolution.

- **Une seule idée par face** : un gros élément qui dit ce que fait la machine. Par exemple les dents du concasseur, la porte rougeoyante du four, le hublot d'eau de la piscine. Tout le reste, c'est de la carrosserie calme.
- Au plus **3 matières par face** (carrosserie, élément, accent), et au plus 2 couleurs vives sur tout le bloc.
- Carrosserie : grandes plaques avec 1 ou 2 joints et les 4 rivets. Pas de micro-détails, ni de bruit de pixels isolés.
- Les `_side` et `_top` sont plus simples que `_front` : plaque, bride centrée si besoin, une grille au maximum.
- Références vanilla 1.10.2 pour le niveau de détail : four, distributeur, bloc musical, piston, établi. Le style doit rester original, sans copie.
- **Test du coup d'œil** : sur la planche à ×1 (taille réelle) et ×2, on doit reconnaître les 9 machines sans légende. Ajoute cette planche ×1 / ×2 aux aperçus.

## 3. P1 : les 9 machines × 3 paliers (81 PNG, `textures/blocks/`)

| Machine | `_front` | `_side` | `_top` |
|---|---|---|---|
| `crusher` | mâchoires dentées derrière une grille | carter riveté, moteur | trémie ouverte (bord haut = avant) |
| `leacher` | cuve avec hublot et niveau de liquide jaune-vert | cerclages de cuve | couvercle avec agitateur |
| `converter` | vanne et manomètre, conduite vert pâle (UF₆) | tuyauteries | évent / cheminée |
| `centrifuge` | rangée de cylindres verticaux derrière une grille | panneau ventilé | 2×2 têtes de cylindres |
| `sinter` | porte de four, fente incandescente orange | briques réfractaires sous tôle | cheminée |
| `pool` | hublot d'eau bleu `#3C78E6`, lueur Tchérenkov discrète | bordure en béton | surface d'eau avec râtelier d'assemblages |
| `purex` | colonne pulsée vitrée avec 2 phases (jaune / vert) | tuyauteries croisées | têtes de colonnes |
| `distiller` | alambic : serpentin cuivre et goutte bleue | ailettes de refroidissement | entrée d'eau |
| `mixer` | hublot avec pale d'agitation | carter et moteur | moteur d'agitateur |

- Les `_side` peuvent partir d'une base commune par palier, avec un détail par machine.
- Une petite bande d'écran ou de LED, cohérente avec les GUI (`docs/GUI_STYLE.md`), est permise sur `_front`.

## 4. P2 : blocs en colonne (26 PNG, `textures/blocks/`)

| Bloc | `_side` | `_top` |
|---|---|---|
| `turbine_mk1/2/3` | carter de turbine avec nervures et flèche de flux discrète ; palier = teinte du §2.1 | bride d'accouplement d'arbre au centre |
| `condenser` | faisceau de tubes horizontaux derrière une grille | collecteur et brides |
| `alternator_copper`, `_electrum`, `_superconductor` | stator avec bobinage visible : cuivre, électrum, supra cyan givré | palier d'arbre |
| `substation` | ailettes de transformateur avec plaque d'avertissement jaune HT | 3 isolateurs |
| `battery` | cellules avec jauge verte | bornes + et − |
| `creative_battery` | même dessin, violet et or | même dessin |
| `steam_separator` | virole de réservoir avec niveau visible | dôme et sortie vapeur |
| `pressurizer` | virole haute, manomètre, résistances chauffantes | soupape |
| `core_catcher` | céramique réfractaire épaisse avec renforts croisés | grille de récupération |

## 5. P3 : ports non formés et 2 items

| Fichier | Attendu |
|---|---|
| `blocks/reactor_water_port`, `reactor_steam_port`, `reactor_power_port`, `reactor_access_port` | Base = **`reactor_casing.png` actuelle** (lot 2), avec au centre la bride du port : eau bleue, vapeur blanche, électricité rouge, accès jaune. Les versions formées `_mk1/2/3` restent comme elles sont. |
| `items/zircaloy_tube` | Tube fin gris-vert pâle (zircaloy du lot 2 b), extrémité creuse visible, en diagonale. |
| `items/turbine_shaft` | Arbre épais acier sombre avec bride d'accouplement et rainure de clavette, en diagonale. Il ne doit pas ressembler au tube. |

## 6. Hors périmètre

- Les GUI, la coque formée, les contrôleurs, le verre, les conduits, les seaux, les lots 2 et 2 b et la tour aéroréfrigérante.
- Si autre chose te paraît chelou, liste-le dans le compte rendu sans le refaire.

## 7. Aperçus à montrer avant le commit

- Planche ×8 avant/après par famille.
- **Rendu 3D isométrique** de chaque bloc, avec la face avant, un côté et le dessus visibles. Les machines côte à côte en MK1, MK2 et MK3.
- Une rangée « atelier » : les 9 machines MK1 posées en ligne, faces avant visibles.
- Rendu en jeu non vérifiable hors Minecraft : le signaler.
- Après le « go » : commit sur `textures-lot3` avec une note datée dans `docs/NOTE_MODIFICATIONS_IA.md`.
