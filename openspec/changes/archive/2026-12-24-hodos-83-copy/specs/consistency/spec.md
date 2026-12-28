## MODIFIED Requirements

### Requirement: Every operation is specified and every named operation exists
`hodos check operations` SHALL report an operation of an API description no requirement specifies, and an operation a
requirement names that no description holds (`OperationsGate`).
A requirement SHALL name one by a code span of its own lines holding a method and a path (`LayerTree`).
`layers.openapi` SHALL hold the globs of the API descriptions, none by default (`ConfigurationReader`).
One only a requirement a pending change removes names SHALL be left to `removed` (`PendingRemovals`).
#### Scenario: An endpoint nobody specified
- **WHEN** the API description holds `DELETE /orders/{id}` and no requirement specifies it
- **THEN** the finding names the contract file and the operation
#### Scenario: An endpoint no contract holds
- **WHEN** a requirement names `POST /refunds` and no API description holds it
- **THEN** the finding names the requirement and the operation
#### Scenario: No API description
- **WHEN** no glob of `layers.openapi` matches a file
- **THEN** nothing is reported and one notice says so
#### Scenario: An endpoint going with its removed requirement
- **WHEN** a pending change removes the requirement naming `GET /exports` and no API description holds it
- **THEN** nothing is reported

### Requirement: Every UI state has its text in every locale
`hodos check copy` SHALL report a UI state a requirement names lacking its copy key in a locale (`CopyGate`).
A state SHALL come from `layers.routes` (`RouteInventory`), keys from `layers.catalogs` (`CatalogLayer`), locales
from `locales`.
#### Scenario: A message missing in one language
- **WHEN** the locales are `en` and `de` and the state `payment-failed` has a key only in `en`
- **THEN** the finding names the state and `de`
#### Scenario: A message in every language
- **WHEN** a state has a key in every configured locale
- **THEN** nothing is reported
#### Scenario: A key no state uses
- **WHEN** a catalog holds a key no state uses
- **THEN** nothing is reported by this gate
#### Scenario: A catalog's locale
- **WHEN** a catalog is named `messages_de_CH.properties`
- **THEN** its keys are in the locale `de_CH`
