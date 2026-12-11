# Network Toolbox

Une boîte à outils réseau et télécom dans la poche, sur Android.

C'est mon projet de **SAÉ 3.02 « Développer des applications communicantes »** (BUT Réseaux & Télécoms, 2e année, IUT Nancy-Brabois). L'idée : les vérifications que je fais en TP sur un PC, je les veux sur mon téléphone, avec un historique de chaque résultat.

> **État : en cours.** Le squelette, le calculateur IP et les conversions et calculs sont faits ; l'audit de domaine et les antennes sont encore des écrans vides. Rendu prévu fin janvier 2027. L'avancement est suivi dans les [tickets](../../issues) et les [jalons](../../milestones).

## Ce que fait l'appli

**Version 0.1.0 (janvier 2027)**

| Outil | On donne | On obtient |
|---|---|---|
| **Calculateur IP** | une adresse, ex. `192.168.10.37/26` | réseau, diffusion, plage de machines, nombre de machines, masque, découpage en sous-réseaux. Pour une IP publique : qui l'annonce, son numéro de réseau (AS) et son bloc. |
| **Audit de domaine** | un nom, ex. `example.com` | adresses IPv4/IPv6, serveurs mail, SPF, DMARC, DNSSEC, expiration du certificat, avec une phrase simple pour chaque point manquant. |
| **Antennes mobiles** | rien, l'appli lit le téléphone | type de réseau, opérateur, force et qualité du signal, position de l'antenne et des antennes autour. Chaque mesure est gardée avec l'heure et le lieu. |

**Conversions et calculs** (formules des cours de télécoms du S3), avec des valeurs d'exemple modifiables :

| Calculateur | Cours |
|---|---|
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

**Plus tard** : failles connues d'un équipement (CVE), test de débit, scanner du réseau local.

Chaque outil enregistre dans le même historique, pour comparer dans le temps ou entre deux endroits.

## D'où viennent les données

Uniquement des services publics en HTTPS, pas de serveur à moi :

| Outil | Service | Clé |
|---|---|---|
| Calculateur IP | [RIPEstat](https://stat.ripe.net/docs/data-api) | aucune |
| Audit de domaine | [DNS over HTTPS de Google](https://developers.google.com/speed/public-dns/docs/doh/json) | aucune |
| Antennes mobiles | [OpenCelliD](https://wiki.opencellid.org/wiki/API) | gratuite, à taper dans les réglages |
| Failles (CVE) | [NVD](https://nvd.nist.gov/developers/vulnerabilities) | optionnelle |

Détails, exemples de réponses et limites : [docs/api.md](docs/api.md).

## Comment c'est fait

Tout suit le cours de la SAÉ :

- Java, Android Studio, Android 7.0 minimum (minSdk 24)
- réseau : `HttpURLConnection` dans un thread d'arrière-plan (`ExecutorService` + `runOnUiThread`), JSON lu avec `org.json`
- données gardées : `SharedPreferences`
- liste de l'historique : `RecyclerView`
- textes en anglais et en français (`values/` et `values-fr/`)
- code rangé en 4 dossiers : `ecrans/`, `outils/`, `reseau/`, `stockage/`
- formules en Java pur dans `outils/calculs/Formules`, testées sur PC (`./gradlew testDebugUnitTest`)

Pas de compte, pas de pistage. Les clés d'API se tapent dans l'appli, jamais dans ce dépôt.

## Le construire soi-même

Il faut le JDK 17 ou plus et le SDK Android (Android Studio installe les deux).

```
git clone https://github.com/Zeid-Ibraheem/network-toolbox.git
cd network-toolbox
./gradlew testDebugUnitTest assembleDebug
```

L'APK arrive dans `app/build/outputs/apk/debug/`. Ou bien : ouvrir le dossier dans Android Studio et cliquer sur Run.

## Documentation

- [Cahier des charges](docs/cahier-des-charges.md) : ce que l'appli doit faire, et comment elle respecte le sujet
- [Écrans](docs/ecrans.md) : chaque écran et comment on passe de l'un à l'autre
- [Architecture](docs/architecture.md) : les dossiers du code, le trajet d'une requête
- [API](docs/api.md) : chaque service, ce qu'on demande, ce qui revient
- [Planning](docs/planning.md) : semaine par semaine jusqu'au rendu
- [Sécurité](docs/SECURITY.md) et [Travailler à deux](CONTRIBUTING.md)

## Licence

MIT, voir [LICENSE](LICENSE).
