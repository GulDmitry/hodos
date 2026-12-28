## MODIFIED Requirements

### Requirement: A recommendation is derived from findings and graph metrics
`hodos advise` SHALL derive every recommendation from gate findings and graph counts, calling no model (`Recommender`).
The same tree SHALL give the same recommendations in the same order: by findings cleared, most first, then by kind, then by
targets (`Advice`). It SHALL read unexempted findings, frozen ones too; a graph count follows the same exemptions, as a `size`
finding for shared lines and a `navigability` one for depth (`AdviseCommand`). A gate's notice SHALL go to standard error.
#### Scenario: The same tree twice
- **WHEN** `hodos advise` runs twice over an unchanged tree
- **THEN** both runs print the same recommendations in the same order
#### Scenario: A frozen finding
- **WHEN** a page past its budget is frozen in `hodos-baseline.json`
- **THEN** `hodos advise` still names it
#### Scenario: A deep requirement on an exempt page
- **WHEN** `hodos.yml` exempts `b.md` from `navigability` and a requirement there is two links from the entry page
- **THEN** no `flatten-index` names it
#### Scenario: A root matching no document
- **WHEN** `hodos.yml` names the root `missing.md` and no such document exists
- **THEN** standard error says that root matches no document

### Requirement: A recommendation names its evidence or says unmeasured
Every recommendation kind SHALL name the research or measurement its benefit rests on, or `unmeasured` and the experiment
settling it (`Evidence`). An unmeasured kind SHALL be printed under its own heading, after the measured ones.
#### Scenario: A kind with no measurement
- **WHEN** a recommendation kind has no recorded measurement
- **THEN** it is printed as `unmeasured`, naming its experiment, below every measured recommendation

### Requirement: A recommendation says what to change and what it clears
A recommendation SHALL name its kind, the nodes or files to change, the change in one sentence and what it clears
(`Recommendation`). `--format json` SHALL print the same as one JSON document (`AdviceJson`).
#### Scenario: A page with nine ambiguous references
- **WHEN** nine `ambiguous-reference` findings share one cause
- **THEN** one recommendation names the page, the change and those nine findings

### Requirement: Advise never edits a file
`hodos advise` SHALL write nothing to the tree and SHALL exit 0 whatever it recommends, 2 when it could not run (`AdviseCommand`).
#### Scenario: A tree with recommendations
- **WHEN** `hodos advise` prints four recommendations
- **THEN** no file of the tree has changed and the exit code is 0
