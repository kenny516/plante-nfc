# Démonstration et recette manuelle

Matériel : téléphone Android NFC, un tag NDEF, projet installé. Le bouton démo permet de tester les écrans sans NFC mais ne valide pas la lecture réelle.

| Essai | Résultat attendu | Résultat constaté |
|---|---|---|
| Premier lancement | Consigne de scan ; arrosage désactivé | À tester |
| Basilic · démo | Fiche basilic, mode démo explicite | À tester |
| Scanner texte `plante:basilic` | Fiche basilic | À tester |
| Scanner texte `plante:menthe` | Fiche menthe distincte | À tester |
| Arroser puis annuler | Date inchangée | À tester |
| Arroser puis confirmer | Nouvelle date affichée | À tester |
| Fermer et relancer, rouvrir la plante | Date conservée | À tester |
| Tourner le téléphone | Plante sélectionnée conservée | À tester |
| Scanner `plante:inconnue` | Message, arrosage désactivé | À tester |
| Scanner un texte quelconque ou une URL | Message de format attendu | À tester |
| Retirer trop tôt le tag | Message d’erreur puis nouveau scan possible | À tester |
| NFC désactivé, puis retour des paramètres | Consigne puis lecture réactivée | À tester |
| Téléphone sans NFC / émulateur | Message et démo utilisable | À tester |

Présentation courte : expliquer le problème ; montrer le tag et l’architecture ; scanner le basilic ; enregistrer un arrosage ; relancer pour montrer la persistance ; expliquer les deux tables et le code NFC. Ajouter au rapport des captures de la fiche avant et après arrosage.

## Création et écriture intégrées (version 1.1)
Utiliser désormais **+ Ajouter une plante**, puis **Préparer le tag**. Le parcours complet et la recette matérielle figurent dans `VERIFICATION-CREATION.md`. La préparation par application externe reste facultative pour les tags d’exemple.

## Version 1.2 — résultats de scan visibles
- Un tag incompatible affiche immédiatement « Tag détecté, mais incompatible » avec une explication ; le panneau du lecteur passe en ambre.
- Un tag vierge ou sans identifiant propose « Choisir une plante » pour le préparer.
- Une plante absente affiche un message expliquant que les fiches sont locales au téléphone.
- Un scan connu ouvre la fiche et fait défiler la page jusqu’à elle.
- Le bouton « Comment scanner un pot ? » explique le geste et permet d’ouvrir les réglages NFC.

La fenêtre de résultat reste visible jusqu’à sa fermeture. Les doublons identiques ne s’empilent pas pendant qu’elle est ouverte.
