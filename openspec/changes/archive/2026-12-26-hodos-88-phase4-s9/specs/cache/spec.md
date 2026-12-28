## ADDED Requirements

### Requirement: A model verdict is kept per model and question
`hodos check meaning` SHALL keep each model answer under a key made of the model's name and the whole conversation, so a pair
whose two bodies, model and prompt are unchanged is not asked again, and a changed body or another model is (`KeptVerdicts`).
#### Scenario: A second run over unchanged text
- **WHEN** the same conversation is asked twice of the same model
- **THEN** the model is called once
#### Scenario: A changed body
- **WHEN** one body of the pair changes
- **THEN** the pair is asked again
