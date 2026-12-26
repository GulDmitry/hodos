# Measurements

[← AGENTS.md](../AGENTS.md)

Every number hodos measured about itself: a `nav` run, a mutation score, a gate's duration, a refresh's findings.

- **Dated, newest first**: one `## YYYY-MM-DD what was measured` section per measurement.
- **Each names what it led to**: a task, a decision, a note, or nothing, said in words.
- **Each can be run again**: the command, the commit, the corpus by its public name, the model and the seeds.
- **Its stand is tracked**: `stand/measurements/<date>-<slug>/` holds the `hodos.yml` it ran with, the script that
  reruns it (resuming a cut run) and, for a public corpus, one row a run, so anyone can recount or rerun it; a section
  links its folder. A private run tracks its configuration shape and script only, never a path or a row.
- A private corpus appears as an aggregate under the name "a private custom-format corpus", nothing else of it.
- A number quoted elsewhere links to its section here, never restates it.

## 2026-12-26 the loop's restart after a real TERM and a real kill -9 of its JVM (M3)

- Command: `kill -TERM <pid>` of the JVM `harness/bin/hodos-loop todo 30` runs, from inside its live session; once the
  next session ran, `kill -9 <pid>` of the new JVM the same way. Commit `176ed6b`, an Apple-silicon laptop. No agent ran.

| signal | JVM status | restart line after the kill | next session after the restart line | restarts in 60 min |
|---|---|---|---|---|
| TERM | 143 | 17 s | 20 s | 1 of 3 |
| kill -9 | 137 | unknown: the kill's time was not logged | 18 s | 2 of 3 |

- Both restarts kept the budget's baseline (opened 13:07:24Z, spent 3 of 30 after them) and the pace; `--tick` answered
  with `budget_exit=0` in each new session. The session in flight ends with its JVM: no Claude session from before a
  kill outlived it.
- Not covered: an agent running at the kill (none was), so whether `--spawn`ed agents outlive a restart stays tested
  on fakes only.
- Led to: the launcher's restart holds; the risk line in HODOS-84 is closed; no code change.

## 2026-12-26 task success of generated stores over `hodos mcp` against the code alone, on the synthetic organization (M17)

- Its stand: [`stand/measurements/2026-12-26-org-task-success/`](../stand/measurements/2026-12-26-org-task-success/).
- Command: `run.sh`, then `hodos app-index score results.tsv --ceiling 60000`. Commit `278cfb2`. Model Claude Haiku
  (`claude-haiku-5-5`) through the `claude -p` shape of [0026](decisions/0026-a-model-answers-through-the-claude-code-cli-at-least-cost.md);
  the runner holds the loop, one tool call a turn, 10 steps and 60000 tokens at most a run for both arms.
- Corpus: the synthetic organization `examples/org`. 5 questions written for it; 3 of them (a database's container, a
  container's framework and language) are answered by the architecture model the stores carry and by no file under `code/`,
  so the sample favours the stores arm by design; 2 are answerable from code. Answers match by substring, in order.
- Arms: `code` (`ls`, `read`, `grep` over `code/`); `stores` (the same tools plus `route`, `search`, `index`, `open`,
  `neighbours` of `hodos mcp` over the generated stores). No seed: the 3 seeds are 3 samples. 30 runs.

| arm | passed | runs | tokens a run | steps a run |
|---|---|---|---|---|
| code | 0.20 | 15 | 9797 | 2.3 |
| stores | 0.47 | 15 | 11816 | 2.6 |

- Difference stores - code: +0.27, clustered error 0.22, 95 % from -0.35 to 0.88 over 5 clusters. A pilot, no verdict under
  the error: the benefit of the generated stores to an agent's task success is unmeasured.
- Per task, passes of 3: O1 0 vs 1, O2 0 vs 1, O3 1 vs 0, O4 2 vs 2, O5 0 vs 3 (code vs stores).
- Led to: `docs/features.md` and [`organization-spec`](research/organization-spec.md#7-measuring-it) say "unmeasured
  benefit"; `org` stays experimental. Its code is 1.7 KB, so the tasks test a lookup, not a navigation of many repositories.

## 2026-12-26 AppWorld pilot: the app's API docs against hodos's task cards, on Claude Haiku (M8)

- Its stand: [`stand/measurements/2026-12-26-appworld-pilot/`](../stand/measurements/2026-12-26-appworld-pilot/).
- Command: `run.sh`, then `hodos app-index score results.tsv --ceiling 250000`. Commit `278cfb2`. AppWorld 0.1.3
  (installed by `uv` on Python 3.11), its evaluator decides pass. Model Claude Haiku (`claude-haiku-5-5`) through the
  `claude -p` shape of 0026; the runner holds the loop: 10 steps and 250000 tokens at most a run for both arms.
- Corpus: AppWorld's public dev split, 5 tasks of difficulty 1 (3 on spotify, 1 on venmo, 1 on file_system), chosen by difficulty and app before any run; task ids in `tasks-dev.txt`; AppWorld's data is third-party and
  untracked. Both arms get the task's app, picked from AppWorld's metadata, so the pilot measures within an app.
- Arms: `code` (the app's API descriptions, then its parameters and response shapes, cut at an entry); `app-index` (the
  cards `hodos app-index` wrote from one requirement a route of the app's OpenAPI document). Each arm's prefix is held to
  the same length within one entry (29826 against 29883 characters for spotify, 18030 against 18439 for venmo, 8860 against
  9318 for file_system), and AppWorld's `show_api_doc` is open to both. Equal token budget: the same prefix length,
  step cap and ceiling; no run passed the ceiling. No seed: the 3 seeds are 3 samples. 30 runs.
- Go/no-go: 1 train task, both arms passed. A first pass of the 5 dev tasks failed every run because the runner prompt let
  the model answer an action task with a summary; the prompt was fixed and the 30 runs repeated. The first `code` arm
  also ran with a prefix half the cards' length, was held to an equal one and run again.

| arm | passed | runs | tokens a run | steps a run |
|---|---|---|---|---|
| code | 0.20 | 15 | 102043 | 7.6 |
| app-index | 0.13 | 15 | 89517 | 6.3 |

- Difference code - app-index: +0.07, clustered error 0.07, 95 % from -0.12 to 0.25 over 5 clusters. A pilot, no verdict
  under the error. Per task, passes of 3 (code vs app-index): one task 3 vs 2, four tasks 0 vs 0: a floor, 4 of 5 tasks
  unsolved by both arms.
- The pack arm did not beat the API docs by the 10 points preregistered in
  [`agent-packs`](research/agent-packs.md#the-smallest-experiment); under this error it is not shown to differ.
- Led to: [`agent-packs`](research/agent-packs.md#what-the-appworld-pilot-leaves-unmeasured) says what stays unmeasured.

## 2026-12-26 the store arms on a private custom-format corpus (S9)

- Its stand: [`stand/measurements/2026-12-26-store-arms-private/`](../stand/measurements/2026-12-26-store-arms-private/): the
  configuration shape and the script, no runs file (private corpus).
- The corpus: a private custom-format corpus, read as an organization tree of 19 infrastructure stores and 17 business
  stores, run with the CLI at `b1c3006`; its model file sits in the tree. The generated stores hold no requirement text, so a flat
  index had nothing to list: a first pilot gave the model an index of store names only, and it answered nothing. `hodos
  org draft` (Haiku through `claude-cli`) then drafted 1 to 10 requirements a store for the 19 infrastructure stores, 67 in
  all.
- The business stores were first refused: the `evidence` gate refused every line (6 refused of 6 on one capability). The
  cause: their fact pages were generated before class ids were qualified by package, so they listed ids no layer of the
  tree held any more (an unqualified field id against its package-qualified one). A page
  regenerated with `hodos org generate` drafted clean; `org draft` now refuses a page listing an id the tree lacks and names
  the generator. One infrastructure call crashed once and passed on retry (13 drafted); its trace was not kept, so its cause
  is unknown.
- Rerun after the fix: 11 business stores drafted, 47 requirements, 0 refused; 2 stores drafted none (the model answered no
  requirement over a page cut at the 6000-token cap, an open item).
- 28 cases: 20 with one infrastructure requirement as gold, from the answer index of the written specification and the
  model's relationships (9 of the first 20 drafts were dropped for a gold that is no node of the generated stores, and
  replaced), and 8 with one business requirement as gold, each task phrased from the drafted requirement.
- `hodos nav bench <cases> --tree <tree> --parallel 4` with `nav.arms: [one-index, two-layers]`, `nav.seeds: 3`, Claude
  Haiku (`claude-haiku-5-5`) through `claude-cli`, scored by `hodos nav score`; mean per case first, standard error over the
  cases; the difference is paired by case. The tree holds 70 infrastructure and 47 business requirements.
- 168 runs, 0 model failures, 0 hop-limit endings, 3 wrong-tool calls; `per-context` was not run: `two-layers` does not beat
  `one-index` by more than 2 SE on recall or f1.

| arm | runs | recall (SE) | precision (SE) | f1 (SE) | tokens read (SE) | hops (SE) |
|-----|------|-------------|----------------|---------|------------------|-----------|
| `one-index` | 84 | 1.00 (0.00) | 0.94 (0.03) | 0.96 (0.02) | 4699 (9) | 0.10 (0.04) |
| `two-layers` | 84 | 1.00 (0.00) | 0.95 (0.03) | 0.96 (0.02) | 4701 (6) | 0.05 (0.03) |
| `two-layers` against `one-index` | | 0.00 (0.00) | +0.01 (0.01) | +0.01 (0.01) | +2 (11) | -0.05 (0.05) |

- The 8 business cases alone: both arms recall 1.00, precision 0.94 (0.06), f1 0.96 (0.04); the difference is 0.00 on all
  three.
- Cost: 168 runs, about 0.27 USD at list price (estimate: 2.68 M billed tokens at the rates of the other Haiku sections):
  16.0 k a run for `one-index`, 15.8 k for `two-layers`.
- Answers: both arms find every gold (recall 1.00, a ceiling); the flat index is about 4.7 k tokens whole (2.9 k before the
  business requirements), so slicing saves nothing the model reads. The 28 cases cannot separate the arms.

Led to:
- The first decision of HODOS-91, one index over two layers, stands: `two-layers` is not better past 2 SE, with the business
  layer in.
- An open item: why 2 of 11 business stores drafted nothing over a page cut at the token cap.

## 2026-12-26 the size of each index shape, and the share of gold in the top k lines

- Its stand: [`stand/measurements/2026-12-26-index-shape-sizes/`](../stand/measurements/2026-12-26-index-shape-sizes/).
- `hodos index --shape <shape> <tree>` for the five shapes the command knows, and `hodos nav ceiling stand/cases/<corpus> --tree
  <tree> --k 5,10,20,40`, on all five corpora: hodos at `2664b15`, each other tree a `git archive` of the commit
  [`stand/corpora.yml`](../stand/corpora.yml) names, with a `hodos.yml` raising `flat-index-tokens` (see below). The three
  public trees other than jagt were cloned under `local/corpora/`, never tracked. No model is called by hodos. The tokens of
  each index file are `claude -p --model haiku --output-format json` calls, the file as standard input: the three input counts of
  the usage's first iteration are summed (a later turn re-reads the prompt: a first run summing every turn gave up to 8 times
  the count where the model answered an id list with tool calls), and the median of three calls is kept, since a single call
  was off by 1400 to 6600 tokens in 4 of 25 cells. The prompt `.` is subtracted, 44242 tokens, the harness's own prefix. This run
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
  jagt and 8 of 15 on the other three, which leaves room for a ranking over generated queries. Its own ceiling is unmeasured: it
  needs queries that `hodos index --write` has not yet kept.
- Stage A runs `ids` against `full`; `grouped`, `terms` and `capability-prefix` save under 15% in tokens, so a stage A result
  must beat that to matter.

## 2026-12-26 the index shapes on Claude Haiku, stage A of the index cost note

- Its stand: [`stand/measurements/2026-12-26-index-shapes-haiku/`](../stand/measurements/2026-12-26-index-shapes-haiku/).
- `hodos nav bench stand/cases/hodos --tree . --parallel 4` from a copy of hodos's tree at `2664b15` whose `hodos.yml` names
  `nav.arms` as the table below, `nav.seeds: 3`, `nav.time-limit: 600`, the price and `claude-cli`
  ([0026](decisions/0026-a-model-answers-through-the-claude-code-cli-at-least-cost.md)); Claude Haiku (`claude-haiku-5-5`).
  480 runs: 8 arms, 20 cases, 3 seeds. Scored by `report.py` in the stand folder, which calls `hodos nav score` per arm: paired
  by seed, averaged per case, standard error over cases (recall and f1 over the 18 cases with gold; tokens, billed and hops over
  all 20). Billed tokens are fresh plus 1.25 a cache-written plus 0.1 a cache-read token (an estimate: the weights are the
  commented example of [`configuration`](configuration.md), not a read price list); the harness's own prefix is in them.
- **Two defects found and fixed in the run, their arms rerun** (120 runs, the first 120 discarded): `flat+two-level` refused
  every `index` call, 198 of 198, because the capability line named a node by its id and the tool asked for its title, which a
  compiled capability does not carry (recall 0.00 on 60 runs); `flat+grouped`'s heading was `## check`, so the model named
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
  the bill by under half of what it moves the tokens read: `flat+ids` reads 4738 fewer and bills 2274 fewer.
- Cost: 480 runs, 2.3 k fresh, 0.83 M output, 4.41 M cache-written and 6.31 M cache-read tokens, 1.48 USD at the price in the
  stand's `hodos.yml` (estimate); the 120 discarded runs cost about 0.59 USD more.

Led to:
- `flat` stays the default. The shortlist is the one shape that cuts the bill, by 45%, and loses 0.18 recall: stage B asks
  whether a ranking over generated queries closes that loss, so stage B runs for `flat+shortlist-expanded` and
  `flat+generated`.
- Stage C waits for its labels and stage D is not run; stage E waits for a local server that is not shared.
- Open: why the several-requirement class loses recall under every cut shape while the single class does not.

## 2026-12-26 generated lines and generated queries on Claude Haiku, stage B of the index cost note

- Its stand: [`stand/measurements/2026-12-26-index-shapes-generated-haiku/`](../stand/measurements/2026-12-26-index-shapes-generated-haiku/).
- The same bench, tree, cases, seeds, model and scoring as [stage A](#2026-12-26-the-index-shapes-on-claude-haiku-stage-a-of-the-index-cost-note),
  with two arms of 60 runs each; `flat` is stage A's, the tree being the same. Before it, one `hodos index --write` on the tree:
  205 model calls on Haiku kept a line and queries for each of the 205 requirements in `summaries.json`, tracked in the stand
  folder. The writing pass is the one model call outside `nav` that [0026](decisions/0026-a-model-answers-through-the-claude-code-cli-at-least-cost.md)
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
  undatum=<tree>`: hodos at `07ce7b8`, each other tree a `git archive` of the commit [`stand/corpora.yml`](../stand/corpora.yml)
  names. No model is called. [Its stand](../stand/measurements/2026-12-26-concern-shares/concerns.py) holds the word lists, one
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
- A no-go on a concern view inferred by rule: [`concern-view`](research/concern-view.md#verdict).
- Nothing built. A second rater and the `nav` arm of that note are what would reopen it.

## 2026-12-26 the nav arms rerun on Claude Haiku (M1)

- Its stand: [`stand/measurements/2026-12-26-nav-arms-haiku/`](../stand/measurements/2026-12-26-nav-arms-haiku/).

- `hodos nav bench stand/cases/hodos --tree . --parallel 4 --minutes 40` from a copy of hodos's tree at `07bdf78` whose
  `hodos.yml` names `nav.arms: [flat, search, neighbours, tools]`, `nav.seeds: 3`, `nav.time-limit: 600`, the price and
  `claude-cli` as the [experiment 5 section](#2026-12-26-the-mcp-surfaces-experiment-5-fewer-hops-on-claude-haiku-m7);
  scored by `hodos nav score`, error as there: paired by seed, averaged per case, standard error over the 20 cases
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

- Its stand: [`stand/measurements/2026-12-26-mcp-experiment-5/`](../stand/measurements/2026-12-26-mcp-experiment-5/).

- `hodos nav bench stand/cases/hodos --tree . --parallel 4` from a copy of hodos's tree at `5cdfd86` whose `hodos.yml`
  names `nav.arms: [tools+plain, tools+route-ids, tools+open-many, tools+with-index]`, `nav.seeds: 3`,
  `nav.time-limit: 600`, the price and `claude-cli` as the [experiments 1-4 section](#2026-12-25-the-mcp-surfaces-experiments-1-4-and-6-on-claude-haiku);
  scored by `hodos nav score`, error as there: paired by seed, averaged per case, standard error over the 20 cases.
- The 112 stored runs of 2026-12-25 are not reused: they cover 10 of 20 cases and come from a tree 41 code commits older.
  All 240 runs are new; the arms are those of the research note's experiment 5 ([`mcp-surface`](research/mcp-surface.md)).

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
  its error; several ids in `open` save neither tokens nor hops within error; the `index` tool saves hops (1.97 fewer,
  past 4 SE), tokens and recall within error.

Led to:
- `route` keeps its ids and `index` stays a tool: each saves past 2 SE with recall not worse within its error.
- `open` with several ids saves nothing within error, so by the rule the simpler surface wins. Removing it changes a
  shipped verb: owner question, the default stays as shipped.
- HODOS-87 criterion 6 closes for experiment 5; the research note's experiment 5 line links here.

## 2026-12-26 fact precision and recall, client-call false positives, `layers` and `architecture` precision, organization coverage (M11, M12, M22, M23)

- Its stand: [`stand/measurements/2026-12-26-fact-precision-private/`](../stand/measurements/2026-12-26-fact-precision-private/).

- Commit `f4ab2cd`, checked 2026-12-26. Tree: `hodos org generate` over all 11 mounts of a private custom-format corpus, then
  `hodos check` and `hodos index` (see the rerun after f4ab2cd in the section below). Samples by `random.Random(7)` over
  the sorted fact ids; every fact read against the source by hand; a gold of 30 rows by hand. No model call. Labels stay
  on this machine; this section holds counts only.
- Right means: the fact states something true of the code, its key value resolved (a route path, a queue name). A fact
  with an unresolved key value is wrong, as the gate reading it would get a wrong or empty value.

| M11 fact kind | precision | recall, 3 seeded files |
|---|---|---|
| `#operation:php` (routes of the array-configured monolith) | 15 of 15 | 26 of 26 |
| `#field:doctrine` | 13 of 15, extended: 27 of 30 | 0 of 38 (3 embedded-document files; est., counted by mapping attributes) |
| `#entity:doctrine` | 15 of 15 | 3 of 3 |
| `#operation:spring` | 15 of 15 | 15 of 15 |
| `#component:spring` | 15 of 15 | 3 of 3 |
| `#field:jpa` | 15 of 15 (7 are enum value sets) | 6 of 16 |
| `#entity:jpa` | 15 of 15 | 1 of 3 |
| `#field:angular` (all enum value sets) | 15 of 15 | 3 of 3 |
| `#screen:angular` | 1 of 15 | 8 of 8 |
| `#message:spring` | 3 of 15 | 6 of 6 |
| `#message:calls` | 8 of 15 | 1 of 2 |

- Wrong facts by class. `#field:doctrine` 3: a form-key constant and two constant groups, read as a field no property
  declares. `#screen:angular` 14: 9 a path that is an unresolved constant, 3 a path under an unresolved or lazy parent, 2 a
  redirect-only route that is no screen. `#message:spring` 12: a queue name that is an unresolved constant.
  `#message:calls` 7: all in test sources. The 7 enum value sets of `#field:jpa` and the 15 of `#field:angular` are right as value sets but
  named `field`; one value list repeats its values.
- Recall misses, three. Embedded documents: 267 files of the monolith, 24 with any field fact. `@Entity(name = ...)`: the
  query takes a marker only; 138 entity files give 35 entities, and the 2 sampled files of that shape hold 10 fields and
  give none. A message dispatched with a variable argument.
- M22, 30 call facts: 12 false, 18 true. All 12 are test-source calls (an HTTP test client, a mocked template); 0 of the 18
  production calls was misread by name. The rule allows 3.
- M23: `architecture` over the private tree gives 31 findings; 30 are judged and 0 are right (0 %). In 15 the call exists
  in mounted code, through a client the extractor does not read (HTTP, object store, browser script). In 15 the source
  container has no mounted code. `layers` 0 findings: a generated store holds no requirement. Over `examples/org`: `layers` 0,
  `architecture` 0 findings, so its precision there is unmeasured. The floor is 0.9 (`meaning.floor`, the configured floor of 0010, an estimate).
- M12, gold of 30 rows (10 as-is, 10 to-be, 10 intent) over the hand-written specification of one initiative. As-is: 8 of
  10 rows covered, sections 2 of 2. To-be: 10 rows counted apart, 0 with every fact generated. Intent: 10 rows outside the
  denominator. 6,062 of 6,083 generated facts are named by no row. The labeller named the facts found in the full
  fact set; 3 of the 8 covered rows are covered in part (a fact states the entity or field, not every value or number of
  the row). As-is coverage is not between 40 and 70 %, so the sample stays at 30.
- Led to: a kind at 14 of 15 or better stays (`#operation:php`, `#entity:doctrine`, `#operation:spring`, `#component:spring`,
  `#entity:jpa`, `#field:jpa`, `#field:angular`, `#field:doctrine` at 27 of 30). `#screen:angular`, `#message:spring` and
  `#message:calls` are marked experimental in [features](features.md); fixes: constant resolution for route paths and queue
  names, redirect-only routes not a screen, test sources left out of call facts. No query rewritten here. `architecture` and
  `layers` stay advisory: the fixes are to skip a relationship whose source container has no mounted code (15 of 30)
  and to recognise a client by its type (15 of 30); no owner question to set gating. M22 is above its limit, so the rule is
  recognition by type with a synthetic fixture in the shape of a test-source call (HODOS-91 notes). Recall gaps (embedded
  documents, `@Entity(name = ...)`, a variable argument) are three HODOS-91 items with synthetic fixtures. The coverage
  counts are in the [organization research note](research/organization-spec.md#what-makes-it-not-worth-building).

## 2026-12-26 `hodos org generate`, the gates and `advise` over a private custom-format corpus (M10, M20, M24)

- Its stand: [`stand/measurements/2026-12-26-org-generate-private/`](../stand/measurements/2026-12-26-org-generate-private/).

- Commit `29d2a2c`; built with `./gradlew :cli:installDist`. Commands: `hodos org generate`, `hodos check`, `hodos advise` and
  `hodos index` over a local `hodos.yml` with `org.model` (the committed architecture-model export), `org.mounts` and
  `org.contexts`. No model call; the corpus was read by hodos and by Claude only.
- Corpus: a private custom-format corpus, 11 code repositories mounted (2 monoliths, 2 single-page applications, 7 services and
  libraries), 11 of 31 top-level folders; the model export names 50 containers. Generated files, dependency
  folders, test-data folders, local configuration, credential and document files are left out by `org.ignore`.
- Times are single runs on a shared Mac whose load was not controlled; three cold runs of one config spread 252 to 511 s.

| run | outcome |
|---|---|
| all 11 mounts, `org generate` cold | timed out at the 1800 s cap, no store written |
| one mount at a time, cap 600 s | 7 finished: 2, 6, 14, 35, 82, 110, 227 s; 4 timed out (the PHP monolith, the Java monolith, one single-page application, one Java service of 70k lines) |
| the 7 finished mounts, 3 cold runs | 276, 252, 511 s (an earlier config without contexts: 487, 282, 457 s) |
| `check` over the 7 mounts | crashed after 304 s, see below; over 6 mounts 471 s |
| `advise` / `index` over the 6-mount tree | 366 s / 204 s |

- Store: 6 mounts generate 2 stores, 67 files, 54 KB: business 3 contexts, 9 files, 23 KB; infrastructure 19 folders,
  57 files, 31 KB. 26 facts belong to no context. Without `org.contexts` and a module on each mount no container gets a context or
  an owner, so the business store is empty: 155 facts on no page.
- Budgets on the 6-mount tree: longest page 73 lines against `page-lines` 500; largest fan-out 19 against 50; flat index
  0 tokens against 8,000, because a generated store holds no requirement (index: 429 nodes, 592 edges, 0 requirements).
  So the split rule held on a small slice; the 4 large mounts never finished, so it is unmeasured for them.
- Findings of `check` over 6 mounts, 286: `size` 76 (75 are the model's own descriptions over `node-chars` 1200, 1 is a
  generated operation node of 1,289 characters), `operations` 71 (no requirement specifies the operation), `cycles` 57
  (2 advisory), `architecture` 31 (all advisory; relationships whose code side is not mounted), `correspondence` 25
  (containers holding code with no mount), `index` 22, `generated` 4. `advise`: 21 `intent-coverage` items.
- M20 parse share, from a JFR over the 3 runs of the 7 mounts (native-method and execution samples): tree-sitter parse
  9.4 to 10.6 %, tree-sitter query 85.4 to 88.6 %, the rest under 2 %. Parse stays under the 20 % line, so a parse is not
  cached per file; the cost is the queries. M21 per-file mean and p95: unmeasured, no per-file timer was added.
- Cause of the timeouts, read from one thread dump: a query is compiled and run for each enum of a file
  (`JpaFacts.enumSpan` through `QueryRun.hits`); unverified that this is the whole of the 87 %.
- M24: 0 contexts with a `-2` store, 0 findings of `enums`, `fields` or `duplicates`. Weak: no `org.layers` were set, so
  those gates read no data; the count holds for 3 business contexts only.
- Defect: with the single-page application mounted `hodos check` fails with a duplicate key on `#screen:angular:...` for two
  routes whose paths are unresolved constants in one file.
- Apply, none done here: `a query is compiled once per language and run once per file`, synthetic fixture WHEN a Java file
  holds 30 enums THEN the generator makes a constant number of query runs; `a route node id carries its line`, synthetic
  fixture WHEN one Angular routes file holds two routes with unresolved paths THEN `hodos check` lists both and does not fail.
- Led to: HODOS-91 notes get both Apply lines; the decision "one parse serves all queries" stands on the 10 % share; the
  split rule is not yet confirmed for a real organization.

### Rerun after b5f6754 (query compiled once per language, hits memoised; unresolved route id carries its line)

- Commit `b5f6754`, same config, same load caveat. `time hodos org generate`, one mount at a time, cold, cap 600 s; then all 11.

| run | before | after |
|---|---|---|
| single-page application | timed out at 600 s | 51 s, 2 stores of 58 files, 232 KB |
| Java monolith | timed out at 600 s | 91 s, same store shape |
| Java service of 70k lines | timed out at 600 s | 87 s, same store shape |
| PHP monolith | timed out at 600 s | stopped at 472 s, exit 2: one PHP file does not parse, no store |
| all 11 mounts | timed out at 1800 s | stopped at 613 s, exit 2, the same PHP file, no store |
| `check` over the single-page application tree | crashed on a duplicate screen id | crashed after 83 s on a duplicate screen id `#screen:angular:/` (two routes of one routes file, one line each), no findings |

- Three of the four timeouts are gone (6 to 12 times faster than the cap). The PHP monolith now ends in a parse refusal
  and not a timeout, so the all-mount run no longer reaches a store either; no JFR was taken, so the parse/query share after
  the fix is unmeasured.
- PHP defect: the grammar rejects the modifier order `readonly private` on a promoted constructor property (PHP 8.1 syntax);
  22 files of the monolith use some `readonly <visibility>` order. One unparsable file fails the whole command.
- Check defect: the fix keys a route by its line only for unresolved paths; the crash now comes from the path `/`
  (a redirect route and a component route on it, both resolved).
- Led to: HODOS-91 notes get two Apply lines: `a PHP promoted property accepts readonly before or after its visibility`, synthetic fixture WHEN a
  PHP file declares `readonly private` THEN it parses; `a route node id is unique per route`, synthetic fixture WHEN one
  routes file holds two routes with path `/` THEN `hodos check` lists both and does not fail. `generate` should also report an
  unparsable file as a finding and go on, unmeasured whether that is the owner's choice. The PHP monolith's time and the
  all-mount total stay open until both land.

### Rerun after 136256a (PHP `readonly <visibility>` parses; an unparsable file is a notice; a duplicate id is a finding)

- Commit `136256a`, same config, same load caveat. `org generate` cold, cap 600 s for the PHP monolith alone, 1800 s for all
  11 mounts (one JFR, `profile` settings); then `check`, `advise` and `index` over the generated tree, SPA mounted.

| run | before (b5f6754) | after |
|---|---|---|
| PHP monolith, `org generate` | stopped at 472 s, exit 2, no store | exit 0, 509 s, 2 stores, 121 files, 8,708 KB; 1 `unparsed-source` notice |
| all 11 mounts, `org generate` | stopped at 613 s, exit 2, no store | exit 0, 539 s (with JFR), same store shape: 121 files, 8,700 KB; 1 `unparsed-source` notice |
| `check` over the tree | crashed after 83 s | exit 1 (findings), 433 s, 2,230 findings |
| `advise` / `index` | unmeasured | 926 s / 449 s, both exit 0 |

- Store: business 63 files, 8,472 KB; infrastructure 57 files, 228 KB. 16 of the 23 `facts.md` pages of the business store are
  byte-identical, 500,671 bytes and 2,889 lines each, one "Named in other contexts" list; the other pages are 4 to 90 KB. No
  `size` or page-length finding names them: the `lines` gate reads citations, not page length. Budgets: longest page 2,889
  lines against `page-lines` 500; largest fan-out 2,890 edges from one node against 50; flat index 0 tokens against 8,000
  (index: 6,907 nodes, 93,822 edges, 0 requirements). A page of 500 KB is about 125k tokens (estimate, 4 characters a token).
- Findings of `check` by gate: `operations` 1,480, `structure` 246 (all `duplicate-id`: an id declared twice, 59 of them a
  `#screen:angular:` route), `size` 245, `lines` 122, `cycles` 55, `index` 47, `enums` 19, `correspondence` 16. No crash.
  `advise`: 71 items (`split-node` 37, `intent-coverage` 31, `typed-field` 2, `split-by-aggregate` 1).
- M24: 19 findings of `enums` (values of one enum differ between two mounts); 0 of `fields` and `duplicates`. Still weak: no
  `org.layers` set.
- M20 parse share, from one JFR of the all-mount run (24,288 native-method and execution samples): tree-sitter parse 59 %,
  tree-sitter query 35 %, the rest 6 % (file walk, regex, string decoding, each under 2 %). Before the fix of b5f6754 the split was 10 / 87 %:
  the query cost is gone and the parse is now the bulk.
- The notice names one PHP file that still does not parse; the cause is unread.
- Led to: HODOS-91 notes get three items, no code change here: (1) parse is 59 % of generate time, over the 20 % line, so a
  parse cached per file or a cheaper file filter is the next lever; (2) the business store is 8.5 MB because one list of
  names in other contexts is repeated in 16 pages of 500 KB, 2,889 lines, far over `page-lines` 500 and the fan-out budget,
  with no gate that reports it; (3) `check` 433 s, `advise` 926 s and `index` 449 s over 6,907 nodes and 93,822 edges are
  slow for a tree of 121 files. The PHP monolith and the all-mount run now finish, so the split rule is measured on a
  large organization and fails the page-size budget.

### Rerun after dcf143e (one parse a file; link-only pages grouped and chunked; several duplicate-id classes fixed)

- Commit `dcf143e`, same config and load caveat. `org generate` over all 11 mounts cold, cap 1800 s, one JFR (`profile`
  settings); then `check`, `index` and `advise`. The tree root holds only `hodos.yml`, `model.json` and the generated
  `organization/`, with no copy of the tree inside it.

| run | before (136256a) | after |
|---|---|---|
| all 11 mounts, `org generate` | exit 0, 539 s (with JFR), 121 files, 8,700 KB | exit 0, 373 s (with JFR), 121 files, 920 KB; 1 `unparsed-source` notice |
| `check` | exit 1, 433 s, 2,230 findings | exit 1, 276 s, 2,092 findings |
| `index` | 449 s | 624 s |
| `advise` | 926 s, 71 items | 296 s, 28 items (`intent-coverage` 26, `typed-field` 2) |

- Store: business 63 files, 688 KB; infrastructure 57 files, 228 KB. Largest page 500 lines (two `facts.md` pages of one
  job, 90 KB and 77 KB), exactly `page-lines` 500; pages past `page-lines`: 0 (before: 16 pages of 2,889 lines).
  The 8.5 MB business store is 0.7 MB. 1,608 facts belong to no context and are on no page.
- M20 parse share, from one JFR of the run (16,590 native-method and execution samples): tree-sitter query 62.5 %,
  tree-sitter parse 30.1 %, the rest 7.4 % (each under 3 %). Before: 35 / 59 %. The time is mostly queries again;
  sample counts are not comparable between runs, only the shares.
- Findings of `check` by gate: `operations` 1,594, `size` 207, `structure` 98 (all `duplicate-id`: 40 `#operation:php`, 20
  `#component:spring`, 14 `#entity:doctrine`, 13 `#field:doctrine`, 5 `#operation:spring`, 4 `#field:jpa`, 2 others),
  `lines` 61, `cycles` 55, `index` 42, `enums` 19, `correspondence` 16. No crash. Before: `structure` 246, `size` 245, `lines` 122.
- `index` is slower than before (624 against 449 s) on an uncontrolled load; its cause is unmeasured.
- Led to: HODOS-91 notes get three items, no code change here: (1) tree-sitter query is 62.5 % of generate time and parse
  30.1 %, both over the 20 % line, so the query cost per file is the next lever (its cause is unread); (2) 98 `duplicate-id` findings remain, 40 of them `#operation:php`, over several classes still unfixed; (3) no page
  is past `page-lines`, the two largest sit at the limit of 500, and `index` at 624 s is the slowest gate.


### Rerun after f4ab2cd (a class fact is named by its package; shared reads)

- Commit `f4ab2cd`, same config and load caveat, no JFR. `org generate` over all 11 mounts cold: exit 0, 431 s, 123 files,
  976 KB, 1 `unparsed-source` notice. `check` exit 1, 426 s, 2,083 findings; `index` 428 s. Duplicate ids: 28 (before: 98):
  21 `#operation:php`, 5 `#operation:spring`, 2 `#screen:angular`. By gate: `operations` 1,622, `size` 213, `lines` 61,
  `cycles` 57, `index` 43, `architecture` 31, `structure` 28, `correspondence` 16, `enums` 12.
- Led to: the duplicate-id count fell by 70; the 28 left are two kinds of route and one of screen; times are within the
  spread of the runs above.

## 2026-12-26 `hodos org draft` quality on Haiku over the synthetic organization

- Its stand: [`stand/measurements/2026-12-26-org-draft-haiku/`](../stand/measurements/2026-12-26-org-draft-haiku/).

- Command: `hodos org draft <capability> --tree <copy of examples/org>` for the 4 capabilities `checkout`, `invoice`,
  `shop-containers` and `billing-containers`, 3 runs each (12 runs). Commit `ac56b88`. The copy's `hodos.yml` selects the
  `claude-cli` driver with model `haiku`; the tracked `examples/org` is untouched. No seed: the model call is not seeded,
  so the 3 runs are 3 samples.
- Corpus: the synthetic organization `examples/org`, 4 store specs; no private corpus.
- Draft gates: 40 requirements drafted, 0 refused, 12 of 12 runs. Accepted by capability over the 3 runs: checkout 19,
  invoice 10, shop-containers 5, billing-containers 6. Every drafted requirement was labelled, so the sample is 40 of
  40, not a seeded subset.
- Labels against the facts each requirement cites, `right` (every claim stated by the facts), `wrong` (contradicts them),
  `invented` (goes beyond them):

| labeller | right | wrong | invented | invented share |
|---|---|---|---|---|
| agent (Claude, by hand) | 33 | 0 | 7 | 17.5 % |
| second labeller (Haiku, 4 calls of 10 lines) | 30 | 0 | 10 | 25 % |

- Agreement 35 of 40, 87.5 %; Cohen's kappa 0.63. The 5 disagreements are 4 lines the agent labelled right and Haiku
  invented, 1 the reverse. The agent's 7 invented lines all assert a state order or an operation-to-state link
  (`POST /orders` puts an order in `checkout/placed`) that the facts do not give; the facts name no source or target
  of a transition.
- Cost: 16 Haiku calls, 12 to draft and 4 to label (plan: about 20, cap 60). The `claude -p` labelling reply reported
  2 fresh input tokens a call; cached tokens not totalled.
- Verdict: invented share 17.5 % by the agent and 25 % by Haiku, both above the 6.1 % line: `hodos org draft` stays
  experimental. 40 requirements are over the 20 the plan asks for, from 4 stores of 1 to 12 facts, so the sample is
  small in facts and large in repeats; the 3 runs of one capability are not independent.
- The smells half of M14 is void: no `smells` gate exists, and the vague-word ablation sent the lint away.
- Led to: the `docs/features.md` row for `org draft`, state `experimental`. The fix is the draft prompt, not the gates:
  no gate refuses an unsupported ordering, and 0 of 7 invented lines was refused.

## 2026-12-26 EARS pattern lint over five corpora

- Its stand: [`stand/measurements/2026-12-26-ears-pattern-lint/`](../stand/measurements/2026-12-26-ears-pattern-lint/).

- Command: `hodos check patterns --no-cache --format=json <tree>` per corpus, run in parallel, each capped at 900 s. Commit
  `b313047` (hodos, a clean worktree) and the corpora at the commits of `stand/corpora.yml`: jagt, OpenSpec, nita-webapp,
  undatum, each at its repository root. Apple-silicon laptop. No model, no seed: the gate is deterministic, and it
  reported 2 findings, so all 2 were judged, not 30 by seed 7.
- Requirements a corpus (hodos counted by `### Requirement` headings, the others by the REQUIREMENT ids of `stand/corpora`;
  a requirement with no line after its heading is skipped by the gate, so the matched count is approximate):

| corpus | requirements | findings | matched | wall time |
|---|---|---|---|---|
| hodos | 200 | 1 | 199 | 113 s |
| OpenSpec | 354 | 0 | 354 | 690 s |
| nita-webapp | 153 | 1 | 152 | 38 s |
| undatum | 260 | 0 | 260 | 163 s |
| jagt | 642 | timed out | not counted | over 900 s, twice (once in parallel, once alone) |

- Matched share over the four finished corpora: 965 of 967, 99.8 %. Findings judged right: 0 of 2. Both put the context
  sentence first and the SHALL sentence second, and the gate reads only the first sentence; a SHALL sentence following
  context is valid. Reason class: context sentence before the SHALL sentence.
- The matched share is high because the ubiquitous pattern accepts any sentence holding `shall`, `must`, `should` or
  `may`; the lint is near-vacuous, and the 2 findings are false positives.
- Led to: recommendation to the owner, not applied: loosen, do not remove: test the first sentence carrying a modal verb,
  not the first sentence, which turns 0 of 2 right into 0 findings. Precision on 2 findings is 0 of 2, far under the 26 of
  30 bar, but 2 findings cannot settle a removal. jagt's run time is a phase 4 item.

## 2026-12-25 tree-sitter binding on Linux x86-64, under emulation

- Command: `docker run --rm --platform linux/amd64 -v <clean clone> -w /w eclipse-temurin:25-jdk` running
  `./gradlew :adapter:test --tests '*TreeSitterQueriesTest'`, twice; the captures of `twoReadsOfOneFileGiveEqualCaptures`
  and the facts of one Java fixture written to files by a throwaway test edit in the clone, never tracked. Commit
  `e474bbb`, an Apple-silicon laptop emulating amd64, image pulled and run 2026-12-25.
- Both runs passed; the capture files of the two runs and of the same test on macOS aarch64 are byte-equal (`cmp`).
- Gradle's dependency verification refused four BOM `.module` files from the mirror in the container, so both runs used
  `--dependency-verification=lenient`; the four tree-sitter jars are not among the refused artifacts. Cause not
  investigated.
- Led to: the binding stays; no extractor behind a port. One fixture and one query file were captured, so other
  grammars on Linux are unmeasured; the phase 4 CI `native`/Linux job runs the whole suite.

## 2026-12-25 native binary with the four tree-sitter jars

- Command: `GRAALVM_HOME=<GraalVM CE 25.6.5.1> ./gradlew :cli:nativeCompile :cli:nativeSmokeTest`, then the binary and
  the JVM distribution over `examples/org` (`check`, `org generate`). Commit `e474bbb` plus the metadata below, an
  Apple-silicon laptop. Compile and smoke test took about 2 min with the build cache warm.
- First build: red on two metadata misses, each fixed once. A reflection miss in JavaParser (`variables` of
  `VariableDeclarationExpr`), and a resource and JNI miss in tree-sitter-ng (`Can't open lib/aarch64-macos-tree-sitter-java.dylib`).
  Added one `reachability-metadata.json` a library under `META-INF/native-image/`, and the eight records `NativeMetadataTest`
  found unlisted; that test is green.
- After the fix: 130 of 131 smoke tests pass. The one red is a stderr warning, not a miss: the JDK prints four lines
  ("A restricted method in java.lang.foreign.Linker has been called ... --enable-native-access") on the first
  `StandardErrorProbe` downcall.
- `StandardErrorProbe` (FFM downcall to libc `isatty`) needs no metadata: with stderr on a terminal (`script`) the
  output is coloured, with stderr redirected it is plain, and both runs print the warning. HODOS-92's question is
  answered: the probe works; the warning is open.
- Over `examples/org`: `check` and `org generate` give byte-equal output, the same exit codes (1 and 0) and equal
  generated trees, binary against JVM.
- Led to: the binding stays in the native binary, no port. A phase 4 item: silence the restricted-method warning in the
  binary (the JVM script passes the option; a native image has no flag for it, unverified) or replace the probe, then
  the smoke test goes green.

## 2026-12-25 JVM start of the loop verbs, against no bash baseline

- Command: `harness/bin/hodos-loop --tick` and `harness/bin/hodos-loop --may-launch`, 21 calls each with the first
  dropped, wall clock; all 42 exited 0. Commit `fd8e8fb`, an Apple-silicon laptop.
- `--tick`: median 16.46 s, max 18.62 s, n = 20. `--may-launch`: median 1.23 s, max 1.51 s, n = 20.
- Baseline: none. jagt's `jagt-loop` execs a jar verb, not a bash verb, so there is no bash script to compare with.
- Led to: `--tick` is over the 1.5 s line. Note in HODOS-84 with the cheapest fix, a class-data archive for the JVM
  start, built in phase 4; no code in phase 2. `--may-launch` stays in the JVM.

## 2026-12-25 cost of `HostMachine.processes()`

- Command: `HostMachine.processes()` through the production class, from a throwaway main under `local/measure/M5/`,
  21 calls with the first dropped; 20 timed. Commit `fd8e8fb`, an Apple-silicon laptop.
- Median 0.228 s, max 0.292 s, min 0.213 s.
- Led to: under the 1 s line, so `lsof` over all processes stays. No code change.

## 2026-12-25 per-gate time of `hodos check` over hodos and jagt

- Its stand: [`stand/measurements/2026-12-25-per-gate-time/`](../stand/measurements/2026-12-25-per-gate-time/).

- Command: `hodos check . --no-cache` for the full run, and `hodos check <gate> --no-cache .` for each gate, from the
  build of commit `fd8e8fb`. hodos read at `fd8e8fb`; jagt, read-only, at its HEAD `86ca55ac8` (no corpus commit was
  named for it).
- Sample: 5 runs each. `meaning` is not timed: it asks the configured model, so it is not a deterministic gate.
  jagt's `patterns` ran past 600 s in run 1 and was stopped; it was not repeated, so it has no time (n = 0).
- Machine: an Apple-silicon laptop, with other agents' test JVMs running on it during the runs. Times are upper
  bounds for a quiet machine.
- Full run: hodos median 41.9 s, max 76.8 s; jagt median 18.1 s, max 48.3 s. Exit 1 (findings) in all 10 runs.
- Under 2 s median: hodos 2 gates (`supersession`, `drift`); jagt 14 gates.
- Exit 2 in every jagt run for `agents`: "agnix printed no report"; the external tool's output is missing, cause not
  checked. Its time is listed but not a clean gate time.
- Crash in every jagt run for `hidden`: an uncaught `UncheckedIOException` reading a file under `.claude/worktrees`, a
  concurrent agent's copy inside jagt (exit 1). Cause not checked; not fixed here.

| gate | hodos median / max s (n) | jagt median / max s (n) |
|---|---|---|
| patterns | 47.4 / 72.7 (5) | no time (n = 0) |
| reachable | 16.3 / 29.2 (5) | 4.8 / 9.5 (5) |
| size | 13.7 / 20.6 (5) | 4.5 / 21.9 (5) |
| index | 13.6 / 25.4 (5) | 1.9 / 4.6 (5) |
| removed | 11.4 / 28.2 (5) | 3.5 / 17.6 (5) |
| lines | 11.2 / 16.9 (5) | 4.0 / 27.3 (5) |
| duplicates | 11.2 / 27.0 (5) | 3.5 / 8.6 (5) |
| leaks | 11.1 / 26.4 (5) | 1.3 / 2.3 (5) |
| symbols | 11.0 / 15.4 (5) | 3.5 / 6.3 (5) |
| terms | 11.0 / 16.9 (5) | 6.1 / 17.3 (5) |
| rules | 10.7 / 23.6 (5) | 1.6 / 5.5 (5) |
| structure | 10.3 / 20.8 (5) | 3.5 / 6.1 (5) |
| references | 10.1 / 28.5 (5) | 3.9 / 6.9 (5) |
| links | 9.9 / 18.9 (5) | 6.9 / 8.7 (5) |
| shape | 9.9 / 26.4 (5) | 3.7 / 11.5 (5) |
| navigability | 9.5 / 14.8 (5) | 4.5 / 33.2 (5) |
| stamps | 9.5 / 13.8 (5) | 1.2 / 6.7 (5) |
| hidden | 9.3 / 37.2 (5) | 22.1 / 42.2 (5) |
| architecture | 9.1 / 11.8 (5) | 3.5 / 19.5 (5) |
| generated | 9.0 / 11.8 (5) | 3.3 / 20.3 (5) |
| correspondence | 9.0 / 11.3 (5) | 3.2 / 20.8 (5) |
| commands | 8.8 / 16.0 (5) | 1.3 / 2.2 (5) |
| layers | 8.7 / 10.9 (5) | 3.9 / 19.4 (5) |
| evidence | 8.5 / 15.3 (5) | 3.7 / 18.4 (5) |
| markers | 7.0 / 17.0 (5) | 4.0 / 6.4 (5) |
| cycles | 6.5 / 17.5 (5) | 3.2 / 22.6 (5) |
| agents | 2.7 / 6.3 (5) | 17.7 / 34.9 (5) |
| operations | 2.4 / 2.9 (5) | 1.2 / 3.7 (5) |
| states | 2.3 / 2.6 (5) | 1.3 / 2.7 (5) |
| outcomes | 2.3 / 2.6 (5) | 1.4 / 2.7 (5) |
| enums | 2.1 / 3.6 (5) | 1.2 / 4.3 (5) |
| copy | 2.1 / 3.6 (5) | 1.2 / 5.8 (5) |
| fields | 2.0 / 5.2 (5) | 1.3 / 5.0 (5) |
| anchors | 2.0 / 2.9 (5) | 1.3 / 2.2 (5) |
| drift | 1.8 / 3.3 (5) | 1.2 / 6.5 (5) |
| supersession | 1.5 / 3.6 (5) | 1.8 / 5.8 (5) |

- Led to: several gates in both repos are over 2 s median, so the two-second progress floor stays. The gates under
  2 s are named above. Open for the owner: the `patterns` gate over jagt ran past 600 s; `hidden` crashes on jagt's
  agent worktree files.

## 2026-12-25 tree-sitter binding: natives bundled or built by hodos

- Two bindings compared by what Maven Central ships, checked 2026-12-25: `jtreesitter` 0.27.0 (FFM) ships no natives;
  `tree-sitter-ng` (`io.github.bonede`, MIT, JNI) ships them for five platforms (macOS and Linux on x86-64 and
  aarch64, Windows x86-64) in each grammar jar.
- `tree-sitter-ng` 0.26.6 with the Java 0.23.5, PHP 0.24.2 and TypeScript 0.23.2 grammars: four jars of 2.7 MB in all.
  Two reads of one Java fixture gave equal captures on macOS aarch64 (`TreeSitterQueriesTest`); Linux x86-64 is in
  [its section](#2026-12-25-tree-sitter-binding-on-linux-x86-64-under-emulation), the native build in
  [its section](#2026-12-25-native-binary-with-the-four-tree-sitter-jars).
- Led to: `tree-sitter-ng` chosen in HODOS-91 stream 2; both later checks keep it.

## 2026-12-25 drift precision with code compared as the language prints it

- The pair of [drift precision over one change](#2026-12-25-drift-precision-over-one-change), labelled the same:
  `hodos check drift . --since 13bc70f` in a checkout of `e968b02`, by the build of this section's commit, an Apple M4.
- 17 distinct findings, 1 true (the same run key one): precision 0.06, unchanged. The fingerprint left out comments,
  formatting and member order, which dropped one finding.
- Of the 16 false: 14 name a type changed for another requirement, 2 a static set turned into an instance field. The
  specs of that pair name types only, so every anchor fell back to its whole type; no member anchor was measured.
- Seconds: 410 for the first run, 146 for the second, with other builds sharing the machine (12 and 26 % CPU); not
  comparable with the earlier 14.5.
- Led to: drift stays advisory and `drift.gating` unset. The next candidate is hodos's own specs naming the member a
  requirement covers (`Type#member`), measured again over a change after it.

## 2026-12-25 the vague-word ablation on Claude Haiku

- `hodos nav ablate <the 20 hodos cases> --defect vague-word --tree hodos --minutes 40` from a copy of hodos's tree at
  `8871e9c` whose `hodos.yml` names `nav.arms: [flat]`, `nav.seeds: 3` and `claude-cli` with `claude-haiku-5-5`; the
  injection seed 1, a vague word added to a fifth of the requirements; the threshold of
  [`stand/thresholds/vague-word.yml`](../stand/thresholds/vague-word.yml), recall, change −0.05, written before.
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

- Its stand: [`stand/measurements/2026-12-25-mcp-experiments-haiku/`](../stand/measurements/2026-12-25-mcp-experiments-haiku/).

- `hodos nav bench <cases> --tree hodos [--tree jagt] --parallel 4-6` from a copy of hodos's tree at `8871e9c` whose
  `hodos.yml` names the experiment's `nav.arms`, `nav.seeds: 3`, `nav.time-limit: 600`, `nav.price: {input: 0.1,
  output: 0.5}` and `claude-cli` with `claude-haiku-5-5`, Claude Code 2.1.352; jagt at `204f63c`.
- The price is Haiku's list price as the CLI's own `costUSD` gives it (a probe call: 0.10 USD per million input
  tokens, cache writes at twice that, reads at a tenth); hodos prices cache reads as fresh input, so costs are an upper bound.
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
  ([0026](decisions/0026-a-model-answers-through-the-claude-code-cli-at-least-cost.md)); two cases measure no arm.

## 2026-12-25 drift precision over one change

- `hodos check drift . --since HEAD` over hodos at `13bc70f` plus the working tree of the commit adding this section,
  an Apple M4; every finding labelled by hand: does the requirement's text need the change its code took?
- 18 distinct findings, 1 true (the run key gained the earlier commit, its requirement silent): precision 0.06. The
  other 17 name a whole type changed for another requirement or a refactoring that keeps behaviour.
- Seconds: 14.5 with the cache, over 180 with `--no-cache`; `hodos diff HEAD~1` 2.7.
- Cut from the plan's 30 commit pairs over four corpora to this one pair: the precision is already far under decision
  0010's floor of 0.9, so more pairs would not change the decision.
- The `vague-word` ablation did not run here: model runs move to Claude Haiku; `smells` stays unmeasured.
- Led to: drift stays advisory and `drift.gating` unset; a sharper fingerprint (the members a requirement names, not
  the whole type) is the next candidate.

## 2026-12-25 the native binary against the JVM distribution

- `GRAALVM_HOME=<GraalVM CE 25.6.5.1> ./gradlew :cli:nativeCompile :cli:nativeSmokeTest` on `5c688ff` plus this
  section's commit, an Apple M4; the JVM distribution started by `cli/build/install/hodos/bin/hodos` on OpenJDK 25.0.4.
- Start time: `hodos --version`, one warm-up, then the median of 10 runs.

| measure | native | JVM |
|---------|--------|-----|
| build | 4 min 54 s to generate the image (`nativeCompile`, 5 min 35 s in all) | `installDist`, seconds |
| size | 75.9 MiB, one file | 35 MiB of jars, plus a JDK 25 |
| start, `--version` | 31 ms (min 24) | 1154 ms (min 1008) |
| `nativeSmokeTest` | 108 of 108 cases equal the JVM's output and exit code | the reference |

Led to: the binary stays, experimental
([0020](decisions/0020-a-tag-releases-the-distribution-and-native-binaries-on-github.md)); before it, the image was a
shared library (the plugin's default where `java-library` is applied), and JavaParser and Caffeine needed reflection
metadata under `cli/src/main/resources/META-INF/native-image/`.

## 2026-12-25 the MCP surface's experiments on a local model, too small to decide

- Its stand: [`stand/measurements/2026-12-25-mcp-experiments-local-model/`](../stand/measurements/2026-12-25-mcp-experiments-local-model/).

- `hodos nav bench stand/cases --cases <case> --parallel 2` from a copy of hodos's tree at `3ef6596` whose `hodos.yml`
  names the experiment's `nav.arms`, `nav.seeds: 3`, `nav.time-limit: 900` and the model; Qwen3.5-9B at Q4_K_M on a
  local llama-server, two slots shared with other agents' runs, reasoning off, output capped at 4096 tokens by the
  server. Case `hodos-crawler-export` (class single, one gold requirement), hodos's tree alone.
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

- Its stand: [`stand/measurements/2026-12-25-experiment-1-local-pilot/`](../stand/measurements/2026-12-25-experiment-1-local-pilot/).

- `hodos nav bench stand/cases --cases <two hodos cases> --parallel 2` from a copy of hodos's tree whose `nav.arms` are
  `tools` and `tools+prefixed`, three seeds; Qwen3.5-9B at Q4_K_M on a local llama-server, slots shared with other runs;
  the hodos commit is the one adding this section, before it was made.
- 6 of 6 runs of the first case ended as model failures, the server answering "Context size has been exceeded" after one
  to three tool calls; the second case did not start before the pilot was stopped. Every run called a hodos tool, and the
  prefixed arm called `spec_search`: the arms and the wrong-tool count work end to end.
- Led to: none of the six experiments ran; criterion 6 of HODOS-87 stays open, and the names, descriptions and caps keep
  their `(unmeasured)` marks. A rerun needs a model context above the hop limit times the 2000-token verb cap.

## 2026-12-25 the flat index fits its cap by cutting its longest summaries

- Its stand: [`stand/measurements/2026-12-25-flat-index-cap/`](../stand/measurements/2026-12-25-flat-index-cap/).

- `hodos index .` over hodos's own tree, 176 requirements: before at `855112a`, a line the id and the capability-prefixed
  summary at `caps.summary-chars: 185`; after at this section's commit, the prefix dropped and the fair cut of
  [`index`](../openspec/specs/index/spec.md), summaries at the default 200 characters.

| measure | before | after | after, cap 6000 |
|---------|--------|-------|-----------------|
| tokens (cap 8000) | 8000 | 7701 | 5832 |
| summary characters | 21110 | 19916 | 12440 |
| longest summary, characters | 192 | 197 | 78 |
| ids alone, tokens | 2722 | 2722 | 2722 |

- `hodos nav bench` with the `flat` arm alone, before (`855112a`) and after (`5c688ff`), each built with the 4096-token
  output cap of [`nav`](../openspec/specs/nav/spec.md) that this run's commit adds; 6 hodos cases (control-deploy-conflict-status, crawler-export,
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

## 2026-12-25 linters off the test path

- Wall time of `./gradlew :core:test --rerun-tasks -q`, build cache as configured, one run each: before at `0aca460`,
  where every Test task depended on Checkstyle and PMD and was finalized by JaCoCo; after at this section's commit.

| command | before | after |
|---------|--------|-------|
| `:core:test --rerun-tasks -q` | 22 s | 7 s |

- One run each, so the numbers are unmeasured for spread; the gate was not timed, since it runs every task either way.
- Led to: the linters run in `check` only ([the build](../ARCHITECTURE.md#the-build)); an agent's inner loop is a
  module's `test`.

## 2026-12-25 the hidden and agents gates over five OpenSpec corpora

- `hodos check hidden --no-cache <corpus>` and `hodos check agents --no-cache <corpus>` with agnix 0.66.2 on the PATH,
  built from the commit closing HODOS-86's stream 3; the public corpora at the commits of
  [`stand/corpora.yml`](../stand/corpora.yml), jagt's working tree of that day, each its own git repository.

| corpus | `hidden` invisible | `hidden` comment | `agents` gating | `agents` advisory |
|--------|--------------------|------------------|-----------------|-------------------|
| hodos | 0 | 0 | 0 | 0 |
| jagt | 0 | 0 | 1 | 8 |
| OpenSpec | 0 | 2 | 4 | 8 |
| nita-webapp | 0 | 0 | 0 | 0 |
| undatum | 0 | 0 | 0 | 1 |

- The comment lint, judged by Claude: 2 findings, 0 right; both are maintainer notes of several lines that name `you` and
  `agent`. The cue was removed; the same comment then matched `run command`, kept as the one guard of the
  command-execution class, so the lint stays advisory with a sample too thin to set a precision.
- agnix took 3.3 s over jagt's tree, the largest; hodos's own tree reads clean once `.agnix.toml` leaves out the stand
  and the fixtures, which plant the defects agnix reports.
- Led to: the address cue dropped from `Hidden.defaults()`
  ([agent files](research/agent-files.md#what-hodos-takes)); hodos's `hodos.yml` pins agnix and sets `hidden` gating.

## 2026-12-24 the cache: uncached, cold and warm runs

- `hodos check`, `advise` and `index` from `:cli:installDist` of this section's commit, over a copy of hodos's tree and
  of jagt's `openspec/`; processor time (user and system) in seconds, three runs each, the median first and the
  three after it. Cold: `.hodos/cache/` deleted before each run; warm: after a run over the same tree.

| tree | command | uncached | cold | warm |
|------|---------|----------|------|------|
| hodos | check | 15.8 (15.8, 16.4, 15.8) | 17.6 (17.6, 19.0, 17.3) | 3.6 (3.7, 3.6, 3.4) |
| hodos | advise | 16.3 (16.6, 16.3, 16.2) | 17.1 (17.0, 17.1, 19.6) | 3.6 (5.0, 3.6, 3.5) |
| hodos | index | 12.8 (12.8, 12.4, 13.1) | 13.7 (13.7, 13.7, 14.1) | 8.0 (8.2, 8.0, 7.7) |
| jagt | check | 21.1 (22.2, 21.1, 20.4) | 20.9 (20.9, 21.4, 20.0) | 3.4 (3.4, 3.3, 3.4) |
| jagt | advise | 26.7 (27.8, 23.4, 26.7) | 24.0 (22.5, 26.3, 24.0) | 2.8 (3.0, 2.8, 2.7) |
| jagt | index | 11.4 (10.3, 11.4, 12.0) | 11.3 (12.5, 11.3, 11.1) | 11.2 (10.7, 11.2, 11.3) |

- `check` with the run's entry deleted and the declared types kept: 10.3 (10.3, 9.7, 11.0) on hodos, against 17.6
  cold. On jagt 15.7 (19.7, 15.7, 14.7): its tree configures no source root, so no type is kept.
- Two `hodos check` started together over an empty cache, on each tree: both printed the uncached output, and so did
  the warm run after them.
- Led to: both entry kinds stay; the declared types pay on a tree with sources, the whole run on every tree. A cold
  run costs up to 1.8 s more than an uncached one, the hashes and the writes. `index` compiles on every run, so only
  the declared types shorten it.

## 2026-12-24 check and advise over a private custom-format corpus, without a model

- `hodos check` and `hodos advise` over a private custom-format corpus, read by a profile and a baseline kept in a
  git-ignored `local/`; no model called. Totals after this commit's repairs, the count before them in brackets.
- Findings per gate: supersession 1153 (1744), size 1111, references 858, structure 431, symbols 0 (38); every
  other gate 0 or not run for want of its kind.
- Judged sample, 26 findings drawn by seed 7 across the five gates: 21 right (81 %); after the repairs 22 of the 24
  left (92 %). The 2 still wrong cite a superseded decision in a dated record of the answer it gave then.
- Recommendations per kind: qualify-reference 347 (61 of them on an ambiguous mention), split-node 219, typed-field
  51 (509), acceptance-link 3. Judged sample of 14: 11 right; the 3 wrong were typed-field on prose, and a new
  sample of 4 after the repair was right.
- Led to: a governs edge to no glob is no symbols finding; a line citing a decision and its successor is no
  supersession finding; typed-field needs a third ids. No rule needed a fourth hook.

- `hodos profile suggest examples/profiles/custom/fixtures/shop` against
  [`examples/profiles/custom/profile.yml`](../examples/profiles/custom/profile.yml), on the commit adding both.
- 4 of the 14 file, node and mention rules: the part header, the numbered sections, the requirement rows and the
  acceptance rows, these as requirements; the D rows were split from the R rows by prefix.
- Missed: the registry, glossary, manifest and delta files, the capability, decision and term nodes, all 3 mention
  rules, every scope and namespace.
- Led to: nothing; the draft is a start a writer edits, as `hodos profile suggest` says.

## 2026-12-24 the stand's pilot on a local model, blocked

- `./gradlew stand -Pcases=<ten case ids> -Pmodels=<one local model folder>`: 10 cases, 2 arms, 1 seed, 20 runs, on a
  local Qwen3.5-9B at Q4_K_M; the model folder is not tracked; the ten ids and the commit are unknown.
- 0 of 20 runs finished in about 25 minutes: each turn read 8144 prompt tokens at about 190 tokens per second.
- Led to: no tokens, seconds or cost per run; the case counts, the token limit and both spend ceilings stay at their
  unmeasured defaults ([`nav`](../openspec/specs/nav/spec.md)); the pilot runs again as open work.

## 2026-12-24 the stand's generated cases against a second labeller

- 60 `nav` cases under `stand/cases/`, written by one Fable agent from the corpora at the commits of
  [`stand/corpora.yml`](../stand/corpora.yml).
- Every tenth case by file name (6, 10 %) labelled by a fresh Fable agent that saw the task and the corpus, never the gold.
- Agreement: 6 of 6 on whether gold exists (3 controls, 3 with gold); 5 of 6 gold sets equal. The one apart: the
  labeller added a second requirement the generator had marked unsure; it was added to the case.
- Led to: the cases stay `draft`; the sample's size is the plan's minimum, so the agreement is an estimate.

## 2026-12-24 ten thousand mentions read through a profile

- `./gradlew :adapter:mentionBudget` from this section's commit: `TestMentionTreeBuilder`, seed 7, 200 files declaring 2000
  ids and mentioning them 10000 times.
- The figure is the test method's JUnit time, no JaCoCo agent, on one machine. Its load average stood above 100 from
  parallel builds, so each figure is high and noisy.

| `ScopeGraph` lookup | runs | seconds |
|---------------------|------|---------|
| every declaration filtered per lookup, before this commit | 1 | 8.0 |
| one hash access by namespace and name | 4 | 2.6, 3.4, 4.3, 5.0 |

- Led to: the hash lookup, and the budget `mentionBudgetSeconds` in `adapter/build.gradle`, which the old lookup fails;
  unmeasured on an idle machine.

## 2026-12-24 one graph per run, and hodos's own runs taken from the build cache

- `cli/build/install/hodos/bin/hodos <command> .` over hodos, built from `release` before and from this section's commit
  after, run alternately twice; the machine under a load average of 140 to 185 from parallel builds, so only the ratio
  holds. Seconds of wall time.

| command | before, run 1 | after, run 1 | before, run 2 | after, run 2 |
|---------|---------------|--------------|---------------|--------------|
| `check` | 78.2 | 23.4 | 115.9 | 58.2 |
| `index` | 24.8 | 24.7 | 46.7 | 20.9 |
| `advise` | 72.7 | 34.3 | 252.0 | 28.6 |

- `index` built its graph once already; `check` and `advise` built it once per call, 18 times per `check`
  ([caching](research/caching.md)).
- `hodos check --format json` gives byte-equal output, standard error and exit code before and after over hodos,
  jagt's `openspec/` and the 17 trees of `cli/src/test/resources/.stand/`.
- `:cli:checkOwn`, `:cli:indexOwn`, `:cli:adviseOwn` before: 204, 80 and 225 s in a batch gate, as the orchestrator
  profiled it, not rerun here.
- After, under the same load: a cache miss 172 s for `checkOwn` with the build before it, 34 s and 33 s for the others.
- All three `FROM-CACHE` over an unchanged tree in 9 s of build; a planted broken link reruns `checkOwn` and fails it.
- Led to: nothing yet; HODOS-89 caches across runs what the build cache cannot, per file.

## 2026-12-24 hodos advise over hodos and jagt

- `hodos advise <tree>` from this section's commit; jagt's repository at `57d57d90e` on `release`, no `hodos.yml`.

| tree | split-node | flatten-index |
|------|------------|---------------|
| hodos, under its own `hodos.yml` | 0 | 0 |
| jagt's `openspec/` | 4 | 0 |
| jagt's whole repository | 6 | 0 |

- jagt's `split-node`: four requirements past `node-chars` divided at their own sentences, two pages past `page-lines`
  whose parts move to pages of their own; the same counts before and after a page needed two parts apart.
- `flatten-index` gives nothing without an `index` key, so jagt, read with no `hodos.yml`, has no entry page.
- Led to: nothing yet; both kinds stay unmeasured until their `nav` ablation is recorded.

## 2026-12-24 the data hodos's tests arrange inline

- `TestData`, the JavaParser scanner of `TestDataBudgetTest`, its literals counted once by size, at this section's commit:
  593 test methods over every test source set.
- Duplicates: no two test bodies equal but for layout, comments and local names; one parameter row twice, a false
  positive of a multi-line row that the scanner then read as one.

| measure | literals | over 5 | max |
|---------|----------|--------|-----|
| elements of one `List.of`, `Set.of`, `Map.of`, `Map.ofEntries`, `Stream.of`, `Arrays.asList` or array | 1117 | 5 | 11 |
| rows of one `@CsvSource`, `@ValueSource` or `@MethodSource` | 73 | 18 | 80 |
| lines of one text block | 170 | 97 | 45 |

- Read: every literal over 5 elements, every source over 11 rows, every text block over 16 lines; each holds an expected
  value, a schema's every key, or one item per distinct case, so none was shrunk.
- Budgets set from it: 5 elements, the rule's small bound, 5 read rows over it registered; 11 rows, the largest table but
  the one of planted defects; 16 lines, the largest text block but 7 read ones. Sources of 6 to 11 rows and text
  blocks of 6 to 16 lines were sampled, not each read: unverified that every row and line is needed.
- Led to: `TestDataBudgetTest` and its 13 rows of `gradle/test-data.tsv`.

## 2026-12-24 the navigability lint over hodos and jagt

- `hodos check navigability <corpus>`, built from this section's commit; jagt at the commit of
  [`sources.md`](sources.md#corpora), read at its root, with no `hodos.yml` and once with `index: openspec/specs/README.md`.
- hodos under its own `hodos.yml`, the lint set gating: 0 findings. Two were repaired first, each a link text leading to
  two or three files: `research` in the read-first table of `AGENTS.md`, `consistency` in `sources.md`.
- Repaired before the run: fan-out counted every document a folder link or a path in code reaches, 2282 for jagt's
  `AGENTS.md`; it now counts the files and folders an index page's links name.

| jagt, configured | findings | depth | fan-out | link text |
|------------------|----------|-------|---------|-----------|
| no `hodos.yml` | 10 | 0 | 2 | 8 |
| `index` set | 9 | 0 | 1 | 8 |

- Depth is 0 both ways: the profile roots every spec, and jagt's specs index links each spec.
- Fan-out: the specs index links 61 targets and `AGENTS.md` 55, past the default of 50, which is unmeasured.
- Link text: 5 of 8 are `spec`, one text leading to up to 43 specs on one page; none is judged yet.
- Led to: the lint stays advisory by default; HODOS-49's ablation sets each class's threshold and whether it gates.

## 2026-12-24 every gate judged against its spec, usefulness beside it

- The procedure of [the rerun](#2026-12-24-the-check-measurement-rerun-after-the-repairs), every gate, the corpora at
  the commits of [`sources.md`](sources.md#corpora), no `hodos.yml`; hodos under its own `hodos.yml`: 0 findings.
- Built from this section's commit before its last `size` repairs, which the rerun below measures.
- Repaired before the run: a full stop in a code span, a wrapped line opening `word:` and an HTML `<br>`. A link to a
  folder with no `README.md` and a page linked by the site's own URL (key `site-urls`) now reach their pages.

| corpus | findings | size | other gates |
|--------|----------|------|-------------|
| jagt | 104 | 99 | links 5 |
| OpenSpec | 331 | 299 | references 16, lines 12, reachable 3, duplicates 1 |
| nita-webapp | 35 | 29 | reachable 3, structure 2, shape 1 |
| undatum | 37 | 34 | lines 2, links 1 |

- Judged: 30 `size` findings drawn at random (seed 30), every finding of each other gate; 76 in all. Two fresh Fable
  agents labelled them apart, given the findings, the trees and the gate specs. Right means true and reported by the
  gate's spec under the default configuration; useful means the maintainers would change the text.

| gate | judged | right, both | precision | agreement | useful, labeller A / B |
|------|--------|-------------|-----------|-----------|------------------------|
| references | 16 | 16 | 1.00 | 16 of 16 | 16 / 16 |
| lines | 14 | 14 | 1.00 | 14 of 14 | 0 / 0 |
| links | 6 | 6 | 1.00 | 6 of 6 | 6 / 6 |
| reachable | 6 | 6 | 1.00 | 6 of 6 | 5 / 5 |
| structure | 2 | 2 | 1.00 | 2 of 2 | 2 / 2 |
| shape | 1 | 1 | 1.00 | 1 of 1 | 1 / 1 |
| duplicates | 1 | 1 | 1.00 | 1 of 1 | 1 / 0 |
| size | 30 | 29 | 0.97 | 30 of 30 | 9 / 12 |

- Every gate is at 0.9 or over against its spec. The wrong `size` finding was a misread: a full stop before a closing
  bracket kept the sentence open. Its repair, in this section's commit, came after the run; the build before it gives
  the table.
- `size`'s usefulness is 0.30 to 0.40: jagt 8 of 8, OpenSpec 1 to 3 of 19. The rest are working notes, generated skills
  and sentences of 41 to 43 words, true by the spec; their remedy is a tree's `exempt` and budgets, which `advise`
  (HODOS-83) is to suggest. `lines` is 0 useful: test inputs quoting line numbers, which a tree exempts.
- `reachable` on OpenSpec: with `site-urls` naming its GitHub blob URL, `install.md` is no longer reported.
- `size` rerun after its last repairs (a full stop before a closing bracket, `e.g.`, `i.e.`, `etc.`, `cf.` and `vs.`, a
  paragraph opening with a date): jagt 99, OpenSpec 296, nita-webapp 29, undatum 34. On OpenSpec 13 findings went and
  10 came, each the same text cut at its true sentence ends; the new ones are unlabelled.
- A finding at a line nine lines before its sentence was not reproduced: every sentence finding on the four corpora,
  hodos and jagt's root names the line its first word stands on, checked by script. The one start found wrong was a
  wrapped `agents:` line read as a key under an opening date, now repaired.
- Led to: HODOS-82 closes; usefulness drives HODOS-83's `advise`.

## 2026-12-24 structure and reachable after their repairs, labelled twice

- The procedure of [the rerun](#2026-12-24-the-check-measurement-rerun-after-the-repairs), `structure` and `reachable`
  only, built from this section's commit on the same corpus commits; hodos under its own `hodos.yml`: 0 findings.
- Repaired: a column header in another case, prose sections and proposal tables OpenSpec ignores, entry files found by
  name, a symbolic link read twice, site routes, paths and folders written as code, files a program opens
  ([evidence](research/reachability.md)).

| corpus | structure before | structure after | reachable before | reachable after |
|--------|------------------|-----------------|------------------|-----------------|
| jagt | 5 | 0 | 8 | 0 |
| OpenSpec | 5 | 0 | 250 | 3 |
| nita-webapp | 2 | 2 | 6 | 3 |
| undatum | 1 | 0 | 123 | 0 |

- Labelled: every finding of both gates on the build before the last repair (a folder written as code), 28, fewer than
  30 per gate. Two fresh Fable agents labelled them apart, each given the findings, the trees and the gate specs.
  They agreed on 12 of 28 (Cohen's kappa 0.14). 16 were unlinked pages of a notes folder: right for one as worth
  exempting, configuration for the other. The last repair removed those 16 and 4 both called wrong; on the 8 left they
  agree on every label.

| gate | corpus | findings | right, both labellers | precision |
|------|--------|----------|-----------------------|-----------|
| structure | nita-webapp | 2 | 2 | 1.00 |
| reachable | OpenSpec | 3 | 2 | 0.67 |
| reachable | nita-webapp | 3 | 3 | 1.00 |

- jagt and undatum give no finding of either gate; OpenSpec none of `structure`.
- Under 0.9: `reachable` on OpenSpec, 3 findings: the wrong one is a page linked only by the repository's own absolute
  URL, which hodos cannot tell from another site's without knowing that URL.
- Led to: whether a link to a folder without `README.md` reaches what it holds, as a folder written as code now does,
  open in HODOS-82's notes; a Docusaurus sidebar reader stays unmeasured.

## 2026-12-24 links, size and duplicates judged by two labellers

- The procedure of [the rerun](#2026-12-24-the-check-measurement-rerun-after-the-repairs) for `links`, `size` and
  `duplicates` alone, `hodos check <gate> <corpus> --format json`, built from this section's commit, the corpora at the
  commits of [`sources.md`](sources.md#corpora), no `hodos.yml`.

| corpus | links | size | duplicates |
|--------|-------|------|------------|
| jagt | 5 | 100 | 0 |
| OpenSpec | 0 | 295 | 1 |
| nita-webapp | 0 | 29 | 0 |
| undatum | 1 | 34 | 0 |

- Judged: 30 `size` findings drawn from the four corpora pooled, sorted by corpus, path, line and message (seed 30), and
  every finding of `links` and `duplicates`; 37 in all. Two fresh Claude agents labelled them apart, given the findings,
  the trees and the gate specs only. Right means true and a finding the tree's maintainers would act on by changing the
  text.

| gate | right | wrong | precision | agreement | wrong: hodos misreads / default configuration / normal for the format |
|------|-------|-------|-----------|-----------|------------------------------------------------------------------------|
| links | 6 | 0 | 1.00 | 6 of 6 | 0 / 0 / 0 |
| duplicates | 1 | 0 | 1.00 | 1 of 1 | 0 / 0 / 0 |
| size | 13 | 17 | 0.43 | 30 of 30 | 0 / 13 to 17 / 0 to 4 |

- `size` per corpus, right of judged: jagt 8 of 8, nita-webapp 2 of 2, undatum 0 of 2, OpenSpec 3 of 18.
- Every wrong `size` finding is true by the spec, in text both labellers said the tree would exempt: an initiative's
  working notes and roadmap log, skill files a script writes with no `linguist-generated` mark, one-off research
  reports. No default can tell them apart from live pages; a tree's `exempt` can. The two labellers split them
  differently between configuration and format; the verdicts agree on every finding.
- Before the last repair two other labellers judged an earlier sample of the same gates, agreeing on all 37: the same
  precision for `links` and `duplicates`, `size` 14 of 30. Three were misreads, repaired before this run: separator
  marks counted as words, and fields joined by a middle dot read as one sentence.
- Led to: the repairs of HODOS-82's Stream 10d; `size` stays under 0.9 on OpenSpec and undatum, its causes configuration,
  said in HODOS-82's notes.

## 2026-12-24 the check measurement rerun after the repairs

- The procedure of [the first measurement](#2026-12-24-the-first-check-measurement-every-gate-over-five-openspec-corpora),
  built from this section's commit; jagt re-pinned to the newest commit of its `release` branch, the table in
  [`sources.md`](sources.md#corpora). Before the repairs that pin gave 4446 findings.
- hodos under its own `hodos.yml`: 0 findings. The four outside corpora under the default configuration, no `hodos.yml`:

| corpus | findings | in archived changes | on an explicit anchor |
|--------|----------|---------------------|-----------------------|
| jagt | 124 | 0.00 | 0.04 |
| OpenSpec | 758 | 0.00 | 0.02 |
| nita-webapp | 48 | 0.00 | 0.06 |
| undatum | 229 | 0.00 | 0.00 |

- `symbols` gave one notice per corpus in place of findings: none has a source root at `src/main/java`.
- Judged: 30 findings per gate drawn at random (seed 30), every finding of a gate with fewer; 115 in all, labelled by a
  fresh Claude agent given the findings, the trees and the gate specs, not the repairs. Its agreement with a second
  labeller is unmeasured.

| gate | right | wrong | precision | wrong: hodos misreads / default configuration / normal for the format |
|------|-------|-------|-----------|------------------------------------------------------------------------|
| lines | 14 | 0 | 1.00 | 0 / 0 / 0 |
| references | 16 | 0 | 1.00 | 0 / 0 / 0 |
| shape | 1 | 0 | 1.00 | 0 / 0 / 0 |
| size | 22 | 8 | 0.73 | 0 / 6 / 2 |
| links | 6 | 3 | 0.67 | 0 / 3 / 0 |
| duplicates | 1 | 1 | 0.50 | 0 / 0 / 1 |
| reachable | 7 | 23 | 0.23 | 0 / 22 / 1 |
| structure | 2 | 11 | 0.15 | 5 / 0 / 6 |

- The eight misreadings of the first measurement are gone. One is left: a `glossary.md` whose table has lower-case
  `term | definition` headers and no Aliases column is reported field by field.
- Most wrong findings are now configuration: folder-addressed work trees the default roots miss, templates and released
  changelogs a tree would exempt.
- Baselines: `hodos check <corpus> --freeze` per outside corpus, in `docs/measurements/2026-12-24-check/`; jagt's is
  held back, its messages quoting a ticket key.
- Led to: the glossary misreading, structure's format-normal findings and a second labeller, open in HODOS-82's notes.

## 2026-12-24 the first check measurement: every gate over five OpenSpec corpora

- `hodos check <corpus> --format json`, every gate, built from this section's commit; the corpora and their commits are the
  table in [`sources.md`](sources.md#corpora), each read at the repository root.
- hodos under its own `hodos.yml`: 0 findings. The four outside corpora under the default configuration, no `hodos.yml`:

| corpus | findings | in archived changes | on an explicit anchor |
|--------|----------|---------------------|-----------------------|
| jagt | 5320 | 0.84 | 0.45 |
| OpenSpec | 2258 | 0.43 | 0.21 |
| nita-webapp | 751 | 0.58 | 0.32 |
| undatum | 1479 | 0.34 | 0.29 |

- Archived changes are `openspec/changes/archive/`, the paths hodos's own `hodos.yml` exempts. An explicit anchor is a link, a
  mention or a backticked symbol: the findings of `links`, `references` and `symbols`.
- `index`, `terms`, `supersession` and `leaks` gave no finding: no index page, glossary, decision or terms file is configured.
- Judged: 30 findings per gate drawn at random (seed 30) from the four outside corpora, both of `duplicates`; 242 in all,
  judged by Claude against the files, not by the owner. Right means true and worth fixing or exempting in that tree.

| gate | right | wrong | precision | wrong: hodos misreads / default configuration / normal for the format |
|------|-------|-------|-----------|------------------------------------------------------------------------|
| duplicates | 1 | 1 | 0.50 | 0 / 0 / 1 |
| size | 5 | 25 | 0.17 | 3 / 13 / 9 |
| structure | 1 | 29 | 0.03 | 14 / 12 / 3 |
| symbols | 1 | 29 | 0.03 | 6 / 23 / 0 |
| lines | 0 | 30 | 0.00 | 1 / 29 / 0 |
| links | 0 | 30 | 0.00 | 20 / 10 / 0 |
| reachable | 0 | 30 | 0.00 | 1 / 29 / 0 |
| references | 0 | 30 | 0.00 | 28 / 2 / 0 |
| shape | 0 | 30 | 0.00 | 30 / 0 / 0 |

- Every gate is under 0.9. The misreadings, each a repair of HODOS-82 with its regression test:
  - a THEN on the WHEN's bullet is not read;
  - an ADDED delta heading is taken for a reference;
  - a MODIFIED heading is not resolved against its live spec by title;
  - a site-root link (`/x`) is read from the repository root;
  - no rule claims the spec's H1 title;
  - symbols are looked up with no source root present;
  - `Key: value` lines are merged into one sentence;
  - a test input's `line 2` is read as a citation.
- The default configuration: archived changes not exempt, roots naming `README.md` alone where OpenSpec finds specs by folder,
  code sources other than `src/main/java`.
- Led to: the repairs and the defaults above, listed in HODOS-82's notes; baselines are frozen after them.

## 2026-12-23 hodos's own index with postings

- `hodos index .` over hodos's tree on the parent of this section's commit, the built-in profile: `.hodos/index.json` of
  5.65 MB and 74,524 lines; `hodos index` took 12 s of wall time, `hodos search gate` 2.7 s, both on a loaded laptop.
- Led to: nothing yet; the postings' share of the file and a smaller encoding are unmeasured.

## 2026-12-23 test wall time with every infrastructure rule in

- `./gradlew test --rerun-tasks`, concurrency on, 235 tests, on this section's commit: 31 s, 49 s, 26 s.
- Not clean: other projects' Gradle builds ran beside it, load average about 50 to 95 on one laptop.
- Led to: concurrency stays for isolation; its speed is unmeasured until a run on a quiet machine.

## 2026-12-23 a flaky test reproduced within a bound

- `./gradlew :check:reproduce -PtestClass=dev.hodos.check.LinksGateTest -Pruns=3 -PtimeoutSeconds=60` on `eae08b1`:
  3 of 3 runs, 0 failed.
- Led to: `reproduce` kept as the step of [`flaky-tests`](rules/flaky-tests.md); its run count of 50 stays unmeasured.

## 2026-12-23 test wall time before and after concurrent tests

- `./gradlew test --rerun-tasks` before, on `f3710b0`, 182 tests: 17 s, 15 s.
- After, on `951a7ef`, 191 tests, methods and classes concurrent: 27 s, 24 s, 17 s.
- Not clean: both shared the machine with other builds of the same task. No speed-up measured.
- Led to: concurrency kept for isolation, not speed; measured again above.

## 2026-12-23 the gate with PIT on the diff

- `./gradlew gate --rerun-tasks` on a dirty tree touching `build-tools` alone, on `e3dd62d`: 24 s with `pitestDiff`,
  24 s without, one laptop.
- CI-shaped, `CI=true`, merge base with `origin/main` `7816ae8`, every module changed: 45 s, red with 8 survivors in
  code written since `main`.
- Seeded checks: an assertion dropped in `SurvivorsTest` failed the gate naming `Survivors`, line and mutator; a clean
  tree printed that no main line changed; `CI=true ./gradlew :build-tools:pitestDiff` named the merge base.
- Led to: 7 survivors killed by tests and 1 equivalent one removed with its loop bound, before the release pull request.
  CI runner minutes unmeasured.

## 2026-12-23 findings of the testing rule tests

- `./gradlew :cli:test --tests 'dev.hodos.rules.*'` on `96dbf5b`: assertion 0 (PMD's rule already on), constructors 2,
  test methods 0, test names 0, timing 0.
- Led to: the two constructors built before their production caller (`DocumentTreeBuilder`, `ProfileLoader`) exempt by
  name in `ConstructorsTest`, which fails once production calls them.

## 2026-12-23 duplicates and untested classes

- `./gradlew cpdCheck` at 74 tokens on `ebd6eec`: 2 duplicates, one in main (`EdgeKind` and `NodeKind`), one in a test.
- `./gradlew build` with the class branch rule on `ebd6eec`: 0 classes named.
- Led to: `KindNames` for the main duplicate, one parameterized test for the test one; the floor stays 74.
