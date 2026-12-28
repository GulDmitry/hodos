## ADDED Requirements

### Requirement: A mount's files key the run
The index meta's sources SHALL hold each file of each mount under its mount id, so an edit of mounted code drops the
kept run (`ConfigurationAssembly`).
#### Scenario: A file of a mount
- **WHEN** the mount `api` holds `A.java`
- **THEN** the run's sources hold `api/A.java`
