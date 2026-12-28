## MODIFIED Requirements

### Requirement: A removed requirement leaves nothing alive
`hodos check removed` SHALL report an operation, field or copy key still realizing a requirement a change removed.
A node SHALL realize it by a resolved `specifies` edge; an archived change SHALL be left out (`RemovedGate`).
`layers.asyncapi` SHALL give a node `#message:<address>` per channel (`AsyncApiLayer`), `layers.proto` one
`#operation:/<package>.<Service>/<Method>` per rpc of a descriptor set (`ProtoLayer`).
#### Scenario: An endpoint outliving its requirement
- **WHEN** a change removed the requirement an operation realizes and the contract still holds the operation
- **THEN** the finding names the removed requirement and the operation
#### Scenario: An endpoint gone with its requirement
- **WHEN** a change removed the requirement and the contract no longer holds its operation
- **THEN** nothing is reported
#### Scenario: A message contract
- **WHEN** a message contract declares a channel
- **THEN** the graph gains one message node with its span
