# Demande à ChatGPT : textures et manuel (raccordements, coque formée, verre, barres)

> **Mise à jour : port électrique.** Les 36 textures et le manuel ci-dessous sont faits (`b5a0faa`). Il reste le §7.

Claude a ajouté plusieurs choses au mod :
- les raccordements « à la Big Reactors » (`docs/DESIGN.md` §5.1) ;
- la coque formée par palier, avec un cadre sur les arêtes ;
- le verre de réacteur ;
- les barres visibles dans le réacteur.

Tout fonctionne déjà en jeu avec des textures provisoires. Il reste deux tâches pour ChatGPT :

1. Dessiner les **36 textures** ci-dessous.
2. Mettre à jour le manuel, en FR et en EN (§6).

Référence visuelle validée par Nathan : `docs/gui/mockups/reacteur_forme_reference.png`. C'est un cube 5×5×5 avec un cadre
épais sur les arêtes, des panneaux unis sur les faces, des hublots qui montrent des barres jaunes, et des ports colorés.

## 0. Règles du dépôt

- **Ne pas lancer `tools/gen_content.py --gui`** : ce mode régénère les fonds GUI.
- `python3 tools/gen_content.py` sans option ne touche ni aux GUI ni aux textures existantes.
- Ne pas modifier les fichiers JSON écrits à la main ou générés. Seuls les PNG changent :
  - `blockstates/` et `models/` des tuyaux et câbles (`*_core.json`, `*_side.json`, multipart) ;
  - `models/block/reactor_casing_mk*_*.json`.
- Tous les noms de fichiers ci-dessous sont **exacts** : le code et les modèles y pointent déjà.
- Style : prompt de `docs/TEXTURES_PROMPTS.md` §0.1.
- Import : `python3 tools/import_texture.py <image> <cible>`. La cible se donne sans `.png`, par exemple `blocks/reactor_casing_mk1_face`.
  - Verre : ajouter `--cutout` (garde la transparence, en alpha 0 ou 255).
  - Barres : cible `models/fuel_rod` et `models/control_rod`.
- Après le travail, ajouter une entrée datée dans `docs/NOTE_MODIFICATIONS_IA.md`.

## 1. Coque formée : 12 textures (`textures/blocks/`)

Quand la structure est valide, chaque casing prend la texture de sa place dans la coque : face, arête ou coin. Le cadre
suit donc les arêtes, quelle que soit la taille du réacteur (de 5×5×5 à 30×30×30). Il y a un jeu de textures par palier.

| Palier | Teinte | Liseré |
|---|---|---|
| MK1 (graphite-eau) | acier graphite foncé | vert |
| MK2 (REB) | acier bleuté | cyan |
| MK3 (EPR) | béton / acier clair | jaune |

Il y a 4 fichiers par palier : `reactor_casing_mk1_face.png`, `reactor_casing_mk1_frame_v.png`, `reactor_casing_mk1_frame_h.png`,
`reactor_casing_mk1_corner.png`. Même chose pour `mk2` et `mk3`.

| Partie | Description | Contrainte |
|---|---|---|
| `face` | Panneau uni des faces. | Doit se raccorder bord à bord : sur une face 5×5, aucun cadre ne se répète. Pas d'élément centré marqué. |
| `frame_v` | Poutre verticale des arêtes : bandes sombres à gauche et à droite (environ 3 px), liseré du palier vers l'intérieur. | Se raccorde en haut et en bas avec elle-même. |
| `frame_h` | **Exactement** `frame_v` tourné de 90°. | Se raccorde à gauche et à droite avec elle-même. |
| `corner` | Coin : cadre sur les 4 bords, qui croise `frame_v` et `frame_h`. Une plaque ou un boulon au centre est permis. | Les bandes doivent tomber au même endroit que sur `frame_v` et `frame_h`. |

## 2. Autres blocs de coque : 13 textures (`textures/blocks/`)

| Fichier | Description |
|---|---|
| `reactor_glass.png` | Verre de réacteur. Cadre acier fin, centre **transparent**, quelques pixels de reflet. Pixels soit opaques soit totalement transparents (rendu cutout) : pas de semi-transparence. |
| `reactor_water_port.png` | Port d'eau, non formé : fond `reactor_casing.png`, bride ronde, vanne bleue. |
| `reactor_steam_port.png` | Port de vapeur, non formé : bride ronde, sortie blanche ou gris clair, petites flèches vers l'extérieur. |
| `reactor_access_port.png` | Port d'accès, non formé : trappe carrée jaune et noire (chargement des assemblages). |
| `reactor_water_port_mk1.png`, `_mk2`, `_mk3` | Port d'eau formé. Fond = `reactor_casing_mkN_face`, voyant bleu allumé. |
| `reactor_steam_port_mk1.png`, `_mk2`, `_mk3` | Port de vapeur formé, voyant blanc allumé. |
| `reactor_access_port_mk1.png`, `_mk2`, `_mk3` | Port d'accès formé, voyant jaune allumé. |

## 3. Barres visibles dans le réacteur : 2 textures (`textures/models/`)

Le contrôleur dessine des colonnes dans l'intérieur, qu'on voit à travers le verre. Chaque colonne fait 0,6 bloc de
large et toute la hauteur de l'intérieur. La texture couvre la largeur d'une face de colonne et **se répète une fois
par bloc en hauteur** : elle doit donc se raccorder en haut et en bas.

| Fichier | Description |
|---|---|
| `fuel_rod.png` | Barre de combustible : gaine jaune (Zircaloy chaud), lignes de pastilles tous les 4 px, reflet vertical. En production elle est affichée en pleine lumière : prévoir une teinte qui « brille ». |
| `control_rod.png` | Barre de contrôle (carbure de bore) : gris foncé, bagues claires tous les 8 px. |

## 4. Tuyaux, câbles, batteries : 6 textures (`textures/blocks/`)

Les tuyaux et câbles sont de petites boîtes : un cœur de 4 à 6 px de large, et des bras qui vont jusqu'au bord du bloc.
Minecraft découpe la texture selon la position de la boîte. **Toute bande de 4 à 6 px prise dans la texture doit donc
bien rendre** : il faut un motif longitudinal régulier, sans élément centré.

| Fichier | Description |
|---|---|
| `fluid_pipe.png` | Tuyau en acier inox gris clair, reflet horizontal, colliers sombres tous les 4 px. |
| `drive_shaft.png` | Arbre en acier poli, stries de rotation, plus foncé que le tuyau. |
| `hv_cable.png` | Ligne haute tension : gaine noire, bagues d'isolateur céramique blanches tous les 4 px. |
| `lv_cable.png` | Câble basse tension : gaine orange cuivre, fil de cuivre visible sur une ligne. |
| `battery.png` | Batterie plomb-acide : boîtier gris-vert, bornes rouge (+) et noire (−), jauge verte. |
| `creative_battery.png` | Même forme, boîtier violet, symbole ∞ au centre, contour doré. |

## 5. Fluide « vapeur détendue » : 3 textures

| Fichier | Description |
|---|---|
| `blocks/fluids/exhaust_steam_still.png` | Vapeur gris pâle, plus terne que `clean_steam_still.png`, volutes douces. |
| `blocks/fluids/exhaust_steam_flow.png` | Même vapeur, volutes orientées vers le bas. |
| `items/exhaust_steam_bucket.png` | Seau vanilla rempli de vapeur gris pâle, dans le style des autres seaux du mod. |

Total : 12 + 13 + 2 + 6 + 3 = **36 fichiers**.

Ordre de priorité, du plus visible au moins visible : coque formée, verre, barres, ports, tuyaux et câbles, le reste.

## 6. Manuel de l'ingénieur (`manual/fr_FR.json`, `manual/en_US.json`)

Les deux livres doivent garder la même structure. Les recettes s'affichent en direct avec `{"recipe": "newreactors:<id>"}`.

**Textes devenus faux, à remplacer :**
- « Pour le premier montage, colle la turbine à la face extérieure du contrôleur. […] Un bloc de tuyau adjacent peut
  invalider la coque. » Un tuyau ou un câble peut maintenant toucher le contrôleur sans invalider la coque, et la turbine
  n'a plus besoin d'être collée.
- « Place la turbine contre le contrôleur, à l'extérieur » (MK1, MK2, MK3). C'est maintenant facultatif : la méthode
  conseillée passe par le port de vapeur et un tuyau.
- « Colle l'alternateur à la turbine et la sous-station à l'alternateur. » On relie maintenant par arbre et ligne HT ;
  coller reste possible.

**À ajouter dans les chapitres réacteur MK1, MK2 et MK3 :**
1. Fermer la coque. **Les 12 arêtes et les 8 coins doivent être en casing**, sinon la structure est invalide. Seules
   exceptions : le séparateur ou le pressuriseur au-dessus du contrôleur, et le récupérateur de corium en MK3. Le verre
   et les ports y sont interdits.
2. Sur les faces, remplacer des blocs de coque par un **port d'eau**, un **port de vapeur** et, si besoin, un **port
   d'accès**. On peut aussi mettre du **verre de réacteur** n'importe où sur les faces.
3. Tirer un **tuyau** du port de vapeur à la turbine, puis du condenseur au port d'eau.

Quand la structure est valide :
- la coque change de texture selon le palier, avec un cadre sur les arêtes ;
- à travers le verre on voit les barres de combustible (jaunes, lumineuses en production) et les barres de contrôle
  (grises, qui descendent selon leur insertion) ;
- clic droit à main nue sur un port : il dit s'il est relié au contrôleur.

L'exemple 5×5×5 compte toujours 98 positions de coque. Il est conforme, puisque ses arêtes sont pleines.

**Chapitre électricité :** nouvelle chaîne `turbine → arbre de transmission → alternateur → ligne HT → sous-station →
câble BT → machines`. Chaque maillon peut aussi être collé au suivant. Aucun raccourci n'est possible : par exemple, un
câble BT branché sur un alternateur ne reçoit rien.

**Condenseur :** la turbine envoie sa vapeur détendue par tuyau, ou directement si le condenseur est collé. Le condenseur
renvoie l'eau déminéralisée dans le tuyau, qui la ramène au port d'eau.

**Batteries :**
- la batterie se charge sur la sous-station ou le câble BT ; elle est vide à la pose, stocke 1 000 000 RF et débite 10 000 RF/t ;
- la batterie créative n'a pas de recette et sert à alimenter des machines pour les tests.

**Recettes à citer :**

| Objet | Recette | `{"recipe": …}` |
|---|---|---|
| Tuyau ×4 | acier, verre, acier | `fluid_pipe` |
| Arbre ×4 | 3 acier en colonne | `drive_shaft` |
| Ligne HT ×6 | isolateurs céramique et cuivre | `hv_cable` |
| Câble BT ×6 | laine et cuivre | `lv_cable` |
| Batterie | plomb, cuivre, redstone | `battery` |
| Port d'eau | casing + tuyau + cuivre | `reactor_water_port` |
| Port de vapeur | casing + tuyau + 2 acier | `reactor_steam_port` |
| Port d'accès | casing + entonnoir | `reactor_access_port` |
| Verre de réacteur ×2 | casing + 2 verres | `reactor_glass` |

**Diagnostic :** un clic droit à main nue sur la turbine, le condenseur, une batterie ou un port affiche l'état dans le chat.

## 7. Nouveau : port électrique de la cuve (4 textures + manuel)

| Fichier (`textures/blocks/`) | Description |
|---|---|
| `reactor_power_port.png` | Non formé : fond `reactor_casing.png`, prise ou bornier électrique rouge, éclair jaune. |
| `reactor_power_port_mk1.png`, `_mk2`, `_mk3` | Formé : fond `reactor_casing_mkN_face`, voyant **rouge** allumé, même style que les autres ports. |

Import : `python3 tools/import_texture.py <image> blocks/reactor_power_port_mk1`. Même règles qu'au §0.

Manuel FR et EN (chapitres réacteur et électricité) :
- Le **port électrique** remplace un bloc de coque, sur une face (pas sur le cadre). Il joue le rôle d'alternateur.
- La turbine reste obligatoire. Montage conseillé : port de vapeur → tuyau → turbine. Le courant de la turbine ressort
  par le port électrique, puis ligne HT → sous-station → câble BT → machines et batteries. Pas besoin d'alternateur ni
  d'arbre.
- Rendement du port selon le palier : MK1 90 %, MK2 95 %, MK3 99 %.
- Câble BT et machines ne se branchent pas directement sur le port. Il faut passer par une ligne HT ou une sous-station.
- Clic droit à main nue sur le port : liaison au contrôleur et RF/t sortis.
- L'ancienne chaîne turbine → arbre → alternateur reste possible.
- Recette : casing + bobine d'alternateur cuivre + lingot de cuivre, `{"recipe": "newreactors:reactor_power_port"}`.
