# Planning

Chaque étape = un ticket dans le jalon correspondant. Dates = objectifs. Rendu de la SAÉ : fin janvier 2027 (jour exact donné par l'IUT).

## v0.1.0 : rendu de la SAÉ (fin janvier 2027)

| Semaine du | Étape | Fini quand |
|---|---|---|
| 7 déc. 2026 | Projet Android, dossiers du code, textes fr/en, écrans Accueil, Réglages, Historique, Résultat | l'appli s'ouvre, tous les écrans sont accessibles |
| 14 déc. 2026 | `Reseau` et stockage (historique, réglages) | un appel à RIPEstat s'affiche et survit à un redémarrage |
| 21 déc. 2026 | Calculateur IP : calculs, découpage, RIPEstat | les exemples du cahier des charges donnent les bonnes réponses |
| 11 déc. 2026 | Conversions et calculs (R3.05, R3.06, R3.07) | les tests des formules passent, les exemples donnent les valeurs des TD |
| 14 déc. 2026 | Audit de domaine, antennes, failles (CVE), test de débit | code fait, tests de la logique passent ; reste l'essai sur téléphone |
| 4 janv. 2027 | Audit de domaine : 6 vérifications et note | testé sur 5 vrais domaines, mêmes réponses que `dig` sur un PC |
| 11 janv. 2027 | Antennes mobiles : `CellInfo`, jauges, OpenCelliD | mesuré chez moi et à l'IUT, enregistré, visible dans l'historique |
| 18 janv. 2027 | Erreurs et cas limites : pas de réseau, mauvaise saisie, pas de clé, rotation | rien ne plante dans la liste ci-dessous |
| 25 janv. 2027 | Rapport PDF, archive sans clé, APK signé sur GitHub, captures dans le README | rendu sur Arche |

Avant le rendu :

- [ ] Au moins 3 activités, des Intents entre elles, ConstraintLayout partout
- [ ] Tous les textes en anglais et en français
- [ ] Marche en 4G et en Wi-Fi, message clair sans réseau
- [ ] Historique toujours là après fermeture de l'appli et redémarrage du téléphone
- [ ] Aucune clé, mot de passe ou adresse perso dans l'archive ni dans le dépôt
- [ ] Le rapport explique les choix (API, stockage, permissions) et leurs limites

## Après janvier

- Option : envoyer ses mesures à OpenCelliD
- Mesure de la vitesse d'envoi (montante)
