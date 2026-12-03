# Demande à ChatGPT : textures et manuel des raccordements

Claude a ajouté le raccordement « à la Big Reactors » (voir `docs/DESIGN.md` §5.1). Les blocs existent en jeu avec des
textures provisoires (couleur unie + liseré). Il reste deux choses, pour ChatGPT :

1. Dessiner les 21 textures ci-dessous.
2. Mettre à jour le manuel (FR et EN).

Règles du dépôt :
- **Ne pas lancer `tools/gen_content.py --gui`** : ce mode régénère les fonds GUI.
- `python3 tools/gen_content.py` sans option ne touche plus aux GUI et n'écrase jamais une texture existante.
- Les modèles des tuyaux et câbles (`models/block/*_core.json`, `*_side.json`, `blockstates/fluid_pipe.json`, etc.)
  sont faits à la main : ne pas les remplacer par des `cube_all`.
- Après le travail, ajouter une entrée datée dans `docs/NOTE_MODIFICATIONS_IA.md`.

Prompt de style : celui de `docs/TEXTURES_PROMPTS.md` §0.1. Import : `tools/import_texture.py <image> blocks/<nom>`.

## 1. Coque du réacteur : normale et formée

Quand la structure est valide, le contrôleur bascule toute la coque en version « formée ». Les deux versions doivent se
raccorder bord à bord : sur une face de 5×5 blocs, la version formée doit donner un mur continu, sans cadre répété à
chaque bloc. Elle a aussi un fin liseré vert lumineux, comme un réacteur sous tension.

| Fichier (`src/main/resources/assets/newreactors/textures/`) | Taille | Description |
|---|---|---|
| `blocks/reactor_casing.png` | 16×16 | **Déjà fait.** À garder comme référence de style (acier gris foncé, rivets). |
| `blocks/reactor_casing_formed.png` | 16×16 | Même acier, sans rivets de coin. Joints alignés pour un mur continu, petite ligne verte lumineuse au centre. |
| `blocks/reactor_water_port.png` | 16×16 | Casing avec une bride ronde au centre et une vanne bleue (entrée d'eau). |
| `blocks/reactor_water_port_formed.png` | 16×16 | Même port, version formée : fond de casing formé, voyant bleu allumé. |
| `blocks/reactor_steam_port.png` | 16×16 | Casing avec une bride ronde au centre, sortie blanche/gris clair, petites flèches vers l'extérieur. |
| `blocks/reactor_steam_port_formed.png` | 16×16 | Même port, version formée, voyant blanc allumé. |
| `blocks/reactor_access_port.png` | 16×16 | Casing avec une trappe carrée jaune et noire (chargement des assemblages). |
| `blocks/reactor_access_port_formed.png` | 16×16 | Même trappe, version formée, voyant jaune allumé. |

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

Total : 21 fichiers. Les 7 de la catégorie « formé » et des ports sont prioritaires, car on les voit dès qu'on construit un réacteur.

## 5. Manuel de l'ingénieur (`manual/fr_FR.json`, `manual/en_US.json`)

Les deux livres doivent garder la même structure. À changer :

- **Chapitres réacteur MK1/MK2/MK3** : plus besoin de coller la turbine au contrôleur. Ordre de montage conseillé :
  1. fermer la coque ;
  2. remplacer des blocs de coque par un **port d'eau**, un **port de vapeur** et, si besoin, un **port d'accès** ;
  3. tirer un **tuyau** du port de vapeur à la turbine, et du condenseur au port d'eau.

  Quand la structure est valide, la coque change de texture. Clic droit à main nue sur un port : il dit s'il est relié.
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
  - ports : casing + tuyau + cuivre (eau), casing + tuyau + 2 acier (vapeur), casing + entonnoir (accès).
- **Diagnostic** : clic droit à main nue sur la turbine, le condenseur, une batterie ou un port affiche l'état dans le chat.
