# EventPass — Complete Project Guide

> Detailed documentation of the mobile development project: what it does, how it is built, how every feature works, and how anyone can build, run, test, and demo it.
>
> The application UI is in French; this guide is written in English and quotes the exact French labels shown on screen.

---

## Table of Contents

1. [Project at a Glance](#1-project-at-a-glance)
2. [Course Requirements & How They Are Met](#2-course-requirements--how-they-are-met)
3. [Features by Role](#3-features-by-role)
4. [Screens & Navigation](#4-screens--navigation)
5. [Architecture & Code Organization](#5-architecture--code-organization)
6. [How It Works — End-to-End Flows](#6-how-it-works--end-to-end-flows)
7. [Database Design](#7-database-design)
8. [Validation Rules](#8-validation-rules)
9. [Security & Data Integrity](#9-security--data-integrity)
10. [Tests](#10-tests)
11. [How to Run the Project](#11-how-to-run-the-project)
12. [Live Demo Script](#12-live-demo-script)
13. [Deliverables, Limitations & Possible Extensions](#13-deliverables-limitations--possible-extensions)

---

## 1. Project at a Glance

**EventPass** is a native Android application for **discovering, managing, and booking events** (conferences, workshops, concerts, sports, exhibitions, gastronomy). It was built for the *Projet de Développement Mobile* course, whose brief allows a free theme but mandates a specific set of features (accounts, roles, authentication, CRUD, forms/validation, search, filtering/sorting, UI, database, layered architecture).

| Item | Value |
|---|---|
| Application name | EventPass (package `com.hqp.evently`) |
| Platform | Android native |
| UI | Jetpack Compose + Material 3 (French interface, RTL-ready) |
| Language | Kotlin 2.0.21 |
| Architecture | MVVM-like: Compose UI → ViewModel (`StateFlow`) → Repository → SQLite |
| Database | Local SQLite `evently.db` (version 1), `SQLiteOpenHelper` + explicit SQL |
| Dependencies | AndroidX Core, Activity Compose, Lifecycle, Navigation Compose, Compose Material 3, Material Icons Extended, ZXing core (QR codes) |
| Network | None — 100% offline |
| compileSdk / targetSdk | 36 |
| minSdk | 26 (Android 8.0 Oreo) |
| JDK | 17 |
| Gradle / AGP | 8.11.1 / 8.9.1 |
| Repository | `https://github.com/RamyRxr/Mobile-App-Project.git` (`main`) |

**Highlights:** 3 user roles, full event CRUD, event booking with capacity enforcement, digital tickets with a QR code, keyword search + category/period/status/organizer filters + 4 sort keys, validated forms with inline errors and Snackbar confirmation, light/dark/system theme, PBKDF2 password hashing, demo data seeded on first launch, 49 passing tests.

---

## 2. Course Requirements & How They Are Met

| PDF section | Mandatory requirement | EventPass implementation |
|---|---|---|
| 2.1 | Register, login/logout, view & edit profile, change password, delete account, multiple roles | `RegisterScreen`, `LoginScreen`, `ProfileScreen`, `AuthViewModel`, `ProfileViewModel`, `UserRepository`; roles `ADMIN`, `ORGANIZER`, `CLIENT`; admin role editing in `UsersScreen` |
| 2.2 | Authentication, session, role-based access control, restrict features to logged-in users, protect personal data | `SessionManager` (SharedPreferences: user ID + role only), `SessionViewModel`, route guards in `AppNavigation.kt`, visibility & ownership checks in repositories, PBKDF2 hashes |
| 2.3 | CRUD on a main entity (events) | `EventRepository`, `EventListScreen`, `EventDetailScreen`, `EventFormScreen`, `EventFormViewModel`, `EventDetailViewModel` |
| 2.4 | Several forms, required fields, format validation, error + confirmation messages, feedback after each action | `Validators.kt` (pure validation logic shared by all forms), inline field errors, `MessageBus` → `SnackbarHost` for confirmations/errors, loading states |
| 2.5 | Search | Parameterized SQL `LIKE` across event **title, description, category, location, and organizer name** |
| 2.6 | Filtering (category/type, status, date) and sorting | Category chips on the list; "Trier et filtrer" sheet with period (À venir, 7 prochains jours, Ce mois-ci, Passés, Toutes les dates), organizer and status filters, sort by Date / Title / Price / Category in either order, "Réinitialiser" button |
| 2.7 | Splash, login/register, home, navigation, list/detail, add/edit forms, profile | 12 Compose routes in `AppNavigation.kt` + bottom navigation bar with role-dependent tabs |
| 3 | Database, separation of UI / business logic / data, consistency & validation, error handling, coherent navigation | `data/db`, `data/model`, `data/repository`, `util`, `ui`; `Result<T>` error propagation; SQL constraints & transactions |
| 4 | Working app, organized & documented source, DB creation script, oral presentation | This guide + `README.md` + `database/schema.sql` + [demo script](#12-live-demo-script) |

**Extra features (bonus):** reservation system with transactional capacity control, cancel/re-book cycle, "Mes billets" with status filter, ticket screen with QR code, attendee list with ticket references for organizers, demo account autofill on login, seeded catalog of 24 events and 344 bookings, light/dark/system theme setting, posters drawn in code for each category, adaptive app icon, last-admin protection.

---

## 3. Features by Role

| Capability | Client | Organizer | Admin |
|---|:---:|:---:|:---:|
| Register / login / logout | ✅ | ✅ | ✅ |
| View & edit own profile, change own password, delete own account | ✅ | ✅ | ✅ |
| Browse published events | ✅ | ✅ | ✅ |
| See draft/cancelled events | ❌ | Only own | All |
| Search, filter, sort events | ✅ | ✅ | ✅ |
| View event details & attendees | Published only | Own events | All |
| Book / cancel a place | ✅ | ✅ | ✅ |
| Create, edit, publish, cancel, delete events | ❌ | Only own | All |
| Change event capacity/status | ❌ | Only own | All |
| Access "Comptes" tab, change roles, delete users | ❌ | ❌ | ✅ |

**Registration rule:** public sign-up can create a `CLIENT` or `ORGANIZER` account, never `ADMIN` (`UserRepository.register` rejects `Role.ADMIN`). Admin accounts exist only via the seed data or a role change by an existing admin.

**Last-admin protection:** `UserRepository` counts admins before any demotion or deletion; the last remaining `ADMIN` cannot be downgraded or deleted.

---

## 4. Screens & Navigation

Navigation is declarative with Navigation Compose (`AppNavigation.kt`). `Routes` defines 12 destinations; a `LaunchedEffect` acts as a **route guard** on every navigation change:

- No authenticated user on a protected route → redirect to `login`, clearing the back stack.
- Signed-in user on `login` → go to `home`. This is what opens the app after a login, so it also works if the phone is rotated meanwhile.
- Non-admin on `admin_users` → redirect to `home`.
- `CLIENT` on any `event_form*` route → pop back stack.

| Route | Screen | Purpose |
|---|---|---|
| `splash` | `SplashScreen` | Branded launch screen; auto-routes to `home` if session exists, else `login` |
| `login` | `LoginScreen` | Login form + "Comptes de démonstration" autofill rows + link to register |
| `register` | `RegisterScreen` | Full name, email, phone, password, confirmation, role selection (`CLIENT`/`ORGANIZER`) |
| `home` | `HomeScreen` | Greeting, the user's next ticket, activity figures and "Créer un événement" for organizers/admins, category tiles, upcoming events |
| `events?category={category}` | `EventListScreen` | "Explorer": search bar, category chips, "Trier et filtrer" sheet, event cards, "Nouvel événement" button for organizers/admins, empty/loading states |
| `event_detail/{eventId}` | `EventDetailScreen` | Full details, spots remaining, book/cancel action, publish/cancel/delete for managers, attendee list for owner/admin |
| `event_form` | `EventFormScreen` | Create event (admin/organizer) |
| `event_form/{eventId}` | `EventFormScreen` | Edit existing event, pre-filled |
| `bookings` | `BookingsScreen` | "Mes billets" with `Toutes / Confirmées / Annulées` filter, cancel (with confirmation) & re-book actions |
| `ticket/{bookingId}` | `TicketScreen` | One booking as a ticket: date, place, holder, reference and QR code while it is valid. Only its owner can open it |
| `profile` | `ProfileScreen` | Personal info form, password change form, appearance (Système / Clair / Sombre), logout, delete account (with confirmation dialog) |
| `admin_users` | `UsersScreen` | Admin-only user list with a menu per account to change its role or delete it |

**Bottom navigation bar:** `Accueil`, `Explorer`, `Billets`, `Profil`, plus `Comptes` for `ADMIN` only. It is hidden on splash, login, register, detail, ticket, and form screens.

**Visual identity:** the app is built around *printed tickets and posters*.
- **Colors** (`Color.kt`): deep green for actions, saffron for selection and the create button, each with a light and a dark version.
- **Categories** (`CategoryStyle.kt`, `EventPoster.kt`): every category has its own color and its own pattern, drawn on a Compose `Canvas`. Events therefore have artwork without image files or network access.
- **Ticket shape** (`TicketShape.kt`): a custom Compose `Shape` cuts the notches used on event cards, the home ticket and the ticket screen.
- **Type** (`Theme.kt`): titles use Android's built-in condensed font, body text the default one, so no font file is shipped.

**Theme:** `EventlyTheme` follows the choice made in the profile (`SettingsManager`, stored per device). The app also uses `enableEdgeToEdge()`, `android:supportsRtl="true"` and `Icons.AutoMirrored` for directional icons.

---

## 5. Architecture & Code Organization

> The code keeps its original internal name, `evently`, in the package, class names and database file. Only the displayed name is EventPass (`app_name` in `strings.xml`).

```
Mobile Project/
├── app/
│   ├── build.gradle.kts                     # Android + Compose plugins, SDK/deps
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml          # MainActivity, RTL, adaptive icon
│       │   ├── java/com/hqp/evently/
│       │   │   ├── MainActivity.kt          # Compose host, MessageBus, SessionViewModel
│       │   │   ├── EventlyApplication.kt    # Holds the single AppContainer
│       │   │   ├── AppContainer.kt          # Manual DI: DB, repositories, settings, messages
│       │   │   ├── data/
│       │   │   │   ├── db/
│       │   │   │   │   ├── DatabaseContract.kt   # Table/column names, DB name/version, demo hashes
│       │   │   │   │   ├── EventlyDbHelper.kt    # SQLiteOpenHelper, schema, indexes, seeding
│       │   │   │   │   └── DemoData.kt          # Sample users, events and bookings
│       │   │   │   ├── model/
│       │   │   │   │   ├── Models.kt        # User, Event, Booking, EventFilter, EventInput, enums
│       │   │   │   │   ├── DateRange.kt     # Period filter and its bounds
│       │   │   │   │   └── Role.kt          # Role enum + from()
│       │   │   │   └── repository/
│       │   │   │       ├── SessionManager.kt    # SharedPreferences session (id + role)
│       │   │   │       ├── SettingsManager.kt   # Theme choice
│       │   │   │       ├── UserRepository.kt    # Auth, profile, password, admin user mgmt
│       │   │   │       ├── EventRepository.kt   # Visibility, search/filter/sort, CRUD
│       │   │   │       └── BookingRepository.kt # Booking transaction, capacity, attendee list
│       │   │   ├── util/
│       │   │   │   ├── Validators.kt        # All form validation (pure Kotlin)
│       │   │   │   ├── PasswordHasher.kt    # PBKDF2WithHmacSHA256
│       │   │   │   ├── DateFormats.kt       # French display formats
│       │   │   │   ├── EventDates.kt        # Date/time picker ↔ epoch millis
│       │   │   │   └── Labels.kt            # Prices, plurals, initials
│       │   │   └── ui/
│       │   │       ├── MessageBus.kt        # SharedFlow<String> for Snackbar messages
│       │   │       ├── ViewModelFactory.kt  # rememberViewModel helper
│       │   │       ├── navigation/AppNavigation.kt
│       │   │       ├── theme/{Color,Theme,CategoryStyle}.kt
│       │   │       ├── components/{Badges,Buttons,EventCard,EventPoster,Fields,Layout,TicketShape}.kt
│       │   │       ├── auth/{SplashScreen,LoginScreen,RegisterScreen,AuthViewModel,SessionViewModel}.kt
│       │   │       ├── home/{HomeScreen,HomeViewModel}.kt
│       │   │       ├── events/{EventListScreen,EventListViewModel,EventFilterSheet,EventDetailScreen,EventDetailViewModel,AttendeeList,EventFormScreen,EventFormViewModel,DateTimeDialogs}.kt
│       │   │       ├── bookings/{BookingsScreen,BookingsViewModel,TicketScreen,TicketViewModel,QrCode}.kt
│       │   │       ├── profile/{ProfileScreen,ProfileViewModel}.kt
│       │   │       └── admin/{UsersScreen,AdminViewModel}.kt
│       │   └── res/                         # strings, themes, launcher icon
│       ├── test/                            # JVM unit tests
│       └── androidTest/                     # Instrumented tests (EventlyDbTest, EventlyFlowTest)
├── database/schema.sql                     # Standalone SQLite creation + demo seed script
├── docs/screenshots/                       # Images used by the README
├── gradle/wrapper/                          # Gradle 8.11.1 wrapper (no global Gradle needed)
├── README.md                                # French quick reference + presentation script
├── PROJECT_GUIDE.md                         # This document
└── build.gradle.kts, settings.gradle.kts, gradle.properties, gradlew, gradlew.bat, .gitignore
```

### Layer responsibilities

```
┌──────────────────────────────────────────────────────────────┐
│ UI (Compose screens + theme + components)                    │  Renders state, emits user events,
│ no SQL, no business rules                                    │  shows errors via MessageBus
├──────────────────────────────────────────────────────────────┤
│ ViewModels (StateFlow, coroutines on Dispatchers.IO)         │  Holds UI state, calls Validators,
│ Auth / Session / Home / EventList / Detail / Form / ...      │  invokes repositories, maps Result
├──────────────────────────────────────────────────────────────┤
│ Repositories + Validators + PasswordHasher + DateFormats     │  Business rules, access control,
│ UserRepository / EventRepository / BookingRepository        │  validation, parameterized SQL
├──────────────────────────────────────────────────────────────┤
│ Data: EventlyDbHelper (SQLiteOpenHelper) + SessionManager    │  Schema, transactions, foreign keys,
│ evently.db (users, events, bookings)                         │  session persistence
└──────────────────────────────────────────────────────────────┘
```

- **`AppContainer`** is the manual dependency container created once in `EventlyApplication`, so all ViewModels share one `SQLiteOpenHelper` and one `SessionManager`.
- **Threading:** all DB work runs on `Dispatchers.IO`; results are posted back on `Dispatchers.Main` and exposed via immutable `StateFlow`. Each list ViewModel cancels its previous reload `Job` when a new filter is applied.
- **Error handling:** repositories return `Result<T>`. ViewModels `fold` on success/failure and send `it.message ?: "<generic French message>"` to `MessageBus`, which a single `LaunchedEffect` in `EventlyApp` displays as a Snackbar.

---

## 6. How It Works — End-to-End Flows

### 6.1 App startup & session restoration
1. `MainActivity` sets Compose content with `EventlyTheme` and creates `SessionViewModel`. The `MessageBus` lives in `AppContainer`, so messages survive a rotation.
2. `SessionViewModel` reads `evently_session` SharedPreferences (`user_id`, `role`) and calls `UserRepository.currentUser()` to load the full `User` from SQLite; if the row no longer exists, the session is cleared.
3. `EventlyApp` starts at `splash`. `SplashScreen` waits briefly, then routes to `home` if `user != null`, otherwise `login`.
4. Route guards in `AppNavigation` prevent an unauthenticated user from reaching any other destination even via back-stack manipulation.

### 6.2 Login
`LoginScreen` → `AuthViewModel.login()` → `Validators.validateLogin` → `UserRepository.login()`:
1. Looks up the user by email with `WHERE email = ? COLLATE NOCASE` (case-insensitive, parameterized).
2. Verifies the password with `PasswordHasher.verify(input, storedHash, storedSalt)` using constant-time `MessageDigest.isEqual`.
3. On success saves `(user.id, user.role)` via `SessionManager`, refreshes `SessionViewModel`, and shows `"Bienvenue, <name> !"`. The route guard sees the new user and opens `home`.
4. On failure shows a generic `"E-mail ou mot de passe incorrect"` (does not reveal whether the email exists).

### 6.3 Registration
`RegisterScreen` → `AuthViewModel.register()` → `Validators.validateRegistration` → `UserRepository.register()`:
1. Rejects `Role.ADMIN` immediately.
2. Generates a fresh 16-byte random salt and PBKDF2 hash (`210,000` iterations, 256-bit key).
3. Inserts the user; `SQLiteConstraintException` (duplicate email, `COLLATE NOCASE`) becomes a friendly `"Cette adresse e-mail est déjà utilisée"`.
4. Returns to the login screen with a confirmation Snackbar — registration does **not** auto-login.

### 6.4 Browsing, searching, filtering & sorting events
`EventListScreen` holds an `EventFilter` in `EventListViewModel` (`query`, `category`, `status`, `dateRange`, `organizerId`, `sortBy`, `ascending`). Every change cancels the previous IO job and calls `EventRepository.getVisibleEvents(filter, viewer)`:

1. **Visibility first:** `CLIENT`/guest sees `status = 'PUBLISHED'`; `ORGANIZER` sees all published events plus their own drafts/cancellations; `ADMIN` sees everything (`1 = 1`).
2. **Search:** optional `LIKE '%query%'` on 5 columns (title, description, category, location, organizer full name). `%` and `_` typed by the user are escaped, so they match literally.
3. **Filters:** exact category, exact status, organizer, and a period. `DateRange.bounds()` turns the period into two inclusive timestamps for `event_date`. The list opens on "À venir".
4. **Sorting:** `ORDER BY <safe enum column> ASC|DESC, e.id ASC`, where the column comes from the fixed `EventSortBy` enum (`DATE`, `TITLE`, `PRICE`, `CATEGORY`) — never raw user text, so no SQL injection.
5. The `SELECT` also joins `users` for organizer name and uses two correlated subqueries to compute `confirmed_bookings` and `booked_by_user` for the current viewer.

### 6.5 Creating or editing an event
`EventFormScreen` / `EventFormViewModel` → `Validators.validateEvent` → `EventRepository.create` / `update`:
1. Form defaults: category `"Conférence"`, date 7 days ahead at 18:00, capacity `50`, price `0`, status `PUBLISHED`; date and time are chosen in Material 3 dialogs.
2. `create` requires `ADMIN` or `ORGANIZER`, sets `organizer_id = actor.id`, `created_at`, `updated_at`.
3. `update` checks ownership (`ADMIN` or `organizer_id == actor.id`), refuses to lower capacity below `confirmedBookings`, and allows keeping a past date only if unchanged (so an organizer can still cancel a past event).
4. Success sends `"Événement créé avec succès"` / `"Événement mis à jour"` and pops back.

### 6.6 Booking a place (transaction)
`EventDetailScreen` → `EventDetailViewModel.book()` → `BookingRepository.book(eventId, user)` inside `db.beginTransaction()`:
1. Loads status, date, capacity of the event; rejects non-`PUBLISHED` or past events.
2. Checks for an existing `(event_id, user_id)` row: if `CONFIRMED`, rejects with `"Vous êtes déjà inscrit à cet événement"`.
3. Counts `CONFIRMED` bookings; if `>= capacity`, rejects with `"Cet événement est complet"`.
4. Either flips the existing `CANCELLED` row back to `CONFIRMED` or inserts a new row; marks transaction successful.
5. UI reloads the event (updated `spotsLeft`, `isBookedByCurrentUser`) and shows `"Réservation confirmée !"`.

`cancel()` flips status to `CANCELLED` after verifying ownership (or `ADMIN`) and that it isn't already cancelled. From `BookingsScreen` the user can cancel (after a confirmation) and later re-book with one tap. If the organizer moves the event back to draft, the booking is shown as "Événement suspendu": the ticket is no longer valid but the place can still be given up.

**Ticket:** `TicketScreen` shows a reference such as `EVT-0003-0007` (event id, booking id). `QrCode.kt` asks ZXing for the matrix of black and white modules and draws it on a `Canvas`. The organizer sees the same reference in the attendee list and can match it at the door.

### 6.7 Profile, password & account deletion
`ProfileViewModel` → `UserRepository`:
- `updateProfile` validates name/email/phone, checks session ownership, checks email uniqueness excluding the current user, then updates.
- `changePassword` validates strength and current-password match, verifies the old PBKDF2 hash, hashes the new password with a new salt, and clears the form.
- `deleteAccount` shows an `AlertDialog` first, then deletes in one transaction: bookings on organized events + own bookings → organized events → user row → clears session. The last admin is protected.

### 6.8 Admin user management
`UsersScreen` / `AdminViewModel` lists all users (sorted by name), allows changing any role from a menu and deleting any account, with last-admin protection and session refresh when needed.

---

## 7. Database Design

**Database:** `evently.db`, version `1`. Implemented in `EventlyDbHelper.kt` and mirrored in the standalone script `database/schema.sql` (which also inserts the demo data). Foreign keys are enabled in `onConfigure` (`PRAGMA foreign_keys = ON`).

```mermaid
erDiagram
    users ||--o{ events : "organizes (organizer_id)"
    users ||--o{ bookings : "makes (user_id)"
    events ||--o{ bookings : "has (event_id)"

    users {
        INTEGER id PK "AUTOINCREMENT"
        TEXT full_name "NOT NULL"
        TEXT email "NOT NULL UNIQUE COLLATE NOCASE"
        TEXT phone "DEFAULT ''"
        TEXT password_hash "NOT NULL (Base64 PBKDF2)"
        TEXT password_salt "NOT NULL (Base64, 16 bytes)"
        TEXT role "CHECK IN ADMIN,ORGANIZER,CLIENT"
        INTEGER created_at "epoch millis"
    }
    events {
        INTEGER id PK "AUTOINCREMENT"
        TEXT title "NOT NULL"
        TEXT description "NOT NULL"
        TEXT category "NOT NULL"
        TEXT location "NOT NULL"
        INTEGER event_date "epoch millis"
        INTEGER capacity "CHECK > 0"
        REAL price "CHECK >= 0"
        TEXT status "CHECK IN DRAFT,PUBLISHED,CANCELLED"
        INTEGER organizer_id FK "ON DELETE CASCADE"
        INTEGER created_at
        INTEGER updated_at
    }
    bookings {
        INTEGER id PK "AUTOINCREMENT"
        INTEGER event_id FK "ON DELETE CASCADE"
        INTEGER user_id FK "ON DELETE CASCADE"
        TEXT status "CHECK IN CONFIRMED,CANCELLED"
        INTEGER booked_at "epoch millis"
    }
```

**Constraints & indexes:**
- `users.email` is `UNIQUE COLLATE NOCASE` → no duplicate emails regardless of case.
- `bookings` has `UNIQUE(event_id, user_id)` → one booking row per user/event, toggled by status rather than duplicated.
- `events.organizer_id`, `bookings.event_id`, `bookings.user_id` are foreign keys with `ON DELETE CASCADE`. Application code additionally deletes dependent rows inside explicit transactions for deterministic cleanup.
- Indexes: `idx_events_date`, `idx_events_category`, `idx_events_status`, `idx_events_organizer`, `idx_bookings_event_status`, `idx_bookings_user`.

**Standalone script usage:**
```bash
sqlite3 evently.db < database/schema.sql
```
Note: in both `schema.sql` and the app, dates are relative to the day the database is created. **The app creates its own DB on first launch via `EventlyDbHelper.onCreate()`** — `schema.sql` is provided as the database deliverable and for inspection/standalone use. To reset demo data inside the app, clear the app's data or uninstall it.

### Demo accounts (seeded on first launch)

| Role | Name | E-mail | Password |
|---|---|---|---|
| `ADMIN` | Rey | `admin@eventpass.app` | `Admin123!` |
| `ORGANIZER` | Ramy | `organizer@eventpass.app` | `Organizer123!` |
| `CLIENT` | Abdou | `client@eventpass.app` | `Client123!` |

The login screen's **"Comptes de démonstration"** card pre-fills email and password in one tap.

The seed also creates 4 more organizers (password `Organizer123!`) and 24 more clients (password `Client123!`), for example `sofia.marchetti@example.com` and `emma.laurent@example.com`. Every account has its own salt. All these people are fictional, and the events take place in French cities.

**Seeded catalog (24 events):**

| # | Title | Category | Days from install | Booked / capacity | Price (€) | Status | Organizer |
|---|---|---|---:|---:|---:|---|---|
| 1 | Sommet Innovation & IA | Conférence | +3 | 23 / 120 | 0 | PUBLISHED | Ramy |
| 2 | Atelier Design d'Interfaces | Atelier | +7 | 18 / 30 | 45 | PUBLISHED | Ramy |
| 3 | Nuit Jazz au Théâtre | Concert | +12 | 19 / 200 | 28 | PUBLISHED | Ramy |
| 4 | Marathon Urbain 10 km | Sport | +18 | 21 / 300 | 15 | PUBLISHED | Rey |
| 5 | Exposition Art Contemporain | Exposition | +25 | 0 / 80 | 8 | DRAFT | Ramy |
| 6 | Dégustation Cuisine Méditerranéenne | Gastronomie | +35 | 7 / 60 | 65 | CANCELLED | Rey |
| 7 | Yoga au Lever du Soleil | Sport | +1 | 16 / 25 | 0 | PUBLISHED | Sofia Marchetti |
| 8 | Masterclass Pâtisserie Française | Gastronomie | +4 | 12 / 12 | 75 | PUBLISHED | Ramy |
| 9 | Scène Ouverte Rock & Folk | Concert | +5 | 18 / 90 | 10 | PUBLISHED | Lucas Moreau |
| 10 | Cybersécurité pour Tous | Conférence | +9 | 13 / 70 | 0 | PUBLISHED | Amara Diallo |
| 11 | Atelier Photo de Rue | Atelier | +10 | 13 / 15 | 35 | PUBLISHED | Ramy |
| 12 | Lumières des Alpes | Exposition | +14 | 9 / 100 | 9 | PUBLISHED | Elena Petrova |
| 13 | Tournoi de Padel en Double | Sport | +16 | 20 / 32 | 24 | PUBLISHED | Lucas Moreau |
| 14 | Festival Électro sur la Plage | Concert | +21 | 24 / 500 | 55 | PUBLISHED | Sofia Marchetti |
| 15 | Marché des Saveurs du Monde | Gastronomie | +23 | 15 / 250 | 0 | PUBLISHED | Amara Diallo |
| 16 | Initiation à la Poterie | Atelier | +28 | 6 / 10 | 49 | PUBLISHED | Elena Petrova |
| 17 | Forum Emploi & Startups | Conférence | +30 | 24 / 400 | 0 | PUBLISHED | Ramy |
| 18 | Ciné-Concert Symphonique | Concert | +40 | 11 / 350 | 42 | PUBLISHED | Lucas Moreau |
| 19 | Jeux Vidéo Rétro | Exposition | +44 | 5 / 150 | 12 | PUBLISHED | Sofia Marchetti |
| 20 | Hackathon Mobile 24 h | Conférence | -6 | 23 / 60 | 0 | PUBLISHED | Ramy |
| 21 | Fusion Afro-Jazz Live | Concert | -15 | 19 / 180 | 22 | PUBLISHED | Sofia Marchetti |
| 22 | Brunch Solidaire | Gastronomie | -30 | 17 / 40 | 18 | PUBLISHED | Amara Diallo |
| 23 | Créer son Premier Podcast | Atelier | +33 | 0 / 12 | 39 | DRAFT | Ramy |
| 24 | Course de Nuit 5 km | Sport | +11 | 10 / 150 | 12 | CANCELLED | Lucas Moreau |

**Seeded bookings (344):** `client@eventpass.app` has one of each kind to show: upcoming (#1, #2, #14), past (#20), an event called off by its organizer (#24) and a booking cancelled by the client (#12) that can be booked again. Event #8 is full, so it shows the "complet" case.

Fixed categories used by the event form (`DatabaseContract.CATEGORIES`): `Conférence`, `Atelier`, `Concert`, `Sport`, `Exposition`, `Gastronomie`.

---

## 8. Validation Rules

All rules live in `util/Validators.kt`, return a `Map<fieldKey, errorMessage>` (French messages), and are shared between UI forms and repository-level defense-in-depth checks.

| Form / entity | Field | Rules |
|---|---|---|
| Registration & profile | Full name | Required, 3–80 chars, ≥ 2 letters |
| Registration, login, profile | Email | Required, regex `^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$`, ≤ 120 chars |
| Registration & profile | Phone | Optional; if present, 8–15 digits and only `+ - . ( ) /` and spaces |
| Registration & password change | Password | Required, 8–72 chars, ≥ 1 letter and ≥ 1 digit |
| Registration / password change | Confirmation | Must match password / new password |
| Password change | Current password | Required, verified against stored hash; new password must differ from current |
| Login | Email + password | Required (email must be valid format) |
| Event | Title | 3–100 chars |
| Event | Description | 10–1000 chars |
| Event | Category | Required |
| Event | Location | 3–120 chars |
| Event | Date & time | Format `yyyy-MM-dd HH:mm` (strict, non-lenient `SimpleDateFormat`, `Locale.US`) and in the future (exception when editing an event whose date is unchanged) |
| Event | Capacity | Integer 1–10,000; cannot be lowered below existing confirmed bookings |
| Event | Price | Finite number 0–100,000; `,` accepted as decimal separator; `0` = free |

Errors are displayed inline under each field and cleared as soon as the user edits that field. Successful operations display a French Snackbar confirmation.

---

## 9. Security & Data Integrity

- **Password storage:** `PBKDF2WithHmacSHA256`, 210,000 iterations, 256-bit key, unique 16-byte `SecureRandom` salt per account, Base64-encoded hash + salt. Plaintext passwords are never stored. `PBEKeySpec.clearPassword()` wipes the char array; verification uses constant-time comparison.
- **Backups:** `allowBackup="false"` keeps the database and session out of cloud backups.
- **Session:** `SharedPreferences` (`evently_session`) stores only `user_id` and `role` — no credentials, tokens, or password hashes. `SessionViewModel` always resolves the current `User` from the database and clears stale sessions.
- **Authorization at three layers:** UI navigation guards, ViewModel/manager checks (`canManage`, `canPublish`), and repository ownership/role checks. Every mutating repository method re-checks permissions, so UI bypasses cannot escalate privileges.
- **SQL injection prevention:** all queries use `rawQuery` with `?` placeholders and bound arguments, or `ContentValues`/`update`/`delete` with selection args. Sort columns come only from the fixed `EventSortBy` enum.
- **Data consistency:** `CHECK`, `UNIQUE`, `NOT NULL`, foreign keys with cascade, explicit `beginTransaction()` / `setTransactionSuccessful()` / `endTransaction()` for booking creation and cascading user deletion.
- **Privacy:** clients only see `PUBLISHED` events; attendee lists are restricted to the event's organizer and admins; a ticket opens only for its owner; login errors do not disclose which field was wrong.

---

## 10. Tests

| Suite | Location | Count | What it verifies |
|---|---|---:|---|
| Unit (JVM) | `app/src/test/java/com/hqp/evently/util/ValidatorsTest.kt` | 12 | Registration/login/profile/event validation, email/phone/date parsing, capacity/price boundaries |
| Unit (JVM) | `app/src/test/java/com/hqp/evently/util/PasswordHasherTest.kt` | 4 | PBKDF2 hashing, unique salts, verification with correct/incorrect password, known vectors |
| Unit (JVM) | `app/src/test/java/com/hqp/evently/util/EventDatesTest.kt` | 3 | Date picker conversions across time zones |
| Unit (JVM) | `app/src/test/java/com/hqp/evently/util/LabelsTest.kt` | 3 | Prices, plurals, initials |
| Unit (JVM) | `app/src/test/java/com/hqp/evently/data/DateRangeTest.kt` | 4 | Bounds of each period filter |
| Unit (JVM) | `app/src/test/java/com/hqp/evently/data/BookingTest.kt` | 4 | Ticket reference, validity, and when a place can be cancelled |
| Instrumented (Android) | `app/src/androidTest/java/com/hqp/evently/data/EventlyDbTest.kt` | 12 | Full SQLite + repository integration (see below) |
| Instrumented (Android) | `app/src/androidTest/java/com/hqp/evently/ui/EventlyFlowTest.kt` | 7 | The real app driven through its screens (see below) |

**Database test cases (`EventlyDbTest`):**
1. `seeds_demo_accounts_and_authenticates` — demo seed, login success/failure, logout.
2. `registers_updates_profile_and_changes_password` — registration, duplicate email (case-insensitive) rejection, admin self-registration rejection, profile update, password change, account deletion.
3. `performs_event_crud_search_filter_and_sort` — create, keyword search, category filter, descending price sort, update, delete.
4. `books_cancels_and_rebooks_with_capacity_control` — capacity 1 booking, duplicate booking rejection, second user rejection, cancel, re-book by second user.
5. `protects_booking_capacity_and_hides_unpublished_events_from_clients` — cannot reduce capacity below confirmed bookings; cancelled event hidden from client but visible to organizer.
6. `allows_status_update_on_past_events_without_changing_date` — status change on past event with unchanged date.
7. `enforces_role_based_access` — client cannot create/update/delete events or change roles; admin can promote a user.
8. `filters_by_period_and_by_organizer` — period and "Moi" filters.
9. `treats_like_wildcards_in_search_as_plain_text` — searching `%` does not return everything.
10. `opens_a_ticket_only_for_its_owner` — another account cannot load the booking.
11. `seeds_a_lively_and_consistent_catalogue` — every category has an upcoming event, no event is over capacity, a full event refuses bookings, extra accounts can sign in.
12. `lists_upcoming_bookings_before_past_ones` — order of "Mes billets".

**Screen test cases (`EventlyFlowTest`):** demo account sign-in, missing password reported on the form, booking a place and reaching its QR code, leaving an event moved back to draft, no create button for clients, category and date pickers in the event form, messages after the activity is recreated.

Each instrumented test deletes `evently.db` in `@Before` for full isolation, so running them resets the app's data on that device.

**Run commands (from the project root):**
```bash
./gradlew testDebugUnitTest          # 30 unit tests, no device needed
./gradlew connectedDebugAndroidTest  # 19 instrumented tests, requires emulator/device
```

---

## 11. How to Run the Project

### Prerequisites
- **Android Studio** (Ladybug or newer recommended) with **Android SDK 36** installed
- **JDK 17** (Android Studio bundles a suitable JDK)
- An **Android emulator** (API 26+, e.g. Pixel 8) or a physical Android device with USB debugging enabled
- Internet access on first Gradle sync only (to download dependencies); the app itself works offline

> A `local.properties` file with `sdk.dir=...` is used locally but is git-ignored; Android Studio generates it automatically when you open the project.

### Option A — Android Studio (recommended)
1. Clone or open this folder in Android Studio: `File → Open… → select "Mobile Project"`.
2. Let Gradle sync finish (first sync downloads dependencies). If prompted, use the bundled JDK 17.
3. Select a device in the device dropdown (create an emulator via `Device Manager` if needed: Pixel 8, API 35/36).
4. Press **Run ▶** (`Shift+F10` / `Cmd+R`). The app installs and launches automatically.
5. On the login screen, tap one of the **Comptes de démonstration** rows to auto-fill credentials, then tap **Se connecter**.

### Option B — Command line (no Android Studio UI)
```bash
cd "/Users/ramy/Desktop/HQP/Mobile Project"
./gradlew assembleDebug                  # builds app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug                   # installs on the connected emulator/device
./gradlew testDebugUnitTest              # runs the 30 JVM unit tests
./gradlew connectedDebugAndroidTest      # runs the 19 instrumented tests on device
```
On Windows use `gradlew.bat` instead of `./gradlew`. To install a prebuilt APK manually:
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Resetting to the initial demo state
Uninstall the app or use `Settings → Apps → EventPass → Storage → Clear data`, then relaunch. `EventlyDbHelper.onCreate()` recreates `evently.db` and re-seeds the 31 accounts, 24 events, and 344 bookings.

### Inspecting the database
With the app running on an emulator:
```bash
adb shell run-as com.hqp.evently ls databases
adb shell run-as com.hqp.evently sqlite3 databases/evently.db ".tables"
adb shell run-as com.hqp.evently sqlite3 databases/evently.db "SELECT id,title,status FROM events;"
```
Or inspect the schema offline with `sqlite3 evently.db < database/schema.sql`.

### Troubleshooting
| Symptom | Fix |
|---|---|
| `SDK location not found` | Open in Android Studio to generate `local.properties`, or set `ANDROID_HOME` / add `sdk.dir=/path/to/Android/sdk` to `local.properties` |
| `Unsupported class file major version` | Use JDK 17 (`File → Project Structure → SDK Location → Gradle JDK`) |
| Gradle sync fails offline | Connect to the internet once so Gradle can resolve dependencies |
| No device found | Start an emulator or run `adb devices` to verify USB debugging |
| Old data / want fresh demo | Uninstall app or clear app storage |
| Port/daemon issues | `./gradlew --stop` then re-run |

---

## 12. Live Demo Script

A 5–7 minute walkthrough covering all mandatory features (also in `README.md` §7):

1. **Login as Client** (`client@eventpass.app` / `Client123!`) via the demo autofill rows → show the next ticket and upcoming events on Home.
2. **Search / filter / sort** in `Explorer`: type `"Jazz"`, clear, select category `Atelier`, open `Trier et filtrer` → `"7 prochains jours"`, sort by `Prix` descending, reset filters.
3. **Detail + booking cycle:** open an event → tap **Réserver** → confirm Snackbar and reduced spots left → **Voir mon billet** (QR code) → open `Billets` → cancel the booking → re-book it.
4. **Profile:** edit phone/name, save (confirmation), change password (error on wrong current password, then success), switch to the dark theme, log out, log back in with the new password.
5. **Register an Organizer** → log in → **Créer un événement** → try an invalid form (short title, past date) to show validation → fill valid data, publish → open detail to see the attendee list → edit → delete.
6. **Admin** (`admin@eventpass.app` / `Admin123!`) → `Comptes` tab → change a user's role → try to demote/delete the last admin (protected) → delete a test account.
7. **Database & security:** show `database/schema.sql` (3 tables, constraints, indexes), `PasswordHasher.kt` (PBKDF2, salt), and mention the 49 passing tests.

---

## 13. Deliverables, Limitations & Possible Extensions

### Deliverables checklist (PDF §4)
- [x] **Functional application** — full native Android app with real SQLite persistence
- [x] **Source code** — layered, documented, organized by feature/layer
- [x] **Database** — `EventlyDbHelper.kt` + standalone `database/schema.sql`
- [x] **Oral presentation** — demo script in §12 and `README.md` §7; slides to be prepared by the team

### Current limitations (intentional for a local course project)
- Local SQLite only; no backend, sync, or multi-device accounts.
- Organizers cannot upload photos; events use the poster drawn for their category.
- The QR code only holds the ticket reference. There is no scanner screen: organizers compare it with the attendee list.
- `onUpgrade` drops and recreates tables for the v1 baseline; future schema versions should use `ALTER TABLE` migrations to preserve user data.

### Optional extensions (for extra credit)
- Push/local notifications for upcoming booked events
- Scanner screen for organizers to check tickets in at the entrance
- Event image picker and image storage
- CSV export of attendees for organizers
- Signed release build

---

## Quick Reference

```bash
# Build & install
./gradlew assembleDebug
./gradlew installDebug

# Test
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest

# Git
git status
git log --oneline -1
```

**Demo logins:** `admin@eventpass.app` / `Admin123!` · `organizer@eventpass.app` / `Organizer123!` · `client@eventpass.app` / `Client123!`
