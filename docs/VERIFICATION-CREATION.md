# Vérification — création et écriture NFC

Version 1.1, 1 novembre 2026.

## Résultats constatés
- Compilation finale application et tests Android : BUILD SUCCESSFUL.
- Installation de l’APK sur l’émulateur : Success.
- Neuf vérifications des données et de la préparation NFC : noms Unicode et espaces, deux pots de même nom avec UUID distincts, liste, persistance après réouverture, aller-retour message NDEF Text, refus logique d’un tag verrouillé/trop petit, capacité suffisante, nom vide refusé.
- Parcours réel de l’interface automatisé sur émulateur : ouverture du formulaire, erreur de nom vide, saisie et sauvegarde du nom et des conseils, choix « Plus tard », ouverture de la fiche depuis « Mes plantes », message « NFC indisponible » et fermeture du message.
- Les données créées par ces tests sont retirées après chaque exécution.
- Captures du formulaire et du message sans NFC : `screenshots/creation-form.png`, `screenshots/creation-nfc-indisponible.png`.
- Diagrammes UML actualisés ; six sources et rendus générés sans erreur.

## Limite
L’émulateur ne permet pas de valider l’écriture physique. L’inscriptibilité/capacité sont testées au niveau de la logique ; aucune écriture NFC matérielle n’est déclarée testée.

## Recette sur téléphone NFC
1. Installer l’APK par-dessus la version précédente ; vérifier que les anciennes fiches et dates sont conservées.
2. Créer une plante et préparer un tag NDEF réinscriptible après confirmation du remplacement du contenu.
3. Après succès, éloigner le tag puis le scanner : vérifier nom et conseils.
4. Enregistrer un arrosage et relancer l’application : vérifier la date.
5. Vérifier un tag en lecture seule, un tag trop petit, un tag vierge formatable et un retrait pendant l’écriture.
6. En cas d’échec, vérifier que la plante reste dans Mes plantes et réessayer avec un tag adapté.
7. Annuler l’attente, puis scanner : vérifier qu’aucune écriture n’est armée. Une écriture déjà commencée peut se terminer.
8. Quitter l’activité ou tourner l’écran pendant l’attente : l’écriture doit être désarmée et doit être relancée explicitement.

## Relancer les tests
Depuis le dossier du projet : `gradlew.bat :app:assembleDebug :app:assembleDebugAndroidTest`.
Installer les APK app et androidTest avec adb, puis exécuter :
`adb shell am instrument -w mg.plantenfc.test/mg.plantenfc.FeatureTest`.
Le test du parcours sans NFC doit être exécuté sur un émulateur dépourvu de NFC.
