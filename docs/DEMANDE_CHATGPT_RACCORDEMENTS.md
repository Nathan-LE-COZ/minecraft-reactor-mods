# Demande à ChatGPT : textures et manuel des raccordements

Claude a ajouté le raccordement « à la Big Reactors » (voir `docs/DESIGN.md` §5.1). Les blocs existent en jeu avec des
textures provisoires (couleur unie + liseré). Il reste deux choses, pour ChatGPT :

1. Dessiner les 37 textures ci-dessous.
2. Mettre à jour le manuel (FR et EN).

Règles du dépôt :
- **Ne pas lancer `tools/gen_content.py --gui`** : ce mode régénère les fonds GUI.
- `python3 tools/gen_content.py` sans option ne touche plus aux GUI et n'écrase jamais une texture existante.
- Les modèles des tuyaux et câbles (`models/block/*_core.json`, `*_side.json`, `blockstates/fluid_pipe.json`, etc.)
  sont faits à la main : ne pas les remplacer par des `cube_all`.
- Après le travail, ajouter une entrée datée dans `docs/NOTE_MODIFICATIONS_IA.md`.

Prompt de style : celui de `docs/TEXTURES_PROMPTS.md` §0.1. Import : `tools/import_texture.py <image> blocks/<nom>`.

## 1. Coque du réacteur : normale, formée par palier, verre

Référence visuelle validée par Nathan (`docs/gui/mockups/reacteur_forme_reference.png`) : un cube 5×5×5 avec un cadre épais sur les arêtes, des panneaux unis sur les
faces, des hublots et des ports colorés. Quand la structure est valide, le contrôleur bascule toute la coque en version
« formée », **avec un jeu de textures par palier**. Chaque bloc prend une texture selon sa place : face, arête ou coin.
Le cadre suit donc les arêtes quelle que soit la taille du réacteur (5×5×5 à 30×30×30).

Teintes des paliers :
- **MK1** (graphite-eau) : acier graphite foncé, liseré vert ;
- **MK2** (REB) : acier bleuté, liseré cyan ;
- **MK3** (EPR) : béton / acier clair, liseré jaune.

Les placeholders actuels montrent déjà ces couleurs.

Quatre textures 16×16 par palier : `blocks/reactor_casing_mkN_<partie>.png`, avec N = 1, 2 ou 3.

| Partie | Description |
|---|---|
| `face` | Panneau uni. Il doit se raccorder bord à bord sans cadre répété : sur une face, les blocs donnent un mur continu. Pas d'élément centré marqué. |
| `frame_v` | Poutre verticale : bandes de cadre sombres à gauche et à droite (≈3 px), liseré du palier à l'intérieur. Se raccorde en haut et en bas. |
| `frame_h` | La même poutre, horizontale (bandes en haut et en bas). |
| `corner` | Coin : cadre sur les 4 bords, éventuellement un boulon ou une plaque au centre. |

Total : 12 fichiers.

Autres textures de la coque :

| Fichier | Taille | Description |
|---|---|---|
| `blocks/reactor_casing.png` | 16×16 | **Déjà fait.** Coque non formée (acier gris foncé, rivets). |
| `blocks/reactor_glass.png` | 16×16 | Verre de réacteur : cadre acier fin, centre **transparent** (alpha 0) avec quelques reflets semi-transparents. Rendu cutout, sans dégradé d'alpha. |
| `blocks/reactor_water_port.png`, `reactor_steam_port.png`, `reactor_access_port.png` | 16×16 | Ports non formés : bride ronde et vanne bleue (eau), sortie blanche avec flèches (vapeur), trappe jaune et noire (accès). |
| `blocks/reactor_<eau/vapeur/accès>_port_mkN.png` | 16×16 ×9 | Ports formés, un par palier. Fond = `face` du palier, voyant allumé : bleu (eau), blanc (vapeur), jaune (accès). |

## 2. Tuyaux et câbles

Ces textures sont plaquées sur de petites boîtes : un cœur de 4 à 6 px de large et des bras jusqu'aux bords du
bloc. Minecraft découpe la texture selon la position de la boîte, donc **n'importe quelle bande de 4 à 6 px prise
dans la texture doit rendre bien**. Il faut un motif longitudinal régulier, sans élément centré qui serait coupé.

| Fichier | Taille | Description |
|---|---|---|
| `blocks/fluid_pipe.png` | 16×16 | Tuyau acier inox gris clair, reflet horizontal, colliers sombres tous les 4 px. |
| `blocks/drive_shaft.png` | 16×16 | Arbre en acier poli, stries de rotation, plus foncé que le tuyau. |
| `blocks/hv_cable.png` | 16×16 | Ligne haute tension : gaine noire, bagues d'isolateur céramique blanches tous les 4 px. |
| `blocks/lv_cable.png` | 16×16 | Câble basse tension : gaine orange cuivre, fil cuivre visible sur une ligne. |

## 3. Batteries

| Fichier | Taille | Description |
|---|---|---|
| `blocks/battery.png` | 16×16 | Bloc batterie plomb-acide : boîtier gris-vert, deux bornes (rouge +, noire −) en haut, jauge verte. |
| `blocks/creative_battery.png` | 16×16 | Même forme, boîtier violet, symbole infini ∞ au centre, contour doré. |

## 4. Fluide « vapeur détendue »

| Fichier | Taille | Description |
|---|---|---|
| `blocks/fluids/exhaust_steam_still.png` | 16×16 | Vapeur grise pâle, plus terne que `clean_steam_still.png`, volutes douces. |
| `blocks/fluids/exhaust_steam_flow.png` | 16×16 | Même vapeur, volutes orientées vers le bas. |
| `items/exhaust_steam_bucket.png` | 16×16 | Seau vanilla rempli de vapeur grise pâle (même style que les autres seaux du mod). |

Total : 37 fichiers. Les 12 de la coque formée, les 9 ports formés et le verre sont prioritaires : on les voit dès qu'on construit un réacteur.

## 5. Manuel de l'ingénieur (`manual/fr_FR.json`, `manual/en_US.json`)

Les deux livres doivent garder la même structure. À changer :

- **Chapitres réacteur MK1/MK2/MK3** : plus besoin de coller la turbine au contrôleur. Ordre de montage conseillé :
  1. fermer la coque ;
  2. remplacer des blocs de coque par un **port d'eau**, un **port de vapeur** et, si besoin, un **port d'accès** ;
  3. tirer un **tuyau** du port de vapeur à la turbine, et du condenseur au port d'eau.

  On peut mettre du **verre de réacteur** n'importe où dans la coque (recette : casing + 2 verres → 2). Quand la structure
  est valide, la coque change de texture selon le palier (cadre sur les arêtes). Clic droit à main nue sur un port : il dit s'il est relié.
  Turbine et tuyau peuvent aussi toucher directement le contrôleur.
- **Chapitre électricité** : nouvelle chaîne `turbine → arbre de transmission → alternateur → ligne HT → sous-station → câble BT → machines`.
  Chaque maillon peut aussi être collé au suivant. Aucun raccourci n'est possible : par exemple, un câble BT branché sur
  un alternateur ne reçoit rien.
- **Condenseur** : la turbine envoie sa vapeur détendue par tuyau (ou directement si collé). Le condenseur rend l'eau
  déminéralisée au tuyau, qui la ramène au port d'eau.
- **Batteries** : la batterie se charge sur la sous-station ou le câble BT (vide à la pose, 1 000 000 RF, 10 000 RF/t).
  La batterie créative, sans recette, alimente des machines pour les tests.
- **Recettes** (affichées en direct par le livre, il suffit de les citer) :
  - tuyau ×4 : `acier, verre, acier` ;
  - arbre ×4 : 3 acier en colonne ;
  - ligne HT ×6 : isolateurs céramique et cuivre ;
  - câble BT ×6 : laine et cuivre ;
  - batterie : plomb, cuivre, redstone ;
  - ports : casing + tuyau + cuivre (eau), casing + tuyau + 2 acier (vapeur), casing + entonnoir (accès) ;
  - verre de réacteur ×2 : casing + 2 verres.
- **Diagnostic** : clic droit à main nue sur la turbine, le condenseur, une batterie ou un port affiche l'état dans le chat.
