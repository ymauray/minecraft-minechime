# Contribuer à MineChime

Merci de vous intéresser à MineChime ! Ce document résume comment proposer une contribution.

## Avant de commencer

Pour une nouvelle fonctionnalité ou un changement important, ouvrez d'abord une issue ou une [discussion](https://github.com/ymauray/minecraft-minechime/discussions) pour en parler avec le mainteneur.

## Environnement de développement

Il faut Java 25. Gradle est fourni par le wrapper du dépôt, et Loom télécharge Minecraft 26.4 au premier build.

```sh
./gradlew build       # compile le mod ; le jar est dans build/libs/
./gradlew runClient   # lance le jeu avec le mod
```

Il n'y a pas de tests automatisés, et le mod ne tourne que sur le client : vérifiez le comportement en jeu. Le dossier `run/` (monde et réglages de test) n'est pas versionné.

## Proposer une modification

1. Créez une branche dédiée depuis `main` (ex. `fix/...`, `feat/...`).
2. Faites des commits atomiques, au format [Conventional Commits](https://www.conventionalcommits.org/fr/) et en français (`feat: ...`, `fix: ...`, `docs: ...`).
3. Vérifiez que `./gradlew build` passe et que le mod se comporte comme prévu en jeu.
4. Ouvrez une pull request vers `main` en remplissant le modèle fourni. Les PR sont mergées en squash.

## Conventions du projet

- Le code est commenté en français, comme l'existant : chaque classe et chaque méthode a sa description.
- Aucun fichier de Minecraft (sons, textures, données) ne doit entrer dans le dépôt. La cloche utilise les sons du jeu, sans les copier.

## Publier une version

Réservé au mainteneur. `main` est protégée : chaque changement de fichier passe par une PR.

1. **Choisir le numéro**, en versionnage sémantique :
   - un correctif : `1.0.0` → `1.0.1` ;
   - une nouvelle fonctionnalité, par exemple une nouvelle option de `/timer` : `1.0.0` → `1.1.0` ;
   - un changement qui casse un usage existant (commande renommée ou retirée) : `1.0.0` → `2.0.0`.
2. **Ouvrir une PR** qui change `version` dans `gradle.properties`, sans suffixe (`version=1.1.0`). Si le comportement du mod change, mettre à jour dans la même PR le `README.md`. La merger en squash une fois la CI verte.
3. **Pousser le tag** depuis `main` à jour :

   ```sh
   git checkout main && git pull
   git tag v1.1.0 && git push origin v1.1.0
   ```

   Le workflow `release.yml` compile le mod et crée la [release GitHub](https://github.com/ymauray/minecraft-minechime/releases) avec le jar, par exemple `minechime-1.1.0+26.4.jar`. Il refuse un tag qui ne correspond pas à `gradle.properties`.

MineChime n'est pas publié sur Modrinth : la release GitHub suffit.

### Passer à une nouvelle version de Minecraft

Dans une PR :

1. Dans `gradle.properties`, changer `minecraft_version`, `fabric_api_version` et, si besoin, `loader_version` et `loom_version`, d'après [fabricmc.net/develop](https://fabricmc.net/develop).
2. Corriger le code si le jeu a changé, puis vérifier le mod en jeu.
3. Mettre à jour la version visée dans `src/main/resources/fabric.mod.json` (`"minecraft": "~26.4"`) et le `README.md`.
4. Monter la version du mod, puis publier comme ci-dessus. Un simple portage, sans changement de jeu, ne monte que le dernier chiffre. Le suffixe du jar suit tout seul : `+26.4`.

Les releases publiées pour l'ancien Minecraft restent disponibles pour les joueurs qui y sont restés.

### Versions de Minecraft suivies

`main` ne suit que la dernière version de Minecraft. Les nouvelles fonctionnalités n'arrivent que là. Une ancienne version de Minecraft ne reçoit que des correctifs, et seulement si un joueur en a besoin.

Pour corriger une ancienne version, par exemple la 26.3 :

1. Créer, si elle n'existe pas encore, la branche de maintenance `mc/26.3` à partir du dernier tag publié pour la 26.3, puis la pousser.
2. Faire le correctif dans une branche tirée de `mc/26.3`, et ouvrir la PR vers `mc/26.3`. La CI tourne aussi sur ces branches.
3. Monter la version : elle prend le prochain numéro libre, toutes versions de Minecraft confondues, puisqu'un tag ne sert qu'une fois.
4. Une fois la PR mergée, pousser le tag depuis `mc/26.3`. La release GitHub sort marquée *Latest* : rendre ce statut à la dernière release de `main` avec `gh release edit vX.Y.Z --latest`.
5. Reporter le correctif sur `main` s'il s'y applique, avec sa propre PR et sa propre version.
