## ADDED Requirements

### Requirement: An answer may name a requirement by its title
An answer entry that is no id of the corpus SHALL resolve to the requirement whose title it names exactly, case, spaces
and dashes ignored, for every arm alike (`AnswerIds`); an entry naming no such title stays as written.
#### Scenario: A title named
- **WHEN** an answer names a requirement's title instead of its id
- **THEN** the run scores that requirement's id
#### Scenario: An id held
- **WHEN** an answer names an id the corpus holds
- **THEN** the id is kept, though another requirement's title equals its tail
