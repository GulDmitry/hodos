# Architecture

The map: **what kinds of thing hodos has, and where a new one goes.** Rules: [`AGENTS.md`](AGENTS.md); behaviour:
[`openspec/specs/`](openspec/specs/README.md); why: [`docs/decisions/`](docs/decisions/README.md).

Status is on the map: *built* means built and tested, *planned* names its backlog task's subject.

## The kinds

Anything hodos does is one of the kinds: one interface in `core`, one folder of implementations.
**If something fits no kind, the kind is missing. Add a kind, never an exception.**

| kind | its one job | interface | implementations | state |
|------|-------------|-----------|-----------------|-------|
| gate | one deterministic check over a tree: findings, or none | `core/gate/Gate` | `check/` | built: `LinksGate`, reading the graph; planned: reachability, index, shape, budgets, symbols |
| tree | the graph a run reads and what else the tree holds | `core/port/SpecTree` | `adapter/filesystem/` | built: `DirectoryTree`, leaving out what `GitIgnore` matches |
| graph | the typed nodes, edges, scopes and source spans every gate and verb reads ([0008](docs/decisions/0008-one-typed-graph-built-by-format-profiles.md)) | `core/graph/Graph` | `core/graph/` | built: `Graph`, `GraphBuilder`; planned: scopes, resolution |
| format | one specification format read into the graph: a profile, data, plus named hooks | `core/profile/Profile` | `adapter/markdown/`, `adapter/profile/`; planned: the built-in OpenSpec profile | built: `MarkdownReader`, `DocumentTreeBuilder`, `Profiles`, `ProfileLoader`; planned: the profile engine |
| configuration | the values a user sets for a tree, read from its `hodos.yml` ([0012](docs/decisions/0012-the-configuration-is-one-file-at-the-root-of-the-tree.md)) | `core/config/Configuration` | `adapter/config/` | built: `ConfigurationReader` |
| layer adapter | facts from an artefact beyond specs: OpenAPI, SQL, entities, i18n | planned in `core/port/` | planned in `adapter/<layer>/` | planned |
| index | the compiled retrieval structure and its four verbs ([0009](docs/decisions/0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md)) | planned in `core/index/` | planned in `index/` | planned |
| advice | one recommendation derived from findings and graph metrics | planned in `core/` | planned | planned |
| model | one call to a language model | planned in `core/port/` | planned in `adapter/<vendor>/` | planned |
| scorer | a navigation run scored against its case | planned in `nav/` | planned | planned |
| command | one verb of the command line | picocli's | `cli/` | built: `check links` |

## The rings

Each ring is a Gradle module, so the dependency rule is the compiler's ([0001](docs/decisions/0001-the-rings-are-modules.md)).

```text
cli ──► check ──► core
 │                 ▲
 ├────► nav ───────┤
 └────► adapter ───┘
```

| module | holds | may see |
|--------|-------|---------|
| `core` | the finding (`model/`), the configuration (`config/`), the graph (`graph/`), the neutral document tree (`tree/`), the profile (`profile/`), the ports (`port/`), the kinds' interfaces (`gate/`) | the JDK, JSpecify |
| `check` | the gates | `core` |
| `nav` | the navigation run and its scorer | `core` |
| `adapter` | the filesystem, the configuration file, each format, each model vendor | `core`, its own libraries |
| `cli` | the commands and the assembly: the only place a gate meets an adapter | every ring, picocli |

- `RingsTest` pins the same borders on the compiled classes, and that no ring or package forms a cycle.
- A library belongs to one ring: commonmark, jsoup, Jackson, RE2/J, json-schema-validator and JGit's ignore rules to
  `adapter`; picocli and the SLF4J no-op binding, which silences the logging of the last two, to `cli`.

## Where a new thing goes

| you add | it goes |
|---------|---------|
| a gate | a class in `check/` implementing `Gate`, a subcommand in `cli/`, a requirement in the [`check`](openspec/specs/check/spec.md) spec |
| a fact a gate needs from a document | a node, edge or diagnostic of the graph, emitted by the format in `adapter/` |
| a specification format | a package in `adapter/`, chosen by configuration; no other ring learns its name |
| a model vendor | a driver in `adapter/<vendor>/` behind the model port ([0004](docs/decisions/0004-model-calls-go-through-a-port.md)) |
| a configuration key | a component of `core/config/Configuration` and a key read by `ConfigurationReader`, landing with the unit that reads it, its default in that unit's requirement |
| a command or an option | a class in `cli/`; it assembles, it decides nothing a gate could decide |
| a rule about the code itself | a rule test in `cli/src/test/java/dev/hodos/rules/`, named in `AGENTS.md` |
| a linter rule turned off | its row in `gradle/linters.tsv` |
| an architectural decision | the next record in [`docs/decisions/`](docs/decisions/README.md) |

## The build

- `./gradlew gate` is the one gate, locally and in CI: every module's `build`, `checkLicences`, `openspecValidate`, `:cli:checkOwnLinks`.
- `build-logic/` is an included build with two plugins: `hodos.conventions` for every module, `hodos.root` for the root alone.
- `hodos.conventions` gives every source set the same chain ([0002](docs/decisions/0002-the-linter-stack.md)):

| step | tool | fails on |
|------|------|----------|
| layout | Spotless, google-java-format | a file not laid out; a local build lays it out first, CI only checks |
| compile | javac `-Xlint:all -Werror`, Error Prone, NullAway in JSpecify mode | any warning, any unannotated null |
| style | Checkstyle, Google checks | any warning |
| design | PMD, every Java category | any violation |
| tests | JUnit, AssertJ, jqwik | a red test |
| coverage | JaCoCo | a module under 0.80 line coverage |
| rules | ArchUnit rule tests in `cli` | a ring, static-state, collaborator, scope, linter-register or warning-register breach |

- `./gradlew pitest` mutates every module; it is not part of `gate`, and a survivor is judged by whoever wrote its line.
- Versions live in `gradle/libs.versions.toml`; every configuration is locked (`gradle.lockfile`, `buildscript-gradle.lockfile`)
  and every artifact verified (`gradle/verification-metadata.xml`).
- After a dependency change: `./gradlew resolveAndLockAll --write-locks`, then
  `./gradlew --write-verification-metadata sha256 gate pitest`.
- `cyclonedxBom` writes the SBOM of what ships; `checkLicences` fails on a licence outside `build-logic/allowed-licences.txt`.
- `.tool-versions` names the Java version the toolchain uses.
- The distribution is a JVM application today ([0007](docs/decisions/0007-the-cli-ships-on-the-jvm-first.md)).
- Every workflow under `.github/workflows/` pins each action to a commit, grants no permission above its jobs' own, and has a timeout:

| workflow | runs on | does |
|----------|---------|------|
| `ci.yml` | a pull request, a push to `main` | `gate`, the one required check; `dependency review` refuses a request adding a vulnerable dependency |
| `codeql.yml` | a pull request, a push to `main` or `release`, weekly | CodeQL over the Java sources, compiled by Gradle, and over the workflows |
| `scorecard.yml` | a push to `main`, a branch-protection change, weekly | OpenSSF Scorecard, published, its SARIF in the Security tab |
| `nightly.yml` | nightly, on demand | `pitest` with its reports kept; `gate --rerun-tasks` with no cache, both on the head of `release` |
| `secret-scan.yml` | a pull request, a push to `main` or `release` | gitleaks over every commit |

- Renovate alone proposes version bumps, actions included (`renovate.json`); there is no Dependabot configuration.
