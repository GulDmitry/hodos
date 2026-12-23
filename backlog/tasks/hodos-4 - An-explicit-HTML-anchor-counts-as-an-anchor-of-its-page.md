---
id: HODOS-4
title: An explicit HTML anchor counts as an anchor of its page
status: Done
assignee: []
created_date: 2026-12-23 10:00
updated_date: '2026-12-23T12:28:00Z'
labels:
  - graph
dependencies:
  - HODOS-3
priority: medium
ordinal: 4000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a page may name an anchor with an a or id attribute, and a link to it is reported as broken today.
What: the Markdown builder adds the id and name attributes of inline and block HTML to the document's anchors.
Spec: openspec/specs/check/spec.md#Every anchor reaches a heading
Evidence: unmeasured: how often real trees use explicit anchors; counted in the first check measurement (HODOS-30)
Touches: adapter/src/main/java/dev/hodos/adapter/markdown/, openspec/specs/check/spec.md
Done: ./gradlew :adapter:test --tests '*Anchor*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 WHEN a page holds an element with the id `install` and another page links `#install` on it THEN nothing is reported
- [x] #2 WHEN the id stands inside a fenced block THEN it is no anchor and the link is reported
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
1. Open the change before the code. Files: `openspec/changes/hodos-4/proposal.md` (Why, What Changes, Impact), `openspec/changes/hodos-4/specs/check/spec.md` (`## MODIFIED Requirements`, the whole requirement `Every anchor reaches a heading`: title and finding text unchanged; one new line: an element's `id` and an `a` element's `name`, written as HTML outside code and comments, SHALL each be an anchor of its page, compared as written (`HtmlAnchors`); two new scenarios: `An explicit anchor` (WHEN `docs/install.md` holds `<a id="install"></a>` and `README.md` links `docs/install.md#install` THEN nothing is reported for it), `An id inside a fenced block` (WHEN the only `id="install"` of that page stands inside a fenced block THEN the finding says ``link `docs/install.md#install` reaches no heading `install` in docs/install.md``)). Every tag is written as code, so the change itself declares no anchor. Check: `OPENSPEC_TELEMETRY=0 openspec validate hodos-4 --strict`.
2. Add the HTML parser. Files: `gradle/libs.versions.toml` (`jsoup = "1.24.1"`, library `org.jsoup:jsoup`), `adapter/build.gradle` (`implementation libs.jsoup`), the lockfiles and `gradle/verification-metadata.xml` by the two commands of `ARCHITECTURE.md`, section The build; `ARCHITECTURE.md` (a library belongs to one ring: jsoup to `adapter`); `docs/sources.md` (technology row jsoup, version, check date). No test: a build change. Check: `./gradlew resolveAndLockAll --write-locks`, then `./gradlew --write-verification-metadata sha256 :adapter:build checkLicences`.
3. The anchors one piece of HTML names. Tests first, red, in the new `adapter/src/test/java/dev/hodos/adapter/markdown/HtmlAnchorsTest.java`: parameterized `anElementWithAnIdOrLinkWithNameIsAnAnchorAsWritten` (WHEN the HTML is `<a id="install"></a>`, `<a name="install"></a>`, `<div id="install">`, `<span id=install>` THEN the anchor is `install`; WHEN `<h2 id='Install'>` THEN `Install`); parameterized `htmlNamingNoAnchorGivesNone` (WHEN the HTML is `<!-- <a id="install"></a> -->`, `<input name="install">`, `<a id="">`, `</a>`, `<a href="#install">` THEN no anchor); `everyAnchorOfOneBlockIsReadInItsOrder` (WHEN a block holds `<div id="a"><a name="b"></a></div>` THEN the anchors are `a`, `b`). File: new `adapter/src/main/java/dev/hodos/adapter/markdown/HtmlAnchors.java` (package-private, no state: `List<String> of(String html)` through `Jsoup.parseBodyFragment` and the selector `[id], a[name]`, empty values dropped). Check: `./gradlew :adapter:test --tests '*HtmlAnchorsTest'`.
4. The reader adds them to the page. Tests first, red, in `adapter/src/test/java/dev/hodos/adapter/markdown/MarkdownReaderTest.java`: `anElementWithAnIdIsAnAnchorOfItsPageOnTheLineItStandsOn` (WHEN `guide.md` holds `Run it. <a id="install"></a>` on line 3 and a block `<div id="usage">` on line 5 THEN the fragment holds the `SECTION` nodes `guide.md#install`, line 3, and `guide.md#usage`, line 5); parameterized `anIdWrittenAsCodeIsNoAnchor` (WHEN `<a id="install"></a>` stands in a fenced block, an indented block or a code span THEN the fragment holds the document node alone); `anExplicitAnchorLeavesTheNumberingOfRepeatedHeadingsAlone` (WHEN a page holds `<a id="scenario-1"></a>` and `## Scenario` twice THEN its nodes are the document, `#scenario-1` from the element, `#scenario` and `#scenario-1` from the headings). File: `adapter/src/main/java/dev/hodos/adapter/markdown/Outline.java` (`visit(HtmlInline)` and `visit(HtmlBlock)` add one `SECTION` node per `HtmlAnchors.of(literal)` through `CanonicalId.declared(path, anchor)`, span by the existing `span(node)`; `HtmlAnchors` is a field built inside, the constructor keeps its one parameter). `DocumentTreeBuilder` and `LinksGate` are not touched. Check: `./gradlew :adapter:test --tests '*Anchor*'`.
5. Both acceptance criteria through the real rings. Tests first, in `cli/src/test/java/dev/hodos/cli/CheckLinksCommandTest.java`, green once step 4 stands, verified red by reverting `Outline`: `aLinkToAnExplicitAnchorOfAnotherPageIsNotReported` (AC 1: WHEN `docs/install.md` holds `<a id="install"></a>` and `README.md` links `docs/install.md#install` THEN nothing is printed and the exit code is 0); `anIdInsideFencedBlockIsNoAnchorAndTheLinkToItIsReported` (AC 2: WHEN the tag stands inside a fenced block THEN standard output holds ``README.md:1: link `docs/install.md#install` reaches no heading `install` in docs/install.md [links]`` and the exit code is 1). Check: `./gradlew :cli:test --tests '*CheckLinksCommandTest'`.
6. hodos over its own tree. No new gate: `checkOwnLinks` already runs `hodos check links` over specs, docs and backlog inside `gate`. Check: `./gradlew :cli:installDist`, then `cli/build/install/hodos/bin/hodos check links .` before and after this task: both empty (the tree holds no explicit anchor today, counted 2026-12-23); the same over the second public OpenSpec tree, the diff of both outputs read line by line: a line may only disappear, each one a link to an explicit anchor; every finding in hodos's own tree is fixed, never baselined.
7. Records. Files: `docs/research/format-profiles.md` (the Libraries line gains jsoup 1.24.1, MIT; the table of `Link destinations` gains the rows of the notes below, each V or U with its date); `openspec/specs/check/spec.md` by `openspec archive hodos-4 -y` (the requirement names `HtmlAnchors`, the two scenarios folded in, the change under `openspec/changes/archive/<date>-hodos-4/`). No decision record: no new kind, ring or port. Check: `OPENSPEC_TELEMETRY=0 openspec validate --all --strict --no-interactive`.
8. Rules, coverage, mutants. Check: `./gradlew :cli:test --tests 'dev.hodos.rules.*'`, `./gradlew :adapter:build` (JaCoCo 0.80), `./gradlew pitest`; a survivor in `HtmlAnchors` or the two new visits of `Outline` gets an assertion in a test above, or its reason in the commit message.
9. Gate and review. One review pass over the touched files; the leak grep over `git diff --cached`; explicit paths staged. Check: `./gradlew gate --rerun-tasks`. No commit without the owner.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Decided:
- HTML is read by jsoup 1.24.1 (MIT, on the allowed-licence list), never by a pattern of our own. Source: AGENTS.md, the industry-standard library before our own code; a comment, an unquoted value and a nested element are the parser's job; Maven Central metadata and jsoup API docs.
- An `id` counts on any element, a `name` only on an `a` element; the task's "id and name attributes" is narrowed so. Source: WHATWG HTML, find a potential indicated element; GitHub Docs, Custom anchors, shows only `<a name>`.
- An explicit anchor is compared as written: no lower-casing, no slug. Source: check spec, an anchor is compared exactly; WHATWG HTML says "equal to".
- An explicit anchor is a `SECTION` node `path#value` on the first line of its HTML; no new node kind. Source: graph spec, the node kinds are closed; `LinksGate` already looks an anchored target up among the node ids, so the gate needs no change.
- An explicit anchor never enters the heading numbering; one equal to a heading's anchor is left to `GraphBuilder`'s `duplicate-id` diagnostic, and the adapter drops nothing. Source: GitHub Docs, custom anchors are not considered by the automatic naming and numbering; graph spec, two nodes with one canonical id.
- The anchors come from `Outline`, the walker `MarkdownReader` already uses; the neutral `DocumentTree` gains no HTML node. Source: HODOS-3 notes, `Outline` stays the walker; the tree names no format.
- The requirement keeps its title and its finding text `reaches no heading`. Source: tasks and tests name both; a rename is a second change.
- Acceptance 1 and 2 are pinned twice: at the reader in `adapter` (the task's Done command) and through the command in `cli`, because the gate lives in `check`, which `adapter` cannot see. Source: testing.md, where a test lives.
Evidence (all read 2026-12-23):
- WHATWG HTML Living Standard, last updated 2026-12-21, browsing-the-web, find a potential indicated element: first element with that ID, then first `a` element with that `name`, else null; the fragment is tried raw, then percent-decoded. V.
- GitHub Docs, basic writing and formatting syntax, Custom anchors: `<a name="unique-anchor-name"></a>`; not in the outline; not considered by heading numbering; "use a unique naming scheme". V.
- html-pipeline, `sanitization_filter.rb`, main: `id` and `name` are allowed on every allowed element. V for that file; U whether the code host runs this list today and whether it scrolls to a `name` on an element other than `a`.
- CommonMark 0.31.2, section 4.6: an HTML block ends at its end condition or a blank line; fenced and indented code is literal text. V. Section 6.6 (inline raw HTML is one tag per node): U, not reached in the page read; pinned by step 4's test.
- jsoup: Maven Central `maven-metadata.xml`, release 1.24.1, updated 2026-11-03; API docs for 1.24.1, `Jsoup.parseBodyFragment(String)`; LICENSE on master, MIT. V.
- In the repository: AGENTS.md, ARCHITECTURE.md, check, graph and spec-changes specs, decision 0008, `docs/research/format-profiles.md` (Libraries, Link destinations), `docs/rules/testing.md`, HODOS-3's plan and notes, every source and test of `adapter/markdown`, `LinksGate`, `GraphBuilder`, `CanonicalId`, `CollaboratorsTest`, `CheckLinksCommandTest`, the root and `cli` build files. hodos's own Markdown holds no element with an `id` or a `name` today.
- Unmeasured, as the task says: how often real trees use explicit anchors; counted in HODOS-30.
Risks:
- A new runtime dependency: every lockfile and `gradle/verification-metadata.xml` must change in the same commit, or a fresh runner fails; `checkLicences` reads MIT from the SBOM.
- jsoup under a native image (HODOS-70) is unmeasured.
- `LintersTest` and PMD: `HtmlAnchors` holds no static state and no branch worth a suppression; `Outline` gains two visits, watch `CouplingBetweenObjects` and split, never raise the number.
- `CollaboratorsTest`: `Outline` keeps one constructor parameter.
- A `SECTION` node without a heading: a later reader of sections (node rules, index, shape) may expect a title; the span is one line, never a block.
- `duplicate-id` now also arises from `<a id="install"></a>` above `## Install`, a common pair; no gate reports that diagnostic yet, the first one that does must decide.
- A `name` on an element other than `a` stays a finding; if the code host scrolls to it, that is a false positive to count in HODOS-30.
- jsoup lower-cases attribute names and decodes entities in values; the value's case is kept, pinned by step 3.
- JaCoCo 0.80 and pitest in `adapter`: steps 3 and 4 cover every new line from `adapter` itself.
- The Done pattern `*Anchor*` also selects `aHeadingGetsTheAnchorItsCodeHostGivesIt`: harmless, it stays green.
OPEN QUESTIONS: should an explicit anchor be its own node kind once a verb lists sections; does a `name` on an element other than `a` count on the code host; should a heading and an explicit anchor with one id be a finding of the links gate.

Plan corrections (2026-12-23):
- Step 1: the delta exceeded OpenSpec's 500-character requirement limit; the first line now says a link is reported whose anchor its document does not hold, true for headings and explicit anchors alike, and a third scenario pins that an explicit anchor leaves heading numbering alone. Reason: hodos's own specs are the model it recommends (AGENTS.md, First priority, line added in this commit).
- Step 2: `resolveAndLockAll --write-locks` re-resolved build-logic and failed verification on a downgraded Jackson module; `resolveAndLockAll --update-locks org.jsoup:jsoup --write-verification-metadata sha256` in one run changes only jsoup (and the netty-bom pom its pom imports).
- Step 4: the three reader tests sit in the nested class `AnExplicitHtmlAnchor` of `MarkdownReaderTest`: PMD TooManyMethods (10) would otherwise fire; the budget is not raised.
- Step 4: `RingsTest` lists `org.jsoup..` beside `org.commonmark..` as an adapter library; ARCHITECTURE.md says so.
- Step 6: hodos's own tree 0 findings before and after; the second public OpenSpec tree 185 findings before and after, identical: it holds no explicit anchor.
- Step 8: pitest on adapter: no survivor on a changed line.
- DoD 4 does not apply: no bug.
<!-- SECTION:NOTES:END -->
