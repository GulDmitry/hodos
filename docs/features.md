# Features

[← README.md](../README.md)

What is built, one row per capability. A row's state is one of four:

- `built`
- `advisory`: built, its precision unmeasured, its findings never fail a run until set gating
- `planned`: named in a spec, no code yet
- `experimental`: built, its drafts measured invented above the 6.1 % line

The detail of each command is in [Usage](usage.md).

| feature | state | spec |
|---------|-------|------|
| One typed graph of the tree: kinds, canonical ids, spans, scopes, name resolution | built | [graph](../openspec/specs/graph/spec.md) |
| A cache of what a run may reuse, kept in `.hodos/cache/` | built | [cache](../openspec/specs/cache/spec.md) |
| `--state` and `--config`: the index, the cache and the settings outside the tree, so a read-only tree is read | built | [index](../openspec/specs/index/spec.md) |
| Format profiles: `openspec` built in, any other format described as data; `hodos profile test` and `hodos profile suggest` | built | [profile](../openspec/specs/profile/spec.md) |
| `hodos diff` and `hodos impact`: what changed between two revisions, and what a file or symbol reaches | built | [change](../openspec/specs/change/spec.md) |
| The `drift` gate: a requirement reworded while the code it names stood still since `--since`, or the reverse | advisory | [change](../openspec/specs/change/spec.md) |
| The `stamps` gate and `hodos check --stamp`: a reviewed link whose specification end changed since | built | [change](../openspec/specs/change/spec.md) |
| `hodos check`: the gates, a baseline, `--since`, JSON and SARIF output | built | [check](../openspec/specs/check/spec.md) |
| The gates `structure`, `size`, `lines`, `leaks`, `shape`, `duplicates`, `index`, `terms`, `supersession`, `cycles`, `markers` | built | [check](../openspec/specs/check/spec.md), [consistency](../openspec/specs/consistency/spec.md) |
| The gates `links`, `reachable`, `references`, `anchors`, `symbols`, `commands`: relative links, anchors, site routes, mentions, ids and symbols in code, build targets | built | [links](../openspec/specs/links/spec.md), [consistency](../openspec/specs/consistency/spec.md) |
| The gates `hidden` and `agents`: invisible characters, instructing comments, the files an agent loads first read by agnix | advisory, an invisible character and an agnix error gating | [agent-files](../openspec/specs/agent-files/spec.md) |
| Cross-layer gates `states`, `outcomes`, `operations`, `fields`, `removed`, `enums`, `copy`, `rules` | built | [consistency](../openspec/specs/consistency/spec.md) |
| The `navigability` gate | advisory | [check](../openspec/specs/check/spec.md) |
| The `app-index` gate: the stored app index against its requirements | built | [app-index](../openspec/specs/app-index/spec.md) |
| The organization gates `generated`, `correspondence`, `evidence` | built | [org](../openspec/specs/org/spec.md) |
| The organization gates `architecture`, `layers`, `patterns` | advisory unless `gating` names them | [org](../openspec/specs/org/spec.md) |
| `hodos check meaning`: a model judges requirement pairs the gates leave undecided | advisory | [consistency](../openspec/specs/consistency/spec.md) |
| The compiled index and `hodos index`, `hodos route`, `hodos search`, `hodos open`, `hodos neighbours`, `hodos export llms-txt` | built | [index](../openspec/specs/index/spec.md) |
| `hodos index --write`: a model writes a line and queries of each requirement, kept for the `nav` arms | built, a `nav` variant only | [index-cost](research/index-cost.md#verdict) |
| `hodos mcp` and `hodos serve`: the verbs as read-only MCP tools; `hodos source refresh` keeps the git sources a server reads | built | [mcp](../openspec/specs/mcp/spec.md) |
| `hodos nav`: a small model walks the specification by links, scored on recall, precision, tokens and hops; `ceiling`, `ablate` | built | [nav](../openspec/specs/nav/spec.md), [stand](../openspec/specs/stand/spec.md) |
| Index shapes as `nav` arms: ids, grouped, terms, half cap, old line, shortlist, two-level, generated line and queries, concern filter; none passed the go rule, `flat` stays the default | built, a `nav` variant only | [index-cost](research/index-cost.md#verdict) |
| `hodos advise` and `hodos review`: the restructurings that clear the most findings, each by its own recommender | advisory | [advise](../openspec/specs/advise/spec.md) |
| Fuzzed readers: the configuration, the profile, the JSON files and the MCP endpoints give a value or a refusal, never a crash | built | [check](../openspec/specs/check/spec.md) |
| The cached gates run at once, collected in gate order; a nested worktree and a file that is not UTF-8 are skipped | built | [check](../openspec/specs/check/spec.md) |
| Prompt caching in the model driver, and cached tokens named apart in the bench report | built, unmeasured | [nav](../openspec/specs/nav/spec.md) |
| `hodos proof`: a model's code mutant says whether each scenario is pinned; `hodos proof accept` stores one | advisory | [proof](../openspec/specs/proof/spec.md) |
| `hodos app-index`: the app index of a tree, and `app-index score` of a results table | built | [app-index](../openspec/specs/app-index/spec.md) |
| `hodos --help` by group, an error that names its fix, colour by terminal and variables, progress on a slow run | built | [cli](../openspec/specs/cli/spec.md) |
| `hodos completion bash\|zsh`: a script completing the commands, the gates and the options, shipped in the distribution | built | [cli](../openspec/specs/cli/spec.md) |
| A web interface | deferred: [recommendation](research/cli-usability.md#a-web-interface), reopened by two requests from distinct users to read findings or the index with neither a terminal nor an editor | [research](research/cli-usability.md#a-web-interface) |
| The distribution zip, and a native binary for Linux and macOS | built, the native binary experimental; its progress line unverified, the downcall metadata added with no GraalVM to build it (2026-12-27) | [release](../openspec/specs/release/spec.md) |
| The change workflow of hodos itself: a change per behaviour, a postmortem per fix | built | [spec-changes](../openspec/specs/spec-changes/spec.md) |
| `hodos org generate`: fact pages and OpenSpec skeletons of an organization tree; the agent task success of its stores measured on a synthetic organization, its benefit not shown | experimental | [measurement](measurements/organization.md#2026-12-26-task-success-of-generated-stores-over-hodos-mcp-against-the-code-alone-on-the-synthetic-organization-m17) |
| `hodos org coverage`: how much of a hand-labelled specification the generated facts cover | built | [org](../openspec/specs/org/spec.md) |
| `hodos org draft` and `hodos org accept`: a model drafts requirements over the facts of one capability under a draft marker; a person accepts them | experimental | [measurement](measurements/organization.md#2026-12-26-hodos-org-draft-quality-on-haiku-over-the-synthetic-organization) |
| `hodos org generate` facts of Angular screens, Spring message listeners and client calls: test sources, unresolved paths and redirect-only routes give none; not re-measured since | experimental | [measurement](measurements/organization.md#2026-12-26-fact-precision-and-recall-client-call-false-positives-layers-and-architecture-precision-organization-coverage-m11-m12-m22-m23) |
| `hodos-loop --squash`: folds a task's `fixup!` commits into its commit and proves the tree equal | built | [loop-tasks](../openspec/specs/loop-tasks/spec.md) |
| `hodos-loop --measure`: runs a task's `Measure later:` lines and writes each result to its measurements page | built | [loop-tasks](../openspec/specs/loop-tasks/spec.md) |
| `hodos-loop --merge` checks: runs `merge.suites`, the rule package last, and names each red test | built | [loop](../openspec/specs/loop/spec.md) |

SARIF output of `hodos review` is planned.
