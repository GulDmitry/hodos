## ADDED Requirements

### Requirement: A model answer is kept by its input
When the key `model.answers` names a folder, hodos SHALL keep each model turn there under the hash of the model's name
and the whole conversation, and SHALL return a kept turn, with its original tokens, instead of calling the model
(`KeptModel`, `AnswerFolder`). A relative path reads from the folder of `hodos.yml`; the key belongs to `model` alone.
#### Scenario: One run repeats
- **WHEN** one run repeats over one answers folder
- **THEN** it reports `calls: 0 made` and every score and token figure is equal
#### Scenario: A message changes
- **WHEN** one message of a conversation changes, or the model's name does
- **THEN** that conversation is asked of the model again
#### Scenario: A kept entry is cut
- **WHEN** an entry of the folder is no valid JSON
- **THEN** the conversation is asked again and the entry is replaced

### Requirement: A kept answer costs no spend
`Spend` SHALL leave a kept turn out of the run's cost and of the keys `nav.ceiling.call` and `nav.ceiling.run`, and a
report SHALL end with the line `calls: <made> made, <kept> kept` when any call was asked.
#### Scenario: A resumed run
- **WHEN** a run resumes over answers a cut run kept
- **THEN** the kept answers add nothing to the spend and count as kept calls
