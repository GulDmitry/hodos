# Sources

[← AGENTS.md](../AGENTS.md)

What hodos watches, and where. [`refresh.md`](refresh.md) walks these tables; a finding becomes a task, a research note or a decision.

- **checked** is the day the row's page answered and its **seen** value was read; `unchecked` means never.
- Reading a source for what its row looks for is the refresh's work: the first refresh read each row checked 2026-12-25.
- **seen** is the newest release or state on that day: the next sweep reports only what is newer.
- A page that refused an automated read is marked in its row, never assumed alive.
- A row is added in the commit that first cites its source; a source nothing cites for two refreshes is removed.

## Peers and upstream

Cadence: every refresh. Releases: `gh api repos/<repo>/releases/latest --jq .tag_name`.

| source | what it is | where | look for | seen | checked |
|---|---|---|---|---|---|
| OpenSpec | the format hodos reads first, and its CLI | [`Fission-AI/OpenSpec`](https://github.com/Fission-AI/OpenSpec), <https://openspec.dev/> | a format or `validate --strict` change; ids, link checks, search or MCP arriving upstream | v2.4.2 | 2026-12-25 |
| OpenSpec pull request 1979 | requirement id labels | <https://github.com/Fission-AI/OpenSpec/pull/1979> | merged, closed or reshaped: reopens [0005](decisions/0005-static-id-checks-go-upstream-first.md) | open | 2026-12-25 |
| OpenSpec issue 2446 | a check that every scenario has a test | <https://github.com/Fission-AI/OpenSpec/issues/2446> | closed 2026-12-23, folded into issue 900: [0024](decisions/0024-test-tags-still-wait-for-openspec.md) | closed | 2026-12-25 |
| OpenSpec issue 900 | a test step between spec and code; scenario references from tests and a coverage report | <https://github.com/Fission-AI/OpenSpec/issues/900> | an accepted reference syntax: reopens [0024](decisions/0024-test-tags-still-wait-for-openspec.md) | open | 2026-12-25 |
| OpenSpec issue 2458 | OpenSpec decoupled from its default workflow; commands per workflow | <https://github.com/Fission-AI/OpenSpec/issues/2458> | what a workflow may reference; scenarios leaving the core format: reopens [0024](decisions/0024-test-tags-still-wait-for-openspec.md), touches the OpenSpec profile | open | 2026-12-25 |
| OpenSpec issue 783 | a cross-artifact quality review between propose and apply | <https://github.com/Fission-AI/OpenSpec/issues/783> | an upstream consistency check overlapping the [consistency spec](../openspec/specs/consistency/spec.md) | open | 2026-12-25 |
| GitHub Spec Kit | spec-driven workflow, its own format | [`github/spec-kit`](https://github.com/github/spec-kit) | format changes a profile must follow; an `analyze` step's checks | v1.5.1 | 2026-12-25 |
| Kiro | an IDE with requirements, design and tasks files | [`kirodotdev/Kiro`](https://github.com/kirodotdev/Kiro), <https://kiro.dev/> | its spec file shape; EARS checks | no release on GitHub | 2026-12-25 |
| Tessl | a registry of skills and plugins for agents | <https://tessl.io/>, <https://docs.tessl.io/llms.txt> | how specs are indexed and served to an agent | 26 MCP tools, none for requirement retrieval | 2026-12-24, the MCP tools page |
| BMAD Method | agent roles over planning documents | [`bmad-code-org/BMAD-METHOD`](https://github.com/bmad-code-org/BMAD-METHOD) | document shapes; any cross-document check | v7.3.0 | 2026-12-25 |
| Sphinx-Needs | typed requirement objects and links in Sphinx | [`useblocks/sphinx-needs`](https://github.com/useblocks/sphinx-needs) | link-type and schema validation; needs.json as an exchange shape | 9.4.0 per [`consistency`](research/consistency.md); the newest GitHub release is a sibling package | 2026-12-25 |
| StrictDoc | requirements documents with traceability to source | [`strictdoc-project/strictdoc`](https://github.com/strictdoc-project/strictdoc), <https://strictdoc.readthedocs.io/> | grammar, relation checks, source-file tracing | 0.33.1 | 2026-12-25 |
| OpenFastTrace | requirement tracing across artefact types | [`itsallcode/openfasttrace`](https://github.com/itsallcode/openfasttrace) | coverage rules: covered, uncovered, orphaned; GPL-3.0, read, never linked | 4.12.1 | 2026-12-25 |
| Doorstop | requirements as YAML files in git | [`doorstop-dev/doorstop`](https://github.com/doorstop-dev/doorstop), <https://doorstop.readthedocs.io/> | its link and review-stamp checks | v3.2 | 2026-12-25 |
| planlint | a dependency-graph linter for OpenSpec specs | [`ianshank/planlint`](https://github.com/ianshank/planlint) | the nearest peer of `hodos check`: each rule it has and hodos lacks | v0.1.0, pushed 2026-12-13, 1 star | 2026-12-25 |
| specsync | OpenSpec changes synced with tracker issues | [`androidand/specsync`](https://github.com/androidand/specsync) | how it identifies a change and a requirement | v0.17.0, 4 stars | 2026-12-25 |
| Specmatic | contract tests from OpenAPI and AsyncAPI | [`specmatic/specmatic`](https://github.com/specmatic/specmatic) | a machine-readable result hodos can read as a layer fact | 2.58.2 | 2026-12-25 |
| Spectral | a JSON and YAML linter with rulesets | [`stoplightio/spectral`](https://github.com/stoplightio/spectral) | ruleset format; result format | v6.17.1 | 2026-12-25 |
| oasdiff | breaking-change detection for OpenAPI | [`oasdiff/oasdiff`](https://github.com/oasdiff/oasdiff) | result format; new check kinds | v1.46.0 | 2026-12-25 |
| buf | lint and breaking-change detection for Protobuf | [`bufbuild/buf`](https://github.com/bufbuild/buf) | result format; the image as a schema source | v1.76.0 | 2026-12-25 |
| Atlas | schema inspection and migration lint | [`ariga/atlas`](https://github.com/ariga/atlas), <https://atlasgo.io/> | inspected-schema JSON; licence of the lint commands | v1.4.0 | 2026-12-25 |
| Context7 | library documentation served to agents over MCP | [`upstash/context7`](https://github.com/upstash/context7), <https://context7.com/docs/llms.txt> | its two-tool surface; refresh rules; what on-premise sends out | two tools, `resolve-library-id` and `query-docs`; context7-mcp 4.9.19 on 2026-12-23 | 2026-12-25 |
| DeepWiki | generated repository wikis with an MCP server | <https://deepwiki.com/>, <https://docs.devin.ai/work-with-devin/deepwiki-mcp> | page structure, tool surface | three tools, public repositories only | 2026-12-24, the docs page; the site answered 429 to an automated read |
| llms.txt | an index file convention for models | <https://llmstxt.org/>, [`AnswerDotAI/llms-txt`](https://github.com/AnswerDotAI/llms-txt) | a change to the shape `hodos export llms-txt` writes | 0.0.8 | 2026-12-25 |
| MCP specification | the protocol of the index verbs, both eras over stdio and Streamable HTTP | [`modelcontextprotocol/modelcontextprotocol`](https://github.com/modelcontextprotocol/modelcontextprotocol), <https://modelcontextprotocol.io/specification/latest> | a new revision; tool, resource and discovery changes | 2026-07-28 | 2026-12-25 |
| MCP roadmap | what the protocol plans | <https://modelcontextprotocol.io/development/roadmap> | search over resources; the tool result shape; progressive discovery; anything that moves [0009](decisions/0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md) | updated 2026-11-16; next release targeted 2027-03-30 | 2026-12-25 |
| MCP Registry | metadata of public MCP servers | <https://modelcontextprotocol.io/registry/about> | leaving preview; support for private servers | preview | 2026-12-24 |
| MCP clients | what each coding agent does with a server | [Claude Code](https://code.claude.com/docs/en/mcp), [Codex](https://learn.chatgpt.com/docs/extend/mcp?surface=cli), [Zed](https://zed.dev/docs/ai/mcp), [VS Code](https://code.visualstudio.com/docs/copilot/customization/mcp-servers) | limits on descriptions, instructions and results; resources or prompts reaching the model; the revision spoken | Claude Code speaks 2026-07-28 from v2.1.323; Cursor's page now redirects to docs.grok.com: resources, prompts, roots, elicitation, no limit and no revision named | 2026-12-25 |
| GitMCP | any public GitHub repository's docs as a remote MCP server | [`idosal/git-mcp`](https://github.com/idosal/git-mcp) | its endpoint per repository; private sources | four tools per repository, 8.6k stars | 2026-12-25 |
| Mintlify MCP | a docs site's hosted MCP server | <https://www.mintlify.com/docs/ai/model-context-protocol> | its tools, caps and ranking | three tools | 2026-12-24 |
| ReadMe MCP | a docs project's hosted MCP server | <https://docs.readme.com/main/docs/mcp> | its tools; search on branches | nine tools, page updated 2026-12-22 | 2026-12-24 |
| GitHub MCP server | a large server cut into tool sets | [`github/github-mcp-server`](https://github.com/github/github-mcp-server) | how write tools are switched off; dynamic tool sets | v2.4.2 | 2026-12-25 |
| Anthropic engineering posts | tool design for agents | <https://www.anthropic.com/engineering> | a post on tool design, tool search or MCP | writing tools 2025-09-11, code execution 2025-11-04, advanced tool use 2025-11-24; newest post 2026-11-25, none on tools since | 2026-12-25 |
| ast-grep | structural code search by pattern | [`ast-grep/ast-grep`](https://github.com/ast-grep/ast-grep), <https://ast-grep.github.io/> | a rule format a profile's code-symbol hook could reuse | 0.51.4 | 2026-12-25 |
| NASA FRET | structured requirements to temporal logic | [`NASA-SW-VnV/fret`](https://github.com/NASA-SW-VnV/fret) | a consistency check that needs no rewritten requirements | v3.1.0 | 2026-12-25 |
| agnix | a linter and language server for agent configuration files | [`agent-sh/agnix`](https://github.com/agent-sh/agnix) | the program the `agents` gate runs ([0022](decisions/0022-an-external-linter-is-a-program-behind-a-port.md)): its JSON shape, its exit codes, a release `hodos.yml` should pin | v0.67.0: one rule more, its JSON and exit codes unchanged; `hodos.yml` pins v0.67.0 | 2026-12-25 |
| AsItIs agent tools | a linter for agent instruction files: limits, tokens loaded, hidden content | [`Katta041/asitis-agent-tools`](https://github.com/Katta041/asitis-agent-tools) | its hidden-content rules beside the `hidden` gate's table and cues | v0.4.16, 4 stars | 2026-12-25 |
| agents-md | a linter for the Markdown agents read | [`rumpl/agents-md`](https://github.com/rumpl/agents-md) | a rule hodos lacks; it shares the line-citation ban | pushed 2026-12-07, no stars | 2026-12-25 |
| spec-drift | drift between spec rules and the code naming them, per pull request | [`SaintsLuis/spec-drift`](https://github.com/SaintsLuis/spec-drift) | how a requirement is tied to code with no tag | pushed 2026-12-06, 1 star | 2026-12-25 |
| SpecSync | module contracts checked against code, with a change lifecycle | [`CorvidLabs/spec-sync`](https://github.com/CorvidLabs/spec-sync) | its drift classes, score and stale-evidence rule; not the specsync row above | 6.6.0 per its README, 7 stars | 2026-12-25 |
| SpecGov | an artefact graph over several spec workflows, with code-to-artefact domains | [`paladini/specgov`](https://github.com/paladini/specgov) | chain completeness and staleness policies | v0.1.0, 4 stars | 2026-12-25 |
| Vale | a prose linter with rules as YAML | [`vale-cli/vale`](https://github.com/vale-cli/vale), <https://docs.vale.sh/> | its result format, as one a prose linter prints | v3.33.1 | 2026-12-25 |
| lychee | a link checker for remote URLs | [`lycheeverse/lychee`](https://github.com/lycheeverse/lychee) | what it checks that the links gate leaves to it | lychee-v0.24.2 | 2026-12-25 |
| ESLint | a JavaScript linter with a per-file result cache | [`eslint/eslint`](https://github.com/eslint/eslint), <https://eslint.org/docs/latest/use/command-line-interface> | a cache key that learns a rule's code or another file; issue 21188 and pull request 21234 landing | v10.17.0 | 2026-12-25 |
| Ruff | a Python linter with a cache per package | [`astral-sh/ruff`](https://github.com/astral-sh/ruff) | its cache key, expiry and write in `crates/ruff/src/cache.rs` | 0.17.8 | 2026-12-25 |
| Prettier | a formatter with a content-keyed cache | [`prettier/prettier`](https://github.com/prettier/prettier), <https://prettier.io/docs/cli> | plugins entering the cache key | 3.10.3 | 2026-12-25 |
| markdownlint-cli2 | a Markdown linter, no cache | [`DavidAnson/markdownlint-cli2`](https://github.com/DavidAnson/markdownlint-cli2) | a cache arriving, and its key | v0.25.0 per its README; no GitHub release | 2026-12-25 |
| Salsa | incremental computation by memoized queries, under rust-analyzer | [`salsa-rs/salsa`](https://github.com/salsa-rs/salsa), <https://salsa-rs.github.io/salsa/> | a memo kept on disk between processes; durability | salsa-v0.29.0 | 2026-12-25 |
| Bazel | a build tool with an action cache and a content-addressed store | [`bazelbuild/bazel`](https://github.com/bazelbuild/bazel), <https://bazel.build/remote/caching> | what its action key holds; its known stale cases | 9.4.0 | 2026-12-25 |
| TypeScript | a compiler keeping its project graph between builds | [`microsoft/TypeScript`](https://github.com/microsoft/TypeScript), <https://www.typescriptlang.org/tsconfig/> | what `.tsbuildinfo` holds and when it is refused | v7.1.2 | 2026-12-25 |
| Arazzo | the OpenAPI Initiative's workflow format | [`OAI/Arazzo-Specification`](https://github.com/OAI/Arazzo-Specification), <https://spec.openapis.org/arazzo/latest.html> | a field for effects, confirmation or agents; the shape a task card exports to | 1.1.0 | 2026-12-25 |
| Arazzo engine | a runner and a generator of Arazzo workflows | [`jentic/arazzo-engine`](https://github.com/jentic/arazzo-engine) | workflows generated from OpenAPI; any check of a workflow against its API | arazzo_runner/v0.9.2 | 2026-12-25 |
| Agent Skills | the `SKILL.md` folder format | [`agentskills/agentskills`](https://github.com/agentskills/agentskills), <https://agentskills.io/specification> | limits and load levels a pack export must fit | no release; pushed 2026-11-04 | 2026-12-25 |
| AGENTS.md | a context-file convention for coding agents | <https://agents.md/> | scope moving from building code to operating a product | no version | 2026-12-25 |
| WebMCP | a browser draft: a page registers tools for an agent | <https://webmachinelearning.github.io/webmcp/> | effect hints, confirmation, task-level tools; leaving draft | Draft Community Group Report 2026-12-24 | 2026-12-25, first 100k characters |
| Speakeasy MCP | an MCP server generated from OpenAPI | <https://www.speakeasy.com/docs/standalone-mcp/build-server> | task-level tools or a drift check arriving in a generator | unknown | 2026-12-25 |
| Playwright MCP | a browser driven through accessibility snapshots | [`microsoft/playwright-mcp`](https://github.com/microsoft/playwright-mcp) | the page representation a tester arm uses | v0.0.88 | 2026-12-25 |
| Schemathesis | property-based API tests from OpenAPI | [`schemathesis/schemathesis`](https://github.com/schemathesis/schemathesis) | the tester baseline; stateful checks; result format | v4.36.5 | 2026-12-25 |
| EvoMaster | search-based API test generation | [`WebFuzzing/EvoMaster`](https://github.com/WebFuzzing/EvoMaster) | a second tester baseline | v6.3.0 | 2026-12-25 |
| AppWorld | apps, APIs and tasks with state-based checks | [`StonyBrookNLP/appworld`](https://github.com/StonyBrookNLP/appworld) | the first experiment's environment: licence, local run, task format | v0.1.3.post1 | 2026-12-25 |
| Respector | OpenAPI from static analysis of Java services | [`nntzuekai/Respector`](https://github.com/nntzuekai/Respector) | its precision and recall tables; frameworks covered | 22 commits, no release | 2026-12-25 |
| GitNexus | a local code graph of many repositories, served over a CLI and MCP | [`abhigyanpatwari/GitNexus`](https://github.com/abhigyanpatwari/GitNexus) | a permissive licence or a file export: reopens [0035](decisions/0035-code-facts-come-from-tree-sitter-ng-and-scip-is-read-only.md); PolyForm Noncommercial 1.0.0 in its `LICENSE` | v1.6.12 | 2026-12-28 |
| Codebase-Memory MCP | a persistent code graph for agents, served over MCP | [`DeusData/codebase-memory-mcp`](https://github.com/DeusData/codebase-memory-mcp) | a documented schema and a determinism claim: reopens [0035](decisions/0035-code-facts-come-from-tree-sitter-ng-and-scip-is-read-only.md); MIT; both still missing, unverified since 2026-12-25 | v0.13.0 | 2026-12-28 |

## Research

Cadence: every refresh. A query returns the papers submitted since the row's checked date.

### arXiv queries

Run each as `https://export.arxiv.org/api/query?search_query=<query>&sortBy=submittedDate&sortOrder=descending&max_results=50`,
spaces as `+`, quotes as `%22`. New listings by category: <https://arxiv.org/list/cs.SE/recent>,
<https://arxiv.org/list/cs.IR/recent>, <https://arxiv.org/list/cs.CL/recent>.

| topic | query | feeds | results | checked |
|---|---|---|---|---|
| spec-driven development | `cat:cs.SE AND (all:"spec-driven development" OR all:"specification-driven development")` | every note | 27 | 2026-12-25, read back to 2026-12-23 |
| requirements consistency | `cat:cs.SE AND all:requirements AND (all:inconsistency OR all:contradiction OR all:conflict)` | [`consistency`](research/consistency.md) | 439 | 2026-12-25, read back to 2026-12-23 |
| traceability | `cat:cs.SE AND all:traceability AND (all:requirements OR all:"test links")` | [`consistency`](research/consistency.md) | 271 | 2026-12-25, read back to 2026-12-23 |
| agent retrieval, context engineering | `(cat:cs.SE OR cat:cs.IR OR cat:cs.CL) AND (all:"context engineering" OR all:"context retrieval") AND all:"coding agents"` | [`retrieval`](research/retrieval.md) | 14 | 2026-12-25, read back to 2026-12-23 |
| progressive disclosure | `(cat:cs.CL OR cat:cs.IR OR cat:cs.SE) AND all:"progressive disclosure"` | [`retrieval`](research/retrieval.md) | 23 | 2026-12-25, read back to 2026-12-23 |
| code-agent benchmarks | `(cat:cs.SE OR cat:cs.IR) AND (all:ContextBench OR all:"Agent Retrieval Bench" OR all:"SWE-bench")` | [`retrieval`](research/retrieval.md#hodos-nav-evaluation) | 486 | 2026-12-25, read back to 2026-12-23 |
| agent context files | `(cat:cs.SE OR cat:cs.CL) AND (all:"AGENTS.md" OR all:"context files") AND all:agents` | [`retrieval`](research/retrieval.md) | 37 | 2026-12-25, read back to 2026-12-23 |
| mutation testing with models | `cat:cs.SE AND all:"mutation testing" AND (all:LLM OR all:"language model")` | [0010](decisions/0010-a-model-check-advises-until-its-precision-is-measured.md), `proof` | 47 | 2026-12-25, read back to 2026-12-23 |
| app documentation for agents | `(cat:cs.SE OR cat:cs.CL OR cat:cs.AI) AND (all:"agent skills" OR all:"tool documentation" OR all:"tool descriptions") AND all:agents` | [`app-index`](research/app-index.md) | unchecked | unchecked |
| agents as testers | `cat:cs.SE AND (all:"web testing" OR all:"REST API testing") AND (all:LLM OR all:agent)` | [`app-index`](research/app-index.md) | unchecked | unchecked |
| spec recovery | `cat:cs.SE AND all:OpenAPI AND (all:inference OR all:generation) AND all:"source code"` | [`app-index`](research/app-index.md) | unchecked | unchecked |

### Venues

Cadence: once a year, when the proceedings appear. Read the accepted-paper list for the query topics above.

| venue | field | proceedings | checked |
|---|---|---|---|
| ICSE | software engineering | <https://conf.researchr.org/series/icse>, <https://dl.acm.org/conference/icse> | 2026-12-23 reachable; the ACM page refused an automated read |
| FSE | software engineering | <https://conf.researchr.org/series/fse>, <https://dl.acm.org/conference/fse> | 2026-12-23 reachable; the ACM page refused an automated read |
| ASE | automated software engineering | <https://conf.researchr.org/series/ase>, <https://dl.acm.org/conference/ase> | 2026-12-23 reachable; the ACM page refused an automated read |
| RE | requirements engineering | <https://conf.researchr.org/series/RE>, <https://ieeexplore.ieee.org/xpl/conhome/1000630/all-proceedings> | 2026-12-23 reachable |
| ISSTA | testing and analysis | <https://conf.researchr.org/series/issta>, <https://dl.acm.org/conference/issta> | 2026-12-23 reachable; the ACM page refused an automated read |
| SIGIR | information retrieval | <https://sigir.org/>, <https://dl.acm.org/conference/ir> | 2026-12-23 reachable; the ACM page refused an automated read |
| ACL, EMNLP | language processing | <https://aclanthology.org/venues/acl/>, <https://aclanthology.org/venues/emnlp/> | 2026-12-23 reachable |
| NeurIPS, Datasets and Benchmarks track | benchmarks | <https://proceedings.neurips.cc/> | 2026-12-23 reachable |

## Quality standards

Cadence: every refresh, read by refresh gate 0 for what changed since **checked**.

| standard | where | look for | checked |
|---|---|---|---|
| ISO/IEC 25010 product quality model | <https://iso25000.com/en/iso-25000-standards/iso-25010> | a characteristic no gate or spec covers | 2026-12-25 |
| OpenSSF Scorecard checks | <https://github.com/ossf/scorecard/blob/main/docs/checks.md>, <https://scorecard.dev/> | a new check, or one under its maximum | 2026-12-25 |
| SLSA build track, v1.2 | <https://slsa.dev/spec/v1.2/build-track-basics> | the level the release build meets, and the next one's requirements | 2026-12-25 |
| Command Line Interface Guidelines | <https://clig.dev/> | a guideline `cli` breaks: help, output, errors, exit codes, flags | 2026-12-25 |
| SARIF 2.1.0, Errata 01 | <https://docs.oasis-open.org/sarif/sarif/v2.1.0/sarif-v2.1.0.html> | a new errata or version, and what a code host reads of `--format sarif` | 2026-12-24 |

## Papers the design cites

Cadence: every refresh. A new version, an erratum, a published venue or a follow-up changes the note that cites it.
One call lists every current version: `https://export.arxiv.org/api/query?id_list=<ids, comma-separated>`.

| id | title | cited by | version seen | checked |
|---|---|---|---|---|
| arXiv [2607.17598](https://arxiv.org/abs/2607.17598) | Is Progressive Disclosure All You Need for Long-Context Agents? | [`retrieval`](research/retrieval.md), [0009](decisions/0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md) | v1 | 2026-12-25 |
| arXiv [2607.04576](https://arxiv.org/abs/2607.04576) | Progressive Disclosure for LLM-Maintained Wiki Knowledge Bases: a Preregistered Ablation | [`retrieval`](research/retrieval.md) | v2 | 2026-12-25 |
| arXiv [2602.05892](https://arxiv.org/abs/2602.05892) | ContextBench: A Benchmark for Context Retrieval in Coding Agents | [`retrieval`](research/retrieval.md), [0009](decisions/0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md) | v3 | 2026-12-25 |
| arXiv [2607.24882](https://arxiv.org/abs/2607.24882) | Agent Retrieval Bench: Evaluating Repository Context Retrieval for Coding Agents | [`retrieval`](research/retrieval.md) | v1 | 2026-12-25 |
| arXiv [2602.11988](https://arxiv.org/abs/2602.11988) | Evaluating AGENTS.md: Are Repository-Level Context Files Helpful for Coding Agents? | [`retrieval`](research/retrieval.md) | v3 | 2026-12-25 |
| arXiv [2411.00640](https://arxiv.org/abs/2411.00640) | Adding Error Bars to Evals: A Statistical Approach to Language Model Evaluations | [`retrieval`](research/retrieval.md#hodos-nav-evaluation) | v1 | 2026-12-25 |
| arXiv [2502.11371](https://arxiv.org/abs/2502.11371) | RAG vs. GraphRAG: A Systematic Evaluation and Key Insights | [`retrieval`](research/retrieval.md) | v4 | 2026-12-25 |
| arXiv [2506.05690](https://arxiv.org/abs/2506.05690) | When to use Graphs in RAG: A Comprehensive Analysis for Graph Retrieval-Augmented Generation | [`retrieval`](research/retrieval.md) | v3 | 2026-12-25 |
| arXiv [1603.07466](https://arxiv.org/abs/1603.07466) | Semantics and Analysis of DMN Decision Tables | [`consistency`](research/consistency.md) | v1 | 2026-12-25 |
| arXiv [2412.01657](https://arxiv.org/abs/2412.01657) | PassionNet: An Innovative Framework for Duplicate and Conflicting Requirements Identification | [`consistency`](research/consistency.md) | v1 | 2026-12-25 |
| arXiv [2610.01847](https://arxiv.org/abs/2610.01847) | Detecting Inconsistencies in Model Specifications with LLM-as-Verifier Reasoning | [`consistency`](research/consistency.md), [0010](decisions/0010-a-model-check-advises-until-its-precision-is-measured.md) | v1 | 2026-12-25 |
| arXiv [2605.29442](https://arxiv.org/abs/2605.29442) | How Coding Agents Fail Their Users: A Large-Scale Analysis of Developer-Agent Misalignment in 20,574 Real-World Sessions | [`consistency`](research/consistency.md) | v2 | 2026-12-25 |
| arXiv [2611.05094](https://arxiv.org/abs/2611.05094) | A Gated Spec-Driven Workflow: An Audit-Trail Study of Coding-Agent Work | [`consistency`](research/consistency.md), [0010](decisions/0010-a-model-check-advises-until-its-precision-is-measured.md) | v1 | 2026-12-25 |
| arXiv [2206.04462](https://arxiv.org/abs/2206.04462) | When Traceability Goes Awry: an Industrial Experience Report | [`consistency`](research/consistency.md), [0008](decisions/0008-one-typed-graph-built-by-format-profiles.md), [0019](decisions/0019-proof-is-a-ring-that-advises-until-its-precision-is-measured.md) | v1 | 2026-12-25 |
| arXiv [2406.09843](https://arxiv.org/abs/2406.09843) | A Comprehensive Study on Large Language Models for Mutation Testing | [0019](decisions/0019-proof-is-a-ring-that-advises-until-its-precision-is-measured.md) | v5 | 2026-12-25 |
| arXiv [2501.12862](https://arxiv.org/abs/2501.12862) | Mutation-Guided LLM-based Test Generation at Meta | [0019](decisions/0019-proof-is-a-ring-that-advises-until-its-precision-is-measured.md) | v1 | 2026-12-25 |
| arXiv [2608.25202](https://arxiv.org/abs/2608.25202) | Spec-Driven Development as Prescribed and as Practiced | [`consistency`](research/consistency.md) | v5 | 2026-12-25 |
| arXiv [2612.40537](https://arxiv.org/abs/2612.40537) | Spec Decay in OpenSpec: An Empirical Study of Spec-Code Contradictions | [`consistency`](research/consistency.md) | v1 | 2026-12-25 |
| arXiv [2304.09433](https://arxiv.org/abs/2304.09433) | Language Models Enable Simple Systems for Generating Structured Views of Heterogeneous Data Lakes (EVAPORATE) | [`format-profiles`](research/format-profiles.md) | v3 | 2026-12-25 |
| arXiv [2602.14878](https://arxiv.org/abs/2602.14878) | Model Context Protocol (MCP) Tool Descriptions Are Smelly! | [`mcp-surface`](research/mcp-surface.md) | v3 | 2026-12-25 |
| arXiv [2508.01780](https://arxiv.org/abs/2508.01780) | LiveMCPBench: Can Agents Navigate an Ocean of MCP Tools? | [`mcp-surface`](research/mcp-surface.md) | v2 | 2026-12-25 |
| arXiv [2508.20453](https://arxiv.org/abs/2508.20453) | MCP-Bench: Benchmarking Tool-Using LLM Agents with Complex Real-World Tasks via MCP Servers | [`mcp-surface`](research/mcp-surface.md) | v1 | 2026-12-25 |
| arXiv [2602.00933](https://arxiv.org/abs/2602.00933) | MCP-Atlas: A Large-Scale Benchmark for Tool-Use Competency with Real MCP Servers | [`mcp-surface`](research/mcp-surface.md) | v3 | 2026-12-25 |
| arXiv [2505.03275](https://arxiv.org/abs/2505.03275) | RAG-MCP: Mitigating Prompt Bloat in LLM Tool Selection via Retrieval-Augmented Generation | [`mcp-surface`](research/mcp-surface.md) | v1 | 2026-12-25 |
| arXiv [2612.17474](https://arxiv.org/abs/2612.17474) | Selective Tool-Context Calibration for MCP Agents | [`mcp-surface`](research/mcp-surface.md) | v1 | 2026-12-25 |
| Néron, Tolmach, Visser, Wachsmuth, ESOP 2015, [10.1007/978-3-662-46669-8_9](https://doi.org/10.1007/978-3-662-46669-8_9) | A Theory of Name Resolution | [`format-profiles`](research/format-profiles.md) | no arXiv id; LNCS pages 205-231 | 2026-12-25, by Crossref; Springer answered 503 |
| SAT-LLM, ASE 2024 NIER, [10.1145/3691620.3695302](https://doi.org/10.1145/3691620.3695302) | Translation Titans, Reasoning Challenges: Satisfiability-Aided Language Models for Detecting Conflicting Requirements | [`consistency`](research/consistency.md) | no arXiv id; full text on par.nsf.gov | 2026-12-25 |
| Ding and Suel, SIGIR 2011, [10.1145/2009916.2010048](https://doi.org/10.1145/2009916.2010048) | Faster top-k document retrieval using block-max indexes | [`any-size`](research/any-size.md) | no arXiv id; pages 993-1002 | 2026-12-28, by Crossref |
| arXiv [2602.11224](https://arxiv.org/abs/2602.11224) | Agent-Diff: Benchmarking LLM Agents on Enterprise API Tasks via Code Execution with State-Diff-Based Evaluation | [`app-index`](research/app-index.md) | v3 | 2026-12-25 |
| arXiv [2602.12670](https://arxiv.org/abs/2602.12670) | SkillsBench: Benchmarking How Well Agent Skills Work Across Diverse Tasks | [`app-index`](research/app-index.md) | v4 | 2026-12-25 |
| arXiv [2608.14036](https://arxiv.org/abs/2608.14036) | Demystifying Agent Skills: Why They Work-Until They Don't | [`app-index`](research/app-index.md) | v1 | 2026-12-25 |
| arXiv [2606.15017](https://arxiv.org/abs/2606.15017) | Are Online Skill and Memory Modules Always Worth Their Tokens? A Budget-Constrained Study of Web Agents | [`app-index`](research/app-index.md) | v2 | 2026-12-25 |
| arXiv [2604.03465](https://arxiv.org/abs/2604.03465) | The Tool Illusion: Rethinking Tool Use in Web Agents | [`app-index`](research/app-index.md) | v2 | 2026-12-25 |
| arXiv [2308.00675](https://arxiv.org/abs/2308.00675) | Tool Documentation Enables Zero-Shot Tool-Usage with Large Language Models | [`app-index`](research/app-index.md) | v1 | 2026-12-25 |
| arXiv [2401.06201](https://arxiv.org/abs/2401.06201) | EASYTOOL: Enhancing LLM-based Agents with Concise Tool Instruction | [`app-index`](research/app-index.md) | v3 | 2026-12-25 |
| arXiv [2409.07429](https://arxiv.org/abs/2409.07429) | Agent Workflow Memory | [`app-index`](research/app-index.md) | v1 | 2026-12-25 |
| arXiv [2310.03720](https://arxiv.org/abs/2310.03720) | SteP: Stacked LLM Policies for Web Actions | [`app-index`](research/app-index.md) | v4 | 2026-12-25 |
| arXiv [2410.16464](https://arxiv.org/abs/2410.16464) | Beyond Browsing: API-Based Web Agents | [`app-index`](research/app-index.md) | v3 | 2026-12-25 |
| arXiv [2407.18901](https://arxiv.org/abs/2407.18901) | AppWorld: A Controllable World of Apps and People for Benchmarking Interactive Coding Agents | [`app-index`](research/app-index.md) | v1 | 2026-12-25 |
| arXiv [2406.12045](https://arxiv.org/abs/2406.12045) | tau-bench: A Benchmark for Tool-Agent-User Interaction in Real-World Domains | [`app-index`](research/app-index.md) | v1 | 2026-12-25 |
| arXiv [2307.13854](https://arxiv.org/abs/2307.13854) | WebArena: A Realistic Web Environment for Building Autonomous Agents | [`app-index`](research/app-index.md) | v4 | 2026-12-25 |
| arXiv [2404.07972](https://arxiv.org/abs/2404.07972) | OSWorld: Benchmarking Multimodal Agents for Open-Ended Tasks in Real Computer Environments | [`app-index`](research/app-index.md) | v2 | 2026-12-25 |
| arXiv [2410.06703](https://arxiv.org/abs/2410.06703) | ST-WebAgentBench: A Benchmark for Evaluating Safety and Trustworthiness in Web Agents | [`app-index`](research/app-index.md) | v7 | 2026-12-25 |
| arXiv [2406.13352](https://arxiv.org/abs/2406.13352) | AgentDojo: A Dynamic Environment to Evaluate Prompt Injection Attacks and Defenses for LLM Agents | [`app-index`](research/app-index.md) | v3 | 2026-12-25 |
| arXiv [2506.08837](https://arxiv.org/abs/2506.08837) | Design Patterns for Securing LLM Agents against Prompt Injections | [`app-index`](research/app-index.md) | v3 | 2026-12-25 |
| arXiv [2601.12735](https://arxiv.org/abs/2601.12735) | OOPS: Automated generation of REST API specification via LLMs | [`app-index`](research/app-index.md) | v2 | 2026-12-25 |
| arXiv [2611.36386](https://arxiv.org/abs/2611.36386) | OASIS: Static and Dynamic OpenAPI Specification Inference | [`app-index`](research/app-index.md) | v1 | 2026-12-25 |
| arXiv [2606.27665](https://arxiv.org/abs/2606.27665) | LLM-Assisted Model-Based GUI Testing for Vue.js Web Applications | [`app-index`](research/app-index.md) | v1 | 2026-12-25 |
| arXiv [2405.00393](https://arxiv.org/abs/2405.00393) | Unleashing the Power of LLM to Infer State Machine from the Protocol Implementation | [`app-index`](research/app-index.md) | unread | unchecked |
| arXiv [2112.10328](https://arxiv.org/abs/2112.10328) | Deriving Semantics-Aware Fuzzers from Web API Schemas | [`app-index`](research/app-index.md) | v1 | 2026-12-25 |
| arXiv [2204.08348](https://arxiv.org/abs/2204.08348) | Automated Test Generation for REST APIs: No Time to Rest Yet | [`app-index`](research/app-index.md) | v3 | 2026-12-25 |
| arXiv [2411.07098](https://arxiv.org/abs/2411.07098) | A Multi-Agent Approach for REST API Testing with Semantic Graphs and LLM-Driven Inputs | [`app-index`](research/app-index.md) | v2 | 2026-12-25 |
| arXiv [2501.08598](https://arxiv.org/abs/2501.08598) | LlamaRestTest: Effective REST API Testing with Small Language Models | [`app-index`](research/app-index.md) | v2 | 2026-12-25 |
| arXiv [2602.11724](https://arxiv.org/abs/2602.11724) | WebTestPilot: Agentic End-to-End Web Testing against Natural Language Specification by Inferring Oracles with Symbolized GUI Elements | [`app-index`](research/app-index.md) | v3 | 2026-12-25 |
| arXiv [2603.25226](https://arxiv.org/abs/2603.25226) | WebTestBench: Evaluating Computer-Use Agents towards End-to-End Automated Web Testing | [`app-index`](research/app-index.md) | v1 | 2026-12-25 |
| Néron, Tolmach, Visser, ESOP 2015 | A Theory of Name Resolution | [`format-profiles`](research/format-profiles.md) | no arXiv id | unchecked |
| SAT-LLM, ASE 2024 | requirement conflicts found by a model and an SMT solver | [`consistency`](research/consistency.md) | primary page not found yet | unchecked |

Titles and versions come from the arXiv API on the checked date; the findings each note draws from them keep their own status there.

## Corpora

The trees every gate and `nav` arm is measured on (`docs/research/test-stand.md`, step 1), each pinned at the commit
[`stand/corpora.yml`](../stand/corpora.yml) names; [`measurements.md`](measurements.md) names the commit each figure was
taken at.

| corpus | source | licence | checked |
|---|---|---|---|
| hodos | this repository | Apache-2.0 | 2026-12-24 |
| jagt | jagt's public repository, its `openspec/` tree, on branch `release` | Apache-2.0 | 2026-12-24 |
| OpenSpec | [`Fission-AI/OpenSpec`](https://github.com/Fission-AI/OpenSpec) | MIT | 2026-12-24 |
| nita-webapp | [`Juniper/nita-webapp`](https://github.com/Juniper/nita-webapp) | Apache-2.0 | 2026-12-24 |
| undatum | [`datenoio/undatum`](https://github.com/datenoio/undatum) | MIT | 2026-12-24 |

The public three were picked from a GitHub code search for `### Requirement:` under `openspec/specs/` on 2026-12-24: the
upstream's own tree and the two largest trees under a permissive licence (48, 31 and 27 `spec.md` files).

## Technologies

Cadence: every refresh, with the dependency bumps. The version's home is the file named; this column is what that file held on the checked date.

| technology | source | version | checked |
|---|---|---|---|
| Java | <https://openjdk.org/projects/jdk/25/> | 25, `.tool-versions` | 2026-12-23 |
| Gradle | <https://docs.gradle.org/current/release-notes.html> | 9.9.4, `gradle/wrapper/gradle-wrapper.properties` | 2026-12-25 |
| OpenSpec CLI | <https://github.com/Fission-AI/OpenSpec> | 2.4.2, `.github/workflows/ci.yml` | 2026-12-23 |
| Anthropic Messages API | <https://docs.anthropic.com/en/api/messages> | header `anthropic-version: 2023-06-01`, `MessagesJson`; tool use and usage as read for the plan, the wire shape unverified against a live endpoint until the pilot | 2026-12-24 |
| ArchUnit | <https://github.com/TNG/ArchUnit> | 1.5.1, `libs.versions.toml` | 2026-12-23 |
| AssertJ | <https://github.com/assertj/assertj> | 3.27.7, `libs.versions.toml` | 2026-12-23 |
| Checkstyle | <https://github.com/checkstyle/checkstyle> | 14.4.0, `libs.versions.toml` | 2026-12-23 |
| commonmark-java | <https://github.com/commonmark/commonmark-java> | 0.32.0 with its tables and YAML front-matter extensions, `libs.versions.toml`; 0.33.0 is out | 2026-12-23 |
| CycloneDX Gradle plugin | <https://github.com/CycloneDX/cyclonedx-gradle-plugin> | 3.6.1, `libs.versions.toml` | 2026-12-23 |
| Error Prone | <https://github.com/google/error-prone> | 2.52.0, `libs.versions.toml` | 2026-12-23 |
| Error Prone Gradle plugin | <https://github.com/tbroyer/gradle-errorprone-plugin> | 5.2.0, `libs.versions.toml` | 2026-12-23 |
| google-java-format | <https://github.com/google/google-java-format> | 2.0.0, `libs.versions.toml` | 2026-12-23 |
| Jackson 3 YAML | <https://github.com/FasterXML/jackson-dataformats-text> | 3.3.1, `libs.versions.toml` | 2026-12-23 |
| JaCoCo | <https://github.com/jacoco/jacoco> | 0.8.16, `libs.versions.toml` | 2026-12-23 |
| JSpecify | <https://github.com/jspecify/jspecify> | 1.0.1, `libs.versions.toml` | 2026-12-23 |
| JUnit | <https://github.com/junit-team/junit-framework> | 6.1.3, `libs.versions.toml` | 2026-12-23 |
| jqwik | <https://github.com/jqwik-team/jqwik> | 1.10.2, `libs.versions.toml` | 2026-12-23 |
| json-schema-validator | <https://github.com/networknt/json-schema-validator> | 3.0.9, `libs.versions.toml` | 2026-12-23 |
| jsoup | <https://github.com/jhy/jsoup> | 1.24.1, `libs.versions.toml` | 2026-12-23 |
| JavaParser | <https://github.com/javaparser/javaparser> | 3.29.0, `libs.versions.toml`; Apache-2.0 of its dual licence; language level `JAVA_25` | 2026-12-24 |
| MCP Java SDK | <https://github.com/modelcontextprotocol/java-sdk> | 2.2.1 (`mcp`: `mcp-core`, `mcp-json-jackson3`, Reactor 3.9.0), `libs.versions.toml`; its modern server answers `server/discover` with versions and capabilities, `tools/list` the tools | 2026-12-24 |
| Jetty | <https://jetty.org/docs/jetty/12.1/programming-guide/server/http.html> | 12.1.16 (`jetty-server`, `jetty-ee11-servlet`), `libs.versions.toml`; embedded, serves the SDK's two HTTP servlets | 2026-12-24 |
| NullAway | <https://github.com/apache/nullaway> | 0.14.3, `libs.versions.toml` | 2026-12-23 |
| OpenAI-compatible chat API | <https://github.com/ollama/ollama/blob/main/docs/openai.md> | `/v1/chat/completions` with `tools`, `ChatJson`; usage on an answer and the wire shape unverified against a live endpoint until the pilot | 2026-12-24 |
| swagger-parser | <https://github.com/swagger-api/swagger-parser> | 2.1.49 (`swagger-parser-v3`, OpenAPI 3.0 and 3.1, Apache-2.0), `libs.versions.toml`; brings Jackson 2 and swagger-core 2.2.55; source locations of its model unverified | 2026-12-24 |
| Jena SHACL | <https://jena.apache.org/documentation/shacl/> | 6.4.0 (`jena-shacl`, Apache-2.0, Java 21 floor), `libs.versions.toml`; brings jena-arq with Thrift, protobuf and Titanium JSON-LD | 2026-12-24 |
| protobuf-java | <https://github.com/protocolbuffers/protobuf> | 4.36.2 (BSD-3-Clause), `libs.versions.toml`, the version Jena already brings; reads a descriptor set, no `.proto` text | 2026-12-24 |
| Structurizr DSL | <https://docs.structurizr.com/dsl> | 6.2.4 (`structurizr-dsl`, Apache-2.0), `libs.versions.toml`; read only where no workspace JSON export is committed, with script, plugin and HTTP features off | 2026-12-25 |
| AsyncAPI | <https://www.asyncapi.com/docs/reference/specification/v3.0.0> | 2.x and 3.0 channels read by Jackson, no AsyncAPI parser (jasyncapi is a pre-release); the 3.0 channel `address`, a string or null for unknown, under a channel id: the page, 2026-12-25 | 2026-12-25 |
| JGit | <https://github.com/eclipse-jgit/jgit> | 8.0.0.202612020050-r (`org.eclipse.jgit`), `libs.versions.toml`; reads a git history and a git source in process, no `git` program | 2026-12-27 |
| Apache Commons Exec | <https://commons.apache.org/proper/commons-exec/>; a library that could replace `Program`; reads: whether `ExecuteWatchdog` kills descendants | 1.6.0 published 2025-11-25 | 2026-12-27 |
| zt-exec | <https://github.com/zeroturnaround/zt-exec>; the other candidate; kills no descendants, `zt-process-killer` does | 1.13.0 per its install snippet | 2026-12-27 |
| Jazzer | <https://github.com/CodeIntelligenceTesting/jazzer>; a coverage-guided JVM fuzzer, not adopted: [testing](rules/testing.md) | v0.30.0, Apache-2.0 per GitHub's licence API; its native agent's licence unverified | 2026-12-28 |
| SLF4J | <https://github.com/qos-ch/slf4j> | 2.0.20 (`slf4j-nop`), `libs.versions.toml`; the `cli` runtime binding that silences JGit's logging | 2026-12-27 |
| graphql-java | <https://github.com/graphql-java/graphql-java> | 26.2, `libs.versions.toml`; parses an SDL file into declared types and fields | 2026-12-27 |
| tree-sitter-ng | <https://github.com/bonede/tree-sitter-ng> | tree-sitter 0.26.6 with the grammars java 0.23.5, php 0.24.2 and typescript 0.23.2 (`io.github.bonede`), `libs.versions.toml`; reads a declaration of a non-Java source file | 2026-12-27 |
| agnix | <https://github.com/agent-sh/agnix> | 0.67.0 (npm `@avifen/agnix`), `ci.yml` and `nightly.yml`; the release `hodos.yml` pins for the `agents` gate | 2026-12-27 |
| JSqlParser | <https://github.com/JSQLParser/JSqlParser> | 5.4 (dual LGPL-2.1 or Apache-2.0, taken under Apache-2.0), `libs.versions.toml`; no dependency of its own; a statement it reads as unsupported is skipped | 2026-12-24 |
| Spring Boot physical naming | <https://docs.spring.io/spring-boot/how-to/data-access.html>, Hibernate's [`PhysicalNamingStrategySnakeCaseImpl`](https://github.com/hibernate/hibernate-orm/blob/main/hibernate-core/src/main/java/org/hibernate/boot/model/naming/PhysicalNamingStrategySnakeCaseImpl.java) | Spring Boot 4.2.0: `CamelCaseToUnderscoresNamingStrategy`, now Hibernate's deprecated subclass of the snake_case strategy, maps every unquoted table and column name, annotated or not; a quoted name stays; `PhysicalNames` | 2026-12-24 |
| GraalVM Native Image | <https://www.graalvm.org/latest/reference-manual/native-image/>, [research](research/native-image.md) | Community Edition for JDK 25, `GRAALVM_HOME`; Native Build Tools 1.1.21, `libs.versions.toml`; experimental: Oracle left it out of Java SE after GraalVM for JDK 24, unverified | 2026-12-25 |
| picocli | <https://github.com/remkop/picocli> | 4.7.7, `libs.versions.toml` | 2026-12-23 |
| PIT | <https://github.com/hcoles/pitest> | 1.30.2, `libs.versions.toml` | 2026-12-23 |
| PIT Gradle plugin | <https://github.com/szpak/gradle-pitest-plugin> | 1.19.0, `libs.versions.toml` | 2026-12-23 |
| PIT JUnit 5 plugin | <https://github.com/pitest/pitest-junit5-plugin> | 1.2.3, `libs.versions.toml` | 2026-12-23 |
| PMD | <https://github.com/pmd/pmd> | 7.29.0, `libs.versions.toml` | 2026-12-23 |
| CPD Gradle plugin | <https://github.com/aaschmid/gradle-cpd-plugin> | 4.0, `libs.versions.toml` | 2026-12-23 |
| RE2/J | <https://github.com/google/re2j> | 1.9, `libs.versions.toml` | 2026-12-23 |
| Spotless | <https://github.com/diffplug/spotless> | 8.11.0, `libs.versions.toml` | 2026-12-23 |
| GitHub Actions | <https://docs.github.com/en/actions> | each action's commit and version: its `uses:` line in `.github/workflows/` | 2026-12-23 |
| osv-scanner | <https://google.github.io/osv-scanner/> | the `google/osv-scanner-action` pin in `release.yml`; `scan source -L` reads a `*.cdx.json` SBOM, exit 1 on a known vulnerability | 2026-12-24 |
| Artifact attestations | <https://github.com/actions/attest> | the `actions/attest` pin in `release.yml`; provenance without `sbom-path`, an SBOM attestation with it | 2026-12-24 |
| GitHub immutable releases | <https://docs.github.com/en/code-security/concepts/supply-chain-security/immutable-releases> | draft, attach every asset, publish; read for [0020](decisions/0020-a-tag-releases-the-distribution-and-native-binaries-on-github.md) | 2026-12-24 |
| CodeQL | <https://codeql.github.com/> | the `github/codeql-action` pin in `codeql.yml` | 2026-12-23 |
| OpenSSF Scorecard | <https://securityscorecards.dev/> | the `ossf/scorecard-action` pin in `scorecard.yml` | 2026-12-23 |
| gitleaks | <https://github.com/gitleaks/gitleaks> | 8.30.1, `secret-scan.yml`; MIT, the binary, never the separately licensed action | 2026-12-23 |
| actionlint | <https://rhysd.github.io/actionlint/> | 1.7.12, the developer's machine; not in CI | 2026-12-23 |

For the technology rows, checked means the source answered and the version was read from its home file; no release notes were read.
