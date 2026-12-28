# Measurements: nav arms and the MCP surface

[← measurements](../measurements.md)

Sections newest first, under the rules of [measurements](../measurements.md); a new section goes on top.

## 2026-12-28 the three metrics: Claude Haiku with hodos against Claude Haiku on `raw`, jagt and hodos

- Their stands: [`stand/measurements/2026-12-28-three-metrics-jagt/`](../../stand/measurements/2026-12-28-three-metrics-jagt/)
  (C1: jagt at `204f63ca`, 6 cases) and [`stand/measurements/2026-12-28-three-metrics-hodos/`](../../stand/measurements/2026-12-28-three-metrics-hodos/)
  (C2: hodos at `07bdf78`, 20 cases, 18 with gold). The run scripts rerun them; `compare-<arm>.txt` holds each comparison.
- `hodos nav run` per arm, Claude Haiku through `claude-cli` ([0026](../decisions/0026-a-model-answers-through-the-claude-code-cli-at-least-cost.md)),
  one seed, scored on ids with no judge, compared by `hodos nav score --against` under the rule of [nav](../../openspec/specs/nav/spec.md).
  Both rows say `few cases`. C2's `raw` runs are new; its arm runs are M1's stored runs of 2026-12-26, which lack title
  resolution, an edge to `raw`.
- Both earlier `raw` zeros (jagt f1 0.00, hodos f1 0.10) were the scorer's: the answers named requirements by title in one
  string, fixed by `11f8ba90`; the table is the rescore.

| corpus | arm | f1 against `raw` | precision against `raw` | billed tokens against `raw` | wins |
|--------|-----|------------------|-------------------------|-----------------------------|------|
| jagt (`raw` f1 0.63) | `flat` | +0.10 | +0.06 | -27721 | yes |
| jagt | `search` | +0.28 | +0.25 | -27374 | yes |
| jagt | `neighbours` | +0.12 | +0.03 | -27942 | yes |
| jagt | `tools` | +0.09 | +0.06 | -29671 | yes |
| hodos (`raw` f1 0.42) | `flat` | +0.23 | +0.18 | -100723 | yes |
| hodos | `search` | +0.24 | +0.24 | -77212 | yes |
| hodos | `neighbours` | +0.28 | +0.28 | -82713 | yes |
| hodos | `tools` | -0.02 | +0.00 | -102912 | no |

- Metric 3, a stronger model on `raw` against Haiku with hodos: unmeasured; its baseline waits for the owner.
- Trial 1 (jagt, 2026-12-27, two questions, plain tools against the CLI): equal precision, +55 % tokens, a loss caused by
  CLI discovery. C1 reads the opposite on 6 other cases: every arm bills about 27 K to 30 K tokens less a case than `raw`.
  The routes' usage fixes came between the two; C1 does not separate them from the arms, so the cause is unmeasured.
- The `meaning` sample is not judged (a Haiku label sets no gate, [0010](../decisions/0010-a-model-check-advises-until-its-precision-is-measured.md)):
  its row stays advisory and unmeasured.
- Deterministic stand, no model ([`stand/measurements/2026-12-28-deterministic-stand/`](../../stand/measurements/2026-12-28-deterministic-stand/)):
  `flat`, `search` and `neighbours` tie on recall and MRR over the five corpora; two-hop placed after each hit lowered MRR
  on all five, so it now appends after `search`'s list.
- A private custom-format corpus: not valid. Its cases were drafted from decisions and both arms scored f1 0; they are
  redrafted from the corpus's answer index in phase 4. No other number of it is reported.
- Defaults after this measurement:

| default | state | why |
|---------|-------|-----|
| `flat` as the arm of `nav` and `hodos index` (0029) | stays | wins on both corpora; `search` and `neighbours` are not better past the error |
| `neighbours`, `search`, `tools` stay `nav` arms, not defaults | stays | `tools` fails precision on hodos; the others tie `flat` within one error |
| `hidden` and `navigability` lints advisory | stays | nothing here measures them |
| `meaning` advice advisory | stays | not judged |

- Led to: no default changes. Limits: one seed, Haiku only, 6 and 20 cases, one baseline run per corpus; the error is
  large against several differences. Haiku-only results do not hold for another model.
- Measure later: a Haiku `neighbours` run over hodos after the new title resolution (N3), to replace M1's stored run; the
  private cases redrafted from the answer index, `raw` and `flat`, 6 cases.

## 2026-12-28 the prompt cache of the `claude-cli` driver, one case twice

- Its stand: [`stand/measurements/2026-12-28-nav-cache/`](../../stand/measurements/2026-12-28-nav-cache/).

- `hodos nav run stand/cases/hodos --cases hodos-control-graph-diagram --tree . --format json` run twice in a row, flat
  arm, one seed, on `628ab160`, Claude Haiku through `claude-cli` ([0026](../decisions/0026-a-model-answers-through-the-claude-code-cli-at-least-cost.md)),
  the second run a minute after the first, inside the five-minute cache. `nav bench` was not used: it refuses fewer than
  three seeds.

| run | input | output | cache written | cache read | cost, USD (estimate) |
|-----|-------|--------|---------------|------------|----------------------|
| 1 | 2 | 1072 | 15584 | 0 | 0.0025 |
| 2 | 2 | 703 | 0 | 15584 | 0.0005 |

- Run 2 read the whole 15584-token prompt from the cache and wrote none: the cache works through this driver, and the
  billed cost of run 2 is about a fifth of run 1's. The cost is an estimate: the cache prices (`cache-write` 0.125,
  `cache-read` 0.01 per million tokens, 1.25 and 0.1 times the input price) are assumed, not read from a price page.
- What it does not show: the `cache_control` breakpoint on the system block is set by the `anthropic` driver
  (`MessagesJson`), which needs an API key and was not run; here the CLI places its own breakpoints. One run each, no error
  bound; the answers differ by sampling (output 1072 against 703).
- Led to: nothing changes; the breakpoint of the `anthropic` driver stays unmeasured.

## 2026-12-26 the nav arms rerun on Claude Haiku (M1)

- Its stand: [`stand/measurements/2026-12-26-nav-arms-haiku/`](../../stand/measurements/2026-12-26-nav-arms-haiku/).

- `hodos nav bench stand/cases/hodos --tree . --parallel 4 --minutes 40` from a copy of hodos's tree at `07bdf78` whose
  `hodos.yml` names `nav.arms: [flat, search, neighbours, tools]`, `nav.seeds: 3`, `nav.time-limit: 600`, the price and
  `claude-cli` as the [experiment 5 section](#2026-12-26-the-mcp-surfaces-experiment-5-fewer-hops-on-claude-haiku-m7).
  It is scored by `hodos nav score`, error as there: paired by seed, averaged per case, standard error over the 20 cases
  (recall and f1 over the 18 cases with gold).
- Stage C, the flat arm over the tree at `855112a` (the old index), ran with the current CLI: the CLI at `855112a` has no
  `claude-cli` driver. Its `hodos.yml` names the same model and price, and `caps: {summary-chars: 185}` as it stood.
- All 240 stage A runs and the 60 stage C runs are new. No run failed in the model; one run ended at the hop limit.
- Stage B (the second corpus's cases) was not run: no arm beats `flat` past 2 SE on recall or f1, so no default has a change to check.

| arm, against `flat` | recall (SE) | f1 (SE) | tokens read (SE) | hops (SE) |
|---------------------|-------------|---------|------------------|-----------|
| `search` | -0.00 (0.05) | +0.05 (0.05) | +903 (177) | +0.62 (0.27) |
| `neighbours` | -0.00 (0.04) | +0.07 (0.04) | +833 (187) | +0.70 (0.28) |
| `tools` | -0.48 (0.06) | -0.29 (0.07) | -6601 (317) | +1.53 (0.25) |
| stage C: old index (`855112a`), against today's `flat` | +0.02 (0.04) | +0.06 (0.04) | -317 (53) | -0.30 (0.25) |

| arm | runs | recall | f1 | tokens read | hops | hop-limit endings |
|-----|------|--------|----|-------------|------|-------------------|
| `flat` | 60 | 0.84 | 0.66 | 7982 | 0.42 | 1 |
| `search` | 60 | 0.84 | 0.71 | 8885 | 1.03 | 0 |
| `neighbours` | 60 | 0.84 | 0.73 | 8814 | 1.12 | 0 |
| `tools` | 60 | 0.36 | 0.37 | 1381 | 1.95 | 0 |
| old index, `flat` | 60 | 0.87 | 0.72 | 7664 | 0.12 | 0 |

- Cost, stage A: 240 runs, 7.99 M input and 0.39 M output tokens, 0.99 USD at list price, 43 model-minutes summed over
  four parallel runs (about 35 minutes wall, estimate).
- Cost, stage C: 60 runs, 1.18 M input and 0.07 M output tokens, 0.16 USD at list price, 7 model-minutes summed.
- Answers by the 2 SE rule: no arm beats `flat` past 2 SE on recall or f1. `search` and `neighbours` gain f1 within
  error and cost more tokens and hops past 2 SE. `tools` loses recall and f1 past 2 SE and saves tokens past 2 SE.
  Stage C: recall and f1 within error, the old index reads fewer tokens past 2 SE; the token difference is not within
  error, so the open pair is not closed.

Led to:
- `flat` stays the default: no arm wins past 2 SE on recall or f1.
- `search` and `neighbours` stay arms: their f1 gain is within error and both add tokens and hops past 2 SE.
- `tools` stays an arm, not a default: it loses recall and f1 past 2 SE; its token saving is the trade it offers.
- The flat redesign is reopened: the old index reads 317 fewer tokens past 2 SE at equal quality, so today's flat
  index must find where its added tokens go and win them back.

## 2026-12-26 the MCP surface's experiment 5, fewer hops, on Claude Haiku (M7)

- Its stand: [`stand/measurements/2026-12-26-mcp-experiment-5/`](../../stand/measurements/2026-12-26-mcp-experiment-5/).

- `hodos nav bench stand/cases/hodos --tree . --parallel 4` from a copy of hodos's tree at `5cdfd86` whose `hodos.yml`
  names `nav.arms: [tools+plain, tools+route-ids, tools+open-many, tools+with-index]`, `nav.seeds: 3`,
  `nav.time-limit: 600`, the price and `claude-cli` as the [experiments 1-4 section](#2026-12-25-the-mcp-surfaces-experiments-1-4-and-6-on-claude-haiku).
  It is scored by `hodos nav score`, error as there: paired by seed, averaged per case, standard error over the 20 cases.
- The 112 stored runs of 2026-12-25 are not reused: they cover 10 of 20 cases and come from a tree 41 code commits older.
  All 240 runs are new; the arms are those of the research note's experiment 5 ([`mcp-surface`](../research/mcp-surface.md)).

| arm, against `tools+plain` | recall (SE) | f1 (SE) | tokens read (SE) | hops (SE) |
|----------------------------|-------------|---------|------------------|-----------|
| `tools+route-ids` | -0.04 (0.07) | -0.04 (0.07) | -824 (161) | -1.10 (0.64) |
| `tools+open-many` | -0.02 (0.07) | -0.00 (0.07) | +307 (294) | -0.32 (0.50) |
| `tools+with-index` | +0.04 (0.08) | +0.01 (0.08) | +475 (391) | -1.97 (0.49) |

| arm | runs | recall | f1 | tokens read | hops | hop-limit endings |
|-----|------|--------|----|-------------|------|-------------------|
| `tools+plain` | 60 | 0.32 | 0.32 | 1291 | 4.3 | 7 |
| `tools+route-ids` | 60 | 0.27 | 0.28 | 467 | 3.2 | 7 |
| `tools+open-many` | 60 | 0.30 | 0.31 | 1598 | 4.0 | 3 |
| `tools+with-index` | 60 | 0.36 | 0.33 | 1766 | 2.4 | 1 |

- Recall and f1 over the 18 cases with gold; tokens and hops over all 20.
- Cost: 240 runs, 6.05 M input and 0.63 M output tokens, 0.92 USD at list price; about 35 minutes. No run failed in the
  model; 18 ended at the hop limit. A first bench over the wrong case folder (267 runs, no gold) is discarded.
- Answers by the 2 SE rule: route ids save tokens (824 less, past 5 SE), hops within error, recall not worse within
  its error. Several ids in `open` save neither tokens nor hops within error; the `index` tool saves hops (1.97 fewer,
  past 4 SE), tokens and recall within error.

Led to:
- `route` keeps its ids and `index` stays a tool: each saves past 2 SE with recall not worse within its error.
- `open` with several ids saves nothing within error, so by the rule the simpler surface wins. Removing it changes a
  shipped verb: owner question, the default stays as shipped.
- HODOS-87 criterion 6 closes for experiment 5; the research note's experiment 5 line links here.

## 2026-12-25 the vague-word ablation on Claude Haiku

- `hodos nav ablate <the 20 hodos cases> --defect vague-word --tree hodos --minutes 40` from a copy of hodos's tree at
  `8871e9c` whose `hodos.yml` names `nav.arms: [flat]`, `nav.seeds: 3` and `claude-cli` with `claude-haiku-5-5`. The
  injection seed is 1, a vague word added to a fifth of the requirements; the threshold of
  [`stand/thresholds/model/vague-word.yml`](../../stand/thresholds/model/vague-word.yml), recall, change −0.05, written before.
- Error as in the [MCP surface's section](#2026-12-25-the-mcp-surfaces-experiments-1-4-and-6-on-claude-haiku): paired by
  seed, averaged per case, standard error over cases.

| measure | clean | injected | paired change (SE) |
|---------|-------|----------|--------------------|
| recall (18 cases with gold) | 0.80 | 0.81 | +0.01 (0.04) |
| f1 | 0.62 | 0.63 | +0.01 (0.04) |
| tokens read | 7937 | 7908 | −29 (34) |
| hops | 0.3 | 0.5 | +0.2 (0.3) |

- Cost: 120 runs, 3.06 M input and 0.18 M output tokens, 0.40 USD at list price; about 25 minutes, one process.
- Led to: no cost shows; the change lies above the threshold, though its 95% interval still reaches −0.07, so a cost
  of the threshold's size is not ruled out at 20 cases. By HODOS-85's plan the `smells` lint and its default list go.

## 2026-12-25 the MCP surface's experiments 1-4 and 6 on Claude Haiku

- Its stand: [`stand/measurements/2026-12-25-mcp-experiments-haiku/`](../../stand/measurements/2026-12-25-mcp-experiments-haiku/).

- `hodos nav bench <cases> --tree hodos [--tree jagt] --parallel 4-6` from a copy of hodos's tree at `8871e9c` whose
  `hodos.yml` names the experiment's `nav.arms`, `nav.seeds: 3`, `nav.time-limit: 600`, `nav.price: {input: 0.1,
  output: 0.5}` and `claude-cli` with `claude-haiku-5-5`, Claude Code 2.1.352; jagt at `204f63c`.
- The price is Haiku's list price as the CLI's own `costUSD` gives it (a probe call: 0.10 USD per million input
  tokens, cache writes at twice that, reads at a tenth). hodos prices cache reads as fresh input, so costs are an upper bound.
- Scored by `hodos nav score`; each difference is paired by seed, averaged per case, its standard error taken over cases
  (recall and f1 over the cases with gold). A difference past twice its error is decided. The bench's own error is
  clustered by repository and unknown with one or two.
- Cases: experiments 1-4 all 20 hodos cases (2 control, 3 distractor, 2 single, 13 several); experiment 6 ten hodos and
  ten jagt cases, two controls each.

| experiment | arm, against its baseline | recall difference (SE) | f1 difference (SE) | tokens read difference (SE) |
|------------|---------------------------|------------------------|--------------------|-----------------------------|
| 1 names | `tools+prefixed` − `tools` | +0.04 (0.07) | +0.05 (0.07) | −300 (303) |
| 2 descriptions | `tools+described-example` − `tools` | −0.19 (0.08) | −0.18 (0.08) | −393 (264) |
| 3 caps | `tools+cap-1000` − `tools` (2000) | +0.03 (0.06) | +0.00 (0.06) | −262 (230) |
| 3 caps | `tools+cap-4000` − `tools` (2000) | +0.04 (0.04) | +0.04 (0.05) | +210 (248) |
| 4 instructions | `mixed+instructed` − `mixed` | +0.05 (0.06) | +0.05 (0.05) | +95 (168) |
| 4 entry line | `mixed+entry-line` − `mixed` | +0.27 (0.09) | +0.26 (0.07) | +436 (146) |
| 6 tree argument | `tools+tree-argument` − `tools` | −0.42 (0.10) | −0.40 (0.10) | +279 (230) |

| arm | runs | recall | f1 | controls abstained | wrong-tool calls |
|-----|------|--------|----|--------------------|------------------|
| `tools` | 60 | 0.37 | 0.36 | 0.17 | 16 |
| `tools+prefixed` | 60 | 0.41 | 0.42 | 0.50 | 6 |
| `tools+described-example` | 60 | 0.18 | 0.18 | 0.50 | 17 |
| `tools+cap-1000` / `tools+cap-4000` | 60 / 60 | 0.39 / 0.40 | 0.36 / 0.41 | 0.33 / 0.33 | 11 / 8 |
| `mixed` / `mixed+instructed` / `mixed+entry-line` | 60 each | 0.16 / 0.21 / 0.44 | 0.16 / 0.21 / 0.42 | 0.17 each | 13 / 0 / 7 |
| `tools` / `tools+tree-argument`, hodos and jagt | 60 / 60 | 0.51 / 0.09 | 0.48 / 0.08 | 0.25 / 0.33 | 11 / 17 |

- Every run answered but one; Haiku answered from the task alone, no verb called, in about a third of runs.
- Limit: experiments 1-4 and 6 ran without the steering line on a cut or empty answer, which the shipped server adds;
  the `tools` and `mixed` arms now add it, and the rerun on Haiku is open.
- Cost: 600 runs, 8.5 M input and 0.83 M output tokens, 1.27 USD at list price; about 30 minutes wall time.
- Experiment 5 stopped at 112 of 240 runs when measurements moved after every feature: no difference read; rerun in full in
  [2026-12-26](#2026-12-26-the-mcp-surfaces-experiment-5-fewer-hops-on-claude-haiku-m7).

Led to:
- Names stay the bare verbs: the prefix's difference lies within its error.
- Descriptions stay as shipped (purpose and next call): the example costs recall, decided.
- The 2000-token cap stays: neither 1000 nor 4000 moves recall or tokens past its error at 20 cases.
- The entry-file line earns its place, decided; `README.md` gives it under `hodos mcp`. Server instructions show no
  effect within error.
- One endpoint per tree stays: a `tree` argument loses most recall, decided.

## 2026-12-25 the first nav run on Claude Haiku through the Claude Code CLI

- `hodos nav run stand/cases --cases hodos-crawler-export,hodos-glossary-shared-alias --arm flat` on `449a27c` plus
  this section's commit; `hodos.yml` names `claude-cli` with `claude-haiku-5-5`, Claude Code 2.1.352, one seed.

| measure | value |
|---------|-------|
| recall, precision, f1 (2 cases with gold) | 1.00, 0.42, 0.58 |
| tokens read, hops, wrong-tool calls | 15798, 0, 0 |
| endings | 2 answered |
| model tokens per call, input / output (thinking) | 14909 / 912 (753) and 14907 / 842 (714) |
| list cost per call, wall time of the run | 0.0023 and 0.0021 USD; 26 s |

- A first run, with one schema property per parameter and no description, answered `answer` with its text under
  `continue` and printed the asked list as prose: 7555 output tokens, a hop limit, recall 0. Each property now names
  the tools taking it, and the system prompt asks for the object alone.
- Led to: `claude-cli` is hodos's configured model
  ([0026](../decisions/0026-a-model-answers-through-the-claude-code-cli-at-least-cost.md)); two cases measure no arm.

## 2026-12-25 the MCP surface's experiments on a local model, too small to decide

- Its stand: [`stand/measurements/2026-12-25-mcp-experiments-local-model/`](../../stand/measurements/2026-12-25-mcp-experiments-local-model/).

- `hodos nav bench stand/cases --cases <case> --parallel 2` from a copy of hodos's tree at `3ef6596` whose `hodos.yml`
  names the experiment's `nav.arms`, `nav.seeds: 3`, `nav.time-limit: 900` and the model. It ran Qwen3.5-9B at Q4_K_M on a
  local llama-server, two slots shared with other agents' runs, reasoning off, output capped at 4096 tokens by the
  server. The case is `hodos-crawler-export` (class single, one gold requirement), hodos's tree alone.
- Size: one case, three seeds an arm. Why: a run took 6 to 15 minutes on the shared server, so an hour holds about
  eight runs; the minimum of three seeds was kept and cases were cut. The standard error clustered by repository is
  unknown, one repository; the error below is the by-pair standard error over the three seeds, orientation only.
- Scored from the transcripts (recall, precision, tokens read, hops, wrong-tool calls), paired by seed with the first arm.
- 11 of 15 runs of experiments 1-3 ended at the hop limit of 12 or the time limit without an answer: the model mostly
  does not finish, so recall says nothing about the arms.

### Experiment 1: tool names

| arm | answered | recall | tokens read | hops | wrong-tool calls |
|-----|----------|--------|-------------|------|------------------|
| `tools` | 1 of 3 | 0.00 | 11681 | 10.3 | 0.3 |
| `tools+prefixed` | 0 of 3 | 0.00 | 12429 | 9.7 | 0.0 |

- Paired difference, prefixed minus bare: tokens +748 (± 1353), hops -0.7 (± 1.8), wrong-tool calls -0.3 (± 0.3).
  Every prefixed run called `spec_index` first; bare runs started at `index` or `route`. Too small to decide.

### Experiment 2: descriptions

| arm | answered | recall | tokens read | hops | wrong-tool calls |
|-----|----------|--------|-------------|------|------------------|
| `tools` (today's, purpose and next call) | 1 of 3 | 0.00 | 11681 | 10.3 | 0.3 |
| `tools+described-example` | 0 of 3 | 0.00 | 11198 | 12.0 | 0.0 |

- Paired difference, with example minus today's: tokens -483 (± 3576), hops +1.7 (± 0.9). Too small to decide.

### Experiment 3: caps

| arm | answered | recall | tokens read | hops | wrong-tool calls |
|-----|----------|--------|-------------|------|------------------|
| `tools+cap-1000` | 0 of 3 | 0.00 | 8464 | 12.0 | 1.3 |
| `tools` (2000) | 1 of 3 | 0.00 | 11681 | 10.3 | 0.3 |
| `tools+cap-4000` | 1 of 3 | 0.33 | 20186 | 11.3 | 1.3 |

- Paired difference to 2000: cap 1000 tokens -3217 (± 2875), hops +1.7 (± 0.9); cap 4000 tokens +8505 (± 1544),
  recall +0.33 (± 0.33). Recall is not equal across arms, so "tokens at equal recall" cannot be read. Too small to decide.

### Experiment 5: fewer hops

- Arms `tools+plain` and `tools+with-index`, `tools` as the all-savers reference. Stopped after 2 runs of `tools+plain`
  (1 answered, recall 0, 11.0 hops): the experiments moved to another model. No paired difference.

### Experiments 4 and 6

- Not run: experiment 4 (`mixed`, `mixed+instructed`, `mixed+entry-line`) and experiment 6 (`tools`,
  `tools+tree-argument` over hodos's tree and jagt's at its corpus commit, case `hodos-control-deploy-conflict-status`).

- Led to: no name, description or cap changes; the `(unmeasured)` marks stay and criterion 6 of HODOS-87 stays open.
  A 9B local model reaches the hop limit before it answers on most runs; the experiments move to a model that answers.

## 2026-12-25 the MCP surface's experiment 1 piloted on a local model, blocked

- Its stand: [`stand/measurements/2026-12-25-experiment-1-local-pilot/`](../../stand/measurements/2026-12-25-experiment-1-local-pilot/).

- `hodos nav bench stand/cases --cases <two hodos cases> --parallel 2` from a copy of hodos's tree whose `nav.arms` are
  `tools` and `tools+prefixed`, three seeds; Qwen3.5-9B at Q4_K_M on a local llama-server, slots shared with other runs;
  the hodos commit is the one adding this section, before it was made.
- 6 of 6 runs of the first case ended as model failures, the server answering "Context size has been exceeded" after one
  to three tool calls; the second case did not start before the pilot was stopped. Every run called a hodos tool, and the
  prefixed arm called `spec_search`: the arms and the wrong-tool count work end to end.
- Led to: none of the six experiments ran; criterion 6 of HODOS-87 stays open, and the names, descriptions and caps keep
  their `(unmeasured)` marks. A rerun needs a model context above the hop limit times the 2000-token verb cap.

## 2026-12-24 the stand's pilot on a local model, blocked

- `./gradlew stand -Pcases=<ten case ids> -Pmodels=<one local model folder>`: 10 cases, 2 arms, 1 seed, 20 runs, on a
  local Qwen3.5-9B at Q4_K_M; the model folder is not tracked; the ten ids and the commit are unknown.
- 0 of 20 runs finished in about 25 minutes: each turn read 8144 prompt tokens at about 190 tokens per second.
- Led to: no tokens, seconds or cost per run; the case counts, the token limit and both spend ceilings stay at their
  unmeasured defaults ([`nav`](../../openspec/specs/nav/spec.md)); the pilot runs again as open work.

## 2026-12-24 the stand's generated cases against a second labeller

- 60 `nav` cases under `stand/cases/`, written by one Fable agent from the corpora at the commits of
  [`stand/corpora.yml`](../../stand/corpora.yml).
- Every tenth case by file name (6, 10 %) labelled by a fresh Fable agent that saw the task and the corpus, never the gold.
- Agreement: 6 of 6 on whether gold exists (3 controls, 3 with gold); 5 of 6 gold sets equal. The one apart: the
  labeller added a second requirement the generator had marked unsure; it was added to the case.
- Led to: the cases stay `draft`; the sample's size is the plan's minimum, so the agreement is an estimate.
