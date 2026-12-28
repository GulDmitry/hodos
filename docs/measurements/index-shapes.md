# Measurements: index shapes and their cost

[← measurements](../measurements.md)

Sections newest first, under the rules of [measurements](../measurements.md); a new section goes on top.

## 2026-12-26 the size of each index shape, and the share of gold in the top k lines

- Its stand: [`stand/measurements/2026-12-26-index-shape-sizes/`](../../stand/measurements/2026-12-26-index-shape-sizes/).
- `hodos index --shape <shape> <tree>` for the five shapes the command knows, and `hodos nav ceiling stand/cases/<corpus> --tree
  <tree> --k 5,10,20,40`, on all five corpora: hodos at `2664b15`, each other tree a `git archive` of the commit
  [`stand/corpora.yml`](../../stand/corpora.yml) names, with a `hodos.yml` raising `flat-index-tokens` (see below). The three
  public trees other than jagt were cloned under `local/corpora/`, never tracked. No model is called by hodos. The tokens of
  each index file are `claude -p --model haiku --output-format json` calls, the file as standard input. The three input
  counts of the usage's first iteration are summed (a later turn re-reads the prompt: a first run summing every turn gave up
  to 8 times the count where the model answered an id list with tool calls). The median of three calls is kept, since a
  single call was off by 1400 to 6600 tokens in 4 of 25 cells. The prompt `.` is subtracted, 44242 tokens, the harness's own prefix. This run
  replaces the first run's counts. About 1 USD (estimate).
- **Not measured**: the local model's tokens, since no llama-server answered on this machine; characters stand where its count
  is missing. Stage E waits for the server.
- The shapes `flat+index-4000`, `flat+shortlist`, `flat+two-level`, `flat+generated` and `flat+shortlist-expanded` have no
  `--shape`; the first is `full` at half the cap, the others are built in the arm.

| corpus | shape | lines | characters | Haiku tokens |
|--------|-------|-------|------------|--------------|
| hodos | full | 205 | 31304 | 12274 |
| hodos | ids | 205 | 12421 | 5407 |
| hodos | grouped | 220 | 31628 | 12495 |
| hodos | terms | 205 | 31743 | 12797 |
| hodos | capability-prefix | 205 | 31187 | 12231 |
| jagt | full | 642 | 127278 | 49671 |
| jagt | ids | 642 | 42443 | 18422 |
| jagt | grouped | 700 | 113583 | 44691 |
| jagt | terms | 642 | 113937 | 45660 |
| jagt | capability-prefix | 642 | 135548 | 52721 |
| OpenSpec | full | 354 | 62316 | 21322 |
| OpenSpec | ids | 354 | 20949 | 8368 |
| OpenSpec | grouped | 403 | 54083 | 18023 |
| OpenSpec | terms | 354 | 55509 | 19351 |
| OpenSpec | capability-prefix | 354 | 68233 | 23861 |
| nita-webapp | full | 153 | 31051 | 11333 |
| nita-webapp | ids | 153 | 9150 | 3668 |
| nita-webapp | grouped | 184 | 27912 | 10159 |
| nita-webapp | terms | 153 | 28093 | 10423 |
| nita-webapp | capability-prefix | 153 | 33510 | 12298 |
| undatum | full | 260 | 48442 | 16240 |
| undatum | ids | 260 | 13456 | 5011 |
| undatum | grouped | 287 | 42351 | 14118 |
| undatum | terms | 260 | 44382 | 15042 |
| undatum | capability-prefix | 260 | 52484 | 17625 |

| corpus | k=5 | k=10 | k=20 | k=40 |
|--------|-----|------|------|------|
| hodos | 2 of 18 | 5 of 18 | 6 of 18 | 11 of 18 |
| jagt | 9 of 18 | 10 of 18 | 13 of 18 | 14 of 18 |
| OpenSpec | 1 of 5 | 1 of 5 | 2 of 5 | 2 of 5 |
| nita-webapp | 2 of 5 | 3 of 5 | 3 of 5 | 4 of 5 |
| undatum | 2 of 5 | 3 of 5 | 3 of 5 | 3 of 5 |

- A case counts when all its gold lies in the top k requirement lines of BM25 over the task's words; 51 of the 59 cases hold gold
  (18, 18, 5, 5, 5).
- The first run ranked every node kind; `nav ceiling` now ranks requirements alone, the lines of the flat index.
- Only `ids` is much smaller than `full`: by 56% on hodos, 63% on jagt, 61% on OpenSpec, 68% on nita-webapp, 69% on undatum.
- `grouped` and `terms` are within 15% of `full` (`grouped` 2% above it on hodos; its heading now carries `#requirement:`).
  `capability-prefix` is 6 to 12% above `full` on four corpora and level on hodos: the prefix shape does not save.
- jagt's ids alone hold 10611 tokens by the cap's count (42443 characters at four a token), over the default 8000; OpenSpec's hold
  5237, under it. The cap fails when the ids alone pass it, as the index spec says: not a defect. `grouped` strips the
  capability from each id, so its ids fit.

Led to:
- The shortlist's k stays 20: the ceiling at 20 is above the ceiling at 10 on hodos, jagt and OpenSpec; whether 40 pays for its
  lines is no stage A arm (the note's shortlist is 20).
- `flat+shortlist-expanded` runs in stage B: the plain shortlist at 20 reaches all gold in 6 of 18 cases on hodos, 13 of 18 on
  jagt and 8 of 15 on the other three. That leaves room for a ranking over generated queries. Its own ceiling is unmeasured.
  It needs queries that `hodos index --write` has not yet kept.
- Stage A runs `ids` against `full`; `grouped`, `terms` and `capability-prefix` save under 15% in tokens, so a stage A result
  must beat that to matter.

## 2026-12-26 the index shapes on Claude Haiku, stage A of the index cost note

- Its stand: [`stand/measurements/2026-12-26-index-shapes-haiku/`](../../stand/measurements/2026-12-26-index-shapes-haiku/).
- `hodos nav bench stand/cases/hodos --tree . --parallel 4` from a copy of hodos's tree at `2664b15` whose `hodos.yml` names
  `nav.arms` as the table below, `nav.seeds: 3`, `nav.time-limit: 600`, the price and `claude-cli`
  ([0026](../decisions/0026-a-model-answers-through-the-claude-code-cli-at-least-cost.md)); Claude Haiku (`claude-haiku-5-5`).
  480 runs: 8 arms, 20 cases, 3 seeds. Scored by `report.py` in the stand folder, which calls `hodos nav score --model <stand folder>` per run: paired
  by seed, averaged per case, standard error over cases (recall and f1 over the 18 cases with gold; tokens, billed and hops over
  all 20). Billed tokens are fresh plus 1.25 a cache-written plus 0.1 a cache-read token (an estimate: the weights are the
  commented example of [`configuration`](../configuration.md), not a read price list); the harness's own prefix is in them.
  The weights sit in the stand's `hodos.yml` (`nav.price.cache-write`, `nav.price.cache-read`) and `hodos nav score` reads the
  billed figure from them. The figures below were first computed by a Python weighting of `runs.tsv` with the same weights; on
  2026-12-27 the two agreed on a spot-checked run (16381 billed). The 480 stored transcripts are not on the machine that made
  this correction, so the tables were not rescored and stay as published.
- **Two defects found and fixed in the run, their arms rerun** (120 runs, the first 120 discarded): `flat+two-level` refused
  every `index` call, 198 of 198. The cause: the capability line named a node by its id and the tool asked for its title, which a
  compiled capability does not carry (recall 0.00 on 60 runs). `flat+grouped`'s heading was `## check`, so the model named
  bare slugs, which are no id. The heading is now `## check#requirement:`. Both fixes have a test seen red.
- `flat+grouped` still scores low: Haiku names the bare slug after the heading's prefix in 224 of 249 named ids. Counted as the
  one id that ends in that slug, its recall is 0.84, level with `flat`. The product's `open` refuses a bare slug, so the
  shape's ids are not usable as written.

| arm | runs | recall | f1 | tokens read | billed | hops | hop-limit endings | cost USD |
|---|---|---|---|---|---|---|---|---|
| `flat` | 60 | 0.85 | 0.67 | 7966 | 13471 | 0.32 | 0 | 0.19 |
| `flat+ids` | 60 | 0.71 | 0.56 | 3228 | 11198 | 0.83 | 1 | 0.17 |
| `flat+grouped` | 60 | 0.11 | 0.10 | 7974 | 16988 | 0.48 | 1 | 0.21 |
| `flat+terms` | 60 | 0.81 | 0.67 | 7997 | 15213 | 0.38 | 0 | 0.20 |
| `flat+index-4000` | 60 | 0.78 | 0.60 | 3846 | 14056 | 0.90 | 1 | 0.20 |
| `flat+capability-prefix` | 60 | 0.89 | 0.70 | 7954 | 14132 | 0.37 | 0 | 0.20 |
| `flat+shortlist` | 60 | 0.67 | 0.62 | 1773 | 7454 | 0.88 | 0 | 0.13 |
| `flat+two-level` | 60 | 0.50 | 0.43 | 1497 | 9977 | 2.07 | 1 | 0.20 |

| arm, against `flat` | recall (SE) | f1 (SE) | tokens read (SE) | billed (SE) | hops (SE) |
|---|---|---|---|---|---|
| `flat+ids` | -0.14 (0.06) | -0.10 (0.06) | -4738 (41) | -2274 (2185) | +0.52 (0.22) |
| `flat+grouped` | -0.74 (0.08) | -0.57 (0.06) | +8 (55) | +3517 (4370) | +0.17 (0.23) |
| `flat+terms` | -0.04 (0.04) | +0.00 (0.03) | +31 (48) | +1741 (2598) | +0.07 (0.13) |
| `flat+index-4000` | -0.07 (0.05) | -0.07 (0.05) | -4121 (41) | +585 (3999) | +0.58 (0.33) |
| `flat+capability-prefix` | +0.04 (0.02) | +0.03 (0.03) | -13 (54) | +661 (2540) | +0.05 (0.13) |
| `flat+shortlist` | -0.18 (0.06) | -0.05 (0.05) | -6193 (162) | -6017 (1361) | +0.57 (0.15) |
| `flat+two-level` | -0.35 (0.09) | -0.24 (0.08) | -6469 (97) | -3495 (1854) | +1.75 (0.28) |

- **Per class** (recall, tokens read; the classes hold 2 single, 13 several, 3 distractor and 2 control cases): `flat` 1.00/8024,
  0.79/7984, 1.00/7852, control 7966 read; `flat+shortlist` 0.83/1555, 0.57/1932, 1.00/1071, control 2011; `flat+ids`
  1.00/3124, 0.67/3265, 0.67/3150; `flat+capability-prefix` 1.00, 0.84, 1.00. The several-requirement class carries the loss of
  every cut shape; the single class has 2 cases and no claim.
- **Go rule**: no shape passes. Only `flat+shortlist` saves billed tokens past 2 SE (6017, SE 1361), and its recall is lower
  by 0.18 (SE 0.06), 3 SE; `flat+two-level` saves 3495 (SE 1854), under 2 SE, with recall lower by 0.35. `flat+ids` saves
  2274 (SE 2185) with recall lower by 0.14 (SE 0.06). `flat+terms` and `flat+capability-prefix` are level on recall and f1
  and save no billed token. Stage D is not run: no shape passed stage A.
- The index is about 8 k of a run's 13 k billed tokens, the rest the harness's prefix and the answer, so a cut index moves
  the bill by under half of what it moves the tokens read. `flat+ids` reads 4738 fewer and bills 2274 fewer.
- Cost: 480 runs, 2.3 k fresh, 0.83 M output, 4.41 M cache-written and 6.31 M cache-read tokens, 1.48 USD at the price in the
  stand's `hodos.yml` (estimate); the 120 discarded runs cost about 0.59 USD more.

Led to:
- `flat` stays the default. The shortlist is the one shape that cuts the bill, by 45%, and loses 0.18 recall: stage B asks
  whether a ranking over generated queries closes that loss, so stage B runs for `flat+shortlist-expanded` and
  `flat+generated`.
- Stage C waits for its labels and stage D is not run; stage E waits for a local server that is not shared.
- Open: why the several-requirement class loses recall under every cut shape while the single class does not.

## 2026-12-26 generated lines and generated queries on Claude Haiku, stage B of the index cost note

- Its stand: [`stand/measurements/2026-12-26-index-shapes-generated-haiku/`](../../stand/measurements/2026-12-26-index-shapes-generated-haiku/).
- The same bench, tree, cases, seeds, model and scoring as [stage A](#2026-12-26-the-index-shapes-on-claude-haiku-stage-a-of-the-index-cost-note),
  with two arms of 60 runs each; `flat` is stage A's, the tree being the same. Before it, one `hodos index --write` on the tree:
  205 model calls on Haiku kept a line and queries for each of the 205 requirements in `summaries.json`, tracked in the stand
  folder. The writing pass is the one model call outside `nav` that [0026](../decisions/0026-a-model-answers-through-the-claude-code-cli-at-least-cost.md)
  allows; its cost was not read, the note estimates 0.05 USD.
- `flat+generated` lists the kept line in place of the extracted sentence; `flat+shortlist-expanded` ranks the top 20 over
  postings that hold the kept queries, with `search` and `open`.

| arm | runs | recall | f1 | tokens read | billed | hops | cost USD |
|---|---|---|---|---|---|---|---|
| `flat` (stage A) | 60 | 0.85 | 0.67 | 7966 | 13471 | 0.32 | 0.19 |
| `flat+generated` | 60 | 0.83 | 0.69 | 7963 | 15461 | 0.48 | 0.20 |
| `flat+shortlist-expanded` | 60 | 0.75 | 0.67 | 1702 | 6788 | 0.82 | 0.12 |
| `flat+shortlist` (stage A) | 60 | 0.67 | 0.62 | 1773 | 7454 | 0.88 | 0.13 |

| arm, against `flat` | recall (SE) | f1 (SE) | tokens read (SE) | billed (SE) | hops (SE) |
|---|---|---|---|---|---|
| `flat+generated` | -0.01 (0.05) | +0.02 (0.05) | -4 (44) | +1990 (2436) | +0.17 (0.16) |
| `flat+shortlist-expanded` | -0.10 (0.04) | -0.00 (0.04) | -6264 (161) | -6683 (1669) | +0.50 (0.16) |
| `flat+shortlist-expanded`, against `flat+shortlist` | +0.08 (0.05) | +0.05 (0.04) | | -667 (1276) | -0.07 (0.18) |

- **Per class** (recall, tokens read; single, several, distractor): `flat+generated` 1.00/7815, 0.77/8002, 1.00/7948;
  `flat+shortlist-expanded` 1.00/1348, 0.65/1779, 1.00/1191; `flat` 1.00/8024, 0.79/7984, 1.00/7852. The loss is in the
  several-requirement class again.
- **Go rule**: neither passes. `flat+generated` saves no billed token (+1990, SE 2436) and holds recall and f1 level: a generated
  line is no better than the extracted one. `flat+shortlist-expanded` saves billed tokens past 2 SE (6683, 4.0 SE), but
  its recall is lower by 0.10 (SE 0.04, 2.5 SE) and misses the margin of -0.05 chosen for the point estimate. Against the plain
  shortlist the queries add 0.08 recall (1.7 SE), under 2 SE.
- Cost: 120 runs, 0.32 USD at the stand's price (estimate).

Led to:
- `flat` stays the default; neither generated arm is a candidate. The queries recover about half of the shortlist's recall loss and
  not the rest, so the ranking over the task's words is the limit, as stage 0's ceiling said.
- The summaries file stays git-ignored in a default tree, as decided: stage B did not pass.
- Stage D is not run: no shape passed stage A or B. Stage C waits for the concern labels of open question 3, and stage E for a
  local server that is not shared.
- The seven shapes and two generated arms stay as `nav` variants; no configuration key ships.

## 2026-12-26 a requirement's concern by word lists, against 30 hand labels, and the flat index business-only

- `python3 stand/measurements/2026-12-26-concern-shares/concerns.py --hodos cli/build/install/hodos/bin/hodos --labels
  stand/measurements/2026-12-26-concern-shares/labels.tsv hodos=<tree> jagt=<tree> OpenSpec=<tree> nita-webapp=<tree>
  undatum=<tree>`: hodos at `07ce7b8`, each other tree a `git archive` of the commit [`stand/corpora.yml`](../../stand/corpora.yml)
  names. No model is called. [Its stand](../../stand/measurements/2026-12-26-concern-shares/concerns.py) holds the word lists, one
  row a requirement (`rows.tsv`), the sample (`sample.tsv`), the labels (`labels.tsv`) and the printed summary (`summary.tsv`).
- The rule: over a requirement's own lines, scenarios included, count the words of three lists (UI, data, implementation; a
  code name or a source path in backticks counts as implementation). The list with most hits names the concern, a tie in the
  order UI, data, implementation, no hit is business. The heading rule runs the same lists over the capability's name.
- The labels: 30 of the 1613 requirements drawn by seed 7 from all five corpora, each read whole and given one concern and
  a second one where it holds one. One labeller, the session that wrote the rule, after seeing the rule's output: no second
  rater, no agreement score.
- Tokens are characters over four, rounded up, of the lines `id summary`, the summary as the index stores it, uncut.

| corpus | requirements | business | UI | data | implementation | two or more lists hit | names a code symbol |
|--------|--------------|----------|----|------|----------------|-----------------------|---------------------|
| hodos | 204 | 24 (12%) | 36 (18%) | 42 (21%) | 102 (50%) | 81 (40%) | 186 (91%) |
| jagt | 642 | 261 (41%) | 128 (20%) | 105 (16%) | 148 (23%) | 122 (19%) | 0: no code root configured |
| OpenSpec | 354 | 131 (37%) | 88 (25%) | 101 (29%) | 34 (10%) | 68 (19%) | 0: the same |
| nita-webapp | 153 | 34 (22%) | 54 (35%) | 31 (20%) | 34 (22%) | 74 (48%) | 0: the same |
| undatum | 260 | 50 (19%) | 23 (9%) | 140 (54%) | 47 (18%) | 72 (28%) | 0: the same |
| all | 1613 | 500 (31%) | 329 (20%) | 419 (26%) | 365 (23%) | 417 (26%) | 186 (12%) |

| against the 30 labels | agree | business: marked, right, labelled | UI | data | implementation |
|-----------------------|-------|-----------------------------------|----|------|----------------|
| the word rule | 16 | 10, 10, 22 | 10, 5, 7 | 4, 0, 0 | 6, 1, 1 |
| the heading rule | 23 | 28, 22, 22 | 1, 1, 7 | 1, 0, 0 | 0, 0, 1 |

- By hand 22 of 30 are business (73%), 7 UI, 1 implementation, none data; 13 of 30 hold a second concern, 8 of them
  implementation: a class or a mechanism named inside a business rule.

| corpus | flat index, uncut: whole | business by the rule | ids alone: whole | business by the rule |
|--------|--------------------------|----------------------|------------------|----------------------|
| hodos | 9336 | 953 | 3092 | 351 |
| jagt | 31815 | 12853 | 10611 | 4349 |
| OpenSpec | 15577 | 6036 | 5237 | 2032 |
| nita-webapp | 7756 | 1572 | 2288 | 455 |
| undatum | 12111 | 2233 | 3364 | 648 |

- The rule's business index is 10% to 41% of the whole, and wrong: it keeps 10 of the 22 requirements labelled business.
  At the labelled share an exact business index is about 73% of the whole (estimate, 30 labels), so jagt's ids alone stay
  near 7700 of the 8000 tokens.

Led to:
- A no-go on a concern view inferred by rule: [`concern-view`](../research/concern-view.md#verdict).
- Nothing built. A second rater and the `nav` arm of that note are what would reopen it.

## 2026-12-25 the flat index fits its cap by cutting its longest summaries

- Its stand: [`stand/measurements/2026-12-25-flat-index-cap/`](../../stand/measurements/2026-12-25-flat-index-cap/).

- `hodos index .` over hodos's own tree, 176 requirements: before at `855112a`, a line the id and the capability-prefixed
  summary at `caps.summary-chars: 185`; after at this section's commit, the prefix dropped and the fair cut of
  [`index`](../../openspec/specs/index/spec.md), summaries at the default 200 characters.

| measure | before | after | after, cap 6000 |
|---------|--------|-------|-----------------|
| tokens (cap 8000) | 8000 | 7701 | 5832 |
| summary characters | 21110 | 19916 | 12440 |
| longest summary, characters | 192 | 197 | 78 |
| ids alone, tokens | 2722 | 2722 | 2722 |

- `hodos nav bench` with the `flat` arm alone, before (`855112a`) and after (`5c688ff`), each built with the 4096-token
  output cap of [`nav`](../../openspec/specs/nav/spec.md) that this run's commit adds. It ran 6 hodos cases (control-deploy-conflict-status, crawler-export,
  glossary-shared-alias, rf-behaviour-change, rf-fifth-tool, rf-new-advice), 3 seeds, 18 runs per side; local
  Qwen3.5-9B Q4_K_M on llama-server, `--reasoning-budget 0`, shared with other benches; limits at their defaults.
- Sample cut from 10 cases: the shared server finished about one run a minute per side, so 60 runs passed an hour.
  Every case either side reached is in the sample, so it is the first six of the planned ten.

| measure, mean per run | before | after | paired difference (SE, 6 cases) |
|-----------------------|--------|-------|----------------------------------|
| recall (15 runs with gold) | 0.34 | 0.24 | -0.10 (0.18) |
| precision | 0.21 | 0.24 | +0.04 (0.15) |
| tokens read | 8499 | 8275 | -224 (300) |
| hops | 2.83 | 3.28 | +0.44 (1.49) |
| controls abstained (3 runs) | 0.67 | 0.67 | 0 |
| wrong-tool calls, total | 8 | 17 | |
| endings | 14 answered, 2 hop limit, 2 stalled | 13 answered, 2 hop limit, 2 stalled, 1 model failure | |

- Every difference lies within its error: the redesign shows no effect on navigation at this sample. The one model
  failure fell on the server's restart, counted as a miss.
- Before the output cap, every run ended as a model failure: with no `max_tokens` in the request, the model wrote until
  its 16K slot overflowed. The same cause is likely behind the blocked pilot of 2026-12-24 (unverified).
- Led to: the redesign stays, its size win kept and its navigation unchanged within error; every driver asks for at
  most 4096 output tokens. Next: the same pair over all 20 hodos cases and jagt's 20, when the server is not shared.

## 2026-12-23 hodos's own index with postings

- `hodos index .` over hodos's tree on the parent of this section's commit, the built-in profile: `.hodos/index.json` of
  5.65 MB and 74,524 lines; `hodos index` took 12 s of wall time, `hodos search gate` 2.7 s, both on a loaded laptop.
- Led to: nothing yet; the postings' share of the file and a smaller encoding are unmeasured.
