## MODIFIED Requirements

### Requirement: One entry point leads to every part by links
`AGENTS.md` SHALL link one index, `openspec/specs/README.md`, holding one row per capability: its link, then its Purpose character for character.
Each level SHALL link the next: index, spec, requirement, then decision or symbol.
`./gradlew gate` SHALL run every gate of `hodos check` over hodos's own tree (`checkOwn`).
#### Scenario: A broken link in hodos's own docs
- **WHEN** a tracked page of hodos links a file that does not exist
- **THEN** the gate fails naming the page and the link
#### Scenario: A capability is added
- **WHEN** a spec is added
- **THEN** the index gains its row in the same commit
