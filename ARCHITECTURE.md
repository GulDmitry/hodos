# Architecture

The map: **what kinds of thing hodos has, and where a new one goes.** Rules: [`AGENTS.md`](AGENTS.md); behaviour:
[`openspec/specs/`](openspec/specs/README.md); why: [`docs/decisions/`](docs/decisions/README.md).

Status is on the map: *built* means built and tested, *planned* names its spec requirement.

## The kinds

Anything hodos does is one of the kinds: one interface in `core`, the folders its row names.
**If something fits no kind, the kind is missing. Add a kind, never an exception.**

| kind | its one job | interface | implementations | state |
|------|-------------|-----------|-----------------|-------|
| gate | one deterministic check over a tree: findings (`core/finding/Finding`) and notices (`GateResult`), or none | `core/gate/Gate` | `check/` | built: `AdvisoryGate` (demotes any gate to advisory), `LinksGate`, `StructureGate`, `ReachableGate`, `SizeGate`, `CitedLinesGate`, `LeakGate`, `HiddenGate` (its comment lint advisory until set gating), `AgentsGate`, `ReferencesGate`, `ShapeGate`, `DuplicatesGate`, `IndexGate`, `TermsGate`, `SupersessionGate`, `SymbolsGate`, `StatesGate`, `OutcomesGate`, `NavigabilityGate` (its findings advisory until set gating). Layer gates: `OperationsGate`, `RulesGate` (SHACL shapes through `core/port/Shapes`, run by `adapter/rdf/JenaShapes`), `FieldsGate`, `RemovedGate`, `EnumsGate`, `CopyGate`. `AnchorsGate`, `AppIndexGate`, `ArchitectureDriftGate`, `CommandsGate`, `CorrespondenceGate`, `CyclesGate`, `EvidenceGate`, `GeneratedGate`, `LayerSeparationGate`, `MarkersGate`, `PatternsGate`. `ModelCheck`, no gate: `hodos check meaning`, through `core/port/Model`, its precision in `adapter/json/PrecisionFile`; `DriftGate` (advisory unless `drift.gating`) and `StampsGate`, needing two revisions, built by `cli/compose/ChangeGates` |
| symbols | which backticked words are code symbols, where a source root declares one, which globs match a file | `core/port/Symbols` | `adapter/java/`, `adapter/treesitter/`, `core/code/`, `cli/compose/LanguageSymbols` | built: `JavaSymbols`, JavaParser listing the declared types; `CodeTree` adds its code-symbol nodes and `governs` edges to a checked tree's graph (`CodeFacts`) |
| tree | the graph a run reads and what else the tree holds: a page's text and neutral tree, the kinds its format gives | `core/port/SpecTree` | `adapter/filesystem/`, `core/port/ForwardingSpecTree` (the one base of a wrapper), `core/port/RewritingSpecTree` (the base of a wrapper that changes the graph, which builds it once), `core/port/PagedRewritingTree` (the same over a `PagedTree`, which stays paged), `core/cache/AskedTree`, `core/code/CodeTree`, `core/layer/LayerTree`, `nav/StoreSlice`, `nav/ablate/MutatedTree` | built: `DirectoryTree`, leaving out what `GitIgnore` matches and `GitAttributes` marks generated; `TreeFiles`, the files a glob resolves to; `KeptTree`, the one graph and page trees of a run. `EntryFiles` reads the entry files in dot folders; `adapter/markdown/Comments` a page's comments |
| mutator | a page's text rewritten in its format, so a defect injected in memory reads as written | `core/port/Mutator` | `adapter/markdown/`, `nav/ablate/` | built: `MarkdownMutator`; `Injection` applies one of eight `Injector`s through it into a `MutatedTree` |
| baseline | the frozen findings a run leaves out | `core/port/BaselineStore` | `adapter/json/` | built: `BaselineFile`, matched by `check/Baseline` |
| change | two revisions of a tree compared by canonical id: what changed, drift, review stamps, impact ([0025](docs/decisions/0025-a-change-is-two-graphs-compared-by-canonical-id.md)) | `core/change/Revision`, `core/port/StampStore` | `core/change/`, `adapter/filesystem/`, `adapter/json/` | built: `GraphDiff`, `Fingerprints`, `Stamps`, `Impact`; `GitRevisions` writes a revision and lists the touched paths, `StampsFile` keeps `hodos-stamps.json` |
| graph | the typed nodes, edges, scopes and source spans every gate and verb reads ([0008](docs/decisions/0008-one-typed-graph-built-by-format-profiles.md)) | `core/graph/Graph` | `core/graph/` | built: `Graph`, `GraphBuilder`, `ScopeGraph`, `Resolver` |
| format | one specification format read into the graph: a profile, data, plus named hooks (`adapter/profile/hook/Hook`) | `core/profile/Profile` | `adapter/markdown/`, `adapter/profile/` (by stage: `adapter/profile/role/`, `adapter/profile/select/`, `adapter/profile/node/`, `adapter/profile/declare/`, `adapter/profile/mention/`, `adapter/profile/manifest/`, `adapter/profile/load/`, `adapter/profile/lint/`, `adapter/profile/hook/`, `adapter/profile/coverage/`, `adapter/profile/suggest/`, `adapter/profile/text/`), `adapter/src/main/resources/profiles/`, `adapter/openspec/`, `adapter/rdf/` | built: `MarkdownReader`, `DocumentTreeBuilder`, `Profiles`, `ProfileLoader`, `ProfileReader` (stages `TreeNodes`, `FileNodes`, `Links`), `Fixtures`, `GraphYaml`, `RuleCoverage`, `Unmatched`; the built-in profile `openspec` with its fixtures and its three hooks `CapabilityPurpose`, `ScenarioClauses`, `ChangeDeltas` |
| configuration | the values a user sets for a tree, read from its `hodos.yml` ([0012](docs/decisions/0012-the-configuration-is-one-file-at-the-root-of-the-tree.md)) | `core/config/Configuration` | `adapter/config/`, `adapter/yaml/` | built: `ConfigurationReader`, a key it lacks taken from the profile's `ProfileDefaults` |
| layer adapter | the nodes and parse diagnostics of one layer beside the specs: OpenAPI, SQL, entities, i18n ([0018](docs/decisions/0018-a-layer-adds-its-facts-after-the-specs-are-resolved.md)) | `core/port/LayerSource` | `adapter/openapi/`, `adapter/asyncapi/`, `adapter/sql/`, `adapter/i18n/`, `adapter/proto/`, `adapter/bpmn/`, `adapter/graphql/`, `adapter/java/`, `adapter/structurizr/`, `adapter/treesitter/`, `core/layer/` | built: `OpenApiLayer` (swagger-parser, `OperationSpans`; schema properties by `SchemaFields`), `SqlLayer` (JSqlParser over the migrations), `EntityLayer` (JavaParser), `AsyncApiLayer` (Jackson), `ProtoLayer` (protobuf-java over a descriptor set). Also `CatalogLayer` (JSON by Jackson, properties by the JDK), `RouteInventory` (UI states from YAML); `FileFacts` reads a layer's files once. A field node holds its value set. `LayerTree` adds each configured layer's facts and the `specifies` edges of the operations and fields a requirement names (key `layers`) |
| index | the compiled retrieval structure and its five verbs ([0009](docs/decisions/0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md)), kept by `core/index/IndexStore` | `core/index/Index` | `core/index/`, `adapter/index/`, `adapter/mcp/`, `adapter/source/` | built: `IndexCompiler`, `Summary`, `FlatIndex`, `LlmsTxt`, `IndexFolder`, `FreshIndex`, `Search`, `Synonyms`, `Open`, `Neighbours`, `Capped`, `Continuation`, `Routes`, `Verbs` (the five verbs once), `ToolServer` (the MCP server over them, both eras), `HttpEndpoints` (each tree at `/<name>/mcp`), `GitSource` (a git URL at a ref) |
| app index | what a user can do in an application: a card per requirement naming an operation or a UI state, each step with its effect, kept by `core/port/AppIndexStore` | `core/appindex/AppIndex` | `core/appindex/`, `adapter/appindex/`, `check/`, `nav/`, `adapter/nav/` | built: `AppIndexCompiler`, `Effects`, `TaskLines`, `CardText`, `AppIndexFolder`, `AppIndexGate`, `AppIndexScore`, `AppIndexResults` |
| organization | one tree of stores over mounted repositories and an architecture model: facts read from code, pages generated, drafts accepted | `core/org/Organization` | `core/org/`, `adapter/structurizr/`, `adapter/treesitter/`, `adapter/graphql/`, `adapter/bpmn/`, `adapter/scip/`, `adapter/org/`, `adapter/filesystem/`, `check/`, `cli/` | built: `WorkspaceLayer`, `MountedTree`, `Ownership`, `Calls`, `OrgPages`, `OrgFolder`, `Drafts`, `Acceptance`, `GeneratedGate`, `CorrespondenceGate`, `EvidenceGate` |
| cache | a pure result kept between runs of one tree, keyed by what it reads ([0021](docs/decisions/0021-hodos-keeps-pure-results-between-runs.md)) | `core/port/Cache` | `core/cache/`, `adapter/cache/`, `adapter/java/`, `cli/` | built: `CacheFolder`, `NoCache`, `RunKey`, `AskedTree`, `DeclaredTypes`, `CachedGates`, `CacheAssembly` |
| advice | recommendations derived from a tree and its gates' findings, each naming its evidence or `unmeasured` | `core/advise/Recommender` | `advise/`, `adapter/advise/`, `adapter/json/` | built: `Advice` (the order and the text), `SplitNodeRecommender`, `FlattenIndexRecommender`, `AdviceJson`; `Reviews` and `ReviewJson` (each finding beside its advice) |
| model | one turn of a language model: a conversation, its tools and the time left in, the next turn and its token counts out | `core/port/Model` | `nav/`, `check/KeptVerdicts`, `core/nav/KeptModel`, `adapter/claudecli/`, `adapter/openaicompatible/`, `adapter/anthropic/`, `adapter/http/`, `adapter/model/` | built: `Oracle`, the gold as a model. `ClaudeCliModel`, the `claude` command as a model. `KeptVerdicts`, a model whose turns a `Cache` keeps between runs. `KeptModel`, a model whose turns an `Answers` folder keeps, built from the key `model.answers`. `OpenAiCompatibleModel` and `MessagesModel` over the JDK's HTTP client (`Http`, `JdkHttp`, `ModelEndpoint`), the one `adapter/model/ModelDrivers` builds from the key `model` |
| scorer | a navigation run scored against its case | `nav/Scorer` | `nav/`, `adapter/nav/`, `adapter/json/`, `adapter/filesystem/` | built: `NavRun` over one arm's `ArmTools`, `Scorer`, `Report`, `CaseReader`, `NavReportJson`; `Drafter` over the `History` port (`GitHistory`), `CaseWriter`; `Bench` over `core/port/Runs`, whose thread pool `Pool` and hang guard live in `cli`, `BenchReport`, `ClusteredError`, `Spend`, `TranscriptFile`, `RunLog` |
| agent lint | the diagnostics an external linter gives on the files an agent loads first ([0022](docs/decisions/0022-an-external-linter-is-a-program-behind-a-port.md)) | `core/port/AgentLint` | `adapter/agnix/`, `adapter/process/` | built: `AgnixLint` over `Program` (no shell, a time limit) or a recorded report, read by `AgnixReport`; built in `cli/compose/AgentsAssembly` |
| test run | the tests a configured command runs on a copy of the tree, a diff applied: each test's outcome | `core/port/TestRun` | `adapter/process/`, `adapter/diff/` | built: `CommandTestRun` reading JUnit XML reports, `UnifiedDiff` (JGit); `Proof` judges a scenario by it, its mutants kept by `adapter/json/MutantFile` |
| report | the findings of a run written in a format a tool reads | `core/finding/Finding` | `adapter/sarif/`, `adapter/json/` | built: `FindingsSarif`, `GateResultsJson` |
| build targets | the commands and build tasks a tree declares, so a cited command is checked against them | `core/port/BuildTargets` | `adapter/targets/` | built: `BuildDeclarations`, `CitedExtensions`, `ShellWords`, `TextTargets` |
| command | one verb of the command line | picocli's | `cli/` | built: `check`, `check <gate>`, `diff`, `impact`, `advise`, `review`, `profile test`, `profile suggest`, `index`, `route`, `search`, `open`, `neighbours`, `export llms-txt`, `app-index`, `app-index score`, `org generate`, `org draft`, `org accept`, `org coverage`, `mcp`, `serve`, `source refresh`, `nav run`, `nav draft`, `nav bench`, `nav score`, `nav ablate`, `proof`, `proof accept` |

## The rings

Each ring is a Gradle module, so the dependency rule is the compiler's ([0001](docs/decisions/0001-the-rings-are-modules.md)).

```text
cli ──► check ──► core
 │                 ▲
 ├────► nav ───────┤
 ├────► advise ────┤
 ├────► proof ─────┤
 └────► adapter ───┘
```

| module | holds | may see |
|--------|-------|---------|
| `core` | the finding (`finding/`), the configuration (`config/`), the graph (`graph/`), a layer's facts in it (`layer/`), the document tree (`tree/`), the profile (`profile/`). Also the navigation case, turn and score (`nav/`), the app index (`appindex/`), the token count and the capped, continued answer (`page/`), the advice kind (`advise/`), the ports (`port/`), the kinds' interfaces (`gate/`) | the JDK, JSpecify |
| `check` | the gates | `core` |
| `nav` | the navigation run and its scorer | `core` |
| `advise` | the recommenders ([0017](docs/decisions/0017-advise-is-a-ring-that-sees-core-alone.md)) | `core` |
| `proof` | the verdict per scenario from a mutant and the tests ([0019](docs/decisions/0019-proof-is-a-ring-that-advises-until-its-precision-is-measured.md)) | `core` |
| `adapter` | the filesystem, the configuration file, each format, each model vendor | `core`, its own libraries |
| `cli` | the commands and the assembly: the only place a gate meets an adapter; what the command line owes its user is the [`cli`](openspec/specs/cli/spec.md) spec | every ring, picocli |

- `RingsTest` pins the same borders on the compiled classes, and that no ring or package forms a cycle.
- `mutation-scope` is the PIT filter of changed lines, loaded by the `pitest` task alone ([0030](docs/decisions/0030-mutants-are-judged-on-changed-lines-only.md)).
- `rules` sits beside them too: the rule tests, test sources only; it sees `core` and `adapter`, no ring sees it, and
  `hodos.rule-inputs` hands it the build's facts ([0031](docs/decisions/0031-the-rule-tests-are-a-module-beside-the-rings.md)).
- `build-tools` sits beside the rings: the build's checks with logic ([0013](docs/decisions/0013-build-checks-with-logic-are-a-module-outside-the-rings.md)).
- `gradle-plugin` sits beside them too: the plugin `dev.hodos` runs the distribution its build's configuration `hodos`
  resolves to, in its own JVM, so it sees no ring and no ring sees it. It is built and tested, never published
  ([0016](docs/decisions/0016-the-gradle-plugin-runs-the-distribution-in-its-own-jvm.md)).
- `harness` sits beside them too: hodos's own work loop, agent sessions back to back on a budget, started by
  `harness/bin/hodos-loop`, which restarts its JVM after an unexpected end; its state is the git-ignored `local/loop/`. It sees
  no ring, no ring sees it, and `cli` does not ship it ([0028](docs/decisions/0028-the-loop-is-a-module-beside-the-rings.md));
  what it does is the [`loop`](openspec/specs/loop/spec.md) spec.
- A library belongs to one ring. commonmark, jsoup, Jackson, RE2/J, json-schema-validator, JavaParser and JGit's ignore and
  attribute rules and clones belong to `adapter`; so do the MCP Java SDK with its Reactor, Jetty serving its servlets,
  swagger-parser with its Jackson 2, JSqlParser and Jena SHACL.
  So does the JDK's XML parser, reading JUnit reports. Picocli and the SLF4J no-op binding, which
  silences their logs, belong to `cli`; `harness` holds its own picocli and Jackson.

## Where a new thing goes

| you add | it goes |
|---------|---------|
| a gate | a class in `check/` implementing `Gate`, its id and description in `cli/compose/Gates`, a requirement in its [spec](openspec/specs/README.md), a clean and a planted-defect tree per defect class under `cli/src/test/resources/.stand/`, a dot folder so hodos's own run skips the plants |
| a fact a gate needs from a document | a node, edge or diagnostic of the graph, emitted by the format in `adapter/` |
| a specification format | a package in `adapter/`, chosen by configuration; no other ring learns its name |
| a model vendor | a driver in `adapter/<vendor>/` behind the model port ([0004](docs/decisions/0004-model-calls-go-through-a-port.md)) |
| a configuration key | a component of `core/config/Configuration` and a key read by `ConfigurationReader`, landing with the unit that reads it, its default in that unit's requirement |
| a command or an option | a class in `cli/`; it assembles, it decides nothing a gate could decide |
| a rule about the code itself | a rule test in `rules/src/test/java/dev/hodos/rules/`, named in `AGENTS.md` |
| what a Gradle build runs | `gradle-plugin/`, the task's inputs and outputs declared so an unchanged tree is up to date |
| a build check with cases to test | a class in `build-tools/`; its wiring alone in `build-logic/` ([0013](docs/decisions/0013-build-checks-with-logic-are-a-module-outside-the-rings.md)) |
| a linter rule turned off | its row in `gradle/linters.tsv` |
| a step of the work loop: a verb, a session step, a port | a class in `harness/`, its package by stream (`run` the outer loop); prompts in `harness/prompts/`, settings in `harness/loop.properties`, a script's marker in [`AGENTS.md`](AGENTS.md#code) |
| an architectural decision | the next record in [`docs/decisions/`](docs/decisions/README.md) |

## The build

- `./gradlew gate` is the one gate, locally and in CI: every module's `build`, the root's `check` (`cpdCheck`),
  `checkLicences`, `checkToolVersions`, `openspecValidate`, `:build-tools:pitestDiff`, `:build-tools:checkFixTrailers`.
  Its `:cli:checkOwn` compares hodos with the fork point `pitestDiff` resolves, an input of the task.
  It also runs `:cli:checkOwn`: every gate of `hodos check` over hodos itself, configured by its `hodos.yml`, and
  `:cli:profileTestOwn`: `hodos profile test openspec` over the built-in profile's fixtures, and `:cli:indexOwn`: `hodos index`
  over hodos's tree, failing when the flat index passes its cap.
  `:cli:adviseOwn` runs `hodos advise` over hodos's tree and fails on any recommendation it prints.
  `:cli:mcpOwn` serves hodos's tree with `check` on, fed `cli/src/own/mcp-requests.jsonl`, and fails on instructions past
  2000 characters, a tool description past 600, a refused `index` or a finding of `check`.
  These four are cacheable, keyed by the tree they read and the CLI's classpath: an unchanged tree reuses their report.
  They run hodos's own cache in `.hodos/cache/`, no input of theirs; `-PnoCache`, which the release run and the nightly
  gate pass, runs them uncached.
  `GateReachTest` fails on a verification task of any project the gate does not reach.
  CI installs the OpenSpec CLI and the agnix release `hodos.yml` pins, each by npm, bumped by the refresh.
- `build-logic/` is an included build with three plugins: `hodos.conventions` for every module, `hodos.root` and
  `hodos.duplication` for the root alone.
- `hodos.conventions` gives every source set the same chain ([0002](docs/decisions/0002-the-linter-stack.md)):

| step | tool | fails on |
|------|------|----------|
| layout | Spotless, google-java-format | a file not laid out; a local build lays it out first, CI only checks |
| compile | javac `-Xlint:all -Werror`, Error Prone, NullAway in JSpecify mode | any warning, any unannotated null |
| style | Checkstyle, Google checks | any warning |
| design | PMD, every Java category | any violation |
| tests | JUnit, AssertJ, jqwik | a red test |
| coverage | JaCoCo | a module under 0.80 line coverage; a class with a branch no test reaches |
| duplication | CPD (`de.aaschmid.cpd`), from the root over every source set | a block of 74 tokens or more copied |
| rules | rule tests in `rules`, ArchUnit and file scanners | a breach of a rule `AGENTS.md` or [`testing`](docs/rules/testing.md) names by its test |

- A module's `test` runs the tests alone: Checkstyle, PMD and JaCoCo hang on `check`, which `gate` reaches, so the
  inner loop skips them ([measured](docs/measurements/tests.md#2026-12-25-linters-off-the-test-path), `GateReachTest`).

- `gate` runs `pitestDiff`: PIT mutates the changed lines only, by the tests named after their class, and fails on a
  survivor there; an equivalent mutant is a row of `gradle/mutants.tsv` with its reason. A row whose mutant ran and
  was killed fails. Every `test` ends in it, except a `--tests` run ([0030](docs/decisions/0030-mutants-are-judged-on-changed-lines-only.md)).
- The base of a change is `-PpitestBase`, else `origin/main`, locally as in CI, with the working tree; the diff starts at
  the merge base. A plain `./gradlew pitest` then mutates the changed lines alone; `-PpitestBase=HEAD` on a clean
  checkout is the whole run, `nightly.yml`'s report.
- `-Pquick` turns off property tests, JaCoCo and `pitestDiff`: the turbo commit gate's; the end gate never takes it.
  `-PnoMutation` turns off `pitestDiff` alone: the `gate` job of CI passes it, and the `mutation` job runs `:build-tools:pitestDiff`.
- `checkFixTrailers` judges the commits since the same merge base: a fix without its postmortem trailers fails
  ([`spec-changes`](openspec/specs/spec-changes/spec.md)).
- `:build-tools:testsFor` prints the `./gradlew` line of the tests a change reaches. `:build-tools:hotSpots` fails a class with
  more fix commits in the last 300 commits than `hotSpots.max`, or fewer (a ratchet). `:build-tools:mutationScore` prints the
  score of a whole `pitest` run. `:build-tools:measurementsIndex` renders `docs/measurements.md` from the topic pages and
  fails a differing index, and `build-tools`'s `check` depends on it, so `gate` runs it.
- `./gradlew :<module>:reproduce -PtestClass=<class>` (group `help`) repeats one test class within a bound
  ([`flaky-tests`](docs/rules/flaky-tests.md)).
- Versions live in `gradle/libs.versions.toml`; every configuration is locked (`gradle.lockfile`, `buildscript-gradle.lockfile`)
  and every artifact verified (`gradle/verification-metadata.xml`).
- After a dependency change: `./gradlew resolveAndLockAll --write-locks`, then
  `./gradlew --write-verification-metadata sha256 gate pitest`.
- `cyclonedxBom` writes the SBOM of what ships; `checkLicences` fails on a licence outside `build-logic/allowed-licences.txt`.
- `.tool-versions` names the Java version the toolchain uses.
- The distribution is a JVM application ([0007](docs/decisions/0007-the-cli-ships-on-the-jvm-first.md)); `:cli:nativeCompile`
  (`org.graalvm.buildtools.native`, GraalVM from `GRAALVM_HOME`) builds it as an experimental binary too
  ([0020](docs/decisions/0020-a-tag-releases-the-distribution-and-native-binaries-on-github.md)), its reflection from picocli's
  annotation processor, the reachability metadata repository and `cli/src/main/resources/META-INF/native-image/`
  (`NativeMetadataTest`). `:cli:nativeSmokeTest` (group `build`, outside `gate`) runs the `native`-tagged tests: the
  binary against the JVM distribution over every gate fixture.
- Every workflow under `.github/workflows/` pins each action to a commit, grants no permission above its jobs' own, and has a timeout
  (`WorkflowsTest` pins the commits and the timeouts):

| workflow | runs on | does |
|----------|---------|------|
| `ci.yml` | a pull request, a push to `main` | `gate -PnoMutation`, the one required check, over the whole history its merge base needs. `mutation` runs `:build-tools:pitestDiff` against `origin/main`, not required. `native` builds the binary on Linux and runs `nativeSmokeTest`. `dependency review` refuses a request adding a vulnerable dependency, and runs only when the request's diff touches a lockfile, `gradle/libs.versions.toml` or `gradle/verification-metadata.xml`: a per-push check reads no live data a request did not change |
| `codeql.yml` | a pull request, a push to `main` or `release`, weekly | CodeQL over the Java sources, compiled by Gradle, and over the workflows |
| `scorecard.yml` | a push to `main`, a branch-protection change, weekly | OpenSSF Scorecard, published, its SARIF in the Security tab |
| `nightly.yml` | nightly, on demand | the whole `pitest -PpitestBase=HEAD`, its reports kept and no verdict taken. `gate --rerun-tasks` with no cache, both on the head of `release`. `properties` runs every jqwik property at 1000 tries (`-PjqwikTries`, 50 by default). `scan` runs osv-scanner over the Gradle locks, so a vulnerability published overnight reds the nightly, never an unrelated request |
| `secret-scan.yml` | a pull request, a push to `main` or `release` | gitleaks over every commit |
| `release.yml` | a `v*` tag, on demand | the gate; then the distribution with its SBOM scanned by osv-scanner, and a binary per platform run against the JVM distribution; on a tag, `SHA256SUMS`, provenance and the SBOM attested, and a draft release ([0020](docs/decisions/0020-a-tag-releases-the-distribution-and-native-binaries-on-github.md)) |

- The refresh ([`docs/refresh.md`](docs/refresh.md), gate 6) bumps every version, actions included; no bot proposes them.
