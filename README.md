# hodos

Gates for specifications that AI agents work from.
An agent is only as good as the part of the specification it finds, so hodos checks that the specification can be found.
`hodos check` runs deterministic gates over the tree: links, anchors, reachability, the index, shape, size, code symbols.
`hodos nav` sends a small model through the specification by links alone and scores what it reached.
It reads OpenSpec first; another format is an adapter.

**Status: pre-alpha.** `hodos check` with thirteen gates and its baseline, `hodos advise`, `hodos profile test` and
`suggest`, the compiled index with `route`, `search`, `open`, `neighbours`, `export llms-txt`, `hodos mcp` and `hodos serve`, and
`hodos.yml` are built; the first measurement
of the gates is in [`docs/measurements.md`](docs/measurements.md). The roadmap is [`backlog/`](backlog/config.yml).

## Install a release

From the first release on, each [release](https://github.com/GulDmitry/hodos/releases) holds the distribution zip (JDK 25
needed), an experimental binary for Linux x64, Linux arm64 and macOS arm64 (no Java needed, may be dropped), the SBOM
and `SHA256SUMS`. Check a download:

```sh
sha256sum --check --ignore-missing SHA256SUMS
gh attestation verify hodos-linux-x64 --repo GulDmitry/hodos
```

## Install from source

You need JDK 25 and git.

```sh
git clone https://github.com/GulDmitry/hodos.git
cd hodos
./gradlew :cli:installDist
cli/build/install/hodos/bin/hodos --help
```

With a GraalVM JDK 25 as `GRAALVM_HOME`, `./gradlew :cli:nativeCompile` builds `cli/build/native/nativeCompile/hodos`, a
binary that needs no Java; `./gradlew :cli:nativeSmokeTest` compares it with the JVM build. The binary is experimental
and may be dropped: on macOS arm64 it builds in about five minutes, weighs 76 MiB, starts in about 30 ms against the
JVM's second, and checks every fixture as the JVM does ([measurements](docs/measurements.md)).

## The commands

| command | what it does | state |
|---------|--------------|-------|
| `hodos check` | Deterministic gates: no model, the same tree gives the same findings. | `links`, `structure`, `reachable`, `size`, `lines`, `leaks`, `hidden`, `agents`, `references`, `shape`, `duplicates`, `index`, `terms`, `supersession`, `cycles`, `markers`, `commands`, `anchors`, `symbols`, `states`, `outcomes`, `operations`, `fields`, `removed`, `enums`, `copy`, `rules` built, `navigability` and `smells` advisory; the rest planned |
| `hodos diff` | Each requirement added, removed, changed or renamed between two revisions, by canonical id. | `<earlier> [<later>]`, `--format json` built |
| `hodos impact` | The requirements, capabilities and pages that touched files or symbols reach, each with its reason. | `<path or symbol>...`, `--since <revision>`, `--format json` built |
| `hodos check meaning` | A model judges the requirement pairs the gates leave undecided; outside `hodos check` and `gate`. | built, advisory: its precision unmeasured |
| `hodos nav` | A small model starts at the index with one tool, `open(link)`; each case is scored on recall, precision, tokens read and hops. | `nav run`, `nav draft`, `nav bench`, `nav score` and `nav ablate` built: the oracle arm, or a model through the OpenAI-compatible or Anthropic Messages driver |
| `hodos advise` | The restructurings that would clear the most findings: `split-node`, `flatten-index`; it edits nothing. | two kinds built, unmeasured; the rest planned |
| `hodos review` | Every gate and advise in one run: each finding with the recommendation clearing it beside it. | built; SARIF planned |
| `hodos proof` | A model writes a code mutant that breaks one scenario; each scenario is pinned, mislinked, unpinned or inconclusive. | built, advisory: its precision unmeasured |

### `hodos check [<gate>] [<directory>] [--format json|sarif] [--freeze] [--since <revision>] [--stamp]`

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
| `smells` | a vague word, an escape clause or an open-ended list in a requirement; advisory |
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

#### In a Gradle build

The plugin `dev.hodos` in `gradle-plugin/` adds `hodosCheck` to `check`. It runs the distribution the configuration `hodos`
holds on a Java 25 toolchain and fails on a finding. It is not published: put its jar on the build's class path.

```groovy
buildscript { dependencies { classpath files('../hodos/gradle-plugin/build/libs/gradle-plugin-0.1.0-SNAPSHOT.jar') } }
apply plugin: 'dev.hodos'
dependencies { hodos fileTree('../hodos/cli/build/install/hodos/lib') }
```

Its inputs are every file of the project but what builds and hodos write, so an unchanged tree is up to date. Its report is
`build/reports/hodos/check.txt`.

### `hodos advise [<directory>] [--format json]`

Runs every gate, keeps the findings `hodos.yml` does not exempt, frozen ones included, and prints what would clear them;
a gate's notice goes to standard error.
Each recommendation names its kind, targets, change, what it clears and its evidence; unmeasured kinds come last, under
their own heading. It writes nothing and exits 0, or 2 when it could not run.

| kind | recommends |
|------|------------|
| `split-node` | a page past its size budget divided at its parts, a node at its own sentences; requirements on shared lines given their own |
| `flatten-index` | every requirement more than one link from the `index` page linked from it directly |

### `hodos proof [<directory>]` and `hodos proof accept <scenario> [<directory>]`

For each scenario whose requirement names a code symbol, asks the model of the key `model` for a diff in git's format
breaking it. It runs `proof.command` on a temporary copy with the diff applied and reads the JUnit XML reports written.
It prints each verdict with its mutant and failed tests, writes the mutants to `.hodos/proof/`, and exits 0, or 2 when a
test fails before any mutant. `accept` stores a scenario's last mutant in `hodos-proof/`, replayed without a model while
the scenario's text is unchanged.

### `hodos review [<directory>] [--format json]`

Prints each finding `hodos check` reports, each followed by the recommendations of `hodos advise` that clear it, then the
recommendations clearing none. It analyses nothing of its own and exits as `hodos check`.

### `hodos profile test <name> [<directory>] [--coverage]`

Builds each folder under the profile's `fixtures/` and compares its graph with the folder's `expected.graph.yml`. A
profile is found in `profiles/<name>/` beside `hodos.yml`, else among the built-in ones.

```text
$ hodos profile test acme . --coverage
rows: missing node `rules.md#R12`
rule `/mentions/1` is fired by no fixture
```

Exit 0 when every fixture equals its expected graph, 1 naming each missing or extra node, edge and diagnostic, 2 when the
profile cannot load. `--coverage` lists each rule no fixture fires, by its JSON Pointer into the profile.

### `hodos profile suggest [<directory>]`

Counts the id shapes, table headers, heading numbering and first-line headers of a tree's Markdown and prints a draft
profile, each rule ending with its count; kinds and roles are guesses to edit. It writes nothing; exit 0.

The built-in profile `openspec`, the default, reads each spec's capability with its Purpose, its requirements and their
scenarios with the WHEN and THEN clauses, and each change with the requirements its deltas name.

A custom format, worked: [`examples/profiles/custom/`](examples/profiles/custom/profile.yml) reads numbered parts,
requirement rows, decision field tables, change files with local ids and a glossary, and plants four defects in its
fixture; `hodos profile test custom examples --coverage` runs it.

### `hodos index [<directory>]` and `hodos export llms-txt [<directory>]`

`hodos index` compiles the tree into `.hodos/index.json`, the same bytes on every rebuild, and prints the flat index:
one line per requirement, its id and its first `SHALL` or `MUST` sentence prefixed by its capability.

```text
$ hodos index openspec
check#requirement:a-gate-is-deterministic check: A gate SHALL read only the tree it is given and SHALL give the same findings for the same tree (`Gate`).
```

Exit 0, or 1 when the flat index passes its token cap. `hodos export llms-txt` prints the same index as llms.txt: a
title, a summary and one link per requirement; it rebuilds the index first when a source or the profile changed.

### `hodos route`, `hodos search`, `hodos open` and `hodos neighbours`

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

### `hodos mcp`

Serves `index` and the four verbs as read-only tools of an MCP server, revision 2026-07-28, stateless, over standard input
and output. A tool's text is the command's for the same arguments, `index` cut at its cap; `continue` takes a continuation id.

```json
{"mcpServers": {"hodos": {"command": "hodos", "args": ["mcp", "--tree", "."]}}}
```

Name the server in the agent's entry file, `AGENTS.md`, with one line; it raised recall by about a quarter
([measured](docs/measurements.md#2026-12-25-the-mcp-surfaces-experiments-1-4-and-6-on-claude-haiku)):

```text
Before changing code, read the specification `<name>` through its MCP tools: `route` names what a task touches, `open` reads it.
```

`--check` adds the tool `check`. `--tree` also takes a git URL, read at `--ref` (default `HEAD`) from a clone under
`--cache` (default `.hodos/sources`); a URL needing a credential is cloned by its user and served as a folder.

### `hodos serve` and `hodos source refresh`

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

## Configuration

`hodos.yml` at the root of the tree a run reads holds the values you set; without it every key has its default.

```yaml
profile: openspec          # the format the tree is written in; the default
roots: [README.md]         # path globs reachability starts from; the profile's default
site-root: .               # the folder a link starting `/` resolves from; such links are skipped without it
site-urls: ['https://example.com/acme/blob/main/']   # the site's own base URLs; none by default
exempt:                    # paths a gate leaves out, each with its reason; the profile's default
  - path: backlog/**
    gates: [reachable]     # every gate when left out
    reason: a task is read through the board
page-lines: 500            # the size budgets; these are the defaults
node-chars: 1200
sentence-words: 40
leak-terms: leak-terms.local.txt   # one term per line; must be git-ignored
index: openspec/specs/README.md    # the page listing every capability; none by default
caps:                      # the index's caps; these are the defaults
  summary-chars: 200
  flat-index-tokens: 8000
  route-tokens: 2000
  search-tokens: 2000
  open-tokens: 2000
  neighbours-tokens: 2000
  route-capabilities: 5     # the most capabilities route lists; unmeasured
  dense-nodes: 10           # the nearest nodes an embedding ranks into search; unmeasured
  index-tokens: 2000        # the cap of the index verb's answer; unmeasured
  route-requirements: 3     # the most requirement ids a route line names; unmeasured
drift: {gating: false}     # true: drift findings fail the run
navigability:              # the navigability lint; these are the defaults
  gating: false            # true: its findings fail the run
  fan-out: 50              # the most files and folders an index page links; unmeasured
code:
  sources: [src/main/java]         # where a named symbol is looked up; the default
  governs: { check: ['check/**'] } # globs per capability, each must match a file
  symbols:                         # backticked words the symbols gate leaves out
    - { word: Class, reason: a commit trailer }
layers:
  openapi: ['api/*.yaml']          # the OpenAPI descriptions `operations` and `enums` read; none by default
  migrations: ['db/*.sql']         # the SQL migrations `fields` and `enums` apply in version order; none by default
  entities: ['src/**/*.java']      # the Java sources whose `@Entity` classes `fields` and `enums` read; none by default
  asyncapi: ['events/*.yaml']      # the AsyncAPI contracts whose channels `removed` reads; none by default
  proto: ['api/*.binpb']           # the protobuf descriptor sets whose rpcs `operations` reads; none by default
  catalogs: ['i18n/*.json']        # the JSON or properties catalogs `copy` reads, locale from the file name; none by default
  routes: [ui/routes.yaml]         # the route inventory, route to state to copy key, `copy` reads; none by default
rules: ['rules/*.ttl']             # the SHACL shape files `rules` runs; none by default
locales: [en, de]                  # the locales every UI state needs its text in; none by default
enums:
  catalogs: { orders.status: order.status } # a concept's key prefix: `enums` reads the keys under it as values
meaning:                   # the model check; these are the defaults
  gating: false            # true: its findings fail the run, once its stored precision holds the floor
  floor: 0.9               # the least stored precision to gate; an estimate
proof:                     # what hodos proof runs
  command: [./gradlew, test]       # the tests, writing JUnit XML reports; none by default
  time-limit: 600          # seconds one test run may take; the default, unmeasured
nav:                       # the limits of one nav run; these are the defaults, unmeasured
  hop-limit: 12
  token-limit: 40000
  time-limit: 600          # seconds; a model call still open when it runs out is cut off
  arms: [oracle]           # what nav bench runs, the first the baseline; unique, at least one
  seeds: 3                 # runs per case and arm; three at least
  price: { input: 3, output: 15 }  # per million tokens, positive; no default, the cost is then unknown
  ceiling: { call: 0.5, run: 20 }  # the spend that ends nav bench, positive; no default
model:                     # the model every arm but the oracle calls; none by default
  driver: openai-compatible        # or anthropic-messages or claude-cli, neither ever local
  endpoint: http://localhost:11434/v1  # needed by the http drivers alone
  name: qwen3:8b
  local: true                      # default false
  key-variable: ABC_API_KEY        # the environment variable holding the key; needed when not local, but by claude-cli
  # command: claude                # claude-cli alone: the CLI, default `claude`, logged in by its own login
  # keychain: abc-claude-token     # claude-cli alone: a keychain item whose value the CLI gets as its OAuth token
embedding:                 # the model search ranks by vector too, its keys those of `model`; none by default
  driver: openai-compatible        # the only driver with embeddings
  endpoint: http://localhost:11434/v1
  name: nomic-embed-text
  local: true
corpus:
  private: false           # true: only a model marked local is called
```

The profile `openspec` roots `README.md`, every spec and every active change, and exempts archived changes; a key
written replaces that default.

A key hodos does not know, a repeated key, a value of the wrong shape, an exemption without a reason or a profile hodos
does not have exits 2 and says what is wrong. So does a cap or a nav limit of zero or less.

## Read more

- [`openspec/specs/`](openspec/specs/README.md): what hodos does, as requirements and scenarios.
- [`ARCHITECTURE.md`](ARCHITECTURE.md): the rings and where a new thing goes.
- [`CONTRIBUTING.md`](CONTRIBUTING.md), [`SECURITY.md`](SECURITY.md), [`LICENSE`](LICENSE).
