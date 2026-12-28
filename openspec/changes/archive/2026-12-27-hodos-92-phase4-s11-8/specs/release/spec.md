## ADDED Requirements

### Requirement: The native binary can ask for a terminal
The reachability metadata SHALL hold the `int(int)` downcall of the terminal probe, and the image build SHALL allow native
access, so progress can show in the binary (`NativeMetadataTest`, `StandardErrorProbe`).
#### Scenario: The terminal probe in the binary
- **WHEN** the reachability metadata is read
- **THEN** it holds the `int(int)` downcall
