# hodos

[![ci](https://github.com/GulDmitry/hodos/actions/workflows/ci.yml/badge.svg)](https://github.com/GulDmitry/hodos/actions/workflows/ci.yml)
[![Java 25](https://img.shields.io/badge/Java-25-blue)](.tool-versions)
[![licence](https://img.shields.io/github/license/GulDmitry/hodos)](LICENSE)

Gates for specifications that AI agents work from.
An agent is only as good as the part of the specification it finds, so hodos checks that the specification can be found.
`hodos check` runs deterministic gates over the tree: links, anchors, reachability, the index, shape, size, code symbols.
`hodos nav` sends a small model through the specification by links alone and scores what it reached.
`hodos org` generates one specification of an organization from its repositories and its architecture model: a business
layer and an infrastructure layer, facts read from code, requirements written or drafted and accepted by a person.
It reads OpenSpec first; another format is an adapter.

**Status: pre-alpha.** The [feature list](docs/features.md) says what is built and what is planned.

## Install

Each [release](https://github.com/GulDmitry/hodos/releases) holds the distribution zip (JDK 25
needed), an experimental binary for Linux x64, Linux arm64 and macOS arm64 (no Java needed, may be dropped), the SBOM
and `SHA256SUMS`. Check a download:

```sh
sha256sum --check --ignore-missing SHA256SUMS
gh attestation verify hodos-linux-x64 --repo GulDmitry/hodos
```

To build from source or compile the native binary, see [`docs/installation.md`](docs/installation.md).

## A first session

1. Install: unzip a release, or `./gradlew :cli:installDist`, and put `bin/hodos` on your path; `hodos --version` prints the version.
2. Run `hodos check .` in the folder that holds the specification: exit 0 is no finding, 1 is one finding per line.
3. Read a finding: the file, the line, what is wrong and the gate that reports it.
   ```text
   openspec/specs/demo/spec.md:10: link `missing.md` reaches no file [links]
   ```
4. Keep today's findings and fail on a new one: `hodos check --freeze .` writes `hodos-baseline.json` and prints no finding.
5. Serve the specification to an agent: `hodos mcp --tree .` speaks MCP on standard input and output and prints nothing else.
   An agent enters the specification only through `hodos mcp` or the verbs `route`, `search` and `open`.
   No one rebuilds the index by hand: a verb rebuilds it when a spec or the profile changed.

What each step takes: [`docs/usage.md`](docs/usage.md); the keys of `hodos.yml`: [`docs/configuration.md`](docs/configuration.md).
In CI, run the Gradle plugin or `--format sarif`; worked trees are in [`examples/`](examples/profiles/custom/profile.yml).
Shell completion and colour: [`docs/usage.md`](docs/usage.md#help-colour-and-hodos-completion).

```mermaid
flowchart LR
  tree[specification tree] --> profile[format profile] --> graph[typed graph]
  graph --> check[hodos check: gates]
  graph --> index[compiled index]
  index --> verbs[route, search, open, neighbours]
  index --> mcp[hodos mcp]
  verbs --> agent[agent]
  mcp --> agent
```

## Commands

`hodos --help` lists them by group; each row links to its section.

| group | command | example | section |
|-------|---------|---------|---------|
| Check | `check` | `hodos check .` | [usage](docs/usage.md#hodos-check) |
| Check | `review` | `hodos review .` | [usage](docs/usage.md#hodos-review) |
| Check | `advise` | `hodos advise .` | [usage](docs/usage.md#hodos-advise) |
| Check | `diff` | `hodos diff main` | [usage](docs/usage.md#hodos-diff-and-hodos-impact) |
| Check | `impact` | `hodos impact --since main` | [usage](docs/usage.md#hodos-diff-and-hodos-impact) |
| Find | `index` | `hodos index .` | [usage](docs/usage.md#hodos-index-and-hodos-export-llms-txt) |
| Find | `route` | `hodos route "<task>"` | [usage](docs/usage.md#hodos-route-hodos-search-hodos-open-and-hodos-neighbours) |
| Find | `search` | `hodos search "<words>"` | [usage](docs/usage.md#hodos-route-hodos-search-hodos-open-and-hodos-neighbours) |
| Find | `open` | `hodos open "<id>"` | [usage](docs/usage.md#hodos-route-hodos-search-hodos-open-and-hodos-neighbours) |
| Find | `neighbours` | `hodos neighbours "<id>"` | [usage](docs/usage.md#hodos-route-hodos-search-hodos-open-and-hodos-neighbours) |
| Find | `export` | `hodos export llms-txt .` | [usage](docs/usage.md#hodos-index-and-hodos-export-llms-txt) |
| Serve | `mcp` | `hodos mcp --tree .` | [usage](docs/usage.md#hodos-mcp) |
| Serve | `serve` | `hodos serve --tree specs=.` | [usage](docs/usage.md#hodos-serve-and-hodos-source-refresh) |
| Serve | `source` | `hodos source refresh <git URL>` | [usage](docs/usage.md#hodos-serve-and-hodos-source-refresh) |
| Measure | `nav` | `hodos nav run cases` | [usage](docs/usage.md#hodos-nav) |
| Measure | `proof` | `hodos proof .` | [usage](docs/usage.md#hodos-proof) |
| Format | `profile` | `hodos profile suggest .` | [usage](docs/usage.md#hodos-profile-test) |
| Format | `app-index` | `hodos app-index .` | [usage](docs/usage.md#hodos-app-index) |
| Format | `org` | `hodos org coverage gold.tsv` | [usage](docs/usage.md#hodos-org) |
| Install | `completion` | `source <(hodos completion bash)` | [usage](docs/usage.md#help-colour-and-hodos-completion) |

What is built and what is planned: [`docs/features.md`](docs/features.md).

## The gates, and you

| hodos does | stays yours |
|------------|-------------|
| Reads every Markdown and YAML file and reports findings | Fixing a finding: hodos edits nothing |
| Gives the same findings for the same tree | The baseline: it freezes only when you pass `--freeze` |
| Names the restructuring that would clear a finding | Whether to apply it |
| Asks a model only in `nav`, `proof` and `check meaning` | The decision: a model check advises until its precision is measured |

## How hodos is tested

- Its own tree runs under every gate it ships: `./gradlew gate`, with `checkOwn` over its specs and docs.
- Rule tests pin the rules of `AGENTS.md` on the code and the tree: `rules/src/test/java/dev/hodos/rules/`.
- The stand runs `nav` cases over real corpora: `stand/cases/`, `stand/corpora.yml`, recorded transcripts.
- Mutation testing covers every changed class; an equivalent mutant is a row of `gradle/mutants.tsv`.
- Every number hodos measured about itself is in [`docs/measurements.md`](docs/measurements.md).

More in [`docs/development.md`](docs/development.md).

## What is measured

Each line links its section and its stand folder; the numbers live there.

| result | measured | section | stand |
|--------|----------|---------|-------|
| plus | Claude Haiku with the `flat` index against the bare tree: f1 +0.10 on jagt and +0.23 on hodos, fewer billed tokens on both | [nav](docs/measurements/nav.md#2026-12-28-the-three-metrics-claude-haiku-with-hodos-against-claude-haiku-on-raw-jagt-and-hodos) | [jagt](stand/measurements/2026-12-28-three-metrics-jagt/), [hodos](stand/measurements/2026-12-28-three-metrics-hodos/) |
| plus | the index folder at 10000 capabilities: a cold build in 86 s, one edited page in 26 s | [runtime](docs/measurements/runtime.md#2026-12-28-the-index-folder-at-any-size-header-block-skipping-write-per-page-scan-one-edited-page) | [any size](stand/measurements/2026-12-28-any-size/) |
| minus | the `tools` arm on hodos: f1 -0.02 against the bare tree, no win | [nav](docs/measurements/nav.md#2026-12-28-the-three-metrics-claude-haiku-with-hodos-against-claude-haiku-on-raw-jagt-and-hodos) | [hodos](stand/measurements/2026-12-28-three-metrics-hodos/) |
| minus | block skipping skipped 0 of 1475 blocks on multi-word queries | [runtime](docs/measurements/runtime.md#2026-12-28-the-index-folder-at-any-size-header-block-skipping-write-per-page-scan-one-edited-page) | [any size](stand/measurements/2026-12-28-any-size/) |
| minus | `hodos org draft` invents 17.5 % of its lines against a 6.1 % line, so it stays experimental | [organization](docs/measurements/organization.md#2026-12-26-hodos-org-draft-quality-on-haiku-over-the-synthetic-organization) | [org draft](stand/measurements/2026-12-26-org-draft-haiku/) |
| minus | two layers against one index on a private corpus: f1 +0.01 (SE 0.01), no gain | [organization](docs/measurements/organization.md#2026-12-26-the-store-arms-on-a-private-custom-format-corpus-s9) | [store arms](stand/measurements/2026-12-26-store-arms-private/) |
| open | task success of generated stores against the code alone: +0.27 with a clustered error of 0.22, within the error | [organization](docs/measurements/organization.md#2026-12-26-task-success-of-generated-stores-over-hodos-mcp-against-the-code-alone-on-the-synthetic-organization-m17) | [task success](stand/measurements/2026-12-26-org-task-success/) |

## What you keep

- Nothing is written into your tree but `.hodos/` and a file you ask for: a baseline (`--freeze`), review stamps
  (`--stamp`), an accepted proof mutant.
- `hodos check` calls no model.
- English and UTC: no code reads the machine's locale or zone.

## Documentation

| page | holds |
|------|-------|
| [Specification](openspec/specs/README.md) | what hodos does, as requirements and scenarios |
| [Features](docs/features.md) | what is built, one row per capability |
| [Installation](docs/installation.md) | from a release and from source |
| [Usage](docs/usage.md) | every command |
| [Configuration](docs/configuration.md) | every key of `hodos.yml` |
| [Development](docs/development.md) | how hodos tests itself |
| [Architecture](ARCHITECTURE.md) | the rings and where a new thing goes |
| [Decisions](docs/decisions/README.md) | why an architectural decision holds |
| [Research](docs/research/README.md) | the evidence the design rests on |
| [Measurements](docs/measurements.md) | every number hodos measured about itself |
| [Sources](docs/sources.md) | what hodos watches, with check dates |
| [Refresh](docs/refresh.md) | the monthly and pre-release procedure |
| [Contributing](CONTRIBUTING.md) | the steps of a change |
| [Security](SECURITY.md) | how to report a vulnerability |

## License

Apache License 2.0: [`LICENSE`](LICENSE).
