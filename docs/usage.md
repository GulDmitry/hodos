# Usage

[← README.md](../README.md)

Every command of `hodos --help`, with its arguments, its output and its exit codes. The README's [command table](../README.md#commands) groups them as the help does.

| command | what it does | state |
|---------|--------------|-------|
| `hodos check` | Deterministic gates: no model, the same tree gives the same findings. | every gate of the table below, one at a time as `hodos check <gate>`; the advisory ones say so |
| `hodos diff` | Each requirement added, removed, changed or renamed between two revisions, by canonical id. | `<earlier> [<later>]`, `--format json` built |
| `hodos impact` | The requirements, capabilities and pages that touched files or symbols reach, each with its reason. | `<path or symbol>...`, `--since <revision>`, `--format json` built |
| `hodos check meaning` | A model judges the requirement pairs the gates leave undecided; outside `hodos check` and `gate`. | built, advisory: its precision unmeasured |
| `hodos nav` | A small model starts at the index with one tool, `open(link)`; each case is scored on recall, precision, tokens read and hops. | `nav run`, `nav draft`, `nav bench`, `nav score`, `nav ceiling` and `nav ablate` built: the oracle arm, or a model through the OpenAI-compatible or Anthropic Messages driver |
| `hodos advise` | The restructurings that would clear the most findings: `split-node`, `flatten-index`; it edits nothing. | two kinds built, unmeasured; the rest planned |
| `hodos review` | Every gate and advise in one run: each finding with the recommendation clearing it beside it. | built; SARIF planned |
| `hodos proof` | A model writes a code mutant that breaks one scenario; each scenario is pinned, mislinked, unpinned or inconclusive. | built, advisory: its precision unmeasured |
| `hodos index` | Compiles the tree into `.hodos/index/` and prints one line per requirement. | built |
| `hodos route` | Ranks the capabilities a task touches. | built |
| `hodos search` | Ranks the nodes by BM25 over the query's words. | built |
| `hodos open` | Prints one to five nodes as written. | built |
| `hodos neighbours` | Lists the nodes one edge away. | built |
| `hodos export` | Prints the index in the shape another tool reads: `llms-txt`. | built |
| `hodos mcp` | Serves the verbs as read-only MCP tools over standard input and output. | built |
| `hodos serve` | Serves the verbs over Streamable HTTP. | built |
| `hodos source` | Keeps the git sources a server reads: `refresh`. | built |
| `hodos profile` | Tests and suggests the profile a format is read through. | `profile test`, `profile suggest` built |
| `hodos app-index` | Writes the app index of the tree and scores a results table of runs. | `app-index`, `app-index score` built |
| `hodos org` | Reads an organization tree of stores. | `org generate`, `org coverage`, `org accept` built; `org draft` experimental |
| `hodos completion` | Prints the shell script that completes hodos. | `bash`, `zsh` built |

## `hodos check`

```text
hodos check [<gate>] [<directory>] [--format json|sarif] [--freeze] [--since <revision>] [--stamp]
```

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
| `app-index` | a step or state of the stored app index that no longer exists, a card that no longer matches its requirement |
| `navigability` | a requirement two links or more below the index, an index page past its fan-out, one link text leading to two files; advisory, the exit code left alone, until set gating |
| `drift` | a requirement reworded while the code it names stood still since `--since`, or the reverse; advisory unless `gating` names it; a notice without `--since` |
| `stamps` | a link stamped in `hodos-stamps.json` whose specification end changed since, a stamp whose link is gone; a notice without the file |
| `generated` | a committed generated page that differs from the render of this tree, or that a person edited |
| `correspondence` | a code container with no mount, a mount with no owner, an instance with no container |
| `architecture` | a relationship of the model that no call between containers supports, or a call it does not name; advisory unless `gating` names it |
| `layers` | a business requirement naming an instance, an environment, a host or a queue; advisory unless `gating` names it |
| `evidence` | a requirement still an unaccepted draft, a fact a drafted requirement cites that does not exist |
| `patterns` | a requirement statement following no EARS pattern; advisory unless `gating` names it |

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
buildscript { dependencies { classpath files('../hodos/gradle-plugin/build/libs/gradle-plugin-0.1.0.jar') } }
apply plugin: 'dev.hodos'
dependencies { hodos fileTree('../hodos/cli/build/install/hodos/lib') }
```

Its inputs are every file of the project but what builds and hodos write, so an unchanged tree is up to date. Its report is
`build/reports/hodos/check.txt`.

## `hodos advise`

```text
hodos advise [<directory>] [--format json]
```

Runs every gate, keeps the findings `hodos.yml` does not exempt, frozen ones included, and prints what would clear them;
a gate's notice goes to standard error.
Each recommendation names its kind, targets, change, what it clears and its evidence; unmeasured kinds come last, under
their own heading. It writes nothing and exits 0, or 2 when it could not run.

| kind | recommends |
|------|------------|
| `split-node` | a page past its size budget divided at its parts, a node at its own sentences; requirements on shared lines given their own |
| `flatten-index` | every requirement more than one link from the `index` page linked from it directly |

## `hodos proof`

```text
hodos proof [<directory>]
hodos proof accept <scenario> [<directory>]
```

For each scenario whose requirement names a code symbol, asks the model of the key `model` for a diff in git's format
breaking it. It runs `proof.command` on a temporary copy with the diff applied and reads the JUnit XML reports written.
It prints each verdict with its mutant and failed tests, writes the mutants to `.hodos/proof/`, and exits 0, or 2 when a
test fails before any mutant. `accept` stores a scenario's last mutant in `hodos-proof/`, replayed without a model while
the scenario's text is unchanged.

## `hodos review`

```text
hodos review [<directory>] [--format json]
```

Prints each finding `hodos check` reports, each followed by the recommendations of `hodos advise` that clear it, then the
recommendations clearing none. It analyses nothing of its own and exits as `hodos check`.

## `hodos profile`

### `hodos profile test`

```text
hodos profile test <name> [<directory>] [--coverage]
```

Builds each folder under the profile's `fixtures/` and compares its graph with the folder's `expected.graph.yml`. A
profile is found in `profiles/<name>/` beside `hodos.yml`, else among the built-in ones.

```text
$ hodos profile test acme . --coverage
rows: missing node `rules.md#R12`
rule `/mentions/1` is fired by no fixture
```

Exit 0 when every fixture equals its expected graph, 1 naming each missing or extra node, edge and diagnostic, 2 when the
profile cannot load. `--coverage` lists each rule no fixture fires, by its JSON Pointer into the profile.

### `hodos profile suggest`

```text
hodos profile suggest [<directory>]
```

Counts the id shapes, table headers, heading numbering and first-line headers of a tree's Markdown and prints a draft
profile, each rule ending with its count; kinds and roles are guesses to edit. It writes nothing; exit 0.

The built-in profile `openspec`, the default, reads each spec's capability with its Purpose, its requirements and their
scenarios with the WHEN and THEN clauses, and each change with the requirements its deltas name.

A custom format, worked: [`examples/profiles/custom/`](../examples/profiles/custom/profile.yml) reads numbered parts,
requirement rows, decision field tables, change files with local ids and a glossary, and plants four defects in its
fixture; `hodos profile test custom examples --coverage` runs it.

## `hodos index` and `hodos export llms-txt`

```text
hodos index [--shape <shape>] [--write] [--rebuild] [--into <folder>] [<directory>]
hodos export llms-txt [<directory>]
```

`hodos index` compiles the tree into `.hodos/index/`, a folder of sorted tables with the same bytes on every rebuild, and
prints the flat index: one line per requirement, its id and its first `SHALL` or `MUST` sentence. Past
`caps.flat-index-tokens` each line is its id alone. A fresh index is reused: `--rebuild` compiles every page again,
`--into <folder>` writes the tables there.

```text
$ hodos index openspec
check#requirement:a-gate-is-deterministic A gate SHALL read only the tree it is given and SHALL give the same findings for the same tree (`Gate`).
```

`--shape` changes how the printed index reads: `full` (default), `ids`, `grouped`, `terms` or `capability-prefix`; each
is measured by `nav` before it becomes a default. `grouped` lists bare slugs, which `hodos open` refuses: use it to measure,
not to open.
`--write` prints no index. It asks the model of the key `model` for a line and queries of each requirement with none kept
or with changed text, and keeps them in the file `index-summaries` names. It exits 1 when the model fails. No gate runs it.
Exit 0; 2 for an unknown shape. `hodos export llms-txt` prints the same index as llms.txt: a
title, a summary and one link per requirement; it rebuilds the index first when a source or the profile changed.

### A read-only tree

```text
hodos --state <folder> --config <file> index <directory>
```

`--state <folder>` keeps the index, the cache and the vectors in that folder, not in `.hodos/` of the tree; the run
writes no file and creates no folder in the tree. `--config <file>` reads the settings from that file, not from
`hodos.yml` at the tree's root. Both are global: `check`, `index` (with `--write`; the summaries file moves into the folder when it is the default), `route`, `search`, `open`, `neighbours`, `export llms-txt`,
`mcp` and `serve` read them, and the other commands ignore them. One folder holds the state of one tree, so `nav bench` and `nav ablate` refuse `--state` with exit 2. With neither
option nothing changes.

## `hodos route`, `hodos search`, `hodos open` and `hodos neighbours`

Each reads the index of `--tree <directory>`, the working directory by default, and answers under its token cap.

```text
$ hodos route "fix the anchor check in check/src/main/java/dev/hodos/check/LinksGate.java"
$ hodos search "continuation id" --kind requirement
$ hodos open 'index#requirement:open-returns-one-to-five-nodes-verbatim'
$ hodos neighbours 'index#requirement:open-returns-one-to-five-nodes-verbatim' --edge links
```

`route` lists the capabilities whose `code.governs` glob matches a path the task names, then the rest by search over its
words, each with its best requirement ids. A tree that declares no capability gets its documents ranked in their place,
each with its best node ids. `search` ranks nodes by BM25 and lists one line each: id, kind and summary; a
glossary alias is searched as its term. `open` prints one to five nodes as written, a requirement with its scenarios. `neighbours` lists the nodes one edge away with the edge
kind and its direction. An unknown id exits 2, and so does a `route` task that is empty or names a folder; the error
shows the argument's shape and one example. An answer past its page ends with `continuation: <id>`; `--continue <id>` prints
the rest, and exits 2 when the index changed since. `--page-tokens <n>` sets the page, the verb's cap by default, no maximum.

## `hodos diff` and `hodos impact`

```text
hodos diff <earlier> [<later>] [--tree <directory>] [--format json]
hodos impact [<path or symbol>...] [--since <revision>] [--tree <directory>] [--format json]
```

`diff` lists each requirement added, removed, changed or renamed between two revisions by its canonical id; the working
tree is the later revision when it is left out. `impact` lists the requirements, capabilities and pages that touched
files or code symbols reach, each with its reason; `--since` adds every path differing between that revision and the
working tree. Both exit 0, or 2 when they could not run.

## `hodos nav`

```text
hodos nav run <cases> [--arm <arm>] [--cases <ids>] [--tree <directory>] [--format json]
hodos nav draft <cases> [--tree <directory>]
hodos nav bench <cases> [options]
hodos nav score <cases> <transcripts> [options]
hodos nav ablate <cases> (--defect <class> | --ranked) [options]
hodos nav ceiling <cases> [--tree <directory>] [--k <sizes>]
```

`run` scores each case under one arm (`raw`, `own`, `flat`, `search`, `neighbours` or `oracle`; default `flat`) and
prints the totals. `draft` writes a draft case for each archived change. `bench` runs every case under every configured
arm and seed with each arm's paired difference to the first. `score` scores stored transcripts with no model call.
`ablate` injects one defect class and prints the paired change against a threshold written before. With `--ranked` it
scores rankings with no model: every defect class and every advice kind that has a threshold file. An advice kind is
scored by applying its recommendation in memory; a row that cannot be scored prints "not measured" with its reason. `ceiling` prints, for
each list size of `--k` (default `5,10,20,40`), how many cases hold all their gold in the top requirements of the
shortlist's ranking; it calls no model. Each subcommand's
arguments: `hodos nav <subcommand> --help`.

## `hodos app-index`

```text
hodos app-index [<directory>] [--out <dir>]
hodos app-index score <results> --ceiling <tokens> [--private]
```

Writes the app index: a task line and a card per requirement naming an API operation or a UI state, each step with its
effect. `--out` names the folder, `app-index.path` of `hodos.yml` when left out. hodos calls nothing and runs no agent.
`score` reads a results table of runs and prints each arm's pass rate, tokens and steps, and the paired difference to the
first arm; `--private` prints totals only.

## `hodos org`

```text
hodos org generate [<directory>] [--out <dir>]
hodos org coverage <gold> [--tree <directory>] [--private]
hodos org draft <capability> [--tree <directory>]
hodos org accept <requirement> [--tree <directory>]
```

Reads an organization tree of stores. `generate` writes one store a bounded context and a system from the facts of the
mounted code, its committed SCIP indexes and the architecture model: fact pages and OpenSpec skeletons, no requirement
text. `--out` names the folder, `org.out` of `hodos.yml` when left out. A file with no generator header is never
touched. `coverage` scores how much of a hand-labelled written specification the generated
facts cover; `<gold>` is a TSV with the columns `id`, `class` and `facts`, and `--private` prints totals only. `draft`
asks the model of the key `model` for requirements over the facts of one capability and writes those that pass the
gates, under the draft marker, beside its fact page. `accept` removes a drafted requirement's marker and stamps the
facts it specifies.

## `hodos mcp`

Serves `index` and the four verbs as read-only tools of an MCP server, revision 2026-07-28, stateless, over standard input
and output. A tool's text is the command's for the same arguments, `index` cut at its cap; `continue` takes a continuation
id, `page_tokens` the page size.

```json
{"mcpServers": {"hodos": {"command": "hodos", "args": ["mcp", "--tree", "."]}}}
```

Name the server in the agent's entry file, `AGENTS.md`, with one line; it raised recall by about a quarter
([measured](measurements/nav.md#2026-12-25-the-mcp-surfaces-experiments-1-4-and-6-on-claude-haiku)):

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

```text
hodos source refresh <git URL> --ref <ref>
```

`refresh` fetches and serves the ref's new commit; a running server answers from it at
its next call. A webhook runs it; no timer does.

## Help, colour and `hodos completion`

`hodos` alone, `hodos --help` and `hodos help [<command>]` print the commands by group; `hodos <command> --help` prints
one command. A wrong argument prints the message, the nearest valid word when one is close, and a hint to the command's
help, and exits 2.

| colour is | when |
|-----------|------|
| on | `--color always`, or `FORCE_COLOR` or `CLICOLOR_FORCE` is set and not empty |
| off | `--color never`, or `NO_COLOR` is set and not empty, or `TERM` is `dumb` |
| the terminal's | `--color auto`, the default, and none of the variables decides |

`--color` is read first, then `NO_COLOR`, then `FORCE_COLOR` and `CLICOLOR_FORCE`, then `TERM`. `--format json` and
`--format sarif` carry no escape whatever the colour.

`hodos completion bash` and `hodos completion zsh` print a script that completes the commands, the gates under
`check` and the options. Source it from the shell's startup file; the distribution holds the same scripts, see
[installation](installation.md#completion). Another shell exits 2.
