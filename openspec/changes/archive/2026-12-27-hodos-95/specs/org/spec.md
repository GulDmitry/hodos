## MODIFIED Requirements

### Requirement: The org keys are checked when read
`org.model` SHALL name the architecture model's export, `org.mounts` map a mount id to its `path`, `module` and `reason`,
`org.contexts` map a context to globs, `org.out` name the generated folder and `org.ignore` hold globs, none by default
(`OrgKey`). A mount with no path, a blank text or a key that is no glob SHALL fail naming its key. `org.gating` SHALL be refused naming the top-level key `gating`, which lists the advisory gates set gating (`Gating`).
#### Scenario: A mount with no path
- **WHEN** `org.mounts.web` holds a `module` and no `path`
- **THEN** reading the configuration fails naming `org.mounts.web.path`
#### Scenario: A gate that always gates
- **WHEN** `gating` names `generated`
- **THEN** reading the configuration fails naming `gating` and the seven gates it may name
#### Scenario: The old key
- **WHEN** `org.gating` names `layers`
- **THEN** reading the configuration fails naming `gating`

### Requirement: The model's relationships match the code's calls
`hodos check architecture` SHALL report a call between two containers no relationship joins and a relationship no call,
queue or shared store supports, whichever way it points, as advisory (`ArchitectureDriftGate`). A relationship to an
external system, or between containers a mount does not hold on either end, SHALL not be judged. Named in `gating`, its findings gate.
#### Scenario: A call the model lacks
- **WHEN** `Shop/Web` requests `GET /orders` of `Shop/Api` and no relationship joins them
- **THEN** one advisory finding names both containers and `GET /orders`
#### Scenario: A container no mount holds
- **WHEN** a relationship's target container has no `owns` edge
- **THEN** it is not judged
#### Scenario: Set gating
- **WHEN** `gating` names `architecture`
- **THEN** that finding is not advisory

### Requirement: A business requirement names no deployment
`hodos check layers` SHALL report, as advisory, a requirement of a business store naming an environment, a host or an
instance of the deployment model, or a queue the code names (`LayerSeparationGate`). An infrastructure requirement
SHALL not be judged. Named in `gating`, its findings gate. A tree with no deployment model SHALL give one notice.
#### Scenario: A host in a business requirement
- **WHEN** a requirement of `business/checkout` names the host `node-1`
- **THEN** one advisory finding says its system's infrastructure store holds it

### Requirement: A requirement sentence is linted against the EARS patterns
`hodos check patterns` SHALL read a requirement's first sentence and report, as advisory, one with no `shall`, `must`,
`should` or `may`, or one opening with `when`, `while`, `if` or `where` and holding no comma (`PatternsGate`). Named in
`gating`, its findings gate. The lint is unmeasured.
#### Scenario: A sentence with no shall
- **WHEN** a requirement opens `The system keeps the orders.`
- **THEN** one advisory finding says it matches no EARS pattern
