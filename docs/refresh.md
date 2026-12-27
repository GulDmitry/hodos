# Refresh

[← AGENTS.md](../AGENTS.md)

The periodic check of hodos against the world and against itself: once a month, and before every release.
The gates run in order; each ends with one line: what it found, or nothing found.

- **A red gate or a defect is fixed inside the refresh**; the refresh closes with `./gradlew gate --rerun-tasks -PnoCache`
  green: `-PnoCache` runs hodos over its own tree with no cache entry read or written.
- **An idea, a missing capability or a design change is never built inside it**: it becomes what its gate's last column names.
- **Every finding carries its date**; every number goes to [`measurements.md`](measurements.md) with what it led to.
- **A claim from a source is read on its primary page**, or written down as unverified ([`research`](research/README.md)).
- A row of [`sources.md`](sources.md) gets its new **seen** and **checked** values in the gate that read it.

| # | gate | command or query | a finding becomes |
|---|------|------------------|-------------------|
| 0 | quality baseline | the gate inventory, [The build](../ARCHITECTURE.md#the-build) and each gate of [`check`](../openspec/specs/check/spec.md), read against each row of [Quality standards](sources.md#quality-standards) for what changed since its **checked** date | a requirement hodos misses or a gate not wired: open work naming the standard's clause; one hodos should not meet: a line in its row saying why |
| 1 | releases of peers and upstream | each row of [Peers and upstream](sources.md#peers-and-upstream): `gh api repos/<repo>/releases/latest --jq .tag_name` against **seen**, then the release notes since | open work for a format change a reader must follow; a research note line for a new capability |
| 2 | upstream requests | `gh api repos/Fission-AI/OpenSpec/pulls/<n> --jq '.state, .merged'` and `gh api repos/Fission-AI/OpenSpec/issues/<n> --jq .state` for each numbered row | a state change reopens the decision the row names: a new decision record |
| 3 | new papers | each query of [arXiv queries](sources.md#arxiv-queries), newest first, back to the row's **checked** date; the [venues](sources.md#venues) whose proceedings appeared since | a row in the note the query feeds, with its status; a paper that contradicts a decision: open work naming the decision |
| 4 | cited papers | the `id_list` call of [Papers the design cites](sources.md#papers-the-design-cites): a version above **version seen**, a withdrawal, a published venue | the citing note corrected in the refresh; a changed figure a decision rests on: a decision record |
| 5 | peers by capability | one table, a capability of hodos per row (each gate of [`check`](../openspec/specs/check/spec.md), each verb of [`index`](../openspec/specs/index/spec.md), `nav`, `advise`), a peer per column: has it, how, measured or claimed. Then [`peer-features`](research/peer-features.md) re-run: each tool it names, for what it added since the note's date. Then `gh search repos --sort stars` per heading of the note, `created:>=` the last refresh, for a new tool | a capability a peer has and hodos lacks: open work with its evidence; one hodos should not have: a research note line saying why; a new feature or tool: a dated row in the note |
| 6 | dependency bumps | each version in `gradle/libs.versions.toml`, the workflows' actions and the npm pins against its latest release; for each bump, the steps [The build](../ARCHITECTURE.md#the-build) names after a dependency change | merged when the gate is green; a major version that changes behaviour: open work |
| 7 | technologies | each row of [Technologies](sources.md#technologies): the version in its home file against the row; a tool no build file uses; two tools for one job | the row corrected; an unused or duplicate tool removed in the refresh |
| 8 | security | open alerts: `gh api repos/{owner}/{repo}/code-scanning/alerts`, `.../dependabot/alerts`, `.../secret-scanning/alerts`, each with `-f state=open`; the result of the last `scorecard` run | an alert fixed in the refresh; a Scorecard check under its maximum: open work, or a line in the entry saying why it stays |
| 9 | the `nav` benchmark | `./gradlew stand -Pminutes=<m> -Pmodels=<folders> -Ptrees=<corpora>` over the corpora of its last run, same models, same seeds; the paired difference to the last entry of [`measurements.md`](measurements.md), with its error ([`retrieval`](research/retrieval.md#hodos-nav-evaluation)) | a fall past the error: open work naming the commit range; a rise: the entry alone. Skipped, and said so, until `nav` is built |
| 10 | mutation survivors | `./gradlew pitestDiff -PpitestBase=origin/main`; the nightly whole-module report is read, never swept ([0030](decisions/0030-mutants-are-judged-on-changed-lines-only.md)) | a survivor on a changed line that carries a business case: the missing test, written in the refresh; an equivalent mutant: nothing |
| 11 | hodos over hodos | `./gradlew gate --rerun-tasks -PnoCache`; every built `hodos check` gate over the whole tree, `docs/` and `.github/` included | a true finding fixed in the refresh; a false one: a regression test and a fix of the gate |
| 12 | budgets | the `check` spec's size rules over every tracked text; `gradle/linters.tsv`, `gradle/mutants.tsv`, `gradle/flaky-tests.tsv` and `build-logic/accepted-warnings.txt` row by row: does its reason still hold | a text past its budget compressed in the refresh; a row whose reason ended removed, its rule turned on |
| 13 | unverified claims | `grep -rnE 'unverified\|snippet\|unmeasured\|unchecked' docs/` | each read on its primary page: confirmed, corrected, or left with the date it was last tried |
| 14 | garbage | branches merged into `main`; archived changes still under `openspec/changes/`; closed work still listed as open; a source nothing cites for two refreshes; a workflow that never ran | removed in the refresh |
| 15 | architecture review | a fresh read-only reviewer, the strongest model at hand, reads the tree as one design. It looks for a practice applied in part, two ideas doing one job, and features that fold into one. It looks for a decision against a decision, a spec against the code, a rule against a rule, and one fact in two places. It looks for own code a widely used library covers, a module or ring doing two jobs, and a vendor or format named outside `adapter`. It looks for an indirection used once and an exemption naming no reason. Thin places come from `git log --since=<last refresh> --format='%(trailers:key=Class,key=Uncaught,key=Prevents)'` | a defect fixed in the refresh; a fold, a library swap or a structure that holds a thin place by construction: open work; a `Class` or `Uncaught` layer leading two refreshes running: open work for that layer |
| 16 | performance | `./gradlew gate --rerun-tasks -PnoCache` wall time, and `hodos check` and `hodos index` over the largest row of [Corpora](sources.md#corpora), three runs each, against the last entry of [`measurements.md`](measurements.md). Token spend is `nav`'s tokens per answer, read in gate 9: hodos runs no agent sessions of its own | a slowdown past the spread of the runs: open work naming the commit range; a cut found: open work carrying its before time |
| 17 | improvements | one research-grade model, plan only, reads the whole tree against [`AGENTS.md`](../AGENTS.md) "First priority", [`ARCHITECTURE.md`](../ARCHITECTURE.md), the [specs](../openspec/specs/README.md) and [`measurements.md`](measurements.md). It proposes refactors, an architecture where one pays, standards hodos misses, features inside the specs' scope, each with its why, the rule or standard it serves and a cost marked an estimate | each open work or a research note line; one against "First priority" dropped, named in the closing entry; never code in the refresh |

## Closing

- 18 gate lines exist before the entry: gates 0 to 17, one file `local/refresh/<NN>.md` each, written in the main
  checkout and never in a stream's worktree, which is removed with the stream. Fewer than 18 files stop the closing.
- One entry in [`measurements.md`](measurements.md): the date, each gate's line, what each finding became.
- `./gradlew gate --rerun-tasks -PnoCache` exits 0.
- The work is one commit on `release`.
