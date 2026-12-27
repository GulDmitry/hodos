# A test stand with real models

Research checked 2026-12-23. Question: what does jagt do for testing that hodos lacks or does worse, above all its stand
where real models run, and what does hodos take from it.

- "confirmed" = read in jagt's tracked files at `ef13d91ba`, a commit on no remote on the check date, or on the primary page named.
- "local" = read in a file jagt keeps out of git: not checkable from its public tree.
- "unverified" = not confirmed on a primary page.

## What jagt runs

| Practice | Where in jagt | Status |
|---|---|---|
| Three model suites beside the hermetic `test`: `promptEval` (one operator phrasing per row), `roleEval` (a role's brief on known-answer cases), `docsEval` (the lightest model finds the document a task needs) | `docs/rules/testing.md`, `docs/rules/testing-suites.md` | confirmed |
| A case is a data file, never code: 15 in `docs/eval/`, 120 under `roles/*/eval/`, about 100 in the real-work corpus | `docs/eval/*.yml`, `roles/*/eval/*.yml`, `orchestrator-backend/stand/src/main/resources/realwork/corpus.md` | confirmed |
| A docs case holds `case`, `row`, `task`, `opens`: one typical task per row of the `AGENTS.md` read-first table, the files it must open | `docs/eval/` | confirmed |
| An acceptance case holds a ticket with criteria by id, a fixture environment and `expect.rows` (`met`, `not-met`, `unprovable` per criterion), the report kind and the ending | `roles/acceptance/eval/` | confirmed |
| A review case holds a baseline tree, a change with its tests, the expected verdict and the names the verdict must cite | `roles/master/eval/` | confirmed |
| A real-work case holds how the ticket arrives, `must` (the reaction owed), `end` (the end state) and `spec` (the requirement owing it) or `gap` (what no requirement says yet) | `realwork/corpus.md`, decision 0299 | confirmed |
| Fixtures are generated-style example projects with a numbered spec, a contract, planted defects listed in a table, and environment switches for a flaky, dying or hanging pipeline | `realwork/README.md`, `realwork/shelf-api/SPEC.md` | confirmed |
| Rule tests hold the cases, with no model: every read-first row has exactly one case, a case opens only files its row links, a task names no file it expects to be opened | `DocsCasesTest` | confirmed |
| A case passes on a majority of runs (3 runs, 2 passes), stops once decided, reports every failed run's message | decision 0069, `EvalQuorum`, spec `judgement-resilience` | confirmed |
| Scores are counts, not a judge's opinion: correct rows, false met, false not-met, report and ending matched, names cited | `AcceptanceScore` | confirmed |
| Bars are written as estimates: false met 0 per case, false not-met at most 5%, accuracy at least 90% | `docs/rules/testing.md` | confirmed |
| A judge has known-bad rounds it must refuse, and a clean diff it must not flag | spec `judgement-resilience`, `docs/rules/testing-suites.md` | confirmed |
| Each case run appends one line: time, suite, case, passed, runs, model, hash of the brief, seconds, cost when known, stalls; the file rolls at 1 MB | `EvalStats` | confirmed |
| A reader with no answer in ten minutes is a stall: it counts as a miss and ends the case, never retried | `DocsReader`, `EvalQuorum` | confirmed |
| Every headless call has a spend ceiling: the largest measured call times three | decision 0048 | confirmed |
| A live run is recorded and replays with no model; an unanswered turn is a divergence that names the step | decisions 0078, 0083 | confirmed |
| A dry run of one case with a scripted session proves the runner and the fixtures: the only part a gate holds | decision 0299 | confirmed |
| Model suites never run in `test` or in CI per push: weekly, before a release, and on a change to the prompt, a case or the model | `docs/rules/testing-suites.md`, decision 0269 | confirmed |
| An investigation states its expected length before it starts; a hang guard stops a run at three times its ceiling | decision 0139 | confirmed |
| A rule of a brief stays only if cutting it loses more than it costs: each rule cut in turn, cases held and cost per cut in one table | decision 0124 | confirmed |
| A finding becomes a seeded case one layer down: a model run's finding an end-to-end row, that row's a deterministic schedule | decisions 0269, 0315 | confirmed |
| A seeded simulation prints its seed and steps on a failure, and the pair replays it | decision 0315, spec `engineering` | confirmed |
| A new test's run is predicted first: a surprise is understood, never retried | `docs/rules/testing.md` | confirmed |
| A CI red after a local green is a row in a divergence register, fixed in the local run | `docs/divergences.md`, decision 0233 | confirmed |
| Each suite has a soft time ceiling, its seconds, load and power state kept per run, a slowdown judged against the median of fresh runs | decision 0139 | confirmed |
| Mutants on the diff end every test run; survivors are listed and judged by the writer, never stored; no CI job runs them | decisions 0125, 0151 | confirmed |
| A swap of a check for another tool keeps parity: the same seeded breakage turns both red before the old one goes | jagt's backlog draft on running its spec checks through hodos | confirmed |

## What jagt measured

| Finding | Status |
|---|---|
| Docs navigation, lightest model, 15 cases x 3 runs: 38 of 45 runs, then 33 of 45 on the same documents; one case went 3 of 3 to 0 of 3 with nothing changed | local, 2026-12-05 |
| Its conclusion there: the model follows the read-first order in about 75 to 85% of runs, so a 2-of-3 gate per case flips by chance | local, 2026-12-05 |
| The same suite later: the named document read in 54% of 48 runs, against 9 of 10 before | local, 2026-12-13 |
| A free hosted model held 13 of 15 prompt rows and 8 of 8 session cases: good as a first pass, not as a gate | local, 2026-12-04 |
| A review eval hit its 30 minute hang guard and wrote no result | local, 2026-12-03 |
| Cutting one judging rule saved about 0.003 USD a case | confirmed, decision 0124 |

## External pages

| Source | Finding | Status |
|---|---|---|
| Anthropic, "Demystifying evals for AI agents", published 2026-01-09; not cited by jagt | Deterministic graders where possible; several trials per task; a reference solution proves a task solvable. Cases where the behaviour must not occur; each trial from a clean environment; 20 to 50 tasks from real failures is a start; read the transcripts | primary, read 2026-12-23 |
| Claude Code CLI reference, `--max-budget-usd` (jagt decision 0048) | Stops a print-mode run once estimated spend reaches the amount; the estimate is client-side and spend can pass the cap | primary, read 2026-12-23 |
| arcmutate git integration (jagt decision 0125) | Analysing only code changed between two git refs needs a licence | primary, read 2026-12-23 |
| arcmutate history plugin (jagt decision 0139) | Incremental analysis is paid | confirmed: `+arcmutate_history` needs a licence, docs.arcmutate.com, 2026-12-25 |
| GitHub Actions `schedule` event (jagt `docs/rules/testing-suites.md`) | A scheduled run can be delayed under load or dropped, and runs the default branch's latest commit | primary, read 2026-12-23 |
| arXiv 2411.00640, the source of [`retrieval`](retrieval.md#hodos-nav-evaluation)'s variance rule | Abstract: formulas for analysing eval data, differences between two models and planning an experiment; the clustered standard error is in the body | primary abstract; body unread |

## What hodos already holds, as well or better

- Mutants: hodos fails `gate` on a survivor, keeps equivalents with a reason, runs the whole set nightly; jagt lists and judges by hand.
- Flaky tests: hodos has a bounded reproduction and a register ([`flaky-tests`](../rules/flaky-tests.md)); jagt's testing rule
  says only to fix a flake when first seen, and no register file was found in its tracked tree.
- Scoring with no judge, control cases, limits with a named ending, seeds, paired differences, stored transcripts, a private
  corpus on a local model: the [`nav`](../../openspec/specs/nav/spec.md) spec.
- Fix trailers, a repeated defect class closed by structure, dated measurements with what each led to.

## What hodos adopts

| # | Practice | Change in hodos |
|---|---|---|
| 1 | A case names the requirement that owes it, or a gap | a `nav` case gains `owes` or `gap`; a case with neither fails the run |
| 2 | Case-holding rule tests, no model | in `gate`: gold resolves, a task holds no title or id of its gold, one case per read-first row of `AGENTS.md`, every corpus has controls |
| 3 | Read-first cases | one case per row of the `AGENTS.md` read-first table: the model names the requirements of the page the row links |
| 4 | Known-answer classes, balanced | each corpus holds single-requirement, multi-requirement, near-duplicate distractor, no-gold and wrong-repository cases |
| 5 | A reference solution per case | the oracle arm scores recall 1 and precision 1 on a case before any model runs it; a case that does not is refused |
| 6 | A model-free twin | a stored transcript replays through the runner and gives the same score; this replay and the oracle run are the stand's part of `gate` |
| 7 | One line per run | a git-ignored log: time, case, arm, model, prompt hash, seed, ending, seconds, tokens, cost or `unknown`, stalls; only totals reach [`measurements`](../measurements.md) |
| 8 | A spend ceiling | per call and per run, in the configuration: three times the largest measured, unmeasured until the pilot; an unknown price is `unknown`, never zero |
| 9 | A stall is an ending | a run past its time limit ends as `stalled`, scored as a miss, never retried; the clock comes through a port |
| 10 | A declared length | a real-model run states its expected minutes before it starts and stops at three times that |
| 11 | Real models never gate a commit | the stand runs by name: at a refresh, before a release, and on a change to the `nav` prompt, a tool's description, a case or a model |
| 12 | A lint pays for itself | `nav ablate` reports cost beside the paired change; a bar is marked an estimate until a run sets it |
| 13 | A finding goes one layer down | a stand miss becomes a deterministic fixture or a new case, in the commit that fixes it |
| 14 | Planted-defect fixtures | generated synthetic spec trees: one clean, one per defect class with its plant listed; each `check` gate is pinned on its pair, and the pair is jagt's parity proof |
| 15 | A predicted run | [`testing`](../rules/testing.md) gains: a new test's result is predicted before its first run |
| 16 | Gold in a fixed order | `hodos nav draft <cases> --tree <corpus>` writes the cases first; a model labels only the tasks no archive gives; the second labeller stays |

## What hodos rejects

| Practice | Why |
|---|---|
| A 2-of-3 majority as the pass of a case | jagt's own runs flip by chance; `nav` reports means and paired differences over three seeds or more |
| A model that judges or watches a run | `nav` scores identifiers; a judge needs calibration against people (Anthropic) |
| A vendor CLI subprocess as the runner | a model is called through hodos's port, its driver chosen by configuration ([0004](../decisions/0004-model-calls-go-through-a-port.md)) |
| The container, cluster and terminal stand, and the recorded session flow | hodos is a command over files: it has no server, session or host to prove |
| Soft suite ceilings and a per-suite time log | `gate` runs in under a minute ([`measurements`](../measurements.md)); reopen when it passes ten |
| A CI divergence register | `gate` is one command locally and in CI and no divergence has happened; reopen at the first |
| Survivors judged by hand and unstored; a flake fixed with no bounded reproduction | hodos's gate and register are stricter |
| The fitness-function file | already decided: reopen when the library is published |
| A free hosted model as first pass on every corpus | a private corpus goes to a local model only; on public corpora the local model runs first |

Open: the grain of a read-first case's gold (a page's requirements or the page); how many cases give a usable clustered error
with five repositories (unmeasured); the tokens and cost of one run (unmeasured, the pilot sets both). Also open: whether
generated cases bias towards the generator's wording, measured as the gap between generated cases and cases drafted from
archived changes.
