# index Specification

## Purpose
Holds the compiled flat index and the four read-only verbs over it, on the command line and as an MCP server; read it before changing one.

## Requirements

### Requirement: The index is compiled from the graph and is byte-identical on rebuild
`hodos index` SHALL write `.hodos/index.json`: nodes, edges, terms, postings, routes and meta, sorted (`IndexCompiler`, `IndexFile`)
([0009](../../../docs/decisions/0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md)), by rename.
Meta SHALL hold the schema, the tool key, the profile and hodos's version and each source's hash, and no time, host or outer path.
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

### Requirement: A changed profile makes the index stale
The index meta SHALL hold the hash of the profile's text, the tree's own profile before the built-in one of its name
(`IndexMeta`, `Profiles`), so a verb rebuilds the index after the profile changed.
Its tool key SHALL be the digest of hodos's classes, resources and runtime jars' names the build writes (`ClassesDigest`) and
the Java feature version (`ToolKey`), `development` with no digest, so another hodos build's index is rebuilt too.
#### Scenario: The profile changed
- **WHEN** the profile's text changes after the index was written and a verb runs
- **THEN** the verb answers from a rebuilt index
#### Scenario: Written by another build
- **WHEN** another hodos build wrote the index and a verb runs
- **THEN** the verb answers from a rebuilt index

### Requirement: The flat index is one line per requirement
The flat index SHALL hold one line per requirement, sorted by canonical id: the id, a space and its summary, on one level with no
nested page (`FlatIndex`). `hodos index` SHALL print it, and SHALL fail naming the measured size and the cap when it passes its
token cap, `caps.flat-index-tokens`, 8000 by default. A token SHALL count four characters, rounded up (unmeasured).
`./gradlew gate` SHALL index hodos's own tree (`indexOwn`).
#### Scenario: Three requirements
- **WHEN** the tree holds three requirements
- **THEN** the flat index holds three lines, each an id and a summary
#### Scenario: An index past its cap
- **WHEN** the cap is 8000 tokens and the flat index measures 9400
- **THEN** `hodos index` exits 1 naming 9400 and 8000
#### Scenario: A requirement added
- **WHEN** a requirement is added
- **THEN** only its line is new in the flat index

### Requirement: A file the profile ignores gives no index line
A file the profile's ignore selectors match SHALL give no typed node, so no line of the flat index. The built-in profile SHALL
ignore `**/profiles/*/fixtures/**`, a profile's fixtures, which are no spec of the tree holding them.
#### Scenario: A profile's fixture
- **WHEN** the tree holds a spec under `profiles/openspec/fixtures/`
- **THEN** the flat index holds no line of it

### Requirement: A summary is extracted, never generated
A summary SHALL be the first sentence of a requirement's own text holding `SHALL` or `MUST`, prefixed by its capability
(`Summary`); a full stop in backticks ends no sentence. It SHALL be cut on a word border at `caps.summary-chars`, default 200
(unmeasured). With no such sentence, or a first word past the cap, it SHALL be the title, prefixed the same; an empty capability
gives no prefix. Building it SHALL call no model.
#### Scenario: A requirement with a SHALL sentence
- **WHEN** a requirement of `check` starts `A gate SHALL read only the tree it is given.`
- **THEN** its summary is `check: A gate SHALL read only the tree it is given.`
#### Scenario: A sentence past the cap
- **WHEN** the cap is 20 and the sentence is `A gate SHALL read only the tree it is given.`
- **THEN** the summary is `check: A gate SHALL read`
#### Scenario: No normative sentence
- **WHEN** a requirement of `check` titled `A gate reads its tree` holds no `SHALL` or `MUST`
- **THEN** its summary is `check: A gate reads its tree`

### Requirement: A cut summary keeps code spans and links whole
A summary SHALL be cut only between words, a code span or a link's text being one word (`Prose`, `NodeProse`).
#### Scenario: A cut at a link
- **WHEN** the cap is 30 and the sentence is `A gate SHALL read`, a code span of four characters and a link `only the tree`
- **THEN** the summary ends after the code span, before the link

### Requirement: A profile may name a node's summary
A node whose profile builds a `summary` field SHALL take that field, cut the same, as its summary; a requirement's is prefixed by
its capability (`IndexCompiler`).
#### Scenario: A summary field
- **WHEN** the profile gives a requirement of `check` the `summary` field `Gates read one tree.`
- **THEN** its summary is `check: Gates read one tree.`

### Requirement: Search ranks by BM25 over the node's fields
`hodos search <query>` SHALL rank nodes by BM25 over title, summary, own text and code anchors
(`Postings`, `Bm25`, `Search`, `SearchCommand`). It SHALL read the postings of the compiled index and use Lucene's
defaults k1 1.2 and b 0.75 and the field weights title 3, summary 2, code anchors 2, own text 1 (unmeasured). A tie SHALL break by canonical id. `--kind` SHALL limit the result to one node kind.
#### Scenario: A word of one title
- **WHEN** the query is `anchor` and one requirement's title holds it while others hold it only in their body
- **THEN** that requirement ranks first
#### Scenario: One kind
- **WHEN** `--kind decision` is given
- **THEN** the result holds decisions only
#### Scenario: Equal scores
- **WHEN** two nodes score equally
- **THEN** they are ordered by canonical id
#### Scenario: Nothing matches
- **WHEN** no node holds any query term
- **THEN** the result is empty and the exit code is 0

### Requirement: A search word is a run of letters or digits
A word SHALL be lower case under the root locale, split on what is no letter or digit (`Words`). A node's own text SHALL leave out
the lines of the nodes inside it. Each result line SHALL hold the id, the kind and the summary, else the title.
#### Scenario: A requirement and its scenario
- **WHEN** a word stands only in a requirement's scenario
- **THEN** the scenario holds it and the requirement does not

### Requirement: A synonym expands a query, never an id
The compiled index SHALL hold each term node with its name, its aliases, its `aliases` field split on commas, and its id
(`IndexCompiler`, `IndexTerm`). A query holding a term's name or one of its aliases SHALL also search the name and every alias
(`Synonyms`). An alias SHALL NOT be accepted where an id is expected; the refusal SHALL name the term it
aliases (`Lookup`).
#### Scenario: A query by alias
- **WHEN** `basket` is an alias of the term `cart` and the query is `basket`
- **THEN** the result equals the result of the query `cart`
#### Scenario: An alias as an id
- **WHEN** `open` is given `basket`, an alias of the term `cart`
- **THEN** the exit code is 2 and standard error names `basket`

### Requirement: Open returns one node verbatim
`hodos open <id>` SHALL return the node's own source lines by its span as written, for a requirement its scenarios with it,
trailing blank lines dropped, and nothing else (`Open`, `OpenCommand`). An id no node carries SHALL exit 2 naming it (`Lookup`).
#### Scenario: A requirement
- **WHEN** `open` is given a requirement's canonical id
- **THEN** the answer is that requirement and its scenarios as written, with no other requirement's text
#### Scenario: An unknown id
- **WHEN** `open` is given `check#requirement:no-such-requirement`
- **THEN** the exit code is 2 and standard error names the id

### Requirement: Neighbours follow typed edges
`hodos neighbours <id>` SHALL list the nodes one edge away, sorted by kind then id, a line each of the edge kind, the direction,
`out` or `in`, and the node's id (`Neighbours`, `NeighboursCommand`). An edge whose other end is no node SHALL be left out. `--edge`
SHALL limit the list to one edge kind, in both directions. An id no node carries SHALL exit 2 naming it.
#### Scenario: What a decision governs
- **WHEN** `neighbours D7 --edge governs` runs and `D7` governs two requirements
- **THEN** the answer lists those two requirements and nothing else
#### Scenario: Both directions
- **WHEN** `neighbours D7 --edge mentions` runs, `D7` mentions `R1` and `R2` mentions `D7`
- **THEN** the answer is `mentions out R1` and `mentions in R2`

### Requirement: Route names the capabilities a task touches
`hodos route <task>` SHALL rank capabilities by the `governs` globs matching a path the task names, then by search over its words
(`Routes`, `RouteCommand`): a capability scores the best BM25 score of a node in its file. A line SHALL hold the id and `governs`
with the glob, or `search`. The answer SHALL hold at most `caps.route-capabilities` capabilities, 5 by default (unmeasured;
a nav experiment settles it). A route SHALL be a `governs` edge from a capability to a glob (`IndexCompiler`).
#### Scenario: A task naming a path
- **WHEN** the task names `check/src/main/java/dev/hodos/check/LinksGate.java` and `check` governs `check/**`
- **THEN** `check` is the first capability of the answer
#### Scenario: A task naming no path
- **WHEN** the task names no path
- **THEN** the capabilities are ranked by search over its words
#### Scenario: Nothing matches
- **WHEN** no glob matches and no node holds a word of the task
- **THEN** the answer is empty and the exit code is 0
#### Scenario: Seven capabilities match
- **WHEN** seven capabilities score for a task and `caps.route-capabilities` is 5
- **THEN** the answer lists the five ranked first

### Requirement: Every answer stays under its token cap
Each verb SHALL cut its answer at its token cap, `caps.<verb>-tokens`, 2000 by default (unmeasured) (`Capped`). The cut
falls on a line border, inside a line only when that line alone passes the cap.
A cut answer SHALL end with a blank line and `continuation: <id>`.
Asking with `--continue <id>` SHALL return the rest, and the parts together SHALL equal the uncut answer.
A cap SHALL be a positive integer; zero or less SHALL exit 2 naming its key (`ConfigurationReader`).
#### Scenario: A long result
- **WHEN** a search result measures 5200 tokens and the cap is 2000
- **THEN** the answer holds at most 2000 tokens and one continuation id
#### Scenario: The rest
- **WHEN** the continuation id is asked until none is returned
- **THEN** the parts joined equal the uncut result
#### Scenario: A cap of zero
- **WHEN** `caps.route-tokens` is 0
- **THEN** a verb exits 2 naming `caps.route-tokens`

### Requirement: A continuation id holds its whole question
A continuation id SHALL encode the verb, its arguments, the offset and the index's hash, so no state is kept between calls
(`Continuation`). An id asked after the index changed, or of another verb, SHALL exit 2 saying so and print no part (`Verbs`).
#### Scenario: The index changed
- **WHEN** a continuation id is asked after the index changed
- **THEN** the answer says the index changed and names no partial result

### Requirement: The MCP server serves the same four verbs
`hodos mcp` SHALL serve `route`, `search`, `open` and `neighbours` as read-only tools of the MCP revision 2026-07-28, stateless,
one JSON-RPC message per line, listed in that order (`Verb`, `ToolServer`, `Tools`, `McpCommand`). A tool's result SHALL equal the
command's for the same arguments (`Verbs`); a refusal SHALL be a tool error naming it, an unlisted tool the protocol's error.
#### Scenario: Discovery
- **WHEN** a client sends `server/discover`, then `tools/list`
- **THEN** discovery names the tools capability and the list holds four tools in the order `route`, `search`, `open`, `neighbours`
#### Scenario: A tool and its command
- **WHEN** the tool `open` and the command `hodos open` get the same id
- **THEN** both return the same text
#### Scenario: A result past the cap
- **WHEN** a tool's result passes its verb's cap
- **THEN** it is cut and carries a continuation id
#### Scenario: A tool the server does not list
- **WHEN** a client calls the tool `export`
- **THEN** the answer is the protocol's invalid-params error naming `export`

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
Search SHALL call an embedding model only when the key `embedding` names one (`Embedder`, `EmbeddingModel`). It
SHALL keep each node's vector beside the model's name and its text's hash (`Vectors`, `VectorsFile`), and fuse BM25
with the cosine ranking of the `caps.dense-nodes` nearest nodes by reciprocal rank, constant 60 (`Dense`, `Hybrid`,
both unmeasured). The bench's arm `hybrid` alone SHALL search so (`ArmTools`).
#### Scenario: No model configured
- **WHEN** the configuration names no embedding model
- **THEN** `hodos index` and `hodos search` call no model and no host
#### Scenario: A source changed
- **WHEN** one node's text changes and the vectors are refreshed
- **THEN** only its vector is recomputed
#### Scenario: Vectors of different lengths
- **WHEN** the query's vector and a node's differ in length
- **THEN** search is refused naming both lengths

### Requirement: A generated summary is served only while it is fresh
A summary a model wrote SHALL be stored with its source's hash and served only while that hash is the source's
(`GeneratedSummary`, `Summaries`, read from `.hodos/summaries.json` by `SummariesFile`); otherwise the extracted one
SHALL be served.
#### Scenario: The requirement changed
- **WHEN** a requirement's text changes after its summary was generated
- **THEN** the flat index holds its extracted summary
#### Scenario: No generated summary
- **WHEN** no summary was generated
- **THEN** the flat index holds the extracted summaries alone

### Requirement: The index reads the code facts hodos check reads
The index SHALL be compiled from the graph a check run reads, code-symbol nodes and `governs` edges included (`CodeTree`,
`Indexing`), so a verb reaches the code a requirement names. A `governs` key naming no capability SHALL exit 2, as in `hodos check`.
Meta SHALL hash each Java file of the source roots too (`ConfigurationAssembly`, `JavaSymbols`), and the sorted list of files
each `governs` glob resolves to (`TreeFiles`).
#### Scenario: An unknown governs key
- **WHEN** `code.governs` names `nav` and the specs hold no capability `nav`
- **THEN** `hodos index` exits 2 naming `code.governs.nav`
#### Scenario: A named class
- **WHEN** a requirement names `LinksGate` and a source root declares it
- **THEN** `neighbours` of the requirement lists `mentions out #code:LinksGate`
#### Scenario: A class added
- **WHEN** a class the requirement names is added after the index was written and a verb runs
- **THEN** the verb answers from a rebuilt index, the class's node included
#### Scenario: A file added under a governs glob
- **WHEN** a file is added under a `governs` glob after the index was written and a verb runs
- **THEN** the verb answers from a rebuilt index
