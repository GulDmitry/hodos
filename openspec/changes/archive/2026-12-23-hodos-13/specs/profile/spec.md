## MODIFIED Requirements

### Requirement: A manifest declares the prefixes and ranges a file owns
A namespace SHALL be able to take its prefixes and id ranges from a manifest file by a JSON Pointer (`Manifest`).
An id declared outside its owner SHALL be one `range-owner` finding (`RangeOwners`).
The finding SHALL name the id, the declaring file and the owning file.
A prefix SHALL apply only to the declarations under its manifest's folder.
An id SHALL compare with a range by its number, whatever its length (`Prefix`).
#### Scenario: An id in the wrong file
- **WHEN** the manifest gives `R1` to `R20` to `03-rules.md` and `R12` is declared in `07-notes.md`
- **THEN** one `range-owner` finding names `R12` and both files
#### Scenario: An id in its own file
- **WHEN** the manifest gives `R1` to `R20` to `03-rules.md` and `R12` is declared there
- **THEN** nothing is reported
#### Scenario: An id of another folder
- **WHEN** the manifest of `billing` gives `R1` to `R20` to `03-rules.md` and `R12` is declared in `shipping`
- **THEN** nothing is reported

## ADDED Requirements

### Requirement: A manifest prefix is declared by a node rule
A manifest prefix no node rule of its namespace declares SHALL fail loading, naming the prefix (`Manifest`).
A rule SHALL declare a prefix when its id pattern accepts the prefix followed by one to nine digits.
#### Scenario: A prefix no rule declares
- **WHEN** the manifest names the prefix `D` for the namespace `requirement` and its rules declare only `R`
- **THEN** loading fails naming `D`
#### Scenario: A fixed-width id pattern
- **WHEN** the manifest names the prefix `R` and the rule's id pattern is `^R\d{3}$`
- **THEN** loading succeeds
