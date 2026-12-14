---
title: "Network Toolbox"
subtitle: "SAÉ 3.02 — Développer des applications communicantes"
author:
  - "IBRAHEEM Zeid"
  - "GUL Omed"
date: "BUT Réseaux & Télécommunications, 2e année, parcours ROM — IUT Nancy-Brabois — janvier 2027"
lang: fr-FR
documentclass: article
fontsize: 11pt
geometry: margin=2.3cm
toc: true
toc-depth: 2
numbersections: true
colorlinks: true
linkcolor: black
urlcolor: blue
header-includes: |
  ```{=latex}
  \usepackage{xcolor}
  \newcommand{\acompleter}[1]{\colorbox{yellow}{\parbox{\dimexpr\linewidth-2\fboxsep}{\textbf{À COMPLÉTER} : #1}}}
  ```
---

<!--
  Rapport de la SAÉ 3.02. Pour refaire le PDF : bash construire.sh
  La commande acompleter affiche un encadré jaune (partie à finir) ; construire.sh --final refuse s'il en reste.
-->

\newpage

# Introduction

Un technicien réseau ou télécom fait souvent les mêmes vérifications sur le terrain : calculer une plage d'adresses, savoir à qui appartient une adresse publique, vérifier qu'un domaine est bien configuré pour le courrier, mesurer la qualité du signal mobile. Aujourd'hui, il les fait sur un ordinateur portable, avec plusieurs outils différents.

**Network Toolbox** rassemble ces vérifications dans une seule application Android, utilisable sans ordinateur. Chaque résultat peut être enregistré, pour comparer plus tard ou entre deux lieux.

L'application est développée en Java avec Android Studio, comme demandé. Le code est public sur GitHub : <https://github.com/Zeid-Ibraheem/network-toolbox>.

# Présentation de l'application

## Les écrans

![Enchaînement des écrans. Chaque flèche est un `Intent`.](figures/ecrans.png){width=85%}

| Écran | Rôle |
|---|---|
| Accueil | Accès aux outils, aux calculs, à l'historique et aux réglages |
| Calculateur IP | Calculs sur une adresse IPv4, découpage en sous-réseaux, interrogation de RIPEstat |
| Audit de domaine | Vérification DNS d'un nom de domaine (adresses, courrier, sécurité) |
| Antennes mobiles | Mesure du signal 4G/5G et position de l'antenne |
| Failles connues | Failles (CVE) d'un équipement, base NVD |
| Test de débit | Temps de réponse, gigue, vitesse de téléchargement |
| Conversions et calculs | Liste des 12 calculateurs tirés des cours R3.05, R3.06, R3.07 |
| Calculateur | Écran commun : champs, calcul, enregistrement |
| Historique | Tous les résultats enregistrés, du plus récent au plus ancien |
| Résultat | Un résultat en détail, partageable ou supprimable |
| Réglages | Clé d'API, effacement de l'historique |

L'accueil propose un gros bouton par outil (calculateur IP, audit de domaine, antennes mobiles, failles connues, test de débit, conversions et calculs), puis l'historique et les réglages en bas de l'écran. Le style est sombre et sobre : la couleur ne sert qu'à signaler un résultat (vert, orange, rouge).

## Calculateur IP

L'utilisateur tape une adresse avec son préfixe (`192.168.10.37/26`) ou son masque (`192.168.10.37 255.255.255.192`). Les résultats s'affichent pendant la saisie, sans bouton à presser. Une saisie incorrecte est signalée sous le champ, avec la raison (adresse invalide, préfixe hors de 0 à 32, masque non continu).

Exemple avec `192.168.10.37/26` :

| Résultat | Valeur |
|---|---|
| Réseau | 192.168.10.0/26 |
| Diffusion | 192.168.10.63 |
| Première et dernière machine | 192.168.10.1 à 192.168.10.62 |
| Machines utilisables | 62 |
| Masque / masque inverse | 255.255.255.192 / 0.0.0.63 |
| Type | Privée (réseau local) |

Le type d'adresse suit le registre des adresses spéciales de l'IANA : privée, publique, bouclage, lien local, NAT d'opérateur (100.64.0.0/10), multidiffusion, réservée.

**Découpage en sous-réseaux.** On donne un nombre de sous-réseaux et un nombre minimal de machines par sous-réseau ; l'application choisit la plus petite taille qui convient. Par exemple, 4 sous-réseaux d'au moins 20 machines dans 192.168.1.0/24 donnent quatre /27 de 30 machines : .0, .32, .64 et .96.

**Services distants.** Deux boutons interrogent RIPEstat, le service du registre européen des adresses IP :

- **Mon IP** remplit le champ avec l'adresse publique du téléphone. Si l'opérateur fournit une adresse IPv6 (fréquent en 4G), l'application l'indique au lieu d'échouer.
- **Propriétaire** (adresses publiques seulement) affiche le bloc annoncé, le numéro de réseau (AS) et son détenteur. Par exemple, 193.50.0.1 appartient au bloc 193.48.0.0/14 du réseau AS2200 (Renater, le réseau de l'enseignement et de la recherche).

Les résultats sont affichés dans une police à chasse fixe, valeurs alignées, et le texte peut être sélectionné pour être copié.

## Audit de domaine

L'utilisateur tape un nom de domaine (une adresse web collée est nettoyée : `https://Exemple.fr/page` devient `exemple.fr`). L'application pose cinq questions DNS en HTTPS au service DNS over HTTPS de Google, lit le certificat du site, puis affiche une note sur 6 et une ligne par vérification, avec $\checkmark$ (bon), ! (à vérifier) ou $\times$ (problème) :

| Vérification | Bon | À vérifier ou problème |
|---|---|---|
| Adresses (A, AAAA) | au moins une adresse | aucune adresse |
| Serveurs mail (MX) | au moins un serveur | aucun : le domaine ne reçoit pas de courrier |
| SPF | un TXT `v=spf1` | absent : n'importe qui peut écrire au nom du domaine |
| DMARC | règle `reject` ou `quarantine` | `none` (faux courriers seulement signalés) ou absent |
| DNSSEC | réponse signée (champ `AD`) | non signée |
| Certificat HTTPS | plus de 30 jours | 30 jours ou moins, ou refusé par Android |

Les règles (nom valide, lecture du SPF et du DMARC, jours restants) sont dans une classe Java pure, `AnalyseDns`, testée sur ordinateur.

## Antennes mobiles

L'outil lit l'antenne à laquelle le téléphone est connecté, avec le `TelephonyManager` d'Android (hors du cours). Android l'autorise seulement si l'application a la permission de localisation : l'écran la demande à l'utilisateur la première fois, et explique quoi faire en cas de refus.

Résultat : génération (4G, 5G, ou 2G/3G), opérateur, pays et opérateur (MCC/MNC), zone (TAC), identifiant de cellule, canal, puis la qualité du signal : RSRP (puissance reçue), RSRQ et SINR. Le RSRP donne un niveau : excellent ($\geq$ −80 dBm), bon (−80 à −90), moyen (−90 à −100), faible (< −100).

Avec une clé OpenCelliD (tapée dans les réglages), l'application demande la position estimée de l'antenne et sa portée. Le bouton **Voir sur une carte** ouvre l'application de cartes du téléphone avec un intent implicite `geo:` (cours p. 37-38). L'application n'envoie jamais la position du téléphone : seulement les identifiants de l'antenne.

**Limite :** en France, la 5G est surtout « non autonome » (elle s'appuie sur la 4G) ; Android remonte alors souvent des valeurs 4G.

## Failles connues

L'utilisateur tape un équipement ou un logiciel (ex. `Cisco IOS XE`). La base NVD rend les failles de la plus ancienne à la plus récente : une première requête lit seulement le total, la seconde demande les 20 dernières. Chaque faille affiche son identifiant (CVE), sa note CVSS de 0 à 10, sa gravité (faible, moyenne, haute, critique) et une description courte.

## Test de débit

Cinq petites requêtes chronométrées donnent le temps de réponse (meilleur et moyen) et la gigue, c'est-à-dire l'écart moyen entre deux mesures, important pour la voix et la vidéo. Puis un fichier de test de taille connue (10 Mo par défaut) est téléchargé et chronométré : vitesse = octets × 8 / durée. L'écran indique aussi si le téléphone est en Wi-Fi ou en données mobiles.

**Limites :** c'est la vitesse entre le téléphone et ce serveur de test, pas « Internet » en général ; l'envoi (sens montant) n'est pas mesuré ; en 4G, le fichier compte dans le forfait.

## Conversions et calculs

Douze calculateurs reprennent les formules des cours de télécoms du semestre 3 : R3.05 (transmissions numériques), R3.06 (propagation et antennes) et R3.07 (réseaux d'accès). Ils servent à vérifier un TD ou à dimensionner une liaison sur le terrain.

| Calculateur | Formule principale | Cours |
|---|---|---|
| dB $\leftrightarrow$ rapport, dBm $\leftrightarrow$ mW | $x = 10^{dB/10}$, $P_{dBm} = 10\log P_{mW}$ | R3.06 |
| Fréquence $\leftrightarrow$ longueur d'onde | $\lambda = c / (n f)$ | R3.06 |
| Temps de transfert | $t = 8 \times \text{taille} / D$ | R3.07 |
| Capacité de Shannon | $C = B \log_2(1 + SNR)$ | R3.07, R3.05 |
| Débit et valence | $D = R \log_2 M$, $R_{max} = 2B$ | R3.05 |
| Entropie | $H = -\sum p \log_2 p$ | R3.05 |
| Perte en espace libre | $A = 20 \log(4 \pi d / \lambda)$ | R3.06, R3.07 |
| Bilan de liaison radio | $P_r = PIRE - A + G_r - L_r$ | R3.06 |
| Zone de Fresnel | $r = \sqrt{\lambda d_1 d_2 / (d_1 + d_2)}$ | R3.06 |
| Antenne parabolique | $G = 10 \log(\eta (\pi D / \lambda)^2)$ | R3.06 |
| Bilan optique FTTH | $P_{tx} - S_{rx} \geq \alpha L + \text{connecteurs} + \text{soudures} + 10 \log N + \text{marge}$ | R3.07 |

**Un seul écran pour les douze.** La liste est une `RecyclerView` ; un clic ouvre `CalculActivity` en lui passant seulement l'identifiant du calculateur dans l'Intent (cours p. 39). L'écran affiche les champs de ce calculateur (jusqu'à dix) et cache les autres. Ajouter un calculateur revient à ajouter une entrée dans la liste `Calculateurs`, sans nouvel écran.

**Formules testées.** Les formules sont dans une classe Java pure (`Formules`), vérifiée par des tests unitaires avec des valeurs calculées à la main (par exemple : 2,4 GHz à 1 km donne 100,05 dB de perte en espace libre).

Exemple, bilan optique avec les valeurs proposées (3 dBm, −28 dBm, 10 km à 0,35 dB/km, 4 connecteurs à 0,5 dB, 6 soudures à 0,1 dB, splitter 1:32, marge 3 dB) : budget 31 dB, pertes 21,15 dB, il reste 6,85 dB après la marge, la liaison passe, et la longueur maximale est d'environ 29,6 km.

## Historique et réglages

Chaque résultat peut être enregistré. L'historique est une `RecyclerView` (cours p. 31-35) qui les affiche du plus récent au plus ancien ; un appui ouvre le détail, un appui long propose la suppression. Le détail peut être partagé en texte vers n'importe quelle application (messagerie, mail, notes) grâce à un intent implicite `ACTION_SEND` (cours p. 37-38).

Les réglages contiennent la clé de l'API OpenCelliD et l'effacement de tout l'historique, avec une boîte de confirmation (`AlertDialog`, cours p. 49).

# Respect du cahier des charges

| Contrainte du sujet | Ce qui est fait | Où dans le code |
|---|---|---|
| Au moins 3 activités (cours p. 13) | 11 activités | `ecrans/`, `ecrans/calculs/` |
| Transmission d'information par Intent (p. 36-41) | L'historique ouvre le résultat, et la liste des calculs ouvre un calculateur, en passant seulement un identifiant (`putExtra`) | `HistoriqueActivity`, `ResultatActivity`, `CalculsActivity`, `CalculActivity` |
| Organisation en ConstraintLayout (p. 29) | Tous les écrans | `res/layout/` |
| Multilingue, au moins fr/en (p. 24-25) | Tous les textes en anglais et en français | `res/values/`, `res/values-fr/` |
| Échanges avec un service distant en HTTPS (p. 43-46) | RIPEstat, DNS over HTTPS, OpenCelliD, NVD, Cloudflare | `reseau/Reseau`, `outils/` |
| Données conservées après fermeture (p. 47-48) | Historique et réglages en SharedPreferences | `stockage/` |
| Archive sans clé ni mot de passe | La clé OpenCelliD se saisit dans l'application ; vérifications automatiques avant chaque publication | `stockage/Reglages`, `scripts/` |

# Architecture

![Les quatre dossiers du code. Un écran appelle les autres ; eux ne connaissent aucun écran.](figures/architecture.png){width=80%}

Le code est rangé en quatre dossiers :

- **`ecrans/`** : les activités. Elles affichent et réagissent aux clics (listeners, cours p. 30), mais ne construisent aucune adresse web et ne lisent aucun JSON.
- **`outils/`** : les calculs de chaque outil. Le calcul IP (`AdresseIpv4`) est du Java pur, sans classe Android : il se teste sur un ordinateur.
- **`reseau/`** : le seul endroit qui parle au réseau (`Reseau.telecharger`).
- **`stockage/`** : le seul endroit qui lit et écrit les données.

Ajouter un outil revient à ajouter un écran dans `ecrans/` et un dossier dans `outils/`, sans toucher au reste.

# Communication avec les services distants

## Les trois règles du réseau (cours p. 43)

1. **Permission** : `INTERNET` est déclarée dans le manifeste.
2. **Thread** : jamais de réseau dans le thread principal, sinon Android lève `NetworkOnMainThreadException`. Chaque activité a un `ExecutorService` ; la requête part dans ce thread d'arrière-plan, et le résultat revient à l'écran avec `runOnUiThread` (cours p. 45). Avant d'afficher, on vérifie `isDestroyed()` : l'activité a pu disparaître pendant la requête (rotation, retour).
3. **HTTPS** : `Reseau.telecharger` refuse toute adresse en `http://`.

La requête elle-même suit le cours (p. 44) : `HttpURLConnection`, délais de 5 secondes, lecture ligne par ligne avec un `BufferedReader`. En plus : réponse limitée à 1 Mo, et chaque erreur devient une phrase simple (pas de connexion, service trop lent, erreur du service, réponse inattendue). L'application ne plante pas.

## Exemple : propriétaire d'une adresse

Requête envoyée :

```
GET https://stat.ripe.net/data/prefix-overview/data.json?resource=193.50.0.1
```

Champs lus dans la réponse JSON :

| Champ | Sens |
|---|---|
| `status` | `"ok"` si la requête a réussi |
| `data.announced` | `true` si le bloc est visible sur Internet |
| `data.resource` | le bloc annoncé |
| `data.asns[0].asn`, `data.asns[0].holder` | numéro de réseau et détenteur |
| `data.block.desc` | l'attribution du registre |

Le JSON est lu avec `org.json` (`JSONObject`, `JSONArray`, cours p. 46). Toute réponse qui ne respecte pas ce format est traitée comme « réponse inattendue » : l'application n'affiche rien de faux et ne plante pas. Les textes reçus sont aussi nettoyés (caractères de contrôle retirés, longueur limitée) avant d'être affichés.

Tous les outils suivent ce même chemin : `Reseau.telecharger` pour la requête, une classe de `outils/` pour lire le JSON. Autres requêtes :

```
GET https://dns.google/resolve?name=_dmarc.exemple.fr&type=16
GET https://opencellid.org/cell/get?key=CLE&mcc=208&mnc=1&lac=TAC&cellid=CI&radio=LTE&format=json
GET https://services.nvd.nist.gov/rest/json/cves/2.0?keywordSearch=Cisco%20IOS%20XE&startIndex=80&resultsPerPage=20
GET https://speed.cloudflare.com/__down?bytes=10000000
```

La clé OpenCelliD est tapée dans les réglages de l'application : elle n'apparaît ni dans le code ni dans l'archive rendue.

# Données conservées

Comme dans le cours (p. 47-48), l'historique est une liste convertie en JSON et rangée dans les `SharedPreferences` (fichier `historique`, clé `resultats`, `MODE_PRIVATE`). Un résultat :

```json
{
  "id": "identifiant unique",
  "outil": "ip",
  "date": 1767700000000,
  "saisie": "192.168.10.37/26",
  "resume": "192.168.10.0/26 · 62 machines",
  "lignes": [ { "nom": "Réseau", "valeur": "192.168.10.0/26" } ]
}
```

- La liste est réécrite à chaque modification (`edit()` puis `apply()`).
- `lignes` est un tableau, pour garder l'ordre d'affichage.
- L'historique est limité à 500 résultats ; les plus anciens sont retirés.
- Une liste illisible (fichier abîmé) est ignorée au lieu de faire planter l'application.

Les réglages (clé d'API) sont dans un autre fichier de SharedPreferences, `reglages`, privé à l'application.

**Rotation de l'écran** (cours p. 15 et 22) : elle détruit puis recrée l'activité. Les résultats enregistrés sont dans les SharedPreferences ; le texte d'un découpage en cours est gardé dans le `Bundle` (`onSaveInstanceState`).

# Multilingue

Comme dans le cours (p. 24-25), tous les textes sont dans `res/values/strings.xml` (anglais, langue par défaut) et `res/values-fr/strings.xml` (français). Android choisit selon la langue du téléphone. Aucun texte n'est écrit en dur dans le code Java : il utilise toujours `getString(R.string...)` (cours p. 19).

Les phrases qui contiennent des valeurs utilisent des paramètres (`%1$s`, `%2$d`), pour que chaque langue place les valeurs où elle veut.

# Tests et vérifications

**Tests automatiques.** 24 tests unitaires (JUnit). Le calcul IP en a 9 : cas classiques, /31 et /32, /0, masque écrit en entier, types d'adresse aux limites des plages, saisies refusées, découpages possibles et impossibles. Les formules de télécoms en ont 6 : décibels, longueur d'onde, débits, entropie, propagation, fibre, avec des valeurs calculées à la main et des valeurs impossibles qui doivent être refusées. Les 9 autres couvrent l'audit de domaine (nom, SPF, DMARC, certificat), le niveau du signal, la gravité des failles et les calculs du test de débit.

**Intégration continue.** À chaque envoi sur GitHub, GitHub Actions lance les tests, l'analyse Android Lint et la construction de l'application.

**Avant chaque commit**, des vérifications automatiques bloquent toute clé, tout mot de passe ou toute adresse personnelle.

**Tests manuels à faire sur téléphone** avant le rendu :

| Cas | Résultat attendu |
|---|---|
| Calcul avec préfixe puis avec masque | Mêmes résultats |
| Saisie incorrecte | Message sous le champ, pas de plantage |
| Mon IP en Wi-Fi puis en 4G | Adresse affichée, ou message IPv6 |
| Mode avion puis Mon IP | « Pas de connexion. » |
| Enregistrer, fermer l'application, redémarrer le téléphone | Résultat toujours dans l'historique |
| Téléphone en anglais puis en français | Tous les écrans changent |
| Rotation de l'écran pendant un calcul | Rien n'est perdu |
| Bilan optique avec les valeurs d'un TD | Même résultat que le corrigé |
| Audit de univ-lorraine.fr | Mêmes adresses et MX que `dig` sur un PC |
| Antennes : refuser puis accepter la localisation | Message clair, puis la mesure |
| Antennes : sans clé OpenCelliD | Signal affiché, position renvoie aux réglages |
| Test de débit en Wi-Fi puis en 4G | Type de connexion et vitesse cohérents |

# Organisation du travail

Le projet est réalisé en binôme par IBRAHEEM Zeid et GUL Omed.

Le projet est suivi sur GitHub : une étape du planning correspond à un ticket, et les tickets sont regroupés en deux jalons (version 0.1.0 pour le rendu de janvier, 0.2.0 pour la suite). Chaque modification passe par un commit décrit en une phrase.

# Difficultés, choix et limites

- **Données des antennes.** L'idée de départ était d'utiliser les données ouvertes de l'ANFR (Agence nationale des fréquences). Elles ne sont publiées que sous forme d'un fichier ZIP hebdomadaire d'environ 20 Mo, sans service d'interrogation. Nous avons choisi OpenCelliD, qui répond à des requêtes HTTPS, au prix d'une clé gratuite à saisir.
- **IPv6.** Le calculateur ne gère que l'IPv4. Comme beaucoup d'opérateurs mobiles fournissent de l'IPv6, « Mon IP » le détecte et l'explique.
- **Stockage.** Les SharedPreferences suffisent pour quelques centaines de résultats. Au-delà, une vraie base de données (Room) serait préférable. Le changement resterait dans `stockage/` (Room est hors du cours, p. 51).

- **Vérifications avant publication.** Le dépôt public refuse automatiquement tout commit contenant une clé, un mot de passe ou une adresse personnelle. Un test du calculateur utilisait une adresse de la plage 100.64.0.0/10, aussi utilisée par les VPN : le commit a été bloqué. Le test vérifie maintenant les bords de la plage, écrits en nombres, ce qui est d'ailleurs un meilleur test.
- **Construction de l'application.** Les fichiers du lanceur Gradle (`gradlew`, `gradle-wrapper.jar`) étaient ignorés par une règle Git héritée d'un autre projet. Ils sont maintenant ajoutés au dépôt, comme le veut Gradle, et leur authenticité est vérifiée sur GitHub à chaque envoi.
- **Lire l'antenne.** Android ne donne l'antenne utilisée qu'avec la permission de localisation, demandée pendant l'utilisation (hors du cours). Les fonctions changent aussi selon la version d'Android (5G seulement depuis Android 10) : le code teste la version avant de les appeler.
- **Rester dans le cours.** Une première version utilisait des outils hors du cours (`ListView`, `Handler`, choix de la langue dans l'application). Le code a été réécrit avec ce que montre le cours : `RecyclerView`, `ExecutorService` et `runOnUiThread`, langue choisie par Android.

# Bilan et perspectives

**Ce qui est fait :** les six outils (calculateur IP, audit de domaine, antennes mobiles, failles connues, test de débit, douze conversions et calculs), l'historique, le partage et les réglages, en anglais et en français. Toutes les contraintes du sujet sont respectées : 11 activités, Intents, ConstraintLayout, deux langues, échanges HTTPS avec cinq services, données conservées.

**Ce qui reste :** les tests sur téléphone listés plus haut. Un scanner du réseau local a été écarté exprès : depuis Android 10, une application ne peut plus lire les adresses MAC des autres appareils, et beaucoup de réseaux isolent les appareils entre eux.

**Ce que le projet apporte :** relier le développement Android aux cours de réseau et de télécoms. Les calculs de sous-réseaux, les bilans de liaison et les bilans optiques deviennent des outils qu'on peut réutiliser en TD et sur le terrain.

Suites possibles : mesurer la vitesse d'envoi, envoyer ses mesures d'antennes à OpenCelliD (en option).

\newpage

# Annexe : outils et sources

**Outils :** Android Studio, Java 17, Gradle, Git et GitHub, GitHub Actions.

**Aides utilisées :** le support de cours de la SAÉ 3.02, la documentation Android, la documentation des services interrogés, et un assistant d'intelligence artificielle (Claude, d'Anthropic) pour aider à écrire et relire le code, les tests et la documentation. Tout le code est relu, compris et testé par le binôme.

**Documentation des services utilisés :**

- RIPEstat Data API : <https://stat.ripe.net/docs/data-api>
- Google Public DNS over HTTPS : <https://developers.google.com/speed/public-dns/docs/doh/json>
- OpenCelliD API : <https://wiki.opencellid.org/wiki/API>
- Registre IANA des adresses IPv4 spéciales : <https://www.iana.org/assignments/iana-ipv4-special-registry/>

**Cours utilisés :** SAÉ 3.02 (développement Android) ; R3.05 Chaînes de transmissions numériques ; R3.06 Fibres optiques et propagation ; R3.07 Réseaux d'accès.
