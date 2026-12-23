---
id: HODOS-3
title: >-
  Documents, anchors and links are facts of the graph and the links gate reads
  them
status: Done
assignee: []
created_date: 2026-12-23 10:00
updated_date: '2026-12-23T12:03:00Z'
labels:
  - graph
dependencies:
  - HODOS-1
  - HODOS-2
priority: high
ordinal: 3000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: the links gate reads its own model today; a second model beside the graph is a second source of truth.
What: MarkdownReader emits document nodes, anchors and links edges with span and link text into the graph; LinksGate reads the graph; Document and Link leave core. No finding changes; the requirement `A gate reads the graph` gains its anchor through `openspec/changes/hodos-3/`.
Spec: openspec/specs/check/spec.md#A gate reads the graph
Evidence: docs/decisions/0008-one-typed-graph-built-by-format-profiles.md; docs/research/retrieval.md, Compiled structure (edges carry source location and link text)
Touches: core/src/main/java/dev/hodos/core/, adapter/src/main/java/dev/hodos/adapter/markdown/, check/src/main/java/dev/hodos/check/LinksGate.java
Done: ./gradlew :check:test :adapter:test :cli:test
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 WHEN a document links another THEN the graph holds one links edge with its span and its link text
- [x] #2 WHEN a page links a missing file or a missing heading THEN the finding is the one the links gate printed before, character for character
- [x] #3 WHEN the change is done THEN every scenario test of the links and anchor requirements is green and unchanged
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 Behaviour change: openspec change validated --strict, archived in the task's commit; a built requirement names its code anchor
- [x] #2 ./gradlew gate exits 0, run for real: a cached green is not a run
- [x] #3 Every acceptance criterion is a test named as its case; ./gradlew pitest survivors on the changed lines killed or their reason said
- [x] #4 Bug: regression test verified red, Case trailer
- [x] #5 Decision record for an architectural decision; README and ARCHITECTURE.md state updated for a new capability
- [x] #6 One review pass over what this task touched
- [x] #7 git diff --cached names no user, employer, ticket, machine or home path
- [x] #8 One commit; every branch, log and temporary file this task created removed
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Pin today's output before any change. Files: `cli/src/test/java/dev/hodos/cli/CheckLinksCommandTest.java`. Tests first, green on the old code and never edited again in this task: `aLinkToMissingHeadingIsPrintedNamingTheDocumentItMisses` (WHEN `docs/README.md` links `rules/style.md#Comments` on line 3 and that page holds only `## Comments` THEN standard output holds ``docs/README.md:3: link `rules/style.md#Comments` reaches no heading `Comments` in docs/rules/style.md [links]`` and the exit code is 1); `aDestinationNoReaderCanFollowIsPrinted` (WHEN a page links `<read me.md>` THEN ``link `read me.md` is not a link a reader can follow``); `brokenLinksAreListedByPageThenLine` (WHEN `a.md` breaks on lines 1 and 4 and `b.md` on line 2 THEN three lines in that order). Check: `./gradlew :cli:test --tests '*CheckLinksCommandTest'`.
2. An edge records what was written and what is read. Test first, red: `core/src/test/java/dev/hodos/core/graph/GraphBuilderTest.java`, `twoLinksOfOneLineToOneTargetStayTwoEdgesOrderedByWhatWasWritten` (WHEN one line links one target twice with two texts THEN the graph holds both edges, equal whatever the fragment order). Files: `core/src/main/java/dev/hodos/core/graph/Edge.java` becomes `Edge(from, kind, to, span, reference, text)`, its order extended by `reference`, then `text`; the existing `new Edge(` sites of `GraphBuilderTest` gain both arguments. Check: `./gradlew :core:test`.
3. A fragment carries parse diagnostics. Test first, red: `GraphBuilderTest`, `aDiagnosticOfFragmentReachesTheGraphBesideTheDuplicateIds` (WHEN a fragment holds one diagnostic and two nodes share an id THEN the graph holds both diagnostics, sorted by first span). Files: `Fragment.java` (`Fragment(nodes, edges, diagnostics)`), `GraphBuilder.java`, `Graph.java` (diagnostics sorted), the `new Fragment(` sites of `GraphBuilderTest`. Check: `./gradlew :core:test`.
4. A canonical id gives its scope. Test first, red: `core/src/test/java/dev/hodos/core/graph/CanonicalIdTest.java`, `anIdGivesTheScopeBeforeItsFirstHashAndTheWholeIdWithout` (WHEN the id is `docs/rules/style.md#comments` THEN its scope is `docs/rules/style.md`; WHEN it is `LICENSE` THEN `LICENSE`). Files: `CanonicalId.java` (`scope()`, `local()` as `Optional<String>`). Check: `./gradlew :core:test`.
5. The reader emits a fragment. Tests first, red, in `adapter/src/test/java/dev/hodos/adapter/markdown/MarkdownReaderTest.java`: `aDocumentLinkingAnotherGivesOneLinksEdgeWithItsSpanAndItsLinkText` (AC 1: WHEN `docs/README.md` holds ``[the `style` rules](rules/style.md#comments)`` on line 3 THEN one `LINKS` edge from `docs/README.md` to `docs/rules/style.md#comments`, span line 3, reference `rules/style.md#comments`, text `the style rules`); `aDocumentIsOneDocumentNodeAndEachHeadingOneSectionNode` (WHEN a page of 5 lines holds `## Purpose` on line 3 THEN a `DOCUMENT` node `spec.md` spanning 1 to 5 and a `SECTION` node `spec.md#purpose` on line 3); parameterized `aDestinationWithSchemeOrHostGivesNoEdge`; in `DestinationsTest`, parameterized `aDestinationResolvesFromItsDocumentFromTheRootOrOutOfTheTree` (`../README.md`, `/specs/README.md`, `#purpose`, `../README.md#`, `read%20me.md`, `../../../README.md`, `scenarios/` each to its `to`); `aDestinationNoReaderCanFollowIsOneDiagnosticWithItsSpan` (code `unfollowable-link`, subject `read me.md`). The five existing tests keep their names and expected anchors, destinations and lines, read from nodes and edges. Files: `MarkdownReader.java` (`Fragment read(path, text)`), `Outline.java` (collects nodes, edges, diagnostics; link text by its own `text(node)`), new `Destinations.java` (the `java.net.URI` resolution moved out of `LinksGate`, unchanged). Check: `./gradlew :adapter:test --tests '*MarkdownReaderTest'`.
6. The tree port gives the graph. Files: `core/src/main/java/dev/hodos/core/port/SpecTree.java` (`Graph graph()` replaces `documents()`, Javadoc states the contract), `adapter/src/main/java/dev/hodos/adapter/filesystem/DirectoryTree.java` (one `GraphBuilder` per call), `adapter/src/test/java/dev/hodos/adapter/filesystem/DirectoryTreeTest.java` (same four names; `everyMarkdownFileIsDocumentNamedByItsPathFromTheRoot` asserts the `DOCUMENT` node ids, the edge to `specs/README.md` and the `SECTION` `specs/check/spec.md#purpose`). Red first by the changed assertion. Check: `./gradlew :adapter:test`.
7. The gate reads the graph. Files: `check/src/test/java/dev/hodos/check/FakeSpecTree.java` (`FakeSpecTree(Graph graph, Set<String> otherFiles)`), `check/src/test/java/dev/hodos/check/TestGraphBuilder.java` (`document(path, anchors...)`, `link(from, line, reference, to)`, `unfollowable(from, line, reference)`, `build()` through `GraphBuilder`; no branch; PMD `TestClassWithoutTestCases` narrowed to drop its `Test` prefix, one row in `gradle/linters.tsv`), `check/src/test/java/dev/hodos/check/LinksGateTest.java` (every test keeps its name and its expected `Finding`; AC 2 is `aLinkToMissingFileIsReportedWithItsLine` and `aLinkToMissingHeadingIsReportedNamingTheDocumentItMisses`; the destinations that only resolve differently leave `aLinkThatReachesItsFileAndHeadingPasses` for step 5's parameterized test; `aLinkOutOfTheRepositoryIsNotFollowed` moves to step 5 as `aDestinationWithSchemeOrHostGivesNoEdge`), `check/src/main/java/dev/hodos/check/LinksGate.java` (each `LINKS` edge: `DOCUMENT` node of `to.scope()` or `tree.holds`, else `reaches no file`; an anchored `to` on a document with no node of that id, `reaches no heading`; each `unfollowable-link` diagnostic one finding; findings sorted by path, then line, pinned by the new `findingsAreListedByPageThenLineWhateverTheirTarget`; no `java.net` import left). Check: `./gradlew :check:test`.
8. `Document` and `Link` leave core. Delete `core/src/main/java/dev/hodos/core/model/Document.java`, `Link.java`, `core/src/test/java/dev/hodos/core/model/DocumentTest.java`; `Finding` stays. `CheckLinksCommand.java` needs no edit. Check: `./gradlew :check:test :adapter:test :cli:test`; step 1's three tests green and byte-unchanged (`git diff` shows only their addition).
9. Rules, coverage, mutants. No new file. Check: `./gradlew :cli:test --tests 'dev.hodos.rules.*'`, `./gradlew :core:build :check:build :adapter:build` (JaCoCo 0.80 each), `./gradlew pitest`; each survivor on a changed line gets an assertion in a test above or its reason in the commit message.
10. Records. Files: `ARCHITECTURE.md` (kind `tree`: the graph a run reads; ring row `core`: `model/` holds the finding; row "a fact a gate needs from a document": a node or edge of the graph, emitted by the format in `adapter/`; kind `gate`: `LinksGate` reads the graph), `docs/research/format-profiles.md`, section `Link destinations` (the `java.net.URI`, RFC 3986 and CommonMark facts, dated, each marked V or U). `openspec/changes/hodos-3/`: `A gate reads the graph` names `LinksGate` and gains the scenario `A links edge to a missing document`; validated `--strict`, archived in the commit. Check: `./gradlew :cli:installDist`, then `cli/build/install/hodos/bin/hodos check links .` and the same over a second public OpenSpec tree, its output diffed against the output of the build before this task: empty diff.
11. Gate and review. One review pass over the touched files; the leak grep over `git diff --cached`; explicit paths staged. Check: `./gradlew gate --rerun-tasks`. No commit without the owner.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Decided:
- `Edge` gains `reference` (the target as written) and `text` (the link's words). Source: graph spec, `Every edge is derived and names its source`; a finding quotes the destination as written; retrieval.md, Compiled structure.
- `MarkdownReader` resolves a destination; `to` is `path` or `path#anchor`. Source: check spec, `Every relative link reaches a file`; reachability and navigability read the same resolved edge.
- A destination with a scheme or host gives no edge. Source: a URL is no node of the closed kinds; unmeasured whether a verb needs it.
- A destination that does not parse is an `unfollowable-link` diagnostic of its `Fragment`. Source: graph spec, `A layer adapter emits facts`: nodes, edges and parse diagnostics.
- `SpecTree.documents()` becomes `graph()`; `Gate` keeps its signature. Source: check spec, a gate reads only the tree it is given.
- `Outline` stays the walker; the reader does not read `DocumentTree` yet. Source: the tables extension reads some headings as rows (HODOS-2 risks); no behaviour may change here.
- Findings are sorted by path, then line. Source: `Graph` orders edges by target before span; today's order is page, then source order.
- The task carries `openspec/changes/hodos-3/` after all: the gate is now built on the graph, so `A gate reads the graph` must name `LinksGate` (spec-changes, `A built requirement names its code anchor`); its link is root-relative so it resolves in the archive and the spec alike. The plan's "no change" was wrong.
- Resolution cases test `Destinations`, its own unit, in `DestinationsTest`; `MarkdownReaderTest` keeps the edge cases. Source: testing.md, a unit test is `<MainClass>Test`.
- `DirectoryTreeTest` expected the edge to `README.md`; `../README.md` from `specs/check/spec.md` is `specs/README.md`, as step 6 says: the assertion was fixed, not the code.
- A shared builder named `Test<Thing>Builder` (testing.md) trips PMD `TestClassWithoutTestCases`; its `testClassPattern` drops the `Test` prefix instead of renaming the builder or excluding the rule.
- Acceptance 3 is read as: every test keeps its name and expected finding, its arrange moves to the graph; resolution cases move to `MarkdownReaderTest`. Source: testing.md, a test changes only for a reason its commit names.
Evidence (all read 2026-12-23):
- External facts on links and anchors: `docs/research/format-profiles.md`, section `Link destinations`.
- In the repository: AGENTS.md, ARCHITECTURE.md, check, graph and spec-changes specs, decisions 0008 and 0010, docs/research/retrieval.md, format-profiles.md and consistency.md (Graph model), docs/rules/style.md and testing.md, HODOS-1, HODOS-2, HODOS-4, HODOS-11, HODOS-12, HODOS-21, HODOS-48, every source and test under the task's `Touches`.
Risks:
- Two findings on one line may swap order: a span has no column. Step 1 pins order by page and line only.
- A path holding `#` splits wrongly in `CanonicalId.scope()`; `a%23b.md` resolves today. Unmeasured: counted in HODOS-30.
- A numbered slug (`scenario-1`) depends on position, against `never from its position`; the code host defines it so.
- JaCoCo 0.80 in `core`: `DocumentTest` goes, `Edge`, `Fragment` and `CanonicalId` gain lines; steps 2 to 4 cover them from `core`.
- `CollaboratorsTest`: `Outline` and `DirectoryTree` stay at three constructor parameters or fewer; `Destinations` takes the document path alone.
- PMD cognitive complexity and `CouplingBetweenObjects` in `LinksGate` and `Outline`: split a method, never raise the number.
- `RingsTest`: `core.port` now uses `core.graph`; `core.graph` must use neither `core.port` nor `core.model`.
- `checkOwnLinks` runs the new gate over this tree inside `gate`: a resolution slip fails the build there.
- `TestGraphBuilder` holds no branch and no resolution; a second resolver in a test is a second source of truth.
- The catalog holds commonmark 0.32.0 and HODOS-2's notes ran 0.33.0: step 5's tests run on the catalog's version.
OPEN QUESTIONS: is acceptance 3 met when test names and expected findings stay and only the arrange changes; does a later verb need an edge for an external URL.
<!-- SECTION:NOTES:END -->
