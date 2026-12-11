# Écrans

Style : sombre, sobre, de la couleur seulement quand ça veut dire quelque chose (vert = bon, orange = à vérifier, rouge = problème). Tous les écrans en ConstraintLayout (cours p. 29), tous les textes dans `strings.xml` (cours p. 24-25).

Les captures d'écran remplaceront ces descriptions au fur et à mesure.

## Accueil

- Nom de l'appli, puis un gros bouton par outil : **Calculateur IP**, **Audit de domaine**, **Antennes mobiles**.
- En bas : **Historique** et **Réglages**.

## Calculateur IP

- Un champ : adresse avec `/préfixe` ou masque. Une saisie fausse est signalée sous le champ pendant la frappe.
- Résultats juste dessous : réseau, diffusion, première et dernière machine, nombre de machines, masque, masque inverse, type.
- **Découper** : « combien de sous-réseaux ? » et « combien de machines minimum ? » → la liste des plages.
- **Propriétaire** (adresse publique) : bloc annoncé, réseau (AS), détenteur, attribution (RIPEstat).
- **Mon IP** : remplit le champ avec l'adresse publique du téléphone.
- **Enregistrer** : ajoute le calcul à l'historique.

## Audit de domaine

- Un champ : nom de domaine.
- Une liste de vérifications, chacune avec une pastille de couleur et une phrase :
  - adresses (IPv4, IPv6)
  - serveurs mail (MX)
  - SPF : qui a le droit d'envoyer du mail pour ce domaine
  - DMARC : que faire des faux mails (`none`, `quarantine`, `reject`)
  - DNSSEC : les réponses sont-elles signées
  - certificat : jours avant expiration
- Une note sur 6 en haut.

## Antennes mobiles

- Demande la permission de localisation la première fois, en expliquant pourquoi.
- **Maintenant** : type de réseau, opérateur, antenne, bande, RSRP, RSRQ, SINR, avec jauges.
- **Où** : position estimée de l'antenne et distance (OpenCelliD), antennes autour.
- **Enregistrer** : garde la mesure avec l'heure et le lieu.
- Sans clé OpenCelliD : la partie « Maintenant » marche, la partie « Où » renvoie aux réglages.

## Conversions et calculs

- Liste (`RecyclerView`) des 12 calculateurs, avec une phrase et la ressource du cours.
- Un écran commun pour tous : il reçoit l'id du calculateur dans l'Intent (cours p. 39), affiche ses champs (jusqu'à 10) et cache les autres.
- Champs pré-remplis avec des valeurs d'exemple ; virgule ou point acceptés.
- **Calculer** : résultats alignés, ou un message clair (champ vide, pas un nombre, valeur impossible).
- **Enregistrer** : saisie et résultats dans l'historique.

## Historique

- `RecyclerView` (cours p. 31-35) : chaque résultat, du plus récent au plus ancien, avec l'outil, le résumé et la date.
- Clic → **Résultat**. Appui long → supprimer (avec confirmation).

## Résultat

- Commun à tous les outils : outil, date, saisie, toutes les valeurs.
- **Partager** (intent implicite, cours p. 37-38) et **Supprimer**.

## Réglages

- Clé OpenCelliD, clé NVD plus tard.
- **Vider l'historique**, avec confirmation.
