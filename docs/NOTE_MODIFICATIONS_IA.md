# Notes de modification pour ChatGPT et Claude

Historique de reprise du projet New Reactors. Ajoute une entrée datée quand tu modifies le projet et indique les vérifications faites ainsi que celles qui restent à faire.

## 17 décembre 2026 — Claude — Site : mise à jour (merge `correctifs-reacteur`)

Nathan : « go » pour mettre le site à jour.
- Branche depuis `main`, fusion de `correctifs-reacteur` (chaudière, formule MK3 250 k, livre 2 pages, points d'audit I1–I5). Seul conflit : cette note (les deux séries d'entrées gardées).
- `python3 tools/build_site.py` : 214 objets, 87 blocs, 169 modèles, 134 recettes, 96 icônes, 9 rendus. Vapeur contaminée absente, chaudière présente (page objet, 3D, recette), corium → fût scellé dans « Utilisé dans », maquette GUI PUREX nouvelle charte. Bundle three.js non reconstruit (esbuild absent, `site/src` inchangé).
- `node tools/render_site.js --captures` : `docs/site_captures/` régénéré. Aucune erreur console sur les pages contrôlées.
- Reste : vérifier sur un vrai téléphone ; Pages redéploie au merge sur `main`.

## 17 décembre 2026 — Claude — Site : refonte du design (PC + téléphone)

- Design repris de la maquette (artboards Accueil / Chapitre / Index, PC et mobile). Corps de texte en Inter (woff2 locaux dans `site/fonts/`, licence OFL jointe), titres en Pixelify. Les chiffres passent en VT323 (`.d`, helper `dg()` dans `app.js`) car Pixelify rend le 5 comme un S.
- `index.html` : en-tête `.top-in` et bouton burger `#menu`. À ≤ 900 px, la nav devient un menu déroulant et la recherche se réduit à une icône. Entre 901 et 1359 px, la nav passe sur une deuxième ligne défilante.
- `app.js` : accueil réécrit (hero avec compteurs calculés depuis `NR`, onglets MK1-3 avec rendu et plage RF, 5 étapes, chaîne combustible → réseau, cartes chapitres, tableau comparatif depuis `NR.rules`, bandeau Nébrium). Chapitre : sommaire repliable `details.toc`, en-tête « Chapitre NN / total », liens en lignes numérotées `.lrow`, pager précédent / suivant. Index des objets : cartes `.ocard` et compteurs par catégorie. Pied de page rempli en JS. Nouvelles clés i18n FR / EN.
- `style.css` réécrit : jetons de thème, composants, media queries 900 / 380 px. Les règles des visionneuses 3D, crafts, flux, guide et arbre sont conservées. Mouvement réduit respecté.
- Vérifié (Chromium headless, 1440 et 390 px) : 0 erreur JS et 0 débordement horizontal sur accueil, chapitre, objets, fiche objet, guide, réacteurs 3D, centrale, salle des machines. Le `.stage` de base a dû être remis après la réécriture, sinon le canvas grandissait sans fin.
- Reste à faire : vérifier en FR et EN sur un vrai téléphone, et mettre à jour `docs/site_captures/` (`node tools/render_site.js --captures`, pas lancé).

## 6 décembre 2026 — Claude — Site : symbole radioactif sur les coins (merge `correctifs-reacteur`)

- Fusion de `d9001af` : plus de variante `face_sign`, le symbole est sur les 8 coins seulement. Retour à 361 textures du mod et 165 modèles ; atlas, icônes et rendus régénérés. Le rendu MK3 montre le symbole aux coins.
- Le tirage pondéré ajouté à `resolveState` reste en place (inutilisé tant qu'aucun blockstate n'a de variantes).

## 6 décembre 2026 — Claude — Site : coque de réacteur industrielle (merge `correctifs-reacteur`)

- Fusion des 3 commits de coque (bandes de danger, plaques, panneau radioactif) et des 12 textures de ports MK1-3 : 364 textures du mod, 168 modèles. Atlas, icônes (93) et rendus de réacteurs (9) régénérés.
- `site/src/viewer.js` : `resolveState` gère les variantes pondérées (`weight`) avec un tirage stable par position, comme le jeu (panneau radioactif 1 face sur 13). Sans graine (icônes), première variante.
- Vérifié : rendu MK3 et guide en Chromium headless, captures `docs/site_captures/` mises à jour. Le panneau est tiré au hasard par bloc, donc sa position diffère de celle du jeu.

## 6 décembre 2026 — Claude — Site : textures recolorées publiées (décision du propriétaire)

- Sur demande explicite du propriétaire (option « A »), `site/data/vanilla.js` et `site/img/vanilla/` ne sont plus ignorés par git : lingots (17), poudres (9), seaux (14) recolorés comme en jeu et icônes d'ingrédients vanilla sont servis par GitHub Pages. Le jar Minecraft lui-même n'est pas commité (`tools/.cache/` reste ignoré).
- Cela déroge à la consigne initiale de `DEMANDE_SITE_MANUEL.md` (« ne pas committer de textures Mojang ») : ce sont des sprites Mojang recolorés, donc à retirer (`git rm`, remettre les deux chemins dans `.gitignore`) si le dépôt doit être public sans assets Minecraft.
- README (section site) et docstring de `tools/build_site.py` mis à jour. Build relancé : sortie identique aux fichiers déjà commités, hors les deux chemins ajoutés.

## 5 décembre 2026 — Claude — Site : mise à jour Nébrium et seaux (merge `correctifs-reacteur`)

- Le site GitHub Pages ne contenait pas les 21 commits de `correctifs-reacteur` (Nébrium, fonderie, réservoirs, tuyau Nébrium, ports Nébrium, seaux) : la branche était fusionnée dans la branche du site, `main` ne l'avait pas. Après fusion : 212 objets (+27), 84 blocs, 165 modèles, 132 recettes, 118 apparitions, 361 textures du mod.
- `tools/build_site.py` : parse des variables locales `Object n = "ingotNebrium", …;` de `registerNebriumGear()` (recettes d'outils et d'armure). Port de `BucketSprite` (seau d'eau vanilla recoloré par 5 quantiles de la texture du fluide, gaz : coulures retirées + volutes) ; port vérifié sur les deux cas de `VanillaItemPalettesTest` (masque, quantiles). Nébrium (lingot, poudre) repris des palettes Java. Catégories : outils et armure en « Sécurité & outils », réservoirs en « Électricité & transport ».
- Site : fonderie à induction ajoutée à la salle des machines (10 familles), procédés du chapitre Nébrium (texte du manuel : concasseur, fonderie, centrifugeuse MK3, mélangeur) dans l'arbre « Comment l'obtenir » et les fiches machine, étape 13 « Le Nébrium (MK3) » du guide, ports Nébrium sur la fiche réacteur MK3.
- Limite connue : lingots, poudres et seaux recolorés dépendent du jar Minecraft (non publié) ; sur GitHub Pages, ils s'affichent avec les PNG du mod, pas avec le rendu du jeu. Même chose pour les icônes d'ingrédients vanilla.
- Vérifié (Chromium headless, `file://`) : 0 erreur console sur toutes les routes testées (guide, machines, chapitre Nébrium, fiches Nébrium, crafts, interfaces, recherche), FR et EN.

## 5 décembre 2026 — Claude — Site : guide du débutant, crafts animés, arbre de fabrication

- `#/guide` : 12 étapes (FR / EN), vue 3D collante qui change de scène au défilement (cadrage auto sur 360°, angle par scène), procédés et crafts de chaque étape. Textes tirés du manuel (`manual/*.json`) : chiffres repris tels quels (couches Y, puretés, débits, doses).
- Crafts animés (établi, four avec flamme) et procédés animés (cuves colorées par la couleur moyenne de la texture du fluide, calculée par `build_site.py`, champ `color` des fluides). Pause au survol ; `prefers-reduced-motion` = état figé.
- Fiche objet : arbre « Comment l’obtenir » (recettes + procédés du manuel, anti-boucle, alternatives ⇄, matières de base).
- Viewer : `fitBox` (cadre auto), `az` / `elev` / `zoom` par mise à jour, demi-hauteur adaptée aux cadres étroits. CSS : chiffres de Pixelify remplacés par VT323 (le « 2 » se lisait « 8 »), en-tête compact sur mobile.
- Vérifié (Chromium headless, `file://`) : 0 erreur console sur toutes les routes, FR et EN ; mobile 390 px sans débordement. Captures `11_*`, `11b_*`, `11c_*`, `12_*`, `7b_*`. Reste à vérifier : fluidité sur GPU réel et tactile.

## 5 décembre 2026 — Claude — Site : refonte 3D interactive

- Nouvelles pages : `#/centrale/mkN` (diorama complet de la centrale, 12 étapes numérotées, flux animés vapeur / eau / chaleur / rotation / HV / LV), `#/machines` (salle des machines 3×3 familles × 3 paliers, panneau recette + process + maquette GUI), `#/crafts` (toutes les recettes filtrables). Accueil : diorama en héros + cartes « Explorer en 3D ».
- Réacteurs : curseur de montage (6 étapes + animation), curseur de couches, survol et clic sur chaque bloc. Viewer : pan (droit / Maj), pinch, double-clic, plein écran, surbrillance du bloc survolé, étiquettes HTML projetées, particules de flux, sol en béton baryté.
- Vérifié (Chromium headless, `file://`) : 0 erreur console sur toutes les routes, survol → nom, clic → fiche (`#/o/reactor_casing`), pan / zoom / coupe / montage OK, bascule EN OK. Captures `docs/site_captures/8_*`, `9_*`, `10_*`, `4b_*`. Reste à vérifier : fluidité sur GPU réel et tactile sur mobile physique.

## 5 décembre 2026 — Claude — Site web du manuel (`site/`)

- Site statique FR / EN : accueil (3 paliers, chaînes de production tirées des blocs `process`), un chapitre par chapitre du livre, recherche plein texte, index des objets (icône, nom, recette, page du manuel), page par objet, galerie des maquettes GUI.
- 3D three.js (`site/src/viewer.js`, bundle IIFE `site/js/viewer.bundle.js`) : modèles JSON Minecraft interprétés (elements, faces, uv, rotations blockstate, multipart des tuyaux et câbles), `NearestFilter`, face avant allumée, paliers MK1-3, raccords. Réacteurs : gabarit 5×5×5 par défaut (98 positions), intérieur réglable jusqu’aux limites de `ReactorTier`, vue éclatée, coupe X/Y/Z, ports, verre, barres (`RodLayout`) et eau / vapeur en illustration.
- `tools/build_site.py` : parse lang, registre `init/Mod*.java`, `ModRecipes.java` (114 recettes -> `site/data/recipes.json`), modèles, palettes `VanillaItemPalettes` (lingots et poudres recolorés depuis le jar 1.10.2, repli sur les PNG du mod). `tools/render_site.js` : icônes de blocs, rendus des réacteurs et captures (Playwright).
- Aucun fichier du mod ni ressource du jeu modifié. Seuls `README.md`, `.gitignore` et cette note changent en dehors de `site/`, `tools/` et `docs/site_captures/`.
- Seaux : les PNG du mod sont utilisés tels quels (pas de recoloration au build : aucune palette de seau dans le code).
- Vérifié : rendu Chromium headless (WebGL logiciel) en `file://`, aucune erreur console ; 84 icônes ; 9 rendus de réacteur. Reste à vérifier : rendu sur GPU réel et mobile physique ; pas de test des textures animées (aucun `.mcmeta` dans le mod, code prêt).
## 17 décembre 2026 — Claude — Points d'audit I1–I5

Nathan : « Go points audit ».
- I1 : vapeur contaminée supprimée (`ModFluids`, `TabOrder`, `FluidLook`, `VanillaItemPalettes`, `gen_content.py`, `fluid_animation.py`, `gen_texture_prompts.py`, blockstate / modèle / textures). 13 fluides.
- I2 : `MachineTile.converterFeed` accepte le lingot d'U retraité (+ HF → UF6 naturel) ; recette sans forme fût vide + corium + lingot de plomb → fût scellé ; `audit_obtain.py` à jour.
- I3 : `MachineTile.dumpTank`, `ContainerMachine.BTN_DUMP` (10 + source), Maj+clic sur jauge dans `GuiMachine`, ligne d'aide dans l'infobulle.
- I4 : `gui/MachineRecipeHint` (lignes de recettes localisées + objets fantômes), infobulle sur la flèche / le slot vide.
- I5 : PUREX sur la grille commune (`gui_layouts.py`, `GuiLayouts` régénéré via `gen_content.py --gui`, branches PUREX retirées de `GuiMachine` / `ContainerMachine` / `gui_mockup.py`, `GuiLayoutsTest` adapté + contrôle flèche/slots). Clés lang `io.input`, `io.outputs`, `progress` supprimées (inutilisées).
- M2 : laissé tel quel.
- Manuel FR/EN : lingot retraité → conversion, corium → fût, aide GUI machines.
- Vérifié : build + 151 tests OK ; seul `machine_purex.png` change au pixel près parmi les fonds GUI ; maquette PUREX contrôlée ; serveur dédié : 175 objets / 100 blocs, tout obtenable (hors batterie créative), corium et lingot retraité ont un usage, démarrage sans RF OK. Un monde existant avec la vapeur contaminée demande `/fml confirm` au chargement (attendu).
- Reste : tests en jeu (`TESTS_EN_JEU.md`, section « Points d'audit I1–I5 »), objets jamais cités dans le manuel.

## 17 décembre 2026 — Claude — Manuel en livre ouvert 2 pages

Nathan : « Oui livre 2 pages ».
- `GuiManual` : double page (gauche + droite d'un même chapitre), largeur de page 172, 8 icônes par ligne, flèches dessinées à l'encre, « Sommaire » en tête de page droite, numéros en pied, navigation par double page, paragraphes ≤ 2/3 de page non coupés. Ancien fond `engineer_manual.png` supprimé.
- Fond `engineer_manual_book.png` dessiné par `tools/manual_book_texture.py` (aucune texture Mojang).
- Manuel FR : « Volume d'air » → « Volume » (tableaux des plans, colonne tronquée).
- `client/DevShots` (dev, inactif sans `-Dnewreactors.shots`) : captures du manuel dans le vrai client sans joueur. Le client tourne ici hors ligne sous Xvfb (`runClient -x getAssets`, assets en cache, pas de son).
- Vérifié : captures réelles (sommaire, premier démarrage, plan MK1, courant, machines, toutes les recettes) dans `docs/gui/manual/` ; build OK.
- Reste : test en jeu avec joueur (échelles GUI), citer les 51 objets absents du manuel.

## 17 décembre 2026 — Claude — Chaudière de démarrage + nouvelle formule de production

« Go » de Nathan sur les propositions B1 et B2 de l'audit (`docs/AUDIT_2026-12-17.md`, section 5).
- Formule réacteur (`ReactorPhysics.outputRf`) : taille = ∛volume / côté max du palier (`sizeFactor`), usure = 1 jusqu'à 70 % puis linéaire jusqu'à 0,5 (`wearFactor`). MK3 10 M → 250 k RF/t (`ReactorTier`), turbine MK3 150 k mB/t (`TurbineTier`), `MWTH_PER_RF` 0,018 (MK3 ≈ 4 500 MWth inchangé). Eau MK3 125 mB/t, réservoir 10 000 mB.
- Chaudière de démarrage `fuel_boiler` : `BoilerModel` (pur Java + test), `BoilerTile`, `BoilerBlock` (orienté, façade allumée), `ContainerBoiler` / `GuiBoiler` (GUI id 12), recette `CCC/CBC/IFI`, lang FR/EN et modèles via `tools/gen_content.py` (`ORIENTABLE_BLOCKS`), fond GUI `tools/gui_layouts.py` (`boiler_background`), textures `tools/boiler_textures.py` (dessinées, rien de Mojang).
- Manuel FR/EN : « Premier démarrage » explique la chaudière (recette + chaîne), tableaux MK3 et texte de production à jour.
- Log de démarrage : compte réel du registre (M1).
- `tools/audit_obtain.py` : chaudière dans le graphe + contrôle « démarrage sans RF ».
- Vérifié : build + 151 tests OK ; serveur dédié lancé, chaudière enregistrée avec sa recette, démarrage sans RF OK, 174/176 obtenables (vapeur contaminée orpheline, batterie créative).
- Reste : tests en jeu (`TESTS_EN_JEU.md`, section du 17 décembre), points I1–I6 / M2 de l'audit, sens de « manuel comme le livre ».

## 17 décembre 2026 — Claude — Audit complet (aucune correction)

Demande de Nathan : tout vérifier avant de corriger. Rapport : `docs/AUDIT_2026-12-17.md`.
- Ajout outil : `core/AuditDump` (postInit, inactif sans `-Dnewreactors.audit=<fichier>`) écrit registre, dictionnaire, recettes établi / four ; `tools/audit_obtain.py` vérifie l'obtention en survie.
- Serveur dédié lancé ici (`./gradlew --offline runServer -x getAssets`, `run/eula.txt`) : chargement sans erreur.
- Constats bloquants : démarrage impossible sans énergie externe ; production réacteur trop faible (taille en volume + usure linéaire). Importants : vapeur contaminée orpheline, uranium retraité / corium sans usage, réservoir d'entrée unique (conversion, mélangeur), GUI sans indication de recette, PUREX hors charte, manuel incomplet.
- En attente : choix de Nathan (démarrage, formule de production, design du manuel).

## 6 décembre 2026 — Claude — Vérification lot 2 de jars (ER, DE, Flux, XNet, AE2, RS, XU2, Railcraft)

Jars fournis par Nathan, inspectés avec `javap` (scratchpad, rien de commité). Aucun changement de code nécessaire.

| Mod | Ce qui est testé sur nos blocs | Résultat |
|---|---|---|
| Extreme Reactors 0.4.5.30 (port de puissance RF) | `PowerTapForgeHandler` : Forge Energy sur la face extérieure (`hasCapability`), pousse sans test `canReceive` ; `PowerTapRedstoneFluxHandler` en parallèle | OK : batterie, câble BT, machines reçoivent |
| Draconic Evolution 2.1.5 + BrandonsCore | Cristaux I/O, flux gate, stabilisateur : `brandonscore.lib.EnergyHelper` = RF puis Forge Energy `canReceive` | OK. Pylône de l'Energy Core : RF seul et passif (ne pousse pas) → passer par un cristal I/O |
| Flux Networks 1.2.5 | Plug / point : Forge Energy ; transfert via SonarCore (non fourni) | Probable OK, non vérifié jusqu'au bout |
| XNet 1.4.0 | Connecteur : Forge Energy `canExtract` / `canReceive` (+ RF) ; objets / fluides par capability | OK (extraction de nos batteries possible) |
| AE2 rv4, Refined Storage 1.2.26, Extra Utilities 2 1.5.2 | Forge Energy + capabilities objets / fluides (+ IInventory) | OK |
| Railcraft 10.1.2 | Fluides par capability, objets surtout IInventory, RF | OK (`Caps` gère IInventory) ; vapeur Railcraft `steam` acceptée par nos turbines |
| Refined Relocation 2.1.27 | Objets par capability | OK |

Limite connue : nos blocs ne *tirent* pas l'énergie des sources passives (pylône DE) ; il faut un câble / cristal qui pousse.

## 6 décembre 2026 — Claude — Vérification web : autres mods à câbles du pack

Liste croisée avec `mods_info.txt` (instance de Nathan). Jars récupérés sur mavens publics et inspectés (`javap`) :
- Immersive Engineering 0.10-60-122 (pack : 0.10-61) : `EnergyHelper.isFluxReceiver/insertFlux` = IFlux IE, RF, puis Forge Energy `canReceive` → OK. Toutes ses tiles d'énergie exposent Forge Energy sauf le paratonnerre (pousse, OK).
- TechReborn 2.1.17.233 + RebornCore 2.13.6.142 : câbles = API RebornCore seule (ni FE ni RF) → pas raccordables, même cas qu'IC2 (refusé par Nathan). Machines TR : Forge Energy → OK.
- Non trouvables hors CurseForge (API 403) : Extreme Reactors + ZeroCore, Draconic Evolution + BrandonsCore, Flux Networks, XNet, AE2, Refined Storage, Extra Utilities 2, Railcraft. Point à vérifier : générateurs RF-only qui *poussent* (port de puissance ER, cristaux DE) ne verraient pas nos blocs (Forge Energy seulement).

## 6 décembre 2026 — Claude — Vérification sur les jars de Nathan (câbles des autres mods)

Jars fournis (zip) : Thermal Expansion 5.1.9.23, Thermal Dynamics 2.0.10.16, Thermal Foundation 2.1.5.12, EnderIO 3.1.183 + EnderCore, Mekanism / Generators / Tools 9.2.4.103, IC2 2.6.252-ex110, EnderStorage. Analyse `javap` (scratchpad, rien de commité).

| Mod | Ce que leurs câbles testent sur nos blocs | Résultat |
|---|---|---|
| EnderIO conduits énergie | `PowerHandlerUtil` → `ForgeAdapter` : capability Forge Energy sur la face ; le conduit pousse (`receiveEnergy`), reçoit via capability attachée au bundle | OK sans changement |
| Thermal Dynamics fluxduct | `DuctUnitEnergy.cacheTile` : RF `IEnergyReceiver/Provider.canConnectEnergy`, sinon Forge Energy : `canReceive` → récepteur, sinon fournisseur | OK |
| Mekanism câble universel | `CableUtils.isAcceptor` (Forge Energy `canReceive`) / `isOutputter` (`canExtract`), RF, Tesla | **Corrigé** : faces de sortie de la sous-station / alternateur étaient `canReceive=false, canExtract=false` → câble non raccordé. Maintenant `canExtract=true` (extraction 0, on pousse) |
| Thermal Expansion | Machines / cellules : RF + Forge Energy | Couvert par `Caps` |
| Objets / fluides (itemduct, fluiduct, conduits EnderIO, transporteur / tuyau Mekanism) | Capabilities `IItemHandler` / `IFluidHandler` par face | Nos tiles exposent toutes les faces + `null` : OK |
| IC2 | EU uniquement (ni Forge Energy ni RF) | Non compatible : demande un pont EU (interfaces IC2 + inscription à l'EnergyNet) |

## 6 décembre 2026 — Claude — Raccordement à tous les câbles / tuyaux / conduits

Demande de Nathan : tout doit reconnaître les câbles énergie, objets, fluides des autres mods.
- Nouveau `block/Caps` : `energy` / `fluid` / `items(te, face)` = capability sur la face, puis face `null`, puis `SidedInvWrapper` / `InvWrapper` (IInventory vanilla sans capability), puis API RF CoFH 1.10.2 (`cofh.api.energy.IEnergyReceiver`, `IEnergyConnection.canConnectEnergy`) par réflexion ; `hasEnergy` (toutes faces + RF).
- Branché partout : `ConduitBlock.connects` (raccord visuel), `ConduitTile` (livraison énergie / fluide / objets), `EnergyNodes.classify`, `ItemExtractorTile`, `BatteryTile`, `PowerTile`, `TurbineTile`, `ReactorTile` (vapeur, Nébrium, port électrique), `ReactorPortTile` (déchets), `CondenserTile`, `MachineTile`, `FluidTankTile`.
- Côté nous : toutes nos tiles exposent déjà leurs capabilities sur toutes les faces et `null`.
- Conservé : règles de chaîne `EnergyRoute` (alternateur / HT ne nourrissent pas un câble étranger).
- Non fait : EU IC2, gaz Mekanism, blocs RF-only qui poussent vers nous (il faudrait embarquer l'API RF). API RF vérifiée sur le jar CoFHCore 1.10.2-4.1.12.17 (maven.covers1624.net, `javap`) : `IEnergyReceiver.receiveEnergy(EnumFacing,int,boolean)`, `IEnergyHandler.getEnergyStored/getMaxEnergyStored(EnumFacing)`, `IEnergyConnection.canConnectEnergy(EnumFacing)` = conforme. Thermal Dynamics 1.10.2-2.0.11.19 : `DuctUnitEnergy` référence Forge Energy et RF.

## 6 décembre 2026 — Claude — Correctif : batterie non rechargée par un Fluxduct

Retour de Nathan (capture) : Fluxduct Thermal Dynamics relié à une batterie EnderIO et à notre batterie : la nôtre ne se charge pas. Cause : `EnergyNodes.classify` testait Forge Energy avec la face `null` ; le Fluxduct ne l'expose que par face → bloc non classé → `EnergyRoute.canFeed(null, BATTERY)` refusé (et la batterie ne poussait pas non plus vers lui). Correctif : un bloc étranger avec Forge Energy sur n'importe quelle face = `CONSUMER` (générateur / consommateur d'un autre mod, accepté par batterie et câble BT). Confirme au passage que Thermal Dynamics 1.10.2 parle Forge Energy.

## 6 décembre 2026 — Claude — Onglet créatif rangé

Retour de Nathan (captures dans le pack) : onglet New Reactors mélangé (ordre des ID du registre, remappés par le modpack).
- `sim/material/TabOrder` : ordre fixe par catégorie et chaîne (outils, radioprotection, minerais, bruts / poudres, lingots, blocs, cycle combustible, seaux, machines par type puis MK, réacteur, énergie, logistique, Nébrium, retombées) ; inconnu = fin, alphabétique.
- `NewReactors.TAB.displayAllRelevantItems` trie la liste (client).
- `TabOrderTest` : tout objet du lang doit être classé (rappel à chaque nouvel objet), pas de doublon. Build : 146 tests, 0 échec.

## 6 décembre 2026 — Claude — Correctif : cycle de tri des mods avec UniDict

Retour de Nathan (capture FML) : « A mod sorting cycle was detected » (UniDict). UniDict se déclare `after:*` ; notre `@Mod` avait `after:unidict` → cycle. `after:unidict` retiré des dépendances (inutile : notre compat lit le dictionnaire en postInit). Build OK.

## 6 décembre 2026 — Claude — Compatibilité FTB Beyond 1.10.2 (lot 2 : Mekanism, EnderIO, TOP…)

Demande de Nathan : faire aussi Mekanism, EnderIO, RFTools, etc.
- `ModCompat.fillSteam` : vapeur propre refusée → réessai en `steam` (port de vapeur, contrôleur, tuyaux) : turbines Extreme Reactors / Mekanism / Railcraft.
- `core/TopCompat` : The One Probe par IMC + `java.lang.reflect.Proxy` sur `IProbeInfoProvider`, texte par réflexion (réacteur / port, turbine, réservoir). `ReactorTile.getHeat()`.
- EnderIO : IMC `recipe:sagmill` (XML `OreCompatRules.sagMillXml`, format non vérifié sur 3.1). Forge Energy des conduits EnderIO confirmé (doc).
- Non fait : recettes Mekanism / Thermal par IMC (format introuvable, je ne l'invente pas) ; JEI (API à la compilation).
- Test XML bien formé. Build : 144 tests, 0 échec. Docs : COMPAT_BEYOND, TESTS_EN_JEU.

## 6 décembre 2026 — Claude — Compatibilité FTB Beyond 1.10.2 (lot 1)

Source : `mods_info.txt` de Nathan (186 jars du pack). Analyse et statut : `docs/COMPAT_BEYOND.md`.
- `core/ModCompat` + `sim/chem/OreCompatRules` : en postInit, nos minerais communs (cuivre, étain, plomb, argent, nickel, soufre, titane, chrome) ne sont plus générés si un autre mod les a dans le dictionnaire (`NRConfig.disableOre`, config `compat.skipDuplicateOres`). Alias `ingotChrome` / `oreChrome`.
- Turbine : accepte le fluide Forge `steam` (Thermal, Mekanism, Railcraft), converti en vapeur propre.
- Manuel FR/EN (turbine), README, TESTS_EN_JEU, ARCHITECTURE. Test `OreCompatRulesTest`. Build : 143 tests, 0 échec.
- Non vérifié : énergie Thermal (RF CoFH) / IC2 (EU) avec Forge Energy, je ne sais pas ; à tester en jeu.

## 6 décembre 2026 — Claude — Retombées : fond vitrifié, terre contaminée, zone à la taille du cratère

Demande de Nathan : zone ∝ cratère, fond vitrifié + feux, retombées qui irradient ; rayon MK3 selon la taille (déjà le cas, 50→75).
- `sim/rad/FalloutModel` : zone = max(24, 1,5 R) ; terre contaminée 50 % au bord → 0 à 2 R ; débit bloc = contact / (1 + d²) ; parts du fond, feux. `ContaminationModel.rateAt(d, rayon)` ; `ContaminationZones.add(dim, centre, rayon)` (centre = milieu de l'intérieur).
- Blocs `fallout_soil` (terre contaminée, 20 mSv/h, pelle, redevient terre : tick aléatoire 1/26 ≈ 30 min) et `trinitite` (10 mSv/h, pioche, son verre, permanente) : `block/RadioactiveBlock`, `ModReactors.FALLOUT_SOIL / TRINITITE`, kind `reactor` dans gen_content, textures `tools/fallout_textures.py`, aperçu `docs/gui/retombees.png`.
- `ReactorBlast.scorch` après le cratère : fond 40 % trinitite / 15 % magma / 15 % obsidienne, feux 0,95–1,2 R (8 %), terre contaminée sur herbe / terre / sable.
- `RadiationHandler.blockRate` : cube ±4 autour du joueur, source « retombées » (lang `msg.newreactors.source_fallout`).
- Test `FalloutModelTest`. Build : 142 tests, 0 échec. Docs : DESIGN, manuel FR/EN, README, TESTS_EN_JEU.

## 6 décembre 2026 — Claude — Fusion : cratère à rayon garanti

Retour de Nathan (capture) : explosion minuscule ; minimum 10 blocs MK1, 30 MK2, 50 MK3 au plus petit réacteur. Cause : résistance élevée de la coque, les rayons de l'explosion vanilla s'arrêtaient dessus.
- `ReactorPhysics.explosionRadius` (remplace `explosionPower`) : MK1 10→15, MK2 30→45, MK3 50→75 (max = min × 1,5, choix Claude, à valider).
- `sim/reactor/CraterShape` : coquilles de Chebyshev, bord déchiqueté 85–100 % de R. `core/ReactorBlast` : explosion vanilla sans terrain (son, source de dégâts), dégâts entités (mort < R/2), cratère creusé sur plusieurs ticks (budget 400 k positions / 30 k blocs), bedrock épargnée, chunks non chargés ignorés, sans drop. Centre = milieu de l'intérieur.
- Tests `ExplosionPowerTest` réécrits (rayons, coquilles, bord). Build : 139 tests, 0 échec. Docs : DESIGN, manuel FR/EN, README, TESTS_EN_JEU.
- À vérifier en jeu : TPS pendant un cratère MK3 (jusqu'à ~1,7 M positions), éclairage.

## 6 décembre 2026 — Claude — Réarmement à chaud, core catcher saturé

Demande de Nathan : le MK3 n'explosait jamais (verrou corium) ; pouvoir réarmer même à chaud pour voir l'explosion.
- `ReactorThermal.resetScram` : plus de seuil 50 % (`RESET_BELOW_HEAT` supprimé), retourne `void`.
- `ReactorTile.handleButton(1)` : réarmer lève aussi `contained`. Fusion MK3 : retenue seulement si le core catcher est vide, sinon saturé → `meltdown` (explosion `explosionPower`).
- Infobulle Réarmer FR/EN (lang + gen_content), manuel FR/EN, DESIGN, TESTS_EN_JEU. Test `resetScramPossibleAChaud`. Build : 137 tests, 0 échec.

## 6 décembre 2026 — Claude — Chauffe à sec plus rapide, explosion selon palier et taille

Demande de Nathan : sans eau, le réacteur chauffait trop lentement ; explosion proportionnelle au MK et à la taille.
- `ReactorThermal.step` : cœur à sec (sortie > 0, aucune eau) → gain ×4 (`DRY_GAIN_MULT`), plancher 0,04 %/tick (`DRY_MIN_GAIN_PER_TICK`). Pleine puissance : fusion 2 400 → 600 ticks ; petit réacteur : ~2 500 ticks au lieu de plusieurs dizaines de minutes. Eau partielle inchangée.
- `ReactorPhysics.explosionPower(tier, volume)` : MK1 4→8, MK2 8→14, MK3 14→24, interpolé sur (∛volume − 1)/(dim max − 1). Remplace le 8 fixe de `ReactorTile.meltdown` (MK3 sans core catcher compris).
- Tests : `ExplosionPowerTest`, `ReactorThermalTest` / `ReactorTierTest` ajustés. Build : 137 tests, 0 échec.
- Docs : DESIGN §thermique + tableau fusion, manuel FR/EN, README, TESTS_EN_JEU. À vérifier en jeu : ressenti des tailles d'explosion (lag MK3 à 24).

## 6 décembre 2026 — Claude — Coque : symbole radioactif sur les coins seulement

Retour de Nathan : le symbole radioactif uniquement dans les coins.
- `reactor_casing_mkN_corner.png` : sabot d'acier, liseré du palier, panneau jaune avec trèfle noir (`TREFOIL` 8×8). Faces : plaque de base seule (plus de variante aléatoire ; `CASING_FACE_VARIANTS` = face seule, blockstate redevenu simple ; mécanisme gardé pour plus tard). Textures / modèles `face_sign` supprimés.
- Aperçu `docs/gui/coque_reacteur_indus.png`. Build : 134 tests, 0 échec.

## 6 décembre 2026 — Claude — Coque : seul le panneau radioactif reste

Retour de Nathan : garder les contours industriels (bandes de danger, coins boulonnés), retirer grilles, trappes et manomètres, garder le logo radioactif.
- `CASING_FACE_VARIANTS` = face 12 / face_sign 1 (≈ 1 bloc sur 13). Textures et modèles `face_vent`, `face_hatch`, `face_gauge` supprimés ; code mort retiré de `tools/reactor_casing_textures.py`.
- Aperçu `docs/gui/coque_reacteur_indus.png` régénéré. Build : 134 tests, 0 échec.

## 6 décembre 2026 — Claude — Coque de réacteur style industriel

Demande de Nathan : coque « plus réacteur, indus ». Remplace l'entrée précédente (plaques / boulons simples).
- `tools/reactor_casing_textures.py` réécrit : faces de base (MK1 plaques rivetées, MK2 panneaux brossés, MK3 béton banché) + 4 variantes : grille d'aération, trappe boulonnée (poignée au liseré du palier), panneau radioactif (trèfle noir sur jaune), manomètre sur piquage. Arêtes : bandes de danger diagonales liseré du palier / noir entre deux profilés (motif continu, période 8). Coins : sabot d'acier boulonné, carré au liseré. Teintes de palier inchangées.
- Variantes aléatoires par position : `gen_content.CASING_FACE_VARIANTS` (poids 12 / 2 / 2 / 1 / 1) → blockstate `reactor_casing` « formed=mkN,part=face » = liste pondérée (vanilla), modèles `reactor_casing_mkN_face_<variante>`.
- Fonds des ports formés toujours raccord (recopiés depuis la face). `tools/ref/casing/` supprimé (inutile).
- Aperçu : `docs/gui/coque_reacteur_indus.png`.

## 6 décembre 2026 — Claude — Textures de la coque de réacteur assemblée

Demande de Nathan : textures du réacteur assemblé plus belles, mêmes couleurs, raccord avec les blocs.
- `tools/reactor_casing_textures.py` : faces MK1 (plaques d'acier rivetées, biseau, joint), MK2 (2 panneaux d'acier brossé par bloc, joints rivés), MK3 (béton banché, joint de coffrage, 2 trous d'entretoise). Teinte de base et liseré du palier inchangés. Cadres : 2 boulons par bloc ; coins : 4 boulons. Originaux des cadres / coins gardés dans `tools/ref/casing/` (script relançable).
- Fonds des 8 ports × 3 paliers (pixels égaux à l'ancienne face) remplacés par la nouvelle face : ports raccord avec la coque. Contrôleur et verre inchangés.
- Avant / après : image supprimée depuis (remplacée par `docs/gui/coque_reacteur_indus.png`).

## 5 décembre 2026 — Claude — Demande : site web du manuel

Demande de Nathan : texte à envoyer à une autre conversation pour transformer le livre en site web (thème Minecraft, 3D, visuels).
- `docs/DEMANDE_SITE_MANUEL.md` : sources exactes (manuel JSON, lang, textures, modèles, recettes Java, charte GUI), pièges (sprites vanilla recolorés, pas de textures Mojang committées, export des recettes), livrables (site statique `site/`, three.js depuis les modèles JSON, réacteurs MK1–MK3 en 3D, captures Playwright, script de build).

## 5 décembre 2026 — Claude — Port de sortie Nébrium, conso 5 mB/s

Demandes de Nathan : consommation de Nébrium plus élevée (5 mB/s), port de sortie dédié.
- `NebriumBoost.CONSUMPTION_MB` = 5 par période de 20 ticks (5 mB/s ; 4000 mB ≈ 13 min). `ReactorTile` : consommation limitée à la place libre de l'appauvri. GUI info « Conso. » lit la constante.
- Nouveau bloc `reactor_nebrium_output_port` (`Kind.NEBRIUM_OUT`, `ModReactors.NEBRIUM_OUT_PORT`) : vidange seule (`ReactorTile.getNebriumOutHandler`), pousse l'appauvri aux voisins (200 mB/t/face), seau vide, GUI Nébrium. Recette sans forme : port d'entrée + trémie. Textures `tools/nebrium_output_port_texture.py` (flèche haut du port usé, teintes appauvri) ; aperçu `docs/gui/ports_nebrium.png`.
- Port existant `reactor_nebrium_port` (même ID, mondes conservés) = **entrée** seule (`getNebriumInHandler` : remplissage d'enrichi, rien ne sort, plus de poussée). Nom : « Port d'entrée Nébrium du réacteur ».
- Le suivi des faces d'entrée de l'entrée précédente est retiré (inutile avec deux ports).
- gen_content (bloc, lang, modèles, blockstate), manuel FR/EN (« Ports Nébrium », 2 recettes), DESIGN, README, ARCHITECTURE, TESTS_EN_JEU, maquette `info_nebrium`. Build : 134 tests, 0 échec.

## 5 décembre 2026 — Claude — Sortie du Nébrium appauvri

Question de Nathan : où sort l'appauvri ?
- Existant : le port Nébrium pousse l'appauvri à tous ses voisins (200 mB/t par face), seau vide = vidange.
- **Bug** : il le poussait aussi dans le tuyau qui lui amène l'enrichi → appauvri dans le réseau d'enrichi (et dans le réservoir d'enrichi dès qu'il est vide). `ReactorPortTile` : capability par face (`NebriumFace`) ; une face par laquelle un tuyau / réservoir livre de l'enrichi devient face d'entrée (`nebriumInputFaces`, NBT `nebriumIn`), oubliée quand le voisin disparaît ; `ReactorTile.pushDepletedFromPort(w, port, skipFaces)` l'évite. Seau à la main : face non retenue.
- Manuel FR/EN, DESIGN, README, TESTS_EN_JEU. Build : 134 tests, 0 échec.

## 5 décembre 2026 — Claude — Compatibilité vanilla (seaux, fluides, distributeurs)

Demande de Nathan : vérifier la compatibilité avec les objets et fluides vanilla (avant les mods de FTB Beyond).
- **Bug** : nos seaux étaient des `ItemBucket` nus. Forge 1.10.2 leur donne `FluidContainerRegistryWrapper` (seau universel off) ou `FluidBucketWrapper` (seau universel on, que d'autres mods activent), qui ne connaissent que eau, lave, lait et seau universel : contenu invisible pour `FluidUtil`, les distributeurs et les réservoirs d'autres mods. Nouveau `core/NRBucket` (sous-classe) avec sa propre capability : fluide du seau + NBT matière ; vidé → seau vide vanilla.
- **Bug** : seau vide vanilla sur une source posée du mod : rien (vanilla ne ramasse que l'eau et la lave). `NRBucket.PickUp` (`FillBucketEvent`, priorité HIGH, avant le seau universel de Forge) ramasse dans le seau du mod.
- `FluidContainerRegistry` : seau vide vanilla ↔ seau du mod (FluidUtil, pompes / réservoirs d'autres mods quand le seau universel est désactivé).
- Distributeur : seaux du mod → `DispenseFluidContainer` (pose). Seau vide : déjà Forge (ramasse via la capability).
- **Bug** : seau vide sur un réservoir de lave → rien. `BucketHelper` gère la lave (`fluidOf` / `bucketOf`) ; tout autre fluide sans seau du mod (lait, seau universel) → `FluidUtil`.
- Vérifié OK sans changement : trémies (Forge `VanillaInventoryCodeHooks` → capability objets des machines), eau des sources collées (machines, condenseur), seau d'eau, comparateur des réservoirs, recettes avec seau d'eau (seau vide rendu), seau vanilla qui ne prend plus nos fluides comme de l'eau (`NR_LIQUID`).
- Limite Forge 1.10.2 : nos fluides posés ne font pas nager ni noyer (seuls les matériaux eau / lave vanilla le font).
- Build : 134 tests, 0 échec. Section ajoutée dans TESTS_EN_JEU.

## 5 décembre 2026 — Claude — Carré « NBSP » dans les infobulles

Retour en jeu de Nathan (pressuriseur, plusieurs machines) : « 161▯000 / 400▯000 RF ».
- Cause : `String.format("%,d")` en locale française sépare les milliers par une espace insécable (U+00A0 ou U+202F selon le JDK), absente de la police Minecraft.
- `gui/Fmt.f` : même format, espaces insécables remplacées par une espace normale. Utilisé dans `GuiInfo` (8 infobulles : turbine, condenseur, pressuriseur, séparateur, port Nébrium) et `GuiBattery`. Test `FmtTest` (locale FR). Aucune espace insécable dans lang / manuel.
- Règle : tout nombre avec `%,d` affiché en jeu passe par `Fmt.f`.
- Build : 134 tests, 0 échec.

## 5 décembre 2026 — Claude — Nébrium qui n'entre pas dans le port, seaux de gaz

Retour en jeu de Nathan : réservoir d'enrichi + tuyau Nébrium sur le côté → port, rien ne passe.
- Cause : `FluidTankTile.push` ne poussait que par le fond (dessus pour un gaz). Maintenant : fond d'abord, puis les 5 autres faces vers tuyaux, machines, ports (1000 mB/t par face). Jamais vers un réservoir collé sur le côté ; drapeau `FluidTankTile.sidePush` lu par `ConduitTile.routeFluid` pour que le tuyau ne livre pas non plus aux réservoirs (sinon aller-retour entre deux réservoirs).
- Port Nébrium : seau accepté (`BucketHelper`) : seau d'enrichi → remplit ; seau vide → appauvri.
- Rappel : le port n'accepte que le Nébrium **enrichi** (pas le fondu) et seulement sur un MK3.
- Seaux de gaz (UF6 ×3, HF, 3 vapeurs) : seule la surface est colorée, les coulures redeviennent du métal vanilla, deux volutes translucides montent au-dessus (`VanillaItemPalettes.WISPS`). Aperçu `docs/gui/seaux_vanilla.png`.
- Infobulle, manuel FR/EN, README à jour. Build : 133 tests, 0 échec.

## 5 décembre 2026 — Claude — Réservoir Nébrium ×4, seaux vanilla, effets d'armure invisibles

Demandes de Nathan : réservoir Nébrium 4× l'acier, seaux identiques à Minecraft, effets d'armure sans affichage ni particules.
- `FluidTransport.NEBRIUM_TANK_MB` = 64 000 (test, manuel FR/EN, README, TESTS_EN_JEU, commentaires).
- Seaux : `VanillaItemPalettes.BucketSprite` charge `bucket_water` et `bucket_empty` du pack actif ; pixels qui diffèrent (= l'eau) recoloriés avec 5 teintes (quantiles de luminosité) de `fluids/<fluide>_still.png`. Le reste = seau vanilla exact. PNG du mod en repli si échec. Tests `recolor` avec masque et `quantiles`. Aperçu `docs/gui/seaux_vanilla.png`.
- Armure : effets déjà posés ambiants sans particules (HUD vanilla les masque déjà). `client/HiddenEffects` retire ces effets (ambiant + sans particules) de la table client du joueur pendant `initGui` et `drawScreen` des écrans à effets (inventaire, créatif), puis les remet : inventaire centré, pas de liste. Effet réel côté serveur inchangé. Champ réfléchi `activePotionsMap` / `field_70713_bf`.
- Build : 133 tests, 0 échec. À tester en jeu (section ajoutée).

## 5 décembre 2026 — Claude — Flèche de l'extracteur + audit complet du dépôt

Demande de Nathan : flèche de l'extracteur propre, grosse vérification bugs / incohérences / mise à jour.
- Flèche : `tools/extractor_body_texture.py` → `blocks/item_extractor_body.png` (flèche 7×8 pixel pour pixel, contour clair, ombre), faces du corps remappées dans `models/block/item_extractor.json` pour pointer vers le câble (arrière). Aperçu `docs/gui/extracteur_modele.png`.
- **Bug corrigé** : seaux du mod (un `ItemBucket` par fluide) refusés par le réservoir, car `FluidUtil` / `FluidBucketWrapper` ne connaît que eau, lave, lait et seau universel. `FluidTankBlock` passe maintenant par `BucketHelper.interact` (comme machines et contrôleur) : seaux du mod, NBT matière conservé, message si refus.
- `tools/gui_mockup.py` : plantait sur `info_pressurizer` ; échantillons ajoutés pour pressuriseur, séparateur, port Nébrium (valeurs réelles : 4 000 mB, 1 mB/s, boost ×3 max). Nouvelle maquette `docs/gui/mockups/info_nebrium.png`.
- `docs/ARCHITECTURE.md` : table des packages remise à jour (init, sim.fluid, sim.reactor, client, gear…) + table des scripts `tools/`.
- Vérifié sans écart : JSON (modèles, blockstates, manuel), textures référencées, parité lang FR/EN, clés dynamiques (`r.*`, `state.*`, `face.*`, `boost.*`, `machine.*`, `info.*`, `coil_*`), IDs du manuel, `gen_content.py` idempotent, worldgen (garde de dimension, Nébrium End seulement), code réservoir (poussée, synchro, casse avec NBT).
- Build : 131 tests, 0 échec.
- Reste : tests en jeu (`TESTS_EN_JEU.md`), équilibrage.

## 5 décembre 2026 — Claude — Réservoir acier : tous les fluides

Demande de Nathan : le réservoir de base doit accepter tous les fluides.
- `FluidTransport.tankAccepts` (testé) : les deux réservoirs prennent tout, Nébrium compris ; ils ne diffèrent que par la capacité (16 000 / 32 000 mB). Le tuyau acier refuse toujours le Nébrium (`accepts`, inchangé) : pour remplir un réservoir acier de Nébrium par tuyau, il faut du tuyau Nébrium ; au seau, aucun souci.
- Infobulle du réservoir acier, manuel FR/EN, README, TESTS_EN_JEU mis à jour.

## 5 décembre 2026 — Claude — Extracteur d'objets en petit embout

Demande de Nathan : l'extracteur doit être un petit élément sur le câble, pas un gros bloc.
- `models/block/item_extractor.json` : 3 éléments — hotte 12×12×3 contre l'inventaire (face avant, cadre jaune), corps 8×8×7 (flèche), manchon 6×6×6 à la section du câble (face arrière + texture du câble). Textures existantes recadrées, aucune nouvelle image.
- `ItemExtractorBlock` : non opaque, boîte 12×12 en travers sur l'axe avant/arrière. `ConduitBlock.connects` : le câble d'objets ne se raccorde à l'extracteur que par son manchon arrière (`FACING == f`).
- Aperçu `docs/gui/extracteur_modele.png` (rendu approximatif, hors jeu). Rendu en jeu à vérifier.

## 5 décembre 2026 — Claude — Minerai de Nébrium : End seulement, texture pierre de l'End

Demande de Nathan : Nébrium uniquement dans l'End, texture sur la pierre de l'End.
- Worldgen : `END_ORES` dans `tools/gen_content.py` ; `ModWorldGen` génère en surface (dim 0) les autres minerais et dans l'End (dim 1) le Nébrium, qui remplace seulement la pierre de l'End (`BlockMatcher.forBlock(Blocks.END_STONE)`), y 10–75, 6 essais × filon de 4. Clé de config renommée `worldgen.nebrium_ore_end` (une ancienne config y 5–16 ne bloque pas la nouvelle génération).
- Modèle : `minecraft:blocks/end_stone` + `nebrium_ore_overlay` (comme les autres minerais, suit le pack de ressources ; `ORE_BASE` dans le générateur). `tools/nebrium_ore_texture.py` : veines rouges du minerai du lot 6 (gardé dans `tools/ref/nebrium_ore_veins.png`) + ombre ; `nebrium_ore.png` = composition sur la pierre de l'End vanilla (particules).
- Manuel FR/EN, DESIGN, README, TESTS_EN_JEU mis à jour. Les mondes existants n'ont plus de nouveau Nébrium en surface (les filons déjà générés restent). Rendu en jeu à vérifier.

## 5 décembre 2026 — Claude — Tuyau Nébrium, réservoirs vitrés, fluides translucides, jauge Nébrium du contrôleur

Demandes de Nathan : réservoirs transparents où l'on voit le fluide, tuyaux Nébrium au craft complexe, barre de remplissage du Nébrium sur le contrôleur, certains fluides translucides.
- `sim/fluid/FluidTransport` (testé) : le Nébrium ne passe pas dans l'acier (tuyau `fluid_pipe`, réservoir `fluid_tank`). `ConduitBlock.Kind.NEBRIUM_PIPE` (`nebrium_pipe`, réseau séparé du tuyau acier, porte tout). Modèles multipart copiés du tuyau.
- `FluidTankBlock` / `FluidTankTile` (`fluid_tank` 16 000 mB, `nebrium_tank` 32 000 mB) : un fluide, toutes faces, sortie poussée par le fond (dessus pour un gaz, 1000 mB/t), coupée par redstone ; seau (`FluidUtil.interactWithFluidHandler`), chat main vide, comparateur, contenu gardé à la casse (NBT `Fluid`), infobulle. Synchro client toutes les 5 ticks. Rendu `client/FluidTankRenderer` (texture repos animée du fluide, couleur, lumière du monde).
- Recettes : tuyau Nébrium ×4 `TNT/PGP/TNT` (titane, Nébrium, tuyau, verre de réacteur) ; réservoir acier `SGS/G G/SGS` ; réservoir Nébrium `INI/GTG/INI` (Inconel, Nébrium, verre de réacteur, réservoir acier).
- Textures par `tools/tank_pipe_textures.py` (tuyau recoloré rouge, cadres rivetés acier / Nébrium, vitre CUTOUT).
- Translucides : `sim/fluid/FluidLook` (testé) + `ALPHA` dans `tools/fluid_animation.py` (alpha dans les textures). Blocs fluides concernés en `TRANSLUCENT`. UF6 et Nébrium opaques.
- Contrôleur : 6e jauge Nébrium enrichi (MK3), rack élargi (`R_RACK = 159..250`, jauges au pas de 15), combustible / écran raccourcis à 156. Infobulle de la jauge = celle du Boost.
- Manuel FR/EN : pages « Tuyau Nébrium » et « Réservoirs » dans le chapitre Nébrium.
- Build OK, 130 tests, 0 échec. Rendu en jeu à vérifier (sections dans `TESTS_EN_JEU.md`).

## 5 décembre 2026 — Claude — Contrôleur : cadran Boost Nébrium ; fluides animés

- GUI du contrôleur : 4 encarts au lieu de 3 (`R_METRIC_X = 5, 67, 129, 191`, `R_METRIC_W = 59`, alignés sur la rangée A). 4e encart « Boost » (liseré rouge Nébrium) : `-` hors MK3, `xN.NN` en MK3, rouge quand > 1. Infobulle : enrichi / appauvri (mB / 4000) + consigne en 2 lignes selon l'état (`gui.newreactors.r.boost.{no_port,empty,full,idle,active}.{1,2}`).
- `ContainerReactor` : propriétés 22 à 25 (enrichi, appauvri, boost ×100, port présent). `ReactorTile.hasNebriumPort()`.
- `reactor_controller.png` et `GuiLayouts.java` régénérés seuls (fond identique au générateur vérifié avant). Maquette `docs/gui/mockups/reactor.png` + `foundry.png` (le script plantait sur la fonderie ; il plante encore sur `info_pressurizer`, sans échantillon, à compléter).
- Envoi du Nébrium : sortie de la centrifugeuse MK3 → tuyau → port Nébrium. Les tuyaux ne stockent rien et routent chaque fluide vers qui l'accepte : l'appauvri sorti en même temps va au mélangeur s'il est sur le réseau, sinon reste dans la centrifugeuse ; pas de bouchon.
- `tools/fluid_animation.py` : les 28 textures de fluide deviennent des bandes (repos 32 frames, ondulation raccordable ; écoulement 16 frames, défilement 1 px/frame) + `.mcmeta`. Nébrium lent (5/4 ticks), vapeurs rapides (2/1), autres 3/2. Frame 0 = image d'origine, script relançable sans effet. **Toute nouvelle texture de fluide 16×16 : relancer le script.**
- Build OK, tests à jour. Rendu en jeu à vérifier (section ajoutée dans `TESTS_EN_JEU.md`).

## 5 décembre 2026 — Claude — Lot 6 étape C : fonderie MK1/MK2/MK3

- Proposition ChatGPT refusée par Nathan. Faite par `tools/foundry_textures.py` : coque et LED du mélangeur du palier, creuset dans une bobine d'induction en cuivre (éteint : scorie sombre ; allumé : Nébrium en fusion), côté = carter commun, dessus = grille d'évent. 12 PNG 16×16.
- Fonds `machine_foundry.png` et `info_nebrium.png` : déjà générés par `tools/gui_layouts.py` dans la charte cuivre, comparés au mélangeur, rien à retoucher.
- Planche `docs/gui/lot6_fonderie.png` (mélangeur à gauche, fonderie à droite). Lot 6 terminé côté textures. Rendu en jeu à vérifier.

## 5 décembre 2026 — Claude — Icônes d'armure Nébrium sur les modèles de Nathan

- Nathan a fourni 4 icônes nettes (64×64 = 16×16 ×4) : casque, plastron, jambières, bottes. Réduites en 16×16 exactes dans `tools/ref/nebrium_{helmet,chestplate,leggings,boots}_ref.png`.
- `tools/nebrium_gear_textures.py` : les icônes d'armure partent de ces modèles (rampe rouge sur toute la matière) au lieu du diamant vanilla. Outils, épée et couches portées inchangés (couches : diamant vanilla en rouge, pas de modèle fourni).
- Planche `docs/gui/lot6_outils_armure.png` mise à jour (modèle en haut, résultat en bas). Rendu en jeu à vérifier.

## 5 décembre 2026 — Claude — Lot 6 étape B : outils et armure en Nébrium

- Proposition ChatGPT refusée par Nathan (formes inventées, armure en bandes). Consigne : textures Minecraft par défaut, rouge dominant, épée sur son modèle.
- `tools/nebrium_gear_textures.py` : diamant vanilla 1.10.2 (jar ForgeGradle) recoloré en rampe rouge de 7 tons, manche en bois vanilla gardé ; épée depuis `tools/ref/nebrium_sword_ref.png` (lame sombre à garde, 16×16 extrait de la capture de Nathan), recolorée en rouge, gemme incandescente. 9 icônes 16×16, 2 couches 64×32.
- Planches `docs/gui/lot6_outils_armure.png`, `docs/gui/lot6_couches_armure.png`. Rendu en jeu à vérifier. ChatGPT reprend à l'étape C (fonderie, 2 fonds GUI).

## 5 décembre 2026 — Claude — Vérif lot 6 étape A, jar publié

- `2bf5c2a` vérifié : 13 PNG RGBA 16×16 (minerai et fluides opaques, objets à fond transparent), port Nébrium intact. Build OK, 122 tests, 0 échec. Jar publié sur `dist-jar`.
- Étape B (outils, armure) en cours chez ChatGPT, pas de commit avant le go.

## 5 décembre 2026 — Codex — Lot 6, étape A validée

- Treize PNG Nébrium : minerai, brut, poudre et lingot de repli, trois seaux et six textures de fluide.
- Contrôles : RGBA 16×16, fond transparent des objets, bloc et fluides opaques, fluides raccordables sur les deux axes. Les marbrures au repos utilisent deux tons voisins dominants et des accents isolés. Planches ×8 et mosaïques 3×3 vérifiées.
- Rendu en jeu à vérifier.

## 5 décembre 2026 — Claude — Nébrium : minerai, fonderie, boost MK3, outils et armure

Demande de Nathan : matériau fictif, boost de production énorme, port dédié, craft très cher, outils et armure booster.
- Minerai `nebrium_ore` (y 5–16, rare, pioche diamant, texture pleine), `raw_nebrium`, `nebrium_dust`, `nebrium_ingot`, fluides `molten_nebrium`, `enriched_nebrium`, `depleted_nebrium`.
- 10e machine : fonderie à induction (`MachineType.FOUNDRY`, MK1/2/3, GUI `machine_foundry.png`). Concasseur : brut → 2 poussières. Centrifugeuse MK3 seulement : fondu → 10 % enrichi + 90 % appauvri (`NebriumChain`). Mélangeur : eau déminéralisée + appauvri → acide borique.
- Port Nébrium MK3 (`Kind.NEBRIUM`, GUI d'info `info_nebrium.png`) : boost ×(1 + 2 × remplissage), ×3 max (`NebriumBoost`), 1 mB/s → appauvri poussé aux voisins, usure ×1,5 max. Textures du port faites par Claude (base port d'accès, losange rouge).
- Outils niveau 4 (`NebriumGear`), armure booster (`NebriumArmor`, `NebriumBonus` : effet par pièce + set complet).
- Livre FR/EN : chapitre « Nébrium ». Lingot et poudre recolorés depuis les sprites vanilla. Demande `DEMANDE_CHATGPT_TEXTURES_LOT6.md`.
- 122 tests, 0 échec. Rien de testé en jeu ; valeurs à équilibrer.

## 5 décembre 2026 — Claude — Vérif étape C, lot 5 terminé

- `177c18a` vérifié. `reactor_water` et `reactor_steam` : RGBA 16×16, alpha vapeur 120–230. 3 fonds GUI : RGBA 256×256, identiques à `gui_layouts.py` régénéré.
- Au pixel près par rapport à `454a058` : aucun slot modifié, inventaire et bouton de l'extracteur identiques. Seul le décor a changé (port 10,22–83,63 ; extracteur 9,24–68,81 ; core catcher 9,23–51,68).
- Build OK, 111 tests, 0 échec. Jar publié sur `dist-jar`.
- Reste à vérifier en jeu : animation eau/vapeur, rendu des 3 GUI, flèches de l'extracteur (faces est et dessous).

## 5 décembre 2026 — Codex — Lot 5, étape C validée

- Cuve : eau claire et ondulée, vapeur diffuse gris perle (#C8CCD0 à #E8ECEF). Les deux textures RGBA 16×16 se raccordent sur les deux axes. Alpha de l’eau à 255, alpha de la vapeur de 120 à 230. Mosaïques 3×3 examinées avec simulation de la teinte et de l’opacité du jeu.
- Fonds cuivre : glissières du port combustible, fixations et poignée du filtre de l’extracteur, rebord et marquage de danger du bac à corium. Retouches limitées au décor dans les trois fonctions de génération.
- Contrôles : trois fonds RGBA 256×256 régénérés à l’identique des PNG livrés. Vérification des 21 slots machine, des 108 slots joueur, du bouton de mode (74, 64 ; 96×14), des titres, des LED et des écrans. Le marquage du bac reste sous les slots. GuiLayouts.java identique après génération.
- Rendu animé, éclairage et interactions à vérifier dans Minecraft.

## 5 décembre 2026 — Claude — Vérif étape B + jar

- `92d3652` vérifié : 4 PNG RGBA 16×16, noms conformes. Build OK, 111 tests, 0 échec.
- Jar publié sur `dist-jar` (`b010db0`).
- Étape C (eau, vapeur, 3 fonds GUI) en attente du go de Nathan. Le rendu multiplie la texture par la couleur de vertex, donc une base claire est correcte.

## 5 décembre 2026 — Codex — Lot 5, étape B validée

- Câble d’objets en acier avec fenêtre vitrée, bouche d’aspiration à cadre jaune, raccord arrière et flèche de transport sur le carter.
- Les quatre PNG sont en RGBA 16×16 opaques. Les bandes du câble coïncident après rotation de 90° et le raccord arrière reprend son centre de 6×6 au pixel près.
- Textures intégrées après le correctif de modèle `e611551`. Rendu en jeu à vérifier.

## 5 décembre 2026 — Claude — Lot 5, étape A : ports combustible

- Trois propositions ChatGPT refusées par Nathan : formés en plaque biseautée au lieu de la coque, chevrons en traits de 1 px, puis flèches en croix.
- Fait par Claude à partir de `reactor_access_port{,_mk1,_mk2,_mk3}.png` : intérieur de la trappe (6×6, x 5–10, y 5–10) assombri, flèche pleine 6×6 (entrée ↓ vert `#50C878`, sortie ↑ violet `#B060D0`, 1 px clair et 1 px sombre de relief), LED 2 px verte / violette sur les formés. 8 PNG RGBA 16×16.
- Planche `docs/gui/lot5_ports_combustible.png`. Demande lot 5 mise à jour : ChatGPT reprend à l'étape B.

## 5 décembre 2026 — Claude — Logistique combustible, câble d'objets, cuve visible, livre

Choix de Nathan : ports dédiés **et** câble avec extracteur ; GUI sur les deux ; niveaux animés.
- **Ports combustible** (`ReactorPortBlock.Kind.FUEL_IN/FUEL_OUT`, `FuelPortHandler`) : entrée = UO2/MOX neufs seulement ; sortie = pousse usés + corium aux voisins hors réacteur (10 ticks). GUI commune `ContainerFuelPort` / `GuiFuelPort` (id 9, fond `fuel_port.png`). Recettes : casing + trémie + acier / plomb.
- **Câble d'objets** (`ConduitBlock.Kind.ITEM`, `ConduitTile.routeItem`) : passif, tourniquet, jamais vers la source ni un extracteur. Modèles copiés du tuyau. Recette ×8 : fer, verre, redstone.
- **Extracteur** (`ItemExtractorBlock/Tile`) : FACING 6 directions, 8 objets / 10 ticks, filtre 9 fantômes liste noire / blanche, clé = rotation, redstone = pause. GUI `ContainerExtractor` / `GuiExtractor` (id 10, fond `item_extractor.png`). Recette : piston, trémie, fer, câble.
- **Cuve** : `ReactorRenderer` dessine l'eau (ondulation), les bulles (≥ 20 % de chaleur) et la vapeur ; `ReactorTile` synchronise `vWater`, `vSteam`, `vHeat`.
- **Livre** FR/EN : pages acide borique, combustible automatique (+ recettes), pressuriseur et core catcher ; nouveau chapitre « Transport d'objets ». Mise en forme du JSON conservée.
- Placeholders : ports (port d'accès + flèche), câble, extracteur, eau, vapeur. Demande ChatGPT `docs/DEMANDE_CHATGPT_TEXTURES_LOT5.md`.
- Build OK, 111 tests, 0 échec. **Non testé en jeu.**

## 5 décembre 2026 — Claude — Core catcher qui stocke le corium, pressuriseur alimenté en RF

Choix de Nathan : « Refroidissement obligatoire » et « Consomme de l'énergie ».
- `ReactorAuxRules` (+ 2 tests) : 1 000 RF/t, réserve 400 000 RF, retrait du corium sous 30 % de chaleur, 4 slots.
- `CoreCatcherTile` : 4 slots ; handler exposé (GUI, trémie) qui refuse l'insertion et n'extrait qu'à froid ; corium lâché à la casse. `ReactorTile` : à la fusion contenue, le corium va dans le core catcher (repli dans le contrôleur s'il manque) ; `contained` levé quand le core catcher et le contrôleur sont vides.
- `PressurizerTile` : capacité ENERGY toutes faces (consommateur du réseau BT). `ReactorTile.pressurizerActive` = allumé et alimenté (MK3), utilisé pour le refroidissement, la pression et la GUI.
- GUI : `ContainerCoreCatcher` / `GuiCoreCatcher` (fond `core_catcher.png`, `gui_layouts.core_catcher_background`, cuivre) ; `GuiInfo` pressuriseur : jauge « Résistances », état « Sans courant » ; type `CORE_CATCHER` et `info_core_catcher.png` supprimés. Lang EN/FR.
- Build OK, 111 tests, 0 échec. **Non testé en jeu.** Consommation à équilibrer.

## 5 décembre 2026 — Claude — Vérification de la refonte GUI cuivre massif

- Commit `da02d1d` : `tools/gui_layouts.py`, 18 PNG `textures/gui/`, maquettes et docs ; aucun fichier Java modifié.
- Régénération `gen_gui_texture()` : `GuiLayouts.java` identique, 18 PNG identiques au pixel près (seule la compression diffère, fichiers livrés conservés). Tous en 256×256.
- Build OK, 109 tests, 0 échec. Jar publié sur `dist-jar`. Ligne de test en jeu ajoutée.

## 5 décembre 2026 — Codex — Interfaces en cuivre massif

- 17 fonds et une feuille de sprites partagée, avec la palette cuivre et le tableau des dispositions dans `docs/GUI_STYLE.md`.
- Pupitre avec SCRAM rouge plein et zone unie à droite d’« Inventaire ». Deux rivets à droite des boutons E/S sur les huit machines standard. Les deux commandes de PUREX occupent toute la largeur disponible.
- Maquettes actualisées dans `docs/gui/mockups/`, boutons E/S en état normal.
- Contrôles sur les PNG générés : 18 fichiers RGBA 256×256, deux rivets par plaque E/S standard, bande unie sur le pupitre et six faces de boutons distinctes (ordinaire et SCRAM, trois états chacun). Diff Java vide et contrôle Git des espaces réussi.
- Rendu et interactions en jeu à vérifier.

## 4 décembre 2026 — Claude — GUI d'équipement du réacteur + demande de refonte des GUI

- Pressuriseur, séparateur, core catcher : GUI d'information dédiées (`GuiInfo` types `PRESSURIZER`, `SEPARATOR`, `CORE_CATCHER`, ids 6 à 8 dans `GuiHandler`), ouvertes sur la position du contrôleur voisin. `ReactorTile` implémente `InfoTile` ; `InfoTile.guiValues(Kind)` (méthode par défaut) permet à un même TileEntity de servir plusieurs GUI ; `ContainerInfo` prend le `Kind`.
- Valeurs : pression ×10, nominale ×10, pressuriseur on/off, chaleur ×10, temp. cœur ; vapeur, débit de vapeur, RF/t ; corium dans le contrôleur, état contenu. Palier et validité en indices 5 et 6.
- Fonds provisoires `info_pressurizer/separator/core_catcher.png` générés par `gui_layouts.info_background` (ancien style). Lang EN/FR via `gen_content.py`.
- Demande ChatGPT `docs/DEMANDE_CHATGPT_GUI_REFONTE.md` : refaire toutes les GUI dans la DA des blocs (carrosserie, rivets), coordonnées et `GuiLayouts.java` inchangés, étapes A (DA) puis B.
- Build OK, 109 tests, 0 échec. **Non testé en jeu.**

## 4 décembre 2026 — Claude — Correctifs : GUI qui se ferme, équipement réacteur, acide borique, corium

- **Interface du distillateur qui se ferme** (toutes les machines en fait) : Forge 1.10.2 recrée le TileEntity moddé à **chaque** changement d'état (`TileEntity.shouldRefresh` : `oldState != newState` hors vanilla). Le passage ACTIVE introduit avec la face allumée recréait la machine : GUI fermée, inventaire et progression perdus. `shouldRefresh` surchargé dans `MachineTile` et `ReactorPortTile` (formation du réacteur : même perte des tampons) → recréé seulement au changement de bloc.
- **Pressuriseur, séparateur, core catcher sans interface** : nouveau `ReactorAuxBlock`, clic main vide = pupitre du contrôleur voisin (bouton pressuriseur, corium).
- **Corium bloqué dans le réacteur** : fusion contenue MK3 → combustible remplacé par 4 corium dans les emplacements du contrôleur, état « CORIUM RETENU » (`FLAG_CONTAINED`). Une fois le corium retiré, `contained` repasse à faux (avant : réacteur bloqué à vie, corium irrécupérable).
- **Acide borique impossible à mettre** : le seau sur le contrôleur respectait la config de face du bore (dessus par défaut) → refus muet. Le seau manuel accepte désormais toutes les faces ; MK1/MK2 : message « MK3 uniquement » ; tout seau refusé affiche un message.
- Lang EN/FR via `gen_content.py`. Build OK, 109 tests, 0 échec. Lignes ajoutées dans `TESTS_EN_JEU.md`. **Non testé en jeu.**

## 4 décembre 2026 — Claude — Ménage du dépôt

- `dist/newreactors-0.1.0.jar` retiré de la branche de travail (périmé) et `/dist/` ignoré : le jar se publie uniquement sur la branche `dist-jar`. Disparaîtra de main à la fusion de `textures-lot4`.
- Branches périmées identifiées, toutes déjà dans main ou dépassées : `Textures` (09f7fe4), `claude/sweet-fermi-gdnikj` (0d31815), `docs/refonte-manuel-ingenieur` (43f0da3), `reacteurs-gabarits-corium` (15cf3fe), `textures-lot3` (9c9a36d), `docs/maquettes-reacteurs` (9aed71a : 2 commits hors main, rendus obsolètes — libellés ±10 % corrigés autrement, la turbine ouvre désormais son propre GUI). Suppression distante bloquée côté Claude : à faire par Nathan.

## 4 décembre 2026 — Claude — Lot 4, étape D vérifiée : lot 4 terminé

- Commit `f36bd9d` : 8 PNG + note, rien d'autre.
- Verre 16×16 alpha {0, 255}. Contrôleurs : `check_lot3.check(..., "front")` OK ×3. Conduits opaques.
- Bande A = bande B tournée de 90° (sens horaire) : 0 pixel de différence sur `fluid_pipe`, `hv_cable` (5..10), `lv_cable`, `drive_shaft` (6..9).
- `check_lot3.py` 111/111 OK. Build OK, 109 tests, 0 échec. Jar publié sur `dist-jar`.
- Lot 4 complet (A à E). Reste : rendu en jeu (`TESTS_EN_JEU.md`), puis fusion de `textures-lot3` et `textures-lot4` dans main par Nathan.

## 4 décembre 2026 — Codex — Lot 4, étape D validée sur planches

- Huit PNG RGBA de 16 × 16. Le verre blindé a un cadre acier de 1 px et trois reflets. Son alpha est binaire (184 pixels transparents et 72 opaques).
- Les trois contrôleurs reprennent la carrosserie, les rivets et les voyants de leur palier avec un écran à deux lignes de LED et trois boutons. La fonction de contrôle des faces avant de `tools/check_lot3.py` donne 3/3 OK. Contrastes MK1, MK2 et MK3 respectivement de 129, 144 et 175. Le script donne `111/111 OK` sur sa liste habituelle.
- Le tuyau à fluides et le câble HT occupent les pixels 5 à 10. Le câble BT et l’arbre occupent les pixels 6 à 9. Pour les quatre conduits, les deux bandes sont identiques après rotation de 90°, carré central inclus. Les sept PNG des contrôleurs et conduits sont entièrement opaques.
- Aperçus validés sur planches pour les raccords droits, en coude et en T, le moyeu de la turbine MK1 et le verre devant la pierre vanilla. Rendu en jeu à vérifier.

## 4 décembre 2026 — Claude — Lot 4, étapes B, C et E vérifiées

- Commit `c3f3dc4` : 56 PNG + note, aucun JSON ni Java.
- Objets B et C : 16×16, alpha binaire. Armure `hazmat_layer_1/2` : 64×32, alpha identique au pixel près à l'ancienne (0 diff).
- Étape E : 27 `_front_on` opaques ; diff avec `_front` limité à x 3..12, y 3..10 et ligne 12 (0 pixel hors zone).
- `tools/check_lot3.py` : 111/111 OK (pas de régression lot 3).
- Build OK, 109 tests, 0 échec. Jar publié sur `dist-jar`. Ligne lot 4 ajoutée dans `TESTS_EN_JEU.md`. Reste : étape D, puis rendu en jeu.

## 4 décembre 2026 — Codex — Lot 4, étapes B, C et E

- B — 16 objets. Les 4 assemblages ont une silhouette de 8 × 14 px. Le fût ouvert, les 3 bobines et les 3 pales ont été corrigés. Les 5 autres PNG sont identiques octet pour octet à la proposition approuvée. Les variantes de chaque famille d’assemblages, de bobines et de pales partagent leur masque.
- C — 11 icônes de radioprotection et d’équipement en RGBA 16 × 16, centrées et à transparence binaire. Les 2 couches d’armure de 64 × 32 conservent le canal alpha d’origine pixel par pixel.
- E — 27 façades allumées opaques de 16 × 16. La comparaison avec les faces éteintes limite les écarts au mécanisme (x 3..12, y 3..10) et aux voyants du palier (y 12).
- Contrôles sur fichiers et planches réussis, 0 KO. Le lot comprend 56 PNG. Build et essai en jeu non effectués pour cette livraison.

## 4 décembre 2026 — Claude — Lot 4, étape A : extraction des éclats et vérification

- Vérification du commit `ef21d2b` : uniquement les 19 PNG et la note ; minerais 16×16 opaques ; 6 objets en alpha binaire (0/255).
- `python3 tools/ore_overlay.py` relancé : 13 `<minerai>_overlay.png` régénérés, 26 à 32 px d'éclats par minerai, cohérent avec la livraison.
- Contrôle visuel des overlays composés sur `stone.png` vanilla 1.10.2 : aucun résidu de la pierre du mod.
- Build OK, 109 tests, 0 échec. Jar publié sur `dist-jar`. Rendu en jeu à vérifier par Nathan.

## 4 décembre 2026 — Codex — Lot 4, étape A corrigée et approuvée sur planches

- Livraison des 13 PNG de minerais complets et des 6 matières. Chaque minerai présente quatre amas de 6 à 8 pixels sur la même pierre à quatre tons. Argent, cuivre et plomb forment des veines diagonales. Le plomb conserve les faces cubiques de la galène. Les trois bruts sont des morceaux facettés, l’uraninite concassée forme un tas et le verre ambré des déchets occupe 63 pixels. Nathan a conservé le corium de la première proposition.
- Contrôles sur les fichiers livrés : 19/19 en RGBA 16 × 16, 13/13 minerais opaques, 52 amas hors bord avec ombre et éclat. Les 6 objets ont un alpha binaire, un contour sombre et une silhouette centrée de 12 à 14 pixels par axe. Résultat : 0 KO.
- Reprise pour Claude (§2.1) : extraire les éclats de ces PNG avec `tools/ore_overlay.py`. En jeu, ils se superposent à `minecraft:blocks/stone`, qui suit le pack de ressources du joueur. Le rendu en jeu reste à vérifier après extraction.

## 4 décembre 2026 — Claude — Face avant allumée et sons

- `MachineBlock` : propriété `ACTIVE`. Meta = index horizontal | 4 si active, donc les anciens blocs (meta 0..3) restent éteints. Variantes `active=…,facing=…` et modèles `<machine>_on` (`_front_on`) générés par `gen_content.py`.
- `MachineTile` : allumée tant qu'il y a eu un tick ACTIVE dans les 20 derniers ticks, pour ne pas clignoter quand l'énergie est juste. `setBlockState` seulement au changement, et le TileEntity est conservé (même bloc). Four de frittage allumé = lumière 13 : `getLightValue` lit l'état passé, sinon `World.setBlockState` ne relance pas l'éclairage.
- Sons (`ModSounds`, `sounds.json`, sous-titres FR/EN) synthétisés par `tools/gen_sounds.py` (numpy + ffmpeg libvorbis, mono 44,1 kHz, graine fixe, aucun échantillon externe) :
  - concasseur : 1,5 s, rejoué toutes les 30 ticks en marche ;
  - turbine : 2 s, toutes les 40 ticks si elle produit, plus grave en MK2/MK3 ;
  - alarme du réacteur : bitonale, toutes les 60 ticks à 50 % de chaleur, toutes les 20 ticks à 80 % ;
  - Geiger : 3 clics tenu en main, processus de Poisson à chaque tick à partir du débit de la dernière seconde (0,02 clic/tick de fond + 0,015 par mSv/h).
- Placeholders `_front_on` : `_front` éclairci dans la zone x 3..12, y 3..10 et sur la ligne 12. Vraies textures demandées à ChatGPT (lot 4, étape E).
- Test `GeigerClickTest`. Build : 109 tests, 0 échec. `TESTS_EN_JEU.md` §4 : lignes « en marche » et « sons ».

## 4 décembre 2026 — Claude — Minerais sur la pierre vanilla (2 couches)

- Nathan : « les minerais avec comme fond la texture de base de stone de Minecraft ».
- Modèles des 13 minerais (`gen_content.py`, type `ore`) : 2 cubes superposés, `minecraft:blocks/stone` puis `newreactors:blocks/<minerai>_overlay`, comme l'herbe vanilla. Particule = `<minerai>.png`. Rien de Mojang dans le dépôt, et la pierre suit le pack de ressources.
- `NRBlock` : rendu `CUTOUT_MIPPED` pour les blocs `*_ore`.
- `tools/ore_overlay.py` : la pierre de référence est le pixel majoritaire des 13 minerais, tout pixel qui s'en écarte de plus de 18 est un éclat, et le reste devient transparent. À relancer après chaque retouche. Overlays générés à partir des minerais actuels (22 à 26 px d'éclats chacun), rendu vérifié sur `stone.png` 1.10.2.
- Demande lot 4 : §2.1 ajouté (ChatGPT livre toujours les PNG complets).
- Build : 108 tests, 0 échec.

## 4 décembre 2026 — Claude — Demande lot 4 (minerais, objets, armure, verre, contrôleurs, conduits)

- Branche `textures-lot4` depuis `textures-lot3`. Demande : `docs/DEMANDE_CHATGPT_TEXTURES_LOT4.md`, 56 textures en 4 étapes livrées une par une :
  - A : 13 minerais, 4 bruts, corium, déchets vitrifiés ;
  - B : assemblages, fûts, tête de barre, roulement, bobines, enroulement, isolateur, pales ;
  - C : cartouches, Geiger, dosimètre, clé, iodure, manuel, armure (icônes et couches 64×32 avec alpha conservé) ;
  - D : verre (CUTOUT, alpha binaire), 3 contrôleurs, 4 conduits.
- Sections relevées dans les modèles : `fluid_pipe` et `hv_cable` 5..11 (bandes 5..10), `lv_cable` et `drive_shaft` 6..10 (bandes 6..9).
- Pas de commit ChatGPT avant le « go » de Nathan.

## 4 décembre 2026 — Claude — Vérification du lot 3 (ChatGPT `ab4f972`)

- 113 PNG uniquement (111 blocs + 2 items) et la note. Aucun JSON ni Java modifié.
- `check_lot3.py` relancé : 111/111 OK. Les 2 items sont en RGBA 16×16 avec un alpha binaire. Le tube de zircaloy, fin et vert pâle, se distingue bien de l'arbre de turbine, épais et à bride.
- Build : 108 tests, 0 échec. Jar sur `dist-jar`. Ligne lot 3 ajoutée à `TESTS_EN_JEU.md` §1.
- Remarques mineures, à revoir après le test en jeu : lixiviateur et convertisseur proches à ×1, bride du port de vapeur peu contrastée, résistance du pressuriseur.

## 4 décembre 2026 — Codex — Lot 3, textures approuvées sur planches

- Nathan a donné son accord après la seconde revue des planches. Les 113 PNG ont été redessinés en 16 × 16 à partir de la branche `textures-lot3` au commit `df77099`. Le lot comprend 81 faces de machines MK1 à MK3, 26 faces de blocs énergie et annexes, 4 ports non formés et 2 objets (tube de zircaloy et arbre de turbine).
- Les 113 PNG correspondent pixel pour pixel aux cartes de la revue. Les 111 faces de blocs sont opaques et les 2 objets ont un fond transparent. Les mécanismes des façades tiennent dans x = 3..12 et y = 3..10. Les voyants de palier sont centrés sur la ligne 12.
- Vérification de 40 faces de raccord contre les modèles du dépôt. Les brides de tuyau occupent 4..11 sur chaque axe et leur ouverture 5..10. Le tuyau et le câble HT remplissent ces 6 × 6 pixels. Le câble BT, centré, laisse 1 pixel de chaque côté. Les moyeux des turbines et alternateurs occupent 6..9, soit les 4 × 4 pixels de l’arbre.
- Contrôle exécuté depuis la racine du dépôt avec `python3 tools/check_lot3.py src/main/resources/assets/newreactors/textures/blocks`. Sortie exacte, code de retour 0.

```text
111/111 OK
```

Le rendu des raccords et la lisibilité des neuf façades restent à vérifier dans Minecraft.

## 4 décembre 2026 — Claude — Lot 3 : règle de lisibilité, on reste en 16×16

- Nathan : « trop fouillis, on comprend rien en regardant un bloc, passer en 32×32 ou 64×64 ? ». Décision proposée : rester en 16×16. Le jeu, les lots 1 à 2 b et les modèles des conduits sont en 16×16, et une densité de pixels mélangée jure à côté des blocs vanilla. Plus de résolution, c'est plus de détails, donc plus de fouillis.
- Ajout du §2.3 à la demande : une idée par face, 3 matières au maximum, carrosserie calme, `_side` et `_top` plus simples, test du coup d'œil sur une planche ×1 / ×2.

## 4 décembre 2026 — Claude — Lot 3 : 1re livraison ChatGPT refusée, grille imposée

- Nathan, sur les planches machines : « les ports des tuyaux pas centrés, pas ouf, pas d'effort ». Retours précédents : MK3 kaki, faces avant trop sombres, piscine en bois, dessus du distillateur et du mélangeur ratés, convertisseur illisible.
- `DEMANDE_CHATGPT_TEXTURES_LOT3.md` §2.2 :
  - repartir de zéro, avec une carte ASCII 16×16 par texture ;
  - coordonnées imposées : zone du mécanisme, voyants, rivets, brides de tuyau x 4..11 avec ouverture 5..10 = section du `fluid_pipe`, moyeu d'arbre 6..9 ;
  - motifs symétriques.
- Nouveau `tools/check_lot3.py` : taille, opacité, barycentre du détail centré (± 1 px), moins de 45 % de pixels très sombres sur les faces avant et côtés, contraste. Exigé : 0 KO. Ce n'est qu'un filet de sécurité, la planche ×16 avec la grille reste à relire.

## 4 décembre 2026 — Claude — Lot 3 : rappel de l'existant dans la demande

- Nathan : ChatGPT n'est pas à jour. Ajout du §0 bis à `DEMANDE_CHATGPT_TEXTURES_LOT3.md` : lingots, poudres et seaux déjà faits et validés en jeu. Les PNG des lingots et des poudres ne servent que de repli à `VanillaItemPalettes`. Liste de ce qu'il ne faut pas toucher, et consigne de repartir de la dernière version de `textures-lot3`.

## 4 décembre 2026 — Claude — Lot 3 : préparation des machines orientées, demande ChatGPT

- Branche `textures-lot3` depuis `main`. Nathan : « refaire les textures des machines en général ».
- `MachineBlock` : propriété `FACING` horizontale, face avant vers le joueur à la pose, meta = index horizontal (les anciens blocs meta 0 → sud), `withRotation` / `withMirror`. Les faces E/S restent absolues.
- `gen_content.py` :
  - machines → `block/orientable` (`_front`, `_side`, `_top`), blockstates `facing=` avec rotation y ;
  - 13 blocs énergie et annexes (`COLUMN_BLOCKS`) → `block/cube_column` (`_side`, `_top`) ;
  - placeholders générés sous ces noms.
- PNG migrés :
  - 27 machines : `git mv` vers `_front`, copies vers `_side` et `_top` ;
  - 13 blocs en colonne : `git mv` vers `_side`, copie vers `_top`.
  
  Rendu identique à avant tant que ChatGPT n'a pas livré.
- Contrôles : toutes les textures référencées par les modèles existent ; build OK, 108 tests, 0 échec.
- Demande : `docs/DEMANDE_CHATGPT_TEXTURES_LOT3.md` (81 PNG machines, 26 blocs en colonne, 4 ports non formés, `zircaloy_tube` et `turbine_shaft`). ChatGPT ne committe qu'après le « go » de Nathan.
- `TESTS_EN_JEU.md` §4 : ligne d'orientation à la pose.

## 4 décembre 2026 — Codex — Vérification de l’archive de textures

- Les 155 PNG de `textures.zip` correspondent octet pour octet à l’import initial `adf6286`. Leurs identifiants sont uniques et correspondent tous à une ressource de `main`. Sur `7acab23`, 118 fichiers sont identiques et 37 ont évolué depuis l’import initial : 26 textures du lot 2, 10 seaux et l’icône du manuel.
- Le ZIP couvre 26 des 29 PNG du lot 2. Il ne contient ni `drive_shaft.png` ni les deux PNG `exhaust_steam_*`. Les 26 identifiants du lot 2b figurent dans le ZIP, dont 13 avec un PNG de repli plus ancien que celui de `main`. Le rendu recoloré à l’exécution et les PNG de repli restent en place.
- Les PNG sont tous en RGBA 8 bits par canal. Les 60 blocs et les 20 sprites de fluides sont opaques et mesurent 16 × 16. Les 73 objets font 16 × 16 et les 2 couches d’armure 64 × 32, avec des pixels transparents. Aucun pixel semi-transparent ni fichier `.mcmeta` dans le ZIP.
- Seule cette note est modifiée. Le ZIP n’apporte aucune ressource nouvelle. Les scripts `tools/import_folder.py` et `tools/import_texture.py` recalculent les palettes et peuvent modifier la transparence, donc la vérification s’est faite directement sur les PNG.
- Vérifié hors jeu sur Forge 1.10.2 avec Java 8 : `clean test build` réussi, 108 tests passés, 0 échec. Gradle a utilisé JUnit 4.12 et Hamcrest 1.3 fournis localement via une configuration temporaire hors dépôt. Les 155 ressources du JAR correspondent octet pour octet aux fichiers actuels de `main`. Aucun essai en jeu supplémentaire.

## 4 décembre 2026 — Claude — Lots 2 et 2 b validés en jeu

- Nathan : « tout good » sur le jar `1aef592` (lingots, poudres et textures lot 2). Lignes cochées dans `TESTS_EN_JEU.md` §1.
- Reste à confirmer : nausées (plafond 2 000 mSv, barre d'action), tests 4 à 11.

## 4 décembre 2026 — Claude — Vérification du lot 2 b (Codex)

- Commit Codex `e6dabe3` relu : recoloration à l'exécution des sprites `minecraft:items/iron_ingot` et `redstone_dust` dans l'atlas (`TextureStitchEvent.Pre`), et modèles d'items remplacés au `ModelBakeEvent`. Rien de Mojang dans le dépôt. Le retour de `TextureAtlasSprite.load` a été vérifié dans les sources Forge 12.18.3.2511 : `false` = sprite assemblé, `true` = ignoré, le modèle d'origine reste alors en place. La javadoc dit l'inverse, mais le code de `TextureMap` fait foi.
- Corrigé : le tableau des niveaux de mipmap était dimensionné d'après la taille du sprite. `TextureUtil.generateMipmapData` lit jusqu'au niveau réglé dans les options, donc un pack 8×8 avec mipmap 4 aurait planté (`ArrayIndexOutOfBounds`). Il est maintenant dimensionné au maximum des deux.
- Ajouté : `VanillaItemPalettesTest` (bornes de palette, alpha conservé, transparence intacte, même luminosité = même couleur). Build : 108 tests, 0 échec. Jar sur `dist-jar`.
- Docs : README, `TESTS_EN_JEU.md` §1.
- Les PNG lot 2 des 17 lingots et 9 poudres ne servent plus que de repli.

## 4 décembre 2026 — Codex — Lot 2b, palettes sur les sprites vanilla

- Les 17 lingots et les 9 poudres réutilisent au chargement client les sprites du fer et de la redstone de Minecraft. Seules les couleurs RVB sont remappées, avec les positions, les nuances et l’alpha de la texture source. Aucun PNG vanilla n’est ajouté au dépôt. Les JSON et les anciens PNG du mod sont conservés.
- Aperçu avant/après et planches à ×8 livrés avec le compte rendu. L’alpha des 26 aperçus correspond à leur référence pixel pour pixel. Les classes modifiées compilent sur la copie de test Forge 1.10.2. Vérifier en jeu l’inventaire, les objets en main et le rechargement des ressources.
- À envisager dans un autre lot : différencier le tube de zircaloy et l’arbre de turbine, dont les silhouettes d’objets en inventaire sont proches.

## 3 décembre 2026 — Claude — Demande lot 2 b : lingots et poudres façon vanilla

- Nathan : lingots au gabarit du lingot de fer vanilla, poudres (graphite, UO2, carbure de bore) au gabarit de la redstone.
- Demande écrite : `docs/DEMANDE_CHATGPT_TEXTURES_LOT2B.md`. Elle couvre un gabarit commun aux 17 lingots (palette seule, sans détail) et un gabarit commun aux 9 poudres, avec des paillettes de couleur différente pour les 3 noires. Le zirconium doit être gris, plus beige.
- Pas de code modifié. À vérifier au retour : alpha identique au sein de chaque famille, 16×16 RGBA, aucun JSON.

## 3 décembre 2026 — Claude — Vérification des textures lot 2 (Codex)

- Commit Codex `1125592` vérifié : 29 PNG, tous RGBA 16×16 comme avant, aucun JSON ni blockstate modifié, aucun PNG aux pixels inchangés.
- Arbre de transmission : bande A (lignes 6 à 9) = bande B (colonnes 6 à 9) transposée, pixel pour pixel ; reflet clair en haut / à gauche, ombre en bas / à droite ; carré central 6..9 = collier. Conforme au modèle `drive_shaft_core` (6..10).
- Vapeur détendue : deux PNG 16×16, pas de `.mcmeta` avant ni après.
- Build : 106 tests, 0 échec. Jar sur `dist-jar`.
- Ajouté à `TESTS_EN_JEU.md` §1 : contrôle visuel du lot 2.
- Reste : rendu en jeu ; fonds des ports non formés encore dans l'ancienne teinte de coque (signalé par Codex, hors lot).

## 3 décembre 2026 — Codex — Textures lot 2, priorités P1 à P3

- Refonte de 29 PNG RGBA. P1 : arbre de transmission à stries axiales sur une section de 4 pixels, tête de barre de contrôle à six bras, et vapeur détendue à volutes rondes ou traînées verticales. Les deux PNG de vapeur conservent leur format 16 × 16.
- P2 : 10 lingots, 3 aubes, 3 poudres et 2 pastilles différenciés. Les silhouettes des lingots, aubes et poudres ont été conservées. Les pastilles prennent une forme cylindrique de trois quarts.
- P3 : 4 minerais sur une pierre commune, béton de tour plus contrasté, béton baryté à granulats et joints de banche, coque non formée boulonnée dans la palette MK1.
- Vérifié hors jeu : noms, dimensions et transparence des PNG, rotation exacte des bandes de l’arbre. Comparatifs avant/après à ×8, avec l’arbre droit, en coude et en T, livrés avec le compte rendu. Rendu Minecraft encore à vérifier.
- À revoir séparément si besoin : les fonds des ports non formés utilisent encore l’ancienne teinte de coque. Ils restent hors du périmètre de ce lot.

## 3 décembre 2026 — Claude — Nausées sans source, demande textures lot 2

- Nathan : « toujours nausée même avec rien dans l'inventaire loin du réacteur ». Cause : dose enregistrée sur le joueur (données « persisted », conservées même à la mort), accumulée avec l'ancienne récupération de 0,5 mSv/min. Sans limite, une vieille dose de 20 000 mSv donnait encore 40 min de nausées, et aucun message, puisque le niveau ne montait pas. Les zones de fusion plafonnent à 300 mSv/h et ne peuvent pas dépasser le seuil seules.
- Corrigé : dose bornée à 2 000 mSv (`RadiationModel.MAX_DOSE`, `clampDose` à chaque lecture), donc au plus ≈ 19 min de nausées sans exposition. Remise à zéro à la mort (`PlayerEvent.Clone`). Barre d'action chaque seconde pendant les nausées (`msg.newreactors.sick_status`). Le dosimètre affiche les minutes restantes (`minutesToRecover`).
- Test `vieilleDoseEnormeBorneeEtRecuperable`. 106 tests, 0 échec.
- `docs/DEMANDE_CHATGPT_TEXTURES_LOT2.md` : P1 arbre, tête de grappe, vapeur détendue ; P2 lingots gris, aubes, poudres noires, pastilles ; P3 minerais proches, tour, béton baryté, casing non formé.

## 3 décembre 2026 — Claude — Vérification du commit Codex tuyaux et seaux

- `749a76a` vérifié : 14 PNG 16×16 RGBA ; sur les 3 conduits, bande A = bande B tournée de 90° (contrôle au pixel) ; les 11 seaux ont la même emprise (volutes en plus pour les vapeurs).
- Manuel FR/EN : la phrase sur la pompe primaire avait disparu, remise.
- À faire plus tard (relevé par Codex) : arbre de transmission, tête de barre de contrôle, vapeur détendue immobile/en mouvement.

## 3 décembre 2026 — Codex — Tuyau, câbles et seaux

- Refonte de 14 PNG RGBA 16 × 16. Tuyau clair, ligne HT à liseré jaune et câble BT à âme cuivre visible au raccord. Les bras lisent le même motif tourné de 90° entre les bandes A et B. Les 11 seaux ont le même corps et des contenus repérables par leur couleur, leurs volutes ou leurs marques.
- Corrigé deux entrées par langue dans le manuel. La consommation d’eau suit la puissance et le condenseur ferme la boucle. La tenue NRBC ramène la dose à 10 %, puis à 2 % avec HEPA. Le manuel indique les sources d’exposition et le diagnostic par chat ou Geiger.
- À revoir séparément : `drive_shaft.png` (motif quadrillé et stries coupées comme sur les anciens conduits), `control_rod_head.png` (silhouette sombre et difficile à lire) et les deux PNG `exhaust_steam_still.png` / `exhaust_steam_flow.png` (volutes qui se distinguent peu entre les deux états).
- Contrôlé hors jeu : RGBA 16 × 16, rotation exacte des bandes et corps commun des seaux. Aperçu ×8 des conduits droits, des coudes, des T et des seaux livré avec le compte rendu. Rendu Minecraft encore à vérifier.

## 3 décembre 2026 — Claude — Eau proportionnelle, radioprotection, demande textures tuyaux et seaux

- Nathan : écran du réacteur et 4 fonds « propres ». Eau du réacteur : « proportionnel ». Nausée « même avec armure quand le réacteur produit ». Tuyaux, câbles et seaux « moches ».
- Eau : `ReactorThermal.coolantDemand` = 1 mB pour 1 000 mB de vapeur produite au tick précédent, reste reporté (NBT `coolantRest`), soit exactement le condensat du condenseur. MK1 1 mB/t, MK2 5, MK3 5 000 à pleine puissance. Réservoir selon le palier (`coolantCapacity` : 10 000 mB, 100 000 pour le MK3). Les capacités d'eau et de vapeur sont lues depuis le palier, donc identiques côté client (avant : 10 000 côté client).
- Radioprotection : cause trouvée. Le réacteur en marche n'irradie pas. La dose vient de l'inventaire : un stack d'assemblages usés chauds fait ≈ 1 500 mSv/h à 60 GWj/t, et tenue sans HEPA ×0,3 avec 8 stacks donnait 1 750 mSv à l'équilibre. Changements : tenue complète ×0,1 (×0,02 avec HEPA), récupération 5 mSv/min + 10 %/min (avant 2 %). Message de chat au début des nausées (dose, débit, source principale, pièces NRBC, HEPA). Le Geiger affiche aussi la source principale.
- Tests : `ReactorThermalTest` +3 (eau proportionnelle, égale au condensat, réservoir par palier). `RadiationModelTest` : facteurs mis à jour et +2 tests (8 stacks d'usés chauds sans nausée avec la tenue, 2 000 mSv redescendus en moins de 20 min). 105 tests, 0 échec.
- `docs/DEMANDE_CHATGPT_TEXTURES_TUYAUX_SEAUX.md` : 3 conduits (zones UV réellement affichées par le modèle), 11 seaux sur une seule silhouette, 2 lignes du manuel devenues fausses (eau, facteurs NRBC).
- Reste en jeu : boucle fermée MK2/MK3, nausées avec la tenue, message de chat.

## 3 décembre 2026 — Claude — Vérification du commit Codex des fonds de télémétrie

- `12c05fc` vérifié : 4 PNG RGBA 256×256, cadres conformes à `DEMANDE_CHATGPT_GUI_INFO.md` (écran 146×86 ou 162×86 et 140×64 pour la batterie, puits 12×86 ou 12×64, logement de LED en W − 14). `gen_content.py --gui` régénère des textures identiques au pixel près.
- Corrigé : la colonne de droite de l'écran du réacteur passe de x = 88 à x = 94 (`R_SCREEN_COL_X`), car « 100.00% » et « 1890 MW » touchaient « mSv/h » et « GWj/t ». Maquette `reactor.png` régénérée.
- Corrigé : ligne vide qui coupait le tableau « Dispositions » de `GUI_STYLE.md` en deux.
- `GuiLayouts.java` régénéré : ajout de la couleur `exhaust_steam`, qui manquait par rapport au générateur.
- Reste à vérifier en jeu : lisibilité de l'écran du réacteur en FR et EN, rendu des 4 fonds.

## 3 décembre 2026 — Codex — Fonds des interfaces de télémétrie

- Quatre PNG RGBA 256 × 256 ajoutés pour la turbine, le condenseur, l’alternateur et la sous-station, ainsi que la batterie. Les fonds utilisent la charte des machines et laissent les textes, les jauges actives et les graduations au jeu.
- Génération intégrée à `tools/gui_layouts.py` et `tools/gen_content.py`. Les maquettes et le tableau de `GUI_STYLE.md` sont à jour.
- GUI réacteur : titre « Inventaire » remonté et espace réservé entre chaque libellé et sa valeur. La pureté garde deux décimales. Maquettes comparées au réacteur et au distillateur, dimensions vérifiées et classes du GUI compilées hors jeu sur la copie de test Forge 1.10.2. Vérifier la lisibilité et la superposition avec les slots dans Minecraft, en FR et EN.

## 3 décembre 2026 — Claude — Fonds texturés optionnels et demande GUI pour ChatGPT

- Nathan : « pour les GUI, Chat va les faire pareil que les autres ». `GuiDraw.background(name, …)` dessine `textures/gui/{name}.png` s'il existe, sinon le fond par le code reste. Utilisé par `GuiInfo` (`info_turbine`, `info_condenser`, `info_power`) et `GuiBattery` (`battery`).
- `docs/DEMANDE_CHATGPT_GUI_INFO.md` : fichiers, coordonnées exactes, ce que le code dessine par-dessus, et les chevauchements du GUI réacteur (« Pureté », « Inventaire »).
- Texture du port électrique jugée moche par Nathan : sa capture montre l'ancien placeholder (carré rouge bordé de vert). La texture de ChatGPT (`ecd5114`, éclair) est dans le jar actuel.
- Build : 100 tests, 0 échec. Jar sur `dist-jar`.

## 3 décembre 2026 — Claude — GUI manquants et radioprotection

- Demande de Nathan : « faire toutes les interfaces manquantes » et « radioactivité : nausée même avec armure ».
- GUI : `GuiInfo` / `ContainerInfo` / `InfoTile` (ids 3 à 5) pour turbine, condenseur, alternateur, sous-station. Ils remplacent les messages de chat. `PowerTile` mémorise l'entrée et la sortie du dernier tick, `TurbineTile` le débit de vapeur. Les ports de réacteur ouvrent le GUI du contrôleur (portée 32 blocs). Fond dessiné par le code : ChatGPT peut le restyler (charte `GUI_STYLE.md`).
- Pas de GUI (normal) : tuyaux, câbles, ligne HT, arbre, tour, casing, verre, blocs passifs (séparateur, pressuriseur, récupérateur).
- Radioprotection : la cause était la récupération à 0,5 mSv/min (100 min de nausées pour 300 mSv, même avec la tenue mise après coup), plus la tenue en tout ou rien. Maintenant : récupération 5 mSv/min + 2 %/min, et chaque pièce NRBC compte (×0,85 à ×0,55, tenue complète ×0,3 / ×0,1 avec HEPA).
- Lang via `gen_content.py` (`gui.newreactors.info.*`, `%%` respectés). Tests : +3 (`RadiationModelTest`). Build : 100 tests, 0 échec. Jar sur `dist-jar`.
- Reste à faire : test en jeu (`TESTS_EN_JEU.md` §10 et §10 bis).

## 3 décembre 2026 — Claude — Machines qui poussent leurs fluides, pompe du distillateur

- Constat sur la capture de Nathan (distillateur → tuyau → port d'eau) : les machines ne poussaient rien et les tuyaux n'aspirent pas. L'eau déminéralisée restait dans le distillateur.
- `MachineTile` : `pushFluids` pousse `tankOut` (+ queues de la centrifugeuse) vers les voisins des faces de sortie, 200 mB/t max. Le drapeau `pushing` empêche le fluide de revenir dans la même machine par le tuyau.
- Distillateur : `pullWaterSources`, +50 mB/t d'eau par source vanilla collée à une face d'entrée (source non consommée).
- Docs : `DESIGN.md` (§ raccordements), `TESTS_EN_JEU.md` §7 bis, `README.md`.
- Build : 97 tests, 0 échec. Jar sur `dist-jar`.
- Reste à faire : test en jeu (distillateur collé à l'eau → tuyau → port d'eau, sans seau).

## 3 décembre 2026 — Claude — Revue du port électrique de `ecd5114` et jar

- Aucune modification de code. Commit de ChatGPT vérifié :
  - les 4 PNG font 16×16, opaques, et sont cohérents avec les autres ports (aperçu : voyant rouge, fonds MK1 à MK3) ;
  - manuels : JSON valides, même structure en FR et EN, tous les identifiants `newreactors:` existent, recette et rendements 90/95/99 % cités.
- Build : `gradlew clean test build`, 97 tests, 0 échec. Jar sur `dist-jar` : 484022 octets, MD5 `6d59067570fa810fdaa13fdb25a01dfb`.
- Reste à faire : test en jeu (`docs/TESTS_EN_JEU.md` §7 bis, port électrique).

## 3 décembre 2026 — Codex — Port électrique de la cuve

- Import des quatre textures 16 × 16 du port électrique. Les trois variantes formées reprennent les fonds de coque MK1 à MK3 et leur voyant rouge est allumé.
- Manuels FR et EN mis à jour avec la recette, le montage via turbine et port électrique, les rendements par palier et le diagnostic au clic droit. Les deux chaînes électriques sont décrites.
- Vérifié hors jeu. Les bordures des textures formées correspondent à leur coque et les deux livres conservent les mêmes 13 chapitres. Le rendu et la sortie RF/t restent à vérifier dans Minecraft.

## 3 décembre 2026 — Claude — Port électrique de la cuve

- Demande de Nathan : l'électricité ne se branche pas. Il veut une sortie dédiée, comme pour l'eau et la vapeur. Il a choisi (2 questions) un port électrique sur la cuve, la turbine restant obligatoire. Montage : port de vapeur → tuyau → turbine, puis le courant de la turbine ressort par le port électrique → ligne HT → sous-station → câble BT. Unité : RF.
- Bloc `reactor_power_port` : `ReactorPortBlock.Kind.POWER`, formé par palier comme les autres ports.
  - Classé `ALTERNATOR` dans `EnergyNodes`.
  - Capability énergie sans stock ni extraction. Reçoit seulement d'une turbine ou d'un arbre collés.
- Liaison turbine → réacteur :
  - `ReactorTile.pushSteam` et `pushSteamFromPort` posent `TurbineTile.sendingReactor` pendant leurs envois ;
  - la turbine qui reçoit la vapeur retient ce contrôleur (`feeder`, valable 40 ticks) ;
  - le RF que n'a pris aucun alternateur ni arbre collé part vers `ReactorTile.deliverPower`.
- `deliverPower` :
  - applique le rendement de bobine du palier (`PowerChain.portCoil` : 90 / 95 / 99 %) ;
  - pousse vers les voisins des ports électriques acceptés par `EnergyRoute` après un alternateur (ligne HT, sous-station) ;
  - compte les RF/t sortis, affichés au clic droit sur le port (`msg.newreactors.power_port`).
- Recette provisoire : casing + bobine d'alternateur cuivre + cuivre. Textures provisoires (rouge).
- Demande ChatGPT : §7 de `docs/DEMANDE_CHATGPT_RACCORDEMENTS.md` (4 textures + manuel).
- Tests : `PowerChainPortTest` (2).
- Docs : `DESIGN.md` §5 / §5.1, `TESTS_EN_JEU.md` §7 bis, `README.md`.
- Vérifié : `gradlew clean test build`, 97 tests, 0 échec, aucun modèle manquant. Jar sur `dist-jar` : 482580 octets, MD5 `894b3bfa92a18efbf16c0d3d0ee09ec4`. **Non testé en jeu.**

## 3 décembre 2026 — Claude — Le réacteur sans eau ne chauffait pas ; boutons « Format error »

- Retour de Nathan (GUI réacteur MK1 5×5×5) : « Actif », 112 RF, pas d'eau, et la température reste à 20 °C.
- Cause :
  - le refroidissement passif (0,01 %/tick) était toujours retiré ;
  - à 112 RF/t, le gain n'est que de 0,05 × 112 / 2000 = 0,0028 %/tick ;
  - la chaleur restait donc à 0. Un réacteur sous environ 20 % de puissance ne chauffait jamais sans eau.
- Correctif (`ReactorThermal.step`) : le passif ne joue qu'à l'arrêt (sortie 0) ou avec de l'eau. Sans eau, un cœur qui produit chauffe toujours.
- Effets :
  - fusion sans eau à pleine puissance en 2 400 ticks au lieu de 3 333 ;
  - avec eau, rien ne change.
- Tests :
  - `ReactorThermalTest` mis à jour ;
  - 3 nouveaux tests : un petit réacteur sans eau chauffe, un petit réacteur avec eau reste froid, un réacteur arrêté sans eau refroidit ;
  - `ReactorTierTest` (MK3) ajusté à 0,05 %/tick.
- Boutons du GUI réacteur « Format error » : `gui.newreactors.rod_minus` / `rod_plus` valaient « -10% » / « +10% ». Or `I18n.format` passe par `String.format`, et un « % » seul y fait planter. Nouvelles valeurs : « -10 %% » / « +10 %% » dans `gen_content.py`, ce qui affiche « -10 % ».
- Garde-fou : `LangFormatTest` (nouveau) échoue si une clé `gui.*` ou `msg.*` contient un « % » non échappé.
- Défauts de mise en page du GUI réacteur vus sur la capture, **à faire par ChatGPT** (GUI) :
  - « Pureté » chevauche sa valeur « 100,00 % » ;
  - le titre « Inventaire » chevauche le haut des slots.
- Docs : `DESIGN.md` §4 (bilan thermique), `TESTS_EN_JEU.md` §6 bis.
- Vérifié : `gradlew clean test build`, 95 tests, 0 échec. Jar sur `dist-jar` : 474596 octets, MD5 `6c0153c75dca1f212df05895b296dfe8`.

## 3 décembre 2026 — Claude — Interface de la batterie ; pourquoi elle ne se charge pas

- Retour de Nathan :
  - montage contrôleur → câble BT → sous-station → batterie, la batterie reste à 0 RF ;
  - les clics droits remplissent le chat de « Batterie : 0 / 1000000 RF ». Il veut une interface.
- Pourquoi la batterie ne se charge pas : ce n'est pas un bug. Le contrôleur produit de la **vapeur**, pas des RF, et la sous-station n'avait aucune source. Chaîne attendue (DESIGN §5 / §5.1) : port de vapeur → tuyau → turbine → arbre → alternateur → ligne HT → sous-station → câble BT → batterie.
- Interface batterie :
  - `GuiBattery` + `ContainerBattery`, id `GuiHandler.BATTERY` = 2 ;
  - charte `GUI_STYLE.md` : cadre biseauté, écran sombre, jauge énergie orange avec sprites, LED ;
  - contenu : charge (RF et %), entrée et sortie en RF/t, « pleine dans » / « vide dans », état ;
  - fond dessiné par le code, sans PNG : rien à faire pour ChatGPT, qui peut le restyler s'il le veut.
- `BatteryTile` : suivi des flux `lastIn` / `lastOut` par tick.
- `BatteryBlock` : le clic droit ouvre l'interface au lieu d'écrire dans le chat. Accroupi, il pose un bloc contre la batterie.
- Lang : clés `gui.newreactors.battery.*` ajoutées dans `gen_content.py`. Supprimées : `msg.newreactors.battery*`, devenues inutiles.
- Manuel : la phrase « La batterie affiche sa charge » reste juste (elle passe maintenant par l'interface) : pas de modification.
- Vérifié : `gradlew clean test build`, 91 tests, 0 échec. Jar sur `dist-jar` : 474551 octets, MD5 `4ff0b28ace5d3851bbc29d1ca714a2cf`. **Interface non vue en jeu.**

## 3 décembre 2026 — Claude — Correctif : le réacteur ne s'assemblait pas avec de l'air devant le contrôleur

- Symptôme (capture de Nathan) : coque 5×5×5 MK1, verre 3×3 sur la face avant, contrôleur au centre, rien devant. Pas de coque formée.
- Cause : `validateStructure` lançait **un seul** parcours depuis tous les voisins d'air du contrôleur, intérieur **et** extérieur. L'air extérieur touchait le sol, donc « trou dans la coque », donc structure invalide. Avant, ça passait uniquement parce que la turbine collée devant le contrôleur bouchait l'extérieur. Le bug est présent depuis le début ; il est devenu visible quand les tuyaux ont rendu la turbine collée inutile.
- Correctif : `sim/reactor/InteriorScan` (pur Java, 3 tests). Chaque voisin d'air est essayé séparément, et le premier volume fermé dans les limites du palier est l'intérieur. `ReactorTile.validateStructure` l'utilise.
- Docs : `DESIGN.md` §5.1, `TESTS_EN_JEU.md` §7 bis.
- Vérifié : `gradlew clean test build`, 91 tests, 0 échec. Jar sur `dist-jar` : 469680 octets, MD5 `7849f63b46ea23962733e13ec78a840b`. **À revalider en jeu.**

## 3 décembre 2026 — Claude — Revue des textures et manuels de `b5a0faa`

- Aucune modification de code. J'ai vérifié le commit de ChatGPT :
  - les 36 PNG font 16×16 et sont opaques, sauf le verre (alpha 0/255, avec des pixels transparents) et le seau ;
  - `frame_h` est bien `frame_v` tourné de 90°, pour les trois paliers ;
  - aperçu d'une face 5×5 pour MK1, MK2 et MK3 (coins, cadre, faces, verre, 3 ports) : raccords propres, aucun cadre répété ;
  - manuels : JSON valides, structure FR et EN identique, tous les `newreactors:<id>` existent ;
  - les trois phrases devenues fausses ont disparu.
- Build : `gradlew clean test build`, 88 tests, 0 échec. Jar sur `dist-jar` : 465787 octets, MD5 `f6ae3ea513a9724e1145097e1b8b8cd4`.
- Reste à faire : rendu en jeu (`docs/TESTS_EN_JEU.md` §7 bis).

## 3 décembre 2026 — Codex — Textures et manuel des raccordements

- Import des 36 PNG 16 × 16 demandés. Le verre a été importé avec `--cutout`. Vérification pixel par pixel des bords des faces, de la rotation à 90° des cadres et de la répétition verticale des barres. Le verre a uniquement des pixels d’alpha 0 ou 255.
- Manuels FR et EN mis à jour pour les trois paliers. Arêtes et coins obligatoires, verre et barres visibles, placement des ports, circuits vapeur et eau, chaîne électrique, batteries, diagnostics et neuf recettes vérifiées dans les deux livres.
- Les 13 chapitres suivent la même structure dans les deux langues et les liens internes sont valides. À vérifier en jeu selon [TESTS_EN_JEU.md](TESTS_EN_JEU.md), section 7 bis.

## 3 décembre 2026 — Claude — Cadre obligatoire, barres visibles, demande ChatGPT revue

- Demande de Nathan :
  - rendre les arêtes obligatoires ;
  - voir les barres dans le réacteur, comme sur l'image de référence ;
  - tout vérifier pour ChatGPT.
- `ReactorTile.framesComplete` : les 12 arêtes et les 8 coins doivent être en casing. Tolérés : séparateur ou pressuriseur, et core catcher MK3. Verre et ports y sont interdits. Les manuels de ChatGPT comptent déjà 98 positions en 5×5×5, donc des arêtes pleines : rien n'y devient faux.
- Barres visibles :
  - `client/ReactorRenderer` : TESR du contrôleur, rendu global, boîte de rendu égale à la coque, distance 128 ;
  - `sim/reactor/RodLayout` : colonnes tous les 2 blocs, du centre vers les bords, au prorata des assemblages (3 tests) ;
  - synchro client dans `ReactorTile` : `getUpdateTag`, `handleUpdateTag`, `getUpdatePacket`, `onDataPacket`, et `syncVisual` qui envoie une mise à jour du bloc dès que l'état change ;
  - textures provisoires `textures/models/fuel_rod.png` et `control_rod.png` ;
  - enregistrement par `CommonProxy.registerRenderers()`.
- `tools/import_texture.py` : nouvelle option `--cutout`, qui garde la transparence en alpha 0 ou 255. Sans elle, le verre aurait été importé opaque (les blocs étaient forcés en alpha 255).
- `docs/DEMANDE_CHATGPT_RACCORDEMENTS.md` réécrit :
  - 36 textures, avec des noms vérifiés un par un contre le code et les modèles (tous présents en placeholder) ;
  - contraintes de raccord (face, frame_v, frame_h, corner) ;
  - la liste des textes du manuel devenus faux (turbine collée, « un tuyau peut invalider la coque », alternateur collé) ;
  - les ajouts au manuel et le tableau des recettes avec leurs id.
- Docs : `DESIGN.md` §5.1, `TESTS_EN_JEU.md` §7 bis, `README.md`.
- Vérifié : `gradlew clean test build`, 88 tests, 0 échec. Jar sur `dist-jar` : 459429 octets, MD5 `a9dbcf0ba5373af69ce7f059cf894eae`. **Rendu des barres non testé en jeu** : orientation des faces, lumière, synchro.

## 3 décembre 2026 — Claude — Coque formée par palier avec cadre sur les arêtes, verre de réacteur

- Demande de Nathan, avec une image de référence (`docs/gui/mockups/reacteur_forme_reference.png`, cube 5×5×5 avec cadre, hublots et ports). Il veut une texture qui s'adapte à toutes les tailles et qui change selon le MK, un cadre sur les arêtes et un verre de réacteur.
- `FormedBlock` : la propriété `formed` n'est plus un booléen mais un enum `none` / `mk1` / `mk2` / `mk3`. Elle vaut pour les ports et le casing.
- `ReactorCasingBlock` (nouveau) : propriété `part` = face / corner / frame_x / frame_y / frame_z, calculée par `partAt` selon la position dans la boîte. Meta sur 16 valeurs : 0 = normal, sinon 1 + (palier − 1) × 5 + partie.
- `ReactorTile.updateFormed` : pose le palier du contrôleur et la partie de chaque bloc.
- `ReactorGlassBlock` / `reactor_glass` (nouveau) : compte comme coque, rendu cutout, faces verre/verre masquées. Recette provisoire : casing + 2 verres → 2.
- `gen_content.py` :
  - nouveaux `FORMED_TIERS`, `CASING_PARTS`, `TIER_COLORS` ;
  - modèles `reactor_casing_mkN_<partie>` (parent `block/cube`, textures face / corner / frame_h / frame_v selon la face) et `reactor_<port>_mkN` ;
  - placeholders par palier (MK1 graphite / vert, MK2 acier / cyan, MK3 clair / jaune).
- Supprimés : les anciens `*_formed` (textures et modèles), qui n'étaient que mes placeholders.
- Demande ChatGPT mise à jour : §1 de `docs/DEMANDE_CHATGPT_RACCORDEMENTS.md`, 37 textures au total.
- Docs : `DESIGN.md` §5.1, `TESTS_EN_JEU.md` §7 bis, `README.md`.
- Limite : la validation n'exige pas de casing sur les arêtes et les coins. Sans casing à ces endroits, le cadre manque mais la structure reste valide.
- Vérifié : `gradlew clean test build`, 85 tests, 0 échec. Contrôle des assets : 0 modèle ou texture manquant, 20 variantes de blockstate pour le casing. Jar sur `dist-jar` : 451988 octets, MD5 `f839aaefd2d23289fb0ec7752eee1cbc`. **Non testé en jeu.**

### À vérifier en jeu

- `docs/TESTS_EN_JEU.md` §7 bis : cadre sur les arêtes, 3 teintes MK, verre.
- Un monde déjà testé avec l'ancien jar : un casing posé en « formed=true » (meta 1) se lit maintenant comme MK1 face. Le contrôleur corrige tout au tick suivant.

## 3 décembre 2026 — Claude — Raccordements par tuyaux et câbles, coque formée, batteries

- Demande de Nathan : ne plus coller contrôleur, turbine, alternateur, etc. Relier par tuyaux et câbles comme Big Reactors. La coque change de texture quand le réacteur est complet. Ajouter des batteries : une créative, une de survie vide à la pose.
- Nouveaux blocs (détail et règles : `docs/DESIGN.md` §5.1) :
  - ports de coque `reactor_water_port`, `reactor_steam_port`, `reactor_access_port` (`ReactorPortBlock`/`ReactorPortTile`) ;
  - conduits `fluid_pipe`, `drive_shaft`, `hv_cable`, `lv_cable` (`ConduitBlock`/`ConduitTile`, blockstates multipart faits à la main) ;
  - `battery`, `creative_battery` (`BatteryBlock`/`BatteryTile`) ;
  - fluide `exhaust_steam` (sortie turbine).
- Coque formée : `FormedBlock` (propriété `formed`), basculée par `ReactorTile.updateFormed`. Remise à zéro quand le contrôleur est cassé ou à la fusion.
- Chaîne d'énergie centralisée dans `sim/power/EnergyRoute` (4 tests). Elle est utilisée par la turbine, `PowerTile`, la batterie et les câbles. Les maillons collés restent permis.
- Turbine : la vapeur détendue part par capability fluide (tuyau ou condenseur collé). `CondenserTile.accept` est maintenant simulable.
- Contrôleur : un tuyau ou un câble peut le toucher sans casser la structure.
- Recettes provisoires dans `ModRecipes.registerTransport()`. La batterie créative n'a pas de recette.
- `tools/gen_content.py` :
  - les fonds GUI ne sont régénérés qu'avec `--gui` (pour ne plus écraser le travail de ChatGPT) ;
  - suppression de la clé `gui.newreactors.progress` en double ;
  - ajout de `FORMED_BLOCKS` et `CONDUIT_BLOCKS`.
- Textures provisoires (couleur unie, liseré vert pour la version formée). Demande pour ChatGPT : `docs/DEMANDE_CHATGPT_RACCORDEMENTS.md` (21 textures + manuel FR/EN).
- Docs : `DESIGN.md` §5.1, `TESTS_EN_JEU.md` §7 bis, `README.md`.
- Cause du test condenseur raté (captures de Nathan) : le réacteur n'avait aucun assemblage (« Attente », k_eff 0, 0 RF). Sans vapeur, le condenseur ne fait rien.
- Vérifié : `gradlew clean test build`, 85 tests, 0 échec. Jar sur `dist-jar` : 431385 octets, MD5 `f55975b40297ad4a4c308a7e74693483`. Aucune référence de modèle ou de texture manquante (script de contrôle). **Rien testé en jeu** : rendu des conduits, rotations, liaison des ports, routage.

### À vérifier en jeu

- `docs/TESTS_EN_JEU.md` §7 bis.

## 3 décembre 2026 — Claude — Diagnostic condenseur et turbine

- Contexte : test 7 de Nathan. Le condenseur « ne marche pas » et rien ne permet de le vérifier : ni le condenseur ni la turbine n'affichaient quoi que ce soit.
- Ajout d'un clic droit à main nue (sans objet en main, sans s'accroupir) sur ces deux blocs, qui écrit l'état dans le chat :
  - Condenseur : blocs de tour, sources d'eau, capacité en mB de vapeur par tick, eau de refroidissement en tuyau, vapeur offerte et condensée par la turbine (dernière seconde), eau déminéralisée dans le réservoir.
  - Turbine : vapeur en stock et capacité, RF/t produits, vapeur envoyée au condenseur.
- Fichiers : `CondenserBlock`, `CondenserTile` (suivi `lastOffered` / `lastAccepted`), `TurbineBlock`, clés `msg.newreactors.condenser_cooling`, `condenser_steam`, `turbine_status` (FR/EN, ajoutées aussi à `tools/gen_content.py`).
- Cause du « ça marche pas » : non trouvée. À lire dans le chat avec le nouveau jar. Pistes déjà écartées à la lecture du code : la turbine appelle bien `CondenserTile.accept` sur ses six voisins, le mélangeur accepte l'eau déminéralisée en entrée (recette soufre + eau), le condenseur pousse l'eau vers les voisins hors turbine/condenseur.
- Attention à ce que le test de Nathan ne montre pas : seules les sources d'eau de niveau 0 comptent (l'eau qui coule est ignorée), et le condensat est de 1 mB d'eau pour 1000 mB de vapeur, soit environ 1 mB par seconde pour 100 RF/t. Le réacteur consomme 1 mB/t quelle que soit sa puissance : la boucle n'est fermée qu'à pleine puissance MK1 (2000 RF/t). C'est un défaut d'équilibrage à traiter après les tests.
- Piège outils : `python3 tools/gen_content.py` réécrit les textures GUI de `textures/gui/` et supprime des clés `.lang` ajoutées à la main par ChatGPT (`gui.newreactors.progress`). Ne pas le relancer sans vérifier `git status` ; ici les textures et `.lang` ont été restaurés et seules mes 3 lignes ajoutées.
- Vérifié : `gradlew clean test build`, 81 tests, 0 échec. Jar sur `dist-jar` : 379715 octets, MD5 `a538257bd1838fece81a70668547d42d`.

### À vérifier en jeu

- Clic droit à main nue sur la turbine : vapeur > 0 et RF/t > 0 quand le réacteur tourne.
- Clic droit sur le condenseur collé à la turbine : « offerte » > 0 et « condensée » > 0 avec une tour ou une source d'eau de niveau 0 qui le touche.
- L'eau déminéralisée du réservoir monte ; le réacteur ou le mélangeur collé la reçoit.

## 3 décembre 2026 — Claude — Revue des maquettes MK1 à MK3 et jar de `main`

- Aucune modification du code du mod. Revue de la branche `docs/maquettes-reacteurs` (ChatGPT), fusionnée par la PR #12 (`70c9aa6`).
- Vérifié : `gradlew clean test build`, 81 tests, 0 échec. `manual_reactors.png` fait 156×276 (3 schémas de 156×92, valeurs attendues par `GuiManual`). FR et EN ont 13 chapitres identiques, tous les `link` ciblent un chapitre existant, `reactorModel` vaut 1, 2 ou 3.
- Contenu comparé au code : décompte de coque 125 − 27 = 98 positions ; séparateur MK2 et pressuriseur MK3 au-dessus du contrôleur (`isAuxiliary(c.up())`) ; récupérateur MK3 dessous (`c.down()`) ; limites 9 / 15 / 30 par axe (`ReactorTier`) ; turbine contre le contrôleur autorisée par `validateStructure`.
- Jar de test reconstruit depuis `70c9aa6` et poussé sur `dist-jar` (`253b468`, `dist/newreactors-0.1.0.jar`) : 377541 octets, MD5 `31fdfb4770a4d8cdb5cfaab1cdd6b9fc`, SHA-256 `d3d179c5b6d8cc17e30d7bd3ed46e89d076b698d305b5d643c2557ff528ecec0`.
- `dist/newreactors-0.1.0.jar` présent dans `main` (via la PR #9) est périmé (369205 octets, avant le livre). Ne pas s'en servir. Retrait de `main` proposé à Nathan, non fait.

### À vérifier en jeu

- Livre : les schémas MK1/MK2/MK3 s'affichent, texte lisible sans débordement, en FR et EN, à plusieurs tailles d'interface.
- Reproduire le montage du MK1 d'après le plan (5×5×5, contrôleur au milieu d'une face verticale, turbine à l'extérieur) : structure valide.
- MK2 : séparateur au-dessus du contrôleur ; MK3 : pressuriseur au-dessus, récupérateur en dessous.
- Raccordement vapeur par tuyau (hors turbine) collé au contrôleur : toujours non couvert.

## 3 décembre 2026 — Claude — Résolution de conflit de la note

- Fusion de `main` (`59fb1bd`) dans `docs/refonte-manuel-ingenieur` (habillage du livre, Codex). Seul `docs/NOTE_MODIFICATIONS_IA.md` était en conflit : les deux entrées de Codex (« Habillage du livre » et « Refonte des interfaces du mod ») sont conservées, sans marqueurs de conflit.
- Aucun changement de code par moi. Le code du livre (`GuiManual.java`) vient de la branche de Codex.
- Vérifié : `gradlew clean test build` sur le résultat de la fusion.

## 3 décembre 2026 — Claude — Vérification du jar et des GUI de ChatGPT

- Aucune modification du code. Vérification de `main` à `b0e0f66` (GUI machines et réacteur, ChatGPT) et du jar de la branche `dist-jar` (`65ddb17`, 369205 octets).
- `gradlew clean test build` sur `b0e0f66` : 81 tests, 0 échec.
- Les 111 classes du jar de `dist-jar` sont identiques octet pour octet (MD5 de `GuiMachine`, `GuiReactor`, `ReactorTile`) à un build propre de `b0e0f66`. Le jar correspond donc au code de `main`.
- Les ressources (JSON, `.lang`, `mcmod.info`) diffèrent entre les deux builds. Cause non vérifiée (fins de ligne Windows probable). Sans effet sur les classes.
- La PR #9 (`dist-jar` vers `main`) ne doit pas être fusionnée : elle mettrait un binaire dans `main`. Le jar reste sur `dist-jar`.

### À vérifier en jeu

- Un seul `newreactors*.jar` de 369205 octets dans `.minecraft/mods`.
- Test 4 : GUI des 9 machines avec la nouvelle charte (slots alignés, textes dans l'écran, LED, boutons).
- GUI du réacteur : jauges, écran de valeurs, boutons.

## 3 décembre 2026 — Claude — Distribution du jar et tests en jeu

- Aucune modification du code du mod. `docs/TESTS_EN_JEU.md` : tests 0 à 3 validés par Nathan (chargement, minerais, recettes). Test 4 (machines) en cours.
- Distribution : Nathan teste avec un jar dans `.minecraft/mods` (Forge 1.10.2-12.18.3.2511 installé dans le launcher) au lieu de `runClient`. Jar à jour sur la branche `dist-jar`, chemin `dist/newreactors-0.1.0.jar`. Build de main `71c11d8`, 367100 octets, MD5 `9b00b3ea528311adddb719ccebaee65b`. Régénérer et repousser à chaque correction.
- Cause du crash `NullPointerException` dans `ModFluidBlocks.register` : `.minecraft/mods` contenait un ancien jar (191509 octets, build de `13fa201`). Le dépôt local de Nathan était resté sur `13fa201` car OneDrive verrouillait des dossiers et le `git reset --hard` échouait. Le code de main n'est pas en cause.
- Vérifié : le jar envoyé par Nathan en retour a le même MD5 que celui construit ici. Build `gradlew test build` : 81 tests, 0 échec.

### À vérifier en jeu

- Un seul `newreactors*.jar` de 367100 octets dans `mods`, le jeu démarre sans `ERROR` lié à `newreactors`.
- Reprendre le test 4 (machines).
- Pour tout nouveau test : travailler hors OneDrive (`C:\dev`) ou OneDrive en pause, sinon `git` échoue sur des dossiers verrouillés.

## 3 décembre 2026 — Claude — Validation de structure et fusion

- `ReactorTile.validateStructure` : une turbine (`TurbineTile`) peut maintenant toucher le contrôleur (sortie vapeur directe). Avant, tout voisin non air et non coque invalidait le réacteur.
- `ReactorTile.isShell` : le core catcher (MK3) compte comme coque. Avant, le poser sous le contrôleur ou dans le sol invalidait la structure.
- Fusion de la branche `docs/refonte-manuel-ingenieur` (Codex) et du fix `RecipeSorter` pour `FuelAssemblyRecipe` (`b9a8f3c`).
- Vérifié : `gradlew test build`, 81 tests, 0 échec. Aucun test unitaire ne couvre `validateStructure` (dépend du monde).

### À vérifier en jeu

- MK1 : turbine collée au contrôleur, structure reste « VALIDE », vapeur poussée vers la turbine.
- MK3 : core catcher sous le contrôleur et dans le sol, structure valide ; fusion à 100 % : corium retenu, pas d'explosion.
- Un bloc quelconque (hors turbine, coque, séparateur, pressuriseur) collé au contrôleur reste refusé.
- Raccordement vapeur par tuyau (hors turbine) collé au contrôleur : pas couvert par ce fix, à tester.

## 3 décembre 2026 — Codex — Manuel de l’ingénieur

- Réécriture des [livres français](../src/main/resources/assets/newreactors/manual/fr_FR.json) et [anglais](../src/main/resources/assets/newreactors/manual/en_US.json). Le parcours MK1 part du minage et mène au réseau FE. Les chapitres détaillent ensuite les paliers, le refroidissement, la radioprotection et le stockage des déchets.
- Les schémas de chimie affichent le volume réellement produit en MK1. Le chapitre réacteur indique les critères d’insertion du combustible et la position des accessoires MK2 et MK3.
- [GuiManual.java](../src/main/java/com/newreactors/client/manual/GuiManual.java) traite l’entrée `link` avant l’entrée `text`. Le champ `text` d’un renvoi reste le libellé du lien cliquable.
- Vérifié hors jeu. Les deux fichiers JSON se lisent, suivent la même structure et leurs renvois ciblent des chapitres existants.

### À vérifier en jeu

- Sur Forge 1.10.2, ouvrir le manuel en FR et EN. Vérifier la lisibilité à chaque taille d’interface, les renvois, le retour arrière et l’index des recettes. Voir la [checklist de validation](TESTS_EN_JEU.md).
- Reproduire le montage du MK1. Dans [ReactorTile.java](../src/main/java/com/newreactors/block/ReactorTile.java), `validateStructure` examine les six voisins du contrôleur et peut rejeter un bloc de raccordement ou un récupérateur de corium. Le livre signale ce point. Tester le raccordement vapeur et la pose du récupérateur MK3 avant de valider la procédure.

## 3 décembre 2026 — Codex — Refonte des interfaces du mod

- Fond gris Minecraft `#C6C6C6`, cases biseautées et jauges continues avec pictogrammes et graduations latérales. La palette s’applique à toutes les machines.
- PUREX passe à 212×240 avec un schéma entrée → trois sorties, une barre de progression, deux jauges et deux encarts de cycle. Le contrôleur reste à 256×240. La sortie, la température et la pression sont en tête. Le SCRAM a un bouton rouge et les bascules sont à droite des libellés. Les MK1/MK2 gardent le bore indisponible et le pressuriseur masqué.
- Les sources de rendu sont [gui_layouts.py](../tools/gui_layouts.py), les classes [GUI](../src/main/java/com/newreactors/gui) et les traductions FR/EN. Les fonds, les sprites, `GuiLayouts.java` et les [maquettes](gui/mockups) ont été régénérés. Voir la [charte GUI](GUI_STYLE.md) pour les commandes de génération.
- Vérifié hors jeu sur la copie locale, branche `reacteurs-gabarits-corium`. Compilation et assemblage Forge 1.10.2 réussis. Les 81 tests passent avec JUnit 4.12 fourni par Gradle et un réglage temporaire hors du projet. Les trois PNG principaux du JAR correspondent aux ressources générées. Cette note reprend l’historique de la branche `docs/refonte-manuel-ingenieur` pour faciliter la reprise des deux travaux.

### À vérifier en jeu

- Ouvrir PUREX et les contrôleurs MK1 à MK3 en français et en anglais, aux petites échelles d’interface. Vérifier la lisibilité et l’alignement des slots, de la barre rapide et des infobulles avec les objets présents.
- Vérifier les jauges vide et pleine, les commandes d’entrée et sortie, le survol du SCRAM et l’affichage du bore et du pressuriseur selon le palier.

Distribution GitHub : build Forge 1.10.2 de la refonte sur main, 81 tests réussis. Fichier dist/newreactors-0.1.0.jar sur dist-jar, 369205 octets, SHA-256 47D2F84CBB65D8DA28FC88BAEE63C1A4D9D2DC100AEAC18F79A7517AB3B3614C.

## 3 décembre 2026 — Codex — Habillage du livre

- Palette inspirée du site NewReactors. Cadre en acier vert, papier crème, boutons en relief et cases d’inventaire assorties.
- Ajout du [fond du livre](../src/main/resources/assets/newreactors/textures/gui/engineer_manual.png) et refonte de [l’icône dans l’inventaire](../src/main/resources/assets/newreactors/textures/items/engineer_manual.png).
- Contrôler dans Minecraft la lisibilité des recettes, les survols et la navigation en français et en anglais, à plusieurs tailles d’interface.

## 3 décembre 2026 — Codex — Plans des réacteurs dans le livre

- Ajout des fiches de montage MK1, MK2 et MK3 en français et en anglais, avec des maquettes isométriques, les dimensions intérieures et extérieures, le décompte des blocs et les crafts lus dans le jeu.
- Les maquettes montrent une coque de 5 × 5 × 5 avec le contrôleur sur une face latérale. La turbine se pose contre la face extérieure du contrôleur. Le code actuel accepte ce montage et le récupérateur de corium MK3 dans la coque au titre de la validation des blocs. Les tuyaux adjacents restent à vérifier.
- Build Forge 1.10.2 réussi hors ligne et 81 tests passés. Le JAR contient les deux livres et la planche des maquettes.
- En jeu, ouvrir les trois fiches, cliquer sur les recettes et monter l’exemple avec les accessoires de chaque palier pour vérifier la procédure.
