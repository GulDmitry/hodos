# index Specification

## Purpose
Holds the compiled flat index and the five read-only verbs over it on the command line; read it before changing one.

## Requirements

### Requirement: The index is compiled from the graph and is byte-identical on rebuild
`hodos index` SHALL write `.hodos/index/`, or `index/` of the `--state` folder, key-sorted tables read by lookup, never whole (`IndexFolder`,
[0032](../../../docs/decisions/0032-the-index-is-a-folder-of-sorted-tables-read-by-lookup.md)).
Its `meta.json` SHALL hold the schema, tool key, profile, version and each source's hash, no time, host or outer path.
A verb SHALL answer from the stored folder while its hash is that of the sources, else write it anew (`FreshIndex`).
#### Scenario: Built twice
- **WHEN** `hodos index` runs twice over an unchanged tree
- **THEN** both folders are equal byte for byte
#### Scenario: Another working directory
- **WHEN** the same tree is indexed under another working directory
- **THEN** the folder is the same
#### Scenario: A source changed
- **WHEN** a spec file changes after the index was written and a verb runs
- **THEN** the verb answers from a rebuilt index

### Requirement: A changed profile makes the index stale
The index meta SHALL hold the hash of the profile's text (`IndexMeta`). It is the tree's own profile before the built-in
one of its name (`Profiles`), so a verb rebuilds the index after the profile changed.
Its tool key SHALL be the digest of hodos's classes, resources and runtime jars' names the build writes (`ClassesDigest`) and
the Java feature version (`ToolKey`), `development` with no digest, so another hodos build's index is rebuilt too.
#### Scenario: The profile changed
- **WHEN** the profile's text changes after the index was written and a verb runs
- **THEN** the verb answers from a rebuilt index
#### Scenario: Written by another build
- **WHEN** another hodos build wrote the index and a verb runs
- **THEN** the verb answers from a rebuilt index

### Requirement: The flat index is one line per requirement
The flat index SHALL hold one line per requirement (`FlatIndex`), sorted by canonical id, each the id, a space and its
summary without the capability prefix the id holds. `hodos index` SHALL print it. When the ids alone pass its token cap,
every line SHALL be its id alone, never a refusal. A token SHALL count four characters, rounded up (unmeasured).
`./gradlew gate` SHALL index hodos's own tree (`indexOwn`).
#### Scenario: Three requirements
- **WHEN** the tree holds three requirements
- **THEN** the flat index holds three lines, each an id and a summary
#### Scenario: An index past its cap
- **WHEN** `caps.flat-index-tokens` is 5 and the tree holds one requirement
- **THEN** `hodos index` exits 0 printing its id alone, and standard error is empty
#### Scenario: A requirement added
- **WHEN** a requirement is added and the index stays under its cap
- **THEN** only its line is new in the flat index

### Requirement: The flat index fits its cap by cutting its longest summaries
The flat index SHALL fit its token cap, `caps.flat-index-tokens`, 8000 by default (`FlatIndex`): every summary keeps whole
up to one length, the longest that fits, and a longer one is cut there between words, a code span one word. That length
SHALL come from the sums the index keeps, never from reading every requirement (`IndexStats`, `SummaryLevel`).
#### Scenario: A requirement added to a full index
- **WHEN** a requirement is added to a flat index at its cap
- **THEN** only the summaries past one length are cut, each to at most that length, and the index fits its cap
#### Scenario: Many summaries of one length
- **WHEN** several summaries share one length
- **THEN** each counts against the cap
#### Scenario: An index under its cap
- **WHEN** the flat index fits its cap
- **THEN** its bytes are those of the whole render

### Requirement: A file the profile ignores gives no index line
A file the profile's ignore selectors match SHALL give no typed node, so no line of the flat index. The built-in profile SHALL
ignore `**/profiles/*/fixtures/**`, a profile's fixtures, which are no spec of the tree holding them.
#### Scenario: A profile's fixture
- **WHEN** the tree holds a spec under `profiles/openspec/fixtures/`
- **THEN** the flat index holds no line of it

### Requirement: A summary is extracted, never generated
A summary SHALL be a requirement's first normative sentence (`Summary`). It is the first sentence of its own text holding
`SHALL` or `MUST`, prefixed by its capability; a full stop in backticks ends no sentence. It SHALL be cut on a word border at `caps.summary-chars`, default 200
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
A node's `summary` field SHALL be its summary (`IndexCompiler`). It is cut the same; a requirement's is prefixed by its
capability.
#### Scenario: A summary field
- **WHEN** the profile gives a requirement of `check` the `summary` field `Gates read one tree.`
- **THEN** its summary is `check: Gates read one tree.`

### Requirement: Search ranks by BM25 over the node's fields
`hodos search <query>` SHALL rank nodes by BM25 (`Bm25`, `Search`). It ranks over title, summary, own text and code
anchors (`Postings`, `SearchCommand`). It SHALL read the postings of the compiled index and use Lucene's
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
The compiled index SHALL hold each term node (`IndexCompiler`, `IndexTerm`). It holds its name, its aliases, its
`aliases` field split on commas, and its id. A query holding a term's name or one of its aliases SHALL also search the name and every alias
(`Synonyms`). An alias SHALL NOT be accepted where an id is expected; the refusal SHALL name the term it
aliases (`Lookup`).
#### Scenario: A query by alias
- **WHEN** `basket` is an alias of the term `cart` and the query is `basket`
- **THEN** the result equals the result of the query `cart`
#### Scenario: An alias as an id
- **WHEN** `open` is given `basket`, an alias of the term `cart`
- **THEN** the exit code is 2 and standard error names `basket`

### Requirement: Open returns one to five nodes verbatim
`hodos open <id>...` SHALL return one to five nodes as written (`Open`, `Verbs`, `OpenCommand`). Each SHALL be its own
source lines by its span, in the order asked, a blank line between two, for a requirement its scenarios with it,
trailing blank lines dropped. More than five ids SHALL exit 2 naming the limit. An id no node carries SHALL exit 2 naming it (`Lookup`).
#### Scenario: A requirement
- **WHEN** `open` is given a requirement's canonical id
- **THEN** the answer is that requirement and its scenarios as written, with no other requirement's text
#### Scenario: Three ids
- **WHEN** `open` is given the ids of `C`, `A` and `B`
- **THEN** the answer is the three nodes verbatim, `C` first and `B` last
#### Scenario: Six ids
- **WHEN** `open` is given six ids
- **THEN** the exit code is 2 and standard error names the limit of 5
#### Scenario: An unknown id
- **WHEN** `open` is given `check#requirement:no-such-requirement` among two known ids
- **THEN** the exit code is 2 and standard error names the unknown id

### Requirement: Neighbours follow typed edges
`hodos neighbours <id>` SHALL list the nodes one edge away (`Neighbours`, `NeighboursCommand`). They SHALL be sorted by
kind then id, a line each of the edge kind, the direction, `out` or `in`, and the node's id. An edge whose other end is no node SHALL be left out. `--edge`
SHALL limit the list to one edge kind, in both directions. An id no node carries SHALL exit 2 naming it.
#### Scenario: What a decision governs
- **WHEN** `neighbours D7 --edge governs` runs and `D7` governs two requirements
- **THEN** the answer lists those two requirements and nothing else
#### Scenario: Both directions
- **WHEN** `neighbours D7 --edge mentions` runs, `D7` mentions `R1` and `R2` mentions `D7`
- **THEN** the answer is `mentions out R1` and `mentions in R2`

### Requirement: Route names the capabilities a task touches
`hodos route <task>` SHALL rank capabilities (`Routes`, `RouteCommand`). It ranks first by the `governs` globs matching a
path the task names, then by search over its words, a capability scoring the best BM25 score of a node in its file. A line
SHALL hold the id and `governs` with the glob, or `search`. The answer SHALL hold at most `caps.route-capabilities`
capabilities, 5 by default (unmeasured). A route SHALL be a `governs` edge from a capability to a glob (`IndexCompiler`).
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
A verb SHALL cut its answer at `--page-tokens`, else `caps.<verb>-tokens`, 2000 by default (unmeasured), no maximum
(`Capped`, `VerbOptions`): on a line border, inside a line only when it alone passes the page. A cut answer SHALL end
with a blank line and `continuation: <id>`; `--continue <id>` SHALL return the rest in any page size, the parts joined
equal to the uncut answer. A size of zero or less SHALL exit 2 naming its key and its file (`ConfigurationReader`).
#### Scenario: A long result
- **WHEN** a search result measures 5200 tokens and the cap is 2000
- **THEN** the answer holds at most 2000 tokens and one continuation id
#### Scenario: The rest
- **WHEN** the continuation id is asked until none is returned
- **THEN** the parts joined equal the uncut result
#### Scenario: A page the caller sets
- **WHEN** `search-tokens` is 50 and the caller asks a page of 300000 tokens
- **THEN** the answer comes whole with no continuation id
#### Scenario: The rest in another page size
- **WHEN** the first page is 100 tokens and its continuation is asked with a page of 300000
- **THEN** the two parts joined equal the whole answer
#### Scenario: A cap of zero
- **WHEN** `caps.route-tokens` is 0
- **THEN** a verb exits 2 naming `caps.route-tokens`
#### Scenario: A page of zero
- **WHEN** `hodos search` is given `--page-tokens 0`
- **THEN** the exit code is 2 and standard error names `--page-tokens`

### Requirement: A continuation id holds its whole question
A continuation id SHALL hold its whole question (`Continuation`). It encodes the verb, its arguments, the offset and the
index's hash, so no state is kept between calls. An id asked after the index changed, or of another verb, SHALL exit 2 saying so and print no part (`Verbs`).
#### Scenario: The index changed
- **WHEN** a continuation id is asked after the index changed
- **THEN** the answer says the index changed and names no partial result

### Requirement: The flat index is exported as llms.txt
`hodos export llms-txt` SHALL print the flat index as llms.txt (`LlmsTxt`). It SHALL hold a title, a summary line and one
section holding a link line per requirement, from an index as fresh as a verb's.
#### Scenario: An export
- **WHEN** the tree holds three requirements
- **THEN** the output holds three link lines, each a requirement's title, its path with its anchor and its summary
#### Scenario: Exported twice
- **WHEN** the export runs twice
- **THEN** both outputs are equal

### Requirement: Dense search is a seam that is off by default
Search SHALL call an embedding model only when the key `embedding` names one (`Embedder`, `EmbeddingModel`). It
SHALL keep each node's vector, in the state folder, beside the model's name and its text's hash (`Vectors`, `VectorsFile`).
It SHALL fuse BM25 with the cosine ranking of the `caps.dense-nodes` nearest nodes by reciprocal rank, constant 60 (`Dense`, `Hybrid`,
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
A summary a model wrote SHALL be kept with its source's hash in the file the key `index-summaries` names,
`.hodos/summaries.json` by default (`GeneratedSummary`, `SummariesFile`). The `nav` arm `flat+generated` alone SHALL serve
it, while that hash is the source's; otherwise the extracted one SHALL be served. `hodos index`, the verbs and MCP SHALL
serve the extracted line ([0029](../../../docs/decisions/0029-the-flat-index-stays-the-default-every-shape-a-nav-arm.md)).
#### Scenario: The requirement changed
- **WHEN** a requirement's text changes after its summary was generated and the arm is `flat+generated`
- **THEN** the arm's index holds its extracted summary
#### Scenario: No generated summary
- **WHEN** no summary was generated and the arm is `flat+generated`
- **THEN** the arm's index holds the extracted summaries alone
#### Scenario: A kept file beside the shipped index
- **WHEN** a kept file holds a fresh line and `hodos index` runs
- **THEN** its output holds the extracted summary, equal byte for byte to the output without the file

### Requirement: The index reads the code facts hodos check reads
The index SHALL be compiled from the graph a check run reads (`CodeTree`, `Indexing`). Its code-symbol nodes and `governs`
edges let a verb reach the code a requirement names. A `governs` key naming no capability SHALL exit 2, as in `hodos check`.
Meta SHALL hash each Java file of the source roots of the tree too, whatever `--state` says (`ConfigurationAssembly`, `JavaSymbols`), and the sorted list of files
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

### Requirement: The index verb serves the flat index
The verb `index` SHALL answer the flat index (`Verb`, `Verbs`). It SHALL take no argument but a continuation and be cut
at `caps.index-tokens`, 2000 by default (unmeasured), as every verb is. `hodos index` prints it whole.
#### Scenario: An index past its cap
- **WHEN** the flat index measures 5000 tokens and `caps.index-tokens` is 2000
- **THEN** the answer holds its first lines, at most 2000 tokens, and one continuation id

### Requirement: Route names a capability's best requirements
A `route` line SHALL end with its best requirement ids (`Routes`). They SHALL come from the capability's file, at most
`caps.route-requirements`, 3 by default (unmeasured), ranked by their BM25 score over the task's words, then by their
place in the file.
#### Scenario: A routed capability's requirements
- **WHEN** a capability's file holds four requirements and three hold words of the task
- **THEN** its line ends with those three ids, the best scored first

### Requirement: A tree of several stores is indexed a store at a time
The key `index` SHALL take a page, a glob or a list, each match a store's index listing the capabilities its folder holds
(`IndexGate`), a depth-0 page for navigability (`NavigabilityGate`). With two stores or more, each SHALL compile its own
flat index under its cap, headed by its store, read by lookup in the table `store-requirements` (`StoreLines`,
`StoreReads`), and `route` SHALL rank stores first, a line naming its store (`Routes`). One store answers as before.
#### Scenario: Two stores
- **WHEN** a requirement lies under `business/ordering` and one under `infrastructure/shop`
- **THEN** the flat index holds two parts headed `# business/ordering` and `# infrastructure/shop`, each under its cap
#### Scenario: A route over two stores
- **WHEN** `route items` matches a capability of each store
- **THEN** each line ends `search in` its store
#### Scenario: A capability of another store's index
- **WHEN** `index` is `business/*/index.md` and only `business/a/index.md` links `business/a/cart/spec.md`
- **THEN** `cart` is reported by neither index
#### Scenario: A requirement under its store's index
- **WHEN** a requirement's page is linked from its store's index
- **THEN** navigability counts it one link deep
#### Scenario: A second store's first page
- **WHEN** a store's ids sort after another store's and its first page of three lines is read
- **THEN** at most six requirement rows are read, however large the other store

### Requirement: The printed index takes a shape
`hodos index --shape` SHALL print the flat index of its state folder in one shape, `full` by default (`IndexShape`, `IndexCommand`).
`ids` is the id alone; `grouped` one heading a capability, then each slug and summary. `terms` drops the summary's words
its id holds, a code span whole; `capability-prefix` starts the summary with its capability and a colon.
An unknown shape SHALL exit 2 naming every shape. A shape becomes a default only once `nav` measured it.
#### Scenario: The ids alone
- **WHEN** `hodos index --shape ids` runs over a tree of one requirement
- **THEN** it prints that requirement's id alone on one line
#### Scenario: Two requirements of one capability grouped
- **WHEN** the shape is `grouped` and two requirements share the capability `check`
- **THEN** the index holds `## check#requirement:`, then each requirement's slug and summary
#### Scenario: A summary repeating its id
- **WHEN** the shape is `terms` and `check#requirement:links-reach-files` sums up `A link SHALL reach files in` a code span
- **THEN** its line drops `reach` and `files` and keeps the code span whole
#### Scenario: An unknown shape
- **WHEN** `hodos index --shape` names a shape hodos lacks
- **THEN** the exit code is 2 and standard error names `full`, `ids`, `grouped`, `terms` and `capability-prefix`

### Requirement: Kept queries are searched while fresh
A kept line and its queries SHALL join a requirement's summary field in the postings of the `nav` arm
`flat+shortlist-expanded` alone, while the requirement's text is the one they were written for (`Summaries`, `Postings`).
Reading them SHALL call no model. `hodos index`, `hodos search` and MCP SHALL search the extracted postings.
#### Scenario: A word of a kept query
- **WHEN** a requirement's kept queries hold `zebra crossing`, the arm is `flat+shortlist-expanded` and the task is `zebra`
- **THEN** that requirement ranks first in the shortlist
#### Scenario: The requirement changed
- **WHEN** a requirement's text changed after its queries were written and the task is a word of them alone
- **THEN** the shortlist is empty
#### Scenario: A kept file
- **WHEN** `hodos index` runs twice over a tree with a kept file
- **THEN** no model is called, both outputs are equal byte for byte, and they equal the output without the file
#### Scenario: A kept query on the shipped search
- **WHEN** a requirement's kept queries hold `zebra crossing` and `hodos search zebra` runs
- **THEN** the result is empty

### Requirement: The model writes a requirement's line and queries once
`hodos index --write` SHALL ask the model port for one line and up to six queries per requirement with no fresh kept
entry (`IndexWrite`, `SummaryWriter`). It SHALL keep each with its source's hash and the model's name, sorted by id, in
the file the key `index-summaries` names (`SummariesFile`). A failing call SHALL stop the asking and name its requirement.
No model configured SHALL exit 2 naming the key `model`; a blank key `index-summaries` SHALL fail naming it.
#### Scenario: An unchanged tree
- **WHEN** `hodos index --write` runs over a tree whose every requirement has a fresh kept entry
- **THEN** no model is called and the file's bytes stay the same
#### Scenario: One requirement changed
- **WHEN** one of two kept requirements changed
- **THEN** one model call is made and both entries are kept
#### Scenario: No model
- **WHEN** `hodos index --write` runs and the configuration names no model
- **THEN** the exit code is 2, standard error names the key `model`, and no file is written
#### Scenario: A failing model
- **WHEN** the model fails on the first of two requirements
- **THEN** one call is made, nothing is kept and the failure names the first requirement
#### Scenario: A blank path
- **WHEN** the key `index-summaries` holds a blank path
- **THEN** reading the configuration fails naming the key `index-summaries`

### Requirement: hodos index reuses a fresh index unless told to rebuild
`hodos index` SHALL reuse a stored index of its state folder while it is fresh, as a verb does (`IndexCommand`). `--rebuild` SHALL compile
every page again, whatever is kept; `--into <folder>` SHALL write the tables there, not into `.hodos/index/`. Writing
SHALL remove an older build's `.hodos/index.json`. A folder holding its writing marker or a table cut short SHALL read
as no index (`FolderTables`).
#### Scenario: A table changed by hand
- **WHEN** a stored table is edited and `hodos index --rebuild` runs
- **THEN** the folder equals the one first written
#### Scenario: A rebuild into another folder
- **WHEN** hodos's tree is indexed, then rebuilt with `--rebuild --into` another folder
- **THEN** the two folders are the same and the run exits 0
#### Scenario: A table cut short
- **WHEN** the folder holds its writing marker or a table cut short
- **THEN** it reads as no index

### Requirement: No answer grows with the tree
A verb SHALL read only the parts of the index its question needs, through `IndexReads`, and its vectors from the state folder (`IndexedReading`).
For a tree ten times larger its page SHALL be no larger, its reads at most four more per lookup, the sources it opens no
more and the bytes it allocates at most twice, measured on trees a seed generates.
The walk of the tree's entries for freshness is the one read that grows with it.
#### Scenario: A page of a larger tree
- **WHEN** a verb answers over a generated tree, then over one ten times larger
- **THEN** its page is no larger and its reads grow by at most four per lookup
#### Scenario: Memory of a larger tree
- **WHEN** a verb answers over a generated tree, then over one ten times larger
- **THEN** it allocates at most twice the bytes
#### Scenario: Two stores grown tenfold
- **WHEN** a two-store flat index grows tenfold and its first lines are paged
- **THEN** at most 96 requirement rows are read

### Requirement: Search skips the blocks that cannot reach the page
A word's postings SHALL be kept in blocks of 128 nodes, each naming its highest weight and shortest length
(`PostingBlocks`). Search SHALL skip a block only when no node of it can reach the page's last score, so its ranking
equals the exhaustive one (`Bm25`). A search filtered by kind SHALL read each block once across its rounds
(`OneSearchReads`).
#### Scenario: The best nodes in the first block
- **WHEN** a word stands in 300 nodes, the two best in the first block, and two are asked
- **THEN** the answer equals the exhaustive ranking's first two and no other block is read
#### Scenario: A kind filter over three rounds
- **WHEN** a kind-filtered search widens three times
- **THEN** each block is read once and the answer equals the ranking

### Requirement: Route ranks from a window of the best nodes
`route` SHALL rank from a window of the best nodes, widened until the capabilities asked are settled and no node past
it can tie (`Routes`). A path glob matching two capabilities, or a tree of two stores, SHALL
take the exhaustive ranking. A capability a path names SHALL not count toward those search must find.
#### Scenario: A path and a word
- **WHEN** two capabilities are asked, `check` governs `src/**` and the task is `links` and `src/A.src`
- **THEN** the answer is `check` by its glob, then the capability search ranks first after it
#### Scenario: Equal scores
- **WHEN** two capabilities score equally
- **THEN** they are ordered by their own id, not by the id of the node that hit first

### Requirement: The state and the settings may lie outside the tree
The global option `--state <folder>` SHALL keep what a run writes under `.hodos/` (the index, the cache, the vectors)
in that folder. The global option `--config <file>` SHALL read the settings from that file, not from `hodos.yml` at the
tree's root (`Locations`, `IndexFolder`). With `--state` the run SHALL write no file and create no folder in the tree.
With neither option every path and every output SHALL stay as without them.
#### Scenario: A read-only tree
- **WHEN** the tree's folders are read-only and `index`, `search` and `open` run with `--state` naming another folder
- **THEN** each answers, the tree gains no file, and the index is in the state folder
#### Scenario: Settings outside the tree
- **WHEN** `hodos index --config` names a `hodos.yml` outside the tree setting `caps: {flat-index-tokens: 5}`
- **THEN** its settings apply and the flat index is ids alone
