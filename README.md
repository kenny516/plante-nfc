# Plante NFC — mini-projet Android

Créer une plante, préparer son tag NFC, scanner le pot et enregistrer un arrosage.

## Démarrage
1. Installer Android Studio avec le SDK Android 35 et sélectionner son JDK intégré (17 ou 21).
2. Ouvrir ce dossier **PlanteNFC** dans Android Studio, puis laisser Gradle synchroniser les fichiers (Internet nécessaire au premier lancement).
3. Brancher un téléphone Android 8.0 ou supérieur, activer le débogage USB et lancer **app**.
4. Ouvrir l’application et activer le NFC du téléphone. Le bouton de démonstration fonctionne aussi sur émulateur sans NFC.

## Créer une plante et son tag
1. Toucher **+ Ajouter une plante** ; saisir le nom et les conseils (facultatifs), puis enregistrer.
2. Toucher **Préparer le tag**, ou choisir **Plus tard**. La plante est déjà sauvegardée.
3. Sur un téléphone NFC activé : confirmer que le contenu du tag sera remplacé, puis approcher un tag NDEF réinscriptible. Le laisser près du téléphone jusqu’au résultat.
4. Après réussite : éloigner le tag, le coller sur le pot, puis le scanner à nouveau dans l’application.
5. En cas d’échec : réessayer depuis **Associer un tag NFC**, sans recréer la plante.
6. **Mes plantes** permet de retrouver les fiches sans tag. Deux pots portant le même nom ont des identifiants différents.

Le tag contient seulement `plante:<identifiant>`. Les noms et conseils sont enregistrés localement sur ce téléphone : un autre téléphone ne possède pas automatiquement les fiches. Un badge d’accès ou une carte bancaire ne remplace pas un tag NDEF réinscriptible.

Les anciens tags `plante:basilic` et `plante:menthe` restent compatibles. Aucune application d’écriture externe n’est nécessaire pour les nouvelles plantes.

## Fichiers du TP
- `docs/RAPPORT.md` : cas d’utilisation, acteurs, composants, commentaires des diagrammes et correspondance avec le barème.
- `docs/diagrammes/index.html` : ouvrir dans un navigateur pour voir et imprimer les six diagrammes.
- `docs/diagrammes/*.svg` : images autonomes ; `*.puml` : sources UML modifiables avec PlantUML.
- `docs/DEMONSTRATION.md` : scénario et vérifications manuelles.
- `app/src/main/java/mg/plantenfc/NfcReader.java` et `PlantTagParser.java` : partie NFC de l’exercice 3.

## Choix techniques
Java, interface Android native, SQLite locale, NFC en mode lecture/écriture. Aucun compte ni serveur. Deux plantes d’exemple sont initialisées au premier lancement ; vous pouvez créer les vôtres ; les arrosages persistent après fermeture. Le bouton démo utilise la même base que les scans réels. Les données sont propres à chaque téléphone et supprimées lors de la désinstallation.

## Vérification
Le SDK Android est disponible. La compilation et l’essai sur émulateur sont détaillés dans `docs/VERIFICATION-DESIGN.md`. La lecture NFC physique reste à tester sur téléphone. Le décodeur de texte NDEF possède un test autonome dans `tests/PlantTagParserTest.java`. Depuis ce dossier :

```powershell
javac -encoding UTF-8 -d tests/out app/src/main/java/mg/plantenfc/PlantTagParser.java tests/PlantTagParserTest.java
java -cp tests/out PlantTagParserTest
```

## Références officielles
- https://developer.android.com/reference/android/nfc/NfcAdapter
- https://developer.android.com/reference/android/nfc/tech/Ndef
- https://developer.android.com/build/releases/past-releases/agp-8-9-0-release-notes

## Régénérer les diagrammes UML

Depuis ce dossier, exécuter `python tools/render_diagrams.py`. Java et Python sont requis. Les sources `.puml` produisent les SVG et PNG avec PlantUML ; modifier les sources puis régénérer pour garder les images synchronisées.

Tests Android des nouvelles fonctions : voir `docs/VERIFICATION-CREATION.md`.

## Retours NFC (version 1.2)
Les résultats de scan sont maintenant explicites et visibles même en bas de page. Voir `docs/VERIFICATION-SCAN-UX.md`. L’APK prêt à transférer est copié dans `D:/M2/NFC/Plante-NFC.apk`.
