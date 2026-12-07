# Travailler à deux

Quelques règles simples pour bosser en binôme sans se marcher dessus.

## Installation

1. Cloner, puis lancer une fois `bash scripts/install-hooks.sh` : ça active les vérifications qui empêchent de commiter une clé ou une donnée perso.
2. Ouvrir le dossier dans Android Studio.
3. Les clés d'API se tapent dans les réglages de l'appli sur le téléphone, jamais dans le code.

## Organisation

- Un ticket = une branche : `outil/calcul-ip`, `correction/plantage-historique`, `docs/rapport`.
- Petits commits, message en français qui commence par un verbe : `Ajoute le découpage`, `Corrige le plantage sans réseau`.
- Pull request vers `main`, avec le ticket lié (`Closes #12`). L'autre la relit avant de fusionner.
- Tout nouveau texte : dans `values/strings.xml` **et** `values-fr/strings.xml`, dans le même commit (cours p. 24-25).

## Code

- Rester dans ce que montre le cours de la SAÉ, sauf vraie raison.
- Écrans dans `ecrans/`, calculs dans `outils/`, réseau dans `reseau/`, stockage dans `stockage/`. Un écran ne construit pas d'URL et ne lit pas de JSON.
- Jamais de réseau dans le thread principal (cours p. 43-45).
- Commentaires courts, en français, avec la page du cours quand c'est une notion du cours.

## Publication

Le numéro de version est à un seul endroit (`app/build.gradle.kts`). Les versions publiées sont construites et signées par GitHub, jamais sur un PC.
