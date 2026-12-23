---
id: HODOS-2
title: A Markdown file parses to a neutral document tree with source spans
status: Done
assignee: []
created_date: 2026-12-23 10:00
updated_date: '2026-12-23T11:21:00Z'
labels:
  - graph
dependencies:
  - HODOS-1
priority: high
ordinal: 2000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a profile selects headings, rows and cells, so they must exist as a tree that names no format before any rule runs.
What: in core a DocumentTree of blocks, headings, tables, rows, cells, list items, fenced blocks and inline text, each with its span; in adapter/markdown its builder over commonmark-java with the tables extension; a first-line comment kept as the header.
Spec: openspec/specs/graph/spec.md#A file is parsed to a neutral document tree
Evidence: docs/research/format-profiles.md, Profile design (pipeline) and Libraries (commonmark-java 0.33.0 source spans, confirmed); whether a first-line comment arrives as an HTML block is unverified and this task's test settles it
Touches: core/src/main/java/dev/hodos/core/tree/, adapter/src/main/java/dev/hodos/adapter/markdown/
Done: ./gradlew :adapter:test --tests '*DocumentTree*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 WHEN a file holds a first-line comment, numbered headings and a pipe table THEN the header, each heading, each row and each cell hold their line spans
- [x] #2 WHEN a table cell holds inline code and a link THEN the cell keeps both as inline nodes with their spans
- [x] #3 WHEN a fenced block holds a pipe table THEN the tree holds one fenced block and no table
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 Behaviour change: openspec change validated --strict, archived in the task's commit; a built requirement names its code anchor
- [x] #2 ./gradlew gate exits 0, run for real: a cached green is not a run
- [x] #3 Every acceptance criterion is a test named as its case; ./gradlew pitest survivors on the changed lines killed or their reason said
- [ ] #4 Bug: regression test verified red, Case trailer
- [x] #5 Decision record for an architectural decision; README and ARCHITECTURE.md state updated for a new capability
- [x] #6 One review pass over what this task touched
- [x] #7 git diff --cached names no user, employer, ticket, machine or home path
- [x] #8 One commit; every branch, log and temporary file this task created removed
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Open the change. Files: `openspec/changes/hodos-2/proposal.md`, `openspec/changes/hodos-2/specs/graph/spec.md` (MODIFIED `A file is parsed to a neutral document tree`: names `DocumentTree` and `DocumentTreeBuilder`; keeps scenario `A header, a numbered heading and a table`; adds scenarios `A cell with inline code and a link`, `A table inside a fenced block`, `A list item on two lines`). No test. Check: `OPENSPEC_TELEMETRY=0 openspec validate --all --strict`.
2. Add the tables extension at the catalog's commonmark version. Files: `gradle/libs.versions.toml` (`commonmark-ext-gfm-tables`, `version.ref = "commonmark"`), `adapter/build.gradle`, `adapter/gradle.lockfile`, `cli/gradle.lockfile`, `gradle/verification-metadata.xml`. No test. Check: `./gradlew resolveAndLockAll --update-locks org.commonmark:commonmark-ext-gfm-tables`, then `./gradlew --write-verification-metadata sha256 gate` from an empty Gradle home.
3. Test first, red: `adapter/src/test/java/dev/hodos/adapter/markdown/DocumentTreeBuilderTest.java`, `aCommentHeaderNumberedHeadingsAndTableRowsEachHoldTheirLines` (WHEN a file starts with a comment line, then `## 2. Orders`, `### 2.1 Refunds` and a pipe table of two rows THEN header line 1, each heading, the table, each row and each cell hold their lines). Then the neutral tree in `core/src/main/java/dev/hodos/core/tree/`: `package-info.java` (`@NullMarked`), `DocumentTree(file, Optional<Header>, List<Block>)`, `Header(text, span)`, sealed `Block` = `Heading(level, inlines, span)` | `Table(head, rows, span)` | `ListItem(blocks, span)` | `FencedBlock(info, text, span)` | `Passage(inlines, span)`, `Row(cells, span)`, `Cell(inlines, span)`, sealed `Inline` = `Text` | `Code` | `Link(destination, inlines, span)`; every span is `core.graph.Span`; every record copies its lists. Then `adapter/src/main/java/dev/hodos/adapter/markdown/DocumentTreeBuilder.java` (`read(path, text)`, Parser with `TablesExtension` and `BLOCKS_AND_INLINES`), with package-private `Blocks`, `Inlines`, `Lines` (first and last source span to a `Span`, the parent's when a node has none). Header = the first node when it is an HTML block on line 1 starting with `<!--`. Check: `./gradlew :adapter:test --tests '*DocumentTree*'`.
4. Test first, red: `aCellKeepsItsInlineCodeAndItsLinkWithTheirSpans` (WHEN a cell holds `` `PUT /orders` `` and `[the rule](rules.md#r3)` THEN the cell holds one `Code` and one `Link` with destination, text and the row's line). Files: `Inlines.java`. Check: as step 3.
5. Test first: `aPipeTableInsideFencedBlockIsOneFencedBlockAndNoTable` (WHEN a fence holds a header row, a delimiter row and a body row THEN the tree holds one `FencedBlock` with lines 1 to 5 and its text, and no `Table`). It may be green at once: verify red by mapping the fence to a `Passage` once. Files: `Blocks.java`. Check: as step 3.
6. Test first, red: `aListItemHoldsEveryLineOfItsText` (WHEN a list item's text continues on a second line THEN one `ListItem` with first and last line and one `Passage` inside). Files: `Blocks.java`. Check: `./gradlew :adapter:build :core:build` (JaCoCo 0.80 on both).
7. Rules and mutants. No new file. Check: `./gradlew :cli:test --tests 'dev.hodos.rules.*'`, then `./gradlew pitest`; each survivor on a changed line gets an assertion in one of the four tests, or its reason in the commit message.
8. Records. Files: `ARCHITECTURE.md` (kinds row `format`: built `DocumentTreeBuilder`; ring row `core`: `tree/`), `docs/research/format-profiles.md` (first-line comment is an HTML block: V with its date; the two caveats under Risks; Libraries line names the version the catalog holds; the settled item leaves `Open:`), `README.md` only if it lists what is built. Check: `cli/build/install/hodos/bin/hodos check links .` after `./gradlew :cli:installDist`.
9. Archive the change. Files: `openspec/specs/graph/spec.md` (delta folded in), `openspec/changes/archive/<UTC date>-hodos-2/`. Check: `OPENSPEC_TELEMETRY=0 openspec archive hodos-2 -y`, then `openspec validate --all --strict`.
10. Gate and review. One review pass over the touched files; the leak grep over `git diff --cached`; explicit paths staged. Check: `./gradlew gate --rerun-tasks`. No commit without the owner.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Decided:
- A span is `core.graph.Span` (file, first line, last line); no column. Source: graph spec, `A node has one canonical id and a source span`; a cell with an escaped pipe gives short inline columns in commonmark-java (run on 0.33.0, 2026-12-23).
- The tables extension is added at the catalog's 0.32.0; no bump to 0.33.0. Source: ARCHITECTURE.md, Renovate alone proposes version bumps; the extension must match the core version.
- The header is the first node when it is an HTML block on line 1 starting with `<!--`; its text is the raw literal, delimiters included. Source: CommonMark 0.31.2 section 4.6, start condition 2; the profile header pattern in format-profiles.md starts at `<!--`.
- A table holds its head row apart from its body rows; the delimiter row is no node. Source: `TableBlockParser` (body starts at index 2); HODOS-9 names a column by its header.
- A node without a source span takes its parent's span. Source: an empty cell gets no span in `TableBlockParser`.
- Emphasis is flattened to its children; an image is a `Link`. Source: `Outline` reads both that way today.
- A block quote gives its children; an HTML block that is no header and a thematic break give no block. Unmeasured: counted in HODOS-30.
- A fourth scenario and test cover list items. Source: the requirement names list items and no acceptance criterion pins them.
- The class is `DocumentTreeBuilder`, public, method `read(path, text)`. Source: the task's `What` and its Done filter; `MarkdownReader` keeps its name until HODOS-3.
Evidence (all read 2026-12-23):
- commonmark-java CHANGELOG and Maven Central metadata: 0.32.0 (2026-11-01) and 0.33.0 (2026-11-20) exist; Java 11 baseline; `inputIndex` since 0.24.0.
- `SourceSpan.java`: 0-based line, column, input index, length; one span per line of a block.
- `TableBlockParser.java` and `TablesTest.sourceSpans`: block, head, body, row and cell get spans; inline nodes in a cell get correct lines.
- CommonMark spec 0.31.2 section 4.6: a line starting with `<!--` opens an HTML block, the line holding `-->` ends it; a heading on the next line is a heading. Run on 0.33.0: `HtmlBlock`, then `Heading`. On 0.32.0 this is unverified until step 3's test.
- GFM spec and `TableBlockParser.Factory.tryStart`: a table starts only from paragraph lines, so a fence keeps its pipe lines.
- commonmark-parent and commonmark-ext-gfm-tables POMs: BSD-2-Clause; the extension depends on the core artifact alone.
- In the repository: AGENTS.md, ARCHITECTURE.md, graph, profile and spec-changes specs, decision 0008, docs/research/format-profiles.md, docs/rules/style.md and testing.md, HODOS-3, HODOS-4, HODOS-9.
Risks:
- JaCoCo 0.80 and pitest in `core`: the tree records are tested only from `adapter`, so their copy lines count as uncovered in `core`. If `:core:build` fails, stop with a question to the owner.
- `RingsTest` package cycle: `core.tree` uses `core.graph.Span`; `core.graph` must never use `core.tree`.
- PMD `CouplingBetweenObjects` and cognitive complexity: the mapping imports many parser node types; that is why it is split into `Blocks`, `Inlines` and `Lines`.
- Dependency verification: a new artifact fails a fresh runner until `verification-metadata.xml` holds it (decision 0011).
- In 0.32.0 and 0.33.0 a heading holding a pipe directly after a table row is read as a row; fixed only on upstream main.
- docs/research/format-profiles.md names 0.33.0 and the catalog holds 0.32.0: step 8 makes them agree.
- The archived delta links decision 0008 six levels up; `checkOwnLinks` fails on a wrong depth.
Plan fixed while building:
- Step 2: `--write-locks` reaches the included `build-logic` and unlocks it, resolving an unverified jackson; `--update-locks` on the
  one new module touches nothing else. Metadata written from an empty Gradle home per decision 0011; it added only the jar and POM.
- Step 6: `:core:build` fell to 0.78, the first risk. Not stopped: `DocumentTreeTest` pins the style rule that a value copies its
  lists, as `DocumentTest` does for `Document`; it also kills the copy mutants.
Decided while building:
- An indented code block is a `FencedBlock` with an empty info; a soft or hard line break is a `Text` of one newline; any other
  inline gives its children. Source: a mention scan skips code and must not join two lines into one word.
- Pitest leaves two mutants on changed lines: the header's line-1 filter (no case holds a comment below line 1; HODOS-8 pins the
  header pattern) and the hard-break arm (no case holds one).
<!-- SECTION:NOTES:END -->
