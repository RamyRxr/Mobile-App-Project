# EventPass — Application Mobile de Gestion & Réservation d'Événements

Projet de Développement Mobile — Android natif (Kotlin + Jetpack Compose) avec base de données **SQLite** locale (`SQLiteOpenHelper`, SQL explicite).

## 1. Présentation

EventPass permet de découvrir, rechercher, filtrer et réserver des événements, ainsi que de créer et gérer ses propres événements selon le rôle de l'utilisateur.

| Accueil | Explorer | Détail | Billet |
|---------|----------|--------|--------|
| ![Accueil](docs/screenshots/accueil.png) | ![Explorer](docs/screenshots/explorer.png) | ![Détail d'un événement](docs/screenshots/detail.png) | ![Billet avec code QR](docs/screenshots/billet.png) |

| Rôle | Permissions |
|------|-------------|
| **Administrateur** | Accès complet : tous les événements, gestion des utilisateurs et des rôles, suppression de tout contenu |
| **Organisateur** | Créer, modifier, publier/annuler et supprimer **ses** événements, consulter les réservations de ses événements |
| **Client** | Consulter les événements publiés, réserver/annuler une place, gérer son profil et ses réservations |

## 2. Couverture des fonctionnalités obligatoires

| Exigence du cahier des charges | Implémentation |
|--------------------------------|----------------|
| Inscription / connexion / déconnexion | `LoginScreen`, `RegisterScreen`, `AuthViewModel`, `UserRepository`, `SessionManager` |
| Consultation & modification du profil, mot de passe, suppression de compte | `ProfileScreen`, `ProfileViewModel`, `UserRepository` |
| Gestion de différents rôles | `Role` (`ADMIN`, `ORGANIZER`, `CLIENT`), écran `UsersScreen` (admin), contrôle dans les repositories |
| Authentification, session, contrôle d'accès | Session SharedPreferences (identifiant + rôle uniquement), gardes de navigation et vérifications métier |
| CRUD de l'entité principale (événements) | `EventRepository`, `EventListScreen`, `EventDetailScreen`, `EventFormScreen` |
| Formulaires et validation | `Validators` (champs obligatoires, formats, mots de passe, dates, capacité, prix) + messages d'erreur et Snackbars |
| Recherche | Mot-clé sur titre, description, catégorie, lieu et organisateur (requête SQL paramétrée) |
| Filtrage et tri | Catégorie, période (à venir, 7 prochains jours, ce mois-ci, passés), statut et organisateur ; tri par date, titre, prix ou catégorie (croissant/décroissant) |
| Interfaces obligatoires | Écran de démarrage, connexion/inscription, accueil, navigation, liste/détails, formulaires ajout/modification, profil |
| Base de données & séparation des couches | `data/db`, `data/model`, `data/repository`, `util`, `ui` (Compose + ViewModels) |
| Cohérence & gestion d'erreurs | Contraintes SQL (FK, CHECK, UNIQUE), transactions, `Result<T>` et messages utilisateur |

**Bonus :** réservations avec contrôle de capacité et annulation/réservation ultérieure, billet numérique avec code QR, liste des participants avec la référence de leur billet, gestion des rôles par l'administrateur, données de démonstration, thème clair / sombre / système au choix dans le profil, affiches dessinées par l'application pour chaque catégorie, icônes `AutoMirrored` pour RTL.

## 3. Architecture

> Le code garde le nom interne d'origine, `evently` (package, classes, fichier de base de données). Seul le nom affiché est EventPass.

```
app/src/main/java/com/hqp/evently/
├── MainActivity.kt                 # Hôte Compose
├── EventlyApplication.kt           # Conteneur de dépendances
├── AppContainer.kt                 # Instance unique DB + repositories
├── data/
│   ├── db/                         # DatabaseContract, EventlyDbHelper (SQLiteOpenHelper), DemoData
│   ├── model/                      # User, Event, Booking, filtres, rôles, statuts
│   └── repository/                 # UserRepository, EventRepository, BookingRepository, SessionManager, SettingsManager
├── util/                           # PasswordHasher (PBKDF2), Validators, DateFormats, EventDates, Labels
└── ui/
    ├── theme/                      # Palette, typographie, formes, style de chaque catégorie
    ├── components/                 # Champs, boutons, badges, cartes-billets, affiches, états vides
    ├── auth/                       # Splash, Login, Register, SessionViewModel, AuthViewModel
    ├── home/                       # HomeScreen, HomeViewModel
    ├── events/                     # Liste, filtres, détail, participants, formulaire + ViewModels
    ├── bookings/                   # Mes billets, billet avec code QR
    ├── profile/                    # Profil, mot de passe, suppression
    ├── admin/                      # Gestion des utilisateurs
    └── navigation/                 # NavHost, barre inférieure, gardes de rôle
```

- **UI** : composables Jetpack Compose sans logique métier.
- **Logique métier** : `ViewModel` (StateFlow) + `Validators` + repositories.
- **Données** : `SQLiteOpenHelper` avec requêtes paramétrées (`?`), transactions et contraintes SQL.
- Seule bibliothèque hors AndroidX : `com.google.zxing:core`, pour générer le code QR.
- Aucune dépendance réseau : l'application fonctionne entièrement hors ligne.

## 4. Base de données SQLite

Nom : `evently.db` (version 1). Tables : `users`, `events`, `bookings`.

- `users` : identifiant, nom, e-mail unique (insensible à la casse), téléphone, hash + sel du mot de passe, rôle, date de création.
- `events` : titre, description, catégorie, lieu, date (epoch millis), capacité > 0, prix >= 0, statut (`DRAFT`, `PUBLISHED`, `CANCELLED`), organisateur (FK).
- `bookings` : événement (FK), utilisateur (FK), statut (`CONFIRMED`, `CANCELLED`), date ; contrainte `UNIQUE(event_id, user_id)`.

Le script complet de création et d'insertion des données de démonstration se trouve dans [`database/schema.sql`](database/schema.sql) et peut être exécuté avec :

```bash
sqlite3 evently.db < database/schema.sql
```

Les mots de passe sont hachés avec **PBKDF2WithHmacSHA256** (210 000 itérations, clé 256 bits, sel aléatoire unique par compte). Les mots de passe en clair ne sont jamais stockés, et l'inscription publique ne permet pas de s'auto-attribuer le rôle administrateur.

### Comptes de démonstration

| Rôle | Nom | E-mail | Mot de passe |
|------|-----|--------|--------------|
| Administrateur | Rey | `admin@eventpass.app` | `Admin123!` |
| Organisateur | Ramy | `organizer@eventpass.app` | `Organizer123!` |
| Client | Abdou | `client@eventpass.app` | `Client123!` |

L'écran de connexion propose de préremplir ces identifiants en un appui. Au premier lancement, l'application se remplit de données de démonstration : 31 comptes, 24 événements dans les 6 catégories (à venir, passés, brouillons, annulés, dont un complet) et 344 réservations. Les dates sont calculées à partir du jour d'installation, et toutes les personnes sont fictives.

Les autres organisateurs utilisent le mot de passe `Organizer123!` et les autres clients `Client123!` (par exemple `emma.laurent@example.com`).

## 5. Compiler et lancer

1. Ouvrir le dossier du projet dans **Android Studio** (SDK Android 36, JDK 17).
2. Synchroniser Gradle puis lancer sur un émulateur ou un appareil (minSdk 26).
3. Ou en ligne de commande :

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest          # 30 tests unitaires
./gradlew connectedDebugAndroidTest  # 19 tests instrumentés (émulateur/appareil)
```

## 6. Tests

- **Unitaires** (`app/src/test`) : validation des formulaires, périodes de filtrage, conversions de dates, validité et annulation d'un billet, libellés, hachage PBKDF2.
- **Instrumentés** (`app/src/androidTest`) : seed et authentification, inscription/profil/mot de passe/suppression, CRUD + recherche/filtre/tri des événements, capacité et cycle de réservation, contrôle d'accès par rôle et par billet ; parcours complets dans l'interface Compose (connexion, réservation, billet, formulaire).

## 7. Déroulé suggéré pour la présentation orale

1. **Connexion** en tant que *Client* → écran d'accueil, prochain billet et événements à venir.
2. **Recherche / filtres / tri** : onglet *Explorer*, mot-clé, catégorie, puis *Trier et filtrer* : « 7 prochains jours », tri par prix.
3. **Détail + réservation** : réserver une place, ouvrir le billet et son code QR, l'annuler depuis *Billets* puis la réserver à nouveau.
4. **Profil** : modifier les informations, changer le mot de passe, passer en thème sombre, déconnexion.
5. **Inscription** d'un nouveau compte *Organisateur* → connexion → **créer un événement**, le publier, consulter les participants, le modifier puis le supprimer.
6. **Administrateur** : onglet *Comptes*, changement de rôle, suppression d'un compte ; démonstration de la protection du dernier administrateur.
7. **Base de données** : présenter `database/schema.sql`, les contraintes et le hachage des mots de passe.
