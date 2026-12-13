# NexPlay — Current Handoff

## Current direction

NexPlay 2.0 is a documentation-first architectural modernization, not feature expansion. Preserve product identity, accepted behavior, UI/UX, signing identity and user data. The original product generation is 1.0; its actual published release remains 1.0.0. Future releases use MAJOR.MINOR.

## Branching and versioning decision

The USER selected mainline development with historical branches. `main` remains the active/default branch for NexPlay 2.0 and future development. Preserve the superseded release on historical branch `1.0.0`, created from the exact verified commit of `v1.0.0`, not from the later modernization baseline. Keep the existing tag, release and artifacts unchanged. Future historical branches use the published version without the `v` prefix.

Local historical branch `1.0.0` was created and verified at `dd85d0c7cf21a555d7820e5fe35f368b60932d60`, matching the peeled local tag `v1.0.0`. The active branch remains `main`; the documentation working tree was preserved. Remote synchronization must be confirmed from actual remote refs, independently of this handoff.

## Baseline and evidence

- Source baseline: `1f37ac7331ee8b476804c1e5a3e440a9b8710920`; inspected local main and remote revision, 2026-12-13. Tools revision `66b8ec291867dcf0a89c3d6794cb682ec577ba79`.
- Published v1.0.0 reference: `dd85d0c7cf21a555d7820e5fe35f368b60932d60` as recorded in prior audit; APK SHA-256 `cf135cad4eee7759e9d906d04d6ab05126bc787423393e97d7139b862170ecd1` as historically reported. No new artifact verification claimed.
- M00 local source evidence: 80 source records, 117 tracked files; production Kotlin 41 files; unit test 11 files; instrumentation test 7 files. Evidence integrity checked. The initial governance patch was superseded by the accepted consolidated documentation checkpoint.
- Historical 2026-12-09 audit: 56 unit tests passed; lint 0 errors, 34 warnings, 1 hint; debug and instrumentation APK builds passed. Instrumentation execution and physical-device validation not run. These are historical results, not current build or runtime verification.
- Private prior handoff and local audit artifacts remain ignored and unchanged. This root handoff contains only publication-safe continuation.

## Milestone sequence

| ID | State / purpose |
| --- | --- |
| M00 | Static baseline inspected; environment and device evidence outstanding. |
| M01–M02 | Consolidated documentation and architecture specification applied; static verification PASS and USER accepted the documentation checkpoint. Proposed and TBD decisions remain unresolved. Branching-policy revision passed static verification and was accepted by the USER. Local historical branch creation was verified. Documentation closeout and publication were authorized by the USER. |
| M03 | Incremental codebase modularization after specification acceptance and scoped source inspection. |
| M04 | Evidence-based architecture and implementation corrections. |
| M05 | Reproducible defect resolution and regression verification. |
| M06 | Accepted signed 2.0 release and separately authorized publication. |

The previous roadmap is historical at [docs/history/ROADMAP.md](docs/history/ROADMAP.md). No implementation is authorized by this sequence.

## Open concerns

Large UI files (Audio Player, PlayHub, Playlist, Folders, Video Player, App/Shell); media library lifecycle; Child Lock persistence ownership; database migration readiness; backup/disclosure; API 23 compatibility; partial media permissions; Open With; MediaSession lifecycle; video transitions; lint warnings; release signing guard. These are investigation candidates, not reproduced defects. NexDroid compatibility and current toolchain/runtime evidence remain outstanding.

## Continuation

After verifying publication of the accepted documentation checkpoint on `main` and historical branch `1.0.0`, continue M03 with scoped inspection of the first modularization slice and its direct callers/tests. Establish responsibility boundaries and regression criteria before implementation. Do not change application source, metadata or dependencies without applicable authorization. Current build/runtime verification remains not performed for this documentation candidate.
