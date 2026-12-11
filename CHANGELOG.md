# Journal des changements

Tous les changements notables sont listés ici. Numéros de version : [Semantic Versioning](https://semver.org/lang/fr/).

## [Pas encore publié]

### Ajouté

- Démarrage du projet : README, cahier des charges, squelette du dépôt et vérifications avant publication.
- Docs : écrans, architecture avec schémas, API avec les vrais noms de champs, planning semaine par semaine, règles pour travailler à deux.
- Modèles de tickets et de pull requests ; étiquettes, jalons et un ticket par étape du planning sur GitHub.
- Squelette de l'appli Android (Java, minSdk 24) : écrans Accueil, Historique, Résultat et Réglages, textes en anglais et en français.
- Calculateur IP : réseau, diffusion, plage et nombre de machines, masque, masque inverse, type d'adresse, découpage en sous-réseaux, « Mon IP » et propriétaire d'une adresse publique avec RIPEstat, enregistrement dans l'historique.
- Conversions et calculs : 12 calculateurs tirés des cours R3.05, R3.06 et R3.07 (dB, dBm, longueur d'onde, temps de transfert, Shannon, valence et Nyquist, entropie, FSPL, bilan de liaison radio, Fresnel, parabole, bilan optique FTTH), avec enregistrement dans l'historique.
- Tests unitaires du calcul IP et des formules, et un workflow GitHub qui lance tests, lint et construction à chaque envoi.

### Modifié

- Outil Antennes mobiles : OpenCelliD au lieu des données de l'ANFR, qui n'ont pas d'API.
- Tout le projet en français (code, commentaires, docs) et calqué sur le cours de la SAÉ : `HttpURLConnection` + `ExecutorService` + `runOnUiThread`, `RecyclerView` pour l'historique, `Bundle` pour la rotation de l'écran.
- Choix de la langue dans l'appli retiré : Android choisit selon la langue du téléphone, comme dans le cours.
