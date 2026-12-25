# release Specification

## Purpose
Holds the native binary, experimental beside the JVM distribution, and the release; read it before changing either.

## Requirements

### Requirement: A native binary
The native binary SHALL check as the JVM distribution (`HodosTest`).
It SHALL run every gate fixture and load the `openspec` profile with no reflection or resource missing, run by
`nativeSmokeTest`; every record and enum it holds SHALL be open to reflection (`NativeMetadataTest`).
A `v*` tag SHALL leave a draft release of every asset, checksummed and attested, built only after the gate; a known
vulnerability in the SBOM SHALL stop it (`WorkflowsTest`).
#### Scenario: The binary over the fixtures
- **WHEN** the binary runs `check` over the fixtures
- **THEN** its output and exit code equal the JVM distribution's
#### Scenario: The binary loads the openspec profile
- **WHEN** the binary loads the `openspec` profile
- **THEN** no reflection or resource is missing
#### Scenario: A tag is pushed
- **WHEN** a tag is pushed and every job is green
- **THEN** the draft release holds the distribution, each binary, `SHA256SUMS`, both attestations and the SBOM
#### Scenario: The gate is red
- **WHEN** the gate is red on the tagged commit
- **THEN** nothing is built, attested or published
#### Scenario: A known vulnerability
- **WHEN** osv-scanner finds a known vulnerability in a component of the SBOM
- **THEN** the build fails naming the component, its version and the advisory
