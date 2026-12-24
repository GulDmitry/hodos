## MODIFIED Requirements

### Requirement: A recommendation says what to change and what it clears
A recommendation SHALL name its kind, the nodes or files to change, the change in one sentence and what it clears
(`Recommendation`). `--format json` SHALL print the same as one JSON document (`AdviceJson`). `hodos review` SHALL print
each finding `hodos check` reports with the recommendations clearing it beside it, then the others, as text or JSON, and
exit as `hodos check`, analysing nothing of its own (`Reviews`, `ReviewJson`, `ReviewCommand`).
#### Scenario: A page with nine ambiguous references
- **WHEN** nine `ambiguous-reference` findings share one cause
- **THEN** one recommendation names the page, the change and those nine findings
#### Scenario: A finding and its advice in one run
- **WHEN** `hodos review` runs over a tree holding a page past its budget with two parts apart
- **THEN** the page's `size` finding is printed with its `split-node` beside it and the exit code is 1
