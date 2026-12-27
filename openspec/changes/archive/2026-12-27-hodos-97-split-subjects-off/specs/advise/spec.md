## MODIFIED Requirements

### Requirement: A requirement of two subjects is advised to split
A requirement whose SHALL clauses sit on different subjects SHALL get a `split-subjects` naming the requirement and its
subjects (`SplitSubjectsRecommender`). Clauses split at stops, commas, `and` and `but`; a pronoun subject is ignored.
It is advisory and unmeasured, so `Recommenders.all` SHALL NOT hold it until its `nav` ablation is recorded.
#### Scenario: Two subjects
- **WHEN** a requirement says "The cache SHALL expire. The index SHALL rebuild."
- **THEN** the recommendation names the subjects `cache` and `index`
#### Scenario: The kind is off by default
- **WHEN** `hodos advise` runs over a tree with a two-subject requirement
- **THEN** no `split-subjects` is printed
