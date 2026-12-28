## MODIFIED Requirements

### Requirement: A summary is extracted, never generated
A summary SHALL be the first sentence of a requirement's own text holding `SHALL` or `MUST`, prefixed by its capability
(`Summary`); a full stop in backticks ends no sentence. It SHALL be cut on a word border at `caps.summary-chars`, default 200
(unmeasured). With no such sentence, or a first word past the cap, it SHALL be the title, prefixed the same. Building it SHALL call no model.
#### Scenario: A requirement with a SHALL sentence
- **WHEN** a requirement of `check` starts `A gate SHALL read only the tree it is given.`
- **THEN** its summary is `check: A gate SHALL read only the tree it is given.`
#### Scenario: A sentence past the cap
- **WHEN** the cap is 20 and the sentence is `A gate SHALL read only the tree it is given.`
- **THEN** the summary is `check: A gate SHALL read`
#### Scenario: No normative sentence
- **WHEN** a requirement of `check` titled `A gate reads its tree` holds no `SHALL` or `MUST`
- **THEN** its summary is `check: A gate reads its tree`
