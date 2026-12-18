# NoteTopia

**A private, offline notes and to-do app for Android and iOS, built with Kotlin Multiplatform and Compose Multiplatform.**

[![CI](https://github.com/JohnSobhy/NoteTopia/actions/workflows/ci.yml/badge.svg)](https://github.com/JohnSobhy/NoteTopia/actions/workflows/ci.yml)
[![Get it on Google Play](https://img.shields.io/badge/Google%20Play-NoteTopia-34A853?logo=googleplay&logoColor=white)](https://play.google.com/store/apps/details?id=com.john_halaka.noteTopia)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)
![Platforms](https://img.shields.io/badge/platforms-Android%20%7C%20iOS-lightgrey)
![License](https://img.shields.io/badge/license-All%20rights%20reserved-red)

NoteTopia is live on Google Play and is used every day. It started as an Android-only app and was migrated to Compose Multiplatform in place, so existing users kept all their notes. The same shared code now runs on iOS.

---

## Screenshots

| Notes | Editor | To-dos | Locked notes |
|---|---|---|---|
| <img src="docs/images/notes.png" width="200" alt="Notes list"> | <img src="docs/images/editor.png" width="200" alt="Note editor"> | <img src="docs/images/todos.png" width="200" alt="To-do list"> | <img src="docs/images/locked.png" width="200" alt="Locked notes"> |

---

## Features

- **Notes** with a title, content and a colour. Save your own colours to reuse them.
- **Pin** important notes to the top and mark **favourites**.
- **Search** your notes, and **sort** them by title, date or colour, ascending or descending.
- **Three layouts:** list, grid and small grid.
- **Lock notes** behind your fingerprint or face (Android BiometricPrompt, iOS Face ID / Touch ID).
- **Trash** with restore and undo, so nothing is lost by accident.
- **To-do list** with optional descriptions.
- **English and Arabic.**
- **Fully offline.** No account, no network, no tracking: your notes never leave your phone.

---

## Tech stack

| Area | Choice |
|---|---|
| Language | Kotlin 2.4 |
| UI | Compose Multiplatform 1.11, Material 3 |
| Shared code | Kotlin Multiplatform (`shared` module: Android + iOS) |
| Database | Room KMP 2.8 with bundled SQLite, exported schemas |
| Preferences | DataStore |
| Dependency injection | Koin 4.1 |
| Navigation | Navigation Compose (type-safe routes) |
| Architecture | MVI with ViewModels, `StateFlow` state and one-off events |
| Logging | Kermit |
| Testing | kotlin-test, kotlinx-coroutines-test, Turbine |
| CI | GitHub Actions (Android tests on Linux, iOS tests on macOS) |

---

## Architecture

### Layers

```mermaid
flowchart TD
    UI["UI<br/>Compose screens"] -->|Actions| VM["Presentation<br/>ViewModels (MVI: State, Action, Event)"]
    VM -->|State / Events| UI
    VM --> DOM["Domain<br/>Models, repository interfaces,<br/>validation, sorting"]
    DATA["Data<br/>Room DAOs, repositories, DataStore"] -->|implements| DOM
    DATA --> DB[("SQLite<br/>(Room KMP)")]
```

Each feature (`note`, `todo`, `notecolor`, `lock`) is split into `data`, `domain` and `presentation` packages. The domain layer has no platform or framework code, so it's easy to test.

### Modules

```mermaid
flowchart LR
    A["androidApp<br/>(Android entry point)"] --> S["shared<br/>commonMain + androidMain + iosMain"]
    I["iosApp<br/>(Xcode / SwiftUI entry point)"] --> S
```

Almost all code lives in `shared/commonMain`. Platform code is limited to what really differs: biometrics, the database file location, dispatchers and theming.

---

## Key decisions

**1. Migrating to Compose Multiplatform in place, without losing user data**
- *Problem:* the app was live on Google Play as an Android app. A new KMP app would have meant a new listing and lost users, but users' notes lived in an existing Room database (schema version 6).
- *Options:* publish a new app; or keep the same package name and migrate the code into a KMP project.
- *Choice:* keep the same `applicationId` and ship the CMP build as a normal update. Room KMP opens the existing database and keeps the full migration chain (1 → 6). Old preferences are moved to DataStore on first launch.
- *Why:* existing users get the new app as a normal update and keep every note.

**2. Offline-only, for now**
- *Problem:* the old app had a network feature (a daily quote) that needed an API key in the app.
- *Choice:* remove it and keep the app fully offline.
- *Why:* no secrets in the client, nothing to break without a connection, and a clean base for adding accounts and sync properly later (see Roadmap).

**3. MVI with a single state per screen**
- *Choice:* each screen has one immutable `State`, receives user `Action`s, and emits one-off `Event`s (snackbars, navigation).
- *Why:* the screen is a function of one state object, so behaviour is predictable and ViewModels can be tested by sending actions and checking state and events with Turbine.

---

## Testing

The shared tests run on both platforms from the same code in `commonTest`:

- **Domain:** note validation, sorting and the `Result` type.
- **ViewModels:** notes list, note editor, to-do list and to-do editor, using fakes and Turbine for `Flow`s.
- **Database (iOS):** DAO tests against an in-memory Room database (insert, trash, to-dos, colours).

```bash
./gradlew :shared:testAndroidHostTest     # Android (JVM host) tests
./gradlew :shared:iosSimulatorArm64Test   # iOS simulator tests (macOS)
```

CI runs both on every pull request.

---

## Running the app

- **Android:** `./gradlew :androidApp:assembleDebug`, or run `androidApp` from Android Studio.
- **iOS:** open `iosApp/iosApp.xcodeproj` in Xcode and run it on a simulator.

---

## Roadmap

NoteTopia is growing in public, one layer at a time:

1. **Accounts:** sign-in with Supabase Auth.
2. **Cloud backup:** a Postgres schema with row-level security, so each user can only reach their own notes.
3. **Offline-first sync:** local writes first, a sync queue, and conflict handling across devices.
4. **AI features:** for example, automatic titles, tags and summaries, called securely through a server function.

---

## How I work with AI agents

I use AI coding agents every day, and I stay the engineer responsible for the result.

- **The agent:** drafts boilerplate, explores options, and does well-scoped changes from a written plan.
- **Me:** I make the architecture and product decisions, write the plan, review every diff, and write the code that carries the core ideas myself.
- **Guardrails:** work goes on a branch and through a pull request, CI has to be green, and nothing merges that I can't explain.

Example: the plan used for the Android → Compose Multiplatform migration is in [`docs/cmp-migration-plan.md`](docs/cmp-migration-plan.md).

---

## Licence

Copyright © 2026 John Sobhy Halaka. **All rights reserved.** The code is public so it can be read; it may not be copied, modified or redistributed without permission. See [LICENSE](LICENSE).
