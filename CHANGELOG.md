# Journal des changements

Tous les changements notables sont listés ici. Numéros de version : [Semantic Versioning](https://semver.org/lang/fr/).

## [Pas encore publié]

## [0.0.5] - 2026-12-16

### Ajouté

- Site web : note sur 6 des en-têtes de sécurité HTTPS, logiciel du serveur (orange si la version est affichée).
- Audit de domaine : registraire, date de création et d'expiration du domaine (RDAP).
- Drapeau en haut à droite pour passer du français à l'anglais (remplace le bouton des Réglages).
- Ressources du BUT R&T en lien sous le titre de chaque outil, noms complets en appuyant sur la barre.

### Modifié

- Accueil : dix cartes, toutes de la même taille.
- Wi-Fi : la borne n'est affichée qu'avec la permission de localisation.
- Rapport réécrit.

### Ajouté

- Wi-Fi : signal avec un niveau, nom du réseau, borne, bande et canal, norme (Wi-Fi 4 à 7), débit du lien, IP, passerelle, DNS.
- Ping et ports : temps de réponse par connexion TCP (moyen, meilleur, pire, gigue, perte) et test de ports (ouvert, fermé, filtré), 50 ports au maximum.
- Calculateur IP en IPv6 : réseau, première et dernière adresse, nombre d'adresses, réseaux /64, formes courte et complète, type ; « Mon IP » accepte l'IPv6.
- Calculateur décimal, binaire, hexadécimal.
- Fiches hors ligne : ports, masques, OSI, codes HTTP, bandes 4G/5G en France, Wi-Fi.

## [0.0.4] - 2026-12-15

### Modifié

- Résultats dans des blocs : l'info principale en gros et en couleur (réseau, note du domaine, signal, débit, nombre de failles), les valeurs en gras, ✓ ! ✗ en vert, orange, rouge.
- Failles : numéro de chaque CVE coloré selon sa gravité.
- Boutons principaux (Calculer, Vérifier, Mesurer…) pleins et en couleur ; une couleur par outil sur l'accueil.

### Ajouté

- Choix de la langue de l'appli (français ou anglais) dans les réglages d'Android, avec un bouton dans Réglages (Android 13 et plus).

## [0.0.3] - 2026-12-15

### Modifié

- Antennes mobiles : « Voir sur une carte » ouvre Google Maps dans le navigateur au lieu de l'appli de cartes du téléphone.

## [0.0.2] - 2026-12-15

### Corrigé

- Affichage sous Android 15 et plus : le contenu passait sous l'heure et sous la barre du haut. Chaque écran a maintenant sa barre (Toolbar) et le contenu est décalé de la taille des barres du système et du clavier.

### Modifié

- Accueil refait : une carte par outil sur deux colonnes, avec une description courte ; numéro de version en bas.
- Boutons arrondis et grisés quand ils sont désactivés.

## [0.0.1] - 2026-12-14

### Ajouté

- Démarrage du projet : README, cahier des charges, squelette du dépôt et vérifications avant publication.
- Docs : écrans, architecture avec schémas, API avec les vrais noms de champs, planning semaine par semaine, règles pour travailler à deux.
- Modèles de tickets et de pull requests ; étiquettes, jalons et un ticket par étape du planning sur GitHub.
- Squelette de l'appli Android (Java, minSdk 24) : écrans Accueil, Historique, Résultat et Réglages, textes en anglais et en français.
- Calculateur IP : réseau, diffusion, plage et nombre de machines, masque, masque inverse, type d'adresse, découpage en sous-réseaux, « Mon IP » et propriétaire d'une adresse publique avec RIPEstat, enregistrement dans l'historique.
- Conversions et calculs : 12 calculateurs tirés des cours R3.05, R3.06 et R3.07 (dB, dBm, longueur d'onde, temps de transfert, Shannon, valence et Nyquist, entropie, FSPL, bilan de liaison radio, Fresnel, parabole, bilan optique FTTH), avec enregistrement dans l'historique.
- Audit de domaine : adresses, MX, SPF, DMARC, DNSSEC, certificat HTTPS, note sur 6 (DNS over HTTPS).
- Antennes mobiles : 4G/5G, RSRP, RSRQ, SINR, niveau du signal, position de l'antenne avec OpenCelliD, ouverture sur une carte.
- Failles connues (CVE) : les 20 plus récentes d'un équipement, avec leur gravité (NVD).
- Test de débit : temps de réponse, gigue, vitesse de téléchargement, Wi-Fi ou mobile.
- Publication par GitHub : APK signé (toujours la même clé) dans les Releases, installable et mis à jour avec Obtainium ; `tools/release.sh` pour publier une version.
- Rapport de la SAÉ 3.02 : PDF et source Markdown dans `docs/rapport/`.
- Tests unitaires du calcul IP et des formules, et un workflow GitHub qui lance tests, lint et construction à chaque envoi.

### Modifié

- Outil Antennes mobiles : OpenCelliD au lieu des données de l'ANFR, qui n'ont pas d'API.
- Tout le projet en français (code, commentaires, docs) et calqué sur le cours de la SAÉ : `HttpURLConnection` + `ExecutorService` + `runOnUiThread`, `RecyclerView` pour l'historique, `Bundle` pour la rotation de l'écran.
- Choix de la langue dans l'appli retiré : Android choisit selon la langue du téléphone, comme dans le cours.
