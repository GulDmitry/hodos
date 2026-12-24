## ADDED Requirements

### Requirement: A native binary
The native binary SHALL check as the JVM distribution (`HodosTest`).
It SHALL run every gate fixture and load the `openspec` profile with no reflection or resource missing, run by
`nativeSmokeTest`; every record and enum it holds SHALL be open to reflection (`NativeMetadataTest`).
#### Scenario: The binary over the fixtures
- **WHEN** the binary runs `check` over the fixtures
- **THEN** its output and exit code equal the JVM distribution's
#### Scenario: The binary loads the openspec profile
- **WHEN** the binary loads the `openspec` profile
- **THEN** no reflection or resource is missing
