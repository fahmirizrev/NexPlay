# AGENTS — NexPlay

[Tools](https://github.com/fahmirizrev/Tools) is the universal USER–AI workflow authority. [GUIDE.md](GUIDE.md) governs NexPlay execution. The USER controls scope, acceptance and publication.

Tools 5.1 governs at its actual verified main revision: its `AGENTS.md` is the work contract and its ten `skills/*/SKILL.md` procedures load on demand. The USER chooses the work mode per task: manual workflow by command (`.inspect`/`.patch` transport for extensive or complex work, with one private `.inspect` report per atomic COMMAND patch execution, on success and failure), or direct HOST work by a remote host agent under an explicit mandate. This document adds project contracts only; it does not copy or override Tools.

## Required reading

- Follow the canonical reanchor and context-loading contract in [Tools AGENTS.md](https://github.com/fahmirizrev/Tools/blob/main/AGENTS.md).
- Read [README.md](README.md), [GUIDE.md](GUIDE.md) and [CURRENT_HANDOFF.md](CURRENT_HANDOFF.md).
- Read [document 00](docs/00_NEXPLAY_DOCUMENTATION_GUIDE.md) and numbered documents 01–06 in full before dependent work.
- Read [historical contracts](docs/history/README.md) when required for baseline comparison or while replacement acceptance is pending.

`Baca Tools` refers to the canonical Tools repository; `Baca Guide` refers to the active NexPlay checkout. Use verifiable access and record revision or working-tree state. Use the connector if explicitly requested. Report missing sources and block dependent actions rather than assuming facts.

## Execution contract

Follow DISCUSS ↔ INSPECT → PATCH → VALIDATION → CLOSEOUT. Preparation, application, acceptance, and publication are distinct; only the USER starts PATCH and decides direction, territory, mode, validation, versioning, and publication. Resolve actual source, accepted requirements, protected baseline and verification criteria before changes. Proposed or TBD contracts do not authorize implementation. Commands run from the repository root; application code remains under `nexplay_kotlin/`. Preserve single playback ownership and existing product behavior. Keep private local evidence under ignored directories. Git workflow follows Tools 5.1: until the 2.0 release (first readiness) mandated development may proceed directly on `main`; after the accepted `v2.0` tag, `main` is the accepted, releasable baseline and maintenance or experiments use short-lived `feat/`, `fix/`, `refactor/`, `docs/`, `chore/`, or `exp/` branches, with checkpoint commits and pushes allowed on the development branch before PASS under an active mandate. Commits and pushes to `main` require PASS plus USER authority; every merge requires explicit USER authority (squash by default). Explicit CLOSEOUT finalizes and publishes on the working branch only. The superseded 1.0.0 line is preserved on `release/1.0.0`; tag `v1.0.0` is unchanged. No permanent develop branch.
