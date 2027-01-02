# NexPlay — Technical Specification

## 1. Status and baseline

Candidate technical contract for 2.0. Existing implementation and released behavior remain protected. Version declarations below are source observations, not evidence of a fresh build. Do not change the stack solely to match another Nex project.

| ID | Item | Current configuration |
| --- | --- | --- |
| TS-PLAT-01 | Android identity | namespace/applicationId `com.nexplay.app`; minSdk 23, target/compile SDK 37 |
| TS-TOOL-01 | Build | Gradle 9.5.0, AGP 9.3.2, daemon toolchain 21, Java compatibility 11 |
| TS-TOOL-02 | Kotlin tooling | Kotlin Compose 2.2.10, KSP 2.3.11, Compose BOM 2026.02.01 |
| TS-PLAY-01 | Playback | Media3 1.11.0; one ExoPlayer and canonical queue |
| TS-DATA-01 | Playlist | Room 2.8.4, database `nexplay.db`, schema 1, exportSchema false |
| TS-DATA-02 | Preferences | DataStore 1.2.1; `nexplay_preferences`; legacy theme migration |
| TS-DATA-03 | Child Lock | SharedPreferences `nexplay_child_lock_preferences`; existing encoded pattern preserved |
| TS-REL-01 | Historical metadata | versionName 1.0.0, versionCode 1; future MAJOR.MINOR convention |

Version catalog `nexplay_kotlin/gradle/libs.versions.toml`, application Gradle file and wrapper remain source authority for effective declared versions. The shared NexDroid environment is accepted as the primary development target. The 2026-12-18 scoped toolchain alignment and debug builds passed on Windows and Ubuntu, with Ubuntu install/launch/persistence accepted. Full application and release compatibility still require separate verification.

## 2. Technical requirements and verification

| ID | Contract | Verification |
| --- | --- | --- |
| TS-ARCH-01 | Preserve single queue/playback runtime and explicit ownership. | Inspect construction and callers; queue/coordinator tests; device controls. |
| TS-ARCH-02 | Decompose cohesive responsibilities without changing unrelated behavior. | Review diff, imports, state ownership and affected tests. |
| TS-DATA-04 | Preserve playlists, preferences and Child Lock across supported updates. | Migration/upgrade fixture and device checks; no destructive fallback without approval. |
| TS-PERM-01 | Respect platform media permission and URI access contracts. | API-specific permission and Open With tests; partial access TBD. |
| TS-SVC-01 | Preserve background playback and system adapter behavior. | Device notification, lock screen and service lifecycle scenarios. |
| TS-PRIV-01 | Maintain truthful disclosure of data handling. | Inspect manifest, merged manifest when available and backup policy. |
| TS-VER-01 | Run proportionate automated and runtime checks; distinguish technical and USER acceptance. | Record exact revision, artifact, test results and devices. |
| TS-ENV-01 | Use canonical NexDroid for normal development and emulator-supported runtime verification. | Verify AVD identity, online transport, boot completion, image identity and ABI. |
| TS-ENV-02 | Preserve shared host configuration, installed applications and persistent guest data. | Target-specific deployment and persistence checks; no unauthorized host or guest changes. |
| TS-REL-02 | Preserve signing identity, increment versionCode and verify exact signed artifact. | Release gate below. |
| TS-REL-03 | Follow the Tools 5.1 Git workflow: `main` carries mandated development until the 2.0 release (first readiness), then is the accepted, releasable baseline receiving only PASS work; maintenance and experiments use short-lived branches; superseded shipped lines are preserved on `release/<version>` branches at verified release-tag commits. | Compare exact branch and peeled tag commit IDs; verify remote refs after authorized publication; verify merges carry explicit USER authority. |

## 3. Open technical decisions

- Backup: source manifest enables `allowBackup`; backup/data extraction XML contains no active exclusions. Actual Android backup behavior is not verified; disclosure and policy require review. Core playback remains local-first. Since 2026-12-27 the source manifest declares `INTERNET`, `REQUEST_INSTALL_PACKAGES`, and `UPDATE_PACKAGES_WITHOUT_USER_ACTION` for the GitHub Releases updater (USER-authorized; mandatory SHA-256 verification, kill switch, no automatic diagnostics); merged manifest and actual network behavior beyond the updater are not verified.
- Persistence: Room migration readiness and schema export, unified preference ownership and Child Lock migration are TBD. No data reset is authorized.
- Compatibility: API 23 physical-device behavior, partial video access, Open With and service lifecycle remain unresolved.
- Signing: release configuration is conditional on four environment variables; absence does not explicitly fail the build. Fail-closed policy is a candidate correction, not implemented.
- Release: historical 1.0.0 metadata remains unchanged until the authorized 2.0 release work. Exact new code is assigned after checking release history.

## 4. Existing verification and distribution contracts

The following sections carry forward the previous building, privacy and release contracts. The original snapshots remain in [history](history/README.md). Apply Tools command preflight and explicit native exit-code checks for operational execution; command examples are references, not authorization.

## Build and device contract

### Requirements

You need:

- a supported JDK;
- Android SDK;
- Android build tools required by the project;
- Git;
- ADB for explicitly targeted NexDroid deployment, runtime testing and applicable physical-device verification.

Android Studio is recommended but not required for command-line builds.

### Development Environment

The accepted development environment is the shared [NexDroid](https://github.com/fahmirizrev/NexDroid) Google Play guest. This replaces the previous physical-device-first development workflow. NexDroid owns environment configuration and startup policy; NexPlay owns its application source, build artifacts, deployment and verification.

| Parameter | Accepted environment |
| --- | --- |
| Canonical AVD | `NexDroid` |
| Android | Android 16 / API 36 |
| System image | Official Google Play x86_64 |
| ABI | x86_64 |
| Display | 640 x 1387 at 261 dpi |
| Configured RAM | 2048 MB |
| Historically observed effective RAM | 2560 MB |
| Virtual CPU | 4 cores |
| Configured data partition | 6 GiB |
| Hardware acceleration | WHPX (Windows), KVM (Ubuntu) |
| Graphics | Host GPU |
| Global launcher | `nexdroid` |
| Startup policy | Cold Boot |
| Persistent userdata | Preserved |
| Historical AOSP guest | Excluded from reconstruction and normal NexPlay targeting |

Configuration values describe the accepted NexDroid reference, not a fresh host inspection. Follow the canonical NexDroid documentation for environment operations and verify effective values when relevant. Use the canonical OS-local guest; concurrent operation is not validated. Do not restore Quick Boot, remove residual snapshots, wipe guest data or modify shared environment settings without separate authorization.

Reuse the native Windows or Ubuntu SDK and tooling, with shared platforms, Play image and Gradle distribution archive. On Ubuntu use the native build workspace through `nexdroid build nexplay` and the resulting APK with `nexdroid install`; do not build into Windows generated directories on shared storage. Verify the actual JDK, Gradle wrapper, Android SDK, build tools, emulator and ADB before dependent operations. Preserve NexPlay's declared minimum, target and compile SDK configuration unless a separately accepted compatibility investigation justifies a change. The API 36 development guest does not establish API 23 or API 37 runtime compatibility.

### Verification Targets

| Verification | Target |
| --- | --- |
| Build, unit tests and Android lint | Native Windows or Ubuntu workspace |
| Interactive development and UI/UX | NexDroid |
| Instrumentation and supported regression scenarios | NexDroid |
| Media playback and MediaSession | NexDroid where supported; physical device for hardware-specific behavior |
| Older Android compatibility | Appropriate supported Android devices |
| Signed release verification | Representative physical devices under the release contract |

Use controlled local audio and video fixtures for media-library, queue, playlist and playback verification. Preserve existing user media, unrelated application data and Android settings. Emulator verification does not substitute for untested physical-device behavior, hardware codecs, audio routing, Bluetooth, headset controls or supported-version compatibility.

### Repository Root

Run project commands from the root of your NexPlay checkout, the directory containing `README.md` and `nexplay_kotlin/`. In PowerShell, use `git rev-parse --show-toplevel` to identify the root of your current Git checkout.

### Standard Verification

#### Unit Tests

```powershell
.\nexplay_kotlin\gradlew.bat -p nexplay_kotlin testDebugUnitTest
```

#### Android Lint

```powershell
.\nexplay_kotlin\gradlew.bat -p nexplay_kotlin lintDebug
```

#### Debug APK

```powershell
.\nexplay_kotlin\gradlew.bat -p nexplay_kotlin assembleDebug
```

#### Android Test APK

```powershell
.\nexplay_kotlin\gradlew.bat -p nexplay_kotlin assembleDebugAndroidTest
```

#### Git Diff Validation

```powershell
git diff --check
```

### Debug APK Location

```text
nexplay_kotlin/app/build/outputs/apk/debug/app-debug.apk
```

### Connected Device

Start or reuse canonical NexDroid using the existing `nexdroid` launcher. Close the emulator normally when finished. Do not create a project-specific AVD.

Resolve the exact current online ADB transport using `adb devices -l` and verify the AVD identity with `adb -t <transport-id> emu avd name`. Require one unique online canonical NexDroid target, boot completion, API 36, x86_64 support and the Google Play Store system package. Reject missing, offline, ambiguous or mismatched targets.

Use the explicitly verified transport for every installation, launch, instrumentation run, log query and device-specific operation. Recheck identity before consequential actions. Never assume a fixed emulator serial or use unqualified ADB deployment commands.

Before installing an authorized APK, inspect its application identity, version metadata, ABI compatibility and signing compatibility with any installed NexPlay instance. Use a data-preserving update where compatible. Do not automatically uninstall, clear data, override version downgrades or replace a differently signed installation.

Launch `com.nexplay.app` on the verified target. Record the exact artifact SHA-256, target identity and observed result. Use Tools-compliant self-contained operational commands with explicit native exit-code handling.

The NexDroid Windows APK Installer may be used for authorized standalone APK deployment under its documented contract. NexPlay-specific debug deployment and instrumentation procedures remain subject to current source and runtime inspection.

### Release Builds

Production release signing is configured through environment variables.

The application expects all four variables below before a signed release is built:

```text
NEXPLAY_RELEASE_STORE_FILE
NEXPLAY_RELEASE_STORE_PASSWORD
NEXPLAY_RELEASE_KEY_ALIAS
NEXPLAY_RELEASE_KEY_PASSWORD
```

`NEXPLAY_RELEASE_STORE_FILE` points to the production keystore stored outside the tracked repository.

Signing passwords and private signing material must never be committed to Git, written into public documentation, or stored in tracked configuration files.

After the signing environment is configured, verify the signing configuration:

```powershell
.\nexplay_kotlin\gradlew.bat -p nexplay_kotlin signingReport --no-configuration-cache
```

Build the signed release APK:

```powershell
.\nexplay_kotlin\gradlew.bat -p nexplay_kotlin assembleRelease --no-configuration-cache
```

Signed release APK:

```text
nexplay_kotlin/app/build/outputs/apk/release/app-release.apk
```

Use `--no-configuration-cache` for production signing tasks so release credentials are not persisted through the Gradle configuration cache.

After the release build completes, clear signing-password environment variables from the active shell.

The following classes of files remain intentionally excluded from Git:

- keystores;
- local signing properties;
- local Android SDK configuration;
- generated build output.
### Release Verification

A public release must be verified from the actual signed release artifact rather than inferred from a debug build.

Release verification includes:

- package identity;
- version metadata;
- signature;
- installation;
- persistence;
- playback;
- MediaSession behavior;
- supported-device runtime smoke tests.

## Privacy contract

### Local-First Design

NexPlay is designed primarily for media stored on or exposed to the Android device.

Core playback does not require a NexPlay account or a cloud media library.

### Media Access

NexPlay requests Android permissions required to discover and play supported local audio and video.

Media access remains subject to Android platform permission rules.

### Local Persistence

NexPlay may store application state locally, including:

- playlists;
- application preferences;
- media sorting preferences;
- theme selection;
- Child Lock configuration.

### Playback State

Runtime playback and queue state are not automatically equivalent to persistent history.

Only explicitly implemented persistent features should be treated as durable application data.

### Networking

Core local media discovery and playback do not require network access.

Any future network-connected feature must document its data handling before release.

### User Control

Users can remove NexPlay application data using normal Android application-management controls.

Uninstalling the application removes application-private local data according to Android platform behavior. Android-managed backup or restore may retain or restore eligible data independently; actual behavior is unverified and the policy remains under review.

### Documentation Policy

This document describes current NexPlay behavior.

It must be updated whenever application data handling or network behavior changes.

## Release contract

### Purpose

This document defines the ongoing release process for NexPlay.

Release work must remain conservative, evidence-driven, and limited to the
accepted candidate. Do not mix unrelated features or speculative refactors into
release cutover or stabilization.

### 1. Freeze the Release Candidate

Before release work begins:

- freeze the approved source candidate;
- stop unrelated feature work;
- confirm the working tree is clean;
- confirm the target version and release scope;
- review known limitations and release blockers;
- confirm the application identity remains `com.nexplay.app`.

Any source change after the freeze invalidates affected verification and must be
reviewed before the candidate proceeds.

### 2. Verify Versioning

Confirm the release candidate uses the intended:

- application ID;
- version code;
- version name;
- minimum, target, and compile SDK configuration;
- release notes and changelog entry.

NexPlay uses MAJOR.MINOR versioning for future public releases.

- MAJOR increments for a significant product or architectural generation and resets MINOR to zero.
- MINOR increments for subsequent feature releases, bug fixes, improvements, optimizations, and maintenance within the same generation.
- Android versionName follows the public MAJOR.MINOR version.
- Android versionCode is an independent integer that must increase with every subsequent public release.
- Git release tags use the vMAJOR.MINOR format.

The original product generation is referred to as NexPlay 1.0. Its historical published version 1.0.0, versionCode 1, Git tag v1.0.0, release artifacts, and changelog entry remain unchanged.

NexPlay 2.0 is the next planned public release. Its final release metadata must be assigned and verified during the authorized release milestone.

The version in the built artifact, Git tag, changelog, and GitHub Release must agree.

#### Git workflow (Tools 5.1)

- Until the 2.0 release (first readiness), mandated development may proceed directly on `main`, which currently carries `2.0-dev`; unaccepted work stays local there. After the accepted `v2.0` tag, `main` is the accepted, releasable baseline and receives only work the USER has validated PASS.
- Maintenance and experiments after first readiness run on short-lived branches (`feat/`, `fix/`, `refactor/`, `docs/`, `chore/`, `exp/`), one active writer per branch, no permanent develop branch. PATCH covers needed local branch creation and switching; scoped checkpoint commits and pushes on a development branch are permitted before PASS under an active implementation mandate, while READ never commits or pushes.
- Commits and pushes to `main` require PASS plus USER authority. Every merge requires explicit USER authority (squash by default, merge commit only by USER decision). Explicit CLOSEOUT finalizes and publishes on the working branch only, with no implied merge, release, implementation, or acceptance. Releases are authorized tags on verified accepted commits.
- Superseded shipped lines are preserved on `release/<version>` branches created from the exact commit resolved by the existing public release tag, never from a later `main` HEAD. Release tags keep the `v` prefix. The 1.0.0 line sits on `release/1.0.0` at the `v1.0.0` commit `dd85d0c7cf21a555d7820e5fe35f368b60932d60` (renamed from `1.0.0` on 2027-01-02); tag, release, and artifacts are unchanged.
- `release/*` branches are archival references. Do not routinely commit to, merge into, move, delete, or repurpose them; any exceptional change requires explicit USER authorization. The policy is a governance convention, not a claim of configured GitHub branch protection.
- Branch creation does not replace tags, GitHub Releases, or signed artifacts. Verify exact ref identity before local branch creation and independently after authorized remote publication. Never overwrite an existing mismatched ref.

| Version transition | Release branch | Existing release tag | Baseline branch |
| --- | --- | --- | --- |
| 1.0.0 to 2.0 | `release/1.0.0` | `v1.0.0` | `main` (development until `v2.0`) |
| 2.0 to a later release | `release/2.0` if the line must be kept | `v2.0` | `main` (accepted baseline) |

The first row is the current transition; the second is illustrative, not an existing ref.

### 3. Configure Signing Safely

Production releases must use the stable NexPlay production signing identity.
Private signing material must never be committed to Git.

The release build reads its signing configuration from:

```text
NEXPLAY_RELEASE_STORE_FILE
NEXPLAY_RELEASE_STORE_PASSWORD
NEXPLAY_RELEASE_KEY_ALIAS
NEXPLAY_RELEASE_KEY_PASSWORD
```

`NEXPLAY_RELEASE_STORE_FILE` must point to the production keystore outside the
tracked repository. Passwords must exist only in an approved local or CI secret
environment and must never be written to tracked files, shell history, build
logs, or public documentation.

Run production signing tasks with Gradle configuration cache disabled. Clear
signing-password environment variables from the active shell after the signed
build is complete.

### 4. Run the Build Gate

Run commands from the repository root.

```powershell
.\nexplay_kotlin\gradlew.bat -p nexplay_kotlin testDebugUnitTest
.\nexplay_kotlin\gradlew.bat -p nexplay_kotlin lintDebug
.\nexplay_kotlin\gradlew.bat -p nexplay_kotlin assembleDebug
.\nexplay_kotlin\gradlew.bat -p nexplay_kotlin assembleDebugAndroidTest
git diff --check
```

Verify the production signing configuration and build the signed release APK:

```powershell
.\nexplay_kotlin\gradlew.bat -p nexplay_kotlin signingReport --no-configuration-cache
.\nexplay_kotlin\gradlew.bat -p nexplay_kotlin assembleRelease --no-configuration-cache
```

The expected signed APK path is:

```text
nexplay_kotlin/app/build/outputs/apk/release/app-release.apk
```

A failed check blocks publication until the failure is understood and the
candidate is verified again.

### 5. Verify the Signed Artifact

Inspect the actual release APK rather than inferring release properties from a
debug build or source configuration.

Verify:

- package identity;
- version code and version name;
- production signature and certificate identity;
- installability on supported Android versions;
- upgrade behavior from the previous public release when applicable;
- persistence of playlists and application preferences across the upgrade;
- artifact file size and SHA-256 checksum.

Record the exact artifact and checksum selected for publication. Do not publish
an unverified rebuild under the same release evidence.

### 6. Run Physical-Device Verification

Install the signed release artifact on representative physical devices. Verify
the flows affected by the release and, for a full release gate, cover:

- application startup;
- media permission flow;
- Folders and Folder Detail;
- Search;
- PlayHub and Queue;
- playlists;
- Audio Player and Audio Mini Player;
- Video Player and fullscreen video;
- Child Lock;
- background playback;
- notification and lock-screen controls;
- headset or Bluetooth transport where available;
- Android Open With;
- theme persistence;
- playlist persistence;
- relevant preference persistence.

Document devices, Android versions, artifact identity, observations, and any
known limitation. Automated verification does not replace physical-device
runtime evidence.

### 7. Prepare Public Documentation

Before publication:

- add a factual entry to `docs/history/CHANGELOG.md`;
- verify `README.md` requirements and download links;
- update affected active documents under `docs/`;
- prepare GitHub Release notes that match the accepted scope;
- confirm the version, tag, and artifact names are consistent;
- ensure the release notes do not claim unverified behavior.

`docs/history/CHANGELOG.md` is cumulative release history. Update it for every public release;
do not recreate or replace earlier factual entries.

### 8. Audit Repository Hygiene

Audit the current tracked tree and relevant Git history for:

- API keys, passwords, and tokens;
- keystores and signing configuration;
- private personal information;
- local development context or generated output;
- licensing and attribution issues;
- unexpected or unrelated files in the release commit.

Confirm `notes/` (including `notes/USERNOTES.txt` and `notes/history/`) and `temp/` remain local-only and untracked. A security or privacy concern blocks publication until resolved.

### 9. Commit, Tag, and Publish

Only after release acceptance:

1. verify the final working tree and staged file list;
2. create the approved release commit;
3. verify the release commit in a clean checkout when practical;
4. create the version tag from the accepted release commit;
5. push the release commit and tag;
6. publish the GitHub Release for that tag;
7. attach the exact approved signed APK;
8. publish its SHA-256 checksum;
9. verify the public tag, source archive, release notes, APK, and checksum;
10. download the published APK and confirm it matches the approved artifact.

Do not move or recreate an accepted public tag silently. If publication evidence
is wrong, stop and correct it transparently.

### 10. Post-Release Verification

After publication:

- test the public download path;
- verify the published checksum;
- verify installation of the downloaded artifact;
- confirm the GitHub latest-release destination resolves to the new release;
- verify README and changelog links;
- record any confirmed release issue for stabilization.

### Stabilization

Stabilization changes must address reproducible regressions, security/privacy
issues, compatibility failures, or a broken release promise.

Do not use stabilization as an excuse for speculative refactoring or feature
expansion. Each fix must pass proportionate automated, signed-artifact, and
physical-device verification before a maintenance release is published.
