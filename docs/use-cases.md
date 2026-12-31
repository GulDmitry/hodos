# Use cases

[← README.md](../README.md)

What hodos is for, and what it is not. This page is the scope: an idea, a task or a feature is checked against it before
it is planned. What is built is in the [features](features.md), how each works in the [specs](../openspec/specs/README.md).

## How an idea is checked

1. It names the use case below that it serves; a step it makes better for that user is a fit.
2. It crosses no line of [What hodos does not do](#what-hodos-does-not-do).
3. One that serves no use case is dropped, or the owner adds the use case here first, with a decision record when it
   changes what hodos is.
4. A use case with no built capability is planned work, never a reason to widen another.

## Who uses hodos

| who | wants |
|-----|-------|
| a spec author | a specification that an agent and a reader can find their way through, kept so by CI |
| a coding agent | the part of the specification a task or a change needs, in the fewest tokens and calls |
| a reviewer or CI | a deterministic verdict on a tree or a change, the same on every run |
| a team on its own format | all of the above without moving to OpenSpec |
| an architect of many repositories | one specification of the organization, facts drawn from code |

## What hodos does

Each use case: who it is for, how hodos does it, why that way, where it is specified, its state. A why links its
evidence; one with none says unmeasured.

### 1. Gate a tree

- For: an author and CI. A tree whose links, anchors, structure, size, ids and code symbols hold, and whose entry files
  hide nothing.
- How: deterministic gates over one typed graph; a baseline freezes today's findings so only a new one fails; JSON and
  SARIF for CI.
- Why: an agent is only as good as the part of the spec it finds. A broken link or an unreachable page is a part
  never found ([reachability](research/reachability.md), [what a gate reads](research/what-a-gate-reads.md),
  [agent files](research/agent-files.md)); a gate that gives the same findings on the same tree can block a merge.
- Spec: [check](../openspec/specs/check/spec.md), [links](../openspec/specs/links/spec.md),
  [agent-files](../openspec/specs/agent-files/spec.md). State: built.

### 2. Find contradictions and gaps

- For: an author and CI, inside a spec and between it and its API, data and UI layers.
- How: a scenario read as precondition, trigger and outcome over resolved terms; one trigger with two outcomes is a
  contradiction; a table is checked for gaps and overlaps; a layer adapter adds facts, the gate judges them.
- Why: a deterministic slice finds these without a model; a model check only advises until its precision is measured
  ([consistency research](research/consistency.md), [0010](decisions/0010-a-model-check-advises-until-its-precision-is-measured.md)).
- Spec: [consistency](../openspec/specs/consistency/spec.md). State: built; the model check advisory.

### 3. Serve a spec to an agent

- For: a coding agent that needs the requirements a task touches.
- How: one compiled index, one line per requirement; `route`, BM25 `search`, `open` verbatim, typed `neighbours`; every
  answer capped and continued; the same verbs as MCP tools.
- Why: no other index shape measured passed the go rule against a flat index with lexical search and graph hops
  ([retrieval](research/retrieval.md), [index cost](research/index-cost.md),
  [0009](decisions/0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md),
  [0029](decisions/0029-the-flat-index-stays-the-default-every-shape-a-nav-arm.md),
  [MCP surface](research/mcp-surface.md)).
- Spec: [index](../openspec/specs/index/spec.md), [mcp](../openspec/specs/mcp/spec.md). State: built.

### 4. Give an agent the context one change needs

- For: a coding agent implementing or reviewing one delta.
- How: the requirements the delta modifies, removes or renames are exact seeds, given verbatim. One typed hop, chosen by
  the operation and the edge kind, adds referrers, code and decisions as lines. An added requirement is a query over its
  own text. All of it stays under one cap.
- Why: OpenSpec and its peers hand over only the change's own files; one typed hop beat deeper expansion, and more
  context can lower the result ([change context](research/change-context.md)).
- Spec: none yet. State: planned; its defaults are set by measurement.

### 5. Know what a change did and reaches

- For: an author and CI, between two revisions.
- How: two revisions' graphs compared by canonical id, a node's fingerprint its text; `impact` follows the symbols a
  touched file declares and the `governs` globs; drift and review stamps from the fingerprints.
- Why: peers find what a change broke between spec and code, and a match by id never guesses a rename
  ([change detection](research/change-detection.md), [0025](decisions/0025-a-change-is-two-graphs-compared-by-canonical-id.md)).
- Spec: [change](../openspec/specs/change/spec.md). State: built; drift advisory.

### 6. Read any format

- For: a team that keeps its own spec format.
- How: a profile describes the format as data, mapping headings and tables to node kinds; a hook only for what data
  cannot say; every gate and verb then reads the same graph.
- Why: one graph keeps each gate and verb format-free, and a profile as data needs no Java from the team
  ([format profiles](research/format-profiles.md), [0003](decisions/0003-openspec-first-every-format-an-adapter.md),
  [0008](decisions/0008-one-typed-graph-built-by-format-profiles.md)).
- Spec: [profile](../openspec/specs/profile/spec.md), [graph](../openspec/specs/graph/spec.md). State: built.

### 7. Recommend a restructuring

- For: an author facing many findings.
- How: recommenders read the findings and counts over the graph and name the restructurings that clear the most, each
  with its evidence; deterministic, writing nothing.
- Why: a finding names one defect, not the change that removes many; each recommender is kept only when the stand shows
  it improves the ranking it changes ([0017](decisions/0017-advise-is-a-ring-that-sees-core-alone.md),
  [stand](../openspec/specs/stand/spec.md)); its benefit to an author is unmeasured.
- Spec: [advise](../openspec/specs/advise/spec.md). State: advisory.

### 8. Measure what helps an agent

- For: an author choosing a structure, and hodos choosing a default.
- How: a small model walks the spec with one arm's tools and is scored on recall, precision, tokens and hops; the
  ceiling ranks with no model; arms compared by paired differences; cases drafted from archived changes.
- Why: every design choice cites evidence or gets an experiment; this is the experiment
  ([test stand](research/test-stand.md), [retrieval](research/retrieval.md#hodos-nav-evaluation),
  [0033](decisions/0033-the-stand-is-scored-and-compared-by-tasks-outside-the-gate.md)).
- Spec: [nav](../openspec/specs/nav/spec.md), [stand](../openspec/specs/stand/spec.md). State: built.

### 9. Say whether a scenario is pinned

- For: an author and CI.
- How: a model writes one mutant per scenario in the code its requirement anchors; the scenario is pinned when a test
  then fails.
- Why: hand-kept requirement-to-test links are absent in practice, and a tag does not say whether a test would notice;
  model mutants find real faults but some are equivalent, so it advises
  ([0019](decisions/0019-proof-is-a-ring-that-advises-until-its-precision-is-measured.md)).
- Spec: [proof](../openspec/specs/proof/spec.md). State: advisory.

### 10. Operate and test an application through task cards

- For: an agent that drives an application, and CI that keeps the cards true.
- How: task cards bound to the application's operations and UI routes, with their effects; a gate checks the stored
  cards against drift; task success is scored.
- Why: curated procedures help an agent and model-written ones hurt, and no one publishes a pack with a gate that
  fails when the application drifts; so the product is the gate and the measurement, not a generator
  ([app index](research/app-index.md)).
- Spec: [app-index](../openspec/specs/app-index/spec.md). State: built.

### 11. One specification of an organization

- For: an architect of many repositories.
- How: repositories and an architecture model mounted into one tree in a business and an infrastructure layer; facts
  read from code; a model drafts requirements under a draft marker, a person accepts each.
- Why: facts come from code and contracts with no model, intent is written by a person, and behaviour and
  infrastructure are cut apart ([organization spec](research/organization-spec.md), [0034](decisions/0034-the-organization-spec-is-one-tree-in-two-layers.md);
  its benefit to agents is not shown yet ([measurements](measurements/organization.md)).
- Spec: [org](../openspec/specs/org/spec.md). State: experimental.

The work loop, the release and the change workflow ([loop](../openspec/specs/loop/spec.md),
[loop-tasks](../openspec/specs/loop-tasks/spec.md), [release](../openspec/specs/release/spec.md),
[spec-changes](../openspec/specs/spec-changes/spec.md)) serve hodos's own development, not a user.

## What hodos does not do

| hodos does not | why, or where it is decided |
|----------------|-----------------------------|
| write, rewrite or fix a specification on its own | a finding says what is wrong, a person fixes it. hodos writes its own files only (`.hodos/`, `hodos.yml`, a baseline, stamps, generated organization pages); a model's draft stays marked until a person accepts it ([org](../openspec/specs/org/spec.md)); the MCP server writes nothing ([mcp](../openspec/specs/mcp/spec.md)) |
| write code or implement a change | it gives an agent context and checks the result; the agent writes |
| let a model decide a gate | a gate is deterministic; a model check advises until its precision is measured ([0010](decisions/0010-a-model-check-advises-until-its-precision-is-measured.md)) |
| replace OpenSpec's workflow or syntax | propose, apply, archive and `openspec validate` stay upstream; hodos reads OpenSpec's syntax and never invents its own ([0003](decisions/0003-openspec-first-every-format-an-adapter.md), [0005](decisions/0005-static-id-checks-go-upstream-first.md)) |
| host a specification or run as a service | it runs where the tree is, local or in CI, and is published to no MCP registry |
| retrieve by embeddings by default | lexical search and graph hops; dense search is a seam, off by default ([0009](decisions/0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md)) |
| offer a web interface | deferred until two distinct users ask for one ([cli-usability](research/cli-usability.md#a-web-interface)) |
| track tasks, tickets or project state | a specification tool; the work's own tracker stays the team's |
| refuse a tree for its size | any size by design: an answer is paged, never refused ([0032](decisions/0032-the-index-is-a-folder-of-sorted-tables-read-by-lookup.md)) |

Features peers offer that hodos weighed are in [peer-features](research/peer-features.md), each with its fit.
