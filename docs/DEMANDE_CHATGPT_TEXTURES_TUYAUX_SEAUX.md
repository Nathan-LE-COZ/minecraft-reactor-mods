# Demande ChatGPT : textures des tuyaux, câbles et seaux, et deux mises à jour du manuel

Branche `reacteurs-gabarits-corium`. Nathan : « les câbles et tuyaux en général sont moches, refaire les textures des trucs pas beaux comme les seaux, les câbles ».

Aperçu de l'existant : tuyau, câble HT, câble BT, puis les 11 seaux (voir §2).
- Tuyaux et câbles : motif écossais sur tout le 16×16. Le modèle n'en montre que des bandes de 6 px (§1.1), d'où des rayures coupées et des coudes illisibles.
- Seaux : silhouettes différentes d'un seau à l'autre. `exhaust_steam_bucket` est plus gros que les autres et n'a pas de contenu visible.

## 0. Règles

- Ne pas lancer `tools/gen_content.py --gui`. `python3 tools/gen_content.py` sans option est sans risque.
- Ne modifier ni les modèles JSON ni les blockstates : seuls les PNG changent. Les noms de fichiers sont exacts.
- Format : PNG RGBA 16×16, style vanilla 1.10 (prompt de `docs/TEXTURES_PROMPTS.md` §0.1).
- **Méthode conseillée : un script Python** (`tools/gen_conduit_textures.py` par exemple), comme pour les GUI. Le placement au pixel près du §1.1 est difficile à obtenir avec un générateur d'images.
- Ajouter une entrée datée dans `docs/NOTE_MODIFICATIONS_IA.md`, avec un aperçu ×8 en image dans la note ou dans le compte rendu.

## 1. Tuyau et câbles : 3 textures (`textures/blocks/`)

| Fichier | Bloc | Teinte |
|---|---|---|
| `fluid_pipe.png` | Tuyau à fluides | acier gris clair, colliers plus sombres |
| `hv_cable.png` | Ligne HT | gaine noire, bandes d'avertissement jaune `#E6C83C` |
| `lv_cable.png` | Câble BT | gaine caoutchouc, âme cuivre `#D07A3A` visible aux raccords |

### 1.1 Ce que le modèle affiche (important)

Le modèle fait 6×6 px de section. Il est composé d'un noyau central et de bras de 5 px vers chaque voisin connecté. Il n'a pas d'UV explicite : chaque face lit la zone de la texture qui correspond à sa position dans le bloc.

```
      u: 0    5      11    16
 v: 0  .    |  B   |     .
       .    |  B   |     .
    5  -----+------+-----
        A   |  C   |  A        A = bande horizontale (v 5..10, u 0..4 et 11..15)
        A   |  C   |  A        B = bande verticale  (u 5..10, v 0..4 et 11..15)
   11  -----+------+-----      C = carré central 6×6 (u 5..10, v 5..10)
       .    |  B   |     .     . = jamais affiché
   16  .    |  B   |     .
```

- **C, le carré central** : les 6 faces du noyau et le bout des bras (contre la machine). Dessine le raccord, par exemple un collier ou une bride, symétrique.
- **Bandes A + C + A**, horizontales (lignes 5 à 10, sur toute la largeur) : les flancs des bras. Le tuyau y court de gauche à droite.
- **Bandes B + C + B**, verticales (colonnes 5 à 10, sur toute la hauteur) : les dessus et dessous des bras. Le tuyau y court de haut en bas.
- **Les deux bandes doivent être le même motif tourné de 90°**, et tout détail doit être parallèle au sens du tuyau (pas de rayure en travers sur toute la longueur). Les bras tournent avec le modèle : le motif reste dans l'axe, tuyau droit, coude ou T.
- Les 4 coins (`.`) ne sont jamais vus. Remplis-les avec la couleur de base pour la particule de casse.
- Une ligne de 1 px plus claire en haut de chaque bande et 1 px plus sombre en bas donnent le volume.

### 1.2 Lisibilité

- Le tuyau doit se distinguer des câbles d'un coup d'œil.
- HT : bandes jaunes et noires **en travers de la gaine seulement dans C** (marquage au raccord). Sur A et B, la gaine reste noire avec un liseré jaune dans l'axe.
- BT : cuivre visible seulement dans C.

## 2. Seaux : 11 textures (`textures/items/`)

`boric_acid_bucket`, `clean_steam_bucket`, `contaminated_steam_bucket`, `demineralized_water_bucket`, `exhaust_steam_bucket`, `hydrofluoric_acid_bucket`, `sulfuric_acid_bucket`, `tbp_solvent_bucket`, `uf6_depleted_bucket`, `uf6_enriched_bucket`, `uf6_natural_bucket`.

- **Une seule silhouette** pour les 11, de la même taille et à la même place qu'un seau vanilla. Fond transparent. Seul le contenu change.
- Contenu : ellipse de liquide à l'ouverture, avec la couleur du fluide (`GuiLayouts.fluidColor`) et 1 px de reflet.

| Fluide | Couleur | Rendu du contenu |
|---|---|---|
| `uf6_natural` | `#C8E678` | liquide opaque |
| `uf6_enriched` | `#B4DC5A` | liquide opaque |
| `uf6_depleted` | `#A0C86E` | liquide opaque |
| `sulfuric_acid` | `#E6D23C` | liquide |
| `hydrofluoric_acid` | `#A0E6E6` | liquide |
| `tbp_solvent` | `#C8B478` | liquide huileux |
| `boric_acid` | `#E6F0FA` | liquide blanc laiteux |
| `demineralized_water` | `#3C78E6` | eau, plus claire que l'eau vanilla |
| `clean_steam` | `#E6F0FA` | vapeur : 2–3 volutes au-dessus du bord |
| `contaminated_steam` | `#B4E678` | vapeur verte, volutes |
| `exhaust_steam` | `#CDD2D7` | vapeur grise, volutes plus fines |

- Les UF6 doivent se distinguer entre eux par un détail, par exemple un point ou un pictogramme radioactif plus ou moins marqué.

## 3. Autres textures moches

Si d'autres textures te paraissent du même niveau (provisoires, incohérentes), liste-les dans ton compte rendu **sans les refaire**. Nathan choisira.

## 4. Manuel (FR et EN) : 2 lignes devenues fausses

- `manual/*.json` ligne ≈ 560 (« consomme 1 mB/t ») : la consommation d'eau est maintenant **proportionnelle à la puissance**. Il faut 1 mB d'eau déminéralisée pour 1 000 mB de vapeur, soit exactement ce que rend le condenseur : la boucle est fermée. Valeurs à pleine puissance : MK1 1 mB/t, MK2 5 mB/t, MK3 5 000 mB/t. Le MK3 a besoin du condenseur, un distillateur ne suffit pas.
- `manual/*.json` ligne ≈ 1170 (tenue NRBC 30 %, HEPA 10 %) : **tenue complète 10 %, avec HEPA 2 %**.
  - Ajouter : le réacteur en marche n'irradie pas. Ce sont les assemblages usés dans l'inventaire.
  - Ajouter : un message dans le chat donne la source principale quand les nausées commencent, et le compteur Geiger l'affiche aussi.

## 5. Vérification

- Aperçu ×8 des 3 textures de conduits sur un tuyau droit, un coude et un T (maquette Python à partir du §1.1). Et les 11 seaux côte à côte.
- Rendu en jeu non vérifiable hors Minecraft : le signaler dans la note datée.
