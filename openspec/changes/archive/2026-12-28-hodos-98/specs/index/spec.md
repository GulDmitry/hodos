## MODIFIED Requirements

### Requirement: The index is compiled from the graph and is byte-identical on rebuild
`hodos index` SHALL write `.hodos/index/`, key-sorted tables read by lookup, never whole (`IndexFolder`,
[0032](/docs/decisions/0032-the-index-is-a-folder-of-sorted-tables-read-by-lookup.md)).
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

### Requirement: Every answer stays under its token cap
A verb SHALL cut its answer at `--page-tokens`, else `caps.<verb>-tokens`, 2000 by default (unmeasured), no maximum
(`Capped`, `VerbOptions`): on a line border, inside a line only when it alone passes the page. A cut answer SHALL end
with a blank line and `continuation: <id>`; `--continue <id>` SHALL return the rest in any page size, the parts joined
equal to the uncut answer. A size of zero or less SHALL exit 2 naming its key (`ConfigurationReader`).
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

## ADDED Requirements

### Requirement: hodos index reuses a fresh index unless told to rebuild
`hodos index` SHALL reuse a stored index while it is fresh, as a verb does (`IndexCommand`). `--rebuild` SHALL compile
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
A verb SHALL read only the parts of the index its question needs, through `IndexReads` (`IndexedReading`).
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
