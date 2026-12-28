## MODIFIED Requirements

### Requirement: One term has one meaning
`hodos check terms` SHALL report a name or alias two term nodes share, the case of its first letter ignored, and a term
defined twice with different text (`TermMeanings`).
A term's text SHALL be its field `definition`; two definitions equal but for surrounding space SHALL NOT be reported.
A term SHALL be scoped by its store folder `<layer>/<store>/`: one name defined in two stores SHALL NOT be reported.
#### Scenario: An alias of two terms
- **WHEN** `order` is the name of one term and an alias of another
- **THEN** one finding names both terms
#### Scenario: Two names differing in their first letter's case
- **WHEN** the glossary defines both `Order` and `order`
- **THEN** one finding names both terms
#### Scenario: A term defined in two files
- **WHEN** one term is defined in two files with different text
- **THEN** one finding names both definitions
#### Scenario: A term defined twice alike
- **WHEN** one term is defined twice with the same text
- **THEN** nothing is reported by this gate
#### Scenario: One word in two contexts
- **WHEN** `business/billing/glossary.md` and `business/shipping/glossary.md` define `ledger` differently
- **THEN** nothing is reported; two files of `business/billing` doing so give one finding

### Requirement: No edge kind forms a cycle
`hodos check cycles` SHALL report each cycle of resolved edges of one kind, every kind but `links` and `mentions`, as
one finding naming the kind and every id sorted, at the first id's span (`CyclesGate`). A `depends-on` cycle of
containers only SHALL be advisory.
#### Scenario: Two decisions superseding each other
- **WHEN** `D3` supersedes `D7` and `D7` supersedes `D3`
- **THEN** one finding names `supersedes`, `D3` and `D7`
#### Scenario: Pages linking each other
- **WHEN** two pages link each other
- **THEN** nothing is reported
#### Scenario: Two containers calling each other
- **WHEN** `Shop/Web` depends on `Shop/Api` and `Shop/Api` on `Shop/Web`
- **THEN** one advisory finding names `depends-on`, `Shop/Api` and `Shop/Web`

## ADDED Requirements

### Requirement: An entity with states and no transition holds a value set
An entity whose layer gave states and no transition SHALL be read as a value set: its states SHALL give no dead end or
reach finding, and the run one notice naming the entity (`StatesGate`, `Machines`).
#### Scenario: A value set read as states
- **WHEN** the entity `order` has the states `open` and `paid` and no transition
- **THEN** no finding is reported and one notice says its states read as a value set

### Requirement: A concept is compared across mounts
With two mounts or more, one table and column read from two mounts SHALL be one concept (`Realisations`). Its value
sets SHALL agree, case folded, or `enums` reports the difference naming both mounts (`EnumsGate`); its type families
SHALL agree, or `fields` reports both (`FieldsGate`).
#### Scenario: A status the front end lacks
- **WHEN** mount `api` holds `order.status` as `open`, `paid`, `closed` and mount `web` as `open`, `paid`
- **THEN** the finding names mount `web`, mount `api` and `closed` missing
#### Scenario: One table in two mounts
- **WHEN** mount `api` holds `orders.total` as integer and mount `legacy` as text
- **THEN** the finding is `field `orders.total` is integer in mount `api` and text in mount `legacy``
