---
id: HODOS-85
title: >-
  hodos knows what a change did: drift, unknown ids, a semantic diff, review
  stamps, impact, markers, cited commands, cycles and SARIF
status: To Do
assignee: []
created_date: '2026-12-24T07:55:00Z'
updated_date: '2026-12-24T22:16:00Z'
labels:
  - change
dependencies:
  - HODOS-83
priority: low
ordinal: 500
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: peers find what a change broke between spec and code; hodos reads one revision only (docs/research/peer-features.md, items 1 to 5 and 8 to 10).
What: one engine compares the graphs of two revisions by canonical id; on it: drift (a requirement reworded while the code and tests it names stand still, and the reverse), a code mention of a requirement id no spec defines, `hodos diff` (added, removed, changed requirements), review stamps (a link turns suspect when the fingerprint of its target changes), impact (the requirements naming a touched file or symbol). On one revision: unresolved markers (`TBD`, a clarification tag) as a finding, every cited command or build target exists, no cycle over any edge kind. Output: SARIF beside the human and JSON forms. Requirement smells only as a lint judged by its nav ablation.
Decided: advise never edits a file; a fix stays a recommendation.
Touches: core (the revision pair), adapter (git revisions, SARIF), check, cli; the check and graph specs.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 hodos diff A B lists each requirement added, removed or changed between revisions A and B by its canonical id
- [ ] #2 A requirement whose text changed while the code it names did not gives one drift finding, and the reverse
- [ ] #3 A code mention of an id no spec defines, a `TBD` marker, a cited command that does not exist and a link cycle each give one finding naming file and id
- [ ] #4 A link whose target's fingerprint changed since its review stamp is reported suspect until restamped
- [ ] #5 hodos check --format sarif gives SARIF 2.1.0 that validates against its schema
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
Five streams, one commit each, 22 steps. Streams 1, 2 and 3 touch disjoint files and build in parallel worktrees cut
from `release` after HODOS-83, HODOS-87 and HODOS-89 land; they merge in the order 1, 2, 3. Streams 4 and 5 are built
on the merged `release`, in that order. A stream keeps its delta in its own `openspec/changes/hodos-85-<stream>/` and
archives it on `release` at its merge, so `check/spec.md` is written by one stream at a time. A step's check is one
targeted test run; `./gradlew gate` runs once, at the end of the iteration (the loop's END), never per step or stream.

Stream 1: gates over one revision (`check/MarkersGate`, `CyclesGate`, `SmellsGate`, `SupersessionGate`, `cli/Gates`,
`core/config/Wording`, the profile's defaults, `nav/ablate/Vague`, `.stand/`, the research note). Steps 1-5.
Stream 2: SARIF (new `adapter/sarif`, `cli/ReportFormat`, `cli/CheckRun`, `cli/CheckOptions`). Steps 6-7.
Stream 3: the revision pair and `hodos diff` (new `core/change`, `core/port/Symbols`, `adapter/java/JavaSymbols`,
`adapter/filesystem/GitRevisions`, `cli/DiffCommand`, `cli/RevisionAssembly`, the new `change` spec). Steps 8-12.
Stream 4: cited commands and ids named in code (`core/port/BuildTargets`, `adapter/build`, `core/port/SourceMentions`,
`adapter/java/JavaMentions`, `core/code/CodeFacts`, `core/profile/Profile`, `cli/Gates`). Steps 13-16.
Stream 5: drift, stamps, impact, the own-tree gate, the measurement, the records. Steps 17-22.

Stream 1

1. The evidence and the change. Files: `docs/research/change-detection.md` (new: the pages of this task's Evidence
   list, each claim with its status; what a stamp hashes, what SARIF a code host reads, what a cited command is, which
   markers), `docs/research/README.md` (its row), `openspec/changes/hodos-85-gates/` (proposal; `check` ADDED "No page
   holds an unresolved marker", "No edge kind forms a cycle", "A requirement smell is a lint"; `consistency` MODIFIED:
   the supersession requirement loses its cycle clause). No test. Check: `openspec validate hodos-85-gates --strict`.
2. Markers. Files: `core/config/Wording` (new component of `Configuration`: `markers`, `smells`),
   `core/profile/ProfileDefaults` (`markers`), `adapter/config/ConfigurationReader` (key `markers`), the `openspec`
   profile's defaults (`TBD`, `TBC`, `TODO`, `???`, `[NEEDS CLARIFICATION`) and `ProfileSchema`, `check/MarkersGate`
   (a marker as a whole token of prose outside code, one finding naming the file, the line and the id of the node
   holding it), `cli/Gates`, `.stand/markers/{clean,marker}`. Tests first, `MarkersGateTest`:
   `aMarkerInARequirementIsReportedWithItsFileLineAndNodeId`, `aMarkerWrittenAsCodeIsNotReported`,
   `aWordThatOnlyHoldsAMarkerIsNotReported`, `aProfileDeclaringNoMarkerGivesOneNotice`; `ConfigurationReaderTest`:
   `theMarkersKeyReplacesTheProfilesList`.
   Check: `./gradlew :check:test --tests '*MarkersGateTest' :adapter:test --tests '*ConfigurationReaderTest'`.
3. Cycles. Files: `check/CyclesGate` (new: one finding per cycle of one edge kind, every kind but `links` and
   `mentions`, naming the kind and every id sorted, at the first id's span; the walk moves here from
   `SupersessionGate`), `check/SupersessionGate` (citations only), `cli/Gates`, `.stand/cycles/{clean,supersedes,
   depends-on}` (`.stand/supersession/cycle` moves). Tests first, `CyclesGateTest`: one parameterized
   `aCycleOfOneEdgeKindIsOneFindingNamingTheKindAndEveryId` (supersedes, depends-on, governs),
   `linksAndMentionsFormingALoopAreNotReported`, `aNodePointingAtItselfIsACycleOfOne`,
   `twoCyclesSharingNoNodeAreTwoFindings`; the cycle case leaves `SupersessionGateTest`.
   Check: `./gradlew :check:test --tests '*CyclesGateTest' --tests '*SupersessionGateTest' :cli:test --tests '*CheckRunTest'`.
4. Smells. Files: `check/SmellsGate` (advisory always, no gating key: a vague word, an escape clause, an open-ended
   list, read on a requirement's own lines outside code; the word lists are the key `smells`, their defaults the
   profile's), `nav/ablate/Vague` (an injector adding one vague word to a sampled requirement) and `Injectors`,
   `cli/Gates`, `.stand/smells/{clean,vague}`. Tests first, `SmellsGateTest`:
   `aVagueWordInARequirementIsAnAdvisoryFinding`, `anEscapeClauseIsAnAdvisoryFinding`,
   `aSmellWordInAScenarioOrACodeSpanIsNotReported`; `VagueTest`: `theInjectedRequirementIsReportedBySmells`;
   `GateCommandTest`: `aSmellAloneExitsZero`.
   Check: `./gradlew :check:test --tests '*SmellsGateTest' :nav:test --tests '*VagueTest' :cli:test --tests '*GateCommandTest'`.
5. hodos's own tree. Run `hodos check markers`, `cycles` and `smells` over hodos; each finding fixed in the page: a
   marker word a doc discusses written as code, a smell reworded, or a word removed from the default list with its
   reason in the research note; `cli/StandTest` rows for the new stand trees. No new test. Check: the three commands
   print nothing, the change archived, `./gradlew gate`.

Stream 2

6. The writer. Files: `openspec/changes/hodos-85-sarif/` (proposal; `check` MODIFIED "Findings are reported for a human
   and as JSON": the third form), `adapter/sarif/FindingsSarif` (new, Jackson 3 records: one run, `tool.driver` named
   hodos with its version and one rule per gate with its description, a result per finding with `ruleId`, `level`
   `error` or `note`, `message.text`, one location with a relative `artifactLocation.uri` and `region.startLine`, and
   `partialFingerprints` holding the SHA-256 of gate, path and message; no time, no absolute path),
   `adapter/sarif/package-info.java`, `adapter/src/test/resources/sarif-schema-2.1.0.json` (the OASIS errata 01
   schema). Tests first, `FindingsSarifTest`, the log validated by json-schema-validator:
   `theLogOfOneFindingValidatesAgainstTheSarifSchema`, `aRunWithNoFindingValidatesAndHoldsEveryGateAsARule`,
   `anAdvisoryFindingIsANoteAndAGatingOneAnError`, `aFindingMovedThreeLinesKeepsItsFingerprint`,
   `theSameFindingsTwiceGiveTheSameBytes`.
   Check: `openspec validate hodos-85-sarif --strict`, `./gradlew :adapter:test --tests '*FindingsSarifTest'`.
7. The flag. Files: `cli/ReportFormat` (`SARIF`), `cli/CheckRun` (the rules from `Gates.descriptions()`, read only,
   the version from `ManifestVersion`), `cli/CheckOptions` (the option's description). Tests first, `CheckCommandTest`:
   `formatSarifPrintsOneLogHoldingTheBrokenLinkAsAResult`; `GateCommandTest`: `aSingleGateInSarifStillValidates`.
   Check: `./gradlew :cli:test --tests '*CheckCommandTest' --tests '*GateCommandTest'`, the change archived,
   `./gradlew gate`.

Stream 3

8. The change and the new capability. Files: `openspec/changes/hodos-85-pair/` (proposal; new capability `change`:
   "A revision is read as its own tree", "A node's fingerprint is its text", "Two revisions are compared by canonical
   id", "`hodos diff` lists what changed", each naming its class), `openspec/specs/README.md` (its row), `hodos.yml`
   (`code.governs.change`: `core/src/main/java/dev/hodos/core/change/**`, `cli/src/main/java/dev/hodos/cli/Diff*.java`,
   `Impact*.java`, `Revision*.java`). No test. Check: `openspec validate hodos-85-pair --strict`.
9. Fingerprints. Files: `core/port/Symbols` (`text(symbol)`: the declaration's lines), `adapter/java/JavaSymbols`,
   every fake of the port, `core/change/Revision` (a record: a tree and its symbols), `core/change/Fingerprints` (a
   node's SHA-256 over its span's text, runs of white space as one space; a requirement's span holds its scenarios; a
   code symbol's text comes from the port, never from a node field, so the index does not change with the code),
   `core/change/package-info.java`. Tests first, `FingerprintsTest`: `aRequirementWrappedAnewKeepsItsFingerprint`,
   `aChangedScenarioChangesItsRequirementsFingerprint`, `aRequirementMovedInItsFileKeepsItsFingerprint`,
   `aChangedDeclarationChangesItsSymbolsFingerprint`; `JavaSymbolsTest`: `aSymbolsTextIsItsDeclaration`.
   Check: `./gradlew :core:test --tests '*FingerprintsTest' :adapter:test --tests '*JavaSymbolsTest'`.
10. The diff. Files: `core/change/RevisionPair` (a record: before, after), `core/change/Change` (id, kind, the id
    before a rename), `core/change/GraphDiff` (nodes of one kind matched by canonical id: only after is added, only
    before removed, both with another fingerprint changed; an `Edge.RENAMED_FROM` the format records joins two ids as
    renamed; no match is ever guessed). Tests first, `GraphDiffTest`: `aRequirementOnlyInTheLaterRevisionIsAdded`,
    `aRequirementOnlyInTheEarlierRevisionIsRemoved`, `aRewordedRequirementIsChanged`,
    `aRequirementARecordedRenameCarriesIsRenamed`, `aRetitledRequirementWithNoRecordedRenameIsRemovedAndAdded`; jqwik
    `aTreeComparedWithItselfHasNoChange`. Check: `./gradlew :core:test --tests '*GraphDiffTest'`.
11. A revision as a folder. Files: `adapter/filesystem/GitRevisions` (new, JGit: a revision resolved to its commit;
    the commit's files written under `.hodos/revisions/<commit>/` through a temporary folder and one rename, by the
    writer HODOS-87's `adapter/source/GitSource` already has, moved to a shared class if it is private; `touched(rev)`:
    every path differing between the commit and the working tree, ignored files left out). Tests first,
    `GitRevisionsTest` over a `@TempDir` repository JGit creates: `aRevisionsFilesAreWrittenAsItsCommitHeldThem`,
    `aRevisionAlreadyWrittenIsNotWrittenAgain`, `aRevisionNoCommitCarriesIsRefusedNamingIt`,
    `aFolderInNoRepositoryIsRefused`, `touchedNamesCommittedStagedUnstagedAndUntrackedPaths`,
    `anIgnoredFileIsNeverTouched`. Check: `./gradlew :adapter:test --tests '*GitRevisionsTest'`.
12. `hodos diff`. Files: `cli/RevisionAssembly` (new: the `Revision` of a folder, built as `GateRun` builds its tree),
    `cli/DiffCommand` (new: `hodos diff <A> [<B>]`, the working tree when B is left out; one line `<kind> <canonical
    id>` per requirement, sorted; `--format json`; exit 0, or 2 naming why), `adapter/json/ChangesJson`,
    `cli/HodosCommand`. Tests first, `DiffCommandTest` over a `@TempDir` repository:
    `diffListsEachRequirementAddedRemovedAndChangedByItsCanonicalId`, `diffOfOneRevisionComparesItWithTheWorkingTree`,
    `diffAsJsonHoldsEachChangesKindAndId`, `anUnknownRevisionExitsTwoNamingIt`.
    Check: `./gradlew :cli:test --tests '*DiffCommandTest'`, the change archived, `./gradlew gate`.

Stream 4

13. The change, the port and the gate for commands. Files: `openspec/changes/hodos-85-anchors/` (proposal; `check`
    ADDED "Every cited command exists", "Every requirement id the code names is defined"; `profile` ADDED the key
    `code-mentions`), `core/port/BuildTargets` (new: the targets one command line names, each with whether it exists;
    none for a line of no known runner), `check/CommandsGate` (a command line is a code span or a line of a shell
    fenced block; a target holding a `<placeholder>` is skipped; no build file read gives one notice). Tests first,
    `CommandsGateTest` over a fake of the port: `aCitedTargetNoBuildFileDeclaresIsReportedWithItsFileLineAndTarget`,
    `aLineOfNoKnownRunnerIsNotReported`, `aTargetHoldingAPlaceholderIsNotReported`,
    `aCommandInAFencedShellBlockIsRead`, `aTreeWithNoBuildFileGivesOneNotice`.
    Check: `openspec validate hodos-85-anchors --strict`, `./gradlew :check:test --tests '*CommandsGateTest'`.
14. The driver. Files: `adapter/build/TextTargets` (new, text only, no build tool started: a `make` target is a rule
    of the Makefile; a Gradle task is a name a build script or a `build-logic` plugin registers, its project path an
    included project; an `npm run` script is a key of `scripts` in `package.json`), `adapter/build/package-info.java`,
    `core/config` and `ConfigurationReader` (key `commands.known`: runner, target and reason, for a task a plugin
    brings), `cli/ConfigurationAssembly`, `cli/Gates`, `.stand/commands/{clean,missing-target}`. Tests first,
    `TextTargetsTest` over `@TempDir`: `aMakeTargetIsARuleOfTheMakefile`,
    `aGradleTaskIsOneABuildScriptRegistersOrTheConfigurationKnows`, `aGradleProjectPathNamesAnIncludedProject`,
    `anNpmScriptIsAKeyOfThePackageFilesScripts`; `ConfigurationReaderTest`: `aKnownTargetWithoutAReasonExitsTwo`.
    Check: `./gradlew :adapter:test --tests '*TextTargetsTest' --tests '*ConfigurationReaderTest' :cli:test --tests '*CheckRunTest'`.
15. Ids named in code. Files: `core/profile/Profile` (`codeMentions`, each a `MentionRule`), `adapter/profile/load`
    (the key and its schema), `core/port/SourceMentions` (new: each match in the source roots with its span and the
    type holding it), `adapter/java/JavaMentions` (new, RE2/J over comments, names and annotations), `core/code/CodeFacts`
    (a `realizes` edge from the code-symbol node of that type to the one node declaring the id, unresolved when none or
    two do), the `custom` example profile and its fixture. The `openspec` profile declares none (decision 0005). Tests
    first, `JavaMentionsTest`: `anIdInACommentATestNameAndAnAnnotationIsFoundWithItsLineAndType`; `CodeFactsTest`:
    `anIdACommentNamesIsARealizesEdgeFromItsTypeToItsRequirement`, `anIdNoSpecDefinesIsAnUnresolvedEdge`.
    Check: `./gradlew :core:test --tests '*CodeFactsTest' :adapter:test --tests '*JavaMentionsTest' :cli:profileTestCustom`.
16. The gate and hodos's own tree. Files: `check/AnchorsGate` (new: each unresolved `realizes` edge is one finding
    naming the source file, the line and the id; a profile declaring no code mention gives one notice), `cli/Gates`,
    `.stand/anchors/{clean,unknown-id}`, `hodos.yml` (`commands.known` for the tasks plugins bring). Tests first,
    `AnchorsGateTest`: `aCodeMentionOfAnIdNoSpecDefinesIsReportedWithItsFileLineAndId`,
    `aProfileDeclaringNoCodeMentionGivesOneNotice`; `CheckCommandTest`:
    `anUnknownIdAMarkerAMissingCommandAndACycleEachGiveOneFindingNamingFileAndId`. Then `hodos check commands .` over
    hodos: a command no build file declares is fixed in the page citing it.
    Check: `./gradlew :check:test --tests '*AnchorsGateTest' :cli:test --tests '*CheckCommandTest'`, the change
    archived, `./gradlew gate`.

Stream 5

17. `--since` and drift. Files: `openspec/changes/hodos-85-change/` (proposal; `change` ADDED drift, stamps, impact and
    the revision a check compares with), `cli/CheckOptions` (`--since <revision>`), `cli/GateRun`, `cli/ChangeGates`
    (new, as `LayerGates`: the gates needing a `Revision`), `check/DriftGate` (new: built with the earlier `Revision`;
    for a requirement in both, its fingerprint changed and no code or test it names did, or the reverse, is one
    finding at the requirement; both or neither is none; advisory until `drift.gating`; no `--since` gives one notice),
    `core/config` (`drift.gating`), `.stand/drift`. Tests first, `DriftGateTest`:
    `aRewordedRequirementWhoseNamedCodeStoodStillIsOneFinding`,
    `changedCodeUnderARequirementWhoseTextStoodStillIsOneFinding`, `aRequirementAndItsCodeChangedTogetherAreNotReported`,
    `aRequirementNamingNoCodeIsNotReported`, `anAddedRequirementIsNotDrift`, `noEarlierRevisionGivesOneNotice`,
    `driftSetGatingFailsTheRun`; `CheckCommandTest`: `checkDriftSinceARevisionReportsTheRewordedRequirement`.
    Check: `openspec validate hodos-85-change --strict`, `./gradlew :check:test --tests '*DriftGateTest' :cli:test --tests '*CheckCommandTest'`.
18. Stamps. Files: `core/change/Stamp` (a link's two ids, its kind, the fingerprint of its specification end),
    `core/port/StampStore`, `adapter/json/StampsFile` (`hodos-stamps.json` beside the baseline, sorted),
    `check/StampsGate` (a stamped link whose requirement or scenario has another fingerprint is suspect, at the link's
    span; a stamp whose link is gone is stale; an unstamped link and a tree with no file give no finding, the file's
    absence one notice), `cli/CheckCommand` and `GateCommand` (`--stamp`: every `tests`, `realizes` and `specifies`
    link and every mention of a code symbol stamped), `cli/ChangeGates`. Tests first, `StampsGateTest`:
    `aLinkWhoseRequirementChangedSinceItsStampIsSuspect`, `aStampWhoseLinkIsGoneIsStale`,
    `aLinkNeverStampedIsNotReported`, `noStampsFileGivesOneNotice`; `StampsFileTest`:
    `stampsWrittenTwiceAreEqualByteForByte`; `CheckCommandTest`: `aSuspectLinkIsReportedUntilItIsStampedAgain`.
    Check: `./gradlew :check:test --tests '*StampsGateTest' :adapter:test --tests '*StampsFileTest' :cli:test --tests '*CheckCommandTest'`.
19. Impact. Files: `core/change/Impact` (new: for touched paths, the requirements with a resolved edge to a symbol
    declared there, the capabilities whose `governs` glob matches, the nodes linking the page; sorted, each with its
    reason), `cli/ImpactCommand` (new: `hodos impact <path or symbol>...` or `--since <revision>`; `--format json`),
    `cli/HodosCommand`, `adapter/json/ChangesJson`. Tests first, `ImpactTest`:
    `aTouchedFileDeclaringANamedSymbolImpactsTheRequirementNamingIt`, `aTouchedFileUnderAGovernsGlobImpactsItsCapability`,
    `aTouchedPageImpactsTheNodesLinkingIt`, `aTouchedFileNothingNamesImpactsNothing`; `ImpactCommandTest`:
    `impactSinceARevisionListsTheRequirementsNamingEachTouchedFile`, `impactOfASymbolListsItsRequirements`.
    Check: `./gradlew :core:test --tests '*ImpactTest' :cli:test --tests '*ImpactCommandTest'`.
20. hodos's own tree in the gate. Files: `cli/build.gradle` (`ownTree` leaves out `.hodos/revisions/**`; `checkOwn`
    passes `--since` the fork point `pitestDiff` resolves, that commit an input property), `core/cache/RunKey` (the
    earlier commit in the key, so a stored run never answers for another base), `hodos-stamps.json` (written by
    `hodos check --stamp`), `hodos.yml`. Tests first, `OwnRunInputsTest`: `theEarlierCommitIsAnInputOfCheckOwn`,
    `aWrittenRevisionIsNoInputOfTheOwnTasks`; `RunKeyTest`: a row `the earlier revision` in
    `aChangeToAnyInputChangesTheRunKey`. Each finding `drift` and `stamps` give over hodos fixed or stamped.
    Check: `./gradlew :cli:test --tests '*OwnRunInputsTest' :core:test --tests '*RunKeyTest'`, then `./gradlew gate`
    twice: the second finds `checkOwn` up to date.
21. The measurement. Files: `docs/measurements.md` (one dated section), `docs/research/change-detection.md` (each
    unmeasured mark replaced by a link to it). Runs over hodos's history, jagt's `openspec/` and three public OpenSpec
    repositories: `hodos diff` and `hodos check drift --since` over the last 30 commit pairs of each (findings,
    seconds for the written revision and the second graph); a hand-labelled sample of the drift findings for
    precision; `hodos nav ablate` with `Vague` where a model is configured, else the lint stays marked unmeasured.
    `drift.gating` is set in `hodos.yml` only at or above decision 0010's floor; a smells list with no measured cost
    is removed with its default. No test. Check: `cli/build/install/hodos/bin/hodos diff HEAD~1` prints the last
    commit's requirement changes.
22. The records. Files: `docs/decisions/<next>-a-change-is-two-graphs-compared-by-canonical-id.md` (a revision written
    to a folder and read by the one assembly; fingerprints over text; drift advisory; stamps opt-in in one file;
    reopens on a measured precision or a tree too large to write out), `docs/decisions/README.md`, `ARCHITECTURE.md`
    (the gate row, a kind row `change`, the commands `diff` and `impact`, `checkOwn`'s `--since` in The build),
    `README.md` (`diff`, `impact`, `--since`, `--stamp`, `--format sarif`, `hodos-stamps.json`), `docs/sources.md`
    (the SARIF standard, Doorstop, planlint), `docs/research/peer-features.md` (the rows taken). No test. Check: the
    change archived, `./gradlew gate`, `./gradlew pitest` on the changed lines, one review pass, the leak grep over
    `git diff --cached`.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Decided:
- Spec: the task names none; it continues `check` ("A gate reads the graph", "Findings are reported for a human and as
  JSON"), `consistency` (supersession) and adds the capability `change` (source: `spec-changes`, "A task names the
  requirement it continues").
- One commit and one change folder per stream, `hodos-85-<stream>` (source: `AGENTS.md`, Git; the HODOS-89 plan).
- A revision is written to `.hodos/revisions/<commit>/` and read by the one assembly, not read from git objects in
  memory: the symbols and every layer read files (source: `GateRun`, `JavaSymbols`; HODOS-87's `GitSource`).
- Two revisions are matched by canonical id only; a rename counts when the format records it; hodos guesses no match
  (source: `graph` spec, "An ambiguous or dangling reference is a finding, never a choice").
- A fingerprint is SHA-256 over the node's text, white space collapsed; a code symbol's text comes from the `Symbols`
  port, never a node field, so the index stays byte-identical when code changes (source: Doorstop item reference;
  `IndexNode` holds the fields).
- A stamp keeps the fingerprint of the link's specification end, the parent in Doorstop's terms, also where the edge
  runs from the requirement to its code; stamps are opt-in, in `hodos-stamps.json`, written by `--stamp` as `--freeze`
  writes the baseline; an unstamped link is no finding (source: Doorstop item reference; `check` spec, baseline).
- Drift is advisory until `drift.gating`, as `navigability` is: its precision is unmeasured (source: decision 0010).
- The two-revision gates run inside `hodos check` under `--since <revision>`; without it each gives one notice
  (source: `check` spec, "A gate needing a fact ... SHALL give a notice").
- `./gradlew gate` compares hodos with the fork point `pitestDiff` already resolves (source: `hodos.root.gradle`).
- The cycles gate reads every edge kind but `links` and `mentions`, whose loops are back links; one kind per cycle;
  the supersession cycle moves into it, so one cycle is one finding (source: Doorstop validation list; `SupersessionGate`).
- Markers are profile data, default `TBD`, `TBC`, `TODO`, `???`, `[NEEDS CLARIFICATION`, whole tokens outside code
  (source: Spec Kit analyze pass B; planlint S001; StrictDoc statistics in peer-features).
- A cited command is checked from text only, no build tool started: Makefile rules, Gradle task registrations,
  `package.json` scripts; a task a plugin brings is a `commands.known` row with its reason (source: planlint G004,
  "it never shells out to make").
- An id named in code is read by a profile key `code-mentions`; the `openspec` profile declares none, so its trees get
  a notice (source: decision 0005).
- SARIF is written by Jackson 3 records, not a library: java-sarif binds Jackson 2 (`com.fasterxml`) and shows no
  release; the test validates against the OASIS errata 01 schema with the json-schema-validator already locked.
- A SARIF result carries a fingerprint of gate, path and message, the baseline's identity; hodos does not compute the
  code host's `primaryLocationLineHash`, which its upload action fills (source: the code host's SARIF support page).
- Smells are an advisory lint with no gating key, kept only if its `Vague` ablation shows a cost (source: Smella,
  precision 59%, in peer-features).
- `hodos diff` and `hodos impact` are command-line verbs only; an MCP tool for them belongs to HODOS-87's surface.
- `hodos diff` lists requirements; a changed scenario is its requirement changed.

Evidence (read 2026-12-24):
- `docs/research/peer-features.md`, items 1 to 5 and 8 to 10; `check`, `graph`, `spec-changes`, `proof` specs;
  decisions 0005, 0008, 0010, 0018, 0019; `ARCHITECTURE.md`; `docs/rules/testing.md`.
- https://docs.oasis-open.org/sarif/sarif/v2.1.0/sarif-v2.1.0.html: SARIF 2.1.0 plus Errata 01, OASIS Standard,
  2023-08-28; schema at `.../errata01/os/schemas/sarif-schema-2.1.0.json`; a relative `uri` goes with a `uriBaseId`.
  The required properties of `result` were not read: the page was cut; the schema test settles them (unverified).
- https://docs.github.com/en/code-security/code-scanning/integrating-with-code-scanning/sarif-support-for-code-scanning:
  only 2.1.0; `message.text`, one location with a repository-relative `uri` and `region.startLine` are used; only
  `primaryLocationLineHash` of `partialFingerprints` is read and the upload action fills it when absent; 25,000
  results a run, 10 MB gzip; levels `note`, `warning`, `error`. Whether another `$schema` URL is refused: unverified.
- https://github.com/doorstop-dev/doorstop/blob/develop/docs/reference/item.md: the fingerprint is SHA-256, URL-safe
  Base64, over the UID, text, ref and link UIDs; a link stores its parent's fingerprint at review. The exact suspect
  rule and the hashed serialisation are not on the page (unverified).
- https://github.com/ianshank/planlint: G004 "every cited `make <target>` exists", text only; G011 generic stages when
  the repository uses Make; S001 names `[NEEDS CLARIFICATION]` only; Action pinned at v0.3.0.
- https://github.com/github/spec-kit/blob/main/templates/commands/analyze.md: pass B flags "`TODO`, TKTK, `???`,
  `<placeholder>`, etc.".
- https://github.com/Contrast-Security-OSS/java-sarif: POJOs on `com.fasterxml.jackson`, MIT, version 2.0 in the
  README, no release listed; its Jackson version and last commit date: unverified.

Risks:
- `CollaboratorsTest`: `cli/Gates` already holds three; the new gates' needs go through `ChangeGates`, as `LayerGates`.
- `core/port/Symbols` gains a method: every fake and `JavaSymbols` change in stream 3; HODOS-89's `DeclaredTypes`
  cache must hold the lines it serves the text from.
- `Configuration` gains components (`Wording`, `commands`, `drift`): every `TestConfigurationBuilder` call site, and
  HODOS-89's run key, which hashes `hodos.yml`, so no key change is needed there.
- HODOS-89's run cache: `--since` findings depend on a second tree; step 20 puts the earlier commit in `RunKey`.
- `.hodos/revisions/` must stay out of `ownTree` and of the Gradle plugin's `treeFiles`, or a written revision makes
  `checkOwn` stale and its pages are read as the tree's.
- Writing a whole commit to a folder costs time on a large repository: measured in step 21, unmeasured before.
- A whole-declaration fingerprint reports drift on a refactoring that keeps behaviour: the reason drift stays advisory.
- `markers` and `smells` over hodos's own docs: the count of findings is unknown until step 5; pages that discuss the
  words must write them as code.
- `TextTargets` reads Gradle scripts as text: a task registered through a variable name is not seen and needs a
  `commands.known` row; recall is unmeasured.
- The vendored SARIF schema is OASIS's file in test resources: `checkLicences` and the notice file may need a row.
- Moving the cycle finding from `supersession` to `cycles` changes a finding's gate: a consumer's baseline entry for it
  goes stale; said in the change's proposal.
- `RingsTest`: `core/change` sees `core/graph`, `core/port` and the JDK only; `adapter/build` and `adapter/sarif` see
  no other adapter package cycle.
- `TestTimingTest` and `ConcurrentTestsTest`: every git test builds its repository under its own `@TempDir`.

Decided in stream 2 (SARIF), unasked:
- SARIF is an ADDED `check` requirement, not a MODIFIED one: "Findings are reported for a human and as JSON" stands
  near openspec's 500-character limit.
- `advise`, `review` and `nav run` refuse `--format sarif` with exit 2 before any run, as printing human text instead
  would be silent; `check meaning` prints its findings through `CheckRun`, SARIF included.
- One command test, `CheckRunTest.formatSarifPrintsOneLogHoldingTheBrokenLinkAsResult` over `check links`: `check`
  and a gate print through the same `CheckRun`, so a second would pin one case twice; `CheckCommandTest` and
  `GateCommandTest` are at PMD's method count. The schema test lives in `adapter` alone, as `cli` tests have no schema library on their class
  path; `aRunWithNoFinding...` asserts the rules, not the schema, which the one-finding test settles.
- The flat index stood 8 characters under its cap: five first sentences of `check` requirements are split at their
  code anchor, so their summaries end there.
- The OASIS errata 01 schema is draft-04 and `result` requires only `message` (settles the unverified note above).
- A location is `%SRCROOT%`-relative with no `originalUriBaseIds`, so no absolute path; its path is percent-encoded; a
  line below 1 is written as 1, the schema's minimum; the fingerprint key is `findingHash/v1`.
- `theSameFindingsTwiceGiveTheSameBytes` passed against the stub: it guards against a time or random field only.

OPEN QUESTIONS: the next decision number and its acceptance are the owner's; which model runs the `Vague` ablation and under what spend; whether `--stamp` should take ids to restamp one link at a time.

Next (2026-12-24 hand-off): stream 2 (SARIF) is on release (5071e0b). Streams 1, 3, 4 and 5 remain; by the owner's rule one agent builds the streams that share files in order. Ablations run on the local llama-server.
Done: Stream 1 (steps 1-5) c678126
Done: Stream 3 (steps 8-12) e181916

Decided in streams 1 and 3, unasked:
- Stand trees live in `cli/src/test/resources/.stand/`, rows in `GateCommandTest`; `cycles/depends-on` left out: no
  stand profile declares that edge, `CyclesGateTest` pins the kind. `aSmellAloneExitsZero` is the row `smells, vague, 0`.
- The smells test is one parameterized case for a vague word and an escape clause; `VagueTest` asserts the injected
  text, as `nav` does not see `check`. The injector is `vague-word`.
- The MODIFIED supersession delta keeps its cycle scenario, its THEN pointing at `cycles`: openspec refuses a MODIFIED
  block dropping a scenario.
- `Symbols.text`, `Revision`, `RevisionPair` and `GitRevisions.touched` move to stream 5, their first user; the
  jqwik self-comparison property is left out, `GraphDiffTest` pins the untouched requirement instead.
- `hodos diff` takes the tree as `--tree <directory>`, as `nav ablate` does; `cli` tests gain JGit.
- Inner test loop: `-x checkstyleMain -x checkstyleTest -x pmdMain -x pmdTest -x jacocoTestCoverageVerification`;
  lint of the new test files is unrun until the end gate.

Decided in stream 4, unasked:
- The driver package is `adapter/targets`, not `adapter/build`: the gitignore drops every `build/` folder.
- `commands` and `anchors` are `consistency` requirements; `cycles` and `markers` moved there from `check`, whose
  spec stood at 512 lines, over its 500-line budget.
- A line naming another build (`-p`, `--project-dir`, `--include-build`, `make -C`) or a runner whose build file the
  tree lacks names no target; Gradle's own tasks (`help`, `tasks`, `wrapper`, ...) need no row; `build` is a
  `commands.known` row in `hodos.yml`; `backlog/**` and archived changes are exempt from `commands`.
- A `code-mentions` pattern holds the group `id`, as `mentions` does; the `custom` example profile declares none, as
  `profile test` reads no code. `Gates` takes the `ProfileReader`, not its allowed set (three collaborators).
- AC 3's combined `CheckCommandTest` case is left out: the stand rows of `markers`, `cycles`, `commands` and `anchors`
  each pin one finding naming file and id, and `CheckCommandTest` is at PMD's method count.

Done: Stream 4 (steps 13-16) 50e9606

Next: stream 5, step 17, nothing of it built. Found while reading for it: `Fingerprints(SpecTree).of(Node)` hashes a
node's span from the tree, which serves no text for a source file, so a code symbol's text needs `Symbols.text`
(implemented by `JavaSymbols` and `core/code/FakeSymbols` only). Shape: `core/change/Revision(SpecTree tree, Symbols
symbols)`; `check/DriftGate(Optional<Revision> earlier, Symbols later)` compares each requirement in both graphs by
`Fingerprints` and the texts of the code symbols its resolved `mentions` edges reach; `cli/ChangeGates` builds the
earlier `Revision` from `GitRevisions.tree(since)` through `ConfigurationAssembly` (`symbols`, `coded`). `Gates` holds
three collaborators, so `--since` reaches it through `ChangeGates`, built in `ConfigurationAssembly.gates`. Ablations
run on the local llama-server at 127.0.0.1:8080 (64K a slot), no hosted provider.
Decided in stream 5, unasked:
- `Stamp` lives in `core/model`, not `core/change`: `StampStore` in `core/port` importing `core/change` closed a ring
  cycle through `core/cache`. `Stamps` (which links, which end) stays in `core/change`.
- `drift` and `stamps` gates are built by `cli/ChangeGates` after `Gates.select`, in `GateRun`; `--since` is a
  `CheckOptions` option, so `check` and every `check <gate>` take it; `--stamp` is on `check` alone, as `--freeze` is.
- A stale stamp is reported at `hodos-stamps.json` line 1: its link has no span left. `stamps` findings gate.
- `hodos-stamps.json` is a source of the run key; the earlier commit is a `RunKey` component.
- `OwnRunInputsTest` is left out: build-script inputs have no test harness here; `checkOwn` takes `--since` the fork
  point and declares it an input property.
- Drift precision measured on one change only (0.06, docs/measurements.md); the 30-pair runs over four corpora are cut.
- Pre-existing defects fixed: the `anchors` stand expected line, static collections in `TextTargets`, `CommandsGate`
  and `CyclesGate`, static test constants, native metadata of streams 1 to 4, test-data rows.
- Left for the end gate: `CheckRunTest.everyFileOfPlantedTreeIsNeededForItsFinding` fails on the `agents` stand trees
  with the local agnix, untouched here; own-tree `size`, `links` and `index` findings that predate this stream.

Done: Stream 5 (steps 17-22), all parts of every stream built.

Next: the `vague-word` ablation on Claude Haiku through the Claude Code CLI driver, once it lands on release:
`hodos nav ablate <cases> --defect vague-word --tree <copy of hodos with nav.arms [flat] and the Haiku model>
--minutes <n>`; the threshold `stand/thresholds/vague-word.yml` (recall, rate 0.2, change -0.05) is written; the
result goes to docs/measurements.md, and `smells` is removed with its default when no cost shows.
Measured: the `vague-word` ablation on Haiku (docs/measurements.md, 2026-12-25): recall change +0.01 (SE 0.04) over 20
hodos cases, three seeds, 120 runs, 0.40 USD; no cost shows, so by the plan `smells` and its default list are removed.
Built: the `smells` gate, its key, default lists, schema entry, `.stand/smells/` and tests are removed; `Vague` stays as
an injector with its threshold `stand/thresholds/vague-word.yml`, which the measurement cites.
Spec phase: remove requirement "A requirement smell is a lint" from check, and its stamp in `hodos-stamps.json`
<!-- SECTION:NOTES:END -->
