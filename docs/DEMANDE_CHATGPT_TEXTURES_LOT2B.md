# Demande ChatGPT : textures, lot 2 b (lingots et poudres façon vanilla)

Branche `reacteurs-gabarits-corium`. Nathan, en montrant le lingot de fer et la redstone vanilla : « ingot texture par défaut de Minecraft, pourquoi faire chelou ; graphite, UO2 powder, boron powder style redstone ».

Les lingots du lot 2 ont chacun leur forme et leurs détails, ce qui ne fait pas Minecraft. Les poudres ressemblent à des galets. On revient aux gabarits vanilla : **une silhouette commune par famille, seule la palette change**.

Les dossiers sont relatifs à `src/main/resources/assets/newreactors/textures/items/`.

## 0. Règles

- Même méthode que le lot 2 : script Python, PNG RGBA 16×16, fond transparent.
- Aucun JSON modifié, noms de fichiers exacts, pas de `gen_content.py --gui`.
- Ne pas copier les PNG Mojang dans le dépôt : redessiner le gabarit dans le script (une grille 16×16 d'indices de teinte), à la même place et avec le même volume que l'item vanilla.
- Note datée dans `docs/NOTE_MODIFICATIONS_IA.md`, aperçu ×8 avant/après, plus une planche de tous les lingots côte à côte et une de toutes les poudres, avec le lingot de fer et la redstone vanilla en référence.

## 1. Lingots : gabarit du lingot de fer vanilla

Un seul gabarit pour les 17 lingots : même contour, au pixel près, même lumière en haut à gauche, même ombre en bas à droite. Le gabarit utilise 5 indices : contour, ombre, base, clair, reflet. Chaque métal fournit ses 5 couleurs, **sans aucun détail ajouté** (pas de rainure, de point, ni de liseré).

| Fichier | Teinte |
|---|---|
| `steel_ingot` | gris moyen neutre |
| `alloy_steel_ingot` | gris plus sombre, reflet bleuté |
| `high_pressure_steel_ingot` | gris anthracite |
| `inconel_ingot` | gris-jaune pâle |
| `tin_ingot` | blanc terne, légèrement crème |
| `silver_ingot` | blanc pur, reflets très clairs |
| `titanium_ingot` | gris violacé |
| `zirconium_ingot` | gris chaud **gris, pas beige** : il doit se distinguer de l'étain |
| `zircaloy_ingot` | gris-vert pâle |
| `chromium_ingot` | gris bleuté très brillant |
| `lead_ingot` | gris-bleu sombre et mat |
| `nickel_ingot` | gris-jaune clair |
| `copper_ingot` | cuivre orangé |
| `electrum_ingot` | or pâle |
| `boron_ingot` | brun-noir |
| `depleted_uranium_ingot` | gris-vert sombre |
| `reprocessed_uranium_ingot` | vert olive |

- Un fond d'inventaire gris ne doit pas avaler les lingots sombres (plomb, bore, acier HP) : leur contour reste le plus sombre et leur reflet reste visible.
- Les deux uraniums gardent la teinte actuelle si elle est déjà verte, mais prennent le gabarit.

## 2. Poudres : gabarit de la redstone vanilla

Un seul gabarit pour les 9 poudres : tas en losange, contour sombre, 3 tons de masse (clair en haut à gauche, sombre en bas à droite). Il porte **4 à 6 paillettes** de 1 px, plus claires ou contrastées, aux mêmes positions pour toutes.

| Fichier | Masse | Paillettes |
|---|---|---|
| `graphite` (prioritaire) | gris anthracite | gris argent brillant |
| `uo2_powder` (prioritaire) | noir-brun | brun-orangé terne |
| `boron_carbide_powder` (prioritaire) | noir | gris clair |
| `pu239_oxide_powder` | brun-vert olive | jaune-vert |
| `yellowcake` | jaune-orangé | jaune clair |
| `boron_dust` | brun | beige |
| `fluorite_dust` | violet pâle | blanc-violet |
| `sulfur_dust` | jaune | jaune très clair |
| `baryte_dust` | blanc cassé | blanc pur |

- Les 3 noires (graphite, UO2, carbure de bore) doivent se distinguer d'un coup d'œil par la couleur des paillettes : argent, orange ou gris.

## 3. Hors périmètre

- Les aubes, pastilles, minerais et blocs du lot 2 restent comme ils sont.
- Si d'autres items gagneraient à reprendre un gabarit vanilla (pépite, plaque, bâton), liste-les dans le compte rendu sans les refaire.

## 4. Vérification

- Les 17 lingots ont un canal alpha identique au pixel près : même silhouette. Les 9 poudres aussi.
- Rendu en jeu non vérifiable hors Minecraft : le signaler dans la note.
