# Eventorias

Application Android pour **créer, organiser et partager des événements**. Elle se connecte par e-mail ou par compte Google, affiche la liste des événements en temps réel, permet de rejoindre un événement et envoie des rappels avant sa date.

Projet réalisé dans le cadre de la formation OpenClassrooms *Développeur d'application Android* (projet 15).

<p align="center">
  <img src="docs/screenshots/login.png" alt="Écran de connexion" width="19%" />
  <img src="docs/screenshots/event-list.png" alt="Liste des événements" width="19%" />
  <img src="docs/screenshots/event-detail.png" alt="Détail d'un événement" width="19%" />
  <img src="docs/screenshots/create-event.png" alt="Création d'un événement" width="19%" />
  <img src="docs/screenshots/profile.png" alt="Profil utilisateur" width="19%" />
</p>

## Fonctionnalités

- **Connexion** par e-mail ou compte Google (Firebase Authentication et FirebaseUI Auth).
- **Liste des événements** en temps réel, avec recherche, filtre par catégorie, tri par date et bouton de création.
- **Détail d'un événement** : image, date, heure, description, adresse, carte statique, auteur, compteur de participants et bouton « Je participe ».
- **Création d'un événement** : titre, description, date, heure, catégorie, adresse (géocodée), photo prise avec l'appareil ou choisie dans la galerie.
- **Profil** : nom, e-mail, avatar, activation des notifications et déconnexion.
- **Notifications** : messages Firebase Cloud Messaging et rappel local la veille d'un événement auquel on participe (WorkManager).
- États de **chargement** et d'**erreur** sur chaque écran, avec bouton « Réessayer ».
- Thème sombre, application disponible en anglais et en français.

## Architecture

MVVM avec le pattern Repository, en trois couches :

```
ui/            Écrans Jetpack Compose, ViewModels et état d'écran (StateFlow)
domain/        Modèles et interfaces des repositories (sans dépendance Android ni Firebase)
data/          Implémentations : Firestore, Firebase Auth, FCM, Cloudinary, géocodage, compression d'image
notifications/ Service FCM, planification des rappels (WorkManager)
di/            Modules Hilt
```

Choix principaux :

- **Un seul listener Firestore partagé** (`shareIn` avec `WhileSubscribed`) : changer d'onglet ne déclenche aucun nouvel appel réseau. La recherche et le tri se font en mémoire.
- Les repositories sont des **interfaces** injectées par Hilt, ce qui permet de les remplacer par de faux repositories dans les tests.
- Les photos sont **redimensionnées (1280 px) et compressées** avant l'envoi.

## Technologies

| Domaine | Choix |
|---|---|
| Langage, UI | Kotlin 2.4, Jetpack Compose (BOM 2026.09.00), Material 3 |
| Navigation | Navigation Compose (routes typées) |
| Injection | Hilt 2.60 (KSP) |
| Asynchrone | Coroutines, Flow |
| Backend | Firebase : Authentication, Cloud Firestore, Cloud Messaging (BoM 35.2.0), FirebaseUI Auth 10 |
| Tâches planifiées | WorkManager 2.12 |
| Réseau, images | Retrofit 3 et kotlinx.serialization, Coil 3 |
| Tests | JUnit 4, kotlinx-coroutines-test, Turbine, Compose UI Test, Hilt testing, WorkManager testing |
| Build | AGP 9.5, minSdk 24, compileSdk et targetSdk 37, R8 en release |

## Services externes

Le projet fonctionne entièrement sur le **plan gratuit Firebase (Spark)**, ce qui impose deux choix :

- **Photos des événements** : Cloud Storage n'est plus disponible sur le plan Spark. Les photos sont envoyées vers **Cloudinary** (preset d'envoi non signé) et seule leur URL est stockée dans Firestore. L'envoi est derrière l'interface `ImageUploader` : passer à Firebase Storage ne demande de changer qu'une classe.
- **Notifications** : sans Cloud Functions, les rappels sont programmés **localement avec WorkManager**, et les annonces sont envoyées depuis la console Firebase vers le sujet `events`.

La **carte statique** de la page de détail vient de l'API Geoapify (données OpenStreetMap).

## Installation

Prérequis : Android Studio récent, un projet Firebase (Gradle télécharge seul le JDK 25 demandé par le projet).

1. **Cloner** le dépôt et l'ouvrir dans Android Studio.
2. **Firebase** : créer un projet, y ajouter l'application Android `com.openclassrooms.eventorias`, activer Authentication (e-mail et Google), Cloud Firestore et Cloud Messaging, puis placer le fichier `google-services.json` dans `app/`.
3. **Règles Firestore** : publier le contenu de [`firestore.rules`](firestore.rules) dans la console Firebase.
4. **Clés** : ajouter dans `local.properties` (fichier non versionné) :

   ```properties
   GEOAPIFY_API_KEY=votre_cle_geoapify
   CLOUDINARY_CLOUD_NAME=votre_cloud_cloudinary
   CLOUDINARY_UPLOAD_PRESET=votre_preset_non_signe
   ```

5. **Lancer** l'application sur un émulateur avec Google Play (le géocodage d'adresse en a besoin) ou sur un appareil.

## Tests

```bash
# Tests unitaires (JVM)
./gradlew testDebugUnitTest

# Tests d'interface (émulateur ou appareil connecté)
./gradlew connectedDebugAndroidTest
```

- **87 tests unitaires** : ViewModels, validation, planification des rappels, synchronisations (topic, rappels, identifiant d'installation), envoi d'image.
- **54 tests d'interface** : composants et écrans testés avec Compose UI Test, parcours complets avec Hilt et de faux repositories, travail de rappel et planification WorkManager.

Rapports HTML générés dans `app/build/reports/tests/testDebugUnitTest/index.html` et `app/build/reports/androidTests/connected/debug/index.html`.

## Build de production

```bash
./gradlew assembleRelease
```

Le build release est **minifié et obfusqué par R8** (le fichier `mapping.txt`, dans `app/build/outputs/mapping/release/`, permet de décoder une trace d'erreur). L'APK produit n'est pas signé : il faut configurer une clé de signature pour le distribuer.

## Accessibilité

- Description pertinente sur les images et icônes informatives, éléments de liste regroupés pour TalkBack, rôles et états exposés, titres marqués.
- Zones tactiles d'au moins 48 dp, tailles de texte en `sp` (l'interface suit la taille de police du système, y compris à 200 %).
- Texte avec un contraste d'au moins 4,5:1 sur le thème sombre.
- États de chargement et d'erreur annoncés aux lecteurs d'écran.

## Sécurité

- Clés d'API dans `local.properties` (ignoré par git), exposées par `BuildConfig`.
- Règles Firestore strictes : authentification obligatoire, écriture réservée à l'auteur, profils privés, types et longueurs validés.
- Sauvegarde automatique Android désactivée, code obfusqué en release.

## Structure du dépôt

```
app/                      Module de l'application
  src/main/               Code source et ressources
  src/test/               Tests unitaires
  src/androidTest/        Tests d'interface
  src/sharedTest/         Faux repositories partagés par les deux types de tests
docs/screenshots/         Captures d'écran de ce fichier
firestore.rules           Règles de sécurité Firestore
```
