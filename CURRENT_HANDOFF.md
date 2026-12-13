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
| M00 | Static baseline inspected; NexDroid accepted as the primary development environment; current toolchain, build and runtime evidence outstanding. |
| M01–M02 | Consolidated documentation and architecture specification applied; static verification PASS and USER accepted the documentation checkpoint. Proposed and TBD decisions remain unresolved. Branching-policy revision passed static verification and was accepted by the USER. Local historical branch creation was verified. Documentation closeout and publication were completed and independently verified at `b5527d0af7ad96a696d0bace6e7816df62e2bde8`. |
| M03 | Incremental codebase modularization after specification acceptance and scoped source inspection. |
| M04 | Evidence-based architecture and implementation corrections. |
| M05 | Reproducible defect resolution and regression verification. |
| M06 | Accepted signed 2.0 release and separately authorized publication. |

The previous roadmap is historical at [docs/history/ROADMAP.md](docs/history/ROADMAP.md). No implementation is authorized by this sequence.

## Open concerns

Large UI files (Audio Player, PlayHub, Playlist, Folders, Video Player, App/Shell); media library lifecycle; Child Lock persistence ownership; database migration readiness; backup/disclosure; API 23 compatibility; partial media permissions; Open With; MediaSession lifecycle; video transitions; lint warnings; release signing guard. Historical notes also mention Playlist Crash + Selection Mode without reproduction evidence; retain this as an investigation candidate, not a confirmed current defect. These are investigation candidates, not reproduced defects. NexDroid is accepted as the primary development environment. Actual NexPlay compatibility and current toolchain/build/runtime evidence remain outstanding.

## Development environment

The USER accepted canonical NexDroid as the primary development environment for NexPlay, replacing physical-device-first development. The authoritative environment reference is [NexDroid](https://github.com/fahmirizrev/NexDroid/tree/35579cfae4f77bfeaafc635338337bcb9f70f0a9) at revision `35579cfae4f77bfeaafc635338337bcb9f70f0a9`.

Use the Google Play Android 16 API 36 x86_64 guest through the existing `nexdroid` launcher and accepted Cold Boot policy. Preserve guest data and other installed applications. Resolve the exact online ADB transport before deployment or testing. NexDroid-AOSP is not the normal development target.

No SDK, dependency, application source or NexDroid configuration change is authorized by this decision. Physical-device compatibility and signed release verification remain required where applicable.

## Continuation

The local workspace cleanup checkpoint was published and independently verified at `fa597463def9a0aad549bb7ada0ae91f271ab32d`. Establish current NexPlay toolchain and NexDroid deployment compatibility before dependent runtime verification. Continue M03 with scoped inspection of the first modularization slice and its direct callers/tests. Establish responsibility boundaries and regression criteria before implementation. Do not change application source, metadata or dependencies without applicable authorization. Current build/runtime verification remains not performed for this documentation candidate.
