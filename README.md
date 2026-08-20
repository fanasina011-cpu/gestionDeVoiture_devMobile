# Gestion Voitures — Projet 7 v3.0 (Android / Java)

Troisième itération du projet CRUD **VOITURE**. Cette version ajoute la sélection
multiple, l'export/import CSV, un écran de statistiques et un suivi de contrôle
technique — et **retravaille en profondeur l'ergonomie du formulaire d'ajout /
modification**, le point d'entrée le plus utilisé de l'application.

## Ouvrir le projet
1. Décompressez le zip.
2. Ouvrez **Android Studio** → `File > Open` → sélectionnez le dossier `VoitureApp`.
3. Laissez Gradle synchroniser (il régénère `gradle-wrapper.jar` automatiquement).
4. Lancez sur un émulateur ou un appareil (API 24+).

## Nouveautés v3

### 🎯 Formulaire d'ajout/modification repensé (UI/UX)
C'est le principal chantier de cette version :
- **Sections visuelles claires** dans des cartes distinctes : *Informations
  principales* (nom, marque, carburant), *Caractéristiques* (couleur, immat,
  prix, km), *Dates & suivi* (mise en circulation, prochain contrôle technique).
  Un formulaire long reste lisible quand il est découpé en blocs cohérents.
- **Bouton "Enregistrer" fixe** en bas de l'écran (hors de la zone de défilement) :
  toujours accessible d'un pouce, peu importe où l'utilisateur se trouve dans le
  formulaire — évite d'avoir à remonter tout en haut pour valider.
- **Validation en temps réel** : le message d'erreur sur un champ disparaît dès
  que l'utilisateur recommence à taper, au lieu de rester affiché jusqu'à la
  prochaine tentative d'enregistrement.
- **Texte d'aide contextuel** (`helperText`) sous les champs Modèle et Contrôle
  technique, pour guider sans surcharger l'interface.
- **Icônes calendrier cliquables** en fin de champ (`endIcon`) pour les deux
  dates, en plus du clic sur le champ entier — zone tactile plus large.
- Favori accessible directement dans le formulaire (badge étoile flottant sur
  la photo), sans repasser par la fiche détail.

### 📊 Écran Statistiques (nouveau)
Cartes de synthèse (nombre de voitures, prix moyen, valeur totale, alertes de
contrôle technique dépassé) + diagrammes en barres "faits maison" (`BarChartView`,
`Canvas` natif, sans dépendance externe) montrant la répartition par marque et
par carburant.

### ✅ Sélection multiple
Appui long sur une voiture pour entrer en mode sélection : une barre contextuelle
apparaît en bas avec le nombre d'éléments sélectionnés et deux actions groupées
— *Favoris* et *Supprimer* — plus un bouton de fermeture. Le bouton retour du
téléphone quitte proprement le mode sélection.

### 📤 Export / 📥 Import CSV
Depuis les Paramètres : export de toutes les voitures vers un fichier `.csv`
(partagé via la fenêtre de partage Android grâce à un `FileProvider`), et import
d'un fichier CSV pour restaurer ou fusionner des données. Utile comme sauvegarde
manuelle en l'absence de synchronisation cloud.

### 🔧 Suivi du contrôle technique
Nouveau champ *Prochain contrôle technique*. S'il est dépassé, un badge rouge
"⚠ Contrôle dépassé" apparaît sur la carte dans la liste et sur la fiche détail,
et l'écran Statistiques comptabilise les véhicules concernés.

### 🏷️ Filtre par marque
Rangée de chips déroulante horizontalement, générée dynamiquement à partir des
marques réellement présentes en base, en complément du filtre Favoris.

### 🗄️ Migration de schéma réelle
`DatabaseHelper.onUpgrade()` utilise désormais de vraies instructions
`ALTER TABLE` par palier de version (v1→v2→v3) plutôt qu'un `DROP TABLE`,
pour illustrer une migration SQLite propre sans perte de données.

## Architecture (fichiers ajoutés en v3)
- `CsvHelper.java` — sérialisation/désérialisation CSV.
- `BarChartView.java` — vue personnalisée pour les diagrammes en barres.
- `StatsActivity.java` + `activity_stats.xml` — écran Statistiques.
- `res/xml/file_paths.xml` + `<provider>` dans le manifest — partage de fichiers
  sécurisé (FileProvider) pour l'export CSV.

## Principes d'ergonomie appliqués (rappel + ajouts v3)
- **Groupement visuel** : cartes thématiques dans le formulaire plutôt qu'une
  longue liste de champs indifférenciée.
- **Accessibilité du contrôle principal** : bouton d'action primaire toujours
  visible et atteignable, quelle que soit la position de défilement.
- **Feedback continu** : erreurs qui se corrigent en direct, badges visuels
  pour les alertes (contrôle technique dépassé), Snackbar avec annulation.
- **Reconnaissance plutôt que rappel** : listes déroulantes et chips pour les
  champs à choix limité, plutôt que la saisie libre.
- **Contrôle utilisateur** : le mode sélection peut être quitté à tout moment
  (bouton dédié ou retour physique), les actions destructives restent confirmées.

## Base de données
SQLite locale (`voitures.db`), table `VOITURE`, schéma version 3 avec migration
automatique depuis les versions précédentes.
