## MODIFIED Requirements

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
