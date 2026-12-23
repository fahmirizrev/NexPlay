# NexPlay M03 — UI Modularization Blueprint (TEMPORARY)

Status: APPROVED by the USER 2026-12-23 as a temporary working document. This file is deleted at M03 closeout; durable architecture ownership remains in `docs/05_NEXPLAY_ARCHITECTURE.md` and slice progress in `CURRENT_HANDOFF.md`. Approval of this blueprint authorizes slice execution one at a time, each as a reviewed diff; it does not authorize commit or push of source changes without USER validation. Baseline evidence: NexPlay `main` at `800a3a8`, clean working tree, inspected on the Omarchy HOST 2026-12-23 (file sizes and top-level declaration map). Governing contracts: `docs/05_NEXPLAY_ARCHITECTURE.md` (responsibility-based modular monolith, one authoritative owner per state, logical boundaries do not mandate Gradle modules), `GUIDE.md` (decomposition follows responsibility, not line-count targets; preserve accepted behavior), `CURRENT_HANDOFF.md` (M03 = incremental codebase modularization after scoped inspection).

## Why this exists

Production Kotlin is 20,704 lines; 14,785 lines (71%) sit in package `ui` across 14 files. The five giant screens total 10,286 lines: AudioPlayerScreen 2,612, PlayHubScreen 2,403, PlaylistScreen 2,157, FoldersScreen 1,769, VideoPlayerScreen 1,345, followed by NexPlayShell 1,124 and NexPlayApp 932. Outside `ui`, sizes are healthy (data/media 1,907; playback 1,675; data/playlist 776; domain/queue 616), so M03 is an operation on package `ui`, not on the whole codebase. File size is the signal, not the success criterion (docs/05 §5).

## Working agreement

- USER (Friz): direction and decisions. Approves this blueprint, approves each slice map if it deviates, validates each slice result. Does not perform maintenance execution.
- Soul: writes the blueprint and per-slice work orders, reviews agent output against the blueprint and the diff, records state in the handoff at closeout.
- Coding agent on the HOST (OpenCode): executes one slice at a time — moves declarations, fixes imports/visibility, iterates build and tests until green, reports evidence. Never commits, pushes, or expands scope without explicit USER instruction.

## Target structure (folder per feature)

```text
ui/
  app/          NexPlayApp composition only
  shell/        NexPlayShell, layer composables, bottom bar, tab/layer enums
  audioplayer/  full screen, header, identity, artwork, progress, transport, footer
  miniplayer/   AudioMiniPlayer and its artwork fallback
  playhub/      hub, queue card, queue screen/rows, preview, About dialog
  playlist/     summary row, detail screen, media row, add sheet, name dialog
  folders/      root, detail, selection bar, menus, rows
  videoplayer/  screen surface, controls, system-bar/lock interaction
  search/       SearchScreen
  childlock/    ChildLockPattern
  components/   only components proven to be used across features
  format/       only formatting/label helpers proven behavior-identical
  theme/        unchanged
```

Ownership rule: a declaration belongs to the feature that uses it, not to the file it historically sits in. Two known leaks decide this rule in practice: `PlayHubPlaylistSummaryRow` currently lives in PlaylistScreen but belongs to PlayHub; `AudioMiniPlayer` lives in AudioPlayerScreen but is consumed by the shell.

## Per-feature file map (from the 2026-12-23 declaration inspection)

### playlist/ (from PlaylistScreen.kt, 2,157 lines, 5 declarations)
- `PlaylistDetailScreen.kt` — PlaylistDetailScreen
- `PlaylistMediaRow.kt` — PlaylistMediaRow
- `AddToPlaylistSheet.kt` — AddToPlaylistSheet
- `PlaylistNameDialog.kt` — PlaylistNameDialog
- `PlayHubPlaylistSummaryRow` moves to `playhub/`, not here.

### folders/ (from FoldersScreen.kt, 1,769 lines)
- `FoldersScreen.kt` — FoldersScreen, FolderRow
- `FolderDetailScreen.kt` — FolderDetailScreen, FolderDetailSelectionActionBar(+Height), FolderMoreMenu
- `FolderMediaRow.kt` — MediaRow
- `MediaSortMenu.kt` — MediaSortMenu, SortMenuItem
- `FolderLabels.kt` — hasPermissionDenied, hasScanFailure, formatFolderSubtitle, formatMediaSubtitle, formatMediaDuration (format helper stays local until the format/ decision below)

### playhub/ (from PlayHubScreen.kt, 2,403 lines)
- `PlayHubScreen.kt` — PlayHubScreen, PlayHubRootContent, PlayHubMoreMenu
- `PlayHubQueueCard.kt` — PlayHubQueueCard, PlayHubQueueProgressBar
- `PlayHubQueueScreen.kt` — PlayHubQueueScreen, PlayHubQueueRow
- `PlayHubPlaylistSummaryRow.kt` — moved in from PlaylistScreen
- `PlayHubPreview.kt` — PlayHubMediaPreview, PlayHubSectionTitleRow, PlayHubCompactEmptyRow
- `AboutDialog.kt` — NexPlayAboutDialog, AboutInfoRow, AboutDivider
- `PlayHubLabels.kt` — clampPlayHubPosition, playHubProgressRatio, playHubDisplayTitle, playHubArtistLabel, playHubAlbumOrSourceLabel, formatPlayHubDuration

### audioplayer/ + miniplayer/ (from AudioPlayerScreen.kt, 2,612 lines)
- `audioplayer/AudioPlayerScreen.kt` — AudioPlayerScreen
- `audioplayer/AudioPlayerHeader.kt` — AudioPlayerHeader, AudioPlayerIdentity
- `audioplayer/AudioArtwork.kt` — AudioArtworkFallback, NexPlayArtworkSignal
- `audioplayer/AudioProgressControls.kt` — AudioProgressControls
- `audioplayer/AudioTransportControls.kt` — AudioTransportControls, AudioDeckControlButton, AudioMainSideButton, AudioPrimaryTransportButton
- `audioplayer/AudioPlayerFooter.kt` — AudioPlayerFooter
- `audioplayer/AudioPlayerLabels.kt` — playerDisplayTitle, audioDisplayTitle, cleanOrNull, formatPlaybackTime
- `miniplayer/AudioMiniPlayer.kt` — AudioMiniPlayer, AudioMiniArtworkFallback

### shell/ (from NexPlayShell.kt, 1,124 lines)
- `NexPlayShell.kt` — NexPlayShell, NexPlayRootTab/NestedLayer/OverlayLayer/VerticalLayer, bottom-bar heights
- `ShellLayers.kt` — Root/FolderDetail/Playlist/Queue/Search/AudioPlayer/VideoPlayer layer composables, NexPlayLayerSurface
- `NexPlayBottomBar.kt` — NexPlayBottomBarLayer, NexPlayBottomBar, NexPlayBottomBarItem

### videoplayer/ (from VideoPlayerScreen.kt, 1,345 lines, only 4 declarations)
- Different in kind: one composable of roughly 1,150 lines. Splitting means dissecting a function body (surface, controls, orientation/system bars, lock interaction per docs/05 §5), not moving declarations. Highest regression risk; scheduled last among screens, with its own sub-map approved before execution.

### app/ (from NexPlayApp.kt, 932 lines, one function)
- Composition and repository ownership. docs/05 §4 marks moving media-repository ownership to application scope as PROPOSED, subject to lifecycle/caller inspection. That decision must be taken before this file is touched; the slice is blocked until then.

## Cross-cutting decisions (gates, not assumptions)

1. `format/`: four duration formatters exist (formatPlaybackTime, formatPlayHubDuration, formatMediaDuration, formatVideoPlayerTime) plus three display-title helpers. They may differ deliberately. No merge until their behavior is compared line by line and covered by a unit test; until then each stays with its feature.
2. `components/`: a component moves here only with proven use by two or more features in the current source, named in the slice report. No speculative shared components.
3. Visibility: `internal` stays `internal`; `private` declarations that must cross files become `internal`, never `public`, and each widening is listed in the slice report.
4. No new state owners, no behavior change, no dependency or Gradle-module change in any M03 slice (docs/05 §6).

## Slice order

1. playlist — fewest declarations per line, clean feature boundary, proves the pattern and the report format.
2. folders — same shape, slightly more declarations.
3. playhub — receives PlayHubPlaylistSummaryRow; queue UI separates from hub.
4. audioplayer + miniplayer — largest file, but declaration-rich, so mechanical once the pattern is proven.
5. shell — touches every feature's entry point; do it after the features have stable homes.
6. videoplayer — function-body dissection, own sub-map first.
7. app — blocked on the repository-ownership decision.

Each slice: one feature, behavior preserved, build + unit tests + lint green, `git diff --check` clean, USER validates, then the next slice starts. A slice is independently reviewable and independently revertible; no slice depends on a later slice to compile.

## Verification per slice (from GUIDE.md)

- `testDebugUnitTest`, `lintDebug`, `assembleDebug`, `assembleDebugAndroidTest`, `git diff --check`.
- On the Omarchy HOST, assemble goes through the NexDroid native mirror (`nexdroid build nexplay`); other wrapper tasks run in the synchronized mirror workspace, not against shared build intermediates. The executing agent must first inspect and report the exact mirror layout and commands it will use, because GUIDE.md still documents the Ubuntu wording.
- Report states distinctly: IMPLEMENTED / VERIFIED / RUNTIME_VALIDATED / CONCERN / BLOCKED. A green build is not USER acceptance.

## First work order (ready to hand to the coding agent, after blueprint approval)

```text
Task: NexPlay M03 slice 1 — playlist feature extraction. Behavior-preserving refactor only.

Read first: AGENTS.md, GUIDE.md, CURRENT_HANDOFF.md, docs/05_NEXPLAY_ARCHITECTURE.md,
and the approved M03 blueprint. Repository: /run/media/friz/LYANIST/_PROJECT/nexplay,
branch main. Confirm a clean working tree and record HEAD before changing anything;
stop and report if the tree is dirty.

Scope: create package ui/playlist/ and move, unchanged in body and behavior:
PlaylistDetailScreen, PlaylistMediaRow, AddToPlaylistSheet, PlaylistNameDialog
into files of the same names. Move PlayHubPlaylistSummaryRow to ui/playhub/
PlayHubPlaylistSummaryRow.kt (it belongs to PlayHub). Delete the emptied
PlaylistScreen.kt. Update imports and package declarations everywhere needed.
Widen private to internal only where a cross-file reference requires it, and
list every widening. No other file's logic may change. No new state owner,
no UI/UX change, no dependency change, no Gradle module change.

Before editing, inspect direct callers of each moved declaration and the
existing tests that touch playlist UI; report what you found in one short list.

Verify: git diff --check; unit tests; lint; assembleDebug via the NexDroid
mirror (nexdroid build nexplay); assembleDebugAndroidTest. Report the exact
commands and results. If a verification path is unclear on this host, inspect
and report instead of guessing.

Report back: files created/moved/deleted with line counts, visibility
widenings, caller/test findings, verification commands and outcomes, and
anything that did not fit the blueprint. Do not commit or push.
```
