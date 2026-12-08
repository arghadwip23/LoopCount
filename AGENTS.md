# AGENTS.md: ReelCounter

Context for AI coding assistants and contributors. Read this before changing code.

## Project
Open-source Android app that counts the Instagram Reels a user watches. Everything stays on the device.

- Language: Kotlin
- UI: Jetpack Compose, Material 3
- Async: Coroutines and Flow
- Storage: Room
- Build: Gradle Kotlin DSL with version catalog (`gradle/libs.versions.toml`)
- Min SDK: 26
- Maintainer is new to Android: prefer simple code and explain non-obvious APIs.

## Status
Setup stage. Nothing is verified on a device yet. Update this section as work lands.

## Modules
| Module | Type | Responsibility | May depend on |
|---|---|---|---|
| `:app` | Android app | Compose UI, ViewModels, permission onboarding, wiring | `:core`, `:data`, `:tracker` |
| `:core` | Pure Kotlin | Models, counting rules, repository interface | nothing |
| `:data` | Android library | Room database, repository implementation | `:core` |
| `:tracker` | Android library | AccessibilityService, Instagram detection, overlay | `:core` |

`:tracker` and `:data` never depend on each other. They meet through interfaces in `:core`.

## Key types
```kotlin
// :core
data class ReelView(val watchedAtMillis: Long, val durationMillis: Long)
 
interface ReelRepository {
    suspend fun record(view: ReelView)
    fun countSince(startMillis: Long): Flow<Int>
}
```
- `ReelCounter` (`:core`): takes (reel index, timestamp) and "left Reels" signals, emits a `ReelView`.
- `ReelDetector` (`:tracker`): turns accessibility events into those signals.
- `ReelCounterService` (`:tracker`): thin glue only, no business logic.

`:app` implements dependency wiring by hand in the `Application` class. The service gets the repository through a provider interface declared in `:core`. No DI framework for now.

## Counting rules
1. A reel counts after it stays on screen for at least 2000 ms.
2. The duration is known when the user moves to another reel or leaves Reels; record it then.
3. The same index counts once per Reels session.
4. Leaving the viewer or turning the screen off ends the session.

## Detection
- Package: `com.instagram.android`
- Event: `TYPE_VIEW_SCROLLED`, index from `event.fromIndex`
- Reels pager view ID ends with `clips_viewer_view_pager` (unverified; Instagram can change it)
- Requires `flagReportViewIds` and `canRetrieveWindowContent`
- `TYPE_WINDOW_STATE_CHANGED` alone may not catch every exit; test this. The package filter hides events from other apps.
- Keep all Instagram-specific strings in one file: `InstagramSelectors.kt`

## Privacy rules (do not break)
- No `INTERNET` permission, analytics or ads.
- Never read or store captions, usernames, messages or screen text.
- Store only timestamps and durations.
- Show a clear disclosure and get consent before opening accessibility settings.

## Conventions
- Package root: `io.github.<username>.reelcounter`
- UI state: one immutable `UiState` per screen, exposed as `StateFlow`
- Dependency versions go only in the version catalog
- `:core` logic needs unit tests
- Commits: `feat:`, `fix:`, `docs:`, `refactor:`, `test:`

## Commands
```
./gradlew assembleDebug
./gradlew test
./gradlew lint
```

## Rules for AI assistants
- Make small changes, one module at a time.
- Do not add dependencies or permissions without asking.
- Do not invent Instagram view IDs; ask for event logs.
- Say when something needs testing on a real device.

## Roadmap
1. Log accessibility events and confirm the view ID and index behaviour
2. `ReelCounter` with unit tests
3. Room storage
4. Dashboard (today and last 7 days)
5. Onboarding and disclosure
6. Floating counter
 