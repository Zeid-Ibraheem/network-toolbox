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

Le sujet de la SAÉ 3.02 demandait une application Android en Java qui communique avec un service distant en HTTPS. On aurait pu faire une appli météo ou une liste de films, mais ça ne nous parlait pas trop. On a préféré faire un outil qu'on utiliserait vraiment en R&T.

L'idée vient des TP. On passe notre temps à refaire les mêmes petites vérifications : calculer une plage d'adresses, regarder à qui appartient une IP, vérifier qu'un domaine a bien ses enregistrements pour le mail, savoir sur quelle antenne on capte. Pour chaque chose il faut un site ou un logiciel différent sur le PC. Avec **Network Toolbox**, tout est dans le téléphone.

Au début on avait une liste d'idées séparées. En les comparant, on s'est rendu compte qu'elles marchaient toutes de la même façon : on tape quelque chose, l'appli fait un calcul ou une requête, et on veut pouvoir garder le résultat. Ça nous a décidés à tout mettre dans une seule appli, avec un historique commun.

Le code est sur GitHub : <https://github.com/Zeid-Ibraheem/network-toolbox>. L'appli s'installe depuis la page des versions, ou avec Obtainium, qui la met à jour tout seul.

# Présentation de l'application

## Les écrans

![Enchaînement des écrans (chaque flèche est un `Intent`).](figures/ecrans.png){width=95%}

L'accueil montre dix cartes, une par outil, toutes de la même taille. Chaque outil a sa couleur. En haut à droite, un drapeau indique la langue de l'appli : on appuie dessus pour passer du français à l'anglais. Sous le titre de chaque outil, on a mis les ressources du BUT qui en parlent (par exemple « Cours : R1.02 · R2.01 » pour le calculateur IP). En appuyant sur la barre, on voit leurs noms complets.

Pour les résultats, notre première version affichait juste du texte gris, et franchement ce n'était pas lisible. On a refait l'affichage avec des blocs : l'info la plus importante est en gros et en couleur (le réseau, la note d'un site, le signal, le débit), les autres valeurs sont en gras en dessous, et chaque point est marqué $\checkmark$ en vert, ! en orange ou $\times$ en rouge.

| Écran | À quoi il sert |
|---|---|
| Accueil | Les dix outils, l'historique, les réglages |
| Calculateur IP | IPv4 et IPv6, découpage, propriétaire d'une adresse |
| Audit de domaine | DNS, mail, DNSSEC, certificat, enregistrement du domaine |
| Site web | En-têtes de sécurité d'un site HTTPS |
| Wi-Fi | Le Wi-Fi actuel : signal, canal, norme, IP, passerelle, DNS |
| Antennes mobiles | Signal 4G/5G et position de l'antenne |
| Ping et ports | Temps de réponse d'une machine, ports ouverts |
| Test de débit | Temps de réponse, gigue, vitesse |
| Failles connues | Failles (CVE) récentes d'un équipement |
| Conversions et calculs | Liste des 13 calculateurs |
| Calculateur | Écran commun aux 13 calculateurs |
| Fiches | Liste des 6 fiches de révision |
| Fiche | Une fiche (ports, masques, OSI, HTTP, bandes 4G/5G, Wi-Fi) |
| Historique | Les résultats enregistrés |
| Résultat | Un résultat en détail, à partager ou supprimer |
| Réglages | Clé OpenCelliD, effacer l'historique |

## Calculateur IP

C'est par là qu'on a commencé, parce que c'est ce qu'on utilise le plus en cours. On tape une adresse avec son préfixe (`192.168.10.37/26`) ou avec son masque (`192.168.10.37 255.255.255.192`), et le résultat se met à jour pendant qu'on écrit. Si la saisie est fausse, un message dit pourquoi : adresse invalide, préfixe hors de 0 à 32, masque qui n'est pas continu.

Avec `192.168.10.37/26`, on obtient le réseau 192.168.10.0/26 (en gros), la diffusion 192.168.10.63, les machines de .1 à .62 (62 machines), le masque 255.255.255.192, le masque inverse 0.0.0.63 et le type d'adresse (ici privée). Les types viennent du registre de l'IANA : privée, publique, bouclage, lien local, NAT d'opérateur (100.64.0.0/10), multidiffusion, réservée.

Le découpage marche comme dans nos exercices : on donne le nombre de sous-réseaux et le nombre minimum de machines par sous-réseau, et l'appli prend la plus petite taille qui suffit. 4 sous-réseaux d'au moins 20 machines dans 192.168.1.0/24, ça donne quatre /27 de 30 machines.

Le bouton « Mon IP » demande à RIPEstat (le service du registre européen des adresses) l'adresse publique du téléphone, et « Propriétaire » affiche le bloc, le numéro d'AS et son détenteur. Par exemple 193.50.0.1 fait partie de 193.48.0.0/14, AS2200, c'est-à-dire Renater.

L'IPv6 est arrivée plus tard. Le déclic, c'est qu'en 4G l'opérateur nous donnait une adresse IPv6, et l'appli affichait juste « non géré ». Maintenant, dès qu'il y a un « : » dans la saisie, le calcul passe en IPv6. Une adresse IPv6 fait 128 bits, et un `long` en Java n'en fait que 64, donc on a utilisé un `BigInteger`. L'appli donne le réseau, la première et la dernière adresse, le nombre d'adresses (2^64 pour un /64), le nombre de /64 qu'on peut faire dans le préfixe, la forme complète et la forme courte. Pour la forme courte, on a suivi la RFC 5952 : la plus longue suite de groupes à zéro devient « :: », mais seulement s'il y en a au moins deux. On n'a pas mis de découpage en IPv6, puisqu'un réseau local y est toujours un /64.

## Audit de domaine

On tape un nom de domaine. Si on colle une adresse entière comme `https://Exemple.fr/page`, l'appli garde juste `exemple.fr`. Elle fait cinq requêtes DNS en HTTPS avec le DNS over HTTPS de Google, regarde le certificat du site, puis donne une note sur 6.

| Point vérifié | Bon | Pas bon |
|---|---|---|
| Adresses (A, AAAA) | au moins une | aucune |
| Mail (MX) | au moins un serveur | aucun, le domaine ne reçoit pas de mail |
| SPF | un TXT `v=spf1` | absent : n'importe qui peut envoyer au nom du domaine |
| DMARC | `reject` ou `quarantine` | `none` ou absent |
| DNSSEC | réponse signée (champ `AD`) | pas signée |
| Certificat | plus de 30 jours | 30 jours ou moins, ou refusé |

En dessous, on affiche aussi le registraire du domaine, sa date de création et sa date d'expiration. Ça vient de RDAP, qui remplace l'ancien whois : c'est du JSON en HTTPS, donc exactement ce qu'on a vu en cours. On passe par rdap.org, qui renvoie vers le bon registre (l'AFNIC pour un .fr par exemple). Si le domaine expire dans moins de 30 jours, la ligne passe en orange. Ces lignes ne comptent pas dans la note.

## Site web

Cet outil regarde les en-têtes de sécurité qu'un site renvoie, et donne lui aussi une note sur 6 : HSTS d'au moins 180 jours (le navigateur n'essaie plus le HTTP en clair), CSP (limite les scripts injectés), `X-Content-Type-Options: nosniff`, protection contre l'intégration dans une autre page (`X-Frame-Options` ou `frame-ancestors`), `Referrer-Policy` et `Permissions-Policy`. Il affiche aussi l'en-tête `Server`, en orange quand le serveur donne sa version exacte, parce que ça aide un attaquant à choisir sa faille.

On voulait aussi vérifier que le site redirige bien du HTTP vers le HTTPS. On ne l'a pas fait : Android bloque par défaut le HTTP en clair dans les applis, et notre classe `Reseau` refuse aussi tout ce qui n'est pas en HTTPS. Ça nous semblait mieux de garder cette règle.

## Wi-Fi

L'outil lit le Wi-Fi sur lequel le téléphone est connecté, sans Internet : le signal en dBm (excellent à partir de −50, bon jusqu'à −60, moyen jusqu'à −70, faible en dessous), le nom du réseau, la borne, la bande et le canal, la norme (Wi-Fi 4 à 7), le débit du lien, les adresses IPv4 et IPv6, la passerelle et les serveurs DNS. Tout vient d'Android, avec `WifiManager` et `ConnectivityManager` (pas vus en cours). Le canal se calcule à partir de la fréquence : 2437 MHz donne le canal 6, 5180 MHz le canal 36.

On a eu une surprise : sans la permission de localisation, Android ne donne ni le nom du réseau ni l'adresse de la borne (il renvoie une fausse adresse à la place). L'appli demande donc la permission et, si on refuse, elle affiche quand même le reste.

## Antennes mobiles

Cet outil lit l'antenne sur laquelle le téléphone est connecté, avec le `TelephonyManager`. Là aussi il faut la permission de localisation. On affiche la génération (2G/3G, 4G ou 5G), l'opérateur, le MCC/MNC, le TAC, l'identifiant de cellule, le canal et la qualité du signal (RSRP, RSRQ, SINR). Le RSRP est mis en avant, en vert au-dessus de −90 dBm, en orange jusqu'à −100, en rouge en dessous.

Avec une clé OpenCelliD (gratuite, à mettre dans les réglages), l'appli récupère la position estimée de l'antenne, et le bouton « Voir sur une carte » ouvre Google Maps dans le navigateur avec un intent implicite. On n'envoie que les identifiants de l'antenne, jamais la position du téléphone.

Une limite qu'on a découverte en cherchant : en France, la 5G est surtout « non autonome », elle s'appuie sur la 4G. Android remonte donc souvent des valeurs 4G alors que le téléphone affiche 5G.

## Ping et ports

On voulait un vrai ping, mais le ping utilise ICMP et une appli Android n'a pas les droits pour envoyer ce genre de paquets. On a contourné le problème en chronométrant l'ouverture d'une connexion TCP avec la classe `Socket` de Java : la poignée de main (SYN puis SYN-ACK) fait un aller-retour, comme un ping. On fait cinq essais sur le port 443 par défaut, et on affiche le temps moyen, le meilleur, le pire, la gigue, la perte et le temps de la résolution DNS.

Le test de ports essaie une liste (douze ports courants par défaut, cinquante au maximum). Si la machine accepte la connexion, le port est ouvert. Si elle la refuse, il est fermé. S'il n'y a aucune réponse au bout d'une seconde et demie, on le dit filtré, souvent par un pare-feu. L'écran rappelle qu'il ne faut tester que ses propres machines.

## Test de débit et failles connues

Le test de débit fait cinq petites requêtes chronométrées pour le temps de réponse et la gigue, puis télécharge un fichier de taille connue (10 Mo par défaut) chez Cloudflare. La vitesse, c'est octets × 8 / durée. Ce n'est pas un vrai speedtest : on ne mesure pas l'envoi, et en 4G ça consomme le forfait, ce qu'on a écrit sur l'écran.

Pour les failles, on tape un équipement (par exemple `Cisco IOS XE`) et l'appli cherche dans la base NVD. On a perdu du temps sur un détail : NVD renvoie les failles de la plus ancienne à la plus récente. Pour avoir les dernières, on fait une première requête pour connaître le total, puis une deuxième qui demande les 20 dernières. Le numéro de chaque faille est coloré selon sa gravité.

## Conversions, calculs et fiches

Il y a treize calculateurs. Le premier convertit entre décimal, binaire (groupé par 8 bits) et hexadécimal. Les douze autres reprennent les formules de nos cours du semestre 3 :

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

Au départ on voulait faire une activité par calculateur, mais ça faisait des écrans presque identiques. On a donc un seul écran, `CalculActivity` : la liste lui passe le numéro du calculateur dans l'Intent, et il affiche les bons champs. On a vérifié les formules avec des valeurs calculées à la main : 2,4 GHz à 1 km donne bien 100,05 dB de perte en espace libre.

Les six fiches (ports courants, masques de /8 à /32, modèle OSI, codes HTTP, bandes 4G/5G utilisées en France, normes Wi-Fi) marchent sans Internet. Elles servent surtout à réviser. Leur contenu est dans `strings.xml`, sous forme de tableaux, donc traduit comme le reste. La fiche des masques n'est pas tapée à la main, elle est calculée avec notre classe `AdresseIpv4`.

## Historique et réglages

Chaque outil a un bouton pour enregistrer son résultat. L'historique est une `RecyclerView`, du plus récent au plus ancien. Un appui ouvre le détail, un appui long propose de supprimer. Depuis le détail, on peut partager le résultat en texte avec un intent implicite `ACTION_SEND`. Dans les réglages, il y a la clé OpenCelliD et un bouton pour tout effacer, avec une boîte de confirmation.

# Respect du cahier des charges

| Demandé dans le sujet | Ce qu'on a fait | Où |
|---|---|---|
| Au moins 3 activités (cours p. 13) | 16 activités | `ecrans/`, `ecrans/calculs/` |
| Passer des données par Intent (p. 36-41) | L'historique ouvre un résultat, la liste ouvre un calculateur, les fiches ouvrent une fiche | `putExtra` dans `HistoriqueActivity`, `CalculsActivity`, `FichesActivity` |
| ConstraintLayout (p. 29) | Sur tous les écrans | `res/layout/` |
| Au moins français et anglais (p. 24-25) | Tous les textes dans les deux langues, drapeau pour changer | `res/values/`, `res/values-fr/` |
| Service distant en HTTPS (p. 43-46) | RIPEstat, DNS over HTTPS, RDAP, OpenCelliD, NVD, Cloudflare, en-têtes des sites | `reseau/Reseau`, `outils/` |
| Données gardées après fermeture (p. 47-48) | Historique et réglages en SharedPreferences | `stockage/` |
| Archive sans clé ni mot de passe | La clé OpenCelliD se tape dans l'appli | `stockage/Reglages` |

# Architecture

![Les quatre dossiers du code.](figures/architecture.png){width=80%}

On a séparé le code en quatre dossiers. Les activités sont dans `ecrans/` : elles affichent et réagissent aux clics, mais ne font jamais de requête et ne lisent pas de JSON. Les calculs de chaque outil sont dans `outils/`, en Java simple, sans rien d'Android, ce qui permet de les tester sur le PC. `reseau/` est le seul endroit qui fait des requêtes, et `stockage/` le seul qui lit et écrit les données.

On a vu l'intérêt de ce découpage en ajoutant les derniers outils : pour le Wi-Fi ou le ping, on a ajouté un écran et une classe dans `outils/`, sans toucher au reste. Toute la mise en forme des résultats (gros, gras, couleurs) est dans une seule classe, `Bloc`, qui utilise des « spans » (des morceaux de texte avec un style).

# Communication avec les services distants

On a suivi les trois règles du cours (p. 43). La permission `INTERNET` est dans le manifeste. Le réseau ne passe jamais par le thread principal, sinon Android lève `NetworkOnMainThreadException` : chaque activité a un `ExecutorService`, la requête part en arrière-plan et le résultat revient à l'écran avec `runOnUiThread` (p. 45). Enfin, `Reseau.telecharger` refuse les adresses en `http://`.

Une erreur qu'on a eue au début : si on tournait l'écran pendant une requête, le résultat arrivait sur une activité qui n'existait plus. Maintenant, on vérifie `isDestroyed()` avant d'afficher.

La requête est faite comme dans le cours (p. 44), avec `HttpURLConnection`, un délai de 5 secondes et un `BufferedReader`. On a juste ajouté une limite de 1 Mo pour la réponse, et chaque erreur devient une phrase simple (pas de connexion, service trop lent, erreur du service, réponse inattendue), pour que l'appli ne plante pas.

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

Le JSON est lu avec `org.json` (`JSONObject`, `JSONArray`, cours p. 46). Si la réponse n'a pas le format attendu, on affiche « réponse inattendue » plutôt qu'un résultat faux. Les autres outils marchent pareil :

```
GET https://dns.google/resolve?name=_dmarc.exemple.fr&type=16
GET https://rdap.org/domain/exemple.fr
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

On réécrit toute la liste à chaque changement (`edit()` puis `apply()`). On a mis `lignes` sous forme de tableau pour garder l'ordre d'affichage, et on garde au plus 500 résultats. Si le fichier est abîmé, il est ignoré au lieu de faire planter l'appli. Les réglages sont dans un autre fichier, `reglages`.

Quand on tourne l'écran, l'activité est détruite puis recréée (cours p. 15 et 22). Les résultats enregistrés ne bougent pas, et le résultat affiché est gardé dans le `Bundle` avec `onSaveInstanceState`. On le sauvegarde avec `putCharSequence` et pas `putString`, sinon les couleurs et le gras disparaissent à la rotation.

# Multilingue

Tous les textes sont dans `res/values/strings.xml` (anglais, la langue par défaut) et dans `res/values-fr/strings.xml` (français), comme dans le cours (p. 24-25). Dans le Java, on n'écrit aucun texte en dur, on passe toujours par `getString(R.string...)`. Pour les phrases avec des valeurs, on utilise des paramètres (`%1$s`, `%2$d`), parce que l'ordre des mots change d'une langue à l'autre.

Par défaut, Android choisit la langue du téléphone. Mais un téléphone en anglais affichait l'appli en anglais, et on voulait pouvoir la passer en français sans changer tout le téléphone. On a donc ajouté le drapeau en haut à droite. Il appelle `AppCompatDelegate.setApplicationLocales` (hors cours), qui recrée l'écran dans l'autre langue et retient le choix. Les noms officiels des ressources du BUT restent en français dans les deux langues.

# Tests

On a écrit 38 tests JUnit sur les classes de `outils/`. Le calcul IPv4 en a 9 (cas normaux, /31, /32, /0, masque écrit en entier, limites des plages, saisies fausses, découpages possibles ou non) et l'IPv6 4 (formes courte et complète, types d'adresse, saisies fausses). Les formules en ont 7, avec des valeurs faites à la main et des valeurs impossibles qui doivent être refusées. Les autres testent l'audit de domaine, la lecture d'une réponse RDAP, l'analyse des en-têtes HTTP, les canaux Wi-Fi, la lecture d'une liste de ports, le niveau du signal, la gravité des failles et les calculs du test de débit.

À chaque envoi sur GitHub, les tests, Android Lint et la construction de l'appli se lancent tout seuls (GitHub Actions). Une autre vérification passe sur tout l'historique du dépôt pour s'assurer qu'aucune donnée personnelle (clé, adresse, mot de passe) n'est partie sur GitHub.

Tests sur téléphone (faits par Omed, voir plus bas) :

| Cas | Attendu |
|---|---|
| Calcul avec préfixe puis avec masque | Mêmes résultats |
| Saisie fausse, en IPv4 et en IPv6 | Message, pas de plantage |
| Mon IP en Wi-Fi puis en 4G | Adresse IPv4 ou IPv6 dans le champ |
| Mode avion puis Mon IP | « Pas de connexion. » |
| Enregistrer, fermer, redémarrer le téléphone | Résultat toujours là |
| Appui sur le drapeau | Tous les écrans changent de langue |
| Rotation pendant un calcul | Rien de perdu, couleurs comprises |
| Bilan optique avec un TD | Même résultat que le corrigé |
| Audit de univ-lorraine.fr | Comme `dig` sur un PC |
| Site web sur univ-lorraine.fr | Mêmes en-têtes que dans le navigateur |
| Wi-Fi comparé aux réglages du téléphone | Même réseau, même canal |
| Antennes : refuser puis accepter la localisation | Message, puis la mesure |
| Ping vers un site, puis ports 22, 80, 443 | Temps cohérent, 80 et 443 ouverts |
| Test de débit en Wi-Fi puis en 4G | Valeurs cohérentes |

# Organisation du travail

On était deux, mais pas à parts égales, et on préfère le dire clairement. Zeid avait déjà fait du développement de son côté, il a donc pris en charge presque tout le projet : le choix des outils, l'architecture, tout le code Java, les layouts, les requêtes et la lecture du JSON, les tests JUnit, le dépôt GitHub avec la construction et la publication automatiques de l'APK, et la rédaction de la plus grande partie de ce rapport. Omed s'est occupé des tests sur son téléphone (le tableau au-dessus), de la vérification du contenu des fiches et des traductions anglaises, et de la relecture du rapport. On estime que Zeid a fait environ 90 % du travail.

On a suivi le projet sur GitHub, avec un ticket par tâche et deux jalons (0.1.0 pour le rendu de janvier, 0.2.0 pour la suite). Chaque version publiée est notée dans le CHANGELOG du dépôt.

# Difficultés et choix

**Les données des antennes.** On voulait d'abord utiliser les données de l'ANFR, mais elles ne sont disponibles qu'en fichier ZIP d'une vingtaine de Mo, mis à jour chaque semaine, sans service à interroger. On est passés sur OpenCelliD, qui répond en HTTPS, mais demande une clé gratuite.

**Rester dans le cours.** Notre première version utilisait `ListView` et `Handler`. On l'a refaite avec ce qu'on a vu en cours : `RecyclerView`, et `ExecutorService` avec `runOnUiThread`. On n'est sortis du cours que quand on n'avait pas le choix : lecture du Wi-Fi et de l'antenne, sockets pour le ping, changement de langue.

**L'affichage sous Android 15.** Quand on a installé l'appli sur un téléphone récent, le contenu passait sous l'heure et sous la barre du titre. Depuis Android 15, les applis sont dessinées jusqu'aux bords de l'écran. On a dû mettre une barre (`Toolbar`) dans chaque layout et décaler le contenu de la taille des barres du système et du clavier, dans une classe commune, `Ecran`.

**Le dépôt public.** Comme le dépôt est public, des vérifications bloquent tout ce qui ressemble à une donnée personnelle. Un de nos tests utilisait une adresse en 100.64.x.x, la même plage que notre VPN, et le commit a été refusé. On l'a remplacée par un test sur les bords de la plage, ce qui teste d'ailleurs mieux. Plus tard, le code du Wi-Fi contenait la fausse adresse MAC qu'Android renvoie sans permission, et la vérification l'a prise pour une vraie : on a changé le code pour se baser sur la permission au lieu de comparer avec cette adresse.

**Ce qu'on a laissé de côté.** On voulait scanner les appareils du réseau local, mais depuis Android 10 une appli ne peut plus lire les adresses MAC des autres appareils, et beaucoup de réseaux, comme celui de la résidence universitaire, isolent les appareils entre eux. Le traceroute demande les mêmes droits que le ping, donc on ne l'a pas fait non plus. Enfin, les SharedPreferences suffisent pour quelques centaines de résultats, mais pour beaucoup plus il faudrait une vraie base comme Room (hors cours, p. 51).

# Conclusion

Ce projet nous a surtout appris à relier le développement Android à nos cours de réseau et de télécoms. Programmer un découpage en sous-réseaux, une adresse IPv6 ou un bilan de liaison oblige à comprendre la formule jusqu'au bout, sinon le résultat est faux et les tests le disent tout de suite. On a aussi appris à lire la documentation de vraies API, qui ne répondent pas toujours comme on s'y attend.

Ce qu'on aimerait ajouter ensuite : la mesure du débit en envoi, l'export de l'historique en fichier pour les comptes rendus de TP, et l'envoi de nos mesures d'antennes à OpenCelliD, pour participer à la base qu'on utilise.

\newpage

# Annexe : outils et sources

**Outils :** Android Studio, Java 17, Gradle, Git et GitHub, GitHub Actions.

**Aides utilisées :** le support de cours de la SAÉ 3.02, la documentation Android, la documentation des services, et un assistant d'IA (Claude, d'Anthropic) pour nous aider à écrire et relire le code, les tests et ce rapport. Nous avons relu, compris et testé ce qui est dans l'appli.

**Documentation des services :**

- RIPEstat : <https://stat.ripe.net/docs/data-api>
- Google DNS over HTTPS : <https://developers.google.com/speed/public-dns/docs/doh/json>
- RDAP : <https://about.rdap.org>
- OpenCelliD : <https://wiki.opencellid.org/wiki/API>
- NVD : <https://nvd.nist.gov/developers/vulnerabilities>
- Registre IANA des adresses IPv4 spéciales : <https://www.iana.org/assignments/iana-ipv4-special-registry/>
- RFC 5952 (écriture des adresses IPv6) : <https://www.rfc-editor.org/rfc/rfc5952>

**Ressources du BUT citées dans l'appli :** R1.02 Principes et architecture des réseaux ; R1.03 Réseaux locaux et équipements actifs ; R2.01 Technologie de l'Internet ; R2.03 Bases des services réseaux ; R3.05 Chaînes de transmissions numériques ; R3.06 Fibres optiques et propagation ; R3.07 Réseaux d'accès ; et le support de la SAÉ 3.02 (Android).
