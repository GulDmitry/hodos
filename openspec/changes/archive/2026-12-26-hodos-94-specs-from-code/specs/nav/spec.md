## ADDED Requirements

### Requirement: A variant shapes the flat arm's index
The variants `ids`, `grouped`, `terms` and `capability-prefix` SHALL give the `flat` arm the index of that shape
(`Variant`, `ArmTools`). `index-4000` SHALL cap it at 4000 tokens; `generated` SHALL put each fresh kept line in place
of its extracted one. Such a variant, and every other shaping the index, on an arm but
`flat` SHALL stop the bench naming the variant and the arm.
#### Scenario: The ids alone
- **WHEN** the arm is `flat+ids`
- **THEN** its context is the ids-only index and it lists `open` alone
#### Scenario: A shape on another arm
- **WHEN** the arm is `search+ids`
- **THEN** the bench stops naming the variant `ids`, the arm `flat` and the arm `search`
#### Scenario: No fresh kept line
- **WHEN** the arm is `flat+generated` and no kept line is fresh
- **THEN** its context equals the `flat` arm's

### Requirement: A shortlist arm gives the lines ranked for the task
The variant `shortlist` SHALL give the `flat` arm the lines of the top 20 requirements by BM25 over the task's words,
equal scores ordered by canonical id, and list `open` and `search` (`Shortlist`, `VerbTools`). `shortlist-expanded`
SHALL rank so with the kept queries in the postings.
#### Scenario: A task word of one title
- **WHEN** the arm is `flat+shortlist` and the task names a word of one requirement's title alone
- **THEN** its context is that requirement's line, and it lists `open` and `search`
#### Scenario: Equal scores
- **WHEN** two lines score equally for the task
- **THEN** they are ordered by canonical id
#### Scenario: No task word in any line
- **WHEN** no line holds a word of the task
- **THEN** the shortlist is empty

### Requirement: A two-level arm opens a capability's lines on demand
The variant `two-level` SHALL give the `flat` arm one line per capability, its name and purpose, and list `open` and
`index`; `index` SHALL take `capability` and answer that capability's lines alone, an unknown name refused naming it
(`CapabilityLines`, `VerbTools`).
#### Scenario: A capability asked
- **WHEN** the arm is `flat+two-level` and the model calls `index` with `check`
- **THEN** it receives the lines of `check`'s requirements and no other's
#### Scenario: An unknown capability
- **WHEN** `index` is called with `zebra` and no capability is named so
- **THEN** it receives a refusal naming `zebra`

### Requirement: A concern arm keeps one concern's lines
The variant `concern` SHALL give the `flat` arm the lines of the ids, one a line, in the file the key `nav.concern-ids`
names (`ConcernIdsFile`, `ArmTools`). No such key, or an id no node carries, SHALL stop the bench naming the key.
`concern-rule` SHALL keep the requirements whose text names no UI, data or implementation word (`ConcernRule`).
#### Scenario: Two of three named
- **WHEN** the arm is `flat+concern` and the file names two of three requirements
- **THEN** its context holds those two lines alone
#### Scenario: An id no node carries
- **WHEN** the file names `check#requirement:nope` and no node carries it
- **THEN** the bench stops naming the key `nav.concern-ids` and the id
#### Scenario: No concern file named
- **WHEN** the arm is `flat+concern` and the key `nav.concern-ids` names none
- **THEN** the bench stops naming the key `nav.concern-ids`
#### Scenario: A button
- **WHEN** a requirement reads `The page SHALL show a button.`
- **THEN** `concern-rule` leaves it out

### Requirement: Billed tokens weigh cached input apart
A run's usage SHALL keep fresh, cache-written and cache-read input tokens apart (`Usage`, `ClaudeCliJson`, `RunLog`).
Billed tokens SHALL be the fresh ones plus each cached one times its weight, `nav.price.cache-write` and
`nav.price.cache-read`, 1 by default (`Spending`, `Scorer`); the bench report and `hodos nav score` SHALL give each arm's
billed tokens (`BenchReport`, `NavScoreCommand`).
#### Scenario: Weighted cache
- **WHEN** a run read 100 fresh, 2000 cache-written and 5000 cache-read tokens, weighed 1.25 and 0.1
- **THEN** it billed 3100 tokens
#### Scenario: No weights
- **WHEN** the keys `nav.price.cache-write` and `nav.price.cache-read` are absent
- **THEN** billed tokens equal every input token
#### Scenario: Stored transcripts scored
- **WHEN** `hodos nav score` scores three stored runs of the arm `oracle`, each of 100 fresh tokens
- **THEN** it prints `oracle: 300 billed`

### Requirement: The ceiling reports recall at each k
`hodos nav ceiling` SHALL print, for each k it is given, the cases holding all their gold in the top k and the mean
recall, a case with no gold left out, and call no model (`Ceiling`, `NavCeilingCommand`).
#### Scenario: Gold ranked third
- **WHEN** a case's one gold ranks third
- **THEN** it counts as found at k 5 and missed at k 2
#### Scenario: A control case
- **WHEN** a case has no gold
- **THEN** it is left out of the count
