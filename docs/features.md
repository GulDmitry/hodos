# Features

[← README.md](../README.md)

What is built, one row per capability. A row's state is `built`, `advisory` (built, its precision unmeasured, its
findings never fail a run until set gating) or `planned` (named in a spec, no code yet) or
`experimental` (built, its drafts measured invented above the 6.1 % line). The detail of each command is in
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
| Index shapes as `nav` arms: ids, grouped, terms, half cap, old line, shortlist, two-level, generated line and queries, concern filter; none passed the go rule, `flat` stays the default | built, a `nav` variant only | [index-cost](research/index-cost.md#verdict) |
| `hodos advise` and `hodos review`: the restructurings that clear the most findings; two kinds built | advisory | [advise](../openspec/specs/advise/spec.md) |
| `hodos proof`: a model's code mutant says whether each scenario is pinned | advisory | [proof](../openspec/specs/proof/spec.md) |
| `hodos --help` by group, an error that names its fix, colour by terminal and variables, progress on a slow run | built | [research](research/cli-usability.md) |
| `hodos completion bash\|zsh`: a script completing the commands, the gates and the options, shipped in the distribution | built | [research](research/cli-usability.md) |
| A web interface | deferred: [recommendation](research/cli-usability.md#a-web-interface), reopened by two requests from distinct users to read findings or the index with neither a terminal nor an editor | [research](research/cli-usability.md#a-web-interface) |
| The distribution zip, and a native binary for Linux and macOS | built, the native binary experimental; its progress line unverified, the downcall metadata added with no GraalVM to build it (2026-12-27) | [release](../openspec/specs/release/spec.md) |
| The change workflow of hodos itself: a change per behaviour, a postmortem per fix | built | [spec-changes](../openspec/specs/spec-changes/spec.md) |
| `hodos org generate` stores for an agent's task success: +0.27, error 0.22 over 30 runs; the benefit is unmeasured | experimental | [measurement](measurements/organization.md#2026-12-26-task-success-of-generated-stores-over-hodos-mcp-against-the-code-alone-on-the-synthetic-organization-m17) |
| `hodos org draft`: a model drafts requirements over the facts of one capability, under a draft marker | experimental | [measurement](measurements/organization.md#2026-12-26-hodos-org-draft-quality-on-haiku-over-the-synthetic-organization) |
| `hodos org generate` facts of Angular screens: 1 of 15 right; fix: constant resolution of route paths, a redirect-only route is no screen | experimental | [measurement](measurements/organization.md#2026-12-26-fact-precision-and-recall-client-call-false-positives-layers-and-architecture-precision-organization-coverage-m11-m12-m22-m23) |
| `hodos org generate` facts of Spring message listeners: 3 of 15 right; fix: constant resolution of queue names | experimental | [measurement](measurements/organization.md#2026-12-26-fact-precision-and-recall-client-call-false-positives-layers-and-architecture-precision-organization-coverage-m11-m12-m22-m23) |
| `hodos org generate` facts of client calls: 8 of 15 right; fix: leave test sources out, recognise a client by its type | experimental | [measurement](measurements/organization.md#2026-12-26-fact-precision-and-recall-client-call-false-positives-layers-and-architecture-precision-organization-coverage-m11-m12-m22-m23) |

SARIF output of `hodos review` and the remaining gates of `check` are planned.
