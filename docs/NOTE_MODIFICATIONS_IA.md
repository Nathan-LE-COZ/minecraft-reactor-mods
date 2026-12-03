# Notes de modification pour ChatGPT et Claude

Historique de reprise du projet New Reactors. Ajoute une entrée datée quand tu modifies le projet et indique les vérifications faites ainsi que celles qui restent à faire.

## 3 décembre 2026 — Codex — Manuel de l’ingénieur

- Réécriture des [livres français](../src/main/resources/assets/newreactors/manual/fr_FR.json) et [anglais](../src/main/resources/assets/newreactors/manual/en_US.json). Le parcours MK1 part du minage et mène au réseau FE. Les chapitres détaillent ensuite les paliers, le refroidissement, la radioprotection et le stockage des déchets.
- Les schémas de chimie affichent le volume réellement produit en MK1. Le chapitre réacteur indique les critères d’insertion du combustible et la position des accessoires MK2 et MK3.
- [GuiManual.java](../src/main/java/com/newreactors/client/manual/GuiManual.java) traite l’entrée `link` avant l’entrée `text`. Le champ `text` d’un renvoi reste le libellé du lien cliquable.
- Vérifié hors jeu. Les deux fichiers JSON se lisent, suivent la même structure et leurs renvois ciblent des chapitres existants.

### À vérifier en jeu

- Sur Forge 1.10.2, ouvrir le manuel en FR et EN. Vérifier la lisibilité à chaque taille d’interface, les renvois, le retour arrière et l’index des recettes. Voir la [checklist de validation](TESTS_EN_JEU.md).
- Reproduire le montage du MK1. Dans [ReactorTile.java](../src/main/java/com/newreactors/block/ReactorTile.java), `validateStructure` examine les six voisins du contrôleur et peut rejeter un bloc de raccordement ou un récupérateur de corium. Le livre signale ce point. Tester le raccordement vapeur et la pose du récupérateur MK3 avant de valider la procédure.

## 3 décembre 2026 — Codex — Habillage du livre

- Palette inspirée du site NewReactors. Cadre en acier vert, papier crème, boutons en relief et cases d’inventaire assorties.
- Ajout du [fond du livre](../src/main/resources/assets/newreactors/textures/gui/engineer_manual.png) et refonte de [l’icône dans l’inventaire](../src/main/resources/assets/newreactors/textures/items/engineer_manual.png).
- Contrôler dans Minecraft la lisibilité des recettes, les survols et la navigation en français et en anglais, à plusieurs tailles d’interface.
