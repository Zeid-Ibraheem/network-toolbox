# Écrans

Style : sombre, sobre, de la couleur seulement quand ça veut dire quelque chose (vert = bon, orange = à vérifier, rouge = problème). Tous les écrans en ConstraintLayout (cours p. 29), tous les textes dans `strings.xml` (cours p. 24-25).

Les captures d'écran remplaceront ces descriptions au fur et à mesure.

## Accueil

- Barre du haut avec le nom de l'appli, puis une carte par outil sur deux colonnes (petite étiquette, nom, description d'une ligne) : **Calculateur IP**, **Audit de domaine**, **Antennes mobiles**, **Failles connues**, **Test de débit**, **Conversions et calculs**.
- En dessous : **Historique** et **Réglages**, puis le numéro de version.

Tous les écrans ont la même barre du haut (titre, flèche retour, drapeau de la langue, ressources du BUT en lien sous le titre). Depuis Android 15, l'appli est dessinée jusqu'aux bords de l'écran : `Ecran.preparer` décale le contenu sous l'heure, au-dessus de la barre de navigation et du clavier.

## Calculateur IP

- Un champ : adresse avec `/préfixe` ou masque. Une saisie fausse est signalée sous le champ pendant la frappe.
- Résultats juste dessous : réseau, diffusion, première et dernière machine, nombre de machines, masque, masque inverse, type.
- **Découper** : « combien de sous-réseaux ? » et « combien de machines minimum ? » → la liste des plages.
- **Propriétaire** (adresse publique) : bloc annoncé, réseau (AS), détenteur, attribution (RIPEstat).
- **Mon IP** : remplit le champ avec l'adresse publique du téléphone.
- **Enregistrer** : ajoute le calcul à l'historique.

## Audit de domaine

- Un champ : nom de domaine (on peut coller une adresse web, elle est nettoyée).
- **Vérifier** : une note sur 6, puis 6 lignes, chacune avec ✓ (bon), ! (à vérifier) ou ✗ (problème) et une phrase simple :
  - adresses (A, AAAA)
  - serveurs mail (MX)
  - SPF : qui a le droit d'envoyer du mail pour ce domaine
  - DMARC : que faire des faux mails (`none`, `quarantine`, `reject`)
  - DNSSEC : les réponses sont-elles signées
  - certificat HTTPS : jours avant expiration
- **Enregistrer** : dans l'historique.

## Antennes mobiles

- **Mesurer** : la première fois, Android demande la permission de localisation (obligatoire pour lire l'antenne).
- Résultat : réseau (4G/5G) et opérateur, RSRP avec un niveau, RSRQ, SINR, MCC/MNC, zone, cellule, canal.
- Avec une clé OpenCelliD : position de l'antenne et portée estimée ; **Voir sur une carte** ouvre Google Maps dans le navigateur.
- Sans clé : le signal s'affiche, la position renvoie aux réglages.

## Failles connues (CVE)

- Un champ : équipement ou logiciel. **Chercher** : nombre total de failles, puis les 20 plus récentes (identifiant, note, gravité, date, description).
- **Enregistrer** : dans l'historique.

## Test de débit

- Un champ : taille du fichier de test (Mo). **Lancer** : connexion, temps de réponse (meilleur et moyen), gigue, vitesse de téléchargement, données utilisées.
- En 4G, le fichier compte dans le forfait : c'est écrit sur l'écran.

## Conversions et calculs

- Liste (`RecyclerView`) des 12 calculateurs, avec une phrase et la ressource du cours.
- Un écran commun pour tous : il reçoit l'id du calculateur dans l'Intent (cours p. 39), affiche ses champs (jusqu'à 10) et cache les autres.
- Champs pré-remplis avec des valeurs d'exemple ; virgule ou point acceptés.
- **Calculer** : résultats alignés, ou un message clair (champ vide, pas un nombre, valeur impossible).
- **Enregistrer** : saisie et résultats dans l'historique.

## Site web

- Champ (nom ou adresse du site), bouton **Vérifier**.
- Note sur 6 en gros, puis adresse finale et code HTTP, les 6 en-têtes ✓ ou ✗, le serveur. **Enregistrer**.

## Wi-Fi

- Bouton **Mesurer** (demande la localisation la première fois, pour le nom du réseau).
- Signal en gros et en couleur, puis réseau, borne, bande et canal, norme, débit du lien, IPv4, IPv6, passerelle, DNS. **Enregistrer**.

## Ping et ports

- Champs : machine, port du ping (443), liste de ports (12 courants par défaut).
- **Ping (5 essais)** : temps moyen en gros, puis meilleur, pire, gigue, perte, résolution DNS.
- **Tester les ports** : nombre de ports ouverts en gros, puis chaque port ✓ ouvert, ✗ fermé, ! filtré. **Enregistrer**.

## Fiches

- Un bouton par fiche : ports, masques, OSI, codes HTTP, bandes 4G/5G, Wi-Fi. La fiche s'ouvre dans un bloc.

## Historique

- `RecyclerView` (cours p. 31-35) : chaque résultat, du plus récent au plus ancien, avec l'outil, le résumé et la date.
- Clic → **Résultat**. Appui long → supprimer (avec confirmation).

## Résultat

- Commun à tous les outils : outil, date, saisie, toutes les valeurs.
- **Partager** (intent implicite, cours p. 37-38) et **Supprimer**.

## Réglages

- Clé OpenCelliD, clé NVD plus tard.
- **Vider l'historique**, avec confirmation.
