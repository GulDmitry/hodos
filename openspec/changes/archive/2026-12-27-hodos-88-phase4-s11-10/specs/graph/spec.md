## MODIFIED Requirements

### Requirement: A layer adapter emits facts, never judgements
A layer adapter SHALL read its artefacts into nodes and parse diagnostics, never a finding, through the layer's own
parser (`LayerSource`).
The code layer SHALL give a code-symbol node `#code:<name>` at the declaration of each symbol a requirement names (`CodeTree`).
The API layer SHALL give a node `#operation:<METHOD> <path>` per OpenAPI operation, from its method's key to its last
line (`OpenApiLayer`). A `parse-error` SHALL stop the run with exit 2 naming the file (`LayerTree`).
A YAML or JSON layer file repeating a key at one level SHALL be a `parse-error` naming the key (`YamlMappers`); a key
the layer does not read SHALL pass.
#### Scenario: An API description
- **WHEN** an API description declares `GET /orders`
- **THEN** the graph gains one operation node with its span, and no finding
#### Scenario: A path item by reference
- **WHEN** a path item is a `$ref` to a path item under the description's own `components`
- **THEN** the graph gains that item's operations under the referring path, at the reference, and no URL is fetched
#### Scenario: A class a requirement names
- **WHEN** a requirement names `Gate` and a source root declares `Gate` in `src/Gate.java`
- **THEN** the graph holds the code-symbol node `#code:Gate` at its declaration and a resolved `mentions` edge to it
#### Scenario: A description that does not parse
- **WHEN** an API description is not YAML
- **THEN** the run exits 2 naming the file
#### Scenario: A layer file repeating a key
- **WHEN** a layer file repeats a key at one level
- **THEN** the read fails naming the key, and a key the layer does not read still passes
