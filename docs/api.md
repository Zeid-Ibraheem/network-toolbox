# API utilisées

Toutes les requêtes passent par `Reseau.telecharger` (HTTPS seulement, 5 s maximum, cours p. 44). Les réponses sont vérifiées avant usage : champ manquant ou statut pas « ok » → message « réponse inattendue », jamais de plantage.

Vérifié à la main en décembre 2026, noms de champs tirés de vraies réponses.

## RIPEstat (calculateur IP)

Pas de clé. Service du RIPE NCC, le registre des adresses IP en Europe.

**Qui annonce une adresse publique**

```
GET https://stat.ripe.net/data/prefix-overview/data.json?resource=193.50.0.1
```

| Champ | Sens |
|---|---|
| `status` | `"ok"` si ça a marché |
| `data.announced` | `true` si le bloc est visible sur Internet |
| `data.resource` | le bloc annoncé, ex. `193.48.0.0/14` |
| `data.asns[].asn`, `data.asns[].holder` | numéro de réseau et détenteur, ex. `2200`, `FR-RENATER - Renater` |
| `data.block.desc` | l'attribution du registre |

**Mon adresse publique**

```
GET https://stat.ripe.net/data/whats-my-ip/data.json
```

Champ lu : `data.ip` (peut être en IPv6, fréquent en 4G).

## DNS over HTTPS de Google (audit de domaine)

Pas de clé. Une question DNS envoyée comme une requête HTTPS normale, réponse en JSON.

```
GET https://dns.google/resolve?name=_dmarc.example.com&type=TXT
```

| Champ | Sens |
|---|---|
| `Status` | `0` = trouvé, `3` = le nom n'existe pas |
| `AD` | `true` si la réponse est signée et vérifiée (DNSSEC) |
| `Answer[].type` | 1 = A, 28 = AAAA, 15 = MX, 16 = TXT |
| `Answer[].data` | l'enregistrement |

Questions pour un domaine : `A`, `AAAA`, `MX`, `TXT` (cherche `v=spf1`), `TXT` sur `_dmarc.<domaine>` (cherche `v=DMARC1` et sa règle `p=`). L'expiration du certificat se lit sur la connexion HTTPS au site, sans API.

Secours si Google ne répond pas : Cloudflare (`https://cloudflare-dns.com/dns-query`, en-tête `accept: application/dns-json`), même format.

## OpenCelliD (antennes mobiles)

Clé gratuite, tapée dans les réglages. La plus grande base ouverte de positions d'antennes, remplie par ses utilisateurs.

**Où est l'antenne utilisée**

```
GET https://opencellid.org/cell/get?key=CLE&mcc=208&mnc=1&lac=TAC&cellid=CI&radio=LTE&format=json
```

`mcc` (pays, 208 = France), `mnc` (opérateur), `lac` (zone, appelée TAC en 4G) et `cellid` viennent de `CellInfo` sur Android. Réponse : `lat`, `lon`, `range` (portée estimée en mètres), `samples` (nombre de mesures).

**Antennes autour**

```
GET https://opencellid.org/cell/getInArea?key=CLE&BBOX=latmin,lonmin,latmax,lonmax&format=json&limit=50
```

Réponse : `count` et une liste `cells` avec les mêmes champs.

Limites et conditions :

- clé gratuite : 1000 requêtes par jour (erreur 7 / HTTP 429 au-delà ; erreur 6 / HTTP 503 si trop de requêtes trop vite) ;
- OpenCelliD dit que ces appels sont gratuits pour les applis qui renvoient aussi des mesures : prévu en option, désactivée par défaut ;
- à confirmer au premier vrai appel : l'adresse de base (`opencellid.org`) et qu'une clé neuve marche pour les deux appels.

Pourquoi pas les données de l'ANFR : ouvertes et très complètes, mais publiées seulement en ZIP d'environ 20 Mo par semaine, sans API. Il faudrait télécharger et indexer ce fichier sur le téléphone. Gardé comme idée pour plus tard.

## NVD (failles connues)

Clé optionnelle. Base des failles du NIST (organisme de normalisation américain).

```
GET https://services.nvd.nist.gov/rest/json/cves/2.0?keywordSearch=Cisco%20IOS%20XE&resultsPerPage=20
```

| Champ | Sens |
|---|---|
| `totalResults` | nombre de failles trouvées |
| `vulnerabilities[].cve.id` | ex. `CVE-2009-1168` |
| `vulnerabilities[].cve.published` | date |
| `vulnerabilities[].cve.descriptions[]` | texte, garder `lang = "en"` |
| `vulnerabilities[].cve.metrics` | note de gravité : `cvssMetricV2` pour les vieilles failles, `cvssMetricV31` pour les récentes |

Sans clé, environ 5 requêtes par 30 secondes ; une clé gratuite augmente la limite.

Pour avoir les plus récentes : une 1re requête avec `resultsPerPage=1` donne `totalResults`, puis la 2e demande `startIndex = total − 20` (la NVD rend les failles de la plus ancienne à la plus récente). Sans clé, la NVD accepte environ 5 requêtes par 30 secondes : une recherche en fait 2.

## Cloudflare (test de débit)

Pas de clé. Serveur de test public utilisé par speed.cloudflare.com (adresse non documentée officiellement, elle peut changer).

```
GET https://speed.cloudflare.com/__down?bytes=0          temps de réponse (5 fois)
GET https://speed.cloudflare.com/__down?bytes=10000000   fichier de 10 Mo, chronométré
```

Vitesse = octets reçus × 8 / durée. Les données ne sont pas gardées : `Reseau.compterOctets` les lit et les jette.
