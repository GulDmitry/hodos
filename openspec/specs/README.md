# Specifications

What hodos does, one capability per row: read a spec when its Purpose matches the task.
Why is in the [decisions](../../docs/decisions/README.md), where a thing goes in the [architecture](../../ARCHITECTURE.md).
A requirement naming a code anchor in backticks is built; one naming none is planned.

## The structure everything reads

| capability | Purpose |
|------------|---------|
| [graph](graph/spec.md) | Holds the one typed graph every gate and verb reads: kinds, canonical ids, spans, scopes and name resolution; read it before changing one. |
| [cache](cache/spec.md) | Holds what hodos keeps between runs of one tree, where it keeps it and when it drops it; read it before keeping a result. |
| [profile](profile/spec.md) | Holds the configuration naming a profile, how a specification format is described as data and read into the graph, and the profile commands; read it before changing a profile. |

## Commands

| capability | Purpose |
|------------|---------|
| [change](change/spec.md) | Holds how two revisions of a tree are compared by canonical id: `hodos diff`, drift, review stamps and `hodos impact`; read it before a check over a change. |
| [cli](cli/spec.md) | Holds what the command line owes its user: grouped help, usage errors, colour, progress, shell completion and the pages of every command; read it before changing one. |
| [check](check/spec.md) | Holds how a gate runs, how findings are told and frozen, and the gates over a tree's structure; read it before changing a gate. |
| [agent-files](agent-files/spec.md) | Holds the gates over the files an agent loads first: hidden content in pages and entry files, and the entry-file linter's findings; read it before changing either. |
| [links](links/spec.md) | Holds where a link, an anchor, a site route and a path in code lead, for the `links` and `reachable` gates; read it before changing either. |
| [consistency](consistency/spec.md) | Holds the gates that find contradictions and gaps in a specification and between it and its API, data and UI layers; read it first. |
| [index](index/spec.md) | Holds the compiled flat index and the five read-only verbs over it on the command line; read it before changing one. |
| [mcp](mcp/spec.md) | Holds the MCP server that serves a tree's verbs to an agent: its tools, instructions, transports and sources; read it before changing the server. |
| [app-index](app-index/spec.md) | Holds the app index: task cards bound to an application's operations and UI routes, their effects, the gate over its drift and the score of task success; read it before changing one. |
| [org](org/spec.md) | Holds an organization tree: its mounted repositories, architecture model and code facts, the stores generated from them, drafts and the gates over them; read it before changing one. |
| [nav](nav/spec.md) | Holds how a model's walk through a specification is run, scored and compared across arms; read it before changing a case or a score. |
| [stand](stand/spec.md) | Holds how hodos judges its own lints and recommendations and ranks requirements without a model: ablation, defect injection, the ceiling and the comparison; read it before changing a threshold, an injector or a ranking. |
| [advise](advise/spec.md) | Holds the recommendations hodos derives for restructuring a specification and the evidence each must name; read it before changing one. |
| [proof](proof/spec.md) | Holds how a model's code mutant per scenario and the tests it breaks say whether each scenario is pinned; read it before changing proof. |

## How hodos itself changes

| capability | Purpose |
|------------|---------|
| [loop](loop/spec.md) | Holds hodos's own work loop under `harness/`: its launcher, hooks, modes, budget, sessions, gates and agents; read it before changing the loop. |
| [loop-tasks](loop-tasks/spec.md) | Holds how the work loop briefs, readies, squashes and measures a task and writes its agent's report; read it before changing those verbs. |
| [release](release/spec.md) | Holds the native binary, experimental beside the JVM distribution, the release and the public pages; read it before changing one. |
| [spec-changes](spec-changes/spec.md) | Holds how a behaviour change lands in these specs and what a task must name; read it before changing a spec. |
