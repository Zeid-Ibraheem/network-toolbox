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

Pour cette SAÉ, il fallait faire une application Android en Java qui échange avec un service distant en HTTPS. Plutôt que de prendre un sujet classique (météo, liste de films), nous avons voulu faire une application qui nous serve vraiment en R&T.

En TP et en stage, on refait souvent les mêmes petites vérifications : calculer une plage d'adresses, savoir à qui appartient une IP publique, regarder si un domaine a bien ses enregistrements pour le mail, voir sur quelle antenne on capte. À chaque fois on ouvre un outil différent sur le PC. L'idée de **Network Toolbox** est de tout regrouper dans le téléphone.

Au départ on avait plusieurs idées séparées (calculateur IP, audit DNS, antennes 4G/5G, recherche de failles, test de débit). On s'est rendu compte qu'elles marchaient toutes pareil : une saisie, une requête ou un calcul, un résultat qu'on veut garder. Donc on les a mises dans la même appli, avec un historique commun.

Le code est sur GitHub : <https://github.com/Zeid-Ibraheem/network-toolbox>.

# Présentation de l'application

## Les écrans

![Enchaînement des écrans (chaque flèche est un `Intent`).](figures/ecrans.png){width=85%}

| Écran | À quoi il sert |
|---|---|
| Accueil | Accès aux outils, à l'historique et aux réglages |
| Calculateur IP | Calculs sur une adresse IPv4 ou IPv6, découpage, RIPEstat |
| Audit de domaine | Vérifications DNS d'un nom de domaine |
| Wi-Fi | Le Wi-Fi actuel : signal, canal, norme, IP, passerelle, DNS |
| Antennes mobiles | Signal 4G/5G et position de l'antenne |
| Ping et ports | Temps de réponse (TCP) et ports ouverts d'une machine |
| Failles connues | Failles (CVE) d'un équipement, base NVD |
| Test de débit | Temps de réponse, gigue, vitesse |
| Conversions et calculs | Liste des 13 calculateurs (R3.05, R3.06, R3.07, bases) |
| Calculateur | Écran commun aux 13 calculateurs |
| Fiches | Liste des fiches de révision hors ligne |
| Fiche | Une fiche : ports, masques, OSI, codes HTTP, bandes 4G/5G, Wi-Fi |
| Historique | Les résultats enregistrés |
| Résultat | Un résultat en détail, à partager ou supprimer |
| Réglages | Clé OpenCelliD, effacer l'historique |

Le fond est noir, et chaque outil a sa couleur sur l'accueil. Notre première version était toute grise et peu lisible, alors on a mis les résultats dans des blocs : l'info la plus importante (le réseau, la note du domaine, le signal, le débit) est écrite en gros et en couleur, les autres valeurs en gras dessous. Le vert veut dire bon, l'orange à vérifier et le rouge problème. Toute cette mise en forme est dans une seule classe, `Bloc`, avec des « spans » (des morceaux de texte avec un style).

## Calculateur IP

C'est le premier outil qu'on a fait, parce que c'est celui qu'on utilise le plus en cours. On tape une adresse avec son préfixe (`192.168.10.37/26`) ou avec son masque (`192.168.10.37 255.255.255.192`), et le résultat s'affiche directement pendant la frappe. Si la saisie est fausse, un message sous le champ dit pourquoi (adresse invalide, préfixe pas entre 0 et 32, masque pas continu).

Avec `192.168.10.37/26` on obtient :

| Résultat | Valeur |
|---|---|
| Réseau | 192.168.10.0/26 |
| Diffusion | 192.168.10.63 |
| Machines | 192.168.10.1 à 192.168.10.62 (62) |
| Masque / masque inverse | 255.255.255.192 / 0.0.0.63 |
| Type | Privée |

Pour le type d'adresse on a repris le registre de l'IANA : privée, publique, bouclage, lien local, NAT d'opérateur (100.64.0.0/10), multidiffusion, réservée.

Il y a aussi le découpage en sous-réseaux, comme dans les exercices : on donne le nombre de sous-réseaux et le nombre de machines minimum, et l'appli prend la plus petite taille qui suffit. Par exemple 4 sous-réseaux d'au moins 20 machines dans 192.168.1.0/24, ça donne quatre /27 de 30 machines (.0, .32, .64, .96).

Deux boutons utilisent RIPEstat, le service du registre européen des adresses IP. « Mon IP » remplit le champ avec l'adresse publique du téléphone. En 4G l'opérateur donne souvent de l'IPv6 : dans ce cas l'appli le dit au lieu d'afficher une erreur. « Propriétaire » affiche le bloc, le numéro d'AS et à qui il appartient. Par exemple 193.50.0.1 est dans 193.48.0.0/14, AS2200, c'est-à-dire Renater.

Depuis la version 0.0.4, le calculateur accepte aussi l'IPv6 (dès qu'il y a un « : » dans la saisie). Une adresse IPv6 fait 128 bits, trop pour un `long` Java (64 bits), donc la classe `AdresseIpv6` utilise un `BigInteger`. Elle donne le réseau, la première et la dernière adresse, le nombre d'adresses (2^64 pour un /64), combien de /64 tiennent dans le préfixe, la forme complète et la forme courte (la plus longue suite de zéros devient « :: »). Il n'y a pas de découpage en IPv6 : un réseau local y est toujours un /64. « Mon IP » remplit maintenant le champ aussi quand l'opérateur donne de l'IPv6.

## Audit de domaine

On tape un nom de domaine (si on colle une adresse web entière comme `https://Exemple.fr/page`, l'appli garde juste `exemple.fr`). L'appli fait cinq requêtes DNS en HTTPS avec le service DNS over HTTPS de Google, regarde le certificat du site, puis donne une note sur 6 :

| Vérification | Bon | Pas bon |
|---|---|---|
| Adresses (A, AAAA) | au moins une | aucune |
| Mail (MX) | au moins un serveur | aucun, le domaine ne reçoit pas de mail |
| SPF | un TXT `v=spf1` | absent, n'importe qui peut envoyer au nom du domaine |
| DMARC | `reject` ou `quarantine` | `none` ou absent |
| DNSSEC | réponse signée (champ `AD`) | pas signée |
| Certificat | plus de 30 jours | 30 jours ou moins, ou refusé |

On a mis toutes les règles dans une classe Java à part, `AnalyseDns`, sans rien d'Android dedans. Ça nous permet de la tester sur le PC sans lancer l'émulateur.

## Antennes mobiles

Cet outil lit l'antenne sur laquelle le téléphone est connecté avec le `TelephonyManager` (pas vu en cours). Android ne donne ces infos que si l'appli a la permission de localisation, donc l'écran la demande la première fois et explique quoi faire si on refuse.

On affiche la génération (2G/3G, 4G ou 5G), l'opérateur, le MCC/MNC, le TAC, l'identifiant de cellule, le canal, et la qualité du signal (RSRP, RSRQ, SINR). Pour le RSRP on a mis des niveaux simples : excellent au-dessus de −80 dBm, bon jusqu'à −90, moyen jusqu'à −100, faible en dessous.

Si on met une clé OpenCelliD dans les réglages, l'appli demande la position estimée de l'antenne. Le bouton « Voir sur une carte » ouvre Google Maps dans le navigateur avec un intent implicite (cours p. 37-38). Au début on utilisait une adresse `geo:`, qui ouvre l'appli de cartes du téléphone, mais on préférait Google Maps dans le navigateur, qui marche pareil sur tous les téléphones. On envoie seulement les identifiants de l'antenne, jamais la position du téléphone.

Une limite qu'on a découverte en cherchant : en France la 5G est surtout « non autonome », elle s'appuie sur la 4G. Du coup Android remonte souvent des valeurs 4G même quand le téléphone affiche 5G.

## Wi-Fi

Cet outil lit le Wi-Fi auquel le téléphone est connecté, sans Internet : le signal (RSSI) en gros et en couleur, le nom du réseau, la borne (BSSID), la bande et le canal, la norme (Wi-Fi 4 à 7), le débit du lien, les adresses IPv4 et IPv6, la passerelle et les serveurs DNS. Tout vient d'Android (`WifiManager` et `ConnectivityManager`, hors cours). Le canal est calculé à partir de la fréquence (2437 MHz donne le canal 6) dans une classe Java à part, testée. Comme pour les antennes, Android ne donne le nom du réseau qu'avec la permission de localisation ; sans elle, on affiche le reste.

## Ping et ports

Le vrai ping (ICMP) demande des droits qu'une appli n'a pas. On chronomètre donc l'ouverture d'une connexion TCP (la poignée de main SYN, SYN-ACK), cinq fois, avec la classe `Socket` de Java : on obtient le temps moyen, le meilleur, le pire, la gigue et la perte. Le test de ports essaie une liste de ports (12 courants par défaut, 50 au maximum) : connexion acceptée = ouvert, refusée = fermé, pas de réponse = filtré par un pare-feu. L'écran rappelle de ne tester que ses propres machines.

## Failles connues

On tape un équipement ou un logiciel, par exemple `Cisco IOS XE`, et l'appli cherche dans la base NVD. Un détail nous a posé problème : NVD renvoie les failles de la plus ancienne à la plus récente. Pour avoir les dernières, on fait d'abord une requête pour connaître le total, puis une deuxième qui demande les 20 dernières. Pour chaque faille on affiche le numéro CVE, la note CVSS sur 10, la gravité et une description courte.

## Test de débit

L'appli fait cinq petites requêtes chronométrées pour le temps de réponse et la gigue (l'écart entre deux mesures, ce qui compte pour la voix et la vidéo). Ensuite elle télécharge un fichier de taille connue (10 Mo par défaut) et calcule la vitesse avec octets × 8 / durée.

Ce n'est pas aussi complet qu'un vrai speedtest : on mesure seulement entre le téléphone et ce serveur, pas l'envoi, et en 4G ça consomme le forfait. On l'a écrit dans l'écran pour que ce soit clair.

## Conversions et calculs

On a ajouté douze calculateurs avec les formules de nos cours du semestre 3 (R3.05, R3.06, R3.07). L'idée est de pouvoir vérifier un résultat de TD rapidement.

| Calculateur | Formule | Cours |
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

Au début on pensait faire un écran par calculateur, mais ça faisait douze activités presque identiques. On a fait un seul écran, `CalculActivity` : la liste (une `RecyclerView`) lui passe juste le numéro du calculateur dans l'Intent (cours p. 39), et l'écran affiche les bons champs et cache les autres. Pour ajouter un calculateur, il suffit d'ajouter une entrée dans `Calculateurs`.

Les formules sont dans une classe à part, `Formules`, et on les a vérifiées avec des valeurs calculées à la main. Par exemple 2,4 GHz à 1 km donne bien 100,05 dB de perte en espace libre. Pour le bilan optique avec les valeurs par défaut (3 dBm, −28 dBm, 10 km à 0,35 dB/km, 4 connecteurs à 0,5 dB, 6 soudures à 0,1 dB, coupleur 1:32, marge 3 dB), on trouve 31 dB de budget pour 21,15 dB de pertes : il reste 6,85 dB après la marge, et la longueur max est d'environ 29,6 km.

Le premier calculateur de la liste convertit entre décimal, binaire (groupé par 8 bits) et hexadécimal, ce qui sert tout le temps en réseau.

## Fiches

Six fiches de révision marchent sans Internet : ports courants, masques de /8 à /32, modèle OSI, codes HTTP, bandes 4G/5G utilisées en France et normes Wi-Fi. Le contenu est dans `strings.xml` sous forme de tableaux (`string-array`), donc traduit comme le reste. La fiche des masques n'est pas écrite à la main : elle est calculée avec la classe `AdresseIpv4`.

## Historique et réglages

Tous les outils ont un bouton pour enregistrer le résultat. L'historique est une `RecyclerView` (cours p. 31-35), du plus récent au plus ancien. Un appui ouvre le détail, un appui long propose de supprimer. Depuis le détail, on peut partager le résultat en texte (mail, messagerie, notes) avec un intent implicite `ACTION_SEND` (cours p. 37-38).

Dans les réglages il y a la clé OpenCelliD et un bouton pour tout effacer, avec une boîte de confirmation (`AlertDialog`, cours p. 49).

# Respect du cahier des charges

| Demandé dans le sujet | Ce qu'on a fait | Où |
|---|---|---|
| Au moins 3 activités (cours p. 13) | 15 activités | `ecrans/`, `ecrans/calculs/` |
| Passer des données par Intent (p. 36-41) | L'historique ouvre un résultat, la liste ouvre un calculateur, avec `putExtra` | `HistoriqueActivity`, `ResultatActivity`, `CalculsActivity`, `CalculActivity` |
| ConstraintLayout (p. 29) | Sur tous les écrans | `res/layout/` |
| Au moins français et anglais (p. 24-25) | Tous les textes dans les deux langues | `res/values/`, `res/values-fr/` |
| Service distant en HTTPS (p. 43-46) | RIPEstat, DNS over HTTPS, OpenCelliD, NVD, Cloudflare | `reseau/Reseau`, `outils/` |
| Données gardées après fermeture (p. 47-48) | Historique et réglages en SharedPreferences | `stockage/` |
| Archive sans clé ni mot de passe | La clé OpenCelliD se tape dans l'appli | `stockage/Reglages` |

# Architecture

![Les quatre dossiers du code.](figures/architecture.png){width=80%}

On a rangé le code en quatre dossiers pour ne pas tout mélanger :

- `ecrans/` contient les activités. Elles affichent et gèrent les clics (cours p. 30), mais ne font ni requête ni lecture de JSON.
- `outils/` contient les calculs de chaque outil, en Java simple, donc testables sur le PC.
- `reseau/` est le seul endroit qui fait des requêtes (`Reseau.telecharger`).
- `stockage/` est le seul endroit qui lit et écrit les données.

L'avantage, c'est que pour ajouter un outil on ajoute un écran et un dossier dans `outils/` sans toucher au reste.

# Communication avec les services distants

On a suivi les trois règles du cours (p. 43). La permission `INTERNET` est dans le manifeste. Le réseau ne se fait jamais dans le thread principal, sinon Android lève `NetworkOnMainThreadException` : chaque activité a un `ExecutorService`, la requête part en arrière-plan et le résultat revient à l'écran avec `runOnUiThread` (p. 45). Et `Reseau.telecharger` refuse les adresses en `http://`.

Une erreur qu'on a eue : si on tournait l'écran ou faisait retour pendant une requête, le résultat arrivait sur une activité qui n'existait plus. Maintenant on vérifie `isDestroyed()` avant d'afficher.

La requête est faite comme dans le cours (p. 44) avec `HttpURLConnection`, 5 secondes de délai et un `BufferedReader`. On a juste ajouté une limite de 1 Mo pour la réponse, et chaque erreur est transformée en phrase simple (pas de connexion, service trop lent, erreur du service, réponse inattendue) pour que l'appli ne plante jamais.

Par exemple, pour le propriétaire d'une adresse :

```
GET https://stat.ripe.net/data/prefix-overview/data.json?resource=193.50.0.1
```

| Champ lu | Sens |
|---|---|
| `status` | `"ok"` si ça a marché |
| `data.announced` | `true` si le bloc est visible sur Internet |
| `data.resource` | le bloc |
| `data.asns[0].asn`, `data.asns[0].holder` | numéro d'AS et détenteur |
| `data.block.desc` | l'attribution du registre |

Le JSON est lu avec `org.json` (`JSONObject`, `JSONArray`, cours p. 46). Si la réponse n'a pas le bon format, on affiche « réponse inattendue » plutôt qu'un résultat faux. Les autres outils marchent pareil, avec ces requêtes :

```
GET https://dns.google/resolve?name=_dmarc.exemple.fr&type=16
GET https://opencellid.org/cell/get?key=CLE&mcc=208&mnc=1&lac=TAC&cellid=CI&radio=LTE&format=json
GET https://services.nvd.nist.gov/rest/json/cves/2.0?keywordSearch=Cisco%20IOS%20XE&startIndex=80&resultsPerPage=20
GET https://speed.cloudflare.com/__down?bytes=10000000
```

# Données conservées

Comme dans le cours (p. 47-48), l'historique est une liste en JSON rangée dans les `SharedPreferences` (fichier `historique`, clé `resultats`, `MODE_PRIVATE`). Un résultat ressemble à ça :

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

On réécrit toute la liste à chaque changement (`edit()` puis `apply()`). On a mis `lignes` en tableau pour garder l'ordre d'affichage, et on limite à 500 résultats. Si le fichier est abîmé, il est ignoré au lieu de faire planter l'appli. Les réglages sont dans un autre fichier, `reglages`.

Pour la rotation de l'écran (cours p. 15 et 22), l'activité est détruite puis recréée. Les résultats enregistrés ne bougent pas puisqu'ils sont dans les SharedPreferences, et le découpage en cours est gardé dans le `Bundle` avec `onSaveInstanceState`.

# Multilingue

Tous les textes sont dans `res/values/strings.xml` (anglais, par défaut) et `res/values-fr/strings.xml` (français), comme dans le cours (p. 24-25). C'est Android qui choisit selon la langue du téléphone. Depuis Android 13, on peut aussi choisir la langue d'une seule appli dans les réglages du téléphone : on a déclaré nos deux langues (`generateLocaleConfig` dans Gradle) et ajouté un bouton dans nos Réglages qui ouvre cette page. Dans le Java on n'écrit aucun texte en dur, on passe toujours par `getString(R.string...)` (p. 19). Pour les phrases avec des valeurs on utilise des paramètres (`%1$s`, `%2$d`), parce que l'ordre des mots n'est pas le même en anglais et en français.

# Tests

On a écrit 33 tests JUnit. Le calcul IPv4 en a 9 (cas normaux, /31, /32, /0, masque écrit en entier, limites des plages, saisies fausses, découpages possibles ou non). Les formules en ont 6, avec des valeurs faites à la main et des valeurs impossibles qui doivent être refusées. Les autres testent l'IPv6 (formes courte et complète, types, saisies fausses), les canaux Wi-Fi, la lecture d'une liste de ports, les conversions de bases, l'audit de domaine, le niveau du signal, la gravité des failles et les calculs du test de débit.

À chaque envoi sur GitHub, les tests, Android Lint et la construction de l'appli se lancent tout seuls (GitHub Actions).

Tests à faire sur téléphone avant le rendu :

| Cas | Attendu |
|---|---|
| Calcul avec préfixe puis avec masque | Mêmes résultats |
| Saisie fausse | Message, pas de plantage |
| Mon IP en Wi-Fi puis en 4G | Adresse, ou message IPv6 |
| Mode avion puis Mon IP | « Pas de connexion. » |
| Enregistrer, fermer, redémarrer le téléphone | Résultat toujours là |
| Téléphone en anglais puis en français | Tous les écrans changent |
| Rotation pendant un calcul | Rien de perdu |
| Bilan optique avec un TD | Même résultat que le corrigé |
| Audit de univ-lorraine.fr | Comme `dig` sur un PC |
| Antennes : refuser puis accepter la localisation | Message, puis la mesure |
| Test de débit Wi-Fi puis 4G | Valeurs cohérentes |
| Wi-Fi : comparer avec les réglages Wi-Fi du téléphone | Même réseau, même canal |
| Ping vers un site, puis test des ports 22, 80, 443 | Temps cohérent ; 80 et 443 ouverts |

# Organisation du travail

Nous avons fait le projet en binôme, IBRAHEEM Zeid et GUL Omed.

On a suivi le projet sur GitHub : une tâche du planning = un ticket, avec deux jalons (0.1.0 pour le rendu de janvier, 0.2.0 pour après).

# Difficultés et choix

**Les données des antennes.** On voulait d'abord utiliser les données de l'ANFR, mais elles ne sont disponibles que dans un fichier ZIP d'environ 20 Mo mis à jour chaque semaine, sans service à interroger. On est passés sur OpenCelliD, qui répond en HTTPS, mais il faut une clé gratuite.

**Lire l'antenne.** Il a fallu gérer la permission de localisation pendant l'utilisation, et les fonctions ne sont pas les mêmes selon la version d'Android (la 5G n'existe qu'à partir d'Android 10), donc le code vérifie la version avant.

**Rester dans le cours.** Notre première version utilisait `ListView`, `Handler` et un choix de langue dans l'appli. On l'a refaite avec ce qui est dans le cours : `RecyclerView`, `ExecutorService` avec `runOnUiThread`, et la langue choisie par Android.

**Le dépôt public.** Comme le dépôt est public, des vérifications bloquent tout commit qui contient une clé, un mot de passe ou une adresse personnelle. Un de nos tests utilisait une adresse en 100.64.x.x, la même plage que notre VPN, et le commit a été refusé. On a remplacé ce test par un test sur les bords de la plage, ce qui teste d'ailleurs mieux. On a aussi eu un problème avec les fichiers de Gradle (`gradlew`, `gradle-wrapper.jar`) qui étaient ignorés par une règle Git copiée d'un autre projet.

**Le scanner réseau.** On voulait au début scanner les appareils du réseau local. On a abandonné : depuis Android 10 une appli ne peut plus lire les adresses MAC des autres appareils, et beaucoup de réseaux (comme celui de la résidence) isolent les appareils entre eux.

**IPv6 et stockage.** Le calculateur ne fait que l'IPv4. Et les SharedPreferences suffisent pour quelques centaines de résultats ; pour plus, il faudrait une vraie base comme Room (hors cours, p. 51).

# Conclusion

Ce projet nous a surtout permis de relier le développement Android à nos cours de réseau et de télécoms. Refaire les calculs de sous-réseaux ou les bilans de liaison en code oblige à bien comprendre les formules, et on a dû apprendre à lire la documentation de vraies API, qui ne répondent pas toujours comme on s'y attend (NVD et son ordre de résultats, la 5G qui remonte en 4G).

Pour la suite, on aimerait mesurer aussi la vitesse d'envoi et pouvoir envoyer ses mesures d'antennes à OpenCelliD.

\newpage

# Annexe : outils et sources

**Outils :** Android Studio, Java 17, Gradle, Git et GitHub, GitHub Actions.

**Aides utilisées :** le support de cours de la SAÉ 3.02, la documentation Android, la documentation des services, et un assistant d'IA (Claude, d'Anthropic) pour nous aider à écrire et relire le code, les tests et ce rapport. Nous avons relu, compris et testé tout le code.

**Documentation des services :**

- RIPEstat : <https://stat.ripe.net/docs/data-api>
- Google DNS over HTTPS : <https://developers.google.com/speed/public-dns/docs/doh/json>
- OpenCelliD : <https://wiki.opencellid.org/wiki/API>
- NVD : <https://nvd.nist.gov/developers/vulnerabilities>
- Registre IANA des adresses IPv4 spéciales : <https://www.iana.org/assignments/iana-ipv4-special-registry/>

**Cours :** SAÉ 3.02 (Android) ; R3.05 Chaînes de transmissions numériques ; R3.06 Fibres optiques et propagation ; R3.07 Réseaux d'accès.
