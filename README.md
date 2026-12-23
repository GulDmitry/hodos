# hodos

Gates for specifications that AI agents work from.
An agent is only as good as the part of the specification it finds, so hodos checks that the specification can be found.
`hodos check` runs deterministic gates over the tree: links, anchors, reachability, the index, shape, size, code symbols.
`hodos nav` sends a small model through the specification by links alone and scores what it reached.
It reads OpenSpec first; another format is an adapter.

**Status: pre-alpha.** Only `hodos check links` and its `hodos.yml` are built. The roadmap is [`backlog/`](backlog/config.yml).

## Install from source

You need JDK 25 and git.

```sh
git clone https://github.com/GulDmitry/hodos.git
cd hodos
./gradlew :cli:installDist
cli/build/install/hodos/bin/hodos --help
```

## The three commands

| command | what it does | state |
|---------|--------------|-------|
| `hodos check` | Deterministic gates: no model, the same tree gives the same findings. | `links` built, the rest planned |
| `hodos nav` | A small model starts at the index with one tool, `open(link)`; each case is scored on recall, precision, tokens read and hops. | planned |
| `hodos proof` | A model writes a code mutant that breaks one scenario; each scenario is pinned, mislinked, unpinned or inconclusive. | later |

### `hodos check links [<directory>]`

Reads every Markdown file under the directory but what the repository's `.gitignore` files leave out, and follows every
relative link and anchor.

```text
$ hodos check links .
docs/rules/style.md:12: link `../decisions/0009-missing.md` reaches no file [links]
README.md:31: link `#instal` reaches no heading `instal` in README.md [links]
```

| exit | means |
|------|-------|
| 0 | every link resolves |
| 1 | at least one finding, one per line |
| 2 | the command could not run: a wrong argument, no such directory, a broken `hodos.yml` |

## Configuration

`hodos.yml` at the root of the tree a run reads holds the values you set; without it every key has its default.

```yaml
profile: openspec   # the format the tree is written in; the default
```

A key hodos does not know, a repeated key, a value of the wrong shape or a profile hodos does not have exits 2 and
says what is wrong.

## Read more

- [`openspec/specs/`](openspec/specs/README.md): what hodos does, as requirements and scenarios.
- [`ARCHITECTURE.md`](ARCHITECTURE.md): the rings and where a new thing goes.
- [`CONTRIBUTING.md`](CONTRIBUTING.md), [`SECURITY.md`](SECURITY.md), [`LICENSE`](LICENSE).
