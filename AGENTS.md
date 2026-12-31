# hodos — rules

Gates for specifications that AI agents work from: OpenSpec first, any format through an adapter. Java 25, Gradle,
a command-line tool. **This file is `AGENTS.md`**, `CLAUDE.md` a symlink to it; nothing here is named after one vendor.

## First priority

**One source of truth, no leaking abstraction, composition pinned by small tests.** A unit knows what it needs,
never who uses it. **A check holds for all code**: every module, every source set, tests included (`CheckScopeTest`).
**A gate is deterministic**: the same tree gives the same findings; only `nav`, `proof` and the advisory model check of
[0010](docs/decisions/0010-a-model-check-advises-until-its-precision-is-measured.md) call a model, behind a port.
**The industry-standard library for a job before our own code**; own code only for what is hodos's own.
**hodos holds its own tree to every gate it ships**: each runs inside `./gradlew gate` over hodos's specs and docs
(`checkOwn`), every finding fixed, never baselined; a retrieval structure is generated from the specs, never
hand-written. **hodos's own specs are the model of what it recommends**: each passes every gate and advice hodos ships, and a
change leaves the spec it touches better than it found it.
**No tracked file names its user**: no employer, project, ticket, machine or home path.
**A smell met becomes a check in the same turn; a check red twice changes the brief, not the code**: a fix names its
`Class`, `Uncaught` and `Prevents` ([`spec-changes`](openspec/specs/spec-changes/spec.md), `checkFixTrailers`).
**Any size by design**: a spec, its index and their files may each be larger than any model's context and any one
process's memory, so one way of working serves a small tree and a giant one. The index is a search structure read only
where a query lands; the spec is loaded in chunks along the graph; the work is optimised, never refused by a token limit.
**Evidence first**: a design choice cites a paper or primary page with its check date in [`docs/research/`](docs/research/README.md),
or is marked unmeasured and gets a `nav` or fixture experiment that settles it; an unverified claim says so.

## Where things are written down

| file | holds |
|------|-------|
| `AGENTS.md` (this) | the rules you must not break, and where to read the rest |
| [`docs/use-cases.md`](docs/use-cases.md) | the scope: who uses hodos, its use cases, what it does not do; every idea is checked against it |
| [`openspec/specs/`](openspec/specs/README.md) | what hodos does, as requirements and scenarios: start at its index |
| [`ARCHITECTURE.md`](ARCHITECTURE.md) | the map: the kinds, the rings, where a new thing goes, the build |
| [`docs/rules/`](docs/rules/style.md) | [style](docs/rules/style.md), [testing](docs/rules/testing.md), [flaky tests](docs/rules/flaky-tests.md) and [CI](docs/rules/ci.md) with its divergence register, each convention with its why |
| [`docs/decisions/`](docs/decisions/README.md) | why an architectural decision holds, and what reopens it |
| [`docs/research/`](docs/research/README.md) | the evidence the design rests on, dated, each claim confirmed or marked unverified |
| [`docs/sources.md`](docs/sources.md) | what hodos watches: peers, upstream, paper queries, cited papers, technologies, each with its check date |
| [`docs/refresh.md`](docs/refresh.md) | the monthly and pre-release procedure: its gates in order, and what a finding becomes |
| [`docs/measurements.md`](docs/measurements.md) | every number hodos measured about itself, dated, newest first, with what it led to |
| `backlog/` | local, untracked from 0.1.0: the open work on this machine, in order, each task with its spec requirement |
| [`docs/features.md`](docs/features.md) | what is built, one row per capability, with its state |
| [`docs/usage.md`](docs/usage.md), [`docs/configuration.md`](docs/configuration.md), [`docs/installation.md`](docs/installation.md) | every command, every `hodos.yml` key, how to install from a release or from source |
| [`docs/development.md`](docs/development.md) | how hodos tests itself: an index over the gate, the rule tests, the stand, mutation and measurements |
| `site/` | the public page |
| `harness/` | the work loop that runs agent sessions on this repository: its launcher `harness/bin/hodos-loop`, its prompts, its code and tests |
| [`README.md`](README.md), [`CONTRIBUTING.md`](CONTRIBUTING.md), [`SECURITY.md`](SECURITY.md) | what a human installing or contributing needs |

**A task continues what exists; a new decision is the owner's, and its record lands in the commit taking it.**
**A behaviour change carries its `openspec/changes/<task>/`** ([`spec-changes`](openspec/specs/spec-changes/spec.md)).

## Read before you plan or change

| about to touch | read first |
|----------------|------------|
| a new idea, feature or task | [`docs/use-cases.md`](docs/use-cases.md): the use case it serves, and no line of what hodos does not do |
| a gate, a finding, `hodos check` | [`check`](openspec/specs/check/spec.md), [`links`](openspec/specs/links/spec.md) for `links` and `reachable`, [`agent-files`](openspec/specs/agent-files/spec.md) for `hidden` and `agents`, [0010](docs/decisions/0010-a-model-check-advises-until-its-precision-is-measured.md) |
| a contradiction, a gap, a cross-layer check (states, contracts, schema, copy) | [`consistency`](openspec/specs/consistency/spec.md), [consistency research](docs/research/consistency.md) |
| the graph, a node or edge kind, name resolution | [`graph`](openspec/specs/graph/spec.md), [0008](docs/decisions/0008-one-typed-graph-built-by-format-profiles.md) |
| a format, a profile, a hook | [`profile`](openspec/specs/profile/spec.md), [profile research](docs/research/format-profiles.md) |
| the index, search, an MCP tool, `route`/`open`/`neighbours` | [`index`](openspec/specs/index/spec.md), [`mcp`](openspec/specs/mcp/spec.md), [0009](docs/decisions/0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md), [retrieval research](docs/research/retrieval.md) |
| a recommendation, `hodos advise` | [`advise`](openspec/specs/advise/spec.md) |
| a case, a model call, a score, `hodos nav` | [`nav`](openspec/specs/nav/spec.md), [`stand`](openspec/specs/stand/spec.md) for `ablate`, `ceiling` and a comparison, [0004](docs/decisions/0004-model-calls-go-through-a-port.md), [`retrieval`](docs/research/retrieval.md#hodos-nav-evaluation) |
| a research note, a new design question | [`docs/research/`](docs/research/README.md): research before design, the question answered from primary sources |
| a spec, a change, a task's `Spec` | [`spec-changes`](openspec/specs/spec-changes/spec.md) |
| a module, a package, a dependency, a new kind | [`ARCHITECTURE.md`](ARCHITECTURE.md) |
| a Gradle file, `build-logic/`, a linter rule, CI | [`ARCHITECTURE.md`](ARCHITECTURE.md#the-build), [0002](docs/decisions/0002-the-linter-stack.md) |
| a test | [`docs/rules/testing.md`](docs/rules/testing.md) |
| a comment, a doc, the shape of a class | [`docs/rules/style.md`](docs/rules/style.md) |

## Code

- Gradle, **Groovy DSL only**. Never Maven, never Kotlin, `.kts` included.
- **The rings are modules**: `core` sees nothing, `check` and `nav` see `core`, `adapter` sees `core`, `cli` sees all (`RingsTest`); a class of `cli` that implements a port lives in `cli/compose`
  (`CompositionsTest`); an `adapter` package serves one kind (`AdapterPackagesTest`).
- **Only `adapter` names a format or a vendor** (`FormatNamesTest`). `core` imports the JDK and JSpecify alone.
- **A model is called through a port in `core`**, its driver in `adapter`, chosen by configuration, never guessed.
- **No static state**: a static field is final and holds no collection or array (`StaticStateTest`).
- **Three collaborators per class at most**; a value record is exempt (`CollaboratorsTest`).
- **A compiler or Gradle warning fails the build**: fixed, never suppressed without its reason; only upstream's go in
  `build-logic/accepted-warnings.txt`, each row naming what ends it (`AcceptedWarningsTest`).
- **A linter rule is on, or has one row in `gradle/linters.tsv`** naming its owner or its reason (`LintersTest`).
- **A suppression names its reason on its own line**; zero is the target.
- **Every dependency is locked and verified**: a version lives in `gradle/libs.versions.toml`, its lock and checksum beside the build.
- **A script under `harness/bin/` carries the line `# hodos harness` first, after a shebang, never a line `# harness`**:
  jagt's harness gate claims that line (`LoopScriptsTest`).
- **English and UTC only**: no code reads the machine's locale or zone; the one clock is built in `cli`, passed in as the JDK's
  `InstantSource`, used only to measure a limit, never written into output.
- Static ID and test-tag syntax is OpenSpec's: hodos reads it, never invents its own
  ([0005](docs/decisions/0005-static-id-checks-go-upstream-first.md)).

## Tests

- **Every test pins a business case**, named as one: a spec scenario's WHEN and THEN ([`testing`](docs/rules/testing.md)).
- **`./gradlew gate` is what a change must pass**: every module built and checked, licences, specs, hodos over its own tree.
- **Every fixed bug gets a regression test, verified red** by reverting the fix and running it.
- **A test shares a builder, a fake or a file scanner, nothing else**: no helper method, no logic.
- **A test builds a class through the constructor production uses.**
- A cached green is not a run: `--rerun-tasks` before a release.

## Git

- Work lands on `release`; `main` moves by a green pull request.
- **Never `git add -A`**: stage explicit paths.
- **No git hook in the repository, ever.**
- **One task, one commit**: its features, fixes, measurements and every defect or gap found on the way fold into it, never a
  new task or a commit of their own. While it runs, a step lands as `git commit --fixup` of the task's commit, so a refusal
  loses one step at most; closing the task squashes them into one before the owner pushes.

## Writing

- **Write less than feels complete**: one fact per line, a decision plus one clause of why.
- **Comments default to none**: one non-obvious WHY at most, never in a test; a Javadoc only on a `core` port or kind.
- **Never cite a line number**; name the file, the symbol or the rule.
- **Never a real ticket key, project name or issue title**, fixtures included: invent `ABC-42`.
- **A private corpus never reaches a tracked file**: no path, name, id, excerpt or case drawn from it; only aggregate scores, and a
  fixture is synthetic, written in its shape.
- **English only.** Markdown at about 120 columns.
- **What is still open is a list**: one `OPEN QUESTIONS:` line ends a report.

## Build and run

```sh
./gradlew gate
./gradlew :cli:installDist
cli/build/install/hodos/bin/hodos check links .
```
