# NexPlay engineering guide

## Identity and workflow

Tools 5.1 governs at its actual verified main revision: its `AGENTS.md` is the work contract and its ten `skills/*/SKILL.md` procedures load on demand. The USER chooses the work mode per task: manual workflow by command (`.inspect`/`.patch` transport for extensive or complex work, with one private `.inspect` report per atomic COMMAND patch execution, on success and failure), or direct HOST work by a remote host agent under an explicit mandate. This document adds project contracts only; it does not copy or override Tools.

NexPlay is a released native Android, local-first player for music and video. The active application is `nexplay_kotlin/`, implemented in Kotlin with Jetpack Compose and Android Media3. Resolve and verify the active Git checkout before working. Run project commands from that repository root.

Follow [Tools](https://github.com/fahmirizrev/Tools) for the universal workflow and authorization boundaries.

```text
DISCUSS ↔ INSPECT → PATCH → VALIDATION → CLOSEOUT
```

Use the required reading and reanchor rules in [AGENTS.md](AGENTS.md). The USER controls scope, change authorization, acceptance, and publication. Technical verification and USER acceptance are separate decisions. If an authority is unavailable, report the missing evidence and block only the actions that depend on it.

## Modernization direction

NexPlay follows the architectural modernization scope in [document 02](docs/02_NEXPLAY_PRODUCT_SCOPE.md) and the current milestone sequence in [CURRENT_HANDOFF.md](CURRENT_HANDOFF.md).

Development is documentation-first and specification-driven. Establish accepted product requirements, architecture boundaries, technical contracts, and verification criteria before dependent implementation.

Use responsibility-based modular architecture. Prefer cohesive components, explicit ownership, low coupling, and minimal necessary abstraction. Do not introduce additional modules, services, runtimes, dependencies, or technology stacks without a demonstrated engineering need and applicable USER authorization.

Preserve accepted product behavior throughout incremental modernization. File decomposition must follow meaningful responsibility boundaries rather than arbitrary file-size or line-count targets.

Existing architecture and technical contracts remain authoritative until their replacements are explicitly accepted. The current handoff records continuation; it does not replace specifications or authorize implementation.

## Sources of truth

Resolve NexPlay product intent and USER authorization according to the Tools 5.1 `AGENTS.md` work contract at its actual verified main revision. Preserve accepted project decisions outside the changed scope; active project documentation defines its owned product contracts.

For implementation facts, use the current repository and source, current terminal/build/test evidence, current runtime evidence, current screenshots and reports, active documentation assumptions, and historical development material, in that order. Match the evidence to the claim. Effective build and runtime behavior require direct evidence for the specific configuration or scenario. `CURRENT_HANDOFF.md` records publication-safe current continuation. Local notes never override repository or source evidence.

## Architecture and ownership

Preserve the single queue, playback and ExoPlayer ownership contract. The numbered [architecture specification](docs/05_NEXPLAY_ARCHITECTURE.md) owns component responsibilities and target boundaries; the previous [architecture contract](docs/history/ARCHITECTURE.md) remains the protected comparison baseline until replacement acceptance. Do not create hidden state owners.

## Engineering and evidence

- Inspect current repository evidence before changing source. Preserve unrelated user changes and prefer the smallest change that correctly solves the task.
- Obtain approval before adding dependencies or replacing architecture or state management. Perform large refactors only when explicitly requested.
- Keep media, queue, playback, persistence, and UI ownership explicit. Do not silently change unrelated UI, UX, routing, persistence, or behavior. Record unrelated findings as concerns for separate decisions.
- If implementation evidence is insufficient, perform one scoped discovery from the relevant entry point through direct callers, consumers, boundaries, tests, and configuration. Use Tools for evidence transport; keep project-local temporary evidence under `temp/`. Keep temporary findings out of permanent project rules.

### Manual patches

Use Tools' manual FIND/REPLACE format when a manual source patch is requested. Each independent patch uses `FILE`, `SECTION`, `FIND`, `REPLACE`, and `EFEK`, in order. Put FIND and REPLACE in separate plaintext fenced code blocks. FIND must match the exact current source at one sufficiently anchored location. Preserve indentation, whitespace, and literal source. Provide the complete replacement block and keep ellipses, illustrative placeholders, and directions out of both exact blocks. Put the intended effect and relevant regression risk under EFEK, outside the code fences.

## Verification

Select checks proportionate to the change and add release-specific checks when release configuration or artifacts are involved. These are the standard NexPlay commands from the verified repository root. See the [technical specification](docs/06_NEXPLAY_TECHNICAL_SPECIFICATION.md) for the corresponding gates.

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

The PowerShell examples above refer to Windows. On Ubuntu use the native NexDroid build mirror via `nexdroid build nexplay`; execute other authorized wrapper tasks in the synchronized native workspace using Bash, with native SDK configuration. Do not share build intermediates between OSes.

Use the shared [NexDroid](https://github.com/fahmirizrev/NexDroid) environment as the primary development and interactive verification target. NexDroid owns host infrastructure, AVD configuration and startup policy; NexPlay owns application source, builds, deployment and verification. Follow the [development environment contract](docs/06_NEXPLAY_TECHNICAL_SPECIFICATION.md#development-environment) and resolve the exact online ADB transport before every device-specific operation.

Validate changes affecting runtime behavior on NexDroid when the scenario is supported by the emulator. Retain representative physical-device verification for release acceptance, hardware-specific behavior and Android versions not covered by NexDroid. Report `IMPLEMENTED`, `VERIFIED`, `RUNTIME_VALIDATED`, `CONCERN`, `KNOWN_LIMITATION`, `OUT_OF_SCOPE`, and `BLOCKED` distinctly, as applicable. A fix, full verification, production readiness, and absence of regression each require supporting evidence.

## Documentation and repository policy

- Write active and public documentation in English. Public product docs describe the current native Android app. Mark proposed behavior and unresolved decisions explicitly. Preserve public historical records under `docs/history/`; keep private evidence local.
- Use this one NexPlay repository for active source, public documentation, and public releases. The public file scope includes `nexplay_kotlin/`, `AGENTS.md`, `GUIDE.md`, `README.md`, `CURRENT_HANDOFF.md`, `LICENSE`, and `docs/`.
- Keep `notes/` and `temp/` ignored and local-only. `notes/USERNOTES.txt` is the USER-owned active development notebook; preserve its contents unless the USER authorizes changes. Keep historical private notes, ChatGPT snapshots and prior local handoffs under `notes/history/`. Use `temp/` for temporary project-local evidence and implementation artifacts. Do not recreate the retired `patches/` and `prompt/` workspaces. Local development context may use Indonesian. Never commit local-only evidence, secrets, or signing material.
- Before an authorized commit, verify the relevant change, run `git diff --check`, inspect `git status`, stage only relevant files, confirm local-only evidence is excluded, and inspect the staged file list. Do not use `git add .` for controlled NexPlay closeout.

## Branching policy

Git workflow follows Tools 5.1. Until the 2.0 release (first readiness), mandated development may proceed directly on `main`, which currently carries `2.0-dev`. After the accepted `v2.0` tag, `main` is the accepted, releasable baseline: it receives only work the USER has validated PASS, and maintenance or experiments run on short-lived branches (`feat/`, `fix/`, `refactor/`, `docs/`, `chore/`, `exp/`), one active writer per branch, no permanent develop branch. Scoped checkpoint commits and pushes on a development branch are permitted before PASS under an active implementation mandate; commits and pushes to `main` require PASS plus USER authority, and every merge requires explicit USER authority (squash by default, merge commit only by USER decision). Explicit CLOSEOUT finalizes and publishes on the working branch only, with no implied merge or release. Releases are authorized tags on verified accepted commits. The superseded 1.0.0 line is preserved on `release/1.0.0` as an archival reference, not a parallel development branch; tag `v1.0.0` is unchanged. Follow the [branching and versioning contract](docs/06_NEXPLAY_TECHNICAL_SPECIFICATION.md#2-verify-versioning) for technical rules and verification.

## Release and maintenance

Follow the [release contract](docs/06_NEXPLAY_TECHNICAL_SPECIFICATION.md#release-contract). Freeze the accepted candidate before release work. Verify identity, versioning, stable production signing, the actual signed artifact, installation, persistence, supported-device runtime behavior, documentation, and repository hygiene. Update [release history](docs/history/CHANGELOG.md) with factual release history. Tag only after release acceptance and with publication authorization. Keep unrelated features out of release cutover and stabilization.

Use GitHub Issues, changelog entries, release notes, and the root current handoff for normal maintenance. Keep the milestone sequence in the root handoff; preserve the original roadmap in historical records. Keep temporary task progress out of this guide and the agent entry point.
