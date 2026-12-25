---
id: HODOS-88
title: 'Last: the refresh, then the first minor release'
status: To Do
assignee: []
created_date: '2026-12-24T09:38:00Z'
updated_date: '2026-12-25T10:24:00Z'
labels:
  - release
dependencies:
  - HODOS-90
priority: low
ordinal: 900
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: before the first release, hodos is read against the world and itself once, by its own procedure.
What: the refresh of docs/refresh.md, every gate in order (quality baseline, architecture review, peers and ideas, improvements included); every red and defect fixed inside it, every idea a task placed before this one or dropped with its why; then the first minor release 0.1.0: version, changelog, the native image and the distribution built and verified, the tag and the GitHub release prepared.
Decided: this task runs after every other task. The owner ordered the release; the push of the tag and the publication of the GitHub release are still confirmed with the owner at that moment, as every push is.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 The refresh entry in docs/measurements.md names each gate's line and what each finding became; ./gradlew gate --rerun-tasks exits 0
- [ ] #2 Version 0.1.0 builds its distribution and native image, and both run hodos --version and hodos check over hodos's own tree with exit 0
- [ ] #3 The tag v0.1.0 and its GitHub release with its assets exist, published after the owner's confirmation
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 Behaviour change: openspec change validated --strict, archived in the task's commit; a built requirement names its code anchor
- [ ] #2 ./gradlew gate exits 0, run for real: a cached green is not a run
- [ ] #3 Every acceptance criterion is a test named as its case; ./gradlew pitest survivors on the changed lines killed or their reason said
- [ ] #4 Bug: regression test verified red, Case trailer
- [ ] #5 Decision record for an architectural decision; README and ARCHITECTURE.md state updated for a new capability
- [ ] #6 One review pass over what this task touched
- [ ] #7 git diff --cached names no user, employer, ticket, machine or home path
- [ ] #8 One commit; every branch, log and temporary file this task created removed
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Four streams, three commits, 19 steps. HODOS-88 names no parts: its streams are the gates of `docs/refresh.md` grouped by
the files they write, then the release. Streams 1, 2 and 3 are cut from `release` once HODOS-83 to 87 and 89 have landed
and run in parallel worktrees; they merge in the order 1, 2 (stream 3 writes no tracked file). Steps 11 to 13 run on the
merged `release` and close the refresh as commit 1. Stream 4 is the release, commit 2, and after the owner's publication
commit 3. A gate's line and its findings go to `local/refresh/<gate>.md` (git-ignored) until step 13 writes the one entry
in `docs/measurements.md`. `./gradlew gate --rerun-tasks` runs three times in the whole task (steps 12, 13, 16), never per
step; a step's check is the command it names.

Stream 1: the world, gates 0 to 5 and 13 (`docs/sources.md`, `docs/research/`, `docs/decisions/`). Steps 1-5.
Stream 2: hodos over itself, gates 6, 7, 8, 10, 11, 12, 14 (build files, `gradle/*.tsv`, `build-logic/accepted-warnings.txt`,
sources, tests, specs, `backlog/`, `openspec/changes/`). Steps 6-8.
Stream 3: the two reviews, gates 15 and 17, read-only (`local/refresh/` alone). Steps 9-10.
On the merged `release`: the verdicts, gates 9 and 16, the closing. Steps 11-13.
Stream 4: the release 0.1.0 (`gradle.properties`, `CHANGELOG.md`, `.github/workflows/release.yml`, `cli/build.gradle`,
`cli/src/test/`, `README.md`, `SECURITY.md`, `CONTRIBUTING.md`, `ARCHITECTURE.md`). Steps 14-19.

Stream 1

1. Gate 0, quality baseline. Files: `docs/sources.md` (Quality standards: each row's **checked**, a why-line for a clause
   hodos should not meet), `local/refresh/00.md`. Reads the gate inventory, The build and each gate of `check` against
   ISO/IEC 25010, Scorecard's checks, SLSA build track and clig.dev for what changed since **checked**; a missed clause is a
   finding for step 11, never code. Test first: none, the step changes no behaviour. Check: `./gradlew :cli:checkOwn`
2. Gates 1 and 2, releases and upstream requests. Files: `docs/sources.md` (Peers and upstream: **seen**, **checked**),
   `docs/research/` (a line per new capability), a new record in `docs/decisions/` with its README row only where a request
   changed state, `local/refresh/01.md`, `02.md`. Commands as the gates' rows name them. Check: `./gradlew :cli:checkOwn`
3. Gates 3 and 4, new and cited papers. Files: `docs/sources.md` (arXiv queries, Venues, Papers the design cites), the
   note each query feeds, the citing note corrected for a new version or a withdrawal, `local/refresh/03.md`, `04.md`.
   Every claim read on its primary page or marked unverified with today's date. Check: `./gradlew :cli:checkOwn`
4. Gate 5, peers by capability. Files: `docs/research/peer-features.md` (the capability-by-peer table: each `check` gate,
   each `index` verb, `nav`, `advise`, `proof`, the MCP tools; has it, how, measured or claimed; a dated row per new feature
   or tool from the `gh search repos --sort stars` pass), `local/refresh/05.md`. Check: `./gradlew :cli:checkOwn`
5. Gate 13, unverified claims. Files: every note under `docs/` the grep of the gate names, each claim confirmed, corrected,
   or left with the date it was last tried; `local/refresh/13.md`. Last step of the stream: its openspec-free diff is
   reviewed once and merged. Check: `./gradlew :cli:checkOwn openspecValidate`

Stream 2

6. Gates 6, 7 and 8: dependency bumps, technologies, security. Files: `gradle/libs.versions.toml`, the lockfiles,
   `gradle/verification-metadata.xml`, `build-logic/allowed-licences.txt` (only for a merged bump, by the steps The build
   names), an unused or duplicate tool removed from its build file, an open alert fixed in its source with its regression
   test; the corrected Technologies rows are written to `local/refresh/07.md` for step 13, since stream 1 owns
   `docs/sources.md`; `local/refresh/06.md`, `08.md`. Test first, only for an alert in hodos's own code: named as its case,
   verified red by reverting the fix. Check: `./gradlew gate`
7. Gate 10, mutation survivors. Files: the test class of each survivor on a line that carries a business case, the
   missing test named as the scenario's WHEN and THEN; `gradle/mutants.tsv` only for an equivalent mutant with its reason;
   `local/refresh/10.md`. Command: `./gradlew pitest -PpitestBase=HEAD` on the clean worktree. Check: the same command,
   no survivor left unexplained.
8. Gates 11, 12 and 14: hodos over hodos, budgets, garbage. Files: every spec, doc, backlog file or workflow a true
   finding names; for a false finding the gate's class and its regression test (`<what the tree holds>IsNoFinding`
   style, verified red); a text past its size budget compressed; each row of `gradle/linters.tsv`, `gradle/mutants.tsv`,
   `gradle/flaky-tests.tsv` and `build-logic/accepted-warnings.txt` whose reason ended removed and its rule turned on;
   merged branches, archived changes still under `openspec/changes/`, closed tasks, finished worktrees, an uncited source
   and a workflow that never ran, removed; `local/refresh/11.md`, `12.md`, `14.md`. Every built `hodos check` gate runs
   over the whole tree, `docs/` and `.github/` included; a gate HODOS-83 to 89 built that `gate` does not yet run over
   hodos's own tree is wired into `checkOwn` here, test first `everyBuiltGateRunsOverHodossOwnTree` in `OwnTreeTest`
   (extended if it exists). Check: `./gradlew gate`

Stream 3

9. Gate 15, architecture review. One fresh read-only reviewer on the strongest model reads the tree as one design by the
   gate's list, thin places from `git log --format='%(trailers:key=Class,key=Uncaught,key=Prevents)'` over the whole
   history (there is no earlier refresh). Files: `local/refresh/15.md` alone: each finding with its file and symbol,
   classed defect, fold, library swap or structure. Check: the file names a verdict class for every finding.
10. Gate 17, improvements. One research-grade model, plan only, reads the tree against "First priority",
    `ARCHITECTURE.md`, the specs and `docs/measurements.md`. Files: `local/refresh/17.md` alone: each proposal with its why,
    the rule or standard it serves and a cost marked an estimate. Check: no tracked file changed (`git status --short`).

On the merged release

11. The verdicts. Every finding of `local/refresh/` judged by a second reader and given one outcome. A defect: fixed
    here with its regression test verified red, the commit naming `Class`, `Uncaught` and `Prevents`. An idea, a missing
    capability, a fold or a library swap: a task file under `backlog/tasks/` with its evidence and an ordinal under 900,
    added to HODOS-88's dependencies; or dropped with its why, named in the entry; one against "First priority" dropped.
    Files: the sources and tests of each defect, `backlog/tasks/`, the task file of HODOS-88, `local/refresh/verdicts.md`.
    Check: `./gradlew gate`
12. Gates 9 and 16, the benchmark and performance, serial on a quiet machine after every other step. `./gradlew stand`
    over the corpora, models and seeds of the last `nav` entry of `docs/measurements.md`, the paired difference with its
    error; `./gradlew gate --rerun-tasks` wall time; `hodos check` and `hodos index` over the largest row of Corpora,
    three runs each. Files: `local/refresh/09.md`, `16.md`; a fall or a slowdown past the spread becomes a task as in
    step 11. Check: each file holds the command, the commit, the runs and the spread.
13. The closing, commit 1. Files: `docs/measurements.md` (one section dated the day it closes: each of the 18 gates' lines
    and what each finding became, the dropped ideas with their why), `docs/sources.md` (the Technologies rows of step 6),
    the local refresh skill's last-refresh line (untracked). `local/refresh/` is deleted. One review pass, the leak grep
    over `git diff --cached`, explicit paths staged. Check: `./gradlew gate --rerun-tasks` exits 0.
    Hold: where step 11 created tasks, they are built before step 14; step 8's own-tree run and this check are then
    repeated on the new head, the entry amended with their lines.

Stream 4

14. The version and the changelog. Files: `openspec/changes/hodos-88-release/` (the delta on the requirement HODOS-83's
    release step wrote: a release's version, changelog section and tag name are one value), `gradle.properties`
    (`version=0.1.0`), `CHANGELOG.md` (new, Keep a Changelog 1.1.0: `## [0.1.0] - <date>`, one line per capability under
    Added, each linking its spec), `cli/src/test/java/dev/hodos/rules/ChangelogTest.java`, `README.md` (install from the
    release assets beside install from source), `SECURITY.md` (the supported release). Tests first:
    `aReleaseVersionHasItsDatedChangelogSection`, `aSnapshotVersionKeepsAnUnreleasedSection`.
    Check: `./gradlew :cli:test --tests '*ChangelogTest' :cli:checkOwn openspecValidate`
15. The release workflow leaves a draft the owner publishes. Files: `.github/workflows/release.yml`,
    `cli/src/test/java/dev/hodos/rules/WorkflowsTest.java`, `ARCHITECTURE.md` (the workflow table), `CONTRIBUTING.md`
    (how a release is cut). Tests first: `releaseWorkflowRefusesATagThatIsNotTheBuildsVersion`,
    `releaseWorkflowTakesItsNotesFromTheChangelogSectionOfItsTag`, `releaseWorkflowLeavesADraftAndNeverPublishes`,
    `releaseWorkflowRunsEachBinaryBeforeItUploadsIt`, `releaseWorkflowStartedByHandBuildsEveryAssetAndCreatesNoRelease`.
    Check: `./gradlew :cli:test --tests '*WorkflowsTest'`
16. Criterion 2, both artefacts run. Files: `cli/build.gradle` (the distribution's run beside `nativeSmokeTest`, both
    outside `gate`, which needs no GraalVM), the smoke test class HODOS-70 added and its distribution twin under
    `cli/src/test/`, `docs/measurements.md` (size and start time of both at 0.1.0, three runs). Tests first:
    `distributionPrintsVersion010AndChecksHodossOwnTreeWithExitZero`,
    `nativeBinaryPrintsVersion010AndChecksHodossOwnTreeWithExitZero`.
    Check: `./gradlew gate --rerun-tasks :cli:installDist :cli:nativeCompile :cli:nativeSmokeTest`, then by hand
    `cli/build/install/hodos/bin/hodos --version` and `cli/build/native/nativeCompile/hodos check .`, each exit 0.
17. The release commit, commit 2. `./gradlew pitest -PpitestBase=HEAD` survivors on the changed lines killed or their
    reason said; one review pass over stream 4; the change validated `--strict` and archived; README and ARCHITECTURE
    state; the leak grep; explicit paths staged. The owner's commands of step 18 are written into this task's notes.
    Check: `./gradlew gate` on the commit, `git status --short` empty.
18. The owner's step, never an agent's. Push `release`; the green pull request into `main`; start `release.yml` by hand on
    `main` and read its artefacts (no release is created); `git tag -a v0.1.0` on the commit of `main` whose
    `gradle.properties` says 0.1.0; push the tag; when the workflow's gate job is green, read the draft release (the
    distribution, each native binary, checksums, provenance, the SBOM, the notes) and publish it. Check: the owner's yes.
19. After the publication, commit 3. Read-only verification: `gh release view v0.1.0 --json assets,isDraft,tagName`,
    each asset's checksum, `gh attestation verify` on each, a downloaded binary's `--version` and `check .` with exit 0.
    Files: `gradle.properties` (`0.2.0-SNAPSHOT`), `CHANGELOG.md` (`## [Unreleased]`), `docs/sources.md` (SLSA row: the
    level the build met), the task file of HODOS-88 and its finished parts removed. Check: `./gradlew gate`
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Decided: the refresh runs as three parallel streams split by the files a gate writes, each gate's line kept in git-ignored `local/refresh/` until the closing writes one entry. Source: `docs/refresh.md` Closing (one entry, one commit); the brief's disjoint-file streams.
Decided: three commits: the refresh, the release 0.1.0, the next snapshot after publication. Source: `docs/refresh.md` ("the work is one commit on `release`"); AGENTS.md Git (a feature is a stream).
Decided: an idea of the refresh becomes a task with an ordinal under 900 that HODOS-88 depends on, built before step 14; the release then repeats only the own-tree run and `gate --rerun-tasks`, not the eighteen gates. Source: this task's description ("a task placed before this one").
Decided: the first release is 0.1.0 with no pre-release tag, the next snapshot 0.2.0-SNAPSHOT. Source: semver.org 2.0.0 item 4 and its FAQ ("start your initial development release at 0.1.0", "increment the minor version for each subsequent release"), read 2026-12-24.
Decided: the changelog is a hand-written `CHANGELOG.md` in Keep a Changelog 1.1.0 (`## [0.1.0] - YYYY-MM-DD`, an Unreleased section between releases), held to the build's version by `ChangelogTest`; the release notes are its section. Source: keepachangelog.com/en/1.1.0, read 2026-12-24. Unmeasured: no generator was compared.
Decided: `release.yml` creates a draft with every asset and never publishes; the owner publishes it. Source: GitHub Docs, Immutable releases (draft, attach all assets, publish; a published tag and its assets cannot change), and `gh release create` (asset upload is not atomic), both read 2026-12-24; the owner's confirmation in this task.
Decided: `release.yml` also starts by hand, building every asset and creating no release, so the first tag is not the first run. Source: the immutability above (a tag name is never reusable). Unverified today: that a manual run needs the workflow on the default branch.
Decided: the tag v0.1.0 is annotated, on the commit of `main` the green pull request produced. Source: AGENTS.md Git (`main` moves by a green pull request).
Decided: the native image is verified locally on the host platform only; every other platform's binary is run by the workflow before upload. Source: decision 0007 (a build per platform).
Decided: a gate built by HODOS-83 to 89 that `gate` does not run over hodos's own tree is wired in step 8, not left as a finding. Source: AGENTS.md "First priority" (hodos holds its own tree to every gate it ships).

Evidence (read 2026-12-24): `docs/refresh.md`; `docs/sources.md` (headings, Quality standards); `docs/measurements.md`; decision 0007; the archived HODOS-70 and HODOS-72; HODOS-83's plan steps 35 and 36 and its release decision (GitHub release assets only); `hodos.root.gradle` task `gate`; `ManifestVersion`; <https://semver.org/spec/v2.0.0.html>; <https://keepachangelog.com/en/1.1.0/>; <https://cli.github.com/manual/gh_release_create>; <https://docs.github.com/en/code-security/supply-chain-security/understanding-your-software-supply-chain/immutable-releases>.

Risks: this plan was written before HODOS-83's release steps landed: the name of the smoke test class, the shape of `release.yml` and the spec that holds the release requirement are unread, so steps 14 to 16 start by reading them. `nativeCompile` needs GraalVM on the machine; without it criterion 2 holds only in CI and that is said, never skipped silently. Gates 1, 2 and 8 need an authenticated `gh`; gate 8's alert endpoints may refuse the token. Gate 9 needs the last run's models at hand; a missing one is a skipped gate, said so. Gate 16's timings are noise while other worktrees build. Rule tests: `WorkflowsTest` (pinned actions, timeouts) on every `release.yml` edit; `TestNamesTest` wants a main class per test class, so `ChangelogTest` may have to live in an existing rule class; `TestTimingTest` forbids a timed assertion, so start time is measured outside a test; no test reads the clock, so the changelog date is checked by format alone. Budgets: the measurements entry of eighteen gates and `CHANGELOG.md` fall under the `check` size rules. A tracked file names no user: the owner's notes read in gates 5 and 17 are reworded before they reach one; `local/refresh/` is deleted before commit 1. The repository's immutable-release setting is the owner's and unread.
Done: Stream 1 (steps 1-5), the world: gate lines in `local/refresh/00.md` to `05.md` and `13.md`; findings for step 11: the agnix pin 0.66.2 behind v0.67.0, and decision 0009 citing a Chroma claim its page does not make.

Chosen unasked (orchestrator, the owner silent past ten minutes): decision 0009 gets a successor record restating why it holds on its other evidence, the false Chroma citation marked; stream 2 moves the agnix pin to 0.67.0.

Decided (stream 2): step 8's test `everyBuiltGateRunsOverHodossOwnTree` is not written: the own-tree run is a plain
`hodos check --since`, and `Gates.select` and `ChangeGates.select` keep every gate for an empty selection, so no built gate
can be left out; the test would pin a filter that excludes nothing.
Decided (stream 2): `CheckRunTest`'s planted-tree case was right: the `agents` trees replay `agnix.json` and the
`anchors/unknown-id` tree needs no spec, so the files their findings never read are removed from `.stand/`.
Decided (stream 2): `NavRunTest`'s token-limit case expected the flat index before its redesign (5c688ff, 4 tokens
longer); the expectation moves, the redesign stands.
Decided (stream 2): 0009's successor is decision 0027, reopening it as 0024 reopens 0005: 0009 holds and stays unedited,
since superseding it whole would turn its eight citations into supersession findings.
Decided (stream 2): `./gradlew pitest` failed in three modules on tests green under `test`: PIT's minion lacked `cli`'s
`hodos.root` and `gradle-plugin`'s built distribution; both now given in the modules' build files.
Blocked (stream 3): gates 15 and 17 need a model run, which this stream's brief forbids; the exact next action of each is
in `local/refresh/15.md` and `17.md` of the stream's worktree.
Next (step 7): 224 survivors and 99 uncovered mutants over core, check, adapter, advise, proof and build-tools, listed in
`local/refresh/10-survivors.tsv`; a test per survivor on a business-case line is still to write (largest: `check/Invisible`
19, `adapter/targets/TextTargets` 11, `check/Pairs` 10).
Done: Stream 2 (steps 6-8), this commit; stream 3 (steps 9-10) changes no tracked file: blocked as above. Gate lines in
`local/refresh/06.md` to `08.md`, `10.md` to `12.md`, `14.md` of the stream's worktree; the Technologies rows for step 13
in `07.md`.
Decided (step 7): equivalent mutants, no business case tells them apart: `Invisible.before` `at >= 0` (at index 0 only
a variation selector is left, no emoji either way); the FIELD filter of `FieldsGate` and `EnumsGate` (a field-layer id
is a FIELD node's alone); `EnumsGate`'s layer filter (a non-field target holds no values); `CopyGate`'s COPY_KEY filter
(only a copy key carries a locale); `CommandsGate`'s DOCUMENT filter (`distinct()` folds a page read twice);
`CommandTestRun.files`' regular-file filter (`isReport` drops a folder after it); `JunitReports`' secure-processing
feature (with doctypes refused no entity reaches the parser); `HttpEndpoints`' `setPort` (a test binds port 0, as a
fixed one may be taken); `PhysicalNames.quoted` `length > 1` and `Instructions`' name cut `>` (a one-quote name is no
column; a 64-character name cut to 64 is itself); `JpaAnnotations.single`'s name filter (needs a second single-value
annotation ending in STRING beside a bare `@Enumerated`).
Decided (step 7): outside a module's own PIT run: `Program` and `CommandTestRun` deleting their temporary file or folder
(the system temp folder, which no test may watch) and destroying descendants past the limit (a timing test);
`EraSwitch` init and destroy, `HttpEndpoints`' async support, `serving` and `close`, `ToolServer.servlet`: a real
`ToolServer` over HTTP, pinned by cli's serve test.
Next (step 7): survivors still to read, largest first: core `CodeFacts`, `GraphDiff`, `Stamp`, `Stamps`, `LayerTree`,
`FieldFact`, `Capped`, `FlatIndex`, `Instructions.of` budget boundary; adapter `MarkdownMutator`, `mcp/Catalog`,
`AsyncApiLayer`, `cache/Runs`, `CacheFolder`, `TreeFiles`, `KeptTree`, `profile/node/Built`, `JavaMentions`,
`GitRevisions`, `EntryFiles`; every `advise` and `proof` row; build-tools `ClassesDigest`; and the survivors of code
newer than the list (`AppIndex*`, `JavaSymbols`, `JavaMembers`, `ClaudeCli*`, `AppIndexGate`, `AnchorsGate`).
Done: step 7 in part (check, adapter, core business cases), this commit; the rest as Next (step 7) above.

Decided (orchestrator 2026-12-25): the 11 equivalent mutants go into `gradle/mutants.tsv` too, since `pitestDiff` reads only that file; the notes keep their reasons. Next action, phase 1 (features): finish step 7 on Sonnet (advise, proof, build-tools; adapter's process classes; core's Instructions; the classes newer than the list: AppIndex*, JavaSymbols, JavaMembers, ClaudeCli*, AppIndexGate, AnchorsGate), then phase 2 (measurements) for every task.
<!-- SECTION:NOTES:END -->
