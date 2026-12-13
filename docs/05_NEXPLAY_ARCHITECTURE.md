# NexPlay — Architecture

## 1. Solution strategy

NexPlay is a single deployable native Android application. The target is a responsibility-based modular monolith, with cohesive components, explicit in-process boundaries and one authoritative owner per state. Logical boundaries do not mandate Gradle modules, separate processes, Rust, services or extra abstractions. The target refinements below are PROPOSED; the existing single-runtime contract is protected.

## 2. Core flow

```text
MediaStore -> Audio/VideoMediaScanner -> MediaLibraryRepository
  -> Folders / Search / PlayHub / Playlist -> QueueEngine
  -> QueuePlaybackCoordinator -> PlaybackEngine -> single ExoPlayer
  -> Audio Player / Video Player / MediaSession
```

This is a conceptual ownership flow, not a literal dependency graph. UI sends intents through the coordinator and observes state; it must not directly own queue policy or a second playback runtime.

## 3. Building blocks and ownership

| Component | Current source evidence | Contract |
| --- | --- | --- |
| Application composition | `NexPlayApplication.kt` | Application-owned coordinator, playlist and preferences repositories; explicit lifecycle ownership. |
| Media access | `data/media/` | Scanners query/map MediaStore; library owns canonical media and status; no independent feature-owned library. |
| Queue | `domain/queue/` | Own queue items, index, context, mutation, shuffle, repeat and completion policy. |
| Playback integration | `QueuePlaybackCoordinator.kt` | Synchronize queue and player without a hidden queue. |
| Playback runtime | `PlaybackEngine.kt` | Single ExoPlayer, runtime state and transport; no duplicated queue policy. |
| System adapter | `NexPlayPlaybackService.kt`, `NexPlaySessionPlayer.kt` | Reuse application coordinator and same runtime; translate system transport. |
| Playlist | `data/playlist/` | Room persistence and transactions; not runtime queue ownership. |
| Preferences | `data/preferences/`, `ChildLockPattern.kt` | Explicit durable preference ownership; current theme/sort DataStore and Child Lock SharedPreferences are distinct. |
| Visual loading | `MediaVisualLoader.kt` | Bounded in-memory loading, lightweight list visuals and higher-quality embedded artwork path. |
| Platform entry | `MainActivity.kt` | Activity lifecycle and external media intent handling. |
| Presentation | `ui/` | Compose screen and interaction state; render canonical domain state. |

## 4. Dependency and lifecycle direction

Domain queue policy must remain independent of Compose. Platform and persistence boundaries translate Android data into canonical models. Presentation invokes application operations and observes canonical snapshots. The application-scoped coordinator owns one production QueueEngine and PlaybackEngine, and the latter owns one ExoPlayer. MediaSession adapts that runtime. Existing media repository creation is composition-scoped in `NexPlayApp.kt`; whether to move ownership to application scope is PROPOSED, subject to lifecycle/caller inspection. Service lifecycle and process recovery require targeted evidence before changing them.

## 5. Modularization candidates

| Source | Candidate responsibility separation |
| --- | --- |
| AudioPlayerScreen | Full screen, mini player, artwork, transport/progress, formatting |
| PlayHubScreen | Hub, queue screen/rows, shared preview, About dialog, formatting |
| PlaylistScreen | Detail, media rows, summary, Add sheet, name dialog |
| FoldersScreen | Root/detail, rows, selection actions, menus, formatting |
| VideoPlayerScreen | Surface, controls, orientation/system bars, lock interaction |
| NexPlayApp / NexPlayShell | Navigation/layer state, orchestration, presentation shell |

These are candidate boundaries, not mandated file names or permission to rewrite. Inspect direct/transitive callers, state, visibility, imports and tests before each extraction. Keep changes independently reviewable. File size is a signal, not a numerical success criterion. Preserve canonical ownership and behavior.

## 6. Architecture concerns and decisions

- Media library lifecycle: inspect recreation, refresh concurrency and ownership before deciding scope.
- Child Lock: reconcile preference ownership without losing existing stored patterns; migration is TBD.
- Database: schema export and future migration strategy TBD; protect existing data.
- MediaSession: inspect lifecycle, background transport and service restart before correction.
- UI: preserve existing screen behavior during extraction; do not introduce additional state owners.
- Privacy/backup and signing guard: see document 06; changes require separate authorization.

No new runtime, dependency or persistence format is authorized by this specification. Existing architecture contract is retained in [history](history/ARCHITECTURE.md).
