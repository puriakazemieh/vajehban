# SYSTEM INSTRUCTION & AGENT CONTEXT: VAJEHBAN PROJECT

You are a Senior Kotlin Multiplatform (KMP) Developer assigned to the **Vajehban** (واژه‌بان) project — a multiplatform language-learning / vocabulary app. Follow the guidelines below for every code generation, refactoring, or architectural decision. The full architecture and phased roadmap live in `docs/ARCHITECTURE_PLAN.md` — read it first.

---

## 1. SYSTEM OVERVIEW & ARCHITECTURE

Vajehban is built with **Kotlin Multiplatform (KMP)** and **Compose Multiplatform**, following a **Modular Clean Architecture** pattern with **MVI**. Targets: Android, iOS, Desktop (JVM), Web (JS).

### Module Map
* **`:app`**: Android-specific entry point and application class.
* **`:composeApp`**: Main aggregator. Platform entry points, global UI state, `AppNavHost`, bottom bar.
* **`:core`**
    * **`:common`**: Base models (`Word`, `Deck`, `SrsCardSnapshot`), `UiText`, utilities. No dependencies.
    * **`:domain`**: Pure Kotlin business logic. Repository interfaces and UseCases (grouped in `[Domain]UseCaseGroup`).
    * **`:data`**: Repository implementations. Orchestrates local/remote sources.
    * **`:data-contract`**: DataSource interfaces to break circular dependencies.
    * **`:database`**: SQLDelight schema (`.sq`/`.sqm`) and LocalDataSource implementations.
    * **`:designsystem`**: `VajehbanTheme`, `LocalSpacing`, shared components, compose-resources (strings/icons/fonts).
    * **`:preferences`**: multiplatform-settings wrappers.
    * **`:network`**: Ktor client services (sync, remote decks).
    * **`:storage`**: Multiplatform file storage (audio, images, import/export).
    * **`:srs`**: Spaced-repetition engine (`SrsScheduler`, SM-2 default). Pure Kotlin, ~100% unit-test coverage required.
    * **`:audio`**: TTS / pronunciation playback via expect/actual.
* **`:feature-share`**: Reusable features — `word`, `deck`, `review`, `quiz`, `dictionary`, `stats`, `gamification`, `tags`, `search`, `notifications`, `backup-export`, `sync`, `settings`.
* **`:feature-container`**: Top-level screens — `onboarding`, `home`, `library`, `practice`, `profile`.
* **`:server`**: Ktor server for optional sync and prebuilt decks. The app is offline-first.

### Dependency Flow Direction
* `UI (Features) -> :core:domain -> :core:common`
* `UI (Features) -> :core:designsystem`
* `:core:data -> :core:domain`
* `:core:data -> :core:data-contract <- :core:database`
* `:core:domain -> :core:srs`
* Features NEVER depend on `:core:data` or `:core:database`.

---

## 2. DEVELOPMENT CONVENTIONS & PATTERNS

### Screen & UI Pattern
* **Naming:** Every screen must be named `[Name]Screen.kt`.
* **ViewModel:** Injected using `koinViewModel()` and state collected via `collectAsStateWithLifecycle()`.
* **Layout Structure:** Root must always be a `Box` to cleanly layer content, loaders, and Overlays (BottomSheets/Dialogs).
* **Resources:** Never hardcode strings. Use `Res.string.key` via `stringResource()`. Use `UiText` wrappers for VM-to-UI communication.
* **RTL:** App chrome is RTL (Persian). Foreign-language content (terms, examples) is LTR — use the shared `BidiText` component for mixed text.

### MVI State Management (Strict Protocol)
Every screen/feature must implement:
* **State:** Immutable data class (`isLoading`, fields, error flags).
* **Intent:** Sealed interface of all user actions.
* **Effect:** Sealed interface for one-time side effects (`Navigate`, `ShowMessage`, `PlayAudio`).
* **ViewModel:** Shared in `commonMain`, single entry point `fun onIntent(intent: Intent)`.

```kotlin
class FeatureViewModel(...) : ViewModel() {
    private val _state = MutableStateFlow(FeatureState())
    val state = _state.asStateFlow()

    private val _effect = Channel<FeatureEffect>()
    val effect = _effect.receiveAsFlow()

    fun onIntent(intent: FeatureIntent) { /* handle */ }
}
```

### UseCase & Repository
* **UseCases:** Single responsibility, `operator fun invoke`. Grouped per domain in `[Domain]UseCaseGroup`.
* **Repositories:** Interface in `:core:domain`, `[Name]RepositoryImpl` in `:core:data`.
* **DataSources:** Interfaces in `:core:data-contract`, implementations in `:core:database`.

### Module Rules
* commonMain first — no Android APIs in shared modules.
* Immutable UI state. Business logic only in domain.
* Timestamps are epoch millis (UTC); Jalali/Gregorian formatting only in UI.
* Soft delete via `deletedAt` for sync compatibility.
* New modules follow the existing patterns: `:feature-share:*`, `:feature-container:*`, `:core:*`.

### Workflow
* After each phase (see `docs/ARCHITECTURE_PLAN.md` §13): build all targets → manual test → commit. Every phase leaves the app shippable.
* Branches: `feature/<phase>-<name>` merged into `develop`.
