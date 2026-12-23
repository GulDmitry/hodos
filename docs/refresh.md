# Refresh

[← AGENTS.md](../AGENTS.md)

The periodic check of hodos against the world and against itself: once a month, and before every release.
The gates run in order; each ends with one line: what it found, or nothing found.

- **A red gate or a defect is fixed inside the refresh**; the refresh closes with `./gradlew gate --rerun-tasks` green.
- **An idea, a missing capability or a design change is never built inside it**: it becomes what its gate's last column names.
- **Every finding carries its date**; every number goes to [`measurements.md`](measurements.md) with what it led to.
- **A claim from a source is read on its primary page**, or written down as unverified ([`research`](research/README.md)).
- A row of [`sources.md`](sources.md) gets its new **seen** and **checked** values in the gate that read it.

| # | gate | command or query | a finding becomes |
|---|------|------------------|-------------------|
| 1 | releases of peers and upstream | each row of [Peers and upstream](sources.md#peers-and-upstream): `gh api repos/<repo>/releases/latest --jq .tag_name` against **seen**, then the release notes since | a backlog task for a format change a reader must follow; a research note line for a new capability |
| 2 | upstream requests | `gh api repos/Fission-AI/OpenSpec/pulls/<n> --jq '.state, .merged'` and `gh api repos/Fission-AI/OpenSpec/issues/<n> --jq .state` for each numbered row | a state change reopens the decision the row names: a new decision record |
| 3 | new papers | each query of [arXiv queries](sources.md#arxiv-queries), newest first, back to the row's **checked** date; the [venues](sources.md#venues) whose proceedings appeared since | a row in the note the query feeds, with its status; a paper that contradicts a decision: a backlog task naming the decision |
| 4 | cited papers | the `id_list` call of [Papers the design cites](sources.md#papers-the-design-cites): a version above **version seen**, a withdrawal, a published venue | the citing note corrected in the refresh; a changed figure a decision rests on: a decision record |
| 5 | peers by capability | one table, a capability of hodos per row (each gate of [`check`](../openspec/specs/check/spec.md), each verb of [`index`](../openspec/specs/index/spec.md), `nav`, `advise`), a peer per column: has it, how, measured or claimed | a capability a peer has and hodos lacks: a backlog task with its evidence; one hodos should not have: a research note line saying why |
| 6 | dependency bumps | the open Renovate requests; for each, the steps [The build](../ARCHITECTURE.md#the-build) names after a dependency change | merged when the gate is green; a major version that changes behaviour: a backlog task |
| 7 | technologies | each row of [Technologies](sources.md#technologies): the version in its home file against the row; a tool no build file uses; two tools for one job | the row corrected; an unused or duplicate tool removed in the refresh |
| 8 | security | open alerts: `gh api repos/{owner}/{repo}/code-scanning/alerts`, `.../dependabot/alerts`, `.../secret-scanning/alerts`, each with `-f state=open`; the result of the last `scorecard` run | an alert fixed in the refresh; a Scorecard check under its maximum: a backlog task, or a line in the entry saying why it stays |
| 9 | the `nav` benchmark | `hodos nav` over the corpora of its last run, same models, same seeds; the paired difference to the last entry of [`measurements.md`](measurements.md), with its error ([`retrieval`](research/retrieval.md#hodos-nav-evaluation)) | a fall past the error: a backlog task naming the commit range; a rise: the entry alone. Skipped, and said so, until `nav` is built |
| 10 | mutation survivors | `./gradlew pitest -PpitestBase=HEAD` on a clean checkout, or the reports of the last green `nightly` run | a survivor on a line that carries a business case: the missing test, written in the refresh; an equivalent mutant: nothing |
| 11 | hodos over hodos | `./gradlew gate --rerun-tasks`; every built `hodos check` gate over the whole tree, `docs/` and `.github/` included | a true finding fixed in the refresh; a false one: a regression test and a fix of the gate |
| 12 | budgets | the `check` spec's size rules over every tracked text; `gradle/linters.tsv`, `gradle/mutants.tsv`, `gradle/flaky-tests.tsv` and `build-logic/accepted-warnings.txt` row by row: does its reason still hold | a text past its budget compressed in the refresh; a row whose reason ended removed, its rule turned on |
| 13 | unverified claims | `grep -rnE 'unverified\|snippet\|unmeasured\|unchecked' docs/` | each read on its primary page: confirmed, corrected, or left with the date it was last tried |
| 14 | garbage | branches merged into `main`; archived changes still under `openspec/changes/`; closed tasks still open in the backlog; a source nothing cites for two refreshes; a workflow that never ran | removed in the refresh |

## Closing

- One entry in [`measurements.md`](measurements.md): the date, each gate's line, what each finding became.
- `./gradlew gate --rerun-tasks` exits 0.
- The work is one commit on `release`.
