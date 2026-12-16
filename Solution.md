# Solution

## Diagramme de classes
![Diagramme de classes](./doc/solution.svg)

- Une partie est composée de 9 tours « normaux » (`Tour`) et d'un dernier tour (`DernierTour`, 3 lancers en cas de strike ou de spare).
- La partie connaît son premier tour (pour calculer le score) et son tour courant (pour enregistrer les lancers).
- Les tours forment une liste chaînée : chaque tour normal demande son bonus au tour suivant.
- Un tour calcule le score cumulé de lui-même jusqu'à la fin de la partie.
- La validation est écrite une seule fois dans `Tour.enregistreLancer`. Seul le calcul des quilles encore debout (`quillesDebout`) est redéfini par `DernierTour`.
