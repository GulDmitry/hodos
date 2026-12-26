# Measurements: organization stores and facts

[← measurements](../measurements.md)

Sections newest first, under the rules of [measurements](../measurements.md); a new section goes on top.

## 2026-12-26 task success of generated stores over `hodos mcp` against the code alone, on the synthetic organization (M17)

- Its stand: [`stand/measurements/2026-12-26-org-task-success/`](../../stand/measurements/2026-12-26-org-task-success/).
- Command: `run.sh`, then `hodos app-index score results.tsv --ceiling 60000`. Commit `278cfb2`. Model Claude Haiku
  (`claude-haiku-5-5`) through the `claude -p` shape of [0026](../decisions/0026-a-model-answers-through-the-claude-code-cli-at-least-cost.md);
  the runner holds the loop, one tool call a turn, 10 steps and 60000 tokens at most a run for both arms.
- Corpus: the synthetic organization `examples/org`. 5 questions written for it. 3 of them (a database's container, a
  container's framework and language) are answered by the architecture model the stores carry and by no file under `code/`,
  so the sample favours the stores arm by design. 2 are answerable from code. Answers match by substring, in order.
- Arms: `code` (`ls`, `read`, `grep` over `code/`); `stores` (the same tools plus `route`, `search`, `index`, `open`,
  `neighbours` of `hodos mcp` over the generated stores). No seed: the 3 seeds are 3 samples. 30 runs.

| arm | passed | runs | tokens a run | steps a run |
|---|---|---|---|---|
| code | 0.20 | 15 | 9797 | 2.3 |
| stores | 0.47 | 15 | 11816 | 2.6 |

- Difference stores - code: +0.27, clustered error 0.22, 95 % from -0.35 to 0.88 over 5 clusters. A pilot, no verdict under
  the error: the benefit of the generated stores to an agent's task success is unmeasured.
- Per task, passes of 3: O1 0 vs 1, O2 0 vs 1, O3 1 vs 0, O4 2 vs 2, O5 0 vs 3 (code vs stores).
- Led to: `docs/features.md` and [`organization-spec`](../research/organization-spec.md#7-measuring-it) say "unmeasured
  benefit"; `org` stays experimental. Its code is 1.7 KB, so the tasks test a lookup, not a navigation of many repositories.

## 2026-12-26 AppWorld pilot: the app's API docs against hodos's task cards, on Claude Haiku (M8)

- Its stand: [`stand/measurements/2026-12-26-appworld-pilot/`](../../stand/measurements/2026-12-26-appworld-pilot/).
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
  [`agent-packs`](../research/agent-packs.md#the-smallest-experiment); under this error it is not shown to differ.
- Led to: [`agent-packs`](../research/agent-packs.md#what-the-appworld-pilot-leaves-unmeasured) says what stays unmeasured.

## 2026-12-26 the store arms on a private custom-format corpus (S9)

- Its stand: [`stand/measurements/2026-12-26-store-arms-private/`](../../stand/measurements/2026-12-26-store-arms-private/): the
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
  model's relationships. 9 of the first 20 drafts were dropped for a gold that is no node of the generated stores, and
  replaced. 8 more with one business requirement as gold, each task phrased from the drafted requirement.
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

## 2026-12-26 fact precision and recall, client-call false positives, `layers` and `architecture` precision, organization coverage (M11, M12, M22, M23)

- Its stand: [`stand/measurements/2026-12-26-fact-precision-private/`](../../stand/measurements/2026-12-26-fact-precision-private/).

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
  `#message:calls` are marked experimental in [features](../features.md); fixes: constant resolution for route paths and queue
  names, redirect-only routes not a screen, test sources left out of call facts. No query rewritten here. `architecture` and
  `layers` stay advisory: the fixes are to skip a relationship whose source container has no mounted code (15 of 30)
  and to recognise a client by its type (15 of 30); no owner question to set gating. M22 is above its limit, so the rule is
  recognition by type with a synthetic fixture in the shape of a test-source call (HODOS-91 notes). Recall gaps (embedded
  documents, `@Entity(name = ...)`, a variable argument) are three HODOS-91 items with synthetic fixtures. The coverage
  counts are in the [organization research note](../research/organization-spec.md#what-makes-it-not-worth-building).

## 2026-12-26 `hodos org generate`, the gates and `advise` over a private custom-format corpus (M10, M20, M24)

- Its stand: [`stand/measurements/2026-12-26-org-generate-private/`](../../stand/measurements/2026-12-26-org-generate-private/).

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
  (2 advisory). `architecture` 31 (all advisory; relationships whose code side is not mounted), `correspondence` 25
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
  holds 30 enums THEN the generator makes a constant number of query runs. `a route node id carries its line`, synthetic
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
  parse cached per file or a cheaper file filter is the next lever. (2) the business store is 8.5 MB because one list of
  names in other contexts is repeated in 16 pages of 500 KB, 2,889 lines, far over `page-lines` 500 and the fan-out budget,
  with no gate that reports it. (3) `check` 433 s, `advise` 926 s and `index` 449 s over 6,907 nodes and 93,822 edges are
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
- Led to: HODOS-91 notes get three items. No code change here: (1) tree-sitter query is 62.5 % of generate time and parse
  30.1 %, both over the 20 % line, so the query cost per file is the next lever (its cause is unread). (2) 98 `duplicate-id` findings remain, 40 of them `#operation:php`, over several classes still unfixed. (3) no page
  is past `page-lines`, the two largest sit at the limit of 500, and `index` at 624 s is the slowest gate.


### Rerun after f4ab2cd (a class fact is named by its package; shared reads)

- Commit `f4ab2cd`, same config and load caveat, no JFR. `org generate` over all 11 mounts cold: exit 0, 431 s, 123 files,
  976 KB, 1 `unparsed-source` notice. `check` exit 1, 426 s, 2,083 findings; `index` 428 s. Duplicate ids: 28 (before: 98):
  21 `#operation:php`, 5 `#operation:spring`, 2 `#screen:angular`. By gate: `operations` 1,622, `size` 213, `lines` 61,
  `cycles` 57, `index` 43, `architecture` 31, `structure` 28, `correspondence` 16, `enums` 12.
- Led to: the duplicate-id count fell by 70; the 28 left are two kinds of route and one of screen; times are within the
  spread of the runs above.

## 2026-12-26 `hodos org draft` quality on Haiku over the synthetic organization

- Its stand: [`stand/measurements/2026-12-26-org-draft-haiku/`](../../stand/measurements/2026-12-26-org-draft-haiku/).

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
