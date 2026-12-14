# Sécurité

## Niveau

Dépôt public : niveau 2 de mes règles communes. Les bases du niveau 1, plus des vérifications qui bloquent les données perso avant publication, plus un APK signé dès qu'il y a une version publiée.

L'appli parle seulement à des API publiques en HTTPS. Elle n'accepte aucune connexion entrante et ne pilote aucune machine.

## Jamais dans ce dépôt

- clés d'API, jetons, mots de passe, clés de signature
- adresses IP, noms de machines, adresses MAC, noms de compte ou chemins de mon installation

Les clés d'API optionnelles se tapent dans les réglages de l'appli et restent sur le téléphone.

## Vérifications

- Hooks Git (`.githooks/`, activés par `scripts/install-hooks.sh`) : chaque commit et chaque envoi sont analysés (gitleaks + une liste noire perso gardée hors du dépôt).
- `.github/workflows/public-safety.yml` : la même analyse sur GitHub, sur tout l'historique.

## Données gérées par l'appli

- Historique et réglages : seulement sur le téléphone (`SharedPreferences`, espace privé de l'appli, cours p. 48).
- Localisation : la permission sert seulement à lire l'antenne utilisée (Android l'exige). L'appli ne lit pas la position GPS ; elle envoie à OpenCelliD les identifiants de l'antenne (pays, opérateur, zone, cellule), jamais la position du téléphone.
- Clés d'API : dans les réglages privés de l'appli.

## Signaler un problème

Ouvrir un ticket sur GitHub. Ne pas y coller de clé ni de donnée perso.
