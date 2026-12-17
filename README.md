# minecraft-reactor-mods — New Reactors

Mod Minecraft Java : cycle du combustible nucléaire complet et réacteurs multiblocs MK1 → MK3,
inspiré de Big Reactors / Extreme Reactors, avec une physique simplifiée mais réaliste.

| | |
|---|---|
| Loader / version | Forge **1.10.2** (`12.18.3.2511`), Java 8 |
| Version du mod | `0.1.0` |
| Énergie | Forge Energy (affichée en RF/t) |
| Langues | fr_FR, en_US |

## Contenu

- **Minerais et matériaux** : 14 minerais (uranium, zircon, fluorite, soufre, bore, plomb, cuivre, nickel, étain, chrome, argent, ilménite, baryte, Nébrium), alliages (acier, acier allié, acier HP, Zircaloy, Inconel, électrum), béton baryté.
- **Cycle du combustible** (10 machines × MK1/MK2/MK3) : concasseur, lixiviation, conversion UF₆, centrifugeuse, frittage, piscine de refroidissement, PUREX, distillateur, mélangeur, fonderie à induction. Données matière suivies (pureté, enrichissement, burnup), faces d'entrée/sortie configurables.
- **Réacteurs multiblocs** : MK1 graphite-eau, MK2 REB, MK3 EPR (gabarits 9 / 15 / 30 blocs par axe). k_eff, barres de contrôle, SCRAM, pompes, pressuriseur et injection de bore (MK3), télémétrie complète.
- **Nébrium** (matériau fictif) : minerai rare de l'End (dans la pierre de l'End), fonderie → Nébrium fondu → centrifugeuse MK3 → enrichi + appauvri (retraité en acide borique). Ports Nébrium MK3 (entrée d'enrichi, sortie d'appauvri ; 5 mB/s) : production jusqu'à ×3 (chaleur et usure en plus), boost et jauge d'enrichi affichés sur le contrôleur. Outils niveau 4 et armure booster (effets par pièce + bonus de set, invisibles : ni particules ni icônes).
- **Logistique** : ports combustible entrée (neufs seulement) / sortie (usés + corium éjectés), câble d'objets, extracteur à filtre (petit embout entre l'inventaire et le câble). Réservoirs vitrés (acier 16 000 mB, Nébrium 64 000 mB) où l'on voit le fluide monter, sortie par le fond puis par les côtés vers tuyaux/machines/ports, vanne redstone. Les deux réservoirs acceptent tous les fluides ; le Nébrium ronge le tuyau acier : tuyau Nébrium obligatoire. Eau, bulles et vapeur visibles dans la cuve. Les 13 fluides posés sont animés (ondulation au repos, écoulement qui défile, `tools/fluid_animation.py`) ; eau, acides clairs, solvant et vapeurs translucides.
- **Accidents** : seuils de chaleur, fusion du cœur → corium, cratère proportionnel au palier et à la taille (rayon MK1 10–15, MK2 30–45, MK3 50–75 blocs) fond vitrifié (trinitite), terre contaminée jusqu'à 2 R, zone contaminée 1,5 R (MK1/MK2), cœur à sec ×4 (fusion 30 s à pleine puissance), core catcher (MK3) : le corium y tombe, récupérable sous 30 % de chaleur. Pressuriseur MK3 alimenté en RF.
- **Démarrage sans autre mod** : chaudière de démarrage (charbon / bois / lave + eau → vapeur) → turbine MK1 → alternateur → sous-station → machines MK1 (≈ 176 RF/t par chaudière).
- **Chaîne électrique** : réacteur → turbine (MK1–3) → alternateur (cuivre / électrum / supraconducteur) → sous-station → câbles. Condenseur + tour aéroréfrigérante, prise d'eau par sources ou tuyau. Eau déminéralisée consommée proportionnellement à la puissance (= condensat rendu : boucle fermée).
- **Raccordements (à la Big Reactors)** : ports d'eau / vapeur / accès / électrique dans la coque, tuyau, arbre de transmission, ligne HT, câble BT. Plus besoin de coller les blocs. Coque « formée » quand la structure est valide : cadre sur les arêtes, teinte selon le palier MK1/MK2/MK3. Verre de réacteur (hublot) : on voit les barres de combustible et de contrôle à l'intérieur. Cadre en casing obligatoire. Les machines poussent leurs fluides dans les tuyaux ; le distillateur pompe l'eau d'une source collée. GUI pour turbine, condenseur, alternateur, sous-station ; les ports ouvrent le GUI du réacteur. Batterie (vide à la pose) et batterie créative (source infinie, sans recette).
- **Radioprotection** : dose (mSv/h), blindage plomb/béton par raycast, masque NRBC (chaque pièce protège un peu, tenue complète ×0,1, + HEPA ×0,02), nausées qui passent vite hors zone, message de chat qui donne la source quand elles commencent, barre d'action avec le temps restant, dose bornée à 2 000 mSv et remise à zéro à la mort. Le réacteur en marche n'irradie pas : ce sont les assemblages usés dans l'inventaire.
- **GUI** : charte commune (jauges graduées, écran de valeurs, LED d'état, boutons plats), générée par script.
- **Manuel de l'ingénieur** : livre in-game, recettes lues en direct.

## Statut

- [x] Loader et version : Forge 1.10.2
- [x] Projet Gradle (ForgeGradle), build et tests JUnit hors ligne
- [x] Contrôleur + validation multibloc (MK1/MK2/MK3)
- [x] Production d'énergie et chaîne turbine → alternateur → sous-station
- [x] Combustible, chaîne des machines, déchets (PUREX, MOX, fûts)
- [x] Sécurité : SCRAM, surchauffe, corium, contamination
- [x] GUI machines + réacteur (charte `docs/GUI_STYLE.md`)
- [ ] **Validation en jeu** (rien n'est encore testé en jeu)
- [x] Textures 16×16 intégrées, lots 1 à 4 (minerais sur pierre vanilla, machines orientées avec face allumée, objets, armure, verre, contrôleurs, conduits) — à valider en jeu
- [x] Sons synthétisés (`tools/gen_sounds.py`) : concasseur, turbine, alarme du réacteur, Geiger ; machines orientées avec face avant allumée en marche
- [x] Lingots (17) et poudres (9) : sprites vanilla du fer et de la redstone recolorés au chargement (`client/VanillaItemPalettes.java`), suivent le pack de ressources ; les PNG du mod servent de repli
- [x] Seaux des 13 fluides : seau d'eau vanilla pixel pour pixel, seule l'eau prend les teintes du fluide (`BucketSprite`, même classe) ; aperçu `docs/gui/seaux_vanilla.png`
- [x] Compatibilité vanilla / Forge des seaux : seau vide ramasse nos sources, distributeurs, FluidUtil et réservoirs d'autres mods (`NRBucket`, FluidContainerRegistry), lave au seau dans nos réservoirs
- [ ] Équilibrage après tests

## Build

```bash
JAVA_HOME=/usr/lib/jvm/java-8-openjdk-amd64 ./gradlew --offline test build
```

Jar : `build/libs/`. Contenu généré (lang, modèles, blockstates, textures, `ModItems`/`ModBlocks`/`ModFluids`, GUI) :

```bash
python3 tools/gen_content.py
```

Ne pas éditer à la main les fichiers générés (`.lang`, textures GUI, `GuiLayouts.java`…) : modifier `tools/gen_content.py` / `tools/gui_layouts.py`.

## Site web du manuel

Le livre en jeu existe aussi en site statique (`site/`, FR par défaut + EN) : thème Minecraft cuivre, mise en page adaptée PC / tablette / téléphone (menu burger ≤ 900 px), texte en Inter (local, OFL), recherche plein texte, index des objets avec recettes, blocs et réacteurs MK1 / MK2 / MK3 en 3D (three.js, à partir des modèles JSON du mod).

- **Guide du débutant** (`#/guide`) : le mod en 13 étapes (outils, minage, machines, chimie, combustible, réacteur, refroidissement, courant, condenseur, sécurité, déchets, paliers, Nébrium), avec une vue 3D qui suit la lecture.
- Crafts et procédés animés partout : ingrédients qui tombent dans la grille, flèche de progression, four allumé, machine en marche (FE + barre), cuves en mB qui se vident et se remplissent. Survol = figé sur l’état complet.
- Fiche objet : arbre « Comment l’obtenir » dépliable jusqu’aux matières de base (crafts, four, procédés machine, recettes alternatives).
- Pages 3D interactives : **Centrale 3D** (réacteur → turbine → alternateur → sous-station → machines, flux animés et étapes numérotées), **Salle des machines** (toutes les familles et paliers MK1-3, recette, process et GUI au clic), **Réacteurs 3D** (montage pas à pas, couches, vue éclatée, coupe), **Crafts** (toutes les recettes par catégorie).
- Commandes 3D : clic gauche = tourner, clic droit / Maj = déplacer, molette / pincer = zoom, double-clic = recentrer, ⛶ = plein écran. Survol = nom du bloc, clic = fiche de l’objet.
- Ouvrir `site/index.html` directement (aucun serveur requis, données embarquées) ou publier le dossier `site/` sur GitHub Pages.
- Régénérer après une modification du mod :

```bash
python tools/build_site.py
```

  Le script lit `lang/*.lang`, `manual/*.json`, `models/`, `blockstates/`, `textures/`, `ModRecipes.java`, `ReactorTier.java` et `VanillaItemPalettes.java`, puis régénère `site/data/` (dont `recipes.json`), l’atlas de textures, les icônes isométriques et les rendus de réacteurs. Options : `--no-render`, `--no-bundle`, `--offline`.
- Prérequis du build : Python 3 + Pillow ; `cd tools && npm i` (esbuild, three) et Playwright pour le rendu des PNG. Sans eux, les PNG et `site/js/viewer.bundle.js` déjà générés restent utilisables.
- Textures Minecraft : le build lit le jar 1.10.2 (`~/.gradle/caches/…` ou téléchargé dans `tools/.cache/`, jamais commité) et en dérive les lingots / poudres / seaux recolorés et les icônes vanilla. Ces dérivés (`site/data/vanilla.js`, `site/img/vanilla/`, quelques dizaines de petites images recolorées à partir de sprites Mojang) sont commités à la demande du propriétaire pour que GitHub Pages affiche le rendu du jeu ; ce sont des assets Minecraft, à retirer si le dépôt doit rester libre de droits. Sans jar et sans ces fichiers, le site retombe sur les PNG du mod.
- Captures de contrôle : `node tools/render_site.js --captures` (dans `docs/site_captures/`).

## Documentation

| Fichier | Contenu |
|---|---|
| `docs/DESIGN.md` | Game design : cycle, réacteurs, thermique, chaîne électrique, crafts, état d'implémentation |
| `docs/ARCHITECTURE.md` | Architecture du code |
| `docs/GUI_STYLE.md` | Charte GUI (palette, grille, composants, réacteur) |
| `docs/gui/mockups/` | Maquettes générées (`tools/gui_mockup.py`) |
| `docs/gui/manual/` | Captures du manuel (livre 2 pages) dans le vrai client (`client/DevShots`) |
| `docs/AUDIT_2026-12-17.md` | Audit complet du 17 décembre : constats et propositions |
| `docs/COMPAT_BEYOND.md` | Compatibilité FTB Beyond 1.10.2 : minerais en double coupés, dictionnaire, vapeur `steam`, points à tester |
| `docs/TESTS_EN_JEU.md` | Checklist de validation en jeu, étape par étape |
| [Notes pour ChatGPT et Claude](docs/NOTE_MODIFICATIONS_IA.md) | Historique des modifications et vérifications à reprendre |
| `textures_ia/` + `tools/import_folder.py` | Dépôt des images IA et import en lot |
| `docs/TEXTURES_PROMPTS.md` | Prompts d'images pour les 155 textures + import (`tools/import_texture.py`) |
