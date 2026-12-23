# NexPlay — Current Handoff

## Current direction

NexPlay 2.0 is a documentation-first architectural modernization, not feature expansion. Preserve product identity, accepted behavior, UI/UX, signing identity and user data. The original product generation is 1.0; its actual published release remains 1.0.0. Future releases use MAJOR.MINOR.

## Branching and versioning decision

The USER selected mainline development with historical branches. `main` remains the active/default branch for NexPlay 2.0 and future development. Preserve the superseded release on historical branch `1.0.0`, created from the exact verified commit of `v1.0.0`, not from the later modernization baseline. Keep the existing tag, release and artifacts unchanged. Future historical branches use the published version without the `v` prefix.

Local historical branch `1.0.0` was created and verified at `dd85d0c7cf21a555d7820e5fe35f368b60932d60`, matching the peeled local tag `v1.0.0`. The active branch remains `main`; the documentation working tree was preserved. Remote synchronization was independently verified during M01–M02 closeout: `main` at `b5527d0af7ad96a696d0bace6e7816df62e2bde8`, historical branch `1.0.0` and peeled release tag at the release commit above.

## Baseline and evidence

- Source baseline: `1f37ac7331ee8b476804c1e5a3e440a9b8710920`; inspected local main and remote revision, 2026-12-13. Tools revision `66b8ec291867dcf0a89c3d6794cb682ec577ba79`.
- Published v1.0.0 reference: `dd85d0c7cf21a555d7820e5fe35f368b60932d60` as recorded in prior audit; APK SHA-256 `cf135cad4eee7759e9d906d04d6ab05126bc787423393e97d7139b862170ecd1` as historically reported. No new artifact verification claimed.
- M00 local source evidence: 80 source records, 117 tracked files; production Kotlin 41 files; unit test 11 files; instrumentation test 7 files. Evidence integrity checked. The initial governance patch was superseded by the accepted consolidated documentation checkpoint.
- Historical 2026-12-09 audit: 56 unit tests passed; lint 0 errors, 34 warnings, 1 hint; debug and instrumentation APK builds passed. Instrumentation execution and physical-device validation not run. These are historical results, not current build or runtime verification.
- Private prior handoff and historical notes are retained locally. The USER authorized removal of the obsolete local workspaces; their former audit artifacts must not be assumed available. This root handoff contains only publication-safe continuation.

## Milestone sequence

| ID | State / purpose |
| --- | --- |
| M00 | Static baseline inspected; NexDroid accepted as primary development environment; native debug build on both OSes and Ubuntu install/launch/persistence verified on 2026-12-18. Full regression pending. |
| M01–M02 | Consolidated documentation and architecture specification applied; static verification PASS and USER accepted the documentation checkpoint. Proposed and TBD decisions remain unresolved. Branching-policy revision passed static verification and was accepted by the USER. Local historical branch creation was verified. Documentation closeout and publication were completed and independently verified at `b5527d0af7ad96a696d0bace6e7816df62e2bde8`. |
| M03 | COMPLETE 2026-12-23. UI ownership modularization in seven slices (playlist, folders, playhub, audioplayer, shell, videoplayer, app): giant flat `ui/` files extracted into feature packages `ui/playlist`, `ui/folders`, `ui/playhub`, `ui/audioplayer`, `ui/shell`, `ui/videoplayer`, `ui/app`, `ui/search`, `ui/childlock`, `ui/components`; no flat `.kt` remains in `ui/`. Behavior-preserving moves only; each slice verified with assembleDebug, testDebugUnitTest, lintDebug and assembleDebugAndroidTest on Omarchy via NexDroid, USER validated, committed and pushed. Media repository ownership remains composition-scoped in `NexPlayApp`; moving it to application scope stays PROPOSED for M04 lifecycle inspection. The VideoPlayer composable moved intact (~1,156 lines); dissecting it is separate higher-risk work. Temporary `M03_BLUEPRINT.md` deleted at closeout. |
| M04 | IN PROGRESS 2026-12-23. First corrections complete and pushed (`25c381f`, `1e625a8`, `4344388`): folder identity `folderKey` deduplicated into `domain/model/FolderInfo.kt` (data layer no longer imports UI); `MediaLibraryRepository` moved to application scope in `NexPlayApplication` (state now survives activity recreation; refresh-on-resume unchanged); VideoPlayer dissected into `VideoPlayerSystemBars`, `VideoPlayerChildLockOverlay`, `VideoPlayerTopBar`, `VideoPlayerBottomControls` with explicit callbacks, screen reduced from 1,233 to ~654 lines. Each step verified with assembleDebug, testDebugUnitTest, lintDebug and assembleDebugAndroidTest on Omarchy via NexDroid and USER validated. Remaining candidates: MediaSession lifecycle, Child Lock persistence ownership, database migration readiness, duplicated duration/title formatters (compare behavior and test before merging). |
| M05 | Reproducible defect resolution and regression verification. |
| M06 | Accepted signed 2.0 release and separately authorized publication. |

The previous roadmap is historical at [docs/history/ROADMAP.md](docs/history/ROADMAP.md). No implementation is authorized by this sequence.

## Open concerns

 Child Lock persistence ownership; database migration readiness; backup/disclosure; API 23 compatibility; partial media permissions; Open With; MediaSession lifecycle; video transitions; lint warnings; release signing guard. Historical notes also mention Playlist Crash + Selection Mode without reproduction evidence; retain this as an investigation candidate, not a confirmed current defect. These are investigation candidates, not reproduced defects. NexDroid is accepted as the primary development environment. Full NexPlay compatibility and application regression evidence remain outstanding beyond the scoped Android environment validation.

## Development environment — 2026-12-18

NexDroid remains the primary development environment. The current authoritative reference is [NexDroid](https://github.com/fahmirizrev/NexDroid), with independent Google Play Android 16 API 36 x86_64 guests on Windows and Ubuntu and shared platform/image/Gradle archives. Cold Boot and explicit verified ADB target resolution remain required. The AOSP guest was excluded from reconstruction.

Source alignment at pre-closeout revision `9c3c6501db204c194d4a0e09ae3a87d43dc4cb33`: only nexplay_kotlin/gradle/gradle-daemon-jvm.properties changed, selecting JDK 21 instead of 25 with matching provisioning URLs. Gradle 9.5.0, AGP 9.3.2, Kotlin Compose 2.2.10, KSP 2.3.11, Java compatibility 11, minSdk 23 and compile/target SDK 37 preserved. Blob integrity confirmed 59 identical status entries and one actual source configuration change.

Windows assembleDebug passed (258.6 s, 4 executed and 33 up-to-date); Ubuntu first assembleDebug passed (196 s, 37 executed); unchanged rebuild passed in one second (37 up-to-date). Ubuntu uses the native mirror ~/.local/share/nexdroid/builds/nexplay via nexdroid build nexplay; deploy an authorized standalone APK with nexdroid install APK. The owner accepted installation, launch and persistence on Ubuntu. Debug SHA-256 values: Windows b3c0a770e5c612825d65f3339902ae5597d88614263b6fceb3c7647bbf1caac3; Ubuntu b6b50a4bc5365d5adb6052d532722d15fbacc1c2bc7138526f130166ec7a459b. Different build/cache conditions do not establish a controlled performance comparison.

No app source, release metadata, signing or architecture changes. Current unit tests, lint, instrumentation, physical-device compatibility and signed release verification were not rerun; the earlier audit remains historical.

## Continuation

The local workspace cleanup checkpoint was published and independently verified at `fa597463def9a0aad549bb7ada0ae91f271ab32d`. The scoped debug toolchain and Ubuntu deployment compatibility are established; recheck as relevant before dependent runtime verification. M03 is complete; M04 first corrections are complete. Continue M04 from the remaining candidates above, or move to M05 when the USER decides corrections are sufficient. Do not change application source, metadata or dependencies without applicable authorization. Full application regression and release verification remain pending; the Android environment acceptance does not promote the 2.0 candidate.
