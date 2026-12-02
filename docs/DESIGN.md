# New Reactors : fonctionnement global (v1)

Statut : **brouillon**, à valider avant d'implémenter.

## 1. Multiblock

- Structure creuse rectangulaire, intérieur min 1x1x1, max 15x15x15 (ajustable en config).
- Bloc **Casing** : enveloppe de la structure.
- Bloc **Controller** : un seul par structure, posé sur une face du casing. Il valide la structure et porte l'UI.
- Blocs **Glass** : vision sur l'intérieur, faces non critiques.
- Blocs **Port** (sur le casing) :
  - Access Port : entrée/sortie de combustible et déchets (items).
  - Power Tap : sortie FE.
  - Coolant Port : entrée/sortie fluide de refroidissement.
- Validation : à chaque changement de bloc de la structure, ou au clic sur le Controller. Structure invalide = réacteur éteint.

## 2. Cœur

- L'intérieur contient des **Fuel Rods** (un rod = 1 bloc, posé à l'intérieur).
- Chaque rod a une quantité de combustible, un taux de dégradation, et produit de la chaleur et de l'énergie.
- **Control Rods** : blocs intérieurs, réglables de 0 % à 100 % d'insertion. Plus c'est inséré, moins le cœur produit.
- Production par tick = somme(rods actifs) × facteur de contrôle (1 − insertion).

## 3. Chaleur

- Le cœur accumule de la chaleur : `chaleur += production_chaleur − refroidissement`.
- Refroidissement : l'eau entrant par le Coolant Port absorbe de la chaleur et ressort en vapeur (v2 : turbine).
- Seuils :
  - < 50 % : normal
  - 50–80 % : alerte (message + son)
  - 80–100 % : dégâts progressifs aux blocs
  - 100 % : explosion, structure détruite

## 4. Combustible et déchets

- Le combustible s'use au fil des ticks. À l'usure complète, le rod devient **déchet**.
- Les déchets restent dans le rod, extraits par Access Port (ou automatiquement si la config l'active).
- Un rod avec trop de déchets perd en rendement.

## 5. Énergie

- Production en FE/tick, sortie via Power Tap.
- Pas de stockage interne au réacteur : l'énergie part directement sur le réseau connecté au tap.

## 6. Interface (Controller)

- Bouton on/off (refusé si structure invalide ou chaleur > 80 %).
- Slider d'insertion des control rods.
- Jauges : chaleur, production FE/tick, niveau de combustible.
- Affichage de l'état de la structure (valide / erreur + position du bloc fautif).

## 7. Configuration

Fichier `config/newreactors.cfg` :
- Taille max du multiblock
- Production par rod et chaleur par tick
- Seuils de chaleur
- Consommation d'eau

## Hors v1 (plus tard)

- Turbine vapeur → FE (boucle eau/vapeur complète)
- Redstone et ComputerCraft
- Plusieurs types de combustible
- Effets visuels et sons avancés
