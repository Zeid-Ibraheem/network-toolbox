# Network Toolbox

Une boîte à outils réseau et télécom dans la poche, sur Android.

C'est mon projet de **SAÉ 3.02 « Développer des applications communicantes »** (BUT Réseaux & Télécoms, 2e année, IUT Nancy-Brabois). L'idée : les vérifications que je fais en TP sur un PC, je les veux sur mon téléphone, avec un historique de chaque résultat.

> **État : tous les outils sont développés**, pas encore testés sur beaucoup de téléphones. Rendu de la SAÉ fin janvier 2027. L'avancement est suivi dans les [tickets](../../issues) et les [jalons](../../milestones).

## Ce que fait l'appli

**Les outils**

| Outil | On donne | On obtient |
|---|---|---|
| **Calculateur IP** | une adresse, ex. `192.168.10.37/26` | réseau, diffusion, plage de machines, nombre de machines, masque, découpage en sous-réseaux. Aussi en IPv6 (ex. `2001:db8::1/64`) : réseau, première et dernière adresse, formes courte et complète, type. Pour une IP publique : qui l'annonce, son numéro de réseau (AS) et son bloc. |
| **Site web** | une adresse, ex. `example.com` | note sur 6 des en-têtes de sécurité HTTPS (HSTS, CSP, nosniff, protection contre l'intégration, Referrer-Policy, Permissions-Policy) et logiciel du serveur. |
| **Wi-Fi** | rien, l'appli lit le téléphone | signal (dBm) avec un niveau, nom du réseau, borne, bande et canal, norme (Wi-Fi 4 à 7), débit du lien, IP, passerelle, DNS. |
| **Ping et ports** | une machine, ex. `example.com` | temps de réponse (connexion TCP : moyen, meilleur, pire, gigue, perte) et ports ouverts, fermés ou filtrés. |
| **Audit de domaine** | un nom, ex. `example.com` | adresses IPv4/IPv6, serveurs mail, SPF, DMARC, DNSSEC, expiration du certificat, avec une phrase simple pour chaque point manquant. En plus : registraire, date de création et d'expiration du domaine (RDAP). |
| **Antennes mobiles** | rien, l'appli lit le téléphone | 4G ou 5G, opérateur, RSRP, RSRQ, SINR avec un niveau (excellent à faible), identifiants de l'antenne, et sa position avec OpenCelliD (bouton pour l'ouvrir sur une carte). |
| **Failles connues (CVE)** | un équipement, ex. `Cisco IOS XE` | les 20 failles les plus récentes avec leur note de gravité (0 à 10) et leur date. |
| **Test de débit** | une taille de fichier (Mo) | Wi-Fi ou mobile, temps de réponse, gigue, vitesse de téléchargement. |

**Conversions et calculs** (formules des cours de télécoms du S3), avec des valeurs d'exemple modifiables :

| Calculateur | Cours |
|---|---|
| Décimal ↔ binaire ↔ hexadécimal | réseau |
| dB ↔ rapport linéaire, dBm ↔ mW ↔ W | R3.06 |
| Fréquence ↔ longueur d'onde (avec l'indice du milieu) | R3.06 |
| Temps de transfert d'un fichier | R3.07 |
| Capacité de Shannon | R3.07, R3.05 |
| Débit et valence (D = R·log2 M, Nyquist) | R3.05 |
| Entropie d'une source | R3.05 |
| Perte en espace libre (FSPL) | R3.06, R3.07 |
| Bilan de liaison radio : PIRE, puissance reçue, marge, portée max | R3.06 |
| Zone de Fresnel | R3.06 |
| Antenne parabolique : gain et ouverture | R3.06 |
| Bilan optique FTTH : fibre, connecteurs, soudures, splitter, marge, longueur max | R3.07 |

**Fiches hors ligne** : ports courants, masques /8 à /32, modèle OSI, codes HTTP, bandes 4G/5G en France, normes et bandes Wi-Fi.

**Pas fait exprès** : un scanner du réseau local. Depuis Android 10, une appli ne peut plus lire les adresses MAC des autres appareils, et beaucoup de réseaux (résidences, entreprises) isolent les appareils entre eux : l'outil ne marcherait presque nulle part.

Un drapeau en haut à droite passe l'appli du français à l'anglais. Sous le titre de chaque outil, les ressources du BUT R&T en lien (ex. « Cours : R1.02 · R2.01 ») ; un appui sur la barre donne leurs noms.

Chaque outil enregistre dans le même historique, pour comparer dans le temps ou entre deux endroits.

## L'installer

Avec [Obtainium](https://github.com/ImranR98/Obtainium), qui installe et met à jour les applis directement depuis GitHub :

1. Dans Obtainium : **Ajouter une appli**, coller `https://github.com/Zeid-Ibraheem/network-toolbox`, valider.
2. **Installer**. Obtainium propose ensuite chaque nouvelle version tout seul.

Si une version de test (installée par câble depuis Android Studio) est déjà sur le téléphone, la désinstaller d'abord : elle est signée avec une autre clé, Android refuse de mettre l'une par-dessus l'autre.

Ou à la main : télécharger le fichier `.apk` de la dernière [version publiée](https://github.com/Zeid-Ibraheem/network-toolbox/releases/latest).

Chaque version est construite et signée par GitHub, toujours avec la même clé : les mises à jour s'installent par-dessus sans perdre l'historique. Le fichier `SHA256SUMS.txt` de chaque version permet de vérifier l'APK.

## D'où viennent les données

Uniquement des services publics en HTTPS, pas de serveur à moi :

| Outil | Service | Clé |
|---|---|---|
| Calculateur IP | [RIPEstat](https://stat.ripe.net/docs/data-api) | aucune |
| Audit de domaine | [DNS over HTTPS de Google](https://developers.google.com/speed/public-dns/docs/doh/json) | aucune |
| Antennes mobiles | [OpenCelliD](https://wiki.opencellid.org/wiki/API) | gratuite, à taper dans les réglages |
| Failles (CVE) | [NVD](https://nvd.nist.gov/developers/vulnerabilities) | aucune |
| Test de débit | serveur de test de Cloudflare (`speed.cloudflare.com`) | aucune |

Détails, exemples de réponses et limites : [docs/api.md](docs/api.md).

## Comment c'est fait

Tout suit le cours de la SAÉ :

- Java, Android Studio, Android 7.0 minimum (minSdk 24)
- réseau : `HttpURLConnection` dans un thread d'arrière-plan (`ExecutorService` + `runOnUiThread`), JSON lu avec `org.json`
- données gardées : `SharedPreferences`
- listes (historique, calculs) : `RecyclerView`
- permission de localisation demandée à l'utilisateur pour lire l'antenne (Android l'exige)
- textes en anglais et en français (`values/` et `values-fr/`)
- code rangé en 4 dossiers : `ecrans/`, `outils/`, `reseau/`, `stockage/`
- formules en Java pur dans `outils/calculs/Formules`, testées sur PC (`./gradlew testDebugUnitTest`)

Pas de compte, pas de pistage. Les clés d'API se tapent dans l'appli, jamais dans ce dépôt.

## Publier une version

```
tools/release.sh patch       # 0.0.1 → 0.0.2 (minor : 0.0.1 → 0.1.0, major : → 1.0.0)
git push origin main v0.0.2  # la commande exacte est affichée par le script
```

GitHub lance alors `.github/workflows/release.yml` : tests, APK signé, vérification de la signature, puis publication dans les Releases (avec les notes du CHANGELOG).

## Le construire soi-même

Il faut le JDK 17 ou plus et le SDK Android (Android Studio installe les deux).

```
git clone https://github.com/Zeid-Ibraheem/network-toolbox.git
cd network-toolbox
./gradlew testDebugUnitTest assembleDebug
```

L'APK arrive dans `app/build/outputs/apk/debug/`. Ou bien : ouvrir le dossier dans Android Studio et cliquer sur Run.

## Documentation

- **[Rapport de la SAÉ 3.02](docs/rapport/rapport-sae302.pdf)** (PDF) — source : [rapport.md](docs/rapport/rapport.md), à reconstruire avec `bash docs/rapport/construire.sh`
- [Cahier des charges](docs/cahier-des-charges.md) : ce que l'appli doit faire, et comment elle respecte le sujet
- [Écrans](docs/ecrans.md) : chaque écran et comment on passe de l'un à l'autre
- [Architecture](docs/architecture.md) : les dossiers du code, le trajet d'une requête
- [API](docs/api.md) : chaque service, ce qu'on demande, ce qui revient
- [Planning](docs/planning.md) : semaine par semaine jusqu'au rendu
- [Sécurité](docs/SECURITY.md) et [Travailler à deux](CONTRIBUTING.md)

## Licence

MIT, voir [LICENSE](LICENSE).
