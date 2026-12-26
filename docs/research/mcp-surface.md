# The MCP surface: a specification served to agents

[← research](README.md)

Research checked 2026-12-24, every row on that day. Three questions:

- What should the MCP surface be, so that a coding agent finds the right requirements with the fewest tokens and hops
  and keeps using it correctly?
- How does one spec source serve every session that works against it?
- How does an agent propose a change to the spec through the server?

- V = read on the linked primary page on the check date.
- A = the abstract or the page's summary only; the body was not read.
- S = a secondary page only.
- U = unverified, with what is missing.

What is decided today: [0009](../decisions/0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md),
[0015](../decisions/0015-the-mcp-server-is-the-protocol-s-java-sdk-in-adapter.md) and the
[index spec](../../openspec/specs/index/spec.md). This note proposes; it changes none of them.

## The protocol, revision 2026-07-28

| Claim | Source | Status |
|---|---|---|
| The revision is stateless: no `initialize`, no session; each request carries its version and capabilities in `_meta` | [changelog](https://modelcontextprotocol.io/specification/latest/changelog) | V |
| `server/discover` is mandatory and returns the versions, the capabilities and optional `instructions`, "natural-language guidance for LLMs" | [discovery](https://modelcontextprotocol.io/specification/2026-07-28/server/discover) | V |
| A legacy client meeting a modern-only server fails; a server may serve both eras, picking by how the client opens | [versioning](https://modelcontextprotocol.io/specification/2026-07-28/basic/lifecycle) | V |
| Tools are model-controlled, resources application-driven, prompts user-controlled | [tools](https://modelcontextprotocol.io/specification/latest/server/tools), [resources](https://modelcontextprotocol.io/specification/latest/server/resources), [prompts](https://modelcontextprotocol.io/specification/2026-07-28/server/prompts) | V |
| Resources have list, read, templates and subscriptions, and no search | resources page | V |
| The tool list must not vary per connection; it may vary by the authorization of the request | tools page | V |
| Tools should be listed in a deterministic order, for client and prompt caches | tools page | V |
| A tool name is unique within one server only; an aggregating client should prefix it | tools page | V |
| Annotations are hints a client must not trust from an untrusted server; the defaults are read-only false, destructive true, idempotent false, open-world true | [schema](https://modelcontextprotocol.io/specification/2026-07-28/schema) | V |
| A result may hold text, a resource link, an embedded resource and structured content; with an output schema the server must return structured content, and should repeat it as text | tools page | V |
| A protocol error is for an unknown tool or a malformed request; a tool execution error (`isError`) is feedback the model corrects itself from | tools page | V |
| State across calls is an explicit handle passed as a tool argument, never a session | tools page, non-normative | V |
| `ttlMs` and `cacheScope` are required on discovery, every list and `resources/read`, never on a tool call; a TTL is a freshness hint, no polling interval | [caching](https://modelcontextprotocol.io/specification/2026-07-28/server/utilities/caching) | V |
| Change notices flow only on a `subscriptions/listen` stream the client opened | changelog | V |
| Completion serves prompt and resource-template arguments while a user types, never tool arguments | [completion](https://modelcontextprotocol.io/specification/2026-07-28/server/utilities/completion) | V |
| A server asks the user for input by returning an input-required result the client retries, never by its own request | changelog | V |
| Streamable HTTP: one POST endpoint; the server must validate `Origin`, should bind to localhost when local and should authenticate | [transport](https://modelcontextprotocol.io/specification/2026-07-28/basic/transports/streamable-http) | V |
| Roots, Sampling and Logging are deprecated | changelog | V |

Roadmap, last updated 2026-11-16, next release targeted 2027-03-30 ([roadmap](https://modelcontextprotocol.io/development/roadmap), V):

- The `tools/call` result shape is to be redesigned: returning `content` and `structuredContent` together "has confused
  server and client authors alike".
- Progressive discovery: a client learns a server's tools as it needs them.
- ETags to version results, "in particular tool calls".
- Content annotations (audience, priority) may be deprecated: "most implementers haven't adopted" them.
- Streamable HTTP spoken over standard input and output as the single binding.
- No search over resources is planned.

## What clients honour

| Client | Claim | Status |
|---|---|---|
| Claude Code | Supports 2026-07-28 from v2.1.323; other servers get the older handshake | [docs](https://code.claude.com/docs/en/mcp), V |
| Claude Code | Tool search is on by default: "Only tool names and server instructions load at session start" | V |
| Claude Code | Server instructions and an upfront tool description are cut at 4,096 characters, a deferred description at 16,384 | V |
| Claude Code | A result warns past 10,000 tokens, is capped at 25,000, and is saved to a file past 50,000 characters | V |
| Claude Code | A read-only tool runs in parallel with other read-only calls; an idempotent one may be repeated after a lost connection | V |
| Claude Code | Resources are attached by a user's `@` mention; prompts are slash commands; a tool list change is refetched | V |
| Claude Code | What it does with a resource link or structured content in a result | U: the page does not say |
| Codex | Reads server instructions; their first 512 characters should stand alone | [docs](https://learn.chatgpt.com/docs/extend/mcp?surface=cli), V |
| Codex | Approval mode `writes` prompts for every tool not marked read-only; a per-tool output token limit exists | V |
| Codex | Resources, prompts, elicitation, the revision it speaks | U: the page states none |
| Zed | "Zed currently supports MCP's Tools and Prompts features"; a tool list change is reloaded | [docs](https://zed.dev/docs/ai/mcp), V |
| Zed | Speaks 2026-07-28 | U: its links name 2025-11-25 |
| VS Code | Tools, elicitation and, experimentally, MCP Apps | [docs](https://code.visualstudio.com/docs/copilot/customization/mcp-servers), V |
| VS Code | Resources, prompts, instructions, a tool limit, the use of annotations | U: the page states none |
| Cursor | Its MCP page redirected to a page of another product that names tools, prompts, resources, roots and elicitation | [page](https://docs.grok.com/build/agents-window/mcp), U: whether it describes Cursor |

Consequence: only tools reach the model in every client read. Instructions are the one text loaded before any tool, and
its budget is 512 characters for the part that must stand alone.

## Peers serving docs or specs

| Peer | Tools | Notes | Status |
|---|---|---|---|
| [Context7](https://github.com/upstash/context7) | 2: `resolve-library-id`, `query-docs` | one server for every library, so a call first resolves which; a shipped skill and CLI stand in for MCP | V |
| Context7, failures | | a similarly named library resolved; unmentioned in the entry file an agent called it 0.6 times a run; tokens rose with no gain on a library the model knew | S: blog posts found by search |
| [DeepWiki](https://docs.devin.ai/work-with-devin/deepwiki-mcp) | 3: structure, contents, a model-answered question | remote, no authentication, public repositories only | V |
| [GitMCP](https://github.com/idosal/git-mcp) | 4 per repository, the repository in each tool name | the generic endpoint "relies on correctly identifying the target repository each time"; public only; stores nothing; self-hostable | V |
| [Mintlify](https://www.mintlify.com/docs/ai/model-context-protocol) | 3: search, a virtual filesystem read in batches, feedback | an endpoint per site, an authenticated twin with OAuth; ranking and caps unstated | V |
| [ReadMe](https://docs.readme.com/main/docs/mcp) | 9: `search`, `fetch`, six over the API definition, `send-feedback` | an endpoint per project; a `branch` parameter; search unavailable on branches | V |
| [Tessl](https://docs.tessl.io/reference/mcp-tools.md) | 26: registry, publishing, reviews, schedules | a registry of skills, no requirement retrieval; `review_view` applies a fix only with `apply`, false by default | V |
| [GitHub's server](https://github.com/github/github-mcp-server) | tool sets chosen at start | read-only mode "takes precedence over any other configuration" and drops every write tool | V |
| llms.txt | none | an index file a client fetches; hodos exports it | see [`retrieval`](retrieval.md) |

No peer read serves requirement-level nodes with typed hops; each serves pages or chunks. The absence is unverified
beyond these pages.

## Evidence on tool design

| Finding | Source | Status |
|---|---|---|
| Few tools for whole workflows; search before list; overlapping tools distract | [Anthropic, writing tools, 2025-09-11](https://www.anthropic.com/engineering/writing-tools-for-agents) | V |
| A name prefix or suffix has "non-trivial effects" and differs by model: measure it | same | V |
| Names in results in place of opaque ids cut hallucinated lookups; a concise format used a third of the tokens | same | V, no figure for the first |
| A cut or failed answer should say how to narrow or correct the call | same | V |
| Small changes to a description change results much | same | V, no figure |
| Deferring definitions behind a tool search raised accuracy from 79.5% to 88.1% on one model; keep "three to five most-used tools always loaded" | [Anthropic, advanced tool use, 2025-11-24](https://www.anthropic.com/engineering/advanced-tool-use) | V; the benchmark is unnamed |
| "The most common failures are wrong tool selection and incorrect parameters, especially when tools have similar names" | same | V, no figure |
| 97.1% of 856 tool descriptions have a smell, 56% state no clear purpose; full augmentation gains a median 5.85 points of success, costs 67.46% more steps and regresses 16.67% of cases; compact variants often keep the gain | arXiv [2602.14878](https://arxiv.org/abs/2602.14878) | A |
| With 527 tools, "retrieval errors account for nearly half of all failures" | arXiv [2508.01780](https://arxiv.org/abs/2508.01780) | A |
| With 220 tools, 63.3% of diagnosed failures are cognitive, not tool calls | arXiv [2602.00933](https://arxiv.org/abs/2602.00933) | A |
| Tasks that name no tool are the hard case | arXiv [2508.20453](https://arxiv.org/abs/2508.20453) | A, no figure |
| Retrieving tools before choosing tripled selection accuracy, 43.13% against 13.62% | arXiv [2505.03275](https://arxiv.org/abs/2505.03275) | A |
| For small local models, tuning the retriever held up on held-out data; tuning the description variant did not | arXiv [2612.17474](https://arxiv.org/abs/2612.17474) | A; its date and id disagree |

No controlled study of the wrong-tool rate against tool count below ten tools was found; hodos has five.

## The proposed surface

One server process serves one or more trees, each on its own endpoint, each with the same fixed tools.

### Tools

| Tool | Input | Answer | Against today |
|---|---|---|---|
| `spec_index` | `continue?` | the flat index, a line per requirement | new: the flat index is on no tool today |
| `spec_route` | `task` | capabilities ranked, each with its three best requirement ids | adds the ids |
| `spec_search` | `query`, `kind?` | ranked lines: id, kind, summary | unchanged |
| `spec_open` | `ids`, one to five | each node verbatim, in the order asked | one id today |
| `spec_neighbours` | `id`, `edge?` | edge kind, direction, id | unchanged |

- **Five tools, all loaded upfront.** Evidence: three to five always loaded; docs peers ship two to four.
- **A `spec_` prefix.** A client shows names alone at session start, and `open` says nothing there. Measured on Haiku: no effect within error, so the verbs stay bare ([experiment 1](../measurements/nav.md#2026-12-25-the-mcp-surfaces-experiments-1-4-and-6-on-claude-haiku)).
- **A description states purpose, when to call, what comes back and the next call**, in that order, under 600 characters,
  the searchable words first. Evidence: the smell study; the clients' cuts. Measured on Haiku: an added example costs recall, so purpose and next call stay ([experiment 2](../measurements/nav.md#2026-12-25-the-mcp-surfaces-experiments-1-4-and-6-on-claude-haiku)).
- **Every parameter has a description; `kind` and `edge` are enums of the profile's kinds; the required ones are marked.**
  Today each is a bare string and none is required. Evidence: parameter errors are a main failure class.
- **Every tool is marked read-only, non-destructive, idempotent, closed-world**, as today. Confirmed useful: parallel
  calls and no approval prompt.
- **Answers stay text; no output schema.** The result shape is under redesign upstream. No change.
- **A cut answer ends with one line naming the continuation id and the narrower call**; an empty one says so and names
  the next tool. Today an empty search is an empty text. Evidence: answers that steer.
- **A refusal stays a tool error naming the fix**: an alias names its term, as today.
- **The caps stay**: 2,000 tokens a verb, under every client's limit. Measured on Haiku: 1000 and 4000 show no effect within error ([experiment 3](../measurements/nav.md#2026-12-25-the-mcp-surfaces-experiments-1-4-and-6-on-claude-haiku)).
- **The continuation id stays as it is**: it holds its question and the index hash, which is the protocol's stateless handle.

### Instructions, resources, prompts

- **Server instructions, new**: what the tree is, that specs are read here before code is changed, and the order
  route, open, neighbours. The first 512 characters stand alone; 2,000 at most. Generated from the tree's name and its
  capability list, never hand-written. Measured on Haiku: no effect within error ([experiment 4](../measurements/nav.md#2026-12-25-the-mcp-surfaces-experiments-1-4-and-6-on-claude-haiku)).
- **One line for the entry file**, generated: agents seldom call a docs server nothing names (S). Belongs with the
  entry-file task. Measured on Haiku: recall up by about a quarter, decided ([experiment 4](../measurements/nav.md#2026-12-25-the-mcp-surfaces-experiments-1-4-and-6-on-claude-haiku)).
- **Resources as a mirror**: `hodos://index` and a template `hodos://node/{id}`, for a user's `@` mention. Never the
  main surface: Zed reads none.
- **No prompts, no completions in v1**: user-invoked, so no walk can score them.
- **`listChanged` false**: the tool list is fixed at start.

### Findings, advice and a task's route

- **`spec_route` is the task's route.** No further tool.
- **Findings: one opt-in tool, `spec_check(scope?)`**, read-only, the findings of a file, a node or a change folder as
  the command prints them. Off by default: a coding agent reads the spec far more often than it repairs it.
- **`spec_open` adds one line when the node has a gating finding**: an agent should not build on a requirement the gate
  rejects. Unmeasured: a fixture, the line present exactly when a finding stands on the node.
- **Advice stays on the command line**: it addresses the spec's owner, not the agent on a task.

### A tree that changed

- A call answers from an index rebuilt when a source hash differs, and a stale continuation is refused: both exist.
- Each result's `_meta` names the index hash and, for a git source, the commit: no model tokens spent. Whether clients
  keep `_meta` from the model is unverified.
- Discovery and the tool list carry a long `ttlMs` and the public scope, 0 and private today; the index resource keeps 0.
- No resource subscription until a client is seen to use one.

### Compatibility

- hodos answers `initialize` with the unsupported-version error naming 2026-07-28, and discovery with no instructions,
  a `ttlMs` of 0 and the private cache scope: run on the check date against this commit's build.
- A legacy client then fails by the protocol's own matrix. Codex and Zed pages suggest the older handshake (U).
- Proposal: serve both eras if the SDK's legacy server can share the tools; else document the clients that connect.
- Settled by a fixture per client, no walk: `server/discover` and `initialize` each answered, the tool lists equal.

## A spec source anywhere

| Claim | Source | Status |
|---|---|---|
| Context7 indexes git repositories, sites and llms.txt; a public library refreshes on request past an age of 1 to 45 days; a private one never refreshes by itself | [library updates](https://context7.com/docs/library-updates.md) | V |
| Context7 on-premise keeps repositories and index inside, serves MCP at `/mcp`, and sends content to the configured AI providers for parsing and embedding | [on-premise](https://context7.com/docs/enterprise/on-premise.md) | V |
| The MCP Registry is in preview, holds metadata of public servers and "does not support private servers" | [registry](https://modelcontextprotocol.io/registry/about) | V |
| An OpenSpec store is a registered local repository; OpenSpec "never clones, pulls, or pushes a store on its own" | [OpenSpec CLI](https://github.com/Fission-AI/OpenSpec/blob/main/docs/cli.md) | V |
| Authorization is OPTIONAL; a stdio server takes credentials from the environment; a protected HTTP server is an OAuth 2.1 resource server, MUST implement RFC 9728 metadata, and answers a missing or invalid token with 401 | [authorization](https://modelcontextprotocol.io/specification/2026-07-28/basic/authorization) | V |
| The SDK 2.2.1 serves HTTP as servlets: `HttpServletMcpTransport` (modern, POST only, GET and DELETE 405, every `Origin` refused by default) and `HttpServletStatelessServerTransport` (legacy, stateless); authentication "belongs in servlet filters" | mcp-core 2.2.1 sources | V |

Design:

- **A source is a tree at a revision**: a folder, as today, or a git URL with a ref, cloned into a cache hodos owns and
  served at the resolved commit. No docs site: a crawl differs between runs.
- **Two transports, one tool set**: standard input and output for a session's own checkout; Streamable HTTP
  (`hodos serve`) for a tree many sessions share. The stateless revision makes the second a plain HTTP workload.
- **One endpoint per tree, no `tree` argument.** A shared server with a resolve step picks the wrong source (S), and
  GitMCP names the repository in the endpoint for that reason. One process may host several endpoints.
  Measured on Haiku: a `tree` argument loses most recall, decided ([experiment 6](../measurements/nav.md#2026-12-25-the-mcp-surfaces-experiments-1-4-and-6-on-claude-haiku)).
- **Freshness**: a pinned ref never moves. A branch is fetched on a signal, a webhook or `hodos source refresh`, never
  on a timer: hodos reads no clock. A fetched commit rebuilds the index; its hash changes, so old continuations are refused.
- **Residency**: the index is built with no model and no host, so a private spec leaves its machine only to the clients
  that connect. hodos operates no hosted server. Dense search, if switched on, is the one path to a model.
- **HTTP guards**: bind to localhost by default, validate `Origin`, a bearer token from the environment for any other
  bind. A static token is no OAuth resource server, so no RFC 9728 metadata: OAuth is a gateway's in front.
- **Registry**: publish the hodos package's metadata only; a tree is configuration, never registry data.
- A reference to a requirement of another tree is the profile's work, after OpenSpec's stores.

## Write-back

| Claim | Source | Status |
|---|---|---|
| A tool is destructive by default unless marked additive; Codex can prompt for every tool not read-only | schema; Codex docs | V |
| Elicitation reaches a person in Claude Code's interactive sessions; Zed lists it as missing | client docs | V |
| The write the docs peers offer is a feedback note to the owners, never an edit | Mintlify, ReadMe | V |
| In a gated spec workflow "almost every control is an instruction carried out by the same model that it constrains"; the deterministic block checks caught 11 undeclared changes in 247 | arXiv [2611.05094](https://arxiv.org/abs/2611.05094) | A |
| Specs holding implementation detail are "prone to decay"; spec-to-code checks run mainly at completion | arXiv [2608.25202](https://arxiv.org/abs/2608.25202) | A |
| An OpenSpec change is a folder of a proposal and deltas; `archive` merges the deltas into the specs | OpenSpec CLI | V |
| A study measuring the quality of agent-written spec updates | none found | U |

Design, in two stages:

- **Stage A, recommended now: hodos writes nothing.** The agent writes the change folder in its own checkout with its
  own file tools; `spec_check` judges it. This keeps every tool read-only and needs no new decision.
- **Stage B, opt-in, for a tree the agent has no checkout of: one tool, `change_propose`.**
  - Input: a name slug, the proposal text, the deltas, and `base`, the index hash the agent read.
  - It creates the change folder on a new branch of hodos's own clone, cut from `base`.
  - It lands only when `hodos check` over the resulting tree reports no finding the base lacks; else it writes nothing
    and returns the findings as a tool error.
  - It refuses an existing name, so a repeated call changes nothing; it is marked additive, not read-only.
  - It refuses a `base` older than a requirement the deltas touch; two open changes touching one requirement are a
    finding. Merge conflicts are the review's.
  - It answers the branch and the commit. Publishing the branch and opening a pull request are a configured step
    outside hodos: hodos holds no forge credential and names no vendor outside `adapter`.
- **Where it sits**: a `write` tool set named at start, off by default; a read-only flag wins over it, as in GitHub's
  server. The read tools keep their annotations whatever is switched on.
- **The human gate is the review of the branch.** Elicitation is no gate: not every client shows it.
- **It never**: edits a file under the specs in place; archives a change; deletes; pushes; commits to the served ref;
  freezes or baselines a finding; edits the configuration or the profile; takes a path as an argument; calls a model.
- Against "advise never edits a file": that rule stays whole. A write tool is a new kind of thing and a new decision,
  the owner's.

Unmeasured, settled by a fixture, no walk. A proposal with one planted defect is refused naming it, and the tree is
byte-equal after. The defects: a broken link, a requirement with no scenario, a slug holding a path, a stale base, an
existing name.

## What `nav` settles

Each row is one arm against the arm above it, paired by case, three seeds, the standard error clustered by repository.

| # | Choice | Arms | Decides by |
|---|---|---|---|
| 1 | tool names | bare verbs; `spec_` prefix | wrong-tool calls, refusals, tokens to first gold |
| 2 | descriptions | today's; purpose and next call; with an example | recall, hops, tokens read |
| 3 | caps | 1,000; 2,000; 4,000 tokens | tokens read at equal recall, continuations asked |
| 4 | being called at all | raw files and text search beside the tools: no hint; instructions; an entry-file line | share of runs that call a hodos tool, tokens |
| 5 | fewer hops | today's; `spec_route` with ids; `spec_open` with several ids; `spec_index` | hops, share of opened nodes that are gold; measured in [measurements](../measurements/nav.md#2026-12-26-the-mcp-surfaces-experiment-5-fewer-hops-on-claude-haiku-m7) |
| 6 | several trees | two corpora: an endpoint each; one endpoint with a `tree` argument | wrong-tree answers on the wrong-repository controls |

Experiment 4 needs a mixed arm `nav` lacks: the raw-file tools and the index tools in one run. Experiments 1 and 2
need `nav` to count a call of a tool that could not answer the step, a wrong-tool call; today it counts refusals only.

## Against today's decisions

| Decision | Change proposed | Evidence |
|---|---|---|
| 0009, four verbs | a fifth, the flat index, which 0009 names first and no tool serves | 0009's own evidence; unmeasured over MCP |
| 0009, resources rejected as the main surface | none; a mirror only | confirmed: clients |
| 0009, stateless continuation | none | confirmed: the protocol's handle guidance |
| index spec, the MCP requirement | instructions; described, required, enumerated parameters; steering lines | clients' docs; tool-design evidence |
| index spec, tool equals command | the tool name differs from the verb; the answer text stays equal but for the steering line | unmeasured |
| index spec, `open` one id | up to five | unmeasured |
| 0015, standard input and output only | Streamable HTTP beside it | the protocol; peers |
| 0015, the modern server only | both eras | the protocol's matrix; clients U |
| no decision | a write tool set | a new decision record |

## Unread

The bodies of every paper marked A; Cursor's own MCP page; what each client does with `_meta`, a resource link and
structured content.
