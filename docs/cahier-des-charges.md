# Cahier des charges

## Contexte

SAÉ 3.02 « Développer des applications communicantes » (BUT R&T 2e année, IUT Nancy-Brabois, 2026-2027). Le sujet : le prototype d'une appli utile dans notre futur métier, en Java avec Android Studio. Rendu fin janvier 2027 sur Arche : l'archive du projet (sans clé ni mot de passe) et un rapport PDF.

## Ce que le sujet impose

| Contrainte | Comment l'appli la respecte | Cours |
|---|---|---|
| Au moins 3 activités | 11 activités : Accueil, un écran par outil (5), liste des calculs, écran de calcul, Historique, Résultat, Réglages | p. 13, 21 |
| Passer des infos entre écrans par Intent | Historique → Résultat avec l'id du résultat, liste des calculs → calculateur avec son id (`putExtra`) | p. 36, 39, 41 |
| ConstraintLayout | Tous les écrans | p. 29 |
| Au moins anglais et français | Tous les textes dans `values/strings.xml` et `values-fr/strings.xml` | p. 24-25 |
| Échanges avec un service distant en HTTPS | RIPEstat, DNS over HTTPS, OpenCelliD, NVD, Cloudflare (voir [api.md](api.md)) | p. 43-46 |
| Données gardées après fermeture | Historique et réglages en `SharedPreferences` | p. 47-48 |
| Rendu sans clé ni mot de passe | Clés tapées dans l'appli ; vérification automatique avant chaque commit | — |

## Pour qui

Un technicien réseau ou télécom sur le terrain qui veut une réponse rapide (« cette adresse est dans quelle plage ? », « le mail de ce domaine est bien configuré ? », « le signal est bon ici ? ») sans sortir son PC.

## Les outils

### Calculateur IP

- On tape une adresse IPv4 avec un préfixe (`/26`) ou un masque (`255.255.255.192`).
- Calculé sur le téléphone : réseau, diffusion, première et dernière machine, nombre de machines, masque, masque inverse, privée ou publique.
- Découpage : « N sous-réseaux d'au moins M machines » → la liste des plages.
- Adresse publique : RIPEstat donne le bloc annoncé, le numéro de réseau (AS), son détenteur et l'attribution du registre.
- Bouton « Mon IP » : l'adresse publique du téléphone.

### Audit de domaine

- On tape un nom de domaine.
- DNS over HTTPS (réponse JSON) : A, AAAA, MX, TXT (SPF), TXT de `_dmarc` (DMARC), indicateur DNSSEC.
- Date d'expiration du certificat, lue sur la connexion HTTPS au site.
- Résultat : une note et une phrase simple pour chaque point manquant.

### Antennes mobiles

- Lu sur le téléphone : 2G, 3G, 4G ou 5G, opérateur, pays et opérateur (MCC/MNC), zone (TAC), identifiant de cellule, canal, RSRP (puissance reçue), RSRQ et SINR (qualité du signal), avec un niveau : excellent (≥ −80 dBm), bon, moyen, faible (< −100 dBm).
- OpenCelliD (clé gratuite dans les réglages) : position estimée de l'antenne utilisée et sa portée ; bouton pour l'ouvrir sur Google Maps dans le navigateur (intent implicite).
- Chaque mesure peut être enregistrée dans l'historique.
- Limites : en France la 5G est surtout « NSA » (elle s'appuie sur la 4G), Android remonte souvent des valeurs 4G ; les positions d'OpenCelliD sont des estimations. Il faut la permission de localisation.
- Idée de départ : les données de l'ANFR. Abandonnée : seulement un ZIP par semaine, pas d'API (voir [api.md](api.md)).

### Conversions et calculs

Les formules des cours de télécoms du S3, pour vérifier un TD ou dimensionner une liaison sur le terrain. Chaque calculateur a des valeurs d'exemple qu'on peut changer, et le résultat peut être enregistré.

| Calculateur | Entrées | Sorties | Cours |
|---|---|---|---|
| dB ↔ rapport | dB ou rapport | les deux | R3.06 |
| dBm ↔ puissance | dBm ou mW | dBm, dBW, mW, W | R3.06 |
| Fréquence ↔ λ | f ou λ, indice n | f, λ, période | R3.06 |
| Temps de transfert | taille, débit, part utile | bits, débit utile, temps | R3.07 |
| Shannon | B, SNR (dB) | SNR linéaire, C, efficacité spectrale | R3.07, R3.05 |
| Débit et valence | M, R (ou vide), B | bits/symbole, D, R max de Nyquist, efficacité | R3.05 |
| Entropie | probabilités | H, H max, redondance, code fixe, efficacité | R3.05 |
| Espace libre | f, d | λ, FSPL | R3.06, R3.07 |
| Liaison radio | Pe, Ge, pertes, Gr, pertes, f, d, sensibilité | PIRE, FSPL, Pr, marge, verdict, portée max | R3.06 |
| Fresnel | f, d1, d2 | λ, rayon, 60 % à dégager | R3.06 |
| Parabole | D, f, η | λ, gain, ouverture | R3.06 |
| Bilan optique | Ptx, Srx, L, α, connecteurs, soudures, splitter, marge | budget, pertes détaillées, reste, verdict, longueur max | R3.07 |

Les valeurs par défaut sont des exemples courants (ex. α = 0,35 dB/km à 1310 nm, 0,5 dB par connecteur, 0,1 dB par soudure) : prendre celles du sujet.

### Failles connues (CVE)

- On tape un équipement ou un logiciel (ex. `Cisco IOS XE`).
- Base NVD : 1re requête pour connaître le nombre de failles, 2e pour lire seulement les 20 plus récentes (la NVD les rend de la plus ancienne à la plus récente).
- Pour chaque faille : identifiant, note CVSS de 0 à 10, gravité (faible < 4, moyenne < 7, haute < 9, critique), date, description (en anglais).

### Test de débit

- Type de connexion (Wi-Fi ou mobile).
- Temps de réponse : 5 petites requêtes chronométrées → meilleur temps, moyenne, gigue (écart moyen entre deux mesures).
- Vitesse : téléchargement d'un fichier de test de taille connue (1 à 100 Mo, 10 par défaut), chronométré. Vitesse = taille × 8 / durée.
- Limite : c'est la vitesse entre le téléphone et ce serveur, pas « Internet » en général ; pas de mesure de l'envoi (montant).

### Pas fait exprès

Scanner du réseau local : depuis Android 10, une appli ne peut plus lire les adresses MAC des autres appareils, et les réseaux de résidence ou d'entreprise isolent souvent les appareils entre eux.

## Hors du premier rendu

Comptes, serveur à moi, mesures en arrière-plan, scanner du réseau local, envoi de mesures à OpenCelliD.
