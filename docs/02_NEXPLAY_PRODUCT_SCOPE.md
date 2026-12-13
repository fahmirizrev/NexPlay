# NexPlay — Product Scope

## 1. Protected capabilities

| Domain | Included baseline |
| --- | --- |
| Library | Local audio/video discovery, folders and folder detail, search, sorting, fast scrolling, media details and sharing |
| PlayHub | Queue access, media preview, playlist access and application information |
| Queue | Source-based queue, selection, append, insert next, remove, move, shuffle, repeat and completion behavior |
| Audio | Full player, mini player, transport, seek, artwork, background playback and A-B Repeat |
| Video | Portrait/landscape playback, fullscreen, Audio Only, Child Lock |
| Playlists | Local create, rename, delete, clear, add, remove and reorder |
| Android | MediaSession, notification, lock screen, headset/Bluetooth transport and Open With |
| Preferences | System/Light/Dark theme, sorting and Child Lock configuration |

These are baseline capabilities evidenced by release documentation and static source. Device-specific behavior and edge cases remain subject to verification.

## 2. Included modernization work

Documentation alignment, cohesive file decomposition, state/dependency ownership, lifecycle and persistence review, compatibility, reproducible defect correction, regression coverage and release convention alignment. Preserve existing user-visible behavior except for separately accepted defect corrections.

## 3. Exclusions

New user-facing features, mandatory network service, account/cloud library, speculative dependency upgrades, technology rewrite, redesign, arbitrary file-count targets, data reset, historical release rewriting and unapproved publication are outside this cycle. No new capability is authorized by a proposed technical contract.

## 4. Acceptance boundary

Functional behavior belongs to document 03, presentation to 04, architecture to 05 and technical contracts to 06. Distinguish protected behavior from a known defect; do not preserve a defect by silently declaring it a requirement. A defect correction requires evidence, expected behavior and USER authorization.
