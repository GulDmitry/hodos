# Format profiles: custom spec formats without Java

Research checked 2026-12-23. V = confirmed on a primary page that day; U = unverified.

## Prior art

| Tool | What hodos takes | Status |
|---|---|---|
| sphinx-needs 9.4.0 (MIT, Python) | typed elements, per-type `id_regex`, link types with allowed targets, inheritance that only narrows | V |
| StrictDoc (Apache-2.0, Python) | per-document grammar: elements, fields, typed relations; machine id surviving renames | V (MID details U) |
| OpenFastTrace (GPL-3.0, Java) | `type~name~revision` ids, coverage tags; GPL blocks embedding | V overview, U reference |
| ast-grep | rule split: atomic (`pattern`, `kind`, `regex`), relational (`inside`, `has`, `follows`), composite (`all`, `any`, `not`) | V |
| unist-util-select | CSS-like selectors over a Markdown AST; no parent selectors | V |
| tree-sitter-markdown | disclaims correctness; java-tree-sitter needs JDK 23+ and natives: not used | V |
| Backstage references | `[<kind>:][<namespace>/]<name>`: short forms default by context, stored as the full triplet | V |
| Structurizr DSL | `!identifiers flat` (global, duplicate is an error) or `hierarchical` (unique per parent) | V |
| OSLC RM 2.1 | links as RDF triples, constraints as resource shapes | V |
| EVAPORATE (arXiv 2304.09433) | LLM-written extractors are cheap but less accurate than direct extraction; an ensemble of candidates fixes it | V (abstract) |

Each requirements tool owns its own syntax; none extracts from existing free-form Markdown conventions. hodos combines the schema layer
of the requirements tools with the selector layer of ast-grep and mdast selectors.

## Name resolution

From Néron, Tolmach, Visser, "A Theory of Name Resolution" (ESOP 2015), V:

- A scope graph holds scopes with declarations, references, imports and one parent; it is built syntactically.
- A resolution is a path `P* · I*`; the most specific declaration wins, local before imported before parent.
- Ambiguity is first-class: every visible declaration is a resolution; an undefined reference is representable.
- A qualified name resolves its qualifier first, then the name inside that scope.

stack-graphs (GitHub) builds on this and was archived 2025-09-09 (V): take the idea, not the code. SCIP's `local` symbols (V) model ids
visible only inside one document.

hodos rules:

- More than one visible declaration is one `ambiguous-reference` finding listing all; hodos never picks one.
- None is `dangling-reference`, the edge kept with `resolved: false`.
- A short id exists only in source text; every node carries a canonical id.

## Profile design

Pipeline: select files → parse to a neutral document tree (blocks, rows, cells, inline text, source spans) → node rules → scope graph →
mention scan → resolve → typed graph.

- **A profile is data** (YAML, `schema: hodos-profile/<n>` owned by hodos, `version:` owned by the profile).
- **Closed vocabularies**: `select` kinds (heading, table-row, field-table, front-matter, list-item, fenced-block), node kinds and edge
  kinds come from the core; no conditionals, variables or loops.
- **What a profile cannot express is a named Java hook** (`hook: <name>`, loaded by `ServiceLoader`) listed in the profile, so hooks stay
  countable.
- **OpenSpec is a built-in profile** plus the hooks it needs; its fixtures are that profile's tests.
- **Scopes**: corpus, folder, file, section, and private scopes (`export: false`) for ids local to one file.
- **Namespaces** declare where ids are declared and how far they reach; prefixes and ranges may come from a manifest file.
- **Mentions** are RE2/J patterns with named groups mapped to a namespace and an edge kind; ranges expand.
- **Field tables** map a field name to a typed edge with attributes (`precedence: newer-wins`); precedence is an attribute, never a
  resolution.
- **Every user regex runs on RE2/J** (linear time, no backreferences); a pattern RE2/J rejects fails loading.
- **Validation**: a JSON Schema 2020-12 for the file; a lint that every group is used and every kind exists; `hodos profile test`
  diffs each fixture's graph against its `expected.graph.yml`, `--coverage` lists rules no fixture fires.
- **Drift**: the index stores the profile hash; a table or heading no rule claims is an `unmatched-structure` finding.
- **`hodos profile suggest`** counts id shapes, headers, numbering and table densities and prints a draft with hit counts; it writes
  nothing, and a draft holds only once `profile test` passes on hand-written fixtures.

Example profile, an invented custom format: a registry table, a manifest per spec declaring id prefixes and ranges, parts with a
first-line comment header, numbered sections referenced as `§N.M` and unique per folder, requirements as table rows, decisions as field
tables, ids local to a delta file.

```yaml
profile: example-custom
version: 1
schema: hodos-profile/1
files:
  - { id: registry, glob: "README.md", at: root }
  - { id: manifest, glob: "*/manifest.yml", format: yaml }
  - { id: part, glob: "*/*.md", header: '^<!--\s*(?P<role>part|index)(?:\s*\|\s*(?P<attrs>[^>]*))?-->' }
  - { id: delta, glob: "*/deltas/*.md" }
ignore:
  - { glob: "**/archive/**" }
  - { block: fenced }
scopes:
  corpus: {}
  folder: { parent: corpus, from: directory }
  delta: { parent: folder, from: file(delta), export: false }
namespaces:
  section: { declared-in: folder, reach: folder }
  requirement: { declared-in: folder, reach: corpus, prefixes-from: { file: manifest, path: "$.prefixes[*]" } }
  local: { declared-in: delta, reach: delta }
nodes:
  - { kind: capability, in: registry, select: table-row, id: { column: 1 }, fields: { summary: { column: 2 } } }
  - { kind: section, in: part, select: heading, levels: [2, 3], pattern: '^(?P<id>\d+(?:\.\d+)?)\.?\s+(?P<title>.+)$', namespace: section }
  - { kind: requirement, in: part, select: table-row, id: { column: [Id, 1], pattern: '^R\d+$' }, namespace: requirement }
  - kind: decision
    in: part
    select: field-table
    id: { heading-pattern: '^(?P<id>D\d+)\b' }
    fields:
      Supersedes: { edge: supersedes, targets: decision, attrs: { precedence: newer-wins } }
      Applied in: { edge: governs, targets: [section, requirement] }
  - { kind: test, in: delta, select: table-row, under-heading: Acceptance, id: { column: 1, pattern: '^T\d+$' }, namespace: local }
mentions:
  - { pattern: '(?:(?P<qualifier>[A-Z][a-z]+)\s+)?§(?P<id>\d+(?:\.\d+)?)', namespace: section, edge: mentions }
  - { pattern: '\b(?P<prefix>R|UC|D)(?P<n>\d+)(?:[–-](?:R|UC|D)?(?P<to>\d+))?\b', namespace: by-prefix, edge: mentions, range: expand }
checks: [range-owner, index-complete, order-complete]
```

Libraries: commonmark-java 0.32.0, the catalog's (BSD-2, source spans, GFM tables; V; a first-line comment is an `HtmlBlock`
before the first heading: V, `DocumentTreeBuilderTest`, 2026-12-23), networknt json-schema-validator 3.0.9 (Apache-2.0, 2020-12,
Jackson 3; V), RE2/J 1.9 (linear time; named-group syntax U), Jackson 3 YAML 3.3.1 (Apache-2.0, over SnakeYAML Engine; V, Maven Central,
2026-12-23; an empty file is a missing node, a repeated key fails under `STRICT_DUPLICATE_DETECTION`, an unknown key's
exception names it: V, `ConfigurationReaderTest`, 2026-12-23), jsoup 1.24.1 (MIT, an HTML fragment parsed as a
browser would, `Jsoup.parseBodyFragment`; V, Maven Central and its API docs, 2026-12-23). flexmark-java (single maintainer) and java-tree-sitter
are not used.

## Link destinations

Read 2026-12-23; `MarkdownReader` resolves a destination to an edge's target by these, `DestinationsTest` pins each case.

| Fact | Source | Status |
|---|---|---|
| a link starting with `/` is relative to the repository root, any other to the current file | GitHub Docs, basic writing and formatting syntax | V |
| a heading anchor is lower case, spaces as hyphens, punctuation removed, a repeat numbered from 1 | GitHub Docs, same page | V |
| a destination holds spaces only inside pointy brackets; link text holds inline elements; an image is written like a link | CommonMark 0.31.2, sections 6.3 and 6.4 | U: read through a summary; `<read me.md>` pinned by `CheckLinksCommandTest` |
| a reference holding only a fragment is a same-document reference; `..` above the root is dropped | RFC 3986, sections 4.4 and 5.4.2 | U: summary |
| a fragment names the first element whose ID equals it, else the first `a` element whose `name` equals it | WHATWG HTML Living Standard, find a potential indicated element | V: read 2026-12-23; pinned by `HtmlAnchorsTest` |
| a custom anchor is written `<a name="…"></a>`, is not in the outline and does not shift the numbering of repeated headings | GitHub Docs, basic writing and formatting syntax, Custom anchors | V; pinned by `MarkdownReaderTest` |
| the code host's sanitizer keeps `id` and `name` on every allowed element | html-pipeline, `sanitization_filter.rb` | V for that file; U whether the code host runs it today and scrolls to a `name` on an element other than `a` |
| an HTML block ends at its end condition or a blank line; fenced and indented code is literal text | CommonMark 0.31.2, section 4.6 | V; inline raw HTML as one tag per node (section 6.6) U, pinned by `MarkdownReaderTest` |
| `URI.resolve` follows RFC 2396, keeps leading `..` segments, returns the base with the fragment for a fragment-only argument; `getPath` and `getFragment` decode | Java SE 25 `java.net.URI` | U: summary; pinned by `DestinationsTest` |

## Risks

| Risk | Control |
|---|---|
| the profile grows into a language | closed vocabularies; a hook per gap; a fitness row caps hooks per profile |
| ~10k mentions | one merged RE2/J alternation per namespace, one pass over text nodes, hash lookup per scope; a benchmark fixture records the budget |
| false-positive mentions | skip code; word boundaries; a mention resolves or sits on an allow list, else it is a finding |
| a format's conventions change | fixtures beside the profile; a red fixture names its rule |
| a heading holding a pipe right after a table row is read as a row (commonmark-java 0.32.0 and 0.33.0, fixed on upstream main) | a fixture pins it once the fix is released |
| an empty table cell has no source span | the node takes its parent's span: line-level spans stay exact |

## Tasks (one commit each)

1. Neutral document tree — WHEN a file with a comment header, numbered headings and a pipe table is parsed THEN header, sections, rows and cells hold source spans.
2. Profile schema and loader — WHEN a profile has an unknown key or a pattern RE2/J rejects THEN loading fails naming it.
3. File selectors and ignore rules — WHEN a file matches a glob and a header mask THEN it gets that file id; WHEN an ignore rule matches THEN no node.
4. Node rules — WHEN a row's id column matches the pattern THEN one node of the declared kind with its fields.
5. Scope graph and namespaces — WHEN two folders each declare section 7 THEN two declarations in two scopes and no duplicate finding.
6. Mention scan — WHEN prose holds a bare id and a range THEN one mention per id with its span; WHEN in a code block THEN none.
7. Resolver — WHEN a bare section reference THEN it binds in its own folder; WHEN qualified THEN in the aliased folder; WHEN two visible THEN `ambiguous-reference` lists both; WHEN none THEN `dangling-reference`.
8. Manifest prefixes and ranges — WHEN an id is declared outside its manifest range THEN `range-owner` names the id and both files.
9. Private scope — WHEN a delta-local id is mentioned outside its delta THEN the mention is dangling.
10. Field tables to typed edges — WHEN Supersedes names a decision THEN a `supersedes` edge with its precedence attribute.
11. `hodos profile test` — WHEN the graph differs from `expected.graph.yml` THEN non-zero and the diff names the node or edge; `--coverage` lists unfired rules.
12. OpenSpec as a built-in profile — WHEN the OpenSpec fixtures run through it THEN the graph equals the Java reader's, and the reader is deleted.
13. Completeness checks and `unmatched-structure`.
14. `hodos profile suggest` — prints a draft with hit counts, writes nothing.
15. Mention benchmark — WHEN 10k mentions resolve THEN the time stays under the recorded budget.

Open: RE2/J named-group syntax and licence (settled by a test in task 2); where qualifier aliases are declared (per folder
in a manifest, or in the profile).
