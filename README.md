# MineChime

Un petit mod Fabric pour Minecraft 26.3, côté client uniquement. Une cloche sonne à heures fixes pour rappeler qu'il est temps de remonter de la mine, et une commande lance des minuteurs.

L'heure suit le cycle de 20 minutes du jeu, lu comme une horloge de 00:00 à 19:59 (minutes et secondes réelles depuis le début de la journée). La cloche sonne 9 coups à 09:00 et 10 coups à 10:00. Les heures se règlent dans `CHIME_HOURS`, dans `MineChimeClient.java`.

`/timer 5m` lance un minuteur de 5 minutes, et accepte aussi `30s`, `1m30s`, `1h` ou un nombre seul en minutes. Un message optionnel peut suivre la durée. `/timer list` affiche les minuteurs en cours et `/timer stop` les annule. Le temps est compté en temps de jeu et s'arrête quand le jeu est en pause.

## Installation

Le mod demande Fabric Loader 0.20 ou plus récent et Fabric API. Comme il ne tourne que sur le client, il fonctionne aussi sur un serveur qui ne l'a pas.

## Compilation

```
./gradlew build
```

Le jar se trouve dans `build/libs/`. Il faut Java 25.

## Licence

[CC0 1.0](LICENSE).
