## MODIFIED Requirements

### Requirement: A layer adapter emits facts, never judgements
An adapter for a layer beside the specification SHALL read one artefact into nodes, edges and parse diagnostics of the graph.
It SHALL report no finding and SHALL read the layer through that layer's own parser or tool, never a reimplementation.
The code layer SHALL give a code-symbol node `#code:<name>` at the declaration of each symbol a requirement names (`CodeTree`).
#### Scenario: An API description
- **WHEN** an API description declares `GET /orders`
- **THEN** the graph gains one operation node with its span, and no finding
#### Scenario: A class a requirement names
- **WHEN** a requirement names `Gate` and a source root declares `Gate` in `src/Gate.java`
- **THEN** the graph holds the code-symbol node `#code:Gate` at its declaration and a resolved `mentions` edge to it
