## MODIFIED Requirements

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

## ADDED Requirements

### Requirement: A lint is judged on the ranking first
`hodos nav ablate --ranked` SHALL score each arm's ranking of requirements on each clean corpus and on the same corpus with
one defect class injected, and report the paired change of the threshold's metric, `mrr` or `recall-at-10`, with its
clustered error and the threshold, and call no model. With no `--defect` it SHALL score every class that has a threshold
file (`RankedAblation`) and every advice kind that has one under `stand/thresholds/advise/`: the ranking on the tree
before and after the kind's recommendation is applied in memory (`RecommendationAblation`). An advice kind's threshold
SHALL name a change above 0, a defect class's below 0 (`ThresholdFile`). A class or kind that cannot be measured SHALL be
printed as "not measured" with its reason, never skipped. A model run reads `stand/thresholds/model/<class>.yml` before
`<class>.yml`, so a class can hold a ranked and an answer-read threshold side by side.
#### Scenario: Injected duplicate titles
- **WHEN** duplicate titles are injected into a tenth of the requirements and `--ranked` is given
- **THEN** the report holds the paired change of MRR with its clustered error and the threshold, and no model is built
#### Scenario: A metric read from an answer
- **WHEN** `--ranked` is given and the class's threshold names `recall`
- **THEN** the command exits 2 naming the metric
#### Scenario: Every threshold file
- **WHEN** `--ranked` runs on a planted tree with a threshold file for each of the nine defect classes and the twelve advice kinds
- **THEN** the report holds nine defect rows and twelve advice rows, each a measured change or "not measured" with its reason, and no model is built
#### Scenario: An advice kind that does not raise the ranking
- **WHEN** the paired change of an advice kind's metric is below its threshold
- **THEN** its row reads `fails`, and a change at or above it reads `holds`
