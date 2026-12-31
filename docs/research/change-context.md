# Context for one change

Research checked 2026-12-31, every row on that day. "confirmed" = read on the primary page, source file or the paper's
own text; a scope is named where only the abstract or the first 100 000 characters were read. "unverified" = seen only in
search excerpts, or the page did not say.

## Question

Given one change (a spec delta, before or after it is written, perhaps with the code it touches): how does a tool
select the necessary and sufficient context to implement or review it, with no model call? And how is that selection
measured? Settled elsewhere and not repeated: the flat index and BM25 ([`retrieval`](retrieval.md)), index
shapes ([`index-cost`](index-cost.md)), the tool surface ([`mcp-surface`](mcp-surface.md)), `impact` and the diff
([`change-detection`](change-detection.md)), reading by key ([`any-size`](any-size.md)).

## Verdict

- No spec-driven peer selects context for a change: each hands over the change's own files, or files a path glob matches.
- One typed hop from exact seeds is the supported default; two flattened hops fell below the baseline.
- Personalized PageRank won only on a model-built entity graph with many seeds; no test on a code or spec graph was found.
- Two detail levels are the common pattern: full text for the hit, one line or a signature around it.
- An ADDED requirement is a query, not a node; for near-duplicates a tuned BM25F beat deep models on 5 of 6 projects.
- Gold from history is what was edited, not what had to be read; precision against it is a lower bound.

## 1. What OpenSpec gives for a change

Source read at `main`; latest release v2.5.0, published 2026-12-29.

| Claim | Source | Status |
|---|---|---|
| `openspec instructions apply --change <name> --json` builds `contextFiles` from the files each schema artifact's `generates` glob matches inside the change folder | [`instructions.ts`](https://github.com/Fission-AI/OpenSpec/blob/main/src/commands/workflow/instructions.ts) | confirmed |
| So `contextFiles` holds the change's proposal, deltas, design and tasks, and no main-spec requirement | same; [`schema.yaml`](https://github.com/Fission-AI/OpenSpec/blob/main/schemas/spec-driven/schema.yaml) | confirmed |
| The verify skill tells the agent to search the codebase per ADDED or MODIFIED requirement by keyword, path and inference | [`openspec-verify-change/SKILL.md`](https://github.com/Fission-AI/OpenSpec/blob/main/skills/openspec-verify-change/SKILL.md) | confirmed |
| Finding related specs is an instruction to the agent: `openspec list --specs`, then `show` per spec | `schema.yaml`, proposal instruction | confirmed |
| For MODIFIED the agent locates the base requirement itself and copies the whole block | `schema.yaml`, specs instruction | confirmed |
| No command searches specs or selects requirements related to a change; `show` has `--deltas-only`, `--requirements`, `--no-scenarios` | [`docs/cli.md`](https://github.com/Fission-AI/OpenSpec/blob/main/docs/cli.md) | confirmed |
| `openspec context` prints a root's working set of repositories and stores, not requirements; `openspec workset` composes editor views | [`context.ts`](https://github.com/Fission-AI/OpenSpec/blob/main/src/commands/context.ts), [`workset.ts`](https://github.com/Fission-AI/OpenSpec/blob/main/src/commands/workset.ts) | confirmed |

The gap is exact: OpenSpec knows the delta and never joins it to the base requirement, its referrers or its code.

## 2. What peers put in context

| Peer | What goes in | Expansion, ranking, budget | Status |
|---|---|---|---|
| Spec Kit `implement` | `tasks.md`, `plan.md`; data model, contracts, research if present | none: the feature folder | [`implement.md`](https://github.com/github/spec-kit/blob/main/templates/commands/implement.md), confirmed |
| Kiro steering | `always`, `fileMatch` by path pattern, `manual`, `auto` by description | a glob is the only deterministic selector; warns past 40 000 characters a file | [steering](https://kiro.dev/docs/steering/), confirmed |
| Kiro specs | requirements, design, tasks in dependency waves | which files a task receives: not said | [specs](https://kiro.dev/docs/specs/), unverified |
| Aider repo map | ranked definitions outside the chat | personalized PageRank on the file graph seeded by chat files; edge weights by mention; ranked list cut to the budget by binary search | [`repomap.py`](https://github.com/Aider-AI/aider/blob/main/aider/repomap.py), confirmed |
| Agentless | top files, then a skeleton, then edit locations ±10 lines | skeleton against full file: 58.33% against 53.67% gold kept, 0.02 against 0.15 USD | [arXiv 2407.01489](https://arxiv.org/html/2407.01489v2), confirmed, first 100 000 characters |
| AutoCodeRover | class search gives the signature, method search the body | model-driven rounds, at most ten | [arXiv 2404.05427](https://arxiv.org/html/2404.05427), confirmed |
| LocAgent | typed graph; full code at 3 matches or fewer, ids past 3 | model-driven typed BFS with a hop argument | [arXiv 2503.09089](https://arxiv.org/html/2503.09089), confirmed |
| Moatless, Cody | vector stores; keyword and graph search | no selection rule or limit on the page | [Moatless](https://github.com/aorwall/moatless-tools/blob/main/README.md), [Cody](https://sourcegraph.com/docs/cody/core-concepts/context), unverified |

| Source | Finding | Status |
|---|---|---|
| Goknil et al. 2014 | Following untyped trace links to all reachable gives many false positive impacts; the relation type and the change type decide propagation | [paper](https://orbilu.uni.lu/bitstream/10993/16320/1/1-s2.0-S0950584914000615-main.pdf), confirmed |
| Arora et al. RE 2015 (NARCIA) | Ranks requirements by phrase similarity to the change, no stored links | [record](https://orbilu.uni.lu/handle/10993/21229), unverified: numbers not read |
| ProReFiCIA 2025 | 192 requirements: embedding similarity at 0.5 gives recall 86.3% at 99.0% inspected; largest-drop cutoff 51.7% at 2.2% | [arXiv 2511.00262](https://arxiv.org/html/2511.00262v6), confirmed, first 100 000 characters; no BM25 baseline |
| Sridharan et al. PLDI 2007 | Full slices grow too large; thin slices show the wanted statement after 3.3 to 9.4 times fewer statements, expanded on demand | [paper](https://manu.sridharan.net/files/pldi07.pdf), confirmed, abstract |

Code agents start from an issue naming no node, so they search; a delta names its nodes, so the seed step is a lookup.

## 3. Depth, ranking, truncation, detail

| Source | Finding | Status |
|---|---|---|
| RepoGraph, table 4 | 1 hop flattened: 2 311 tokens, 29.67% resolved; 2 hops: 10 505 tokens, 26.00%, below the 27.33 baseline | [arXiv 2410.14684](https://arxiv.org/html/2410.14684), confirmed |
| LocAgent, table 6 | Hops limited to 1: file Acc@5 88.32 to 86.86; without the BM25 index 75.18 | arXiv 2503.09089, confirmed |
| HippoRAG, table 5 | PPR from query nodes R@5 72.9; query nodes only 56.2; plus neighbours 59.2 | [arXiv 2405.14831](https://arxiv.org/html/2405.14831), confirmed, first 100 000 characters |
| HippoRAG 2 | Earlier structure-augmented methods underperform the strongest dense retrievers | [arXiv 2502.14802](https://arxiv.org/html/2502.14802), confirmed |
| PPR against k hops on one typed graph, seeds and budget fixed | not found | gap |
| SWE-bench, table 3 | BM25 recall rises 29.58 to 51.06 from 13k to 50k tokens while one model's resolve rate falls 1.96 to 1.22 | [arXiv 2310.06770](https://arxiv.org/html/2310.06770), confirmed, first 100 000 characters |
| Liu et al. 2023 | Use is highest when the relevant text is at the start or end of the context | [arXiv 2307.03172](https://arxiv.org/abs/2307.03172), confirmed, abstract |
| hodos | An index the model must ask for is read less: two levels lost 0.35 recall | [`index-cost`](index-cost.md) |

More context at higher recall can lower the result: the cap is a quality control, not only a cost control.

## 4. ADDED: a requirement with no base node

| Source | Finding | Status |
|---|---|---|
| Zhang et al., duplicate bug reports | REP (tuned BM25F) wins on 5 of 6 projects, 22.3% average RR@10 above the best deep model | [arXiv 2212.00548](https://arxiv.org/html/2212.00548), confirmed, first 100 000 characters |
| BEIR | BM25 is a robust zero-shot baseline; dense models often underperform it | [arXiv 2104.08663](https://arxiv.org/abs/2104.08663), confirmed, abstract |
| CodeRAG-Bench | Retrievers struggle with limited lexical overlap | [arXiv 2406.14497](https://arxiv.org/abs/2406.14497), confirmed, abstract |
| hodos stage 0 | BM25 over a task sentence holds all gold in the top 20 for 6 of 18 cases, top 40 for 11 | [index shapes](../measurements/index-shapes.md#2026-12-26-the-size-of-each-index-shape-and-the-share-of-gold-in-the-top-k-lines) |
| Lexical against dense for duplicate or contradicting requirements | arXiv 2301.03709 found, scores not read | gap, unverified |

A whole requirement (title, SHALL sentence, scenarios) is a longer, on-vocabulary query, so stage 0 is a lower bound
(unmeasured). Nearness is not contradiction: the pack only puts candidates side by side. A new requirement in words no
old one uses is reached only through its capability's siblings.

## 5. Measuring a pack

| Source | Finding | Status |
|---|---|---|
| ContextBench | Recall and precision of retrieved against gold at file, block and line grain; gold traced from the patch by annotators, made compact by a second | [arXiv 2602.05892](https://arxiv.org/html/2602.05892), confirmed, first 100 000 characters |
| same | Sufficiency: a model given only the gold writes five patches, sufficient if one passes | same, confirmed |
| Joren et al. | Strong models answer wrongly rather than abstain when context is insufficient | [arXiv 2411.06037](https://arxiv.org/abs/2411.06037), confirmed, abstract |
| SWE-Bench+ | In 32.67% of passed patches the fix was in the issue text | [arXiv 2410.06992](https://arxiv.org/abs/2410.06992), confirmed, abstract |
| Herzig and Zeller, MSR 2013 | Up to 15% of bug fixes are tangled | [paper](https://www.st.cs.uni-saarland.de/publications/files/herzig-msr-2013.pdf), confirmed, abstract |
| ProReFiCIA | Cost = the share of all requirements a person inspects | confirmed |

Pitfalls:
- Indexed at the change's commit, the gold is one hop from the change node: a case is built at the commit before it.
- A delta holds its seeds' titles: for MODIFIED, REMOVED and RENAMED only the expansion is scored.
- ADDED has no earlier gold; tangled commits make code-reached gold noisy.
- An archive folder's date is the archive day; the base commit comes from git.

Gold available, counted 2026-12-31: archived changes with two or more MODIFIED, REMOVED or RENAMED requirements, the
co-change gold: 68 in hodos's tree (of 169), 254 in jagt's (of 1 141).

## What hodos takes

One deterministic verb, `slice`, over the compiled index, no model. The name follows thin slicing; `context` is taken by
the node kind and by OpenSpec's own command. Every number is a default to measure.

**Input.** A change id or folder; or `--task <text>` before any delta exists; `--since <revision>` adds `impact`'s
requirements. The change's own files are never in the answer: OpenSpec's `contextFiles` lists them.

**Seeds.**

| Delta | Seed |
|---|---|
| MODIFIED | the base requirement, verbatim with its scenarios |
| REMOVED | the base requirement; its inbound edges come first |
| RENAMED | the base requirement by its old title; inbound `links` and `mentions` |
| ADDED | no node: its capability, and the top 10 requirements by BM25 with its title, SHALL text and scenario clauses as query |
| new capability | as ADDED, `route` over its Purpose in place of a capability |
| `--task` | `route` and `search` over the text; the first line says no seed is exact |

A delta seed is exact, a search or `impact` seed a candidate; each line names which, with its reason.

**Expansion.** One hop over typed edges from exact seeds only; candidates are not expanded. The edge kind and the
operation decide (after Goknil):

| Edge at the seed | MODIFIED | REMOVED | RENAMED | ADDED |
|---|---|---|---|---|
| `mentions`, `links` in | line | line, first | line, first | no |
| `mentions`, `links` out; `defines` of a used term | line | no | no | line, from the new text |
| code and tests: `governs`, `realizes`, `tests`, code `mentions` | path | path | no | no |
| `supersedes`; decisions governing the capability | line | line | no | line |
| sibling requirements of the capability | no | no | no | line |
| other active changes `specifies` the same requirement | line | line | line | no |

A second step only along containment: requirement to its capability's Purpose, term to its definition. No PageRank.

**Order under the cap.**
1. A header line: the change, the index hash, the exact and candidate counts.
2. Exact seeds verbatim, in delta order.
3. Neighbours as lines, by the table's rank, then the count of seeds reaching them, then BM25 against the delta, then id.
4. ADDED candidates by score, then id.
5. A last line naming what was cut.

 Seeds are never cut: past the cap they
degrade to lines and the answer says so. The cap is `caps.slice-tokens`, 4000 (unmeasured); one cap, no second cap for
lines, since a line is the index line already capped. Over the cap, the usual continuation.

**Detail.** Verbatim for exact seeds, one index line for neighbours and candidates, a path and symbol for code; the
agent calls `open` for more.

**Measured by `nav`.** Cases from archived changes at the commit before each change, the folder absent.

| Layer | Input | Gold | Model |
|---|---|---|---|
| A | the delta | co-change, each requirement held out in turn; edits outside the delta; `impact` of the commit, second source | none |
| B | the proposal, touched titles stripped | the delta's requirements (today's `nav draft`) | none |
| C | the pack in the prompt | the written delta or named files against the real ones | yes |

Arms: `change-files`, `capability` (whole spec files), `seeds`, `one-hop` (the default), `one-hop-untyped`, `two-hop`,
`ppr`, `bm25`, `one-hop+bm25`, and in layer C `flat` and `oracle`. Metrics: recall and the all-gold share at caps 1000,
2000 and 4000; precision, tokens, the share of all requirements packed, tokens per gold id; in C also billed tokens,
hops, pack lines opened. Tuned on the older 70% of changes, scored on the newer. Go rule: `one-hop` stays the default
when, in A, it holds `capability`'s all-gold share within 2 SE at fewer tokens past 2 SE. In C it must not lose to `flat`
past 2 SE on recall. Else the winning arm becomes the default.

**Unmeasured after the experiment:** sufficiency beyond a hand-audited subset; ADDED gold; contradiction; true precision;
trees with few edges, where `one-hop` equals `seeds`; formats other than OpenSpec; the four unverified rows above.
