# pages Specification

## Purpose
Every page is reached from a root.

## Requirements

### Requirement: A page is reachable
Every page SHALL be reached from a root.

| Page | Root |
|------|------|
| notes.md | README.md |

#### Scenario: An orphan page
- **WHEN** no page links the notes
- **THEN** one finding names the notes
