---
id: HODOS-89
title: >-
  hodos caches across runs what is safe: a tool key on the index, declared types
  per source file, whole-run findings, proven equal to an uncached run
status: To Do
assignee: []
created_date: '2026-12-24T10:44:00Z'
updated_date: '2026-12-24T18:59:00Z'
labels:
  - cache
dependencies:
  - HODOS-83
priority: low
ordinal: 470
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a repeated run on a mostly unchanged tree should be fast for the CLI, the MCP server and the Gradle plugin, while a gate stays deterministic (docs/research/caching.md).
What: a tool key (a hash of hodos's own classes) in the index meta and an atomic rename when the index is written; declared types cached per source file, keyed by path and text hash; whole-run findings and advice keyed by the tool key, configuration, profile and every path with its hash; one cache per tree in a git-ignored .hodos/cache/, two runs kept; a --no-cache flag. Never cached: anything derived from the clock, a model turn, leaks findings, modification times, absolute paths, a release run.
Decided: the per-run in-memory graph (one graph and one read per file per run) is built in HODOS-83, measured 6.6 to 2.1 s of gate time on hodos and 23.5 to 3.7 s on jagt's OpenSpec tree.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 A cached run, a cold run and an uncached run over each stand tree give byte-equal findings and index
- [ ] #2 A jqwik property: after a random edit to a random file, the cached run equals the uncached run
- [ ] #3 A corrupted cache entry and two concurrent runs each give the uncached result and no crash
- [ ] #4 An index written by another hodos build is reported stale by its tool key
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
Four streams, one commit each, 17 steps. Streams 1 and 2 touch disjoint files and build in parallel worktrees cut from
`release` after HODOS-83 lands; they merge in the order 1, 2. Streams 3 and 4 are built on the merged `release`, in
that order. A step's check is one targeted test run; `./gradlew gate` runs once at the end of each stream, never per step.

Stream 1: the tool key and the index (`build-tools`, `cli/build.gradle`, `cli/ToolKey`, `cli/Indexing`, `core/index`,
`adapter/index`, the `index` spec). Steps 1-4.
Stream 2: the store and the declared types (new files only: `core/port/Cache`, `core/cache`, `adapter/cache`,
`adapter/java/DeclaredTypes`, the new `cache` spec, its index row, `hodos.yml`). Steps 5-8.
Stream 3: the run cache (`cli` commands and assembly, `core/cache/RunKey` and `AskedTree`, `adapter/json`,
`adapter/java/JavaSymbols`). Steps 9-12.
Stream 4: the proof, the build, the records (`cli` tests, `cli/build.gradle`, `gradle-plugin`, docs). Steps 13-17.

Stream 1

1. The change. Files: `openspec/changes/hodos-89-tool-key/` (proposal; delta on `index`, "The index is compiled from the
   graph and is byte-identical on rebuild": meta holds the tool key, `IndexFile` writes by rename, a new scenario
   "Written by another build"). No test. Check: `openspec validate hodos-89-tool-key --strict`.
2. The tool key. Files: `build-tools/ClassesDigest` (new: a SHA-256 over the sorted relative paths and bytes of the
   class and resource folders given, then the file names of the jars given), `cli/build.gradle` (task `toolKey`, wired
   as `pitestDiff` is: its inputs each ring's main classes and resources and the runtime class path's jars, its output
   the resource `dev/hodos/cli/tool-key` in a folder of its own added to the main output), `cli/ToolKey` (new: the
   resource, a dash, `Runtime.version().feature()`; `development` when the resource is absent). Tests first,
   `ClassesDigestTest`: `aChangedClassFileChangesTheDigest`, `theSameClassesUnderAnotherFolderGiveTheSameDigest`,
   `aJarOfAnotherVersionChangesTheDigest`; `ToolKeyTest`: `theToolKeyIsTheBuildsDigestAndTheJavaFeatureVersion`.
   Check: `./gradlew :build-tools:test --tests '*ClassesDigestTest' :cli:test --tests '*ToolKeyTest'`.
3. The key in the meta. Files: `core/index/IndexMeta` (component `tool`, schema 4, in `hash()`), `adapter/index/FreshIndex`,
   `cli/Indexing` (hands `ToolKey` in). Tests first, `IndexMetaTest`: `anotherToolKeyGivesAnotherMetaHash`;
   `FreshIndexTest`: `anIndexWrittenByAnotherBuildIsRebuilt`; `IndexCommandTest`: `theIndexMetaHoldsTheToolKey`.
   Check: `./gradlew :core:test --tests '*IndexMetaTest' :adapter:test --tests '*FreshIndexTest' :cli:test --tests '*IndexCommandTest'`.
4. The write by rename. File: `adapter/index/IndexFile` (a temporary file in `.hodos/`, `Files.move` with
   `ATOMIC_MOVE`; on `AtomicMoveNotSupportedException` a move with `REPLACE_EXISTING`). Tests first, `IndexFileTest`:
   `aWriteLeavesNoTemporaryFileBesideTheIndex`, `aWriteOverAnIndexCutShortReplacesItWhole`.
   Check: `./gradlew :adapter:test --tests '*IndexFileTest'`, then the change archived and `./gradlew gate`.

Stream 2

5. The change and the new capability. Files: `openspec/changes/hodos-89-store/` (proposal; new capability `cache`, one
   requirement per step 6-8, each naming its class), `openspec/specs/README.md` (its row), `hodos.yml`
   (`code.governs.cache`: `core/cache/**`, `core/port/Cache.java`, `adapter/cache/**`, `adapter/java/DeclaredType*.java`).
   No test. Check: `openspec validate hodos-89-store --strict`.
6. The port and the folder. Files (new): `core/port/Cache` (`read(key)`, `write(key, payload)`, `finish()`),
   `core/cache/NoCache` (reads nothing, writes nothing), `adapter/cache/CacheFolder` (`.hodos/cache/<key>`: the key, the
   payload's SHA-256, the payload; written to a temporary file in the folder and renamed; a wrong key, hash or shape and
   any `IOException` on read is a miss; the first write adds a `.gitignore` holding `*` and a `CACHEDIR.TAG` with the
   signature line), `adapter/cache/package-info.java`, `core/cache/package-info.java`. Tests first, `CacheFolderTest`
   over `@TempDir`: `aWrittenEntryIsReadBack`, `anEntryCutShortReadsAsAMiss`, `anEntryWithOneByteChangedReadsAsAMiss`,
   `anEntryCopiedUnderAnotherKeyReadsAsAMiss`, `twoFoldersWritingOneKeyAfterBothMissedBothReadTheWholeEntry` (two
   instances over one folder, interleaved, no thread), `theFolderIgnoresItselfAndCarriesTheCacheTag`,
   `aReadAloneCreatesNoFolder`. Check: `./gradlew :adapter:test --tests '*CacheFolderTest'`.
7. Dropped by use. File: `adapter/cache/CacheFolder` (`finish()` writes `.hodos/cache/runs`: the keys this run read or
   wrote and those of the run before, by rename; an entry neither names is deleted; a run naming the same keys as the
   last one does not shift it; an unreadable `runs` deletes nothing). Tests first, `CacheFolderTest`:
   `anEntryNeitherOfTheLastTwoRunsUsedIsDeleted`, `anEntryTheRunBeforeUsedIsKept`,
   `theSameRunTwiceKeepsTheRunBeforeIt`, `anUnreadableRunsFileDeletesNothing`.
   Check: `./gradlew :adapter:test --tests '*CacheFolderTest'`.
8. Declared types per file. File (new): `adapter/java/DeclaredTypes` (the types of one path and text, each a name and
   its first and last line, in declared order; key: the tool key, `types`, the path, the text's hash; JavaParser only on
   a miss). `JavaSymbols` reads its types through it, built in `ConfigurationAssembly` over `NoCache` and `development`. Tests first, `DeclaredTypesTest` over a `FakeCache` of the port:
   `theStoredTypesOfAnUnchangedFileAreServed`, `aChangedTextIsParsedAgain`, `theSameTextUnderAnotherPathIsParsedAgain`,
   `aStoredPayloadThatIsNoTypeListIsParsedAgain`, `anotherToolKeyIsParsedAgain`.
   Check: `./gradlew :adapter:test --tests '*DeclaredTypesTest'`, then the change archived and `./gradlew gate`.

Stream 3

9. The flag and the wiring. Files: `openspec/changes/hodos-89-run/` (proposal; `cache` gains one requirement per step
   9-12), `cli/CacheOptions` (new mixin, `--no-cache`) in `CheckOptions`, `VerbOptions`, `IndexCommand`,
   `ExportLlmsTxtCommand`, `McpCommand`; `cli/CacheAssembly` (new: `NoCache` under the flag or a `development` tool key,
   else `CacheFolder`; calls `finish()` once the command printed), `adapter/java/JavaSymbols` (its types from
   `DeclaredTypes` since step 8: here it gets the run's `Cache` and tool key), `cli/ConfigurationAssembly`,
   `hodos.yml` (`code.governs.cache` gains `cli/src/main/java/dev/hodos/cli/Cache*.java`). Tests first,
   `CheckCommandTest`: `aCheckKeepsItsEntriesUnderTheTreesCacheFolder`, `noCacheReadsAndWritesNothingUnderTheCacheFolder`;
   `IndexCommandTest`: `noCacheStillWritesTheIndex`. Check: `openspec validate hodos-89-run --strict`, then
   `./gradlew :adapter:test --tests '*JavaSymbolsTest' :cli:test --tests '*CheckCommandTest' --tests '*IndexCommandTest'`.
10. The run key. Files: `core/cache/RunKey` (new record: the hash of the tool key, the configuration file's hash and
    the `IndexMeta` hash; `IndexMeta` already holds the profile's hash and each source's path and hash),
    `cli/ConfigurationAssembly.sources` (also every file a `layers.rules` glob and a `layers.proto` glob resolves to,
    and which configured source roots exist: today a changed descriptor set leaves the index fresh, a defect fixed here
    with its regression test verified red and its trailers). Tests first, `RunKeyTest`, one parameterized:
    `aChangeToAnyInputChangesTheRunKey` (the tool key, `hodos.yml`, the profile, a page's text, a page's path);
    `ConfigurationAssemblyTest`: `aChangedDescriptorSetMakesTheIndexStale`, `aSourceRootCreatedEmptyChangesTheSources`.
    Check: `./gradlew :core:test --tests '*RunKeyTest' :cli:test --tests '*ConfigurationAssemblyTest'`.
11. Whole-run findings. Files: `core/cache/AskedTree` (new `SpecTree` decorator: each `holds` path with its answer),
    `adapter/json/GateResultsJson` (new: each gate's findings and notices with the questions asked, written and read),
    `cli/GateRun` (a run of every gate reads one entry under the run key; it is served only when each recorded
    question answers the same today; `leaks` always runs and is never stored; a run of selected gates reads the entry
    and never writes it; the baseline, the exemptions and the exit code are computed as today). Tests first,
    `AskedTreeTest`: `everyPathAskedIsRecordedWithItsAnswer`; `GateResultsJsonTest`: `whatIsWrittenIsReadBackEqual`;
    `CheckCommandTest`: `aSecondCheckOverAnUnchangedTreePrintsTheSameFindingsAndNotices`,
    `aFileCreatedOutsideTheTreeWhereABrokenLinkPointedClearsItsFinding`, `aLeakTermAddedAfterAWarmRunIsReported`,
    `noCacheEntryHoldsALeakTerm`; `GateCommandTest`: `aSingleGateRunWritesNoRunEntry`.
    Check: `./gradlew :core:test --tests '*AskedTreeTest' :adapter:test --tests '*GateResultsJsonTest' :cli:test --tests '*CheckCommandTest' --tests '*GateCommandTest'`.
12. Advice. Files: `adapter/json/AdviceJson` (a read side), `cli/GateRun.advice` (an entry under the run key, read and
    written only while the live `leaks` gate reports nothing, so no entry derives from a term). Tests first,
    `AdviceJsonTest`: `whatIsWrittenIsReadBackEqual`; `AdviseCommandTest`:
    `aSecondAdviseOverAnUnchangedTreePrintsTheSameAdvice`, `adviceIsComputedAgainWhileALeakIsReported`.
    Check: `./gradlew :adapter:test --tests '*AdviceJsonTest' :cli:test --tests '*AdviseCommandTest'`, then the change
    archived and `./gradlew gate`.

Stream 4

13. Equal on every tree. Files: `cli/src/test/.../CacheAssemblyTest` (new), `cli/TestTreeBuilder` (`ownPages()`: hodos's
    `openspec/`, `docs/`, `backlog/`, root pages and `hodos.yml`), `gradle/test-data.tsv` if the parameter source
    passes its budget. Tests first, one parameterized over every folder of `.stand/` and every fixture of the built-in
    and the example profile: `anUncachedAColdAndAWarmRunPrintTheSame` (`check --format json`, `advise --format json`,
    `index`: standard output, standard error, exit code and the bytes of `.hodos/index.json`);
    `hodosOwnSpecsDocsAndBacklogReadTheSameWithAndWithoutTheCache`. A difference is a missing key input: fixed in
    `RunKey` or `AskedTree`, never baselined. Check: `./gradlew :cli:test --tests '*CacheAssemblyTest'`.
14. Equal after any edit, and after any damage. Files: `cli/CacheAssemblyTest`, `cli/TestTreeBuilder` (`temporary()`: a
    folder of its own, deleted on `close()`, since jqwik gives a property no `@TempDir`; `edited(kind, file)`: a page's
    text, a rename, a deletion, a declaration making another page's reference ambiguous, a file created where a broken
    link pointed, the profile, `hodos.yml`, a type's name in a source file, the leak terms; `damagedCache()`: every
    entry cut short, then one byte changed), `docs/rules/testing.md` (the one line on a property's folder). Tests
    first: the jqwik property `afterARandomEditToARandomFileTheCachedRunEqualsTheUncachedRun`;
    `aWarmCacheWithEveryEntryDamagedStillPrintsTheUncachedOutput`.
    Check: `./gradlew :cli:test --tests '*CacheAssemblyTest' --tests '*ConcurrentTestsTest'`.
15. The build. Files: `cli/build.gradle` (`ownTree` leaves out `.hodos/cache/**`; `checkOwn`, `indexOwn` and
    `adviseOwn` run cached, and pass `--no-cache` when `gradle.startParameter.rerunTasks`, which the release run and
    the nightly gate set), `gradle-plugin/HodosPlugin` (`treeFiles` leaves out `**/.hodos/cache/**`),
    `gradle-plugin/HodosCheckTask` (`@LocalState` on the cache folder), `openspec/changes/hodos-89-proof/` (proposal;
    `cache` gains the proof and the release-run requirement, `check` the plugin's input rule). Tests first,
    `OwnRunInputsTest`: `theCacheFolderIsNoInputOfTheCachedOwnTasks`, `aRerunOfEveryTaskRunsTheOwnTasksWithoutTheCache`;
    `HodosPluginTest`: `theCacheARunWritesLeavesTheTaskUpToDate`.
    Check: `./gradlew :cli:test --tests '*OwnRunInputsTest' :gradle-plugin:test`, then `./gradlew gate` twice: the
    second finds `checkOwn`, `indexOwn` and `adviseOwn` up to date.
16. The measurement. Files: `docs/measurements.md` (one dated section), `docs/research/caching.md` (the estimates of
    steps 3 and 4 of its build table replaced by a link to that section; the rows read on the plan's day). Runs, three
    each, processor time, on hodos and on jagt's `openspec/`: `check`, `advise` and `index` uncached, cold and warm;
    `check` with the declared types' entries deleted; two `hodos check` started together over an empty cache, their
    outputs compared with the uncached one. No test. An entry kind saving less than the spread of its three runs is
    removed with its class in this step. Check: `cli/build/install/hodos/bin/hodos check --no-cache .` and
    `cli/build/install/hodos/bin/hodos check .` print the same.
17. The records. Files: `docs/decisions/<next>-hodos-keeps-pure-results-between-runs.md` (what is kept, what never,
    the tool key as a resource, dropped by use; reopens on a measured stale answer), `docs/decisions/README.md`,
    `docs/decisions/0016-...md` (the cache folder as local state), `ARCHITECTURE.md` (a kind row `cache`; the own runs'
    cache in The build), `README.md` (`--no-cache`, `.hodos/cache/`), `docs/refresh.md` (the release gate runs
    uncached by `--rerun-tasks`). No test. Check: the change archived, `./gradlew gate --rerun-tasks`, `./gradlew pitest`
    on the changed lines, one review pass, the leak grep over `git diff --cached`.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Decided:
- Spec: the task names none; it continues `openspec/specs/index/spec.md#The index is compiled from the graph and is
  byte-identical on rebuild` and adds the capability `cache` (source: `spec-changes`, "A task names the requirement it continues").
- One commit and one change folder per stream, `hodos-89-<stream>`, as HODOS-83's archive is (source: `AGENTS.md`, Git).
- The tool key is a generated resource of `cli`, not a manifest attribute: tests, `checkOwn` and a native image run
  with no manifest (source: `cli/build.gradle`; GraalVM reachability metadata page).
- The tool key digests each ring's classes and resources and the runtime jars' file names; a jar's bytes are pinned by
  `gradle/verification-metadata.xml` (source: `docs/research/caching.md`, the ESLint and Prettier rows).
- No cache schema number: a changed entry format is a changed class, so a changed tool key.
- A build with no tool key (`development`) runs uncached.
- "Reported stale" is rebuilt, as a changed profile is: no new line of output (source: `index` spec).
- A write is `Files.move` with `ATOMIC_MOVE`; where unsupported, a move with `REPLACE_EXISTING` (source: JDK 25 `Files.move`).
- One entry per run holds every gate's result; a single-gate run reads it and never writes it.
- `leaks` runs on every run; advice is cached only while it reports nothing (source: `caching.md`, What is never kept).
- Two concurrent runs are pinned by two stores interleaved over one folder, no thread (`TestTimingTest`); two real
  processes are run once in the measurement step.
- The jqwik property takes its folder from `TestTreeBuilder`, one edit a try: jqwik has no `@TempDir`, its guide shows
  only a lifecycle hook (source: jqwik 1.10.2 user guide). `docs/rules/testing.md` gains the line.
- Hodos's own tree in the equivalence test is a copy of its specs, docs and backlog; the whole tree runs cached in
  `checkOwn`, `indexOwn` and `adviseOwn`.
- A release run is `--rerun-tasks`: the build then passes `--no-cache`; hodos itself knows no release (source: Gradle `StartParameter.isRerunTasks`).
- The own-run tasks leave the cache folder out of their inputs and declare no local state: three tasks share it. The
  plugin's one task declares `@LocalState` (source: Gradle 9.9.4 Incremental build).
- The MCP server's index held in memory is not in this task's What; it stays with the serving task.
- Steps 5 of the research note's build table (fragments on disk, early cutoff) are not built: unmeasured, high risk.
- The `cli` glob of `code.governs.cache` lands with `CacheAssembly` in step 9: a glob matching no file is an unresolved
  `governs` edge (`CodeFacts`).
- An entry's file is named by the SHA-256 of its key; the key line escapes a backslash and a line break, so any key is
  one line. `runs` names entry files, never keys, so it holds no path.
- No `runs` record and an unreadable one both delete nothing: the first run of a folder records itself only.
- `Sha256` in `core/cache` is the one hash of the cache; `IndexMeta` keeps its own until stream 1 settles `IndexMeta`.
- The three DeclaredTypes cases differing only in data (tool key, path, text) are one parameterized test
  (`docs/rules/testing.md`); `aFileIsReadAsItsTypesInDeclaredOrderEachWithItsLines` pins the parse itself.
- A failed cache write is an `UncheckedIOException` (`docs/rules/style.md`, Errors); a failed read is a miss.
- `JavaSymbols` reads its types through `DeclaredTypes` from step 8, over `NoCache`: `ConstructorsTest` wants every
  constructor called from production, and one parse in one class. `CacheFolder` gets its caller in step 9
  (`CacheAssembly`, which needs stream 1's `ToolKey`); until then `ConstructorsTest` names it alone.
- The flat index stood at 7998 of its 8000 tokens before this stream: five `profile` requirements open with a shorter
  first normative sentence, and the `cache` ones carry short titles and first sentences; it stands at 7999.

Evidence (all read 2026-12-24):
- `docs/research/caching.md`, the `index`, `check`, `advise` and `spec-changes` specs, `ARCHITECTURE.md`,
  `docs/rules/testing.md`, decisions 0009, 0012, 0016.
- JDK 25 `Files.move`: with `ATOMIC_MOVE` an existing target is replaced or an `IOException` thrown, implementation
  specific; `AtomicMoveNotSupportedException` when it cannot be atomic.
  https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/file/Files.html
- Gradle 9.9.4 Incremental build: `@LocalState` files are removed when the task is loaded from the cache; the page
  names no runtime API for local state (unverified whether `task.localState.register` is supported).
  https://docs.gradle.org/current/userguide/incremental_build.html
- Gradle `StartParameter.isRerunTasks`: "whether the cached task results should be ignored and each task should be
  forced to be executed". https://docs.gradle.org/current/javadoc/org/gradle/StartParameter.html
- Cache Directory Tagging: `CACHEDIR.TAG`, a regular file starting `Signature: 8a477f597d28d172789f06886806bc55`.
  https://bford.info/cachedir/
- jqwik 1.10.2 user guide: a per-try temporary file only through a `ResolveParameterHook` and a `Store`; no temporary
  folder parameter. Its stateful-testing section was not read (unverified), so the property uses plain arbitraries.
  https://jqwik.net/docs/current/user-guide.html
- GraalVM reachability metadata: a resource read by `getResourceAsStream` with a constant class and name is registered
  by itself; what an unregistered one returns is not said (unverified). https://www.graalvm.org/latest/reference-manual/native-image/metadata/

Risks:
- `CollaboratorsTest`: three constructor parameters and three code-base fields at most; `JavaSymbols`, `GateRun` and
  `FreshIndex` are at or near it, so the cache arrives inside an existing collaborator or a small record.
- `RingsTest`: `core/cache` imports the JDK alone; JSON and files stay in `adapter`; `RunKey` gets hashes, never a path.
- `ConcurrentTestsTest` and `TestMethodsTest`: the property's folder and edits live in the builder, or the rule test fails.
- `TestDataBudgetTest`: the parameter source over every stand tree may pass its budget: a row of `gradle/test-data.tsv`.
- `IndexMeta` schema 4 changes every stored index and any test pinning the meta's JSON; the tool key differs per build,
  so no test may hold it as a literal.
- A key input missed (a file a gate reads through `TreeFiles`, an environment variable, a source root's existence)
  serves a stale finding: step 13 is the guard, and it sees only what the stand plants.
- With a leak terms file, a warm `check` still builds the graph for `leaks`: the saving there is measured in step 16.
- Three own-run tasks may write one cache folder in parallel: safe by the rename, but a lost `runs` update delays a deletion.
- The cli test time: step 13 runs nine commands a tree; the test heap is 1 GB.
- HODOS-87 edits `McpCommand` and `VerbOptions`: whichever lands second rebases `--no-cache`.
- A native image built by HODOS-83 must still find the `tool-key` resource: its smoke test is run in step 15.

Decided while building stream 1:
- The tool key is defined in the `index` requirement on staleness, beside the profile's hash; the requirement on rebuild
  gains only the key and the rename: `openspec validate --strict` refuses a requirement text over 500 characters.
- `toolKey` digests `cli` and the modules of its `implementation` project dependencies, so a new ring is read without
  an edit; `ClassesDigest` runs from a `classesDigest` configuration of `build-tools`.
- `FreshIndex` takes the tool key by its constructor, a value, not a collaborator.
- `theIndexMetaHoldsTheToolKey` sits in `IndexingTest`, not `IndexCommandTest`: PMD's `TooManyMethods` refuses a twelfth.
- The temporary index is `index.<random>.tmp` beside it, not `Files.createTempFile`, whose file is owner-only on POSIX.
- The two `IndexFileTest` cases pin the rename but pass against a direct write too: a JDK write takes no injected fault.
- One SHA-256 helper later: `IndexMeta.sha256` (core) and stream 2's `core/cache/Sha256` become one when stream 2 lands;
  `ClassesDigest` keeps its own, as `build-tools` sees no ring.
Decided while building stream 3:
- The run cache's command cases sit in `CachedGatesTest`, not `CheckCommandTest`, `AdviseCommandTest` or
  `GateCommandTest`: PMD's `TooManyMethods` refuses a twelfth.
- `RunKeyTest` varies the key's three inputs; a profile, a page's text or path reach it through the meta hash
  (`IndexMetaTest`): a `core/cache` test naming `IndexMeta` is a package cycle (`RingsTest`).
- What a run keeps is decided in `cli/CachedGates`; `GateRun` stays a record holding it.
- The advice key is the run key and the kept findings' hash, so a changed `holds` answer changes it; advice asks no `holds`.
- A run of selected gates is served only by an entry holding each of them.
- A descriptor set enters the sources as Base64; an existing source root as `<root>/` with no text.
- `nav` and `proof` run uncached (`CacheAssembly.off()`), outside this task's What; `review` and `check meaning` take
  the flag through `CheckOptions`. The MCP server ends its cache after each answer.
- `adviseLeavesEveryFileOfTheTreeUnchangedAndExitsZero` compares the tree's files outside `.hodos/`: the cache is hodos's state.
- `IndexMeta` and `FindingsSarif` hash through `core/cache/Sha256`: one SHA-256 code outside `build-tools`.
- `cache` gains two requirements for steps 9-12, not four, and three `cache` summaries open shorter: the flat index
  stood past its 8000-token cap.
<!-- SECTION:NOTES:END -->
