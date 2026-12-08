# NexPlay engineering guide

## Identity and workflow

NexPlay is a released native Android, local-first player for music and video. The active application is `nexplay_kotlin/`, implemented in Kotlin with Jetpack Compose and Android Media3. Resolve and verify the active Git checkout before working. Run project commands from that repository root.

Follow [Tools](https://github.com/fahmirizrev/Tools) for the universal workflow and authorization boundaries.

```text
DISCUSS → INSPECT → PATCH → USER VALIDATE → CLOSEOUT
```

Use the required reading and reanchor rules in [AGENTS.md](AGENTS.md). The USER controls scope, change authorization, acceptance, and publication. Technical verification and USER acceptance are separate decisions. If an authority is unavailable, report the missing evidence and block only the actions that depend on it.

## Sources of truth

For NexPlay product intent, use the latest explicit USER instruction within scope, confirmed project decisions, active project documentation, current conversation context, and historical development material, in that order. Apply Tools for interpreting USER instructions and authorizations.

For implementation facts, use the current repository and source, current terminal/build/test evidence, current runtime evidence, current screenshots and reports, active documentation assumptions, and historical development material, in that order. Match the evidence to the claim. Effective build and runtime behavior require direct evidence for the specific configuration or scenario. `notes/CURRENT_HANDOFF.md` records local continuation when present. Local notes never override repository or source evidence.

## Architecture and ownership

Preserve the [architecture contract](docs/ARCHITECTURE.md).

```text
Android MediaStore
    → MediaScanner
    → MediaLibraryRepository
    → Folders / Search / PlayHub / Playlist
    → QueueEngine
    → QueuePlaybackCoordinator
    → PlaybackEngine
    → Single Media3 ExoPlayer
    → Audio Player / Video Player / MediaSession
```

- `MediaLibraryRepository` owns canonical media-library access. Media scanners query and map MediaStore data.
- `QueueEngine` owns authoritative queue state and policy, including mutation, current index, playback context, shuffle, and repeat.
- `QueuePlaybackCoordinator` owns the queue/playback integration boundary.
- `PlaybackEngine` owns the single ExoPlayer runtime and transport. MediaSession adapts the same runtime for system controls.
- `PlaylistRepository` owns playlist persistence. Preferences/DataStore owns application preferences.
- Jetpack Compose owns presentation and user interaction.

Keep one production `QueueEngine`, one `PlaybackEngine`, and one ExoPlayer. Do not introduce hidden playback state or duplicate persistence ownership.

## Engineering and evidence

- Inspect current repository evidence before changing source. Preserve unrelated user changes and prefer the smallest change that correctly solves the task.
- Obtain approval before adding dependencies or replacing architecture or state management. Perform large refactors only when explicitly requested.
- Keep media, queue, playback, persistence, and UI ownership explicit. Do not silently change unrelated UI, UX, routing, persistence, or behavior. Record unrelated findings as concerns for separate decisions.
- If implementation evidence is insufficient, perform one scoped discovery from the relevant entry point through direct callers, consumers, boundaries, tests, and configuration. Store local discovery evidence under `patches/output/`. Keep temporary findings out of permanent project rules.

### Manual patches

Use Tools' manual FIND/REPLACE format when a manual source patch is requested. Each independent patch uses `FILE`, `SECTION`, `FIND`, `REPLACE`, and `EFEK`, in order. Put FIND and REPLACE in separate plaintext fenced code blocks. FIND must match the exact current source at one sufficiently anchored location. Preserve indentation, whitespace, and literal source. Provide the complete replacement block and keep ellipses, illustrative placeholders, and directions out of both exact blocks. Put the intended effect and relevant regression risk under EFEK, outside the code fences.

## Verification

Select checks proportionate to the change and add release-specific checks when release configuration or artifacts are involved. These are the standard NexPlay commands from the verified repository root. See the [build contract](docs/BUILDING.md) and [release contract](docs/RELEASE.md) for the corresponding gates.

```powershell
& {
    .\nexplay_kotlin\gradlew.bat -p nexplay_kotlin testDebugUnitTest
    if ($LASTEXITCODE -ne 0) { throw "testDebugUnitTest failed with exit code $LASTEXITCODE" }
    .\nexplay_kotlin\gradlew.bat -p nexplay_kotlin lintDebug
    if ($LASTEXITCODE -ne 0) { throw "lintDebug failed with exit code $LASTEXITCODE" }
    .\nexplay_kotlin\gradlew.bat -p nexplay_kotlin assembleDebug
    if ($LASTEXITCODE -ne 0) { throw "assembleDebug failed with exit code $LASTEXITCODE" }
    .\nexplay_kotlin\gradlew.bat -p nexplay_kotlin assembleDebugAndroidTest
    if ($LASTEXITCODE -ne 0) { throw "assembleDebugAndroidTest failed with exit code $LASTEXITCODE" }
    git diff --check
    if ($LASTEXITCODE -ne 0) { throw "git diff --check failed with exit code $LASTEXITCODE" }
}
```

Changes affecting runtime behavior require validation on an appropriate physical Android device. Report `IMPLEMENTED`, `VERIFIED`, `RUNTIME_VALIDATED`, `CONCERN`, `KNOWN_LIMITATION`, `OUT_OF_SCOPE`, and `BLOCKED` distinctly, as applicable. A fix, full verification, production readiness, and absence of regression each require supporting evidence.

## Documentation and repository policy

- Write active and public documentation in English. Public product docs describe the current native Android app. Reserve planned behavior and historical development context for their appropriate local records.
- Use this one NexPlay repository for active source, public documentation, and public releases. The public file scope includes `nexplay_kotlin/`, `AGENTS.md`, `GUIDE.md`, `README.md`, `CHANGELOG.md`, `LICENSE`, and `docs/`.
- Keep `notes/`, `patches/`, `patches/output/`, and `prompt/` ignored and local-only. Local development context may use Indonesian. Keep historical notes, ChatGPT snapshots, handoffs, and temporary implementation context under `notes/`. Never commit local-only evidence, secrets, or signing material.
- Before an authorized commit, verify the relevant change, run `git diff --check`, inspect `git status`, stage only relevant files, confirm local-only evidence is excluded, and inspect the staged file list. Do not use `git add .` for controlled NexPlay closeout.

## Release and maintenance

Follow the [release contract](docs/RELEASE.md). Freeze the accepted candidate before release work. Verify identity, versioning, stable production signing, the actual signed artifact, installation, persistence, supported-device runtime behavior, documentation, and repository hygiene. Update [CHANGELOG.md](CHANGELOG.md) with factual release history. Tag only after release acceptance and with publication authorization. Keep unrelated features out of release cutover and stabilization.

Use GitHub Issues, changelog entries, release notes, and the current local handoff for normal maintenance. Create a root roadmap only for a real multi-step product cycle. Keep temporary task progress out of this guide and the agent entry point.
