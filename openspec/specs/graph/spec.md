# graph Specification

## Purpose
Holds the one typed graph every gate and verb reads: kinds, canonical ids, spans, scopes and name resolution; read it before changing one.

## Requirements

### Requirement: The node kinds are closed
A node SHALL be a document, section, capability, requirement, scenario, change, decision, rule, term, code symbol, test, entity,
field, state, transition, operation, message, screen, UI state, copy key, component, system, container, instance,
repository or context ([0008](../../../docs/decisions/0008-one-typed-graph-built-by-format-profiles.md)).
A fragment holding another kind SHALL be refused, naming the kind and its source (`NodeKind`).
#### Scenario: A node kind nobody declared
- **WHEN** a fragment holds a node of kind `question`
- **THEN** the build fails naming `question` and the fragment's source
#### Scenario: A system of the architecture model
- **WHEN** a fragment holds a node of kind `system`
- **THEN** the graph holds it

### Requirement: The edge kinds are closed
An edge SHALL be one of links, mentions, defines, governs, tests, supersedes, specifies, realizes, persists, exposes, emits,
consumes, renders, depends-on, part-of, runs and owns. A fragment holding another kind SHALL be refused, naming the kind and
its source (`EdgeKind`).
#### Scenario: An edge kind nobody declared
- **WHEN** a fragment holds an edge of kind `blocks`
- **THEN** the build fails naming `blocks` and the fragment's source
#### Scenario: A repository owning a container
- **WHEN** a fragment holds an edge of kind `owns`
- **THEN** the graph holds it

### Requirement: A node has one canonical id and a source span
Every node SHALL carry a canonical id, its kind, its layer, the span of its source: file, first and last line, and the fields
its rule read, sorted by name (`Node`).
A canonical id SHALL be built from the node's scope and its declared id or title slug, never from its position (`CanonicalId`).
Two nodes with one canonical id SHALL give one `duplicate-id` diagnostic naming both sources (`GraphBuilder`).
#### Scenario: A requirement moves inside its file
- **WHEN** a requirement is moved below another one and nothing else changes
- **THEN** its canonical id is unchanged
#### Scenario: Two requirements with one slug
- **WHEN** one capability holds two requirements titled `A link reaches a file`
- **THEN** one `duplicate-id` diagnostic names both spans

### Requirement: A file is parsed to a neutral document tree
A Markdown file SHALL be parsed to blocks, front matter, headings, tables, rows, cells, list items, fenced blocks and inline text,
each with its span (`DocumentTreeBuilder`).
The tree SHALL name no format; a first-line comment SHALL be kept as the file's header (`DocumentTree`).
#### Scenario: A header, a numbered heading and a table
- **WHEN** a file starts with a comment line, then `## 2. Orders` and a pipe table of two rows
- **THEN** the tree holds the header, one heading and two rows of cells, each with its line
#### Scenario: Front matter
- **WHEN** a file opens with YAML front matter holding `id: D4` and a list `tags`
- **THEN** the tree's first block is the front matter holding each key with its values and its lines
#### Scenario: A cell with inline code and a link
- **WHEN** a table cell holds `` `PUT /orders` `` and `[the rule](rules.md#r3)`
- **THEN** the cell holds one code node and one link node with its destination, each with the row's line
#### Scenario: A table inside a fenced block
- **WHEN** a fenced block holds a header row, a delimiter row and a body row
- **THEN** the tree holds one fenced block with its lines and no table
#### Scenario: A list item on two lines
- **WHEN** a list item's text continues on a second line
- **THEN** the tree holds one list item spanning both lines

### Requirement: Every edge is derived and names its source
An edge SHALL come from a link, an id in the text, a declared field or a layer adapter, and SHALL record the rule or adapter
deriving it, its span and its text. hodos SHALL NOT read or keep a hand-written record of links.
#### Scenario: A bare id in prose
- **WHEN** a requirement's text holds `see R7` and a mention rule matches `R7`
- **THEN** the graph holds one `mentions` edge from the requirement with that span and that rule's name

### Requirement: Names resolve on a scope graph
A reference SHALL resolve to the declarations visible from its scope: its own scope first, then an imported one, then each parent
(`Resolver`).
A qualified reference SHALL resolve its qualifier first, then the name inside that scope, among the declarations whose reach holds
the reference's scope (`ScopeGraph`).
#### Scenario: Two folders declare the same section number
- **WHEN** folders `billing` and `shipping` each declare section 7 and a page of `billing` mentions `§7`
- **THEN** the mention binds to `billing`'s section 7 and no finding is raised
#### Scenario: A qualified section
- **WHEN** a page of `billing` mentions `Shipping §7` and `Shipping` is the alias of folder `shipping`
- **THEN** the mention binds to `shipping`'s section 7
#### Scenario: A qualified name outside its reach
- **WHEN** a page of `billing` mentions `Shipping parcel` and the term `parcel` reaches only `shipping`
- **THEN** the mention is a `dangling-reference`

### Requirement: An ambiguous or dangling reference is a finding, never a choice
A reference seeing more than one declaration at the same distance SHALL be one `ambiguous-reference` listing every one.
A reference seeing none SHALL be one `dangling-reference`, its edge kept unresolved. hodos SHALL NOT pick a target (`Resolution`).
#### Scenario: Two visible declarations
- **WHEN** a corpus-wide id `D4` is declared in two files
- **THEN** each mention of `D4` is one `ambiguous-reference` naming both files
#### Scenario: No declaration
- **WHEN** a page mentions `R99` and nothing declares it
- **THEN** the graph holds an unresolved edge and one `dangling-reference`

### Requirement: A private scope hides its ids
An id declared in a scope that does not export SHALL be visible only inside that scope (`ScopeGraph`).
#### Scenario: A local id mentioned from outside
- **WHEN** a change file declares the local id `T3` and another file mentions `T3`
- **THEN** that mention is a `dangling-reference`
#### Scenario: A private file seen from its folder
- **WHEN** a private file scope declares `T3` in a namespace reaching its folder
- **THEN** `T3` is not visible from the folder
#### Scenario: A private file's id qualified from outside
- **WHEN** a page of the folder mentions `T3` qualified by the private file's alias
- **THEN** the mention is a `dangling-reference`

### Requirement: A layer adapter emits facts, never judgements
A layer adapter SHALL read its artefacts into nodes and parse diagnostics, never a finding, through the layer's own
parser (`LayerSource`).
The code layer SHALL give a code-symbol node `#code:<name>` at the declaration of each symbol a requirement names (`CodeTree`).
The API layer SHALL give a node `#operation:<METHOD> <path>` per OpenAPI operation, from its method's key to its last
line (`OpenApiLayer`). A `parse-error` SHALL stop the run with exit 2 naming the file (`LayerTree`).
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

### Requirement: A layer file repeating a key is a parse error
A YAML or JSON layer file repeating a key at one level SHALL be a `parse-error` naming the key (`YamlMappers`); a key
the layer does not read SHALL pass.
#### Scenario: A layer file repeating a key
- **WHEN** a layer file repeats a key at one level
- **THEN** the read fails naming the key, and a key the layer does not read still passes

### Requirement: The same tree gives the same graph
The graph SHALL hold its nodes sorted by canonical id and its edges by source, kind, target and span (`Graph`).
#### Scenario: Built twice
- **WHEN** the graph is built twice over an unchanged tree
- **THEN** both builds are equal, node for node and edge for edge

### Requirement: Columns and entity fields are nodes
Columns, entity fields and API properties SHALL be nodes (`SqlLayer`, `EntityLayer`, `SchemaFields`).
Each id SHALL be `#field:<layer>:<table>.<column>`, migrations applied in version order, with its `type` family,
`nullable` and the `values` its layer lists (`FieldFact`).
An entity's table and a field's column, annotated or not, SHALL map as Spring Boot's default physical naming does:
snake_case, lower case, a quoted name as written (`PhysicalNames`).
#### Scenario: Migrations in version order
- **WHEN** `V2__notes.sql` adds `orders.note` `NOT NULL` and `V10__notes.sql` drops its `NOT NULL`
- **THEN** the graph holds `#field:schema:orders.note` nullable, at its line in `V2__notes.sql`
#### Scenario: A column holding a value set
- **WHEN** a migration declares `status ENUM('open', 'paid')`
- **THEN** the graph holds `#field:schema:orders.status` as text with the values `open` and `paid`
#### Scenario: A column an annotation names in camel case
- **WHEN** an entity `OrderLine` declares `@Column(name = "skuCode")`
- **THEN** the graph holds `#field:entity:order_line.sku_code`
