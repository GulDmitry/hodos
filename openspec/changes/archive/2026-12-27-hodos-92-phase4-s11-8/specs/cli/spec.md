## ADDED Requirements

### Requirement: The help is styled when colour is on
The help SHALL style its option names and commands when colour is on, and hold no escape when it is off (`ColourPolicy`).
#### Scenario: The help under always
- **WHEN** `hodos --color always --help` runs
- **THEN** an option name carries a style escape
#### Scenario: The help under never
- **WHEN** `hodos --color never --help` runs
- **THEN** the help holds no escape
