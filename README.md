# MineChime

[![CI](https://github.com/ymauray/minecraft-minechime/actions/workflows/ci.yml/badge.svg)](https://github.com/ymauray/minecraft-minechime/actions/workflows/ci.yml)
[![Licence : CC0 1.0](https://img.shields.io/badge/licence-CC0%201.0-blue)](LICENSE)
[![Release](https://img.shields.io/github/v/release/ymauray/minecraft-minechime)](https://github.com/ymauray/minecraft-minechime/releases)
[![repocheck](https://img.shields.io/badge/repocheck%201.3.0-100%2F100-brightgreen)](https://github.com/ymauray/repocheck)

Un petit mod Fabric pour Minecraft 26.4, côté client uniquement. Une cloche sonne à heures fixes pour rappeler qu'il est temps de remonter de la mine, et une commande lance des minuteurs.

L'heure suit le cycle de 20 minutes du jeu, lu comme une horloge de 00:00 à 19:59 (minutes et secondes réelles depuis le début de la journée). La cloche sonne 9 coups à 09:00 et 10 coups à 10:00. Les heures se règlent dans `CHIME_HOURS`, dans `MineChimeClient.java`.

`/timer 5m` lance un minuteur de 5 minutes, et accepte aussi `30s`, `1m30s`, `1h` ou un nombre seul en minutes. Un message optionnel peut suivre la durée. `/timer list` affiche les minuteurs en cours et `/timer stop` les annule. Le temps est compté en temps de jeu et s'arrête quand le jeu est en pause.

## Installation

Le mod demande Fabric Loader 0.20 ou plus récent et Fabric API. Comme il ne tourne que sur le client, il fonctionne aussi sur un serveur qui ne l'a pas.

Téléchargez le jar `minechime-X.Y.Z+26.4.jar` (pas le `-sources`) sur la [page des releases](https://github.com/ymauray/minecraft-minechime/releases) et placez-le dans le dossier `mods` de votre instance.

## Compilation

Il faut Java 25.

```sh
./gradlew build
```

Le jar se trouve dans `build/libs/`, par exemple `minechime-1.0.1+26.4.jar` : la version du mod, puis celle de Minecraft visée.

## Intégration continue et releases

- **CI** (`.github/workflows/ci.yml`) : à chaque push sur `main` et à chaque pull request, GitHub Actions compile le mod avec `./gradlew build` sous Java 25 et garde le jar en artefact. Les essais en jeu se font à la main : la CI ne les lance pas.
- **Release** (`.github/workflows/release.yml`) : pousser un tag `vX.Y.Z` compile le mod et crée la release GitHub avec les jars joints. Le tag doit correspondre à `version` dans `gradle.properties`, sans le suffixe de Minecraft : `v1.0.1` publie `minechime-1.0.1+26.4.jar`. La procédure complète est dans [« Publier une version »](CONTRIBUTING.md#publier-une-version).
- **Dependabot** propose chaque semaine les mises à jour de Gradle et des actions.

## Contribuer

Les contributions sont les bienvenues : voir [CONTRIBUTING.md](CONTRIBUTING.md). Pour une question ou une idée, passez par les [Discussions](https://github.com/ymauray/minecraft-minechime/discussions).

## Licence

[CC0 1.0](LICENSE).
