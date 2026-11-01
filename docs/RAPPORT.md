# Plante NFC — carnet d’arrosage

Auteur : à compléter. Date de présentation : à compléter.

## Exercice 1 — cas d’utilisation (6 points)
Une personne entretient plusieurs plantes et souhaite retrouver rapidement leur fiche et savoir quand elle les a arrosées. Un tag NFC est collé sur chaque pot. Le jardinier ouvre l’application Android et approche son téléphone du tag. L’application lit un identifiant, retrouve la plante dans sa base locale et affiche son nom, ses conseils et la date du dernier arrosage. Après avoir arrosé, le jardinier touche le bouton prévu et confirme ; la date est enregistrée.

Le NFC relie directement le pot physique à sa fiche, sans rechercher son nom dans une liste. L’intérêt est la consultation rapide d’un historique personnel. L’originalité est modeste : l’application applique le NFC à un objet du quotidien. Le projet reste volontairement petit pour faciliter sa réalisation et sa présentation.

Périmètre réalisé : création de plantes (nom et conseils), collection locale, association d’un tag NDEF en écriture, lecture des tags, consultation et enregistrement d’arrosages ; deux plantes d’exemple (basilic et menthe). Un mode démo permet d’ouvrir le basilic sans tag. Les conseils sont des exemples et aucun rappel automatique n’est calculé.

## Exercice 2 — conception (8 points)

### Architecture générale
Voir `diagrammes/01-architecture.svg` et sa source UML. Le tag est passif et contient un texte NDEF tel que `plante:basilic`. Le téléphone lit ce texte, extrait `basilic` puis interroge SQLite. Les informations de la plante et les dates restent sur le téléphone. Le fonctionnement courant est hors ligne.

### Acteur
Le **jardinier** est l’unique acteur utilisateur. Il consulte une plante et enregistre ses arrosages. Le tag est un support technique, pas un utilisateur. Le jardinier prépare directement le tag depuis la fiche de la plante, après confirmation.

### Cas d’utilisation
Voir `diagrammes/02-cas-utilisation.svg`. La consultation normale inclut le scan NFC. Enregistrer un arrosage exige qu’une plante connue soit affichée. Le mode démo est un chemin indépendant du scan.

### Composants logiciels par plateforme
| Plateforme | Composant | Rôle |
|---|---|---|
| Android / Java | MainActivity | Affiche la fiche, reçoit les actions, confirme l’arrosage |
| Android / Java | NfcReader | Active la lecture, écrit les identifiants sur les tags et ferme les connexions |
| Java | PlantTagParser | Décode le texte NDEF UTF-8 ou UTF-16 et valide le préfixe |
| Android / SQLite | PlantDatabase | Crée les tables et les plantes, liste les fiches, enregistre les arrosages |
| Tag NFC | Enregistrement NDEF Text | Contient l’identifiant de la plante |
| Téléphone, outil externe | Application d’écriture de tags | Optionnel pour les anciens tags ; remplacé par l’association intégrée |

### Séquence
Le scan et l’enregistrement sont séparés : `03-sequence.svg` décrit la lecture et la consultation, `05-sequence-arrosage.svg` décrit la confirmation et la sauvegarde. Les lignes de vie, messages asynchrones, activations, alternatives et multiplicités utilisent les notations UML.

Voir `diagrammes/03-sequence.svg` ; la source `.puml` détaille aussi les alternatives. La lecture NFC s’effectue dans le rappel Android, puis le résultat est transmis au fil d’affichage. Le décodeur vérifie le format avant de chercher la plante. Un tag invalide affiche une erreur ; une plante absente désactive le bouton. Après confirmation, l’application ajoute un arrosage et recharge la dernière date.

### Modèle des données
Voir `diagrammes/04-modele-donnees.svg`. **Plante** possède une clé texte, un nom et un conseil. **Arrosage** possède une clé numérique, une clé étrangère vers Plante et une date en millisecondes. Une plante possède zéro à plusieurs arrosages ; un arrosage concerne exactement une plante. La date affichée est obtenue par `MAX(date_ms)`. SQLite applique la contrainte de clé étrangère.

### Cohérence et convivialité
Le même identifiant relie le tag et la clé primaire de la plante. Une seule fiche et un seul bouton d’action limitent les manipulations. Une confirmation évite les enregistrements accidentels. L’absence de réseau simplifie la démonstration ; elle implique aussi que l’historique n’est pas partagé entre téléphones.

## Exercice 3 — implémentation NFC (6 points)
Le mode choisi est **lecture/écriture**, utilisé pour les deux opérations. Présenter `NfcReader.java` et `PlantTagParser.java`, ainsi que la permission NFC du manifeste. `enableReaderMode` est appelé à la reprise de l’activité ; la lecture est désactivée à sa mise en pause. Le lecteur accepte les enregistrements NDEF Text ; le décodeur extrait la langue et choisit UTF-8 ou UTF-16 selon l’octet de statut. La connexion est fermée dans `finally`, y compris après une erreur. Les résultats reviennent sur le fil d’affichage avec `runOnUiThread`.

## Avant remise
- Compléter l’auteur et adapter la rédaction à votre présentation.
- Ouvrir le projet dans Android Studio et compiler.
- Effectuer les essais de `DEMONSTRATION.md` sur téléphone NFC.
- Ajouter des captures réelles et les résultats constatés ; ne pas annoncer les essais physiques comme réalisés avant cela.
- Vérifier le format et la date de remise auprès de l’enseignant.

Le sujet fourni décrit une évaluation par les pairs d’entraînement : 6 + 8 + 6 points, deux travaux à évaluer, délai annoncé d’une semaine sans date de départ précisée.

## Extension : création et écriture NFC
Le nom est obligatoire (80 caractères maximum), les conseils facultatifs (500 maximum). L’identifiant UUID est indépendant du nom, ce qui distingue deux pots de même nom. Le schéma SQLite est inchangé, donc les données existantes sont conservées lors de la mise à jour.

Voir `diagrammes/06-sequence-creation-tag.svg`. Une plante est sauvegardée avant l’écriture ; l’utilisateur peut préparer son tag plus tard depuis la collection. Après confirmation du remplacement du contenu du tag, le prochain scan écrit un enregistrement NDEF Text français `plante:<id>`. Le lecteur vérifie l’inscriptibilité et la capacité, écrit puis relit un tag NDEF pour confirmer le contenu. Un tag vierge exposant NdefFormatable est formaté ; un nouveau scan est demandé pour vérifier. Les connexions sont fermées dans finally. L’attente est désarmée après un tag, à l’annulation ou lorsque l’activité passe en pause ; une écriture déjà commencée peut néanmoins se terminer.

Les identifiants sont stockés sur le tag ; les fiches restent propres au téléphone. Les essais matériels NFC doivent être réalisés avant de déclarer la recette physique complète.
