## ADDED Requirements

### Requirement: A layer file repeating a key is a parse error
A YAML or JSON layer file repeating a key at one level SHALL be a `parse-error` naming the key (`YamlMappers`); a key
the layer does not read SHALL pass.
#### Scenario: A layer file repeating a key
- **WHEN** a layer file repeats a key at one level
- **THEN** the read fails naming the key, and a key the layer does not read still passes
