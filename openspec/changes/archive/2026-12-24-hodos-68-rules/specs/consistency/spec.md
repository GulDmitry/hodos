## MODIFIED Requirements

### Requirement: A user rule is a shape over the exported graph
`hodos check rules` SHALL report every violation of the SHACL shapes of the files the key `rules` names, at its node's span
(`RulesGate`, `JenaShapes`).
The graph SHALL be RDF in the namespace `urn:hodos:graph:`: a node typed by its kind, each field a literal, each resolved
edge a triple named by its kind (`GraphRdf`).
With no shape named the gate SHALL report nothing and load no RDF class; a shape file that does not parse SHALL exit 2.
#### Scenario: A team's own rule
- **WHEN** a shape says every requirement mentions a term and one requirement mentions none
- **THEN** the finding names the requirement and the shape
#### Scenario: No shape named
- **WHEN** the key `rules` names no file
- **THEN** the gate reports nothing and builds no RDF runner
#### Scenario: A shape file that does not parse
- **WHEN** a shape file is not valid Turtle
- **THEN** the run exits 2 naming the file
