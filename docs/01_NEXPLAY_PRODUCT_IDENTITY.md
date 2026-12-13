# NexPlay — Product Identity

## 1. Product

NexPlay — Play Everything. A focused native Android player for music and videos already on the device. It is local-first, folder-oriented, and combines audio and video in one playback runtime. Core playback requires neither a NexPlay account nor a cloud media library.

## 2. Identity and continuity

| Item | Baseline |
| --- | --- |
| Application ID | `com.nexplay.app` |
| Original product generation | 1.0 |
| Historical public release | 1.0.0 / v1.0.0 / versionCode 1 |
| Planned generation | 2.0 |
| License | GPL-3.0-only |
| Active application | `nexplay_kotlin/` |
| Platform | Android, documented minimum API 23 |

Preserve app identity, signing continuity, existing data, product capabilities and accepted user experience. API 23 compatibility is a protected requirement, not newly verified runtime evidence.

## 3. Modernization objective

2.0 is architectural modernization rather than a feature expansion. Improve maintainability, responsibility boundaries, reliability, lifecycle, persistence ownership and regression prevention. Use documentation-first, incremental, evidence-based engineering.

## 4. Technology direction

Baseline: Kotlin, Jetpack Compose, Material 3, Media3/ExoPlayer, Coroutines, StateFlow, Room, DataStore, MediaStore and MediaSession. Retain the native stack unless a separately accepted requirement and evidence justify change. No mandatory Rust migration, distributed services or additional runtime is implied. Document 06 owns actual version and platform contracts.
