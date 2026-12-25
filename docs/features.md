# Features

[← README.md](../README.md)

What is built, one row per capability. A row's state is `built`, `advisory` (built, its precision unmeasured, its
findings never fail a run until set gating) or `planned` (named in a spec, no code yet). The detail of each command is in
[Usage](usage.md).

| feature | state | spec |
|---------|-------|------|
| One typed graph of the tree: kinds, canonical ids, spans, scopes, name resolution | built | [graph](../openspec/specs/graph/spec.md) |
| A cache of what a run may reuse, kept in `.hodos/cache/` | built | [cache](../openspec/specs/cache/spec.md) |
| Format profiles: `openspec` built in, any other format described as data; `profile test` and `profile suggest` | built | [profile](../openspec/specs/profile/spec.md) |
| `hodos diff` and `hodos impact`: what changed between two revisions, and what a file or symbol reaches; review stamps and drift | built | [change](../openspec/specs/change/spec.md) |
| `hodos check`: deterministic gates over structure, links, size, leaks, code symbols; a baseline; JSON and SARIF output | built | [check](../openspec/specs/check/spec.md) |
| The `links` and `reachable` gates: relative links, anchors, site routes, paths in code | built | [links](../openspec/specs/links/spec.md) |
| Cross-layer gates: states, outcomes, operations, fields, enums, copy, rules | built | [consistency](../openspec/specs/consistency/spec.md) |
| `hodos check meaning`: a model judges requirement pairs the gates leave undecided | advisory | [consistency](../openspec/specs/consistency/spec.md) |
| The `navigability` gate | advisory | [check](../openspec/specs/check/spec.md) |
| The compiled index and `route`, `search`, `open`, `neighbours`, `export llms-txt` | built | [index](../openspec/specs/index/spec.md) |
| `hodos mcp` and `hodos serve`: the verbs as read-only MCP tools | built | [mcp](../openspec/specs/mcp/spec.md) |
| `hodos nav`: a small model walks the specification by links, scored on recall, precision, tokens and hops | built | [nav](../openspec/specs/nav/spec.md) |
| `hodos advise` and `hodos review`: the restructurings that clear the most findings; two kinds built | advisory | [advise](../openspec/specs/advise/spec.md) |
| `hodos proof`: a model's code mutant says whether each scenario is pinned | advisory | [proof](../openspec/specs/proof/spec.md) |
| The distribution zip, and a native binary for Linux and macOS | built, the native binary experimental | [release](../openspec/specs/release/spec.md) |
| The change workflow of hodos itself: a change per behaviour, a postmortem per fix | built | [spec-changes](../openspec/specs/spec-changes/spec.md) |

SARIF output of `hodos review` and the remaining gates of `check` are planned.
