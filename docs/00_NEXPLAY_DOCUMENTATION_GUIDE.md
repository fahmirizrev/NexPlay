# NexPlay — Documentation Guide

## 1. Purpose

NexPlay uses documentation-first, specification-driven development. This set is the candidate replacement for the previous contracts during the 2.0 modernization of an existing released product. Documentation describes the protected baseline and separately identifies proposed changes; it does not imply that the changes have been implemented or accepted.

## 2. Ownership

| Document | Subject |
| --- | --- |
| 00 | Documentation governance, status and traceability |
| 01 | Identity, objectives, product positioning and technology direction |
| 02 | Included capabilities, exclusions and modernization scope |
| 03 | Functional requirements and observable behavior |
| 04 | Presentation, navigation and interaction contracts |
| 05 | Architecture, state and dependency ownership |
| 06 | Technical, persistence, privacy, compatibility, verification and release contracts |

Tools governs universal execution; the root Guide governs project-specific execution; the USER determines acceptance and authorization. The root CURRENT_HANDOFF records current state, not independent policy. Public README describes the released product. Historical records under `history/` preserve provenance and do not become a second active specification.

## 3. Status and traceability

| Status | Meaning |
| --- | --- |
| BASELINE | Existing documented or source-observed behavior, with evidence scope stated |
| ACCEPTED | Explicit USER decision within the stated scope |
| PROPOSED | Candidate contract requiring acceptance before dependent implementation |
| TBD | Material question unresolved after available investigation |
| VERIFIED | Specific claim established by appropriate evidence, not USER acceptance |

Use stable FR, UX and TS identifiers; never repurpose retired identifiers. Connect each change to affected requirements, ownership, protected behavior, tests and USER validation. Keep implementation facts distinct from product intent. Resolve material TBD entries before dependent work; do not invent missing behavior. Record disagreements between documentation, source and runtime explicitly.

## 4. Writing and maintenance

Write active documents in English with one physical line per paragraph or list item. Keep requirements observable, terminology stable, duplication minimal and each subject in its owning document. Use progressive elaboration: specify only what is justified by the current scope and evidence. Update linked requirements and verification criteria when a contract changes. Preserve existing accepted behavior outside the authorized change.

## 5. Reference and acceptance

Reference practices: NexChat documentation and architecture at `cf7ff11f56d45425da46534e133bfe2219a5474a`, NexFetch at `095b2bc0fd19c9370e424b30e0d65acdaf86893e`. Adopt their document ownership and responsibility-based modularity, not their product requirements or mandatory Rust stack.

Source baseline: NexPlay `1f37ac7331ee8b476804c1e5a3e440a9b8710920` and local M00 inspection dated 2026-12-13. The candidate set requires USER acceptance. Earlier contracts are preserved in [history](history/README.md); no candidate document independently authorizes source changes or publication.
