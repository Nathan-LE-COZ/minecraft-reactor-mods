# Notes de modification pour ChatGPT et Claude

Historique de reprise du projet New Reactors. Ajoute une entrée datée quand tu modifies le projet et indique les vérifications faites ainsi que celles qui restent à faire.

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
