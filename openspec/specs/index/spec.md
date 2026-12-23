# index Specification

## Purpose
Holds the compiled flat index and the four read-only verbs over it, on the command line and as an MCP server; read it before changing one.

## Requirements

### Requirement: The index is compiled from the graph and is byte-identical on rebuild
`hodos index` SHALL write `.hodos/index.json`: nodes, edges and meta, sorted (`IndexCompiler`, `IndexFile`)
([0009](../../../docs/decisions/0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md)).
Meta SHALL hold the schema version, the profile and hodos's version and each source's hash, and no time, host or outer path.
A verb SHALL answer from the stored index while meta matches, else rebuild it; `hodos index` always compiles (`FreshIndex`).
#### Scenario: Built twice
- **WHEN** `hodos index` runs twice over an unchanged tree
- **THEN** both files are equal byte for byte
#### Scenario: Another working directory
- **WHEN** the same tree is indexed under another working directory
- **THEN** the file is the same
#### Scenario: A source changed
- **WHEN** a spec file changes after the index was written and a verb runs
- **THEN** the verb answers from a rebuilt index

### Requirement: The flat index is one line per requirement
The flat index SHALL hold one line per requirement, sorted by canonical id: the id, a space and its summary, on one level with no
nested page (`FlatIndex`). `hodos index` SHALL print it, and SHALL fail naming the measured size and the cap when it passes its
token cap, `caps.flat-index-tokens`, 8000 by default. A token SHALL count four characters, rounded up (unmeasured).
`./gradlew gate` SHALL index hodos's own specs (`indexOwn`).
#### Scenario: Three requirements
- **WHEN** the tree holds three requirements
- **THEN** the flat index holds three lines, each an id and a summary
#### Scenario: An index past its cap
- **WHEN** the cap is 8000 tokens and the flat index measures 9400
- **THEN** `hodos index` exits 1 naming 9400 and 8000
#### Scenario: A requirement added
- **WHEN** a requirement is added
- **THEN** only its line is new in the flat index

### Requirement: A summary is extracted, never generated
A summary SHALL be the first sentence of a requirement's own text holding `SHALL` or `MUST`, prefixed by its capability
(`Summary`); a full stop in backticks ends no sentence. It SHALL be cut on a word border at `caps.summary-chars`, default 200
(unmeasured). With no such sentence, or a first word past the cap, it SHALL be the title, prefixed the same. Building it SHALL call no model.
#### Scenario: A requirement with a SHALL sentence
- **WHEN** a requirement of `check` starts `A gate SHALL read only the tree it is given.`
- **THEN** its summary is `check: A gate SHALL read only the tree it is given.`
#### Scenario: A sentence past the cap
- **WHEN** the cap is 20 and the sentence is `A gate SHALL read only the tree it is given.`
- **THEN** the summary is `check: A gate SHALL read`
#### Scenario: No normative sentence
- **WHEN** a requirement of `check` titled `A gate reads its tree` holds no `SHALL` or `MUST`
- **THEN** its summary is `check: A gate reads its tree`

### Requirement: Search ranks by BM25 over the node's fields
`hodos search <query>` SHALL rank nodes by BM25 over title, summary, body and code anchors, each field with its weight, and SHALL
break a tie by canonical id. `--kind` SHALL limit the result to one node kind.
#### Scenario: A word of one title
- **WHEN** the query is `anchor` and one requirement's title holds it while others hold it only in their body
- **THEN** that requirement ranks first
#### Scenario: Nothing matches
- **WHEN** no node holds any query term
- **THEN** the result is empty and the exit code is 0

### Requirement: A synonym expands a query, never an id
A query term that is an alias of a term node SHALL also match that term's canonical name.
An alias SHALL NOT be accepted where an id is expected.
#### Scenario: A query by alias
- **WHEN** `basket` is an alias of the term `cart` and the query is `basket`
- **THEN** the result equals the result of the query `cart`

### Requirement: Open returns one node verbatim
`hodos open <id>` SHALL return the node's own source text, for a requirement its scenarios with it, and nothing else.
An id no node carries SHALL exit 2 naming it.
#### Scenario: A requirement
- **WHEN** `open` is given a requirement's canonical id
- **THEN** the answer is that requirement and its scenarios as written, with no other requirement's text
#### Scenario: An unknown id
- **WHEN** `open` is given `check/no-such-requirement`
- **THEN** the exit code is 2 and standard error names the id

### Requirement: Neighbours follow typed edges
`hodos neighbours <id>` SHALL list the nodes one edge away, each with its edge kind and direction, sorted by kind then id.
`--edge` SHALL limit the list to one edge kind.
#### Scenario: What a decision governs
- **WHEN** `neighbours D7 --edge governs` runs and `D7` governs two requirements
- **THEN** the answer lists those two requirements and nothing else

### Requirement: Route names the capabilities a task touches
`hodos route <task>` SHALL rank capabilities by the `governs` globs matching a path the task names, then by search over its words.
#### Scenario: A task naming a path
- **WHEN** the task names `check/src/main/java/dev/hodos/check/LinksGate.java` and `check` governs `check/**`
- **THEN** `check` is the first capability of the answer

### Requirement: Every answer stays under its token cap
Each verb SHALL cut its answer at its token cap, a configuration key with a default, and end it with a continuation id.
Asking with that id SHALL return the rest, and the parts together SHALL equal the uncut answer.
#### Scenario: A long result
- **WHEN** a search result measures 5200 tokens and the cap is 2000
- **THEN** the answer holds at most 2000 tokens and one continuation id
#### Scenario: The rest
- **WHEN** the continuation id is asked until none is returned
- **THEN** the parts joined equal the uncut result

### Requirement: The MCP server serves the same four verbs
`hodos mcp` SHALL serve `route`, `search`, `open` and `neighbours` as read-only tools of the MCP revision 2026-07-28, stateless and
listed in that fixed order. A tool's result SHALL equal the command's for the same arguments.
#### Scenario: Discovery
- **WHEN** a client sends `server/discover`
- **THEN** the answer lists four tools in the order `route`, `search`, `open`, `neighbours`
#### Scenario: A tool and its command
- **WHEN** the tool `open` and the command `hodos open` get the same id
- **THEN** both return the same text

### Requirement: The flat index is exported as llms.txt
`hodos export llms-txt` SHALL print the flat index in the llms.txt shape: a title, a summary line and one section holding a
link line per requirement (`LlmsTxt`), from an index as fresh as a verb's.
#### Scenario: An export
- **WHEN** the tree holds three requirements
- **THEN** the output holds three link lines, each a requirement's title, its path with its anchor and its summary
#### Scenario: Exported twice
- **WHEN** the export runs twice
- **THEN** both outputs are equal

### Requirement: Dense search is a seam that is off by default
Search SHALL call an embedding model only when the configuration names one, through the model port, and the index SHALL then
hold the vectors beside the model's name and each source hash.
#### Scenario: No model configured
- **WHEN** the configuration names no embedding model
- **THEN** `hodos index` and `hodos search` call no model and no host

### Requirement: A generated summary is served only while it is fresh
A summary a model wrote SHALL be stored with its source's hash and served only while that hash is the source's; otherwise the
extracted one SHALL be served.
#### Scenario: The requirement changed
- **WHEN** a requirement's text changes after its summary was generated
- **THEN** the flat index holds its extracted summary
