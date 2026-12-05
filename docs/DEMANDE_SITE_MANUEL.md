# Demande : site web du manuel New Reactors

Texte à coller dans une nouvelle conversation (Claude Code sur le dépôt `Nathan-LE-COZ/minecraft-reactor-mods`).

---

Salut. Projet : mod Forge 1.10.2 « New Reactors », dépôt `Nathan-LE-COZ/minecraft-reactor-mods`, branche `correctifs-reacteur`. Je veux le **livre en jeu (manuel) en site web statique**, beau, thème Minecraft, avec de la 3D. Réponses en français, directes.

## Sources à utiliser (rien à inventer)

| Quoi | Où |
|---|---|
| Contenu du livre FR / EN | `src/main/resources/assets/newreactors/manual/fr_FR.json`, `en_US.json` (clés : `title`, `intro`, `chapters[]` → `id`, `title`, `icon`, `entries[]` ; blocs : `h`, `text`, `note`, `table`, `items`, `recipe`, `process` {`machine`, `in`, `out`}, `link`, `pagebreak`, `reactorModel`, `allRecipes`) |
| Rendu actuel du livre (référence de mise en page) | `src/main/java/com/newreactors/client/manual/GuiManual.java` |
| Noms des objets / blocs / fluides | `src/main/resources/assets/newreactors/lang/fr_FR.lang`, `en_US.lang` |
| Textures 16×16 | `src/main/resources/assets/newreactors/textures/{blocks,items,blocks/fluids}` (fluides animés : bande verticale + `.mcmeta`) |
| Modèles 3D des blocs (JSON Minecraft : `elements`, `faces`, `uv`) | `src/main/resources/assets/newreactors/models/{block,item}`, `blockstates/` |
| Fonds de GUI, maquettes | `src/main/resources/assets/newreactors/textures/gui/`, `docs/gui/mockups/*.png`, `docs/gui/*.png` |
| Charte GUI (palette, grille) | `docs/GUI_STYLE.md`, `tools/gui_layouts.py` |
| Recettes d'établi | `src/main/java/com/newreactors/recipe/ModRecipes.java` (Java, pas de JSON) |
| Recettes machines | `src/main/java/com/newreactors/sim/chem/*` (`MixRecipe`, `NebriumChain`…) et blocs `process` du manuel |
| Règles de jeu (chiffres) | `docs/DESIGN.md`, `README.md` |

Attention :
- Lingots et poudres : en jeu ce sont les sprites vanilla du fer / de la redstone recolorés (`client/VanillaItemPalettes.java`, palettes dans le constructeur). Seaux : seau d'eau vanilla, seuls les pixels d'eau prennent les teintes du fluide (gaz : surface + volutes). Reproduire ça au build. **Ne pas committer de textures Mojang** : les lire depuis le jar Minecraft 1.10.2 au moment du build (`~/.gradle/caches/minecraft/net/minecraft/minecraft/1.10.2/minecraft-1.10.2.jar`) ou utiliser les PNG du mod (repli).
- Recettes : écrire un petit export (script Python qui lit `ModRecipes.java`, ou une tâche Gradle / classe Java qui dump en JSON) → `site/data/recipes.json`. Ne pas recopier à la main.

## Ce que je veux

1. **Site statique** dans `site/` (HTML / CSS / JS, sans serveur), FR par défaut + bouton EN. Publiable sur GitHub Pages.
2. **Thème Minecraft** mais propre : police pixel (type Minecraft, licence libre), panneaux façon GUI du mod (palette de `docs/GUI_STYLE.md` : cuivre, écrans sombres, liserés), boutons pierre / bois, images en `image-rendering: pixelated`. Couleurs du mod (Nébrium rouge, MK1 vert, MK2 cyan, MK3 jaune). Lisible sur mobile.
3. **Pages** : accueil (présentation, chaînes de production en schéma), un chapitre par chapitre du livre, recherche plein texte, index de tous les objets avec icône, nom, recette et page où il apparaît.
4. **Grilles de craft** comme en jeu (3×3 + résultat, icônes 32 px pixelisées, infobulle au survol), **processus machine** (entrée → machine → sortie avec mB).
5. **3D** (three.js) : chaque bloc du mod en vue isométrique tournante, construite à partir des **modèles JSON Minecraft** (cubes + UV) et des textures, filtrage `NearestFilter`. Machines avec face avant allumée, ports aux 3 paliers, tuyaux / câbles connectés, réservoir avec fluide transparent. **Réacteurs MK1 / MK2 / MK3** en 3D à partir des gabarits (`sim/reactor/StructureRules.java`, blocs `reactorModel` du manuel), avec vue éclatée ou coupe. Fluides animés (frames + `frametime` des `.mcmeta`).
6. **Captures / visuels** : génère des rendus PNG des blocs et des réacteurs (Playwright headless sur le site lui-même) pour la page d'accueil et les aperçus, + utilise les maquettes GUI de `docs/gui/mockups/`.
7. **Script de build** (`tools/build_site.py` ou `site/build.js`) qui régénère données, icônes et pages depuis les sources : le site doit suivre le mod sans retouche manuelle.

## Contraintes

- Pas de dépendance serveur ; three.js en local (pas de CDN obligatoire).
- Ne touche pas au code du mod ni aux ressources du jeu.
- Mets à jour `README.md` (section site) et ajoute une entrée datée en haut de `docs/NOTE_MODIFICATIONS_IA.md`.
- Ne commit pas avant mon « go ». Envoie-moi des captures du site (accueil, un chapitre, une page objet, la vue 3D d'un réacteur) pour validation.
