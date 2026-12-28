## MODIFIED Requirements

### Requirement: A lint is judged by an ablation
`hodos nav ablate` SHALL inject one defect class into each clean corpus, bench both and report each arm's paired change
with its clustered error, tokens and cost (`Ablation`). The threshold, naming its metric, SHALL be written before the
run in `stand/thresholds/<class>.yml` (`ThresholdFile`), its change below 0. The hybrid arm
SHALL be refused: its vectors come from the clean tree alone.
#### Scenario: Injected duplicate titles
- **WHEN** duplicate titles are injected into a tenth of the requirements
- **THEN** the report holds the paired change of precision against the clean corpus and the threshold named beforehand
#### Scenario: No threshold file
- **WHEN** no threshold file exists for the defect class
- **THEN** `hodos nav ablate` exits 2 naming the class, and no model is called
#### Scenario: The cost
- **WHEN** an ablation ran
- **THEN** the report holds the tokens and the cost beside the paired change

## ADDED Requirements

### Requirement: A defect is injected in memory from a seed
An injection SHALL change, in memory, a seeded share of one defect class's nodes, one corpus per seed (`MutatedTree`).
The classes SHALL be broken link, orphan, depth, ambiguous link text, duplicate title, oversized
node, missing scenario and two-meaning term (`Injectors`). A node SHALL be a candidate only where its format's driver
can rewrite its text (`Mutator`), and every corpus SHALL be injected before the first model call (`Injection`).
#### Scenario: One seed
- **WHEN** the same seed injects twice
- **THEN** both corpora are equal
#### Scenario: Nothing to inject
- **WHEN** a corpus holds nothing of the defect class
- **THEN** `hodos nav ablate` exits 2 naming the class and the corpus, and no model is called
