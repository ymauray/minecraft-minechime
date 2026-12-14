# AGENTS.md

Mod Fabric pour Minecraft 26.4 (mappings Mojang, Java 25), côté client uniquement : une cloche sonne à heures fixes sur l'horloge de 20 minutes du jeu, et la commande `/timer` lance des minuteurs. Le comportement attendu est décrit dans le `README.md`.

## Commandes

```sh
./gradlew build       # compile ; le jar est dans build/libs/
./gradlew runClient   # jeu avec le mod
```

Il n'y a pas de tests automatisés, et le mod ne tourne que sur le client : un changement se vérifie en jeu. `/time set` permet d'approcher une heure de cloche (09:00 = 10800 ticks, 10:00 = 12000), mais un saut de temps ne fait pas sonner la cloche : laisser le temps s'écouler jusqu'à l'heure.

## Architecture (`src/client/java/fr/minechime/`)

- `MineChimeClient` : point d'entrée client. Suit l'heure du jeu à chaque tick et déclenche la cloche aux heures de `CHIME_HOURS`. Enregistre la commande `/timer`.
- `Bells` : joue une série de coups de cloche espacés, sans bloquer le jeu.
- `Timers` : la commande `/timer` (durée, `list`, `stop`), comptée en ticks de jeu, en pause avec le jeu.

## Conventions

- Commits au format Conventional Commits, en français.
- Code commenté en français : chaque classe et chaque méthode a sa description.
- Ne jamais versionner de fichier de Minecraft (sons, textures, code décompilé).
- Un changement de comportement met à jour le README.
- Publier une version ou passer à une nouvelle version de Minecraft : suivre la section « Publier une version » de `CONTRIBUTING.md`.
- `main` est protégée : toute modification passe par une branche et une pull request, mergée en squash une fois la CI verte.
