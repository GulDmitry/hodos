## MODIFIED Requirements

### Requirement: The index is compiled from the graph and is byte-identical on rebuild
`hodos index` SHALL write `.hodos/index.json`: nodes, edges, terms, postings and meta, sorted (`IndexCompiler`, `IndexFile`)
([0009](../../../../../../docs/decisions/0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md)).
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

### Requirement: Search ranks by BM25 over the node's fields
`hodos search <query>` SHALL rank nodes by BM25 over title, summary, own text and code anchors, the postings of the compiled index
(`Postings`, `Bm25`, `Search`, `SearchCommand`). It SHALL use Lucene's defaults k1 1.2 and b 0.75 and the field weights title 3,
summary 2, code anchors 2, own text 1 (unmeasured). A tie SHALL break by canonical id. `--kind` SHALL limit the result to one node kind.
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
## ADDED Requirements

### Requirement: A changed profile makes the index stale
The index meta SHALL hold the hash of the profile's text, the tree's own profile before the built-in one of its name
(`IndexMeta`, `ProfileText`), so a verb rebuilds the index after the profile changed.
#### Scenario: The profile changed
- **WHEN** the profile's text changes after the index was written and a verb runs
- **THEN** the verb answers from a rebuilt index

### Requirement: A file the profile ignores gives no index line
A file the profile's ignore selectors match SHALL give no typed node, so no line of the flat index. The built-in profile SHALL
ignore `**/profiles/*/fixtures/**`, a profile's fixtures, which are no spec of the tree holding them.
#### Scenario: A profile's fixture
- **WHEN** the tree holds a spec under `profiles/openspec/fixtures/`
- **THEN** the flat index holds no line of it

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

### Requirement: A search word is a run of letters or digits
A word SHALL be lower case under the root locale, split on what is no letter or digit (`Words`). A node's own text SHALL leave out
the lines of the nodes inside it. Each result line SHALL hold the id, the kind and the summary, else the title.
#### Scenario: A requirement and its scenario
- **WHEN** a word stands only in a requirement's scenario
- **THEN** the scenario holds it and the requirement does not
