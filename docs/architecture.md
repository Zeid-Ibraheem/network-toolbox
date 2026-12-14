# Architecture

## Les 4 dossiers du code

```mermaid
flowchart TD
    E["ecrans/ — les activités<br/>(ce qu'on voit, les clics)"]
    O["outils/ — les calculs de chaque outil<br/>(aucun code d'écran)"]
    R["reseau/ — Reseau.telecharger<br/>(HttpURLConnection, HTTPS)"]
    S["stockage/ — historique et réglages<br/>(SharedPreferences, JSON)"]
    A[("Services publics HTTPS<br/>RIPEstat, DNS over HTTPS,<br/>OpenCelliD, NVD")]

    E --> O
    E --> R
    E --> S
    R --> A
```

Règles :

- Un écran ne construit pas d'adresse web et ne lit pas de JSON lui-même : c'est le rôle de `outils/`.
- `reseau/` et `stockage/` ne connaissent aucun écran.
- Le calcul IP (`AdresseIpv4`) est du Java pur : il se teste sur un PC, sans téléphone.
- Ajouter un outil = un écran dans `ecrans/` + un dossier dans `outils/`.

## Les fichiers

```
app/src/main/java/io/github/zeid_ibraheem/networktoolbox/
├── ecrans/
│   ├── AccueilActivity        boutons vers les outils
│   ├── CalculIpActivity       calculateur IP
│   ├── DomaineActivity        audit de domaine
│   ├── AntennesActivity       antennes mobiles (permission de localisation)
│   ├── FaillesActivity        failles connues (CVE)
│   ├── VitesseActivity        test de débit
│   ├── HistoriqueActivity     liste RecyclerView
│   ├── ResultatAdapter        adaptateur de la liste
│   ├── ResultatActivity       détail d'un résultat
│   ├── ReglagesActivity       clés d'API, vider l'historique
│   └── Textes                 erreur ou outil → texte à afficher
├── ecrans/calculs/
│   ├── CalculsActivity        liste des calculateurs
│   ├── CalculateurAdapter     adaptateur de la liste
│   ├── CalculActivity         écran commun (champs, Calculer, Enregistrer)
│   ├── Calculateurs           LA liste des calculateurs (un seul endroit)
│   ├── Calculateur, Champ     un calculateur, un champ
│   └── Nombres                lire "3,5", écrire avec k/M/G
├── outils/calculs/
│   └── Formules               formules R3.05, R3.06, R3.07 (Java pur, testé)
├── outils/domaine/
│   ├── AnalyseDns             règles : nom valide, SPF, DMARC, certificat (testé)
│   └── DnsHttps               adresse de la requête + lecture du JSON
├── outils/antennes/
│   ├── LecteurCellule         lit l'antenne utilisée (TelephonyManager)
│   ├── QualiteSignal          niveau selon le RSRP (testé)
│   └── OpenCellId             adresse de la requête + lecture du JSON
├── outils/cve/
│   └── Nvd                    requêtes NVD, lecture du JSON, gravité (testé)
├── outils/vitesse/
│   └── Mesures                vitesse, moyenne, gigue (testé)
├── outils/ip/
│   ├── AdresseIpv4            calculs (masque, réseau, découpage…)
│   └── RipeStat               adresses de RIPEstat + lecture du JSON
├── reseau/
│   └── Reseau                 GET en HTTPS → texte ; date du certificat ; compter les octets
└── stockage/
    ├── Resultat               un résultat
    ├── Historique             liste des résultats
    └── Reglages               clés d'API
```

## Trajet d'une requête (cours p. 43-46)

```mermaid
sequenceDiagram
    participant P as Activité (thread principal)
    participant T as executor (thread d'arrière-plan)
    participant A as API

    P->>T: executor.execute(...)
    T->>A: Reseau.telecharger(url) — HTTPS GET
    A-->>T: texte JSON
    T->>T: RipeStat.lire...(json) — org.json
    T-->>P: runOnUiThread(...)
    P->>P: isDestroyed() ? sinon on affiche
```

- Pas de réseau dans le thread principal : Android lève `NetworkOnMainThreadException` (cours p. 43).
- Seul le thread principal touche à l'écran : retour avec `runOnUiThread` (cours p. 45).
- L'activité a pu disparaître entre-temps (rotation, retour) : on vérifie `isDestroyed()` (cours p. 45).
- Pas de réseau, serveur lent, erreur du serveur, réponse bizarre : un message simple, jamais de plantage (cours p. 43).

## Passage d'un écran à l'autre

```mermaid
flowchart LR
    Accueil --> IP[Calculateur IP]
    Accueil --> Domaine[Audit de domaine]
    Accueil --> Antennes[Antennes mobiles]
    Accueil --> Failles[Failles CVE]
    Accueil --> Vitesse[Test de débit]
    Accueil --> Calculs[Conversions et calculs]
    Calculs -->|id du calculateur| Calcul[Un calculateur]
    Accueil --> Historique
    Accueil --> Reglages[Réglages]
    Historique -->|id du résultat| Resultat[Résultat]
```

Chaque flèche est un `Intent` (cours p. 36). Vers `Résultat`, on passe seulement l'id (cours p. 39) : l'écran relit le résultat dans l'historique, donc ça marche même après une fermeture de l'appli (cours p. 41).

## Données gardées (cours p. 47-48)

Fichier `historique`, clé `resultats`, une liste JSON :

```json
[
  {
    "id": "identifiant unique",
    "outil": "ip",
    "date": 1767700000000,
    "saisie": "192.168.10.37/26",
    "resume": "192.168.10.0/26 · 62 machines",
    "lignes": [ { "nom": "Réseau", "valeur": "192.168.10.0/26" } ]
  }
]
```

Réécrite à chaque modification. Limite : 500 résultats. Si un jour c'est trop pour `SharedPreferences`, le passage à une base (Room, hors du cours) reste dans `stockage/`.
