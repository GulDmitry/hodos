## MODIFIED Requirements

### Requirement: Mentions are patterns mapped to a namespace and an edge kind
A mention rule SHALL scan inline text outside code for its pattern and give one edge of its kind per id; a range SHALL expand
to every id it spans (`MentionScan`). A mention SHALL resolve or be on a mention rule's `allow` list (`ReferencesGate`).
An id inside a longer word SHALL give no mention; a pattern matching empty text SHALL fail loading; a group `date` SHALL
date the edge. A lookup SHALL be one hash access by namespace and name (`ScopeGraph`).
#### Scenario: A bare id and a range
- **WHEN** a sentence holds `R3` and `R5–R7`
- **THEN** four mentions are built: `R3`, `R5`, `R6` and `R7`, each with the span of its text
#### Scenario: An id inside code
- **WHEN** `R3` stands in a fenced block or in backticks
- **THEN** no mention is built
#### Scenario: An id inside a longer word
- **WHEN** a sentence holds `PR3` and `R3x`
- **THEN** no mention is built
#### Scenario: Ten thousand mentions
- **WHEN** two hundred files hold ten thousand mentions of their declared ids
- **THEN** every mention resolves, and the task `mentionBudget` fails past its recorded budget
#### Scenario: A dated mention
- **WHEN** the pattern `(?P<date>\d{4}-\d{2}-\d{2}) \((?P<id>D\d+)\)` matches `2026-11-02 (D3)`
- **THEN** the mention of `D3` carries `dated` `2026-11-02`
