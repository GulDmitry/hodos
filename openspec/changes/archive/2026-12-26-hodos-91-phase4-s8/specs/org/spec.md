## ADDED Requirements

### Requirement: A fact page past the token cap is drafted in parts
A fact page that with its other sources passes the token cap SHALL be split at line ends into parts that each fit, the model
asked once per part and every part's requirements judged together (`DraftRequest`, `Drafts`). A line longer than a part SHALL be
cut.
#### Scenario: A long fact page
- **WHEN** a fact page of four long lines passes the cap
- **THEN** the model is asked twice, each prompt holding two of the lines and the capability, and both answers are drafted

### Requirement: A container's description is a fact of its summary page
A Structurizr element's `description` SHALL be a field of its node (`WorkspaceLayer`). A container's summary on its system's
page SHALL hold its description, its technology after it in brackets (`Stores`).
#### Scenario: A described container
- **WHEN** the container `Shop/Api` has the description `Takes orders.` and the technology `Spring Boot`
- **THEN** its summary reads `Takes orders. (Spring Boot)`

### Requirement: A field two layers name is two facts
A table column read by two layers of one mount SHALL give one fact id a layer, never one merged or duplicated id (`FieldFact`).
#### Scenario: A column in SQL and in an entity
- **WHEN** the layers `sql` and `jpa` both read `orders.total`
- **THEN** the page lists `#field:jpa:orders.total` and `#field:sql:orders.total`
