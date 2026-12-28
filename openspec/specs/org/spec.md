# org Specification

## Purpose

Holds an organization tree: its mounted repositories, architecture model and code facts, the stores generated from them, drafts and the gates over them; read it before changing one.

## Requirements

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

### Requirement: An organization tree is read by the organization profile
A tree whose `hodos.yml`, or the file `--config` names, holds `org` and names no profile SHALL be read by the shipped profile `organization`
(`ConfigurationReader`, `Profiles`). It SHALL read `<layer>/<store>/<capability>/spec.md` and `draft.md` of both layers
as requirements, and a capability's id SHALL carry its store (`CapabilityPurpose`).
#### Scenario: The org key alone
- **WHEN** `hodos.yml` holds `org: {}` and no `profile`
- **THEN** the tree is read by the profile `organization`
#### Scenario: One capability name in two stores
- **WHEN** `business/shop/orders/spec.md` and `business/billing/orders/spec.md` hold one text
- **THEN** the graph holds `shop#capability:orders` and `billing#capability:orders` and no `duplicate-id`

### Requirement: The architecture model is read from its export
The model's workspace JSON SHALL give a node a system, container, component and deployment instance (`WorkspaceLayer`).
A container SHALL be `part-of` its system and keep its technology, group, URL and properties; a component `part-of` its
container. A relationship SHALL be `depends-on` with its description, technology and tags; an instance `runs` its
container. An element named twice or a file that is no JSON SHALL be a `parse-error`.
#### Scenario: A container of a system
- **WHEN** the export holds the system `Shop` with the container `Web`, technology `Angular`, group `Checkout`
- **THEN** the graph holds `#container:Shop/Web` `part-of` `#system:Shop`, with that technology and group
#### Scenario: An instance in an environment
- **WHEN** a deployment node `Pod` of the environment `Live` holds an instance of `Shop/Api`
- **THEN** `#instance:Live/Cluster/Pod/Shop/Api` `runs` `#container:Shop/Api`
#### Scenario: A system named twice
- **WHEN** the export names the system `Shop` twice
- **THEN** one `parse-error` names `Shop` and one node is kept

### Requirement: A DSL workspace is read where no export is committed
A Structurizr DSL workspace SHALL give the nodes its JSON export gives, its spans lines of that export (`DslWorkspace`).
The parser SHALL run with scripts, plugins and HTTP off; a URL include SHALL be refused before parsing, nothing fetched.
#### Scenario: A DSL with an include
- **WHEN** a DSL file includes a second DSL file
- **THEN** its nodes equal those of the workspace's export
#### Scenario: A URL include
- **WHEN** a DSL file includes an `https` URL
- **THEN** reading fails naming the URL and saying hodos fetches nothing

### Requirement: A mount's files are read under its id
A mount's files SHALL be read under its id as a path prefix, beside the tree's own (`MountedTree`). It SHALL leave out
what the mount's gitignore and `org.ignore` leave out, binary files and test sources, and never read a path or link
leaving the mount. A mount naming no directory SHALL fail naming its key, two mounts of one remote naming both.
#### Scenario: A file of a mount
- **WHEN** the mount `web` holds `src/App.java`
- **THEN** the tree reads it as `web/src/App.java`
#### Scenario: A test source
- **WHEN** the mount holds `src/test/java/AppTest.java`
- **THEN** no layer reads its text
#### Scenario: A test source of another stack
- **WHEN** the mount holds `AppTest.php`, `test/Module.php`, `app.test.ts`, `src/integrationTest/X.java` and `src/testFixtures/Y.java`
- **THEN** no layer reads their text
#### Scenario: A missing directory
- **WHEN** `org.mounts.web.path` names `../missing`
- **THEN** reading fails with `key `org.mounts.web.path` names no directory: ../missing`

### Requirement: A repository owns a container and a container is part of a context
A repository SHALL own the container whose URL or `repository` property is its mount's normalised remote, else the one
its `module` names (`Ownership`, `Remote`). A container SHALL be `part-of` the context its group names, else one per
component, else the `org.contexts` glob it matches. A container no mount owns SHALL give no edge and one
`unowned-container` diagnostic (`OrganizationLayer`).
#### Scenario: A container naming a remote
- **WHEN** a container's URL is `https://git.example.org/acme/web.git` and the mount `web` has that remote
- **THEN** `#repository:web` `owns` the container
#### Scenario: A container of a group
- **WHEN** a container's group is `Checkout`
- **THEN** it is `part-of` `#context:checkout`
#### Scenario: A container with no mount
- **WHEN** no mount matches a container
- **THEN** no `owns` edge is added and one `unowned-container` names the container

### Requirement: Code facts come from tree-sitter queries kept as data
A query SHALL be a file under `queries/<stack>/`; one with the header lines `language`, `kind` and `id` gives a node
per match with its span (`QueryLayer`, `QueryFile`), an unknown kind refused naming it. A source that does not parse
SHALL be one `unparsed-source` naming its file and line, the other files still read (`TreeSitterQueries`). One file
SHALL be parsed once and one query run once across layers (`SharedReads`).
#### Scenario: A query naming an unknown kind
- **WHEN** a query file's `kind` header is `gizmo`
- **THEN** loading it fails naming `gizmo`
#### Scenario: A file that does not parse
- **WHEN** `hodos org generate` reads a mount holding a PHP file that does not parse
- **THEN** it prints `unparsed-source: api/src/Bad.php:2 does not parse` and writes the other file's facts
#### Scenario: Two reads of one file
- **WHEN** one source is queried twice
- **THEN** both captures are equal

### Requirement: Java facts come from mapping annotations
A mapping annotation SHALL give an operation, its class prefix joined and a path held by a constant of its file
resolved; another file's constant marks it unresolved (`SpringFacts`). An entity SHALL give its fields with column
and type, named by its package (`JpaFacts`). An enum SHALL be a value set. A listener SHALL give a message naming its
queue, none when another file holds the address.
#### Scenario: A method under a class prefix
- **WHEN** a class mapped to `/orders` holds a `GET` mapping `/{id}`
- **THEN** the graph holds `#operation:spring:GET /orders/{id}`
#### Scenario: One simple name in two packages
- **WHEN** packages `a.b` and `c.d` each declare an entity `Order` with the field `qty`
- **THEN** the graph holds `#entity:jpa:a.b.Order`, `#entity:jpa:c.d.Order` and a field of each

### Requirement: PHP facts come from attributes and route configuration
An entity or document attribute or annotation SHALL give an entity and its fields, named by its namespace
(`DoctrineFacts`). Constants sharing one prefix SHALL be a value set, the values of a persisted field of that name.
A route attribute under a class prefix and a nested route array SHALL give operations, a child joined to its parent, an
included file under its including route; a class constant key marks it unresolved (`PhpRoutes`).
#### Scenario: A child route
- **WHEN** the route `home` holds the child `x/:id`
- **THEN** the graph holds `#operation:php:ANY /home` and `#operation:php:ANY /home/x/:id`
#### Scenario: A constant group
- **WHEN** a class declares `STATUS_OPEN = 'open'`, `STATUS_DONE = 'done'` and `LIMIT = 'x'`
- **THEN** one value set holds `open` and `done`

### Requirement: TypeScript facts come from route arrays
A route array SHALL give a screen a resolved path, a child joined to its parent with its guards, a lazy route leading to
its module's routes and a path held by an imported constant resolved (`AngularFacts`, `ImportedConstants`). A route with
an unresolved path, one only redirecting and one in a test file SHALL give no screen.
#### Scenario: A child route with guards
- **WHEN** the route `orders` guarded by `AuthGuard` holds the child `:id` guarded by `RoleGuard`
- **THEN** the screen `#screen:angular:/orders/:id` carries both guards
#### Scenario: A redirect
- **WHEN** a route holds only `redirectTo: 'home'`
- **THEN** it gives no screen, and the route `home` gives `#screen:angular:/home`

### Requirement: A call to another service is a fact of its request or queue
An HTTP client call SHALL give a fact with its `request`, verb and path, a full URL keeping only its path; a path held
by another file's constant or behind a base URL SHALL be marked unresolved, never guessed (`CallFacts`). A declarative
client SHALL be a request serving nothing. A send SHALL give `publishes`, a listener or handler `listens`, naming the
queue or message.
#### Scenario: A client chain
- **WHEN** code calls `restClient.get().uri("/invoices/{id}", 1)`
- **THEN** one fact holds the request `GET /invoices/{id}`
#### Scenario: A path of another file
- **WHEN** code calls `webClient.post().uri(Other.PATH)`
- **THEN** the fact is unresolved and holds no request

### Requirement: A GraphQL schema is a layer
`layers.graphql` SHALL name schema files read as one schema (`SdlLayer`). A query or mutation field SHALL be an operation
named by its type and field, a type an entity and an enum a value set the `enums` gate compares. A schema that does not
parse SHALL be a `parse-error` naming its file.
#### Scenario: Query fields
- **WHEN** the schema's `Query` declares `orders` and `order`
- **THEN** the graph holds `#operation:Query.orders` and `#operation:Query.order`
#### Scenario: A schema split across files
- **WHEN** two files each extend `Query` with one field
- **THEN** both operations are read

### Requirement: A process model is a layer
`layers.processes` SHALL name BPMN and DMN files, read with external entities refused (`ProcessLayer`). A process SHALL
be an entity, a task, event or gateway a state, a sequence flow a transition, a start event initial and an end event
terminal. A service task SHALL realize the code symbol it names, a class by its simple name. A DMN decision SHALL be an
entity.
#### Scenario: Start and end events
- **WHEN** a process `order` starts at `Placed` and ends at `Closed`
- **THEN** `Placed` is initial and `Closed` terminal
#### Scenario: A service task naming a bean
- **WHEN** a service task's expression names `paymentBean`
- **THEN** `#state:order/pay` `realizes` `#code:paymentBean`

### Requirement: A SCIP index joins repositories and is never run
`layers.scip` SHALL name the indexes a pipeline wrote, each paired with the mount whose folder holds it (`ScipInputs`).
A reference to a global symbol another mount defines SHALL be one `depends-on` between their repositories (`ScipIndex`).
No index SHALL give one notice; an index of another commit SHALL be a `parse-error` naming both. hodos SHALL run no
indexer.
#### Scenario: A reference across mounts
- **WHEN** `web`'s index references a symbol `api`'s index defines
- **THEN** `#repository:web` `depends-on` `#repository:api`
#### Scenario: Another commit
- **WHEN** the index names commit `abc123` and the mount is at `def456`
- **THEN** one `parse-error` names both

### Requirement: Calls between mounts join their containers
A request matching one operation of another mount SHALL be a `depends-on` from the caller's container to the server's,
through `owns` (`Calls`). A GraphQL document SHALL match the schema's field; a published queue a listened one, its
listener `consumes` the publisher. A request matching two operations SHALL be one `ambiguous-call`, a repository owning
two containers one `ambiguous-owner`, each with no edge.
#### Scenario: Two mounts calling over HTTP
- **WHEN** `shop` posts to `/invoices` and `billing` maps `POST /invoices`
- **THEN** the page of `Shop/ShopApi` lists it depending on `Billing/BillingApi`: `POST /invoices`
#### Scenario: A queue
- **WHEN** `shop` sends to `invoices` and `billing` listens on `invoices`
- **THEN** `Billing/BillingApi` consumes `Shop/ShopApi`: `invoices`
#### Scenario: Two operations matching
- **WHEN** `GET /orders/new` matches two operations of another mount
- **THEN** no edge is added and one `ambiguous-call` names the request

### Requirement: Generate writes one store a context and a system
`hodos org generate` SHALL write a business store per context and an infrastructure store per system under `org.out`,
`organization` by default, and a top index over them (`OrgGenerateCommand`, `OrgPages`, `Stores`). A fact SHALL be homed
by its repository, the container it owns and that container's context; another context naming it links to its home.
A fact of no context SHALL be counted in a notice and on no page (`Homes`).
#### Scenario: A model and a mount
- **WHEN** the container `Api` of group `Checkout` is owned by a mount serving `GET /orders`
- **THEN** `business/checkout/general/facts.md` lists `#operation:GET /orders` and the top index links both stores
#### Scenario: No model and no mount
- **WHEN** `hodos.yml` holds no `org.model` and no mount
- **THEN** the command exits 0, writes nothing and says so
#### Scenario: A fact two contexts name
- **WHEN** `#entity:Order` is owned in `checkout` and named in `billing`
- **THEN** it is on one page of `checkout`, and `billing` links to it

### Requirement: A capability is an aggregate within the budgets
A capability SHALL be an aggregate: an entity with the facts naming it, a field `<table>.<column>` with its table
(`CapabilityPlan`, `Aggregates`). An aggregate under a quarter of `page-lines` SHALL join its neighbour while the page
fits; one past it SHALL become numbered capabilities. A store past the flat index cap or the fan-out budget SHALL become
numbered stores, never a second index level. Each budget SHALL be read from its key.
#### Scenario: A capability past its page budget
- **WHEN** a capability's facts name `Order` and `Invoice` and pass `page-lines`
- **THEN** it becomes `invoice` and `order`
#### Scenario: A store past the fan-out budget
- **WHEN** a store's capabilities pass `navigability.fan-out`
- **THEN** it becomes `checkout`, `checkout-2` and `checkout-3`

### Requirement: A generated page holds facts and no invented requirement
A fact page SHALL hold a table a fact kind, a row a fact: id, name, source path, summary, sorted by id, cut at
`node-chars` keeping its id (`FactPage`). A capability spec SHALL be an OpenSpec skeleton, its Purpose the model's
description or a marker, and no requirement (`CapabilitySpec`). A store index and the top index SHALL link every page
once, a top index past the fan-out giving a notice (`StoreIndex`, `TopIndex`).
#### Scenario: Three facts
- **WHEN** a capability holds `#operation:Place`, `#entity:Order` and `#operation:Cancel`
- **THEN** its fact page holds the tables `Entity` and `Operation`, `#operation:Cancel` before `#operation:Place`
#### Scenario: No written Purpose
- **WHEN** no entity of a capability carries a description
- **THEN** its spec's Purpose is the marker and it holds no requirement

### Requirement: A generated page is marked and never overwrites a person's
A generated page's first line SHALL name the generator and the fingerprint of its sources (`Page`, `Fingerprint`).
Generating twice SHALL write equal bytes (`OrgFolder`). A file without that line SHALL never be written; a generated
page no fact holds any more SHALL be removed with its empty folder; a page leaving `org.out` SHALL be refused.
#### Scenario: Written intent beside a generated page
- **WHEN** `business/a/x/spec.md` holds no generator line and the render holds it
- **THEN** it is kept unchanged and `facts.md` beside it is written
#### Scenario: A page no fact holds
- **WHEN** a render no longer holds `a/old/facts.md`
- **THEN** it is removed and reported removed

### Requirement: A committed generated page equals its render
`hodos check generated` SHALL report `generated-stale` for a page whose fact changed, gone or uncommitted, naming the
fact, and `generated-edited` for a page whose text differs from the render of its unchanged sources (`GeneratedGate`).
A page without the generator line SHALL never be compared. A tree with no organization SHALL give one notice.
#### Scenario: A fact gone from the code
- **WHEN** the code no longer serves `#operation:Cancel` and its fact page still lists it
- **THEN** the finding is `generated-stale` naming `#operation:Cancel` and `hodos org generate`
#### Scenario: A hand-edited page
- **WHEN** a generated page's text was edited and its sources are unchanged
- **THEN** the finding is `generated-edited` on that page

### Requirement: The model and the mounts correspond
`hodos check correspondence` SHALL report a container holding code that no mount owns, a mount no container owns
without a `reason`, an instance running no container and a context owning none (`CorrespondenceGate`). A data store
container SHALL need no mount. A tree with no model SHALL give one notice and no finding.
#### Scenario: A container with no mount
- **WHEN** the container `Shop/Web` holds code and no mount owns it
- **THEN** the finding is `container `Shop/Web` holds code, and no mount owns it`
#### Scenario: A mount kept on purpose
- **WHEN** no container owns the mount `legacy` and its row gives a `reason`
- **THEN** nothing is reported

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

### Requirement: A drafted requirement cites the facts it rests on
`hodos check evidence` SHALL report a requirement still under the draft marker, a drafted one citing no fact and one
citing a fact no layer holds (`EvidenceGate`, `DraftMarkers`). A requirement never drafted SHALL be left alone.
#### Scenario: An unaccepted draft
- **WHEN** a requirement still carries the draft marker
- **THEN** the finding asks to accept it with `hodos org accept` or delete it
#### Scenario: A removed fact
- **WHEN** an accepted requirement cites `#operation:Gone` and no layer holds it
- **THEN** the finding names `#operation:Gone`

### Requirement: A requirement sentence is linted against the EARS patterns
`hodos check patterns` SHALL read a requirement's first sentence and report, as advisory, one with no `shall`, `must`,
`should` or `may`, or one opening with `when`, `while`, `if` or `where` and holding no comma (`PatternsGate`). Named in
`gating`, its findings gate. The lint is unmeasured.
#### Scenario: A sentence with no shall
- **WHEN** a requirement opens `The system keeps the orders.`
- **THEN** one advisory finding says it matches no EARS pattern

### Requirement: A model drafts requirements and the gates refuse what they would report
`hodos org draft <capability>` SHALL ask the model for requirements from the fact page, descriptions, test names and
glossary, under a token cap (`OrgDraftCommand`, `DraftRequest`). A requirement a gate reports SHALL be refused naming the
gate, through the real gates (`Drafts`, `DraftChecks`); the rest go to `draft.md` under the marker. A private tree SHALL
take no hosted driver; a fact page listing a fact the tree lacks SHALL be refused.
#### Scenario: A line citing a missing fact
- **WHEN** a drafted requirement cites `#operation:GET /nowhere`
- **THEN** it is refused naming `evidence`, and the others are kept
#### Scenario: A private tree
- **WHEN** `corpus.private` is true and the model's driver is hosted
- **THEN** the command fails naming `corpus.private`, and nothing is written beside the fact page
#### Scenario: A stale fact page
- **WHEN** the fact page lists `#field:doctrine:order.total` and the tree no longer holds it
- **THEN** the command fails naming that fact and `hodos org generate`

### Requirement: A redraft keeps the accepted requirements
A second `hodos org draft` SHALL keep every block of `draft.md` without the marker and replace only the marked drafts
(`Drafts.Result`).
#### Scenario: A redraft after an accept
- **WHEN** a capability is drafted, one requirement accepted, and the capability drafted again
- **THEN** the accepted requirement's `Specifies:` line stays and only the marked drafts are replaced

### Requirement: Accepting a draft stamps its links
`hodos org accept <requirement>` SHALL remove the draft marker and write its cited facts as a `Specifies:` line, each as
its layer names it, giving one `specifies` edge a fact (`OrgAcceptCommand`, `Acceptance`). A requirement without the
marker SHALL not be accepted.
#### Scenario: Accept
- **WHEN** the drafted `List` cites `op:get-orders` and is accepted
- **THEN** `draft.md` holds `Specifies: `op:get-orders`` and no marker for it
#### Scenario: An accepted field
- **WHEN** an accepted requirement cites the schema field `invoice.number`
- **THEN** its line holds `invoice.number`, the name the field layer gives

### Requirement: Coverage scores the facts against a written specification
`hodos org coverage <gold>` SHALL read a TSV of `id`, `class` and `facts` (`OrgGold`) and print section coverage and
row coverage a class (`OrgCoverage`, `OrgCoverageCommand`). An as-is row SHALL be covered when every fact is generated;
an intent row SHALL leave the denominator; a to-be row SHALL be counted apart. `--private` SHALL print totals only. An
unknown class or a repeated id SHALL fail naming the line.
#### Scenario: One row missed
- **WHEN** two as-is rows name `GET /orders`, which the tree holds, and `GET /payments`, which it lacks
- **THEN** it prints `as-is: 1 of 2 rows covered` and `missed: s2#paid`; with `--private`, no row id
#### Scenario: An intent row
- **WHEN** the gold holds an intent row
- **THEN** it prints `intent: 1 rows, outside the denominator`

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
- **WHEN** the layers `schema` and `jpa` of the mount `shop` both read `orders.total`
- **THEN** the page lists `#field:jpa:shop/orders.total` and `#field:schema:orders.total`

### Requirement: A drafted requirement names only what it cites
`hodos org draft` SHALL refuse, naming the gate `citation`, a requirement whose body names in backticks an identifier that no
fact it cites equals or ends with after a colon, a dot or a slash. The refused text SHALL not reach the gates (`Citations`, `Drafts`).
#### Scenario: An invented operation
- **WHEN** a body names `DELETE /orders` and cites only `#operation:GET /orders`
- **THEN** it is refused by `citation` naming `DELETE /orders`, and the page the gates judge lacks it
#### Scenario: An entity named by its last segment
- **WHEN** a body names `Order` and cites `#entity:jpa:com.acme.Order`
- **THEN** it is not refused, and a body naming `Refund` with that cite alone is

### Requirement: A code fact id carries its mount
A fact read from a mount's code SHALL carry the mount id after its layer, so two mounts never give one id (`MountedLayer`).
A word SHALL name the fact whole or with the mount as a prefix; a request matching an operation of two mounts SHALL stay one
`ambiguous-call`.
#### Scenario: Two mounts serving one path
- **WHEN** the mounts `shop` and `billing` both serve `GET /health`
- **THEN** the pages list `#operation:spring:billing/GET /health` and `#operation:spring:shop/GET /health`, and no `duplicate-id`
#### Scenario: A request matching both
- **WHEN** a third mount sends `GET /health`
- **THEN** no edge is added and one `ambiguous-call` names the request
