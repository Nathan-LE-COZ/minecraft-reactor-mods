# Demande ChatGPT : textures, lot 4 (minerais, objets, armure, verre, contrôleurs, conduits)

Branche **`textures-lot4`**, partie de `textures-lot3` : elle contient les lots 1 à 3. Nathan : « go refaire les minerais, l'armure, le livre, les pales, les bruts, le corium, les déchets, les assemblages, les fûts, tête de barre, roulement, bobines, enroulement, isolateur, cartouches, Geiger, dosimètre, clé, iodure, le verre, les contrôleurs, les câbles et tuyaux ».

**Ne pas committer avant le « go » de Nathan.** Livre **une étape à la fois** (§6) : 56 textures en une seule passe, ça se fait couper.

## 0. Déjà fait, NE PAS TOUCHER

- Lingots, poudres et seaux : lot 2 b et lot tuyaux / seaux. Les lingots et les poudres sont recolorés au chargement depuis les sprites vanilla.
- Machines, blocs énergie et annexes, ports non formés, tube de zircaloy, arbre de turbine : lot 3.
- Coque formée et non formée, béton baryté, tour, pastilles, GUI, fluides.

## 1. Règles communes (mêmes que lots 2 à 3)

- Script Python, **une carte ASCII de 16 lignes de 16 caractères par texture**, une palette par matière. Pas de rectangles générés.
- PNG RGBA, noms exacts. Aucun JSON ni Java. Pas de `gen_content.py --gui`.
- Style vanilla 1.10.2, mais original : une idée par texture, 3 matières au maximum, lumière en haut à gauche, contour sombre de 1 px sur les objets.
- **Objets** (`textures/items/`) : 16×16, fond transparent, **alpha binaire** (0 ou 255), silhouette de 12 à 14 px, centrée. Les outils et objets longs sont en diagonale, du bas-gauche au haut-droit, comme les outils vanilla.
- **Blocs** (`textures/blocks/`) : 16×16 opaques, sauf le verre (§5).
- Les couleurs restent cohérentes avec ce qui existe : paliers MK1 graphite et vert, MK2 acier bleu et cyan, MK3 gris clair et jaune ; zircaloy du lot 2 b ; jaune NRBC de l'armure actuelle.

## 2. Étape A : minerais et matières (19)

| Fichier | Attendu |
|---|---|
| `blocks/` les 13 minerais : `uranium_ore`, `zircon_ore`, `fluorite_ore`, `sulfur_ore`, `nickel_ore`, `tin_ore`, `chromium_ore`, `silver_ore`, `titanium_ore`, `baryte_ore`, `copper_ore`, `boron_ore`, `lead_ore` | **Même pierre pour tous**, dans la palette de la pierre vanilla 1.10.2 (gris moyen, 4 tons, grain fin). Éclats en **amas de 2 à 4 px** avec un pixel clair et un pixel sombre, comme le fer et l'or vanilla. 4 à 6 amas, répartis sans rien sur le bord. Chaque minerai a sa couleur d'éclat et une forme d'amas parmi 3 familles, pour se distinguer aussi par la forme. Uraninite : noir de poix avec un reflet jaune-vert. Zircon : brun-rouge. Plomb : gris-bleu sombre et brillant. Les 4 refaits au lot 2 (argent, étain, zircon, titane) sont refaits aussi, pour l'homogénéité. |
| `items/raw_uraninite`, `raw_zircon`, `raw_lead`, `crushed_uraninite` | Morceaux bruts en 3 ou 4 cailloux anguleux, dans la couleur de l'éclat de leur minerai. `crushed_` = gravier fin. |
| `items/corium` | Coulée solidifiée : croûte noire craquelée avec des fissures orange incandescentes. |
| `items/vitrified_waste` | Bloc de verre sombre ambré coulé dans un conteneur en acier, vu de 3/4. |

### 2.1 Minerais sur la pierre vanilla (Nathan, après l'étape A)

- En jeu, les minerais sont maintenant composés de **2 couches** : la pierre de Minecraft (`minecraft:blocks/stone`, qui suit le pack de ressources) et, par-dessus, les éclats du mod. C'est le même principe que l'herbe vanilla. Code et modèles faits par Claude.
- Tu continues à livrer `blocks/<minerai>.png` complet, avec la **même pierre pour les 13**. Claude en extrait les éclats avec `tools/ore_overlay.py`, ce qui produit `<minerai>_overlay.png`. Ne livre pas les overlays toi-même.
- Conséquence : seuls les éclats comptent. Ils doivent rester lisibles sur la pierre vanilla, gris moyen à 4 tons. Le contour sombre de chaque amas fait partie de l'éclat.

## 3. Étape B : combustible et mécanique (16)

| Fichier | Attendu |
|---|---|
| `uo2_fuel_assembly` | Assemblage vertical : faisceau de crayons gris avec 2 ou 3 grilles d'espacement et des embouts haut et bas. Liseré jaune UO2. |
| `mox_fuel_assembly` | Même silhouette, liseré brun-rouge MOX. |
| `spent_fuel_hot` | Même silhouette, assombrie, avec une lueur Tchérenkov bleue. |
| `spent_fuel_cooled` | Même silhouette, terne et sans lueur. |
| `lead_cask_empty`, `lead_cask_sealed` | Fût de plomb cerclé, vu de 3/4. `sealed` : couvercle boulonné et trèfle radioactif jaune. `empty` : ouvert. |
| `control_rod_head` | Tête de grappe : moyeu et 6 bras, acier clair avec des pointes de carbure de bore sombres. Garde l'idée du lot 2, avec un contour plus net. |
| `bearing_high_speed` | Roulement à billes vu de face : bague extérieure, billes, bague intérieure. |
| `alternator_coil_copper`, `_electrum`, `_superconductor` | Bobine : spires sur un noyau, en cuivre, en électrum, ou supra cyan givré. Même silhouette pour les 3. |
| `transformer_winding` | Enroulement rectangulaire sur un noyau feuilleté gris, avec 2 sorties. |
| `ceramic_insulator` | Isolateur blanc à 3 ou 4 jupes empilées, avec une tige métallique. |
| `turbine_blade_mk1`, `_mk2`, `_mk3` | Pale vrillée en diagonale, avec un pied en queue d'aronde. MK1 acier, MK2 titane, MK3 superalliage cuivré avec un liseré céramique. Même silhouette pour les 3. |

## 4. Étape C : radioprotection, outils, livre, armure (13)

| Fichier | Attendu |
|---|---|
| `filter_hepa`, `filter_iodine` | Cartouche filtrante ronde vue de 3/4, avec un pas de vis. HEPA blanche, iode : bande violette. |
| `geiger_counter` | Boîtier avec un cadran à aiguille et une sonde reliée par un câble. |
| `dosimeter` | Stylo dosimètre, ou badge avec clip et fenêtre. Il doit être différent du Geiger au premier coup d'œil. |
| `reactor_wrench` | Clé de l'ingénieur en diagonale, poignée isolée aux couleurs MK1 (vert). |
| `potassium_iodide` | Plaquette de comprimés blancs sur un fond alu, avec une croix verte de pharmacie. |
| `engineer_manual` | Livre façon livre vanilla : couverture vert-gris, trèfle ou atome jaune sur la couverture, tranche de pages visible. Rien de copié du livre vanilla. |
| `hazmat_helmet`, `hazmat_chestplate`, `hazmat_leggings`, `hazmat_boots` | Icônes à la silhouette des armures vanilla : jaune NRBC, coutures sombres, visière grise et cartouche noire sur le casque, bottes et gants noirs. |
| `textures/models/armor/hazmat_layer_1.png`, `hazmat_layer_2.png` | **Garder exactement la disposition UV actuelle** (64×32, celle de l'armure vanilla) et la transparence : on ne modifie que les pixels déjà opaques. Même rendu que les icônes. |

## 5. Étape D : verre, contrôleurs, conduits (8)

| Fichier | Attendu |
|---|---|
| `blocks/reactor_glass` | Verre blindé : cadre acier de 1 px, intérieur **transparent** avec 2 ou 3 reflets en diagonale. Le bloc est rendu en `CUTOUT`, donc **alpha binaire uniquement** : un pixel est opaque ou transparent, rien entre les deux. |
| `blocks/reactor_controller_mk1`, `_mk2`, `_mk3` | Même carrosserie, rivets et voyants que les machines du lot 3, dans la palette du palier. Sur toutes les faces : un pupitre avec un écran (2 lignes de LED du liseré) et 3 boutons. |
| `blocks/fluid_pipe`, `hv_cable` | Règles du §1.1 de `DEMANDE_CHATGPT_TEXTURES_TUYAUX_SEAUX.md` : bandes A et B identiques à 90°, motif dans l'axe. **Section de 6 px : bandes de 5 à 10**, carré central de 5 à 10. Tuyau acier clair avec colliers ; HT gaine noire, liseré jaune dans l'axe, marquage jaune et noir seulement au centre. |
| `blocks/lv_cable`, `drive_shaft` | Mêmes règles, **section de 4 px : bandes de 6 à 9**, carré central de 6 à 9. BT gaine caoutchouc et cuivre visible au centre ; arbre acier poli, stries dans l'axe, collier au centre. |

- Les sections ont été vérifiées dans les modèles : `fluid_pipe_core` et `hv_cable_core` vont de 5 à 11, `lv_cable_core` et `drive_shaft_core` de 6 à 10.
- Les brides du lot 3 font 5 à 10 : le tuyau et le câble HT doivent tomber pile dedans.

## 5 bis. Étape E : faces avant allumées (27)

- `blocks/<machine>_<palier>_front_on.png` pour les 9 machines × 3 paliers. C'est la face avant **quand la machine tourne**, comme le four vanilla allumé. Code fait par Claude.
- **Même carte de pixels** que le `_front` du lot 3. Seuls changent :
  - le mécanisme : four rougeoyant, eau de la piscine plus lumineuse, cuve qui bouillonne… ;
  - les voyants de palier, plus vifs.
- Le reste de la carrosserie est identique au pixel près. Les placeholders actuels sont un `_front` éclairci automatiquement : remplace-les.
- Vérification : diff `_front` / `_front_on` limité à la zone x 3..12, y 3..10 et à la ligne 12.

## 6. Livraison, étape par étape

1. Fais **une étape (A, B, C ou D) par réponse**. Pour chaque étape :
   - planche ×8 avant/après ;
   - planche en taille réelle et ×2, sur un fond d'inventaire gris `#8B8B8B` ;
   - pour D, le tuyau et chaque câble en droit, en coude et en T, posés contre une machine du lot 3.
2. Vérifie et colle le résultat :
   - tailles ;
   - alpha binaire des objets et du verre ;
   - minerais opaques ;
   - armure : alpha identique au pixel près à l'ancienne ;
   - conduits : bande A = bande B tournée.
3. Pas de commit avant le « go » de Nathan. Ensuite, commit sur `textures-lot4` avec une note datée dans `docs/NOTE_MODIFICATIONS_IA.md`.
4. Rendu en jeu non vérifiable hors Minecraft : le signaler.
