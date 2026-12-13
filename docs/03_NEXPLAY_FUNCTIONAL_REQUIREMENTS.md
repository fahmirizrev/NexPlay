# NexPlay — Functional Requirements

## 1. Baseline and acceptance

The following requirements consolidate the documented released product and static source at M00. They are candidate regression contracts, not claims of current runtime verification. Detailed edge cases not established by evidence remain TBD and must be inspected before changing the corresponding behavior.

| ID | Requirement | Verification scenario |
| --- | --- | --- |
| FR-LIB-01 | Discover device audio and video through the canonical media library subject to Android permissions. | Grant/deny permissions; compare visible media and failure state. |
| FR-LIB-02 | Group media into folders and browse folder detail. | Open populated and empty folders; navigate back. |
| FR-LIB-03 | Refresh library after relevant lifecycle return without independent feature-owned libraries. | Add/remove media outside app; return and inspect library. |
| FR-LIB-04 | Search media using existing search semantics. | Compare search results with baseline fixture; clear query. |
| FR-LIB-05 | Sort folders by name, media count or modified date; sort media by title, album, track, duration or modified date, with direction. | Exercise each sort and reopen persisted choice. |
| FR-LIB-06 | Expose media sharing and media details using existing platform integration. | Share and inspect supported media metadata. |
| FR-HUB-01 | Provide PlayHub, queue access, media preview and playlist entry points. | Navigate each existing section and return. |
| FR-QUE-01 | Direct media selection replaces queue with the selected source snapshot and playback context. | Select from folder, search, playlist and PlayHub. |
| FR-QUE-02 | Explicit queue actions append, insert next, remove and move items. | Exercise each action including current-item removal. |
| FR-QUE-03 | Queue owns current index, shuffle, repeat, previous/next and completion policy. | Test boundaries, shuffle restoration and repeat modes against baseline tests. |
| FR-AUD-01 | Provide full audio player and audio mini player with existing transport, progress and artwork. | Open, minimize, reopen, seek, pause and resume. |
| FR-AUD-02 | Provide A-B Repeat using existing marker and completion behavior. | Set markers, cross boundary and clear according to baseline. |
| FR-AUD-03 | Continue supported audio playback in background and expose system transport. | Background app; verify notification, lock screen and available headset/Bluetooth controls. |
| FR-VID-01 | Play video in portrait and landscape fullscreen with existing controls. | Rotate, enter/exit fullscreen, seek and return. |
| FR-VID-02 | Provide Video Audio Only using the existing playback runtime. | Switch modes and verify continuity and queue identity. |
| FR-VID-03 | Provide fullscreen Child Lock with persistent unlock pattern. | Configure, lock, unlock, reopen and verify persistence. |
| FR-PL-01 | Create, rename, delete and clear playlists. | Exercise operations and verify persisted results. |
| FR-PL-02 | Add, remove and reorder playlist media without creating competing runtime queue state. | Exercise playlist operations and select playback. |
| FR-PL-03 | Preserve playlists across normal process restart and supported upgrades. | Restart and upgrade a fixture database. |
| FR-AND-01 | Accept supported audio/video Open With intents through the existing activity entry. | Open local content and file URIs; test duplicate delivery and missing permission. |
| FR-AND-02 | System controls reuse canonical playback state and queue policy. | Compare UI and MediaSession controls and resulting state. |
| FR-PREF-01 | Persist theme selection and folder/media sort choices. | Change, restart and compare state. |
| FR-PREF-02 | Persist Child Lock configuration independently of ephemeral playback state. | Restart and verify existing pattern remains usable. |
| FR-ERR-01 | Distinguish permission denial, scan failure and playback error without presenting invented media or playback state. | Exercise failure fixtures; inspect status and recovery. |

## 2. Open behavior questions

TBD: exact partial-video permission handling, Open With URI lifetime and unavailable media behavior, service/process recovery, API 23 edge cases, Child Lock system interaction and orientation transitions. Establish reproducible scenarios and compare the protected baseline before changing these contracts. Historical audit did not reproduce a physical-device defect.

## 3. Traceability

Use UX identifiers for presentation and TS identifiers for technical constraints. Existing unit and instrumented tests supply evidence for queue, library, playback, playlist, sorting, search, theme and Child Lock; test presence does not establish execution success or complete coverage.
