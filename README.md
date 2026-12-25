# hodos

[![ci](https://github.com/GulDmitry/hodos/actions/workflows/ci.yml/badge.svg)](https://github.com/GulDmitry/hodos/actions/workflows/ci.yml)
[![Java 25](https://img.shields.io/badge/Java-25-blue)](.tool-versions)
[![licence](https://img.shields.io/github/license/GulDmitry/hodos)](LICENSE)

Gates for specifications that AI agents work from.
An agent is only as good as the part of the specification it finds, so hodos checks that the specification can be found.
`hodos check` runs deterministic gates over the tree: links, anchors, reachability, the index, shape, size, code symbols.
`hodos nav` sends a small model through the specification by links alone and scores what it reached.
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

## Key features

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

- Gates that find a broken link, an unreachable page, an oversized node, a leak, a symbol no code declares.
- Gates across layers: states, operations, fields, enums and UI copy against the specification.
- A baseline: freeze today's findings, fail on a new one.
- Format profiles: OpenSpec built in, any other format described as data.
- A compiled index and four verbs that find a requirement under a token cap.
- An MCP server that serves those verbs to an agent, over a folder or a git URL.
- `hodos nav`: a model's walk through the specification, scored on recall, precision, tokens and hops.
- `hodos advise`: the restructurings that would clear the most findings; it edits nothing.

All of them, with their state: [`docs/features.md`](docs/features.md).

## The gates, and you

| hodos does | stays yours |
|------------|-------------|
| Reads every Markdown and YAML file and reports findings | Fixing a finding: hodos edits nothing |
| Gives the same findings for the same tree | The baseline: it freezes only when you pass `--freeze` |
| Names the restructuring that would clear a finding | Whether to apply it |
| Asks a model only in `nav`, `proof` and `check meaning` | The decision: a model check advises until its precision is measured |

## First run

1. Run `hodos check .` in the folder that holds the specification. Exit 0 is no finding, 1 is a finding per line.
2. Read a finding: the file, the line, what is wrong and the gate that reports it.
   ```text
   docs/rules/style.md:12: link `../decisions/0009-missing.md` reaches no file [links]
   ```
3. Add a `hodos.yml` for what the defaults do not fit, and `hodos check --freeze .` to keep today's findings as a baseline:
   [`docs/configuration.md`](docs/configuration.md).
4. Run it in CI: the Gradle plugin or `--format sarif`, as [`docs/usage.md`](docs/usage.md) shows. Worked trees are in [`examples/`](examples/profiles/custom/profile.yml).

## How hodos is tested

- Its own tree runs under every gate it ships: `./gradlew gate`, with `checkOwn` over its specs and docs.
- Rule tests pin the rules of `AGENTS.md` on the code and the tree: `cli/src/test/java/dev/hodos/rules/`.
- The stand runs `nav` cases over real corpora: `stand/cases/`, `stand/corpora.yml`, recorded transcripts.
- Mutation testing covers every changed class; an equivalent mutant is a row of `gradle/mutants.tsv`.
- Every number hodos measured about itself is in [`docs/measurements.md`](docs/measurements.md).

More in [`docs/development.md`](docs/development.md).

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
