# Charte GUI — New Reactors

Les neuf machines, le pupitre et les interfaces d’équipement partagent une carrosserie en cuivre massif aux quatre coins rivetés. Le fond est commun aux trois paliers. Les écrans foncés font ressortir les valeurs et les voyants. Les emplacements 18×18 conservent leurs repères de rôle (entrée bleue, sortie ambre, déchet violet, catalyseur vert).

## Palette cuivre

| Élément | Couleurs |
|---|---|
| Carrosserie | Cuivre `#A85929`, arête éclairée `#EEAC70`, ombre `#522D1B` |
| Bandeau et titre | Bande claire `#EBBA91`, plaque sombre `#21292A` sous les titres blancs |
| Écran, puits de jauge et slots | `#21292A`, `#162028` et `#564B43` |
| Bouton normal, survolé et désactivé | `#C89873`, `#F5C99E` et `#898B8A` |
| SCRAM normal, survolé et désactivé | `#BD181D`, `#DE2A2A` et `#6F3737` |

## Jauges et états

- Un pictogramme identifie chaque jauge. Le remplissage est continu, gradué par quarts à droite, avec un reflet et un repère de niveau clair.
- La première jauge des machines affiche l’énergie en orange. Les autres sont teintées selon le fluide réel. Au survol, les jauges affichent leur nom et leurs quantités.
- La LED indique arrêt, actif, attente ou blocage. Le contrôleur affiche aussi l’état en toutes lettres. Les machines gardent la ligne d’état dans leur écran de télémétrie.
- Les boutons ont trois états graphiques (normal, survol, désactivé). Les interrupteurs du contrôleur ont leur libellé à gauche et le curseur à droite.

## Dispositions

| Interface | Taille utile | Organisation |
|---|---:|---|
| [10 machines](gui/mockups/_toutes_machines.png) | 176×222 | Entrées et sorties selon la machine, progression, télémétrie sur trois lignes, jauges et inventaire. Deux rivets occupent la plaque libre à droite des boutons E/S. [PUREX](gui/mockups/purex.png) suit la même grille : entrée, flèche, trois sorties empilées (U retraité, PuO₂, déchets). Aide : survol de la flèche ou du slot d’entrée vide = liste des recettes ; slot d’entrée vide = objet accepté en fantôme (cycle 1 s) ; Maj+clic sur une jauge de fluide = vidange du réservoir. |
| [Contrôleur du réacteur](gui/mockups/reactor.png) | 256×240 | Six jauges (chaleur, barres, eau, vapeur, bore, Nébrium enrichi). Sortie, température, pression et boost Nébrium dans quatre encarts alignés sur la rangée SCRAM (infobulle du boost : stocks enrichi / appauvri et marche à suivre). En dessous, combustible, valeurs secondaires, jauges, commandes et inventaire. Le SCRAM rouge est le seul bouton de cette couleur. |
| [Turbine](gui/mockups/info_turbine.png) | 200×112 | Puits de vapeur et de charge, télémétrie et état. |
| [Condenseur](gui/mockups/info_condenser.png) | 200×112 | Puits de refroidissement et de condensat, six lignes de télémétrie et état. |
| [Alternateur et sous-station](gui/mockups/info_power.png) | 200×112 | Rendement, entrée et sortie. |
| [Batterie](gui/mockups/battery.png) | 176×92 | Puits de charge, flux entrant et sortant, autonomie. |
| [Pressuriseur (MK3)](gui/mockups/info_pressurizer.png) | 200×112 | Pression / 2 × nominale et énergie des résistances (RF) ; pression, nominale, régulation, température, résistances ; état « Sans courant ». Lu sur le contrôleur voisin. |
| [Séparateur de vapeur (MK2)](gui/mockups/info_separator.png) | 200×112 | Vapeur en réservoir et chaleur du cœur ; vapeur, sortie mB/t, RF/t. |
| Core catcher (MK3), `core_catcher.png` | 176×166 | Slots 2×2 de corium (rôle déchet) à x 13/31, y 29/47 ; écran x 56–169 : corium, chaleur, temp. cœur, état « Refroidir le cœur sous 30 % » / « Refroidi : corium récupérable » ; inventaire à 84. Fond généré par `core_catcher_background()` (style cuivre). |

Les MK1 et MK2 partagent la disposition du MK3. La jauge de bore y est hachurée, la commande de face de bore est désactivée et l’interrupteur de pressuriseur est masqué.

## Génération et contrôle

- `tools/gui_layouts.py` décrit la palette, les fonds, les sprites et les coordonnées communes. `tools/gen_content.py` produit les PNG 256×256 de `textures/gui/` et `GuiLayouts.java`. Pour régénérer uniquement les GUI, exécuter `python -c "import sys; sys.path.insert(0, 'tools'); import gen_content; gen_content.gen_gui_texture()"` à la racine.
- Les [maquettes de contrôle](gui/mockups/_toutes_machines.png) utilisent les fonctions de rendu de `tools/gui_mockup.py`, des valeurs d’exemple et une police système. Pour cette livraison, les deux boutons E/S sont au repos et les trois nouveaux équipements ont reçu des valeurs d’exemple lors du rendu. La variable `GUI_MOCKUP_FONT` permet d’indiquer un autre fichier de police.
- Après une modification de disposition, vérifier en jeu la superposition des textures et des objets, la barre rapide, les infobulles, les commandes et la lisibilité en FR et EN. Voir la [checklist de validation](TESTS_EN_JEU.md).

Refonte dans la DA des blocs (lots 3 et 4) : demande `docs/DEMANDE_CHATGPT_GUI_REFONTE.md`.
