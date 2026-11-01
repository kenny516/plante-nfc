# Version 1.2 — visibilité des retours NFC

Problème observé sur téléphone : le message « tag incompatible » était affiché dans une zone discrète de la page et passait inaperçu. Le rappel de détection fonctionnait ; ce retour ne permet pas d’affirmer que tous les tags sont compatibles.

Corrections : fenêtre immédiate et panneau ambre pour les erreurs, message explicite confirmant la détection, distinction entre support incompatible/tag non préparé/plante absente, accès à la collection pour préparer le tag, guide de scan et réglages NFC, panneau vert et défilement vers la fiche en cas de réussite. Les résultats n’utilisent pas uniquement la couleur. Une fenêtre identique déjà affichée n’est pas empilée.

Validation : compilation application/tests réussie ; test ajouté avant correction reproduisant l’absence de fenêtre ; test final sur émulateur passé pour le formulaire, la collection, les messages NFC indisponible/incompatible/non préparé/plante absente et la fiche connue. Les retours NFC ont été injectés dans les rappels de l’interface : ce test vérifie la présentation et les actions, pas la communication radio réelle. Les tests de données et de messages NDEF passent aussi.

APK stable : `D:/M2/NFC/Plante-NFC.apk`. Installer comme mise à jour pour conserver les données ; ne pas désinstaller l’ancienne version.

Captures : `screenshots/scan-incompatible.png` et `screenshots/scan-reussi.png`.
