# NoteTopia — Android → Compose Multiplatform Migration Plan

## Context

**Goal:** Convert the legacy Android app (`f:\KMMprojects\android\NoteTopia`) into the Compose Multiplatform app (`f:\KMMprojects\NoteTopia`) so that the **Android build of the CMP project can be uploaded to Google Play as an in-place UPDATE** of the currently-published app — preserving the existing user base, their Room database, and their preferences. iOS is built alongside (full KMP). The app is **offline-only** (networking/Daily Quote feature removed).

**Why migration, not a rewrite:** the legacy app is on an old toolchain (Gradle 8.13, Kotlin 2.0.20, Hilt, Retrofit). The CMP scaffold is already on Gradle 9.1.0 / Kotlin 2.4.0 / AGP 9.0.1 / CMP 1.11.1 and is 100% Compose — so the move is mostly mechanical (DI swap, expect/actual for platform bits) plus a couple of redesigns (biometric, color picker). The top priorities are: **(a) future-proof, ready for new library updates**, and **(b) the existing user DB keeps working**.

**What makes this an *update*, not a new app (non-negotiable invariants):**
- `applicationId` **must** stay `com.john_halaka.noteTopia` (capital **T**) — case-sensitive for Play identity and for the DB path `/data/data/<pkg>/databases/app_db`.
- Room DB file name **`app_db`**, schema **version 6**, and the v6 `identityHash` `1b4ffec68f980e7fc4f556f281f4deaf` must be reproduced **exactly** (entities byte-identical). Then Room opens the existing user DB in place — **no migration runs, no data loss**.
- AAB signed with the existing Play App Signing **upload key**.
- `versionCode` bumped above the current **13** (→ **14**).

---

## Locked decisions (from clarifying Q&A + feedback + verification)

| # | Decision | Choice |
|---|---|---|
| 1 | Package identity | **Match old app exactly**: `applicationId` + namespace + all source packages = `com.john_halaka.noteTopia` (capital T). |
| 2 | Signing | **Play App Signing** — wire an *upload key* into `signingConfigs` via `local.properties`/env. |
| 3 | Scope | **Full KMP now** — common code + Android + iOS actuals together. |
| 4 | Navigation | **JetBrains `navigation-compose` multiplatform** (type-safe `@Serializable` routes). *Not* Navigation 3 (still maturing for non-Android). |
| 5 | DI | **Koin** (replaces Hilt). |
| 6 | DB | **Room KMP** (keep at version 6). |
| 7 | KSP | **KSP2** (KSP1 unsupported on Kotlin 2.4; old app's `ksp.useKSP2=false` is dropped). |
| 8 | Networking | **Removed entirely** — Daily Quote feature deleted; app is offline-only. No Ktor/Retrofit/BuildKonfig/API key/`INTERNET`. |
| 9 | Preferences | **DataStore, no encryption.** One-time read of the old encrypted `MyPrefs` on Android to carry over the user's choice, then plain DataStore. |
| 10 | MVI files | Each contract type (**State, Action, Event**) and the **ViewModel** lives in **its own file**. |
| 11 | UI fidelity | **Reuse legacy composables verbatim** — same colors, spacing, icons, layout, animations. No visual refresh. Where legacy uses Material 2 (`androidx.compose.material.*`), replicate the M2 look **byte-for-byte** using custom Material 3 theme tokens (colors, shapes, typography). No M3-native substitutions that drift visually. Users must see *no visual change* on upgrade. |
| 12 | MVI strictness | Every **explicit user intent** (click, toggle, focus-loss-commit, nav request) → `Action` via `onAction(...)`; every one-off side-effect (toast, nav, snackbar, scroll) → `Channel<Event>` as the single effect sink. UI never mutates state directly. Text input is **not** an Action — see #15. |
| 13 | Bug/leak audit | **Audit-during (no pre-existing list).** While porting each VM/screen, hunt for `Context` leaks, LiveData/Flow subscription leaks, leaked `viewModelScope` jobs, race conditions, missing error states. **Fix as part of the migration, same commit** — no separate cleanup phase. Surface findings inline. |
| 14 | Performance | StateFlow (no LiveData), stable keys for lazy lists, `remember`/`derivedStateOf` for derived state, scope DB reads to the shortest lifecycle that works. Optimize recomposition where safe — never at the cost of #11. |
| 15 | Text input | Use `TextFieldState` (Compose Foundation 1.7+; CMP 1.11.x) as a **field on the MVI `ScreenState`** (e.g. `NoteAddEditState.textFieldState`). UI binds `TextField(state = state.textFieldState)`, holds no text state of its own; commits read `state.textFieldState.text.toString()`. No per-keystroke Action, no per-keystroke recomposition. |
| 16 | Domain layer shape | **No use-case classes.** MVI's `onAction()` is the entry point; trivial CRUD belongs as direct repository calls inside the action handler, real domain logic lives in top-level functions / a `NoteValidator`. Specifically: (a) drop all 16 legacy use-case classes; (b) introduce Repository interfaces (one per feature) + Room implementations — VMs depend only on the interface; (c) port the partition-by-pinned + sort-by-`NoteOrder` logic to a single top-level `List<Note>.applyNoteOrder(order)` extension in `feature/note/domain`; (d) extract the `AddNote` validation into a pure `NoteValidator` returning `NoteValidationError?`, mapped to `UiText` at the presentation layer. |

**Confirmed assumptions:**
- **Module layout = single *logic* module.** Keep the scaffold's two Gradle modules: `:shared` (all app code: domain/data/presentation/UI in packages) + `:androidApp` (thin shell: Application, MainActivity, Koin start, manifest). No `:feature:notes:data` etc.
- **Future-proofing is the priority** for the build stack: prefer the modern `androidLibrary {}` DSL + KSP2 + latest stable Kotlin/AGP/Room. Invest the effort to make this stack work; the classic `com.android.library` + `androidTarget()` fallback exists only if the modern combo proves unworkably broken (last resort).
- `kotlinx-serialization` is **retained** — needed only for type-safe `@Serializable` navigation routes.
- **Logging** → **Kermit** (replaces `android.util.Log`).
- **Dead code dropped:** `material-dialogs` (`:color`,`:input`), `Demo.kt`, `Raw.kt` (rich-text demo, package `com.example.richtexteditor`), unused `datastore-preferences` dep (re-added properly in Phase 3), stale `composeOptions.kotlinCompilerExtensionVersion '1.4.8'`, divergent androidTest BOM, and now the **entire Daily Quote feature** + Retrofit/Gson/`google-services.json`.
- **`NotesSearchScreen`** (commented out of nav) → deferred, not migrated now.

---

## Critical invariants — do NOT break these

1. `applicationId = "com.john_halaka.noteTopia"` (capital T) in `androidApp/build.gradle.kts`.
2. DB: `@Database(entities=[Note, Todo, NoteColor], version=6)`, file name `"app_db"`, no `fallbackToDestructiveMigration`.
3. Entity schemas reproduced **verbatim** (see Phase 2 table — exact column types/nullability/order).
4. All 5 historical migrations registered (ported to `SQLiteConnection` API) so any user on v1–v6 upgrades cleanly; stay at version 6.
5. Copy the exported `5.json` / `6.json` into the CMP schema dir for Room validation.
6. `versionCode = 14`, signed with the upload key.

---

## Progress tracker

- ✅ **Phase 0 — Build foundation (DONE).** Package renamed to `com.john_halaka.noteTopia`; `versionCode = 14`; upload-key signing config; `INTERNET` removed. **Validated stack building on Windows:** Gradle 9.1.0, AGP 9.0.1, Kotlin 2.4.0, KSP 2.3.9 (KSP2), Room 2.7.2, `androidx.sqlite:sqlite-bundled`, Koin 4.1.0, Kermit 2.0.5. The `androidLibrary {}` DSL + KSP2 + Room generates code — **no `androidTarget()` fallback needed**.
- ✅ **Phase 1 — Core + Koin (DONE).** `core/domain` (Result/Error/DataError + helpers, passing unit tests), `core/presentation` (UiText, ObserveAsEvents), `core/util` (DispatchersProvider expect/actual, Kermit AppLogger), `di` (`coreModule` + `appModules()`). Theme deferred to Phase 6.
- ✅ **Phase 2 — Room data layer (DONE, verified on device).** Entities/DAOs/`NoteDatabase`(v6) ported; 5 migrations ported to `SQLiteConnection` (byte-identical SQL to legacy `AppModule.kt`); `BundledSQLiteDriver` for both platforms; `@ConstructedBy` + `expect class DatabaseFactory` pattern; `:shared:testAndroidHostTest` + `:androidApp:assembleDebug` green; identity hash `1b4ffec68f980e7fc4f556f281f4deaf` byte-identical; **on-device test PASSED** — legacy v13 DB opens in place, all rows visible via App Inspector.
- ✅ **Phase 3 — Preferences (DONE, verified on device).** `PreferencesRepository` (Flow-based, typed) replaces legacy sync `PreferencesManager`; `NoteOrder`/`OrderType`/`ViewType` ported to commonMain; Android `SharedPreferencesMigration` auto-maps legacy `MyPrefs` keys 1:1; iOS fresh DataStore; Koin-injected singleton; `datastore 1.1.7` + `security-crypto 1.1.0-alpha06` (androidMain-only). **On-device test PASSED** — legacy v13 prefs appear correctly in the new build. Bug fixes folded in: DI bypass × 3, sync-only API, ad-hoc saveString/getString, encryption-for-non-sensitive-data.
- ✅ **Phase 4 — Domain & repositories (DONE, build green Android+iOS).** Per decision #16: **no use-case classes.** Delivered: (a) 3 Repository interfaces + Room impls (Note/NoteColor/Todo) — VMs depend only on the interfaces; (b) `List<Note>.applyNoteOrder(order)` top-level extension in `feature/note/domain/util/NoteSorter.kt` replaces the 4 `Get*Notes` use cases; (c) `NoteValidator` + `NoteValidationError` enum replace the `AddNote` use case + `InvalidNoteException` (no more Context leak, no exceptions); (d) `NoteValidationError.toUiText()` mapping in `feature/note/presentation`; (e) `Note.noteColors` Compose `Color` list moved to `core/designsystem/NoteColors.kt` (as `defaultNoteColors`); (f) full strings.xml ported to `shared/src/commonMain/composeResources/values/strings.xml` (one-time setup; `Res.string.*` accessors auto-generated); (g) Koin wired (`dataModule` += repos, `domainModule` = `NoteValidator`, `appModule` includes both); (h) unit tests for `NoteValidator` (4 cases) + `applyNoteOrder` (9 cases incl. pinned-first invariant, all 3 sort dimensions × asc/desc, case-insensitive title) — all pass on `:shared:testAndroidHostTest`. **Bug folded in:** `PlatformModules.ios.kt` `NSFileManager.createDirectoryAtPath` was missing `@OptIn(ExperimentalForeignApi::class)` — blocked `:shared:compileKotlinIosArm64` since Phase 3; fixed inline.
- ✅ **Phase 5 — Presentation (DONE, build green Android+iOS).** All 4 ViewModels converted to strict MVI (decisions #12, #15): `NotesViewModel`, `AddEditNoteViewModel`, `TodoListViewModel`, `AddEditTodoViewModel`. (DailyQuoteViewModel deleted with feature.) Each VM splits into 4 files: `<Screen>State.kt`, `<Screen>Action.kt`, `<Screen>Event.kt`, `<Screen>ViewModel.kt`. StateFlow + Channel<Event>; all interactions → `onAction()`; all side-effects (snackbar, nav, biometric prompt) → Channel. TextFieldState on State for form fields (no per-keystroke Action). SavedStateHandle reads nav args. Koin `presentationModule` with `viewModelOf` for each. Turbine + fakes; **47 tests pass** (15 new across the 4 VMs covering init, action→state, action→event, validation, snackbar mapping). **Bugs folded in:** (a) `NotesViewModel` legacy had 4 separate `viewModelScope.launch` blocks for the 4 list flows with manual Job-tracking (`getNotesJob`, `getFavoritesJob`, `getLockedNotesJob`, `getDeletedNotesJob`) + race on init order — replaced with single `combine(5 flows)` reactive to `PreferencesRepository.noteOrder`; (b) legacy `preferencesManager.getNoteOrder()` was synchronous (one-shot read at construction) — now observed as Flow so order changes propagate without re-launching jobs; (c) `AddEditNoteViewModel` legacy threw `InvalidNoteException` from a use case that took `Context` — replaced with pure `NoteValidator` returning `NoteValidationError?` mapped to `UiText` at presentation layer; (d) Kermit `Logger` replaces all `android.util.Log` calls; (e) legacy `NotesViewModel.RestoreNote` could only undo the most recent `DeleteNote` (still applies), and undo now uses an internal `MutableStateFlow<Note?>` instead of a bare `var`; (f) `TodoListViewModel.let { it.reversed() }` → `asReversed()` (no copy).
- ⬜ Phases 6–11: not started.

---

## Target architecture

Single logic module `:shared`, package root `com.john_halaka.noteTopia`, layered as packages (clean arch, MVI — per your skills, adapted to one module):

```
shared/src/
  commonMain/kotlin/com/john_halaka/noteTopia/
    core/
      domain/        Result, Error, DataError, EmptyResult + map/onSuccess/onFailure/asEmptyResult
      presentation/  UiText, ObserveAsEvents, DataError.toUiText()
      designsystem/  Theme, Color, Type, Shape, reusable composables (AppCard…)
      util/          dispatcher provider, StringProvider (expect), AppLogger (Kermit)
    feature/note/      domain | data (NoteDao→entity, RoomNoteDataSource, mappers) | presentation
    feature/todo/      … same shape …
    feature/notecolor/ … same shape …
    feature/lock/      BiometricPromptManager (expect), BiometricResult
    navigation/        Routes (@Serializable), feature graphs, AppNavHost, adaptive chrome
    di/                koin modules (core, data, presentation per feature)
    App.kt             root composable (KoinApplication + AppNavHost)
  androidMain/         Room driver (AndroidSQLiteDriver), DB path, biometric actual, theme/dynamic-color actual, Toast actual, StringProvider actual (resources), Koin androidContext
  iosMain/             Room driver (NativeSQLiteDriver), DB path (App Support dir), biometric actual (LAContext), theme actual (no-op), StringProvider actual, Koin start, MainViewController
  androidHostTest/, iosTest/  unit tests
androidApp/            NoteTopiaApp (Application, startKoin), MainActivity (FragmentActivity), manifest, signing config
iosApp/                existing Xcode project (ComposeUIViewController bridge)
```

**MVI file layout (per feature `presentation`):** each contract type is its own file — `<Screen>State.kt`, `<Screen>Action.kt`, `<Screen>Event.kt`, `<Screen>ViewModel.kt`. The `<Screen>Root` + `<Screen>Screen` composables share one file (`<Screen>Screen.kt`) so the `@Preview` sits next to the pure-state composable.

**Patterns (from your skills):** Result<T,E> + DataError everywhere; MVI per screen; Koin `singleOf`/`viewModelOf`; type-safe `@Serializable` routes; implementations named for what's unique (`RoomNoteDataSource`) — never `Impl`; mappers as extension fns; `koinViewModel()` at Root only.

---

## Dependency target (version catalog — exact pins validated in Phase 0)

| Concern | Library | Notes |
|---|---|---|
| Compose UI | `org.jetbrains.compose.*` 1.11.1 (in scaffold) | keep |
| Lifecycle/VM | `org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose` + `runtime-compose` | multiplatform VM |
| Navigation | `org.jetbrains.androidx.navigation:navigation-compose` | type-safe routes |
| Window size class | `org.jetbrains.compose.material3:material3-window-size-class` | adaptive chrome in common |
| Room | `androidx.room:room-runtime` / `room-compiler` (KSP) **2.7.x+** | KMP; entities unchanged |
| KSP | `com.google.devtools.ksp` **KSP2**, version == Kotlin 2.4.0, **≥ 2.3.6** | required for `androidLibrary` DSL |
| Room Gradle plugin | `androidx.room` | schema dir + validation |
| SQLite driver | `androidx.sqlite:sqlite-bundled` (or `-framework`) | cross-platform driver |
| Koin | `io.insert-koin:koin-core` / `koin-compose` / `koin-compose-viewmodel` (4.x) | `koinViewModel()` in common |
| Coroutines | `org.jetbrains.kotlinx:kotlinx-coroutines-core` | already KMP |
| Serialization | `org.jetbrains.kotlinx:kotlinx-serialization-json` + `plugin.serialization` | **nav routes only** (no networking) |
| DataStore | `androidx.datastore:datastore-preferences` (KMP) | replaces EncryptedSharedPreferences |
| Rich text | `com.mohamedrejeb.richeditor:richeditor-compose` **CMP build** (≥1.0.0-rc06) | commonMain |
| Color picker | *(no KMP lib)* — small Canvas-based HSV picker in commonMain | replaces skydoves (Android-only) |
| Logging | `co.touchlab:kermit` | replaces android.util.Log |
| Testing | `kotlinx-coroutines-test`, `turbine`, `assertk`, `kotlin-test` | per skills |

**Removed from the stack** (offline-only): Ktor, Retrofit, Gson, BuildKonfig, `security-crypto` (except a one-time Android migration read), `runtime-livedata`, `google-services.json`/Firebase.

**Build-stack note (Phase 0 gate):** `com.android.kotlin.multiplatform.library` + KSP2 + Room is the future-proof target but the riskiest combo. Per your priority, **make this work**: use KSP 2.3.6+, latest stable Room 2.7.x+, and validate code-gen for both Android and iOS source sets. Only if it's unworkably broken fall back to classic `com.android.library` + `androidTarget()`.

---

## Phased migration plan

Each phase ≈ one session. Verify at the end of each before moving on.

### Phase 0 — Build & dependency foundation  ✅ DONE
- Make the **androidLibrary DSL + KSP2 + Room** combo work (future-proof target). Validate code-gen on Android + iOS source sets; only fall back to classic `androidTarget()` if unworkably broken.
- Rename all scaffold packages `com.john_halaka.notetopia` → `com.john_halaka.noteTopia` (sources + namespaces: `shared.namespace`, `androidApp.namespace`/`applicationId`). Align iOS bundle id to `com.john_halaka.noteTopia.NoteTopia` (cosmetic; iOS has no existing users).
- Populate `libs.versions.toml` with the target table above. Apply plugins `apply false` at root.
- `gradle.properties`: drop `ksp.useKSP2=false`; keep config-cache/build-cache (verify Room/KSP are config-cache compatible; disable only if forced).
- Add `signingConfigs` reading upload-key path/pass from `local.properties`; wire into `release` build type.
- Set `versionCode = 14`, `versionName = "2.2"`. `minSdk 24 / targetSdk 36 / compileSdk 36` (unchanged).
- **No** `INTERNET` permission (offline). Keep launcher activity; drop the MaterialComponents XML theme (pure-Compose theme later).
- **Verify:** `:androidApp:assembleDebug` builds and installs; app launches to a blank screen.

### Phase 1 — Common architecture core + Koin bootstrap  ✅ DONE
- `core/domain`: `Error`, `Result<D,E>`, `EmptyResult`, `DataError`, and `map/onSuccess/onFailure/asEmptyResult` (verbatim from the error-handling skill).
- `core/presentation`: `UiText` (DynamicString / StringResource), `ObserveAsEvents(Flow)`, `DataError.toUiText()`.
- `core/util`: coroutine dispatcher provider (`DispatchersProvider` expect/actual), `AppLogger` (Kermit). *(StringProvider dropped — string-resource needs handled via typed errors in Phase 4.)*
- `core/designsystem`: port `Color.kt`/`Theme.kt`/`Type.kt`/`Shape.kt` — theme skeleton in common; Android-only bits (status bar, Material You dynamic color) stubbed via expect/actual (filled in Phase 7).
- Koin: `koinApplication {}` / `startKoin` bootstrap in `:shared`; add `koin-core`/`koin-compose`/`koin-compose-viewmodel`. `KoinApplication` composable wrapper in `App.kt`.
- **Verify:** common types compile across both targets; a trivial Koin graph resolves in a unit test.

### Phase 2 — Room data layer (the data-preservation core)  🔄 IN PROGRESS
- Move entities to `commonMain` **unchanged** (exact schema — table `Note`, `todo_table`, `note_color_table`):

  | Entity | Table | Columns |
  |---|---|---|
  | `Note` | `Note` | `id: Int?` PK (no autogen), `title: String`, `content: String`, `timestamp: Long`, `color: Int`, `isFavourite: Boolean=false`, `isDeleted: Boolean=false`, `isPinned: Boolean=false`, `isLocked: Boolean=false` |
  | `Todo` | `todo_table` | `id: Int?` PK **autoGenerate**, `title: String`, `description: String?`, `completed: Boolean` |
  | `NoteColor` | `note_color_table` | `id: Int=0` PK **autoGenerate**, `argb: Int` |

  (No type converters — all primitives. Keep `@Query` SQL strings verbatim, incl. lowercase `note` table refs — case-insensitive, don't "fix".)
- Port `NoteDao`, `TodoDao`, `NoteColorDao` to common (same signatures; `Flow`/`suspend`/`Int`/`List` — all KMP-legal).
- `@Database(entities=[Note,Todo,NoteColor], version=6, exportSchema=true)` + abstract DAOs + `DATABASE_NAME="app_db"`.
- KMP builder: `expect fun createDatabase(...): NoteDatabase` → `Room.databaseBuilder<NoteDatabase>(name = <absolute path>).addMigrations(...)`. Android path = `context.getDatabasePath("app_db").absolutePath`; iOS path = App Support dir + `app_db`. **No** `fallbackToDestructiveMigration`.
- Port all 5 migrations to `Migration(start,end){ migrate(conn: SQLiteConnection) }` using `conn.execSQL(...)` (SQL unchanged). Register all five.
- Copy `5.json`/`6.json` into the CMP schema dir; configure `room { schemaDirectory(...) }` **plus** `ksp { arg("room.schemaLocation", ...) }` (the `room{}` block alone doesn't reach the KSP processor under `androidLibrary`). ✅ Identity hash verified **byte-identical** to the published schema (`1b4ffec68f980e7fc4f556f281f4deaf`).
- SQLite driver expect/actual (AndroidSQLiteDriver / NativeSQLiteDriver).
- Koin `dataModule`: `singleOf(::createDatabase)`, expose DAOs.
- **Verify:** unit test opens an in-memory DB, inserts, reads back. **Then the real test:** install the **old** app, seed data, install this build over it, confirm rows survive.

### Phase 3 — Preferences (DataStore + one-time migration)  ✅ DONE
- Multiplatform `PreferencesManager` over DataStore (`note_order`, `order_type`, `view_type`). **No encryption.**
- `androidMain`: one-time migration reads old `EncryptedSharedPreferences` file `MyPrefs` (keep `security-crypto` **androidMain-only** for this single read), writes the values to plain DataStore, sets a "migrated" flag. After migration, encryption is gone.
- `iosMain`: fresh DataStore (no migration).
- Fix the DI-bypass bug: screens no longer `new PreferencesManager(context)`; inject the singleton everywhere.
- Koin: `singleOf(::PreferencesManager)`.
- **Verify:** old app sets a sort order → install new build → order persists.

### Phase 4 — Domain & repositories (no use-case classes — decision #16)
- **Models already ported** in Phase 2 (`Note`, `Todo`, `NoteColor`) and Phase 3 (`NoteOrder`/`OrderType`/`ViewType`). Move `Note.noteColors` Compose `Color` list → `core/designsystem` (it's a UI concern, not domain).
- **Drop all 16 legacy use case classes** (`NoteUseCases` aggregator + 11 note use cases, `NoteColorUseCases` aggregator + 5 color use cases). They were 13 trivial passthroughs + 4 sort-duplicators + 1 validator-with-Context-leak — all replaced by the items below.
- **Repository layer (interface in domain, Room impl in data):**
  - `feature/note/domain/repository/NoteRepository.kt` — same shape as legacy (`getNotes/getNoteById/insertNote/deleteNote/getFavouriteNotes/getLockedNotes/getDeletedNotes/updateNote/moveNoteToTrash/pinNote/lockNote`). Returns `Flow<List<Note>>` / suspend.
  - `feature/notecolor/domain/repository/NoteColorRepository.kt` — `getAll(): List<NoteColor>`, `insert(argb)`, `delete(NoteColor)`, `deleteAll()`, `colorExists(argb): Int`.
  - `feature/todo/domain/repository/TodoRepository.kt` — port legacy verbatim (`getAllTodos/addTodo/deleteTodo/getTodoById`).
  - Impls: `RoomNoteRepository`, `RoomNoteColorRepository`, `RoomTodoRepository` — thin wrappers around the corresponding DAOs.
- **Sort logic as a top-level extension** (replaces `GetNotes`/`GetFavouriteNotes`/`GetLockedNotes`/`GetDeletedNotes`): `fun List<Note>.applyNoteOrder(order: NoteOrder): List<Note>` in `feature/note/domain/util/NoteSorter.kt`. Partitions by `isPinned`, sorts each partition per `NoteOrder`/`OrderType`, concatenates. The deleted-notes variant (no pinned partition) is handled by the caller — the extension sorts whatever list it's given, partition-or-not is decided by the caller passing the right list.
- **Validation extracted (replaces `AddNote` + `InvalidNoteException`):**
  - `feature/note/domain/model/NoteValidationError.kt` — `enum class NoteValidationError { TitleEmpty, ContentEmpty }`.
  - `feature/note/domain/validation/NoteValidator.kt` — `class NoteValidator { fun validate(note: Note): NoteValidationError? }` (pure, no Context, no Android imports).
  - `feature/note/presentation/NoteValidationErrorExt.kt` — `fun NoteValidationError.toUiText(): UiText` maps to `R.string.the_title_cannot_be_empty` / `R.string.the_content_of_the_note_cannot_be_empty` via Compose Multiplatform `StringResource`.
  - Legacy `InvalidNoteException` is **not ported** — typed errors replace exceptions per decision #13.
- **Koin:** `dataModule` += `single<NoteRepository> { RoomNoteRepository(get()) }` + NoteColor + Todo; new `domainModule` = `singleOf(::NoteValidator)`. (Aggregator classes like `NoteUseCases` are gone.)
- **Verify:** unit tests for `NoteValidator` (3 cases: blank title, blank content, valid), for `applyNoteOrder` (pinned-first ordering, sort by title/date/color × asc/desc), and a trivial repository smoke test against an in-memory DB (reuse Phase 2 test infra).

### Phase 5 — Presentation (MVI ViewModels)
- Convert all 4 remaining VMs to **StateFlow** + effect **Channel** (drop LiveData): `NotesViewModel`, `AddEditNoteViewModel`, `TodoListViewModel`, `AddEditTodoViewModel`. (DailyQuoteViewModel is deleted with the feature.)
- **One file per contract type:** `<Screen>State.kt`, `<Screen>Action.kt`, `<Screen>Event.kt`, `<Screen>ViewModel.kt`. Formalize the event-reducer pattern into State/Action/Event + `onAction()`. Map errors via `DataError.toUiText()`.
- `SavedStateHandle` for form fields (AddEdit screens) + nav args.
- Koin `viewModelOf(::NotesViewModel)` etc. per feature presentation module.
- **Strict MVI (decision #12):** every click / text-change / focus-change → `Action` → `onAction()`; every toast / snackbar / nav / scroll-to → `Channel<Event>`. UI never touches state directly.
- **Audit-and-fix (decision #13):** while porting each VM, hunt for `Context` leaks, uncleared LiveData/Flow subscriptions, leaked `viewModelScope` jobs, race conditions, missing error states. Fix in the same commit; call out each fix in the commit message.
- **Verify:** Turbine tests on state transitions.

### Phase 6 — UI screens + design system
- **1:1 composable port (decision #11):** copy legacy composables from `android/NoteTopia/app/src/main/java/com/john_halaka/noteTopia/ui/presentaion/` verbatim — same colors, spacing, icons, animations, layout. No visual refresh. Where legacy uses Material 2, replicate the M2 look byte-for-byte via **custom Material 3 theme tokens** (custom `ColorScheme`/`Shapes`/`Typography` that match M2 values) — no M3-native component substitutions that drift visually.
- Port composables to commonMain, `<Screen>Root` (holds VM via `koinViewModel()`, observes events) + `<Screen>Screen` (pure state/onAction, `@Preview`) in one file.
- Screens: Notes (home/fav/locked/deleted — reuse `NotesViewModel`), AddEditNote, TodoList, AddEditTodo. (No DailyQuote screen.)
- Rich text editor: upgrade `richeditor-compose` to CMP build; `RichTextField` → common.
- Color picker: replace skydoves with a small **Canvas HSV picker** in commonMain (`ColorPickerComponents.kt`); same callback shape.
- Adaptive chrome: port `Navigation.kt` drawer/bar/rail using CMP `WindowSizeClass`; `calculateWindowSizeClass` → multiplatform variant.
- **Verify:** each screen renders with sample state in `@Preview`; navigation not wired yet (Phase 8).

### Phase 7 — Platform capabilities (expect/actual)
- `BiometricPromptManager` (expect): `androidMain` = `androidx.biometric.BiometricPrompt` (MainActivity must extend `FragmentActivity`/`AppCompatActivity` — required by BiometricPrompt); `iosMain` = `LocalAuthentication.LAContext`. Keep the `Settings.ACTION_BIOMETRIC_ENROLL` + `ActivityResultContracts` flow in `androidMain`.
- `Toast` → prefer Compose Snackbars via MVI `Event`; keep `expect fun showToast(...)` only where unavoidable (iOS → UIAlertController).
- Theme actuals: status-bar color + Material You `dynamicColorScheme` in `androidMain`; no-op/insets in `iosMain`.
- `Build.VERSION.SDK_INT` → `expect val sdkInt` or fold into platform actuals.
- **Verify:** biometric flow on Android device; iOS builds.

### Phase 8 — Navigation assembly
- `@Serializable` route objects (`NoteListRoute`, `NoteDetailRoute(noteId)`, `AddEditNoteRoute(noteId,color)`, `TodoListRoute`, `AddEditTodoRoute(todoId)`). (No `DailyQuoteRoute`.)
- **Refactor `AddEditNoteViewModel` + `AddEditTodoViewModel`** to read nav args via `savedStateHandle.toRoute<XRoute>()` (type-safe) instead of the temporary string-key `get<Int>("noteId")` reads left as TODOs in Phase 5. Pattern:
  ```kotlin
  val route = savedStateHandle.toRoute<AddEditNoteRoute>()
  val noteIdArg = route.noteId?.takeIf { it != -1 }
  val noteColorArg = route.noteColor
  ```
- Feature nav graphs (`NavGraphBuilder.noteGraph(...)`) with intra-feature `NavController` + cross-feature callbacks.
- `AppNavHost` assembles all graphs; adaptive chrome from Phase 6 wraps it.
- **Verify:** full click-through of all live screens; back stack correct.

### Phase 9 — App wiring
- `androidApp/NoteTopiaApp` (Application): `startKoin { androidContext(this); modules(core + all feature data/presentation modules) }`.
- `androidApp/MainActivity` (FragmentActivity): `setContent { KoinApplication { App() } }`.
- `iosMain`: Koin start (`startKoin` in `MainViewController`/`MainComposable`), `MainViewController { App() }`.
- Final manifest: launcher activity, icons, `app_name="NoteTopia"`, `USE_BIOMETRIC` permission (if not implied). No `INTERNET`.
- **Verify:** cold start on Android + iOS simulator, full flow.

### Phase 10 — iOS completion & cross-platform QA
- Confirm iOS actuals (Room driver path, biometric LAContext, DataStore, theme).
- Run on iOS simulator end-to-end.
- Cross-platform unit tests pass (`:shared:testAndroidHostTest`, `:shared:iosSimulatorArm64Test`).

### Phase 11 — Release (Play Store update)
- Enable `signingConfigs` (upload key from `local.properties`); `:androidApp:bundleRelease`.
- If enabling `minifyEnabled=true`: add R8 keep rules for Room and Koin.
- `versionCode=14`. Icons (reuse `notetopia_launcher` mipmaps), label, backup rules.
- **Upload to the existing Play Console listing** as a new release (same applicationId + upload key → accepted as update).

---

## Per-feature migration map (old → new)

| Feature | Old location | New location | Key change |
|---|---|---|---|
| Notes (CRUD, fav/trash/pin/lock) | `feature_note/*` + `ui/presentaion/notes_list` | `feature/note/{domain,data,presentation}` | Room KMP, MVI, Context→StringProvider |
| Add/Edit Note | `ui/presentaion/add_edit_note` | `feature/note/presentation` | richeditor CMP, Canvas color picker, SavedStateHandle |
| Note Colors | `feature_note_color/*` | `feature/notecolor/{domain,data,presentation}` | Room KMP |
| Todos | `feature_todo/*` + `ui/.../todo_list` (pkg `mytodo`) | `feature/todo/{domain,data,presentation}` | consolidate packages |
| Lock/Biometric | `feature_lock_note/BiometricPromptManager` | `feature/lock/` | expect/actual (Android biometric / iOS LAContext) |
| Preferences | `feature_note/data/PreferencesManager` | `core/...` + feature | EncryptedSharedPreferences→DataStore (no encryption) |
| DI | `di/AppModule` (Hilt) | `feature/*/di` + app `startKoin` | Hilt→Koin |
| Nav | `Navigation.kt` + `ui/Screen.kt` | `navigation/` | androidx.nav→JetBrains nav-compose (type-safe) |
| Theme | `ui/theme/*` | `core/designsystem` | common + expect/actual for status bar/dynamic color |
| ~~Daily Quote~~ | ~~`feature_daily_quote/*`~~ | **deleted** | feature + networking removed (offline-only) |

## Top risks (watch list)
1. **androidLibrary DSL + KSP2 + Room** — Phase-0 gate; future-proof target, fallback = classic `androidTarget()` only if unworkable.
2. **`android.content.Context` eradication** — PreferencesManager, AddNote use case, AddEditNoteVM, ~8 UI files → StringProvider / inject.
3. **Schema fidelity** — one wrong column type/nullability/order breaks the identity hash → forces destructive migration → data loss. Validate against `6.json`.
4. **BiometricPrompt needs FragmentActivity** — Android MainActivity base class decision.
5. **Config-cache compatibility** — some KSP/Koin versions aren't config-cache clean; may need `org.gradle.configuration-cache=false`.

## Verification (end-to-end)
- **Data preservation (do early, repeat at release):** install old v13 APK → create notes/todos/colors, set sort order → install new CMP build (same applicationId, upload-signed debug or release) **over it** → assert all data + preferences present, no crash, no migration log.
- **Build matrix:** `:androidApp:assembleDebug`, `:androidApp:bundleRelease`, `:shared:testAndroidHostTest`, `:shared:iosSimulatorArm64Test`, run on iOS simulator.
- **Identity hash check:** compare generated `6.json` identity hash to `1b4ffec68f980e7fc4f556f281f4deaf`.
- **Feature smoke test** per screen (create/edit/delete/pin/fav/lock/restore, biometric unlock).

## Suggested session split
- Session 1: Phase 0 (foundation) + Phase 1 (core) — building, navigable-empty skeleton with Koin + Result types.
- Session 2: Phase 2 (Room) — **including the in-place data-preservation test on a device**.
- Session 3: Phases 3–4 (prefs, domain).
- Session 4: Phases 5–6 (presentation + UI).
- Session 5: Phases 7–9 (platform expect/actual + nav + wiring).
- Session 6: Phases 10–11 (iOS QA + release).
