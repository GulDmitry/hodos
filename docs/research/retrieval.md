# Retrieval structure from Markdown specs

Research checked 2026-12-23; the evidence rows from the Cursor blog down re-read 2026-12-25. "snippet" = seen only in search excerpts; "unverified" = not confirmed on a primary page.

## Evidence

| Source | Finding | Status |
|---|---|---|
| arXiv 2607.17598 (progressive disclosure) | One flat index (always-loaded table, one line + description per chunk) beat a hierarchical router. gpt-5.4-mini En.MC 0.9126 flat vs 0.6398 hierarchical; 20 books Codex En.QA raw 0.257, flat 0.462, hier 0.267. Tokens at K=20 68.3M vs 32.5M; hybrid RAG (BM25+BGE-M3+RRF+reranker) trailed flat (0.7628 vs 0.9126). Books only; Codex with grep gained nothing on one book | primary |
| arXiv 2607.04576 (wiki ablation) | Capable agent never loaded the big index, inferred page paths; cost fell; quality judged by a model with poor human agreement | primary abstract |
| Anthropic skills best practices | Body <500 lines; references one level deep (nested files get partial reads); TOC for files >100 lines; one term per concept; descriptive names | primary |
| ContextBench arXiv 2602.05892 | 1,136 tasks; line precision 0.20–0.32; minimal agent = heavy scaffolds; retrieved gold often unused (drop up to 0.435) | primary |
| Agent Retrieval Bench arXiv 2607.24882 | No retrieval family dominates; RepoMap best yield at 8K budget; 27–35% samples miss every gold file; no-gold and wrong-repo controls | primary abstract |
| [Cursor semsearch blog](https://cursor.com/blog/semsearch) 2025-11-06 | Semantic search +12.5% avg accuracy (6.5–23.5% by model) on Cursor's own benchmark; grep+semantic best | primary, vendor |
| Claude Code (author post 2026-02-01, x.com status 2017824286489383315) | Dropped RAG + a local vector DB for agentic search: works better, simpler; no security, privacy, staleness or reliability issues | snippet: the page answered 402, its text from the search result of that URL, tried 2026-12-25 |
| AGENTS.md study arXiv 2602.11988 v3 | Context files do not generally raise success, cost over 20% more; overviews do not help (section 4.3); a tool named gets used more (appendix A.2) | primary |
| [Vercel eval](https://vercel.com/blog/agents-md-outperforms-skills-in-our-agent-evals) 2026-01-27 | 8 KB docs index in AGENTS.md 100%; a skill 53% by default, 79% with explicit instructions to use it; 53% baseline | primary, vendor |
| [Anthropic contextual retrieval](https://www.anthropic.com/news/contextual-retrieval) 2024-09-19 | 50–100 token context prefix per chunk: top-20 miss 5.7→3.7%; +BM25 2.9%; +reranker 1.9% | primary |
| [Chroma context rot](https://www.trychroma.com/research/context-rot) 2025-07-14 | Reliability falls with length; one distractor already hurts, unevenly; lower needle-question similarity hurts more. Not stated: that close distractors hurt most (page re-read 2026-12-26) | primary |
| RAPTOR, HippoRAG 2, GraphRAG vs RAG (2502.11371, 2506.05690) | 2502.11371: RAG better single-hop, GraphRAG multi-hop, neither dominates; 2506.05690's abstract: GraphRAG often trails plain RAG; RAPTOR gains on multi-step reasoning | primary abstracts and 2502.11371 full text |

## Design consequences

- Specs are already a typed linked graph: parse it, never LLM-extract it.
- One flat index level at requirement grain; shard by capability only past a measured size.
- No embeddings in v1: BM25 + graph neighbours, deterministic, offline. Dense search is an off-by-default seam, measured later.
- Precision is agents' weak axis; requirement-level nodes and no near-duplicates are the lints most likely to matter.
- Small-model gains are thinly evidenced: hodos must measure its own weak-model claim.

## Protocol surface

- MCP 2026-07-28 (stateless, `server/discover`, list results carry `ttlMs`, deterministic tool order; Roots/Sampling/Logging deprecated). Resources have no search and are application-driven, so tools are primary, resources a mirror.
- `server/discover` answers versions and capabilities, never the tools: `tools/list` lists them (the spec's Versioning page and
  the Java SDK 2.2.1 sources, `DiscoverResult` and `DiscoverFeature`, read 2026-12-24). The SDK's modern server answers both, and
  an unknown tool with invalid-params `Unknown tool: <name>`. Its stdio transport cancels requests still in flight at end of
  input, so hodos reads lines itself and hands each to the server in order (confirmed in `StdioMcpTransport`, 2026-12-24).
- Four read-only tools, each under a hard token cap with a continuation id: `route(task)`, `search(query, kind?)` (compatible with the `search`/`fetch` convention), `open(id)` (requirement + scenarios verbatim), `neighbours(id, edge?)`. The CLI mirrors the four verbs.
- `hodos export llms-txt` (llms.txt v2.1 shape = the flat index).
- OpenSpec has only positional `show -r` indexes: no stable ID, link check, search or MCP.

## Compiled structure: `.hodos/index/`, sorted, byte-identical on rebuild

One JSON file until [0032](../decisions/0032-the-index-is-a-folder-of-sorted-tables-read-by-lookup.md), now a folder of key-sorted tables read by lookup.

- nodes: id, kind (capability, requirement, scenario, decision, rule, term, code symbol, test), title, summary, path, anchor, heading path, tokens, content hash.
- edges: from, to, kind (links, mentions, governs, tests, supersedes, defines), source location, link text.
- terms: canonical, synonyms (query expansion only), defining node.
- postings: BM25 over title, summary, body, code anchors with field weights.
- routes: path glob or task kind → capability, generated from `governs`.
- meta: adapter, schema version, source hashes.
- Stable id `capability/requirement-slug` with a rename map. Summary extractive (the SHALL sentence, capped) with capability prefix; generated summaries optional, stored with source hash, served only when fresh.

## Navigability lints (hypotheses until the ablation runs)

broken link/anchor; orphan (unreachable from the index); depth >1 from the index; ambiguous link text. Duplicate or near-duplicate titles/summaries; node over size cap; index fan-out over cap or entry without summary. Term with two names or name with two meanings; requirement without scenario, governing no code, test naming no requirement; stale generated summary.

## `hodos nav` evaluation

- Metrics: requirement-level recall, precision, F1 (IDs as unit, no judge); tokens read; tokens to first gold; hops; share of opened nodes gold; abstention on no-gold and wrong-repo controls; downstream success secondary.
- Gold: archived OpenSpec changes (proposal = task, delta requirements = gold; biased to edited not read); commits via `governs` as second source only; a hand-audited subset with a sufficiency check.
- Contamination: strip requirement names/IDs from task text; evaluate at the commit before the change; one private or post-cutoff repo.
- Variance: ≥3 seeds per cell; paired differences, clustered SE per repo (arXiv 2411.00640); publish traces.
- Arms: raw + grep; OpenSpec README index; hodos flat index; + search; + neighbours; hybrid RAG; oracle. Models: small local, small hosted, frontier; ≥2 harnesses; corpus 1/5/20 capabilities.
- Lint ablation: inject one defect class into a clean corpus, measure paired change; preregister thresholds.

## Tasks (one commit each, acceptance WHEN/THEN)

1. Parser port + OpenSpec adapter — WHEN a spec holds 2 requirements with 3 scenarios THEN 2 requirement + 3 scenario nodes with heading paths.
2. Stable IDs — WHEN a requirement moves in its file THEN its id is unchanged; WHEN two share a slug THEN the build fails naming both.
3. Link and anchor edges — WHEN a link targets a missing anchor THEN `hodos check` exits non-zero naming file and link text.
4. `hodos index` — WHEN run twice THEN outputs are byte-identical.
5. Extractive summaries + context prefix — WHEN a requirement has a SHALL sentence THEN its summary is that sentence under the cap, prefixed by its capability.
6. Flat index render — WHEN N requirements THEN N lines id + summary, under the token cap or fail.
7. BM25 `search` — WHEN the query is a term in one requirement's title THEN it ranks first.
8. Glossary map — WHEN the query uses a synonym THEN the result equals the canonical term's.
9. `open` + `neighbours` — WHEN `open` gets an id THEN that requirement and its scenarios verbatim and nothing else.
10. Reachability lints (orphan, depth, fan-out).
11. Distractor lints (ambiguous link text, duplicate titles, node size).
12. Code anchors + `governs` — WHEN a symbol or glob matches nothing THEN the lint fails.
13. Routing table + `route` — WHEN a task names a path under a `governs` glob THEN that capability first.
14. MCP server — WHEN `tools/list` THEN four tools in fixed order; WHEN a result passes the cap THEN truncated with a continuation id.
15. Gold-case extractor from archived changes.
16. `hodos nav` harness — recall, precision, tokens, hops with clustered SE per arm.
17. Baseline arms + no-gold controls.
18. Lint ablation runner.
19. llms.txt export.
20. Optional generated summaries with staleness.

Open: requirement vs capability grain for a weak model (unmeasured); flat-index sharding size (book-scale evidence only); OpenSpec strict rules and version.
