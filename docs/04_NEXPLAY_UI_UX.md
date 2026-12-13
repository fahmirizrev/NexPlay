# NexPlay — UI/UX

## 1. Baseline

Preserve the released UI and interaction model. Reference the existing Compose source and [captured product screenshots](../README.md#see-nexplay-in-action). Screenshots provide visual evidence, not complete interaction contracts. No redesign or default styling substitution is authorized.

| ID | Surface | Protected contract |
| --- | --- | --- |
| UX-NAV-01 | Root navigation | Folders and PlayHub root tabs; preserve bottom navigation and existing transitions. |
| UX-NAV-02 | Layers | Folder Detail, Playlist Detail and Queue nested layers; Search overlay; Audio/Video Player vertical layers. Preserve back and return context. |
| UX-NAV-03 | External entry | Open With routes to the appropriate player and consumes the request once according to existing orchestration. |
| UX-LIB-01 | Folders | Folder list, folder detail, media rows, permission/loading/empty/error states and sorting menus. |
| UX-LIB-02 | Selection | Preserve existing selection, sharing, media details and playlist actions. |
| UX-LIB-03 | Scrolling | Preserve draggable fast scrolling and stable behavior during resize. |
| UX-HUB-01 | PlayHub | Preserve queue card, media preview, playlist summaries, menu and About dialog. |
| UX-HUB-02 | Queue | Preserve queue row actions, reordering, current item indication and return path. |
| UX-PL-01 | Playlists | Preserve detail, media rows, Add to Playlist sheet and name dialogs. |
| UX-SRC-01 | Search | Preserve query entry, result rows, selection and existing scope semantics. |
| UX-AUD-01 | Audio Player | Preserve artwork, header, identity, progress, transport and footer controls. |
| UX-AUD-02 | Mini Player | Preserve compact artwork/identity and transport, opening full player through existing navigation. |
| UX-VID-01 | Video Player | Preserve portrait/landscape, fullscreen, transport, controls visibility and Audio Only. |
| UX-VID-02 | Child Lock | Preserve setup/verification dialogs, pattern gestures and fullscreen lock behavior. |
| UX-THEME-01 | Theme | Preserve System, Light and Dark choices and existing theme application. |

## 2. Component decomposition

Presentation may be separated into cohesive screen, component, dialog, formatting and interaction units without visual or semantic change. Preserve accessibility descriptions, touch targets, state restoration, animation behavior, system bars and orientation handling. Do not infer new UX from source-file boundaries.

## 3. Verification

Use baseline screenshots, source and device observations to compare affected screens and interaction paths. Rotation, back navigation, system bars, playback continuation, theme and permission states require targeted verification. Exact animation/spacing values remain source-owned until extracted as necessary for a scoped change. Unobserved device behavior is not considered validated.
