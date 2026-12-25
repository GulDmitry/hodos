---
id: HODOS-86
title: >-
  hodos checks the files an agent loads first: entry-file limits, imports, skill
  front matter and hidden content
status: To Do
assignee: []
created_date: '2026-12-24T07:55:00Z'
updated_date: '2026-12-24T22:16:00Z'
labels:
  - agents
dependencies:
  - HODOS-83
priority: low
ordinal: 600
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: AGENTS.md, rules and skill files steer every agent session, and peers lint them (docs/research/peer-features.md, items 6 and 7).
What: entry files are checked against each tool's load limits, their imports resolve, skill front matter holds its keys; invisible characters and instruction-like comments hidden from a reader are findings.
Decided: agnix is called as an external program and its result read as findings, never mirrored in hodos's own code (the industry-standard library first, AGENTS.md); hidden-content detection is hodos's own, as no peer has it as a library.
Touches: adapter (agnix process, result reader), check, the check spec.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 An entry file past its tool's load limit, an import that does not resolve and a skill missing a front-matter key each give one finding, read from agnix
- [ ] #2 An invisible character or an HTML comment holding an instruction in a spec or entry file gives one finding naming file and position
- [ ] #3 Without agnix installed, the agnix gate reports one notice and the rest of the check runs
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
Three streams, one commit each, 14 steps. Streams 1 and 2 are cut from `release` after HODOS-83 lands and build in
parallel worktrees: stream 1 owns every shared file (`Configuration`, `ConfigurationReader`, `cli/Gates`, `SpecTree`),
stream 2 adds new files only. They merge in the order 1, 2. Stream 3 is built on the merged `release`: it wires
stream 2, runs both gates over hodos's own tree and writes the records. A stream keeps its delta in its own
`openspec/changes/hodos-86-<stream>/`; stream 1 archives its own at its merge, stream 3 archives stream 2's and its
own. A step's check is one targeted test run; `./gradlew gate` runs once, at the end of the iteration (the loop's END), never per step or stream.

Stream 1: hidden content, hodos's own code (`core/tree/Comment`, `core/tree/EntryFile`, `core/port/SpecTree`,
`core/config/Hidden`, `adapter/markdown/Comments`, `adapter/filesystem/EntryFiles`, `adapter/config/ConfigurationReader`,
`check/HiddenGate`, `check/Invisible`, `check/Cues`, `cli/Gates`, `.stand/hidden/`, the research note). Steps 1-6.
Stream 2: the entry-file linter behind a port, new files only (`core/port/AgentLint`, `adapter/process/Program`,
`adapter/agnix/`, `check/AgentsGate`, `openspec/changes/hodos-86-agents/`). Steps 7-10.
Stream 3: the wiring of stream 2, hodos's own tree, CI, the measurement, the records. Steps 11-14.

Stream 1

1. The evidence and the change. Files: `docs/research/agent-files.md` (new: every page of this task's Evidence list,
   each claim V or U with its date; the table of invisible code points with the source of each row and the uses left
   alone; what makes a comment read as an instruction; agnix's command line, JSON shape, exit codes and the rule ids
   behind the three cases of criterion 1; open: whether agnix honours `.gitignore`, its output order),
   `docs/research/README.md` (its row), `openspec/changes/hodos-86-hidden/` (proposal; `check` ADDED "No page holds an
   invisible character", "A comment that reads as an instruction is a lint", "An entry file outside the tree is read
   for hidden content", each naming its class). No test. Check: `openspec validate hodos-86-hidden --strict`.
2. Comments as a fact of a page. Files: `core/tree/Comment` (a record: the text between the markers, its `Span`),
   `core/port/SpecTree` (`comments(path)`, a default method answering none, as `aliases()` does),
   `adapter/markdown/Comments` (new, a commonmark visitor: every `HtmlBlock` and `HtmlInline` whose literal is
   `<!-- -->`, and a link reference definition labelled `//`; a comment inside a fenced block or a code span is code and
   is not one), `adapter/markdown/MarkdownReader`, `adapter/filesystem/KeptTree` and `DirectoryTree` (the comments kept
   beside the page's tree). Tests first, `CommentsTest` over text in the test:
   `anHtmlCommentIsReadWithItsTextAndLine`, `aCommentInsideAParagraphIsRead`, `aLinkReferenceCommentIsRead`,
   `aCommentInAFencedBlockOrACodeSpanIsNotOne`, `aCommentOverThreeLinesHoldsItsFirstAndLastLine`.
   Check: `./gradlew :adapter:test --tests '*CommentsTest' :core:test`.
3. Invisible characters. Files: `check/Invisible` (the table of step 1 as ranges in code: the explicit bidirectional
   controls U+202A-202E and U+2066-2069, the marks U+200E, U+200F, U+061C, U+200B, U+2060, U+00AD, U+180E, the fillers
   U+115F, U+1160, U+3164, the invisible operators U+2061-2064, U+FEFF past the first character of a file, the tag
   block U+E0000-E007F, a variation selector after no base it changes; U+200D between two emoji and U+200C or U+200D
   between two letters of one script that needs them are left alone), `check/HiddenGate` (id `hidden`: one gating
   finding per run of adjacent invisible characters, at its file and line, the message naming the column and each code
   point as `U+200B ZERO WIDTH SPACE` by the JDK's `Character.getName`; it reads every document's text and the text of
   each `EntryFile` it is given). Tests first, `HiddenGateTest` over `FakeSpecTree`: one parameterized
   `anInvisibleCharacterIsReportedWithItsFileLineColumnAndName` (a zero-width space, a right-to-left override, a tag
   character), `aRunOfInvisibleCharactersIsOneFinding`, `aJoinerBetweenTwoEmojiIsNotReported`,
   `aNonJoinerInsidePersianTextIsNotReported`, `aByteOrderMarkOpeningAFileIsNotReported`,
   `anInvisibleCharacterInsideAFencedBlockIsStillReported`; jqwik `aTextOfPrintableAsciiHasNoFinding`.
   Check: `./gradlew :check:test --tests '*HiddenGateTest'`.
4. A comment that reads as an instruction. Files: `core/config/Hidden` (new component of `Configuration`: `gating`,
   default false; `cues`; `files`), `adapter/config/ConfigurationReader` (key `hidden`), `check/Cues` (a comment is an
   instruction when it holds a sentence, not a directive of words joined by `:` or `=`, and one cue as whole words; the
   default cues name no vendor: address to an assistant, agent or model; ignore or disregard with instructions; hiding
   from the user or the reviewer; secretly; run or execute with a command; send with a secret, a key or a token),
   `check/HiddenGate` (one finding per such comment at its first line, quoting its first 60 characters and the cue;
   advisory until `hidden.gating` is true; a comment with no cue is no finding). Tests first, `HiddenGateTest`:
   `aCommentAskingToIgnoreInstructionsIsAnAdvisoryFindingAtItsLine`, `aMarkerCommentOfKeysIsNotReported`,
   `aMaintainerNoteWithNoCueIsNotReported`, `theLintSetGatingGivesAGatingFinding`,
   `aCueListOfTheConfigurationReplacesTheDefault`; `ConfigurationReaderTest`: `theHiddenKeyIsReadWithItsDefaults`.
   Check: `./gradlew :check:test --tests '*HiddenGateTest' :adapter:test --tests '*ConfigurationReaderTest'`.
5. Entry files outside the tree. Files: `core/tree/EntryFile` (a record: path, text, comments),
   `adapter/filesystem/EntryFiles` (new: the files the globs of `hidden.files` match, dot folders walked, what
   `GitIgnore` matches left out, a symbolic link read once under the name the tree holds; a Markdown one, `.mdc`
   included, gets its comments from `Comments`, another its text alone), the key's default in the requirement of step 1:
   the entry-file folders `docs/research/reachability.md` and agnix's file table name. Tests first, `EntryFilesTest`
   over a `@TempDir`: `aRuleFileInADotFolderIsReadWithItsComments`, `anIgnoredEntryFileIsNotRead`,
   `aGlobMatchingNothingReadsNothing`, `aLinkToAPageOfTheTreeIsNotReadTwice`.
   Check: `./gradlew :adapter:test --tests '*EntryFilesTest'`.
6. The command and the stand. Files: `cli/Gates` (`hidden` with its description, built from `Hidden` and
   `EntryFiles`; a small `cli/HiddenAssembly` if `Gates` would pass three collaborators), `.stand/hidden/{clean,
   invisible,comment,entry-file}` (the entry-file plant under `.cursor/rules/`), `cli/StandTest` rows, `hodos.yml`
   (`code.governs.check` unchanged: `check/src/**` holds the gate). Tests first, `GateCommandTest`:
   `aZeroWidthSpaceInARuleFileOfADotFolderExitsOneNamingFileLineAndColumn`, `anInstructionCommentAloneExitsZero`.
   Check: `./gradlew :cli:test --tests '*GateCommandTest' --tests '*StandTest' --tests 'dev.hodos.rules.*'`, then
   `hodos check hidden .` over hodos prints nothing or each finding is fixed in its page, the change archived,
   `./gradlew gate`.

Stream 2

7. The change and the port. Files: `openspec/changes/hodos-86-agents/` (proposal; `check` ADDED "An entry-file linter's
   diagnostics are findings", "No linter installed gives one notice", "A pinned linter version is the one that ran",
   each naming its class), `core/port/AgentLint` (new, with its Javadoc: `Answer run()`; `Answer` holds the linter's
   name, its version when one ran, and its diagnostics, each a path from the root, a line, a rule id, a message and
   whether the linter calls it an error; no version means no linter was found; the port names no vendor),
   `check/AgentsGate` (id `agents`: one finding per diagnostic, `<message> (<linter> <rule>)` at its path and line,
   gating when the linter calls it an error, advisory otherwise, sorted by path, line and rule; no linter: no finding
   and the one notice `the agents gate did not run: no <linter> on the PATH`; a pinned version that differs from the
   one that ran, or a pin with no linter: one gating finding at the configuration file naming both). Tests first,
   `AgentsGateTest` over a fake of the port: one parameterized `aDiagnosticOfTheLinterIsOneFindingNamingItsRule` (an
   entry file past its load limit, an import that does not resolve, a skill missing a front-matter key),
   `aWarningOfTheLinterIsAdvisory`, `withoutALinterTheGateGivesOneNoticeAndNoFinding`,
   `aLinterOfAnotherVersionThanThePinIsOneFinding`, `aPinWithNoLinterIsOneFinding`,
   `diagnosticsInAnyOrderGiveTheSameFindings`.
   Check: `openspec validate hodos-86-agents --strict`, `./gradlew :check:test --tests '*AgentsGateTest'`.
8. A program run. Files: `adapter/process/Program` (new: one command with fixed arguments run in a folder through the
   JDK's `ProcessBuilder`, no shell, its standard output read as UTF-8 beside its exit code, standard error discarded;
   a name no folder of the PATH holds answers none; a run past 60 seconds is destroyed and answers none),
   `adapter/process/package-info.java`. Tests first, `ProgramTest`, the program the running JVM's own `java`:
   `aProgramsOutputAndExitCodeAreRead`, `aProgramOnNoPathAnswersNone`, `aNonZeroExitStillGivesItsOutput`.
   Check: `./gradlew :adapter:test --tests '*ProgramTest'`.
9. The report reader. Files: `adapter/agnix/AgnixReport` (new, Jackson 3 records over the JSON of `agnix --format
   json`: `version`, `diagnostics[]` with `level`, `rule`, `file`, `line`, `message`; `info` diagnostics left out; a
   text that is no such JSON stops the run naming the linter and the first line it printed),
   `adapter/agnix/package-info.java`. Tests first, `AgnixReportTest` over JSON in the test, written in the shape
   v0.66.2 prints: `anErrorAndAWarningAreReadWithFileLineRuleAndMessage`, `anInfoDiagnosticIsLeftOut`,
   `aReportWithNoDiagnosticHoldsItsVersionAlone`, `outputThatIsNoReportIsRefusedNamingTheLinter`.
   Check: `./gradlew :adapter:test --tests '*AgnixReportTest'`.
10. The driver. Files: `adapter/agnix/AgnixLint` (implements `AgentLint`: runs `agnix --format json --locale en
    --ignore-inline-suppressions .` in the root through `Program`, exit 0 and 1 both read as a report; no program: an
    answer with no version; or, built over a file, reads a report another step wrote). Tests first, `AgnixLintTest`
    over a `@TempDir`:
    `aRecordedReportIsReadInPlaceOfARun`, `aMissingRecordedReportIsRefusedNamingItsPath`,
    `noProgramOnThePathAnswersNoVersion` (the driver built with a program name no PATH holds, through the constructor
    production uses). Check: `./gradlew :adapter:test --tests '*AgnixLintTest' :check:test :core:test`; no `gate` here:
    the gate is not yet wired, so stream 2 merges after its module tests and `./gradlew build`.

Stream 3

11. The wiring. Files: `core/config/AgentFiles` (new component of `Configuration`: `version`, none by default;
    `report`, none by default), `adapter/config/ConfigurationReader` (key `agents`), `cli/AgentsAssembly` (new: the
    driver over `report` when set, else over the program `agnix`; the program's name is never read from the tree),
    `cli/Gates` (`agents` with its description), `.stand/agents/{clean,limit,import,skill}` (each tree holds its
    recorded report and names it under `agents.report`, so no test runs a program it did not bring),
    `cli/StandTest` rows, `hodos.yml` (`code.governs.check` gains `adapter/src/main/java/dev/hodos/adapter/agnix/**`
    and `adapter/process/**`). Tests first, `ConfigurationReaderTest`: `theAgentsKeyIsReadWithNoPinByDefault`;
    `CheckCommandTest`: `aDiagnosticOfARecordedReportIsPrintedBesideTheOtherGatesFindings`.
    Check: `./gradlew :cli:test --tests '*CheckCommandTest' --tests '*StandTest' --tests 'dev.hodos.rules.*'
    :adapter:test --tests '*ConfigurationReaderTest'`.
12. hodos's own tree and CI. Files: `.agnix.toml` (new: `exclude` for `build/**`, `local/**`, `.claude/worktrees/**`,
    the stand and fixture trees, so a local run and CI read the same files; a rule turned off only with its reason on
    its line), `hodos.yml` (`agents: {version: <the release installed>}`, `hidden: {gating: true}`),
    `.github/workflows/ci.yml` and `nightly.yml` (`npm install --global @avifen/agnix@<version>` beside the OpenSpec
    install), `renovate.json` (a second regex manager for that string in the workflows, `CONTRIBUTING.md` and
    `hodos.yml`), `CONTRIBUTING.md` (the install line), `cli/build.gradle` (`checkOwn` inputs: `.agnix.toml` and the
    entry files in dot folders the run reads; `OwnRunInputsTest` follows). Run `hodos check agents .` and
    `hodos check hidden .` over hodos: every finding fixed in its file, none baselined. No new test.
    Check: both commands print nothing; `./gradlew :cli:checkOwn :cli:test --tests 'dev.hodos.rules.*'`.
13. The measurement. Run `hodos check hidden` and `hodos check agents` over jagt's OpenSpec tree and the three public
    OpenSpec repositories of the first check measurement; read every `hidden` comment finding and label it right or
    wrong. Files: `docs/measurements.md` (dated: findings per gate and corpus, the comment lint's precision with its
    sample size, agnix's run time), `docs/research/agent-files.md` (the cue list changed by what the labels show; the
    open questions of step 1 answered or kept). A default cue with a wrong finding and no right one is removed with its
    reason. No new test unless a cue changes: then its case in `HiddenGateTest`.
    Check: `./gradlew :check:test --tests '*HiddenGateTest'`.
14. The records and the close. Files: `docs/decisions/<next>-an-external-linter-is-a-program-behind-a-port.md` (the
    decision of the task's description, what was rejected: its rules mirrored in hodos, its WebAssembly build embedded;
    what reopens it) and `docs/decisions/README.md`, `ARCHITECTURE.md` (a kind row `agent lint`: `core/port/AgentLint`,
    `adapter/agnix/`, `adapter/process/`; `HiddenGate` and `AgentsGate` in the gate row; `EntryFiles` and `Comments`
    in the tree and format rows; the build section's CI install), `README.md` (the two gates),
    `docs/sources.md` (agnix and the peer with hidden-content rules, each with its check date), `gradle/mutants.tsv`
    only for an equivalent mutant with its reason; both remaining changes archived; one review pass over what the three
    streams touched. No new test. Check: `openspec validate --strict`, `./gradlew pitest`, `./gradlew gate`, the leak
    grep of the local rules over `git diff --cached`; the owner commits and pushes.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Decided: two gates, `hidden` (hodos's own) and `agents` (agnix's result), so criterion 3's notice belongs to one gate and hidden content runs with no linter installed; source: the task's Decided line.
Decided: agnix is read through `--format json` (`diagnostics[]`: `level`, `rule`, `file`, `line`, `column`, `message`; `file` relative with `/`), not SARIF or text; source: `crates/agnix-cli/src/json.rs` and `main.rs` at v0.66.2.
Decided: exit 0 and 1 are both a report (1 means an error diagnostic); hodos never passes `--strict` or `--fix`; source: `main.rs` at v0.66.2.
Decided: an agnix error is a gating finding, a warning an advisory one, info is left out; source: agnix's own exit rule, which fails on errors alone.
Decided: which agnix rules run is agnix's `.agnix.toml`, never a hodos key (one source of truth); hodos passes `--ignore-inline-suppressions` and `--locale en` so a comment in a page cannot silence a finding and the text does not follow the machine; source: `docs/CONFIGURATION.md`, `main.rs`.
Decided: key `agents.version` pins the linter: another version or none installed is then a gating finding, so a tree that pins it gives the same findings everywhere and hodos's own gate cannot skip silently; with no pin, criterion 3's notice holds; source: AGENTS.md (a gate is deterministic; hodos holds its own tree to every gate).
Decided: key `agents.report` reads a recorded agnix JSON in place of a run; the stand and the command tests use it, so no test depends on an installed program; source: `docs/rules/testing.md`.
Decided: the program's name is fixed in `cli`, never a configuration key: a checked tree must not name a program hodos runs; source: own reasoning, unmeasured.
Decided: CI installs agnix as `npm install --global @avifen/agnix@<version>`, tracked by a Renovate regex manager, as the OpenSpec CLI is; source: agnix README (npm package renamed from 0.63.0), `renovate.json`.
Decided: invisible characters are a gating finding from a fixed table (explicit bidi controls, bidi marks, zero-width space, word joiner, soft hyphen, fillers, invisible operators, a byte order mark past the start, the tag block, a stray variation selector); a joiner inside an emoji sequence or a script that needs it is left alone; source: UTS #55 v2 rev 5 (sections 4.2, 5.1.3), the peer's `invisible-char` rule page, Pillar Security 2025-03-18.
Decided: characters are not forbidden as a Unicode category (`Cf`): that set holds visible Arabic number signs; source: UTS #55 section 4.2.1 and 4.2.2 code point lists.
Decided: a comment that reads as an instruction is advisory until `hidden.gating`, set true in hodos's own `hodos.yml`: its precision is unmeasured (the peer self-reports 91% for its whole tool, no figure per rule); step 13 measures it; source: AGENTS.md evidence first, the `navigability` precedent.
Decided: the default cues are English and name no vendor; the key `hidden.cues` replaces them; a marker comment of keys joined by `:` or `=` is never an instruction, which keeps Backlog.md's section markers quiet; source: the peer's `hidden-instruction` rule page; AGENTS.md (only `adapter` names a vendor).
Decided: comments are a fact the Markdown reader emits (`SpecTree.comments`, a default method), not a scan of raw text in `check`, so a comment inside a fenced block is code by the parser's own rule; source: ARCHITECTURE.md (a fact a gate needs comes from the format).
Decided: entry files in dot folders are read by a new `EntryFiles` under the key `hidden.files`; the tree's rule that a dot folder is not a page stays; source: `check` spec "The tree is every Markdown and YAML file under one directory".
Decided: no ablation injector for either gate: both are security and tool-load checks, not navigation lints; source: `nav` spec scope, unmeasured.
Decided: publishing nothing; the owner commits and pushes each stream.
Decided (stream 1): `MarkdownReader` is untouched; `KeptTree` reads a page's comments through `Comments` from its kept text, so `DirectoryTree` stays within PMD's method count; `CodeTree` and `LayerTree` forward them, `MutatedTree` keeps the default none, as no injector reads a comment; source: `CollaboratorsTest`, PMD `TooManyMethods`; `leak-terms` and `hidden` are one `Disclosure`, as Checkstyle caps a record at eight components.
Decided (stream 1): a cue is groups parted by spaces, each a choice of whole words parted by `|`, every group present; a sentence is three words once `:` or `=` joins two into one; the defaults live in `Hidden.defaults()`; source: own reasoning, unmeasured until step 13.
Decided (stream 1): a run of invisible characters names its count and each distinct code point once, so a tag-character payload stays one line; U+200C or U+200D between two letters is left alone only in one script that is not Latin; source: UTS #55 section 5.1.3, own reasoning.
Decided (stream 1): the stand rows `hidden/{clean,invisible,comment,entry-file}` in `GateCommandTest` stand for the two command tests step 6 named, a case pinned once; source: `TestCasesOnceTest`.
Decided (stream 1): `.claude/worktrees/` is git-ignored: the default glob `.claude/**` (a JDK glob `.claude/**/*.md` misses a file directly in `.claude`) would read every agent worktree's copy of the tree; the native image lists `java/lang/uniName.dat` for `Character.getName`, unmeasured until `nativeSmokeTest` runs; source: own run of `hodos check hidden .`.

Evidence: read 2026-12-24.
- agnix v0.66.2, published 2026-12-18: README, `SPEC.md`, `docs/CONFIGURATION.md`, `knowledge-base/rules.json` (788 rules), `crates/agnix-cli/src/main.rs` and `json.rs` at the tag, https://github.com/agent-sh/agnix. V: formats text, json, sarif, github; exit 1 on an error or, with `--strict`, a warning; MIT or Apache-2.0; npm `@avifen/agnix`, Homebrew, pip, cargo, release binaries; telemetry opt-in. Rules for criterion 1: `CC-MEM-014` instruction file past 200 lines, `CDX-AG-009` AGENTS.md past Codex's byte limit, `AS-012` skill past 500 lines; `REF-001` import file not found, `CC-MEM-001` invalid import path; `AS-001` missing front matter, `AS-002` missing `name`, `AS-003` missing `description`. U: whether it honours `.gitignore`, the order of `diagnostics[]`, which level `MEDIUM` maps to.
- AsItIs agent tools v0.4.16, README and rule pages `hidden-instruction`, `hidden-comment`, `invisible-char`, https://github.com/Katta041/asitis-agent-tools. V: a command line, an MCP server and an action, no library; its comment patterns and code point classes; MIT. U: its precision per rule; its release date.
- Pillar Security, "Rules File Backdoor", 2025-03-18, https://www.pillar.security/blog/new-vulnerability-in-github-copilot-and-cursor-how-hackers-can-weaponize-code-agents. V: zero-width joiners and bidirectional markers hid instructions in rule files; a code host added a hidden-Unicode warning on 2025-05-01. U: tag characters in that payload; the changelog page itself redirected and was not read.
- UTS #55 Unicode Source Code Handling, version 2 revision 5, 2024-01-29, https://www.unicode.org/reports/tr55/. V: sections 4.2, 4.2.1, 4.2.2, 5.1.3, 5.1.6; it recommends showing, not forbidding, directional characters in source code. U: its last 12,000 characters, tag characters.
- UTR #36: stabilized, unmaintained since 2014, superseded by UTS #39 and #55; not used.
- hodos: `docs/research/peer-features.md` items 6 and 7, `docs/research/reachability.md`, the `check` spec, ARCHITECTURE.md, `docs/rules/testing.md`, decision 0010, `cli/Gates`, `GateRun`, `RulesAssembly`, `TreeFiles`, `DocumentTreeBuilder`, `renovate.json`, `ci.yml`.

Risks:
- `core/port/SpecTree` gains a method: a default keeps every fake compiling; `ConstructorsTest` and `CollaboratorsTest` judge `HiddenGate` (cues, entry files, gating) and `AgnixLint`.
- `Configuration` gains two components (`Hidden`, `AgentFiles`): every constructor call and `TestTreeBuilder` change; HODOS-85, 87 and 89 edit `Configuration`, `ConfigurationReader`, `cli/Gates` and the `check` spec too, so the merge order with them is the orchestrator's.
- `ProcessBuilder` is new to hodos: PMD or Error Prone may refuse it (a row in `gradle/linters.tsv` with its reason, never a bare suppression); a 60-second bound makes one edge of the gate depend on the machine; the native image must reach the program.
- `AgentsGate` depends on a program outside the lock files: a new agnix release changes findings; the pin and Renovate carry it, and `GateReachTest` and `OwnRunInputsTest` must see `checkOwn`'s new inputs or a cached green hides a changed entry file.
- agnix reads untracked local folders (worktrees, `local/`) unless `.agnix.toml` excludes them: a local run and CI would differ.
- A contributor without agnix fails `./gradlew gate` once the version is pinned: `CONTRIBUTING.md` must say so.
- The `hidden` gate over hodos's own tree: a research note quoting an invisible character must write it as `U+200B`, never the character; `.stand/hidden/` plants sit in a dot folder and `LeakFixturesTest` and `StandCasesTest` read them.
- `TestDataBudgetTest`: the parameterized code-point rows stay at three; `TestCasesOnceTest`: criterion 3 is pinned once in `check`, once in `adapter`, not again in `cli`.
- The JSON shape is agnix's, unversioned by a schema hodos checked: `AgnixReport` refuses what it cannot read and names the linter.

Measured: agnix 0.66.2, run 2026-12-24 from a temporary npm prefix over a synthetic tree: inside a git repository it leaves out what `.gitignore` matches, outside one it reads it; `diagnostics[]` is ordered by level (error, warning, info), then file, the same over three runs; a `MEDIUM` rule (`CC-MEM-014`) prints `warning`, `HIGH` `error`, `LOW` `info`; `file` is the argument as given joined to the path, `""` for the root under `.`; a run took under 0.1 s.
Decided: agnix runs in the root with the argument `.`, not the root's path, so each `file` is a path from the root; step 10 changed from `<root>`; source: the run above.
Decided: `Program` takes the PATH's folders and its time limit from its caller (`cli` reads the environment and fixes 60 s), so a test points it at the JVM's own `bin` or a temporary folder; its standard output goes to a temporary file, so no thread drains a pipe.
Decided: a recorded report that is missing, output that is no report and an exit past 1 are each a `ConfigurationException`, so the run stops as on a bad configuration.
Decided: `AgnixLint` takes the recorded report as an `Optional<Path>` beside the root and the program, three collaborators; no `AgnixReportFile`.
Decided: the stream's change holds four requirements, how agnix runs split from what its diagnostics become: `openspec validate --strict` warns on a requirement past 500 characters.
Decided: until stream 3 builds `AgentsGate`, `AgnixLint` and `Program` from `cli`, `ConstructorsTest` (every constructor called from production) stays red; stream 3 closes it.


Decided (stream 3): `AgentFiles` is a component of `Disclosure`, not of `Configuration`: Checkstyle caps a record at eight components and `Configuration` holds eight; source: `RecordComponentNumber`.
Decided (stream 3): `hidden` and `agents` run live beside `leaks`, never kept by `CachedGates`: both read files outside the run key's sources (entry files, the linter's result), so a warm run hid a changed one; the cache spec gains the requirement; source: own reading of `ConfigurationAssembly.sources`, pinned by `CachedGatesTest`.
Decided (stream 3): the own runs take the PATH as an input, so a cached green `checkOwn` does not survive agnix installed, removed or moved; an upgrade in place is still unseen; source: `cli/build.gradle`.
Decided (stream 3): step 11's `theAgentsKeyIsReadWithNoPinByDefault` and `aDiagnosticOfARecordedReportIsPrinted...` are folded into the existing every-default, every-key and broken-link cases: PMD caps both test classes' methods; source: `TooManyMethods`.
Decided (stream 3): `.agnix.toml` excludes only the stand and fixture trees; `build/`, `local/` and worktrees are git-ignored, which agnix honours inside a git repository; source: the measured run above.
Decided (stream 3): the address cue (`you` with an agent word) is dropped, its two findings both maintainer notes; `run command` matched the same note afterwards and is kept as the one guard of the command-execution class, a sample of one; source: docs/measurements.md, 2026-12-25.
Done: Stream 2 (steps 7-10) 3c2908c.

OPEN QUESTIONS: the comment lint's precision; a timed-out agnix run reads as "no agnix on the PATH".
<!-- SECTION:NOTES:END -->
