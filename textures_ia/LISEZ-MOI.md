# textures_ia/ — dépôt des images générées (ChatGPT)

Dépose ici les images **1024×1024** (PNG), **une par texture**, nommées avec l'identifiant de la texture :

| Type | Nom du fichier | Exemple |
|---|---|---|
| Item | `<id>.png` | `steel_ingot.png` |
| Bloc / machine / minerai | `<id>.png` | `uranium_ore.png`, `crusher_mk2.png` |
| Fluide | `<id>_still.png` / `<id>_flow.png` | `sulfuric_acid_still.png` |
| Seau | `<id>_bucket.png` | `boric_acid_bucket.png` |
| Armure | `hazmat_layer_1.png` / `_2.png` | |

Liste complète des identifiants : `docs/TEXTURES_PROMPTS.md` (chaque titre contient le chemin).
Sous-dossiers libres (`minerais/`, `items/`…), seul le nom du fichier compte.

Image sans bon nom ? Dépose-la quand même : je l'identifie à l'œil et je la renomme.
Ensuite : `python3 tools/import_folder.py` convertit tout vers `src/main/resources/.../textures/`.
