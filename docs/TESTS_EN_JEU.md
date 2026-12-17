# Tests en jeu — New Reactors

Ordre conseillé : une étape à la fois. Une étape KO → on corrige avant de passer à la suivante.
Pour chaque bug : étape, ce qui était attendu, ce qui s'est passé, capture, extrait de `logs/latest.log`.

## 0. Préparation

- Instance **Forge 1.10.2-12.18.3.2511**, Java 8. Jar : `build/libs/` → dossier `mods/`
  (ou `./gradlew runClient` depuis le repo).
- Recommandé : JEI 1.10.2 (recettes), un mod de tuyaux/réservoirs fluides et de câbles FE pour les étapes 6–7.
- Monde **créatif**, triche activée, sauvegarde de secours avant l'étape 9.

## 1. Chargement

- [ ] Le jeu démarre sans crash ; aucune ligne `ERROR` liée à `newreactors` dans `latest.log`
- [ ] Onglets créatifs du mod présents, aucun nom brut (`tile.newreactors.xxx.name`) en FR et en EN
- [ ] Textures placeholders affichées partout (pas de damier violet/noir), blocs **et** items en main
- [x] Textures lot 2 : arbre de transmission droit / coude / T (stries dans l'axe, collier au centre), tête de barre de contrôle lisible, vapeur détendue immobile ≠ en mouvement ; 3 aubes, 2 pastilles et 4 minerais distinguables d'un coup d'œil
- [ ] Lot 3 : 9 machines × 3 paliers reconnaissables de face, teintes MK1 / MK2 / MK3 = coque du réacteur ; tuyau et câble HT pile dans les brides des côtés ; arbre dans le moyeu des turbines et alternateurs ; ports non formés assortis à la coque ; tube de zircaloy ≠ arbre de turbine
- [ ] Lot 4 (A à E) : verre blindé transparent sans halo, contrôleurs assortis au palier, tuyau / HT pile dans les brides, BT et arbre centrés ; minerais sur la pierre vanilla (suit le pack de ressources), éclats lisibles ; assemblages ≠ fûts ; bobines, pales, Geiger ≠ dosimètre ; armure NRBC portée sans trou ni pixel décalé ; façade allumée des 27 machines en marche (four, piscine, PUREX…)
- [x] Lot 2 b : les 17 lingots ont la forme du lingot de fer, les 9 poudres celle de la redstone, chacun dans sa couleur (inventaire, main, au sol) ; toujours bons après F3+T et avec mipmap 0 et 4 ; graphite / UO2 / carbure de bore distinguables
- [ ] Manuel de l'ingénieur donné à la 1re connexion ; pages, liens, recettes cliquables, retour arrière

## 2. Monde et minerais

- [ ] Nouveau monde : les 13 minerais apparaissent (mode spectateur / F3)
- [ ] Drops : uranium → uraninite brute, fluorite/soufre/baryte 2–4, bore 1–3 ; Fortune augmente ; Toucher de soie → bloc
- [ ] Fours : bloc de minerai et minerai brut → bon lingot

## 3. Recettes

- [ ] Alliages : acier, acier allié, acier HP, Zircaloy, Inconel, électrum
- [ ] Une machine de chaque type en MK1 ; MK2/MK3 de 2 types au moins
- [ ] Réacteurs MK1–3, turbines, alternateurs, sous-station, condenseur, tour, séparateur, pressuriseur
- [ ] Recettes du manuel = recettes réelles

## 4. Machines (une par une, MK1)

Pour chaque machine (concasseur → lixiviation → conversion → centrifugeuse → frittage → piscine → PUREX → distillateur → mélangeur) :

- [ ] En marche : face avant allumée (variante `_front_on`), éteinte ~1 s après l'arrêt ; four de frittage allumé = éclaire (niveau 13) ; aucun clignotement quand l'énergie est juste
- [ ] Sons : concasseur qui broie en marche ; turbine qui ronronne en continu quand elle produit ; alarme du réacteur toutes les 3 s à 50 % de chaleur, chaque seconde à 80 % ; Geiger en main : quelques clics loin de tout, crépitement continu près d'assemblages usés chauds ; sous-titres FR / EN
- [ ] Pose : la face avant regarde le joueur ; machines déjà posées avant le lot 3 = face avant au sud ; faces E/S inchangées
- [ ] Machine en marche (face allumée) : l'interface reste ouverte, l'inventaire et la progression sont conservés au passage marche / arrêt (distillateur en particulier)
- [ ] GUI : slots alignés sur le fond, flèche, jauges, LED, titre lisible, textes dans l'écran
- [ ] Shift-clic inventaire ↔ machine ; centrifugeuse : aucun slot cliquable
- [ ] Sans énergie : LED orange « Attente » ; avec énergie + entrée : verte « Actif », flèche qui avance, temps restant
- [ ] Sortie pleine : LED rouge « Bloqué »
- [ ] Jauges fluide : bonne couleur, tooltip quantité/capacité
- [ ] Boutons faces E/S : cycle, tooltip, conservés après sortie/retour dans le monde
- [ ] Données matière (pureté, U-235) conservées d'une machine à l'autre jusqu'à l'assemblage

## 5. Réacteur MK1

- [ ] Gabarit invalide : GUI « Structure : INVALIDE », LED rouge
- [ ] Gabarit valide : insertion d'un assemblage conforme ; hors spec refusé
- [ ] Eau déminéralisée → vapeur ; jauges chaleur, barres, eau, vapeur ; écran 2×5 lisible (police MC)
- [ ] ±10 % barres : la sortie et k_eff varient ; SCRAM → arrêt ; Réarmer
- [ ] Bascules Réacteur / Pompe I / Pompe II : effet + conservées après reload
- [ ] Faces eau / vapeur ; bore et pressuriseur grisés (MK1)

## 6. Chaîne électrique

- [ ] Réacteur → turbine MK1 → alternateur → sous-station → câble → machine alimentée
- [ ] Un maillon manquant = pas d'énergie (turbine → câble direct refusé)
- [ ] Rendements alternateurs (cuivre / électrum / supra) cohérents

## 7. Condenseur et tour

- [ ] Turbine MK2 sans condenseur : ~50 % de RF ; avec condenseur refroidi : 100 %
- [ ] Refroidissement par sources d'eau collées, par tour (blocs connectés), par **eau en tuyau** et par réservoir collé (aspiré)
- [ ] L'eau déminéralisée produite repart vers le réacteur (boucle MK1)

## 6 bis. Thermique et GUI réacteur

- [ ] Réacteur qui produit, sans eau déminéralisée : la température monte (5×5×5 MK1 : fusion en ~50 s) ; avec eau : reste à 20 °C
- [ ] Boutons de barres du GUI réacteur : « -10 % » et « +10 % » (plus de « Format error »)

## 7 bis. Raccordements (tuyaux, câbles, coque formée)

- [ ] Coque 5×5×5 fermée + contrôleur avec **de l'air devant lui** (rien de collé) : toute la coque passe en texture « formée » ; casser un bloc → retour normal
- [ ] Cadre sur les 12 arêtes et les 8 coins, panneaux unis sur les faces ; idem sur une coque plus grande (ex. 7×5×9)
- [ ] Contrôleurs MK1 / MK2 / MK3 : trois teintes différentes (graphite-vert / acier-cyan / clair-jaune), ports compris
- [ ] Verre de réacteur sur une face : structure valide, on voit l'intérieur, pas de faces internes entre deux verres
- [ ] Retirer un casing d'arête ou de coin (ou y mettre du verre / un port) : structure invalide, coque normale
- [ ] Barres visibles à travers le verre : aucune sans assemblage ; jaunes avec assemblages ; lumineuses quand le réacteur produit
- [ ] Barres de contrôle grises qui descendent du haut au SCRAM ; remontent au réarmement
- [ ] Barres toujours visibles quand le contrôleur sort de l'écran (gros réacteur), et après déco/reco
- [ ] Port d'eau / vapeur / accès à la place d'un bloc de coque : structure valide, clic droit main nue = « relié »
- [ ] Tuyaux : connexions visuelles correctes dans les 6 directions, hitbox suit les bras
- [ ] Port de vapeur → tuyau → turbine (turbine non collée au contrôleur) : RF produits
- [ ] Turbine → tuyau → condenseur → tuyau → port d'eau : la boucle se ferme
- [ ] Distillateur collé à une source d'eau + RF → tuyau → port d'eau : l'eau déminéralisée du réacteur monte sans seau
- [ ] **Port électrique** : port de vapeur → tuyau → turbine (seule, sans alternateur) ; port électrique → ligne HT → sous-station → câble BT → batterie : la batterie se charge ; clic droit main nue sur le port = RF/t
- [ ] Port électrique sans turbine alimentée : 0 RF/t ; câble BT ou machine collés directement au port : rien
- [ ] Turbine → arbre → alternateur → ligne HT → sous-station → câble BT → machine : machine alimentée
- [ ] Raccourcis refusés : câble BT sur alternateur, ligne HT sur machine, arbre sur sous-station
- [ ] Batterie : vide à la pose, se charge sur le câble BT, alimente une machine ; clic droit = interface (charge, entrée/sortie RF/t, temps avant plein/vide)
- [ ] Batterie créative (inventaire créatif) → câble BT → machine : machine alimentée sans réacteur

## 8. MK2 / MK3

- [ ] MK2 : séparateur de vapeur au-dessus du contrôleur obligatoire
- [ ] MK3 : pressuriseur obligatoire ; bascule pressuriseur ; injection de bore (jauge, effet sur la puissance)
- [ ] Gros gabarits (15 / 30) : pas de lag notable à la validation

## 9. Accidents (monde de test)

- [ ] Montée en chaleur : message chat jaune à 50 % puis rouge à 80 % (joueur à < 32 blocs), son, **une seule fois** par franchissement ; sortie divisée par 2 à 80 %
- [ ] 100 % MK1/MK2 : explosion, corium ×4, zone contaminée
- [ ] Onglet créatif New Reactors rangé : outils, radioprotection, minerais, poudres, lingots, blocs, combustible, seaux, machines (MK1→3), réacteur, énergie, logistique, Nébrium, retombées
- [ ] Raccords autres mods (`block/Caps`) : itemduct / conduit EnderIO / tuyau logistique Mekanism sur câble d'objets, extracteur, port déchets ; fluiduct / conduit fluide / tuyau Mekanism sur port eau / vapeur / Nébrium, condenseur, réservoir, machine ; fluxduct / conduit énergie / câble universel sur batterie, sous-station, câble BT, machine ; câble BT relié à une machine RF-only (log : pas d'erreur)
- [ ] Compat Beyond (`docs/COMPAT_BEYOND.md`) : log `Compat : minerais fournis par d'autres mods` ; pas de cuivre / étain / plomb New Reactors dans un nouveau monde ; vapeur Thermal / Mekanism → turbine ; câble Thermal Dynamics / EnderIO / Mekanism sur un port électrique ; port de vapeur → turbine Extreme Reactors / Mekanism ; The One Probe sur contrôleur, port, turbine, réservoir ; JEI : recettes SAG Mill New Reactors (sinon erreur EnderIO dans le log)
- [ ] Après le cratère : fond trinitite / magma / obsidienne, feux au bord, terre contaminée autour (Geiger : source « retombées »), terre redevenue normale après ~30 min ; zone contaminée ≈ 1,5 × rayon
- [ ] Cratère : MK1 3×3×3 ≈ 10–11 blocs de rayon, MK2 min ≈ 30, MK3 min ≈ 50 ; coque détruite ; onde visible ; TPS correct pendant le creusement (MK3 75 = cas le plus lourd)
- [ ] Sans eau : fusion en ~30 s à pleine puissance, ~2 min pour un petit réacteur
- [ ] 100 % MK3 avec core catcher : corium retenu, pas d'explosion
- [ ] Réarmer à chaud (> 50 %) : accepté, barres remontent
- [ ] MK3 après fusion contenue : Réarmer, recharger un assemblage sans vider le core catcher → fusion immédiate → cratère (rayon 50–75)

## 10. Radioprotection

- [ ] Dosimètre / Geiger : dose près du réacteur, des assemblages usés, du corium ; le Geiger donne aussi la source principale
- [ ] Le réacteur en marche n'irradie pas : seuls l'inventaire du joueur (assemblages usés surtout) et les zones de fusion comptent
- [ ] Au début des nausées : message de chat avec dose, débit, source principale, pièces NRBC et état HEPA
- [ ] Pendant les nausées : barre d'action (dose, débit, source, minutes restantes) ; loin de tout, sans inventaire : nausées finies en ≤ 19 min
- [ ] Mort : dose remise à 0 ; dosimètre : dose + minutes avant la fin des nausées
- [ ] Blindage plomb / béton baryté : la dose baisse
- [ ] Pièces NRBC seules : 1 pièce ×0,85 … 3 pièces ×0,55 (dosimètre)
- [ ] Nausées : disparaissent en moins d'1 min pour 300 mSv, ≈ 19 min pour 2 000 mSv
- [ ] Tenue hazmat complète sans cartouche : dose ×0,1 ; avec cartouche HEPA dans l'inventaire : ×0,02
- [ ] Tenue complète (même sans HEPA) + 8 stacks d'assemblages usés chauds dans l'inventaire : pas de nausée
- [ ] Cartouche HEPA / iode : barre d'usure visible, s'use seulement en zone radioactive, disparaît à 30 min de service
- [ ] Cartouche iode seule = effet du comprimé (×0,5) ; comprimé d'iodure de potassium 20 min ; effets cumulés

## 10 bis. GUI d'information

- [ ] Turbine, condenseur, alternateur, sous-station : clic droit main vide = GUI, valeurs qui bougent en marche
- [ ] Turbine MK2 sans condenseur : LED orange « Sans condenseur : rendement 50 % »
- [ ] Condenseur sans tour ni eau : LED rouge « Saturé »
- [ ] Port eau / vapeur / accès / élec : clic droit = GUI du réacteur

## 11. Serveur dédié

- [ ] Le serveur démarre (aucune classe client chargée côté serveur)
- [ ] GUI synchronisés (valeurs, boutons) avec 2 joueurs

## Correctifs du 4 décembre (retours de Nathan)

- [ ] Pressuriseur, séparateur de vapeur : clic main vide = GUI d'information (pression / vapeur, valeurs du réacteur voisin) ; seul = message « Aucun contrôleur… »
- [ ] Pressuriseur MK3 alimenté (câble BT, batterie ou sous-station) : jauge « Résistances » qui monte, régulation OK ; sans courant : état « Sans courant : régulation perdue », pression ~70 bar, refroidissement réduit
- [ ] Core catcher : clic main vide = GUI 4 slots + télémétrie ; impossible d'y poser un objet (main, shift-clic, trémie)
- [ ] Acide borique au seau sur le contrôleur MK3, n'importe quelle face : accepté ; sur MK1/MK2 : message « réacteur MK3 uniquement »
- [ ] Seau refusé (mauvais fluide, réservoir plein) : message explicite au lieu de rien
- [ ] Fusion MK3 avec core catcher : pas d'explosion, pupitre « CORIUM RETENU », 4 corium dans le core catcher ; retrait refusé au-dessus de 30 % de chaleur (main et trémie dessous), accepté en dessous ; core catcher vidé → le réacteur redémarre après réarmement ; casser le core catcher lâche le corium

## Logistique combustible, câble d'objets, cuve visible (5 décembre)

- [ ] Port combustible : trémie / câble → n'accepte que UO2 et MOX neufs (autre objet refusé) ; rien n'en ressort
- [ ] Port combustible usé : assemblage épuisé → éjecté seul vers le coffre / câble collé (pas vers la coque) ; corium éjecté aussi ; combustible neuf jamais éjecté
- [ ] Clic main vide sur un port combustible : GUI 8 emplacements + compteurs neufs / usés / corium ; shift-clic d'un assemblage neuf depuis l'inventaire ; port non relié = message « non relié »
- [ ] Câble d'objets : connexions visuelles vers coffres, trémies, ports, extracteurs ; trémie → câble → coffre éloigné ; plusieurs coffres = répartition
- [ ] Extracteur : posé contre un coffre (face jaune vers lui), tire et pousse par l'arrière ; clé = rotation ; redstone = pause ; GUI filtre (clic objet = copie, main vide = vide, shift-clic), bouton liste blanche / noire
- [ ] Chaîne complète : coffre neufs → extracteur → câble → port combustible ; port usé → câble → piscine ; réacteur qui tourne sans intervention
- [ ] Cuve : eau qui monte avec le réservoir, surface qui ondule, bulles au-dessus de 20 % de chaleur, vapeur sous le plafond ; lisible à travers le verre, pas de clignotement avec les barres
- [ ] Livre : page « Combustible automatique », « Acide borique », « Pressuriseur et récupérateur », chapitre « Transport d'objets » avec recettes
- [ ] GUI cuivre massif : pupitre, 9 machines, turbine, condenseur, alternateur / sous-station, batterie, pressuriseur, séparateur, core catcher — textes lisibles, objets pile dans les slots, boutons 3 états, SCRAM rouge

## Nébrium (5 décembre)

- [ ] Minerai de Nébrium **dans l'End seulement** (pierre de l'End, y 10–75, îles extérieures comprises), aucun en surface ; casse à la pioche en diamant (pas au fer) ; lâche du Nébrium brut ; texture pierre de l'End veinée de rouge (suit le pack de ressources)
- [ ] Brut au four → lingot ; brut au concasseur → 2 poussières
- [ ] Fonderie à induction MK1/MK2/MK3 : craft (bloc de graphite au centre), GUI (slot d'entrée, jauge fondu), 1 poussière → 250 mB de Nébrium fondu poussé dans un tuyau
- [ ] Centrifugeuse MK1/MK2 : Nébrium fondu accepté mais ne démarre pas ; MK3 : 1000 mB → 100 enrichi + 900 appauvri
- [ ] Mélangeur : eau déminéralisée + Nébrium appauvri → acide borique
- [ ] Port Nébrium dans la coque d'un MK3 : enrichi accepté par tuyau (refusé sur MK1/MK2) ; clic main vide = GUI (jauges enrichi / appauvri / chaleur, boost, LED)
- [ ] Boost : sortie RF ×2 à 2000 mB, ×3 à 4000 mB ; 1 mB/s consommé ; appauvri poussé au tuyau collé ; appauvri plein = boost coupé ; chaleur et besoin en eau qui montent
- [ ] Outils : minent l'obsidienne vite, épée qui enflamme, réparation à l'enclume au lingot
- [ ] Armure : chaque pièce donne son effet, set complet = célérité II + résistance au feu + résistance I ; infobulle avec le compte de pièces ; pas de clignotement de la vision nocturne
- [ ] Livre : chapitre « Nébrium » avec recettes

## Contrôleur : cadran Boost, fluides animés (5 décembre)

- [ ] GUI du contrôleur : 4 encarts (Sortie, Temp., Press., Boost) alignés sur SCRAM / Réarmer / −10 % / +10 % ; valeurs lisibles, pas de débordement à 250 k RF
- [ ] Boost : « - » en MK1/MK2 ; MK3 « x1.00 » sans Nébrium, rouge et > 1 quand le boost tourne
- [ ] Infobulle du Boost : stocks enrichi / appauvri ; consigne selon l'état (pas de port, port vide, appauvri plein, chargé à l'arrêt, actif)
- [ ] 6e jauge (Nébrium enrichi, rouge) : N/A en MK1/MK2, monte avec le port en MK3 ; infobulle = celle du Boost ; « Bore 480 mB » dans le rack sans déborder ; valeurs de l'écran (col. 2) lisibles
- [ ] Translucides : eau déminéralisée, acides sulfurique / borique / HF, TBP, vapeurs ; opaques : UF6, Nébrium. Pas de faces noires sous l'eau
- [ ] Fluides posés (seau) : les 14 ondulent au repos et défilent en écoulement ; Nébrium plus lent, vapeurs plus rapides ; pas de raccord visible entre blocs

## Tuyau Nébrium et réservoirs (5 décembre)

- [ ] Tuyau acier : refuse le Nébrium (fondu / enrichi / appauvri restent dans la machine) ; infobulle « Acier : refuse le Nébrium »
- [ ] Tuyau Nébrium : craft (4 tuyaux, 2 lingots Nébrium, 4 titane, verre de réacteur → 4), porte tous les fluides ; ne se raccorde pas au tuyau acier (réseaux séparés)
- [ ] Réservoir acier 16 000 mB : on voit le fluide monter (texture animée, couleur du fluide), accepte tous les fluides, Nébrium compris (seau)
- [ ] Réservoir Nébrium 64 000 mB (×4 acier) : accepte le Nébrium
- [ ] Seaux du mod (UF6, acides, Nébrium…) dans un réservoir : se vide ; seau vide sur réservoir plein : récupère 1000 mB (enrichissement UF6 conservé) ; message si fluide différent ou plein
- [ ] Extracteur : flèche du corps nette, pointe vers le câble sur les 4 faces latérales
- [ ] Seau plein / vide au clic droit ; main vide = contenu dans le chat ; comparateur 0–15
- [ ] Sortie par le fond (gaz : par le dessus) ; colonne de réservoirs qui se remplit du bas ; signal redstone = sortie fermée
- [ ] Cassé à la pioche : l'objet garde le fluide (infobulle), reposé il le rend
- [ ] Gaz (vapeur) : rendu plaqué en haut du réservoir

## Extracteur réduit (5 décembre)

- [ ] Extracteur posé contre un coffre : petite hotte jaune plaquée au coffre, corps 8×8, manchon de la taille du câble ; plus de gros bloc
- [ ] Le câble d'objets ne se raccorde qu'au manchon arrière (pas sur les côtés) ; la clé tourne l'extracteur et le raccord suit
- [ ] Hitbox réduite (12×12 en travers), on voit le bloc derrière ; orientations haut / bas / 4 côtés correctes

## Seaux vanilla, armure discrète (5 décembre)

- [ ] Seaux des 14 fluides : forme identique au seau d'eau vanilla, eau aux couleurs du fluide ; avec un pack de ressources, ils suivent son seau
- [ ] Armure Nébrium portée : effets actifs (vision nocturne, force, vitesse, saut, set complet), aucune particule, aucune icône en haut à droite, inventaire centré sans liste d'effets
- [ ] Potion normale bue en portant l'armure : elle, elle reste affichée
- [ ] Réservoir avec tuyau Nébrium sur le **côté** → port Nébrium : l'enrichi passe (avant : sortie par le fond seulement)
- [ ] Deux réservoirs reliés par tuyau latéral : pas d'aller-retour du fluide
- [ ] Port Nébrium : seau d'enrichi = remplit ; seau vide = récupère 1000 mB d'appauvri
- [ ] Seaux de gaz (UF6, HF, vapeurs) : surface colorée, pas de coulures, volutes au-dessus
- [ ] Infobulles des jauges (pressuriseur, turbine, condenseur, séparateur, port Nébrium, batterie) en français : milliers séparés par une espace normale, plus de carré « NBSP »

## Compatibilité vanilla : seaux, fluides, distributeurs (5 décembre)

- [ ] Seau vide vanilla sur une source posée d'un fluide du mod (UF6, acides, Nébrium…) : ramassée, seau du mod obtenu (avant : rien)
- [ ] Seau du mod posé au sol : la source apparaît, seau vide rendu
- [ ] Distributeur + seau du mod : pose le fluide devant ; distributeur + seau vide devant une source du mod : la ramasse
- [ ] Seau de lave dans un réservoir ; seau vide sur un réservoir de lave : seau de lave récupéré (avant : rien)
- [ ] Seau d'eau / seau vide sur machines, contrôleur, réservoirs : inchangé
- [ ] Trémie vanilla au-dessus / en dessous d'une machine : entrée et sortie d'objets
- [ ] Comparateur contre un réservoir : signal proportionnel au remplissage
- [ ] Port d'entrée Nébrium : reçoit l'enrichi (tuyau, réservoir collé, seau) ; rien n'en sort
- [ ] Port de sortie Nébrium (craft : port d'entrée + trémie) : l'appauvri sort vers réservoir / mélangeur / tuyau collés ; seau vide = appauvri ; boost qui ne s'arrête plus
- [ ] Consommation : 5 mB/s d'enrichi au boost (infobulle « Conso. 5 mB/s ») ; 4000 mB tiennent ≈ 13 min
- [ ] Mélangeur collé au port (2e entrée) + eau déminéralisée → acide borique en continu

## Coque de réacteur assemblée (6 décembre)

- [ ] MK1 / MK2 / MK3 formés : faces unies (plaques / panneaux / béton), arêtes à bandes de danger continues, symbole radioactif sur les 8 coins, ports raccord

## Chaudière de démarrage et nouvelle formule réacteur (17 décembre)

- [ ] Craft chaudière `CCC/CBC/IFI` (cuivre, seau, fer, four) dans un monde sans autre mod
- [ ] Chaudière contre une source d'eau : jauge eau qui monte seule ; seau d'eau / tuyau aussi
- [ ] Charbon dans le slot (ou clic droit charbon en main) : façade allumée, lumière, fumée, GUI « Chauffe 100 mB/t », flamme qui descend en 20 s
- [ ] Seau de lave en clic droit : va dans le foyer (pas refusé comme fluide), seau vide rendu dans le slot à la fin
- [ ] Turbine MK1 collée + alternateur cuivre + sous-station + câble BT : concasseur MK1 qui tourne seul (≈ 176 RF/t)
- [ ] Sans eau ou vapeur pleine : « Manque d'eau » / « Vapeur pleine », le combustible n'est pas consommé
- [ ] Casser la chaudière : le combustible tombe
- [ ] Réacteur MK1 3×3×3, combustible MK1 neuf : ≈ 650 RF/t affichés (avant ≈ 160) ; pas de baisse avant 70 % de burnup, puis jusqu'à la moitié
- [ ] MK3 : sortie max 250 k RF/t, turbine MK3 150 k mB/t, eau MK3 125 mB/t à pleine puissance
- [ ] Manuel : livre ouvert 2 pages, lisible à l'échelle GUI « Auto » et « Grande » (livre 400×226)
- [ ] Manuel : flèches, molette et ← → tournent une double page ; lien d'item / de chapitre ouvre la bonne double page ; Retour arrière revient

## Points d'audit I1–I5 (17 décembre)

- [ ] PUREX : GUI au même format que les autres machines (176×222), slots entrée / 3 sorties, flèche qui se remplit
- [ ] Slot d'entrée vide : objet accepté en transparence (concasseur : uraninite puis Nébrium brut, 1 s chacun)
- [ ] Survol flèche ou slot vide : « Recettes : » + lignes entrées → sorties (noms traduits)
- [ ] Mélangeur avec un reste d'acide sulfurique : Maj+clic sur la jauge d'entrée = réservoir vide ; clic simple ne vide rien
- [ ] Unité de conversion : lingot d'U retraité + 400 mB HF → UF6 naturel
- [ ] Établi : fût vide + corium + lingot de plomb → fût scellé
- [ ] Monde existant avec de la vapeur contaminée : FML demande `/fml confirm` (serveur) ou une confirmation (client) puis le seau disparaît (attendu)
