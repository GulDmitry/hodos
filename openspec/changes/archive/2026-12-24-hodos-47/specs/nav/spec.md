## MODIFIED Requirements

### Requirement: Arms are compared by paired differences
`hodos nav bench` SHALL run every case under each arm of the key `nav.arms` with `nav.seeds` seeds, three or more (`Bench`).
It SHALL report each arm's means and its difference to the first arm, paired by case, with a standard error clustered by
repository, marked when the clusters are fewer than fifty (`ClusteredError`).
A case of a corpus the bench does not hold SHALL run on the first tree as a control.
#### Scenario: Two arms over cases of two repositories
- **WHEN** two arms run a case of each of two repositories with three seeds each
- **THEN** the report holds each arm's means and one paired difference with its clustered standard error
#### Scenario: Two seeds
- **WHEN** the key `nav.seeds` is 2
- **THEN** `hodos nav bench` exits 2 naming the minimum of three
#### Scenario: A case of another repository
- **WHEN** a case of one repository runs against another repository's tree
- **THEN** it is scored as a control

## ADDED Requirements

### Requirement: A bench's configuration is checked before it runs
The key `nav.arms` SHALL default to the oracle arm alone; an empty or repeated arm list, or a price or ceiling under `nav`
that is not positive, SHALL fail naming its key (`NavKeys`).
#### Scenario: An arm named twice
- **WHEN** the key `nav.arms` names `flat` twice
- **THEN** reading the configuration fails naming the key `nav.arms`

### Requirement: A bench is replayable and bounded
`hodos nav bench` SHALL store every transcript and log each run's seconds, tokens and cost (`TranscriptFile`, `RunLog`).
`hodos nav score` SHALL score stored transcripts with no model (`NavScoreCommand`).
The log SHALL hold the runs in the order of case, arm and seed (`Stand`).
The bench SHALL print its expected minutes and stop at three times them (`NavBenchCommand`).
A cost past a ceiling of `nav.ceiling` SHALL end the bench naming it; an unknown price leaves the cost unknown (`Spend`).
#### Scenario: A stored transcript
- **WHEN** the transcripts a bench stored are scored by `hodos nav score`
- **THEN** each gives the score the bench gave
#### Scenario: A spend ceiling
- **WHEN** the bench's cost passes the key `nav.ceiling.run` in its first of three runs
- **THEN** the bench ends naming the ceiling, the first run is stored as a model failure and the other two never start
#### Scenario: Runs at once
- **WHEN** two cases run under two arms with three seeds
- **THEN** the log holds the first case's runs of the first arm by seed, then of the second arm, then the second case's
#### Scenario: A control the bench made
- **WHEN** a case of a corpus the bench does not hold is benched and its transcript scored by `hodos nav score`
- **THEN** it is scored as a control
#### Scenario: A second bench
- **WHEN** a bench runs where an earlier one left a log and a transcript
- **THEN** the log holds only the new runs and the old transcript is gone
#### Scenario: No minutes
- **WHEN** `hodos nav bench` is given `--minutes 0` or `--parallel 0`
- **THEN** it exits 2 naming the option
