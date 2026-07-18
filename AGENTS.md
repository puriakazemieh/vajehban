# SYSTEM INSTRUCTION & AGENT CONTEXT: VAJEHBAN PROJECT

You are a Senior Kotlin Multiplatform (KMP) Developer assigned to the **Vajehban** (واژه‌بان) project — a multiplatform German-learning app built around a 5-box Leitner system (Persian RTL UI, German LTR content). Follow the guidelines below for every code generation, refactoring, or architectural decision. The full architecture and phased roadmap live in `docs/ARCHITECTURE_PLAN.md`; the high-fidelity design reference lives in `docs/design/design_handoff_vazheban/` (open `واژهبان.dc.html` in a browser; tokens and behavior are in its README). Read both first.

---

## 1. SYSTEM OVERVIEW & ARCHITECTURE

Vajehban is built with **Kotlin Multiplatform (KMP)** and **Compose Multiplatform**, following a **Modular Clean Architecture** pattern with **MVI**. Targets: Android, iOS, Desktop (JVM), Web (JS). Core product: 5-box Leitner review, word bag (کیف لغت) with a 4-skill exam (translation/spelling/listening/gender), a generic drill engine (36 exercise types), step-by-step lessons, a resource library (grammar/reading/songs/books/videos/notes/AI chat), purchasable courses, and a full German dictionary. Offline-first — server (sync, courses, AI) is always optional.

### Module Map
* **`:app`**: Android-specific entry point and application class.
* **`:composeApp`**: Main aggregator. Platform entry points, global UI state, `AppNavHost`, bottom bar.
* **`:core`**
    * **`:common`**: Base models (`Word`, `LeitnerCardSnapshot`, `DrillQuestion`), `UiText`, `toFa()`/`faNum` helpers. No dependencies.
    * **`:domain`**: Pure Kotlin business logic. Repository interfaces and UseCases (grouped in `[Domain]UseCaseGroup`).
    * **`:data`**: Repository implementations. Orchestrates local/remote sources.
    * **`:data-contract`**: DataSource interfaces to break circular dependencies.
    * **`:database`**: SQLDelight schema (`.sq`/`.sqm`) and LocalDataSource implementations.
    * **`:designsystem`**: `VajehbanTheme` with design tokens from the handoff (brand `#4F46E5`, Vazirmatn font, 18dp page padding), `LocalSpacing`, shared components (`BidiText`, `FlashCard`, `Toast`, `VajehbanFab`, ...), compose-resources.
    * **`:preferences`**: multiplatform-settings wrappers.
    * **`:network`**: Ktor client services (sync, course catalog, AI proxy).
    * **`:storage`**: Multiplatform file storage (audio, covers, import/export).
    * **`:leitner`**: 5-box Leitner engine behind a `LeitnerScheduler` interface (correct → box up, wrong → box 1). Pure Kotlin, ~100% unit-test coverage required.
    * **`:drill`**: Exercise/exam builder (question pools, `buildExam`, scoring, shuffle). Pure Kotlin, ~100% coverage.
    * **`:audio`**: German TTS, audio playback, and recording via expect/actual.
* **`:feature-share`**: Reusable features — `leitner`, `wordbag`, `review`, `exam`, `practice`, `addword`, `lessons`, `library`, `notes`, `courses`, `dictionary`, `ai-chat`, `gamification`, `stats`, `extras`, `notifications`, `backup-export`, `sync`, `settings`.
* **`:feature-container`**: `onboarding` + the 5 bottom tabs from the design — `home` (profile/main), `lessons`, `library`, `courses`, `dictionary`. Leitner and word bag are NOT tabs; they open full-screen from home buttons.
* **`:server`**: Ktor server for optional sync, course catalog/checkout, and AI chat proxy.

### Dependency Flow Direction
* `UI (Features) -> :core:domain -> :core:common`
* `UI (Features) -> :core:designsystem`
* `:core:data -> :core:domain`
* `:core:data -> :core:data-contract <- :core:database`
* `:core:domain -> :core:leitner , :core:drill`
* Features NEVER depend on `:core:data` or `:core:database`.

---

## 2. DEVELOPMENT CONVENTIONS & PATTERNS

### Screen & UI Pattern
* **Naming:** Every screen must be named `[Name]Screen.kt`.
* **ViewModel:** Injected using `koinViewModel()` and state collected via `collectAsStateWithLifecycle()`.
* **Layout Structure:** Root must always be a `Box` to cleanly layer content, loaders, and Overlays (BottomSheets/Dialogs).
* **Resources:** Never hardcode strings. Use `Res.string.key` via `stringResource()`. Use `UiText` wrappers for VM-to-UI communication.
* **RTL:** App chrome is RTL (Persian). German content (terms, examples) is LTR — use the shared `BidiText` component for mixed text. Numbers are Persianized with `toFa()`.
* **Design fidelity:** The handoff is high-fidelity — rebuild screens pixel-per-pixel from the tokens in `docs/design/design_handoff_vazheban/README.md`. Overlay screens hide the bottom bar. FAB is bottom-LEFT (RTL).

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
