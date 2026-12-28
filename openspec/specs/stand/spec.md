# stand Specification

## Purpose
Holds how hodos judges its own lints and recommendations and ranks requirements without a model: ablation, defect injection, the ceiling and the comparison; read it before changing a threshold, an injector or a ranking.

## Requirements

### Requirement: A lint is judged by an ablation
`hodos nav ablate` SHALL bench each clean corpus against itself with one defect class injected (`Ablation`). It SHALL
report each arm's paired change of `recall`, `precision` or `f1` with its clustered error, tokens and cost. The threshold,
naming its metric, SHALL be written before the run in `stand/thresholds/<class>.yml` (`ThresholdFile`), its change below 0.
The hybrid arm SHALL be refused: its vectors come from the clean tree alone.
#### Scenario: Injected duplicate titles
- **WHEN** duplicate titles are injected into a tenth of the requirements
- **THEN** the report holds the paired change of precision against the clean corpus and the threshold named beforehand
#### Scenario: No threshold file
- **WHEN** no threshold file exists for the defect class
- **THEN** `hodos nav ablate` exits 2 naming the class, and no model is called
#### Scenario: A ranked metric with a model
- **WHEN** the class's threshold names `mrr` and `--ranked` is not given
- **THEN** the command exits 2 naming the metric
#### Scenario: The cost
- **WHEN** an ablation ran
- **THEN** the report holds the tokens and the cost beside the paired change

### Requirement: A defect is injected in memory from a seed
An injection SHALL change, in memory, a seeded share of one defect class's nodes, one corpus per seed (`MutatedTree`).
The classes SHALL be broken link, orphan, depth, ambiguous link text, duplicate title, oversized
node, missing scenario, two-meaning term and vague word (`Injectors`). A node SHALL be a candidate only where its
format's driver can rewrite its text (`Mutator`), and every corpus SHALL be injected before the first model call
(`Injection`).
#### Scenario: One seed
- **WHEN** the same seed injects twice
- **THEN** both corpora are equal
#### Scenario: Nothing to inject
- **WHEN** a corpus holds nothing of the defect class
- **THEN** `hodos nav ablate` exits 2 naming the class and the corpus, and no model is called
#### Scenario: A vague word
- **WHEN** the class `vague-word` injects a requirement
- **THEN** its `SHALL` is followed by `quickly`

### Requirement: The ceiling ranks requirements alone
`hodos nav ceiling` SHALL count a case's gold in the top k requirements of the ranking the shortlist arm uses, the lines of
the flat index, no document, section or code symbol taking a place (`NavCeilingCommand`, `Shortlist`).
#### Scenario: A document outranks the gold
- **WHEN** a document ranks above the gold requirement in lexical search and k is 1
- **THEN** the case counts as found
#### Scenario: Only a glossary synonym reaches the gold
- **WHEN** the task holds a term's name, the gold holds the term's alias alone and k is 2
- **THEN** the case counts as not found, as the shortlist at 2 would miss it

### Requirement: The ceiling reports recall at each k
`hodos nav ceiling` SHALL print, for each k it is given, the cases holding all their gold in the top k and the mean
recall, a case with no gold left out, and call no model (`Ceiling`, `NavCeilingCommand`).
#### Scenario: Gold ranked third
- **WHEN** a case's one gold ranks third
- **THEN** it counts as found at k 5 and missed at k 2
#### Scenario: A control case
- **WHEN** a case has no gold
- **THEN** it is left out of the count

### Requirement: The ceiling reports the reciprocal rank
`hodos nav ceiling` SHALL print, after its lines for each k, the mean reciprocal rank of the cases with gold: the inverse of
the rank of a case's first gold requirement, zero when none is ranked (`Ceiling`).
#### Scenario: Gold ranked third
- **WHEN** a case's one gold ranks third
- **THEN** its reciprocal rank is 0.33
#### Scenario: Gold not ranked
- **WHEN** a case's gold is absent from the ranking
- **THEN** its reciprocal rank is 0

### Requirement: The ceiling ranks by each arm that ranks
`hodos nav ceiling --arms` SHALL rank as the named arm, `flat`, `search` or `neighbours`, and call no model; `flat` and
`search` share one lexical ranking. `neighbours` SHALL keep search's list and append the requirements its hits link to,
then those two hops away through a shared code symbol or change, each once. An arm that ranks nothing SHALL exit 2 naming
it (`Rankings`, `NavCeilingCommand`).
#### Scenario: A requirement only a link reaches
- **WHEN** a requirement matches no query word but a hit links to it
- **THEN** `neighbours` ranks it after search's list and `search` does not rank it
#### Scenario: A link of a high hit
- **WHEN** a hit's linked requirement is one `search` ranks below the next hit
- **THEN** `neighbours` keeps it where `search` ranks it
#### Scenario: Two hops through a shared symbol
- **WHEN** a hit and a requirement both link to one code symbol or one change
- **THEN** `neighbours` appends that requirement after search's list, once
#### Scenario: An arm that ranks nothing
- **WHEN** `--arms raw` is given
- **THEN** the command exits 2 naming the arm

### Requirement: The ceiling writes one row a case and arm
`hodos nav ceiling --format tsv` SHALL write a header, then one row for each case with gold and each arm (`Ceiling`). A
row holds the case's corpus (the tree's folder when the case names none), the arm, the case and its reciprocal rank. For
each k it then holds 1 when all the case's gold is in the top k, else 0.
#### Scenario: Gold ranked third under search
- **WHEN** a case's one gold ranks third under `search` with k 5 and 2
- **THEN** its row reads reciprocal rank 0.33, found 1 at k 5 and 0 at k 2

### Requirement: A comparison reports three metrics
A comparison SHALL pair one hodos arm's runs with the baseline `raw` by case (`Comparison`) and report three metrics.
Precision holds when f1 and precision are not lower. Tokens hold when billed tokens are lower. The weaker model holds
when the arm's f1 and precision are not lower than a stronger baseline's. hodos wins when the first two hold. Under 20 cases with gold a row says
`few cases`.
#### Scenario: Equal f1 and lower tokens
- **WHEN** the hodos arm's f1 equals the baseline's and its billed tokens are lower
- **THEN** the report reads precision `holds`, tokens `holds`
#### Scenario: Controls among the cases
- **WHEN** the arm holds 20 cases, 2 of them controls
- **THEN** the report reads 18 with gold and `few cases`
#### Scenario: No stronger model
- **WHEN** no stronger-model run is given
- **THEN** the weaker-model row reads `unmeasured`
#### Scenario: Different case sets
- **WHEN** the baseline and the arm hold different case sets, one case twice, or more than one arm in a folder
- **THEN** `hodos nav score` exits 2 naming them

### Requirement: A lint is judged on the ranking first
`hodos nav ablate --ranked` SHALL score each arm's ranking of requirements on each clean corpus and on the same corpus with
one defect class injected, and call no model. It SHALL report the paired change of the threshold's metric, `mrr` or
`recall-at-10`, with its clustered error and the threshold. With no `--defect` it SHALL score every class that has a threshold
file. A class that cannot be measured SHALL be printed as "not measured" with its reason, never skipped.
#### Scenario: Injected duplicate titles
- **WHEN** duplicate titles are injected into a tenth of the requirements and `--ranked` is given
- **THEN** the report holds the paired change of MRR with its clustered error and the threshold, and no model is built
#### Scenario: A metric read from an answer
- **WHEN** `--ranked` is given and the class's threshold names `recall`
- **THEN** the command exits 2 naming the metric

### Requirement: An advice kind is judged on the ranking it changes
`hodos nav ablate --ranked` SHALL also score every advice kind with a threshold file under `stand/thresholds/advise/`: the
ranking on the tree before and after the kind's recommendation is applied in memory. An advice kind's threshold SHALL name
a change above 0, a defect class's a change below 0. A kind whose recommendation cannot be applied in memory SHALL be
printed as "not measured" with its reason.
#### Scenario: Every threshold file
- **WHEN** `--ranked` runs on a planted tree with a threshold file for each of the nine defect classes and the twelve advice kinds
- **THEN** the report holds nine defect rows and twelve advice rows, each a measured change or "not measured" with its reason, and no model is built
#### Scenario: An advice kind that does not raise the ranking
- **WHEN** the paired change of an advice kind's metric is below its threshold
- **THEN** its row reads `fails`, and a change at or above it reads `holds`

### Requirement: A model run reads its own threshold first
A model run of `hodos nav ablate` SHALL read `stand/thresholds/model/<class>.yml` before `stand/thresholds/<class>.yml`, so
one class holds a ranked threshold and an answer-read threshold side by side.
#### Scenario: Two thresholds for one class
- **WHEN** a class has both `stand/thresholds/model/<class>.yml` naming `recall` and `stand/thresholds/<class>.yml` naming `mrr`
- **THEN** a model run judges the class by `recall` and `--ranked` judges it by `mrr`
