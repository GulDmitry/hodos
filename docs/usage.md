# Usage

[← README.md](../README.md)

Every command of `hodos --help`, with its arguments, its output and its exit codes.

| command | what it does | state |
|---------|--------------|-------|
| `hodos check` | Deterministic gates: no model, the same tree gives the same findings. | `links`, `structure`, `reachable`, `size`, `lines`, `leaks`, `hidden`, `agents`, `references`, `shape`, `duplicates`, `index`, `terms`, `supersession`, `cycles`, `markers`, `commands`, `anchors`, `symbols`, `states`, `outcomes`, `operations`, `fields`, `removed`, `enums`, `copy`, `rules` built, `navigability` advisory; the rest planned |
| `hodos diff` | Each requirement added, removed, changed or renamed between two revisions, by canonical id. | `<earlier> [<later>]`, `--format json` built |
| `hodos impact` | The requirements, capabilities and pages that touched files or symbols reach, each with its reason. | `<path or symbol>...`, `--since <revision>`, `--format json` built |
| `hodos check meaning` | A model judges the requirement pairs the gates leave undecided; outside `hodos check` and `gate`. | built, advisory: its precision unmeasured |
| `hodos nav` | A small model starts at the index with one tool, `open(link)`; each case is scored on recall, precision, tokens read and hops. | `nav run`, `nav draft`, `nav bench`, `nav score` and `nav ablate` built: the oracle arm, or a model through the OpenAI-compatible or Anthropic Messages driver |
| `hodos advise` | The restructurings that would clear the most findings: `split-node`, `flatten-index`; it edits nothing. | two kinds built, unmeasured; the rest planned |
| `hodos review` | Every gate and advise in one run: each finding with the recommendation clearing it beside it. | built; SARIF planned |
| `hodos proof` | A model writes a code mutant that breaks one scenario; each scenario is pinned, mislinked, unpinned or inconclusive. | built, advisory: its precision unmeasured |

## `hodos check [<gate>] [<directory>] [--format json|sarif] [--freeze] [--since <revision>] [--stamp]`

Reads every Markdown and YAML file under the directory but what the repository's `.gitignore` files leave out, through
the profile `hodos.yml` names, and runs every gate, or the one named:

| gate | reports |
|------|---------|
| `links` | a relative link or anchor that reaches nothing |
| `structure` | an id declared twice, a heading or table no rule of the profile claims |
| `reachable` | a document no chain of links from a root reaches |
| `size` | a page, a node or a sentence past its budget |
| `lines` | prose citing a line number, which the next edit moves |
| `leaks` | a page naming a term of the git-ignored leak terms file |
| `hidden` | an invisible character in a page or an entry file; a comment reading as an instruction, advisory unless set gating |
| `agents` | an agnix diagnostic on an entry file, a rule or a skill: an error gating, a warning advisory; a notice without agnix |
| `references` | a mention resolving to no node or to two, unless its mention rule's `allow` names it |
| `shape` | a requirement without a scenario, a scenario without WHEN or THEN, a spec without a Purpose |
| `duplicates` | two requirements stating the same clauses, two of one capability sharing a title |
| `index` | a capability the index lists in no row or in two, a row linking none, a row's Purpose not its spec's |
| `terms` | a marked term no term node defines, a word two terms share, a term defined twice with other text |
| `supersession` | a mention of a superseded decision outside its successor |
| `cycles` | a cycle of one edge kind, `links` and `mentions` left out |
| `markers` | an unresolved marker such as `TBD` in prose outside code |
| `commands` | a target a cited `make`, Gradle or `npm run` line names that no build file declares; `commands.known` names a plugin's |
| `anchors` | an id a profile's `code-mentions` pattern finds in code that no node or two nodes declare; a notice without the key |
| `symbols` | a backticked type a requirement names that no source root declares, a `governs` glob matching no file |
| `states` | a state a scenario names that its entity does not declare, a non-terminal state with no way out, a state no initial one reaches |
| `outcomes` | two scenarios in one resolved situation setting one entity to two states |
| `operations` | an operation of an OpenAPI description no requirement names, a method and path a requirement names that no description holds |
| `fields` | a `table.column` a requirement names that the schema or an entity lacks, a nullability the requirement contradicts, two type families for one field |
| `removed` | an operation, message or field a requirement still specifies while a pending change removes the requirement |
| `enums` | one concept with other values in two layers: the `one of` list of a requirement, a column's `ENUM`, `CHECK ... IN` or enum type, an entity's enum, an API schema's `enum` |
| `copy` | a UI state a requirement names whose copy key a catalog of a configured locale lacks |
| `rules` | a node breaking a SHACL shape of the files `rules` names, over the graph as RDF in `urn:hodos:graph:` |
| `navigability` | a requirement two links or more below the index, an index page past its fan-out, one link text leading to two files; advisory, the exit code left alone, until set gating |
| `drift` | a requirement reworded while the code it names stood still since `--since`, or the reverse; advisory unless `drift.gating`; a notice without `--since` |
| `stamps` | a link stamped in `hodos-stamps.json` whose specification end changed since, a stamp whose link is gone; a notice without the file |

```text
$ hodos check .
docs/rules/style.md:12: link `../decisions/0009-missing.md` reaches no file [links]
docs/notes.md:1: document `docs/notes.md` is linked from no document a root reaches [reachable]
```

`--format json` prints one JSON document of `findings`, `--format sarif` one SARIF 2.1.0 log. `--freeze` writes every
finding to `hodos-baseline.json`; later runs leave those out and report each entry no finding matches. `--since
<revision>` writes that revision to `.hodos/revisions/<commit>/` and compares the tree with it. `--stamp` writes each
reviewed link to `hodos-stamps.json`, sorted, so `stamps` reports one whose requirement changed since. A fact the profile does not give is said once on
standard error.

Every command reading a tree keeps what it may reuse in `.hodos/cache/`, git-ignored by itself: a repeated run over an
unchanged tree prints the same and runs no gate again. `--no-cache` reads and writes no entry.

`hodos check meaning [<directory>] [--recall]` asks the model of the key `model` whether two requirements sharing two
resolved nodes or more, left undecided by `duplicates` and `outcomes`, contradict or duplicate each other. Its findings
are advisory. Set gating while its precision stored in `hodos-model-check.json` for that model and prompt version is under
the floor, it exits 2; `--recall` prints how many seeded mutants the model finds.

| exit | means |
|------|-------|
| 0 | no finding |
| 1 | at least one finding, one per line |
| 2 | the command could not run: a wrong argument, no such directory, a broken `hodos.yml`, a leak terms file git would track |

### In a Gradle build

The plugin `dev.hodos` in `gradle-plugin/` adds `hodosCheck` to `check`. It runs the distribution the configuration `hodos`
holds on a Java 25 toolchain and fails on a finding. It is not published: put its jar on the build's class path.

```groovy
buildscript { dependencies { classpath files('../hodos/gradle-plugin/build/libs/gradle-plugin-0.1.0-SNAPSHOT.jar') } }
apply plugin: 'dev.hodos'
dependencies { hodos fileTree('../hodos/cli/build/install/hodos/lib') }
```

Its inputs are every file of the project but what builds and hodos write, so an unchanged tree is up to date. Its report is
`build/reports/hodos/check.txt`.

## `hodos advise [<directory>] [--format json]`

Runs every gate, keeps the findings `hodos.yml` does not exempt, frozen ones included, and prints what would clear them;
a gate's notice goes to standard error.
Each recommendation names its kind, targets, change, what it clears and its evidence; unmeasured kinds come last, under
their own heading. It writes nothing and exits 0, or 2 when it could not run.

| kind | recommends |
|------|------------|
| `split-node` | a page past its size budget divided at its parts, a node at its own sentences; requirements on shared lines given their own |
| `flatten-index` | every requirement more than one link from the `index` page linked from it directly |

## `hodos proof [<directory>]` and `hodos proof accept <scenario> [<directory>]`

For each scenario whose requirement names a code symbol, asks the model of the key `model` for a diff in git's format
breaking it. It runs `proof.command` on a temporary copy with the diff applied and reads the JUnit XML reports written.
It prints each verdict with its mutant and failed tests, writes the mutants to `.hodos/proof/`, and exits 0, or 2 when a
test fails before any mutant. `accept` stores a scenario's last mutant in `hodos-proof/`, replayed without a model while
the scenario's text is unchanged.

## `hodos review [<directory>] [--format json]`

Prints each finding `hodos check` reports, each followed by the recommendations of `hodos advise` that clear it, then the
recommendations clearing none. It analyses nothing of its own and exits as `hodos check`.

## `hodos profile test <name> [<directory>] [--coverage]`

Builds each folder under the profile's `fixtures/` and compares its graph with the folder's `expected.graph.yml`. A
profile is found in `profiles/<name>/` beside `hodos.yml`, else among the built-in ones.

```text
$ hodos profile test acme . --coverage
rows: missing node `rules.md#R12`
rule `/mentions/1` is fired by no fixture
```

Exit 0 when every fixture equals its expected graph, 1 naming each missing or extra node, edge and diagnostic, 2 when the
profile cannot load. `--coverage` lists each rule no fixture fires, by its JSON Pointer into the profile.

## `hodos profile suggest [<directory>]`

Counts the id shapes, table headers, heading numbering and first-line headers of a tree's Markdown and prints a draft
profile, each rule ending with its count; kinds and roles are guesses to edit. It writes nothing; exit 0.

The built-in profile `openspec`, the default, reads each spec's capability with its Purpose, its requirements and their
scenarios with the WHEN and THEN clauses, and each change with the requirements its deltas name.

A custom format, worked: [`examples/profiles/custom/`](../examples/profiles/custom/profile.yml) reads numbered parts,
requirement rows, decision field tables, change files with local ids and a glossary, and plants four defects in its
fixture; `hodos profile test custom examples --coverage` runs it.

## `hodos index [<directory>]` and `hodos export llms-txt [<directory>]`

`hodos index` compiles the tree into `.hodos/index.json`, the same bytes on every rebuild, and prints the flat index:
one line per requirement, its id and its first `SHALL` or `MUST` sentence prefixed by its capability.

```text
$ hodos index openspec
check#requirement:a-gate-is-deterministic check: A gate SHALL read only the tree it is given and SHALL give the same findings for the same tree (`Gate`).
```

Exit 0, or 1 when the flat index passes its token cap. `hodos export llms-txt` prints the same index as llms.txt: a
title, a summary and one link per requirement; it rebuilds the index first when a source or the profile changed.

## `hodos route`, `hodos search`, `hodos open` and `hodos neighbours`

Each reads the index of `--tree <directory>`, the working directory by default, and answers under its token cap.

```text
$ hodos route "fix the anchor check in check/src/main/java/dev/hodos/check/LinksGate.java"
$ hodos search "continuation id" --kind requirement
$ hodos open 'index#requirement:open-returns-one-to-five-nodes-verbatim'
$ hodos neighbours 'index#requirement:open-returns-one-to-five-nodes-verbatim' --edge links
```

`route` lists the capabilities whose `code.governs` glob matches a path the task names, then the rest by search over its
words, each with its best requirement ids. `search` ranks nodes by BM25 and lists one line each: id, kind and summary; a
glossary alias is searched as its term. `open` prints one to five nodes as written, a requirement with its scenarios. `neighbours` lists the nodes one edge away with the edge
kind and its direction. An unknown id exits 2. An answer past its cap ends with `continuation: <id>`; `--continue <id>` prints
the rest, and exits 2 when the index changed since.

## `hodos mcp`

Serves `index` and the four verbs as read-only tools of an MCP server, revision 2026-07-28, stateless, over standard input
and output. A tool's text is the command's for the same arguments, `index` cut at its cap; `continue` takes a continuation id.

```json
{"mcpServers": {"hodos": {"command": "hodos", "args": ["mcp", "--tree", "."]}}}
```

Name the server in the agent's entry file, `AGENTS.md`, with one line; it raised recall by about a quarter
([measured](measurements.md#2026-12-25-the-mcp-surfaces-experiments-1-4-and-6-on-claude-haiku)):

```text
Before changing code, read the specification `<name>` through its MCP tools: `route` names what a task touches, `open` reads it.
```

`--check` adds the tool `check`. `--tree` also takes a git URL, read at `--ref` (default `HEAD`) from a clone under
`--cache` (default `.hodos/sources`); a URL needing a credential is cloned by its user and served as a folder.

## `hodos serve` and `hodos source refresh`

`hodos serve --tree <name>=<folder or git URL> ...` serves each tree at `http://<host>:<port>/<name>/mcp` over Streamable
HTTP, both protocol eras on one path. It binds `--host` (default the loopback address) and `--port` (default 7430). With
`HODOS_MCP_TOKEN` set, a request needs `Authorization: Bearer <token>`; a host other than loopback refuses to start
without it. An `Origin` other than the bound host gets 403.

```json
{"mcpServers": {"hodos": {"type": "http", "url": "http://127.0.0.1:7430/specs/mcp",
  "headers": {"Authorization": "Bearer ${HODOS_MCP_TOKEN}"}}}}
```

`hodos source refresh <git URL> --ref <ref>` fetches and serves the ref's new commit; a running server answers from it at
its next call. A webhook runs it; no timer does.
