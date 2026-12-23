---
id: HODOS-82
title: >-
  The first implementation: profile and graph, every check gate, the index,
  search and MCP
status: In Progress
assignee: []
created_date: '2026-12-23T13:50:00Z'
updated_date: '2026-12-23T16:27:00Z'
labels:
  - profile
dependencies:
  - HODOS-81
priority: high
ordinal: 200
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: one pass from profile to served index gives a usable hodos before any measurement.
Parts: HODOS-8 to HODOS-40, in board order (their dependencies hold).
Parts are the archived tasks under backlog/archive/tasks; each keeps its Why, What, Spec, Evidence, Touches and acceptance criteria, the one source of what a part must do. A part already holding a plan (HODOS-5) follows it. A defect found while building is fixed here, never split into a new task. One feature, one commit; independent parts run as parallel agents in worktrees.
Done: ./gradlew gate --rerun-tasks
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Every acceptance criterion of every part holds
- [ ] #2 ./gradlew gate --rerun-tasks exits 0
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
Rules for every step: the test named is written first and seen red; the step's commit carries `openspec/changes/archive/<date>-hodos-<part>/` with the requirement MODIFIED to name its code anchor; `./gradlew gate` is green, run, before the commit; one stream, one commit on `release` (AGENTS.md "Git"). A gate that turns red on hodos's own tree is fixed in the same step, never baselined.
Files shared by streams, edited only in a stream's last step and rebased at merge: `cli/.../HodosCommand.java`, `core/config/Configuration.java`, `adapter/config/ConfigurationReader.java`, `hodos.yml`, `gradle/libs.versions.toml` with the lockfiles and `gradle/verification-metadata.xml`, `cli/build.gradle`, `build-logic/.../hodos.root.gradle`, `ARCHITECTURE.md`, `README.md`.
Merge order: 1, 2, 3, 4, 5, 6, 7, 8, 9, 10. Serial pace builds them in that order; each stream ends on a green gate. Parallel windows if worktrees are used: stream 4 beside 2 and 3 (after 1); stream 7 beside 5 and 6 (after 3 and 4).

Stream 1: file roles and node rules (HODOS-8, HODOS-9). Touches `adapter/profile/`, `core/profile/`, `core/graph/Node.java`.
Stream 2: scopes, mentions, resolution, manifest, field tables (HODOS-10, 11, 12, 13, 14). Touches `core/graph/`, `core/profile/`, `adapter/profile/`.
Stream 3: the engine, `profile test`, the OpenSpec profile, unmatched structure (HODOS-15, 16, 17). Touches `adapter/profile/`, `adapter/openspec/`, `adapter/filesystem/`, `adapter/src/main/resources/profiles/`, `cli/Profile*`.
Stream 4: the check runner, baseline, reachability, size and the two text gates (HODOS-18, 19, 21, 28). Touches `core/gate/`, `core/port/`, `check/`, `adapter/json/`, `cli/Check*`, `cli/Gate*`.
Stream 5: gates over the typed graph (HODOS-20, 23, 24, 22). Touches `check/`, the gate list in `cli/`.
Stream 6: terms, supersession, symbols (HODOS-25, 26, 27, 29). Touches `check/`, `core/port/`, `adapter/java/`, the built-in profile.
Stream 7: the compiled index, summary, flat index, export (HODOS-31, 32, 33, 39). Touches `core/index/`, `adapter/index/`, `cli/Index*`, `cli/Export*`.
Stream 8: search, synonyms, open, neighbours, caps (HODOS-34, 35, 36, 38). Touches `core/index/`, `cli/Search*`, `cli/Open*`, `cli/Neighbours*`.
Stream 9: route and the MCP server (HODOS-37, 40). Touches `core/index/`, `adapter/mcp/`, `cli/Route*`, `cli/Mcp*`.
Stream 10: the first check measurement and the close (HODOS-30).

Stream 1
1. The loader takes the two recommended answers. Files: `adapter/profile/ProfileLint.java`, `PatternPlace.java`, `ProfileLintTest.java`, the example profile if it breaks. Tests first: `mentionPatternWithoutIdGroupFailsLoadingNamingThePattern` (a `by-prefix` mention needs `prefix` and `n` instead), `nodeRuleNamingUndeclaredFileIdFailsLoadingNamingIt` (`in:` and `from: file(x)`). Folded into the commit of step 2. Check: ./gradlew :adapter:test --tests '*ProfileLint*'
2. HODOS-8. Files: `core/profile/Profile.java` (gains `ignores`), `core/profile/IgnoreRule.java`, `adapter/profile/FileSelectors.java` (the JDK glob matcher over `/` paths, the header pattern on RE2/J over `DocumentTree.header`, first match wins), `adapter/profile/FileRole.java`, `ProfileLoader.java`, `FileSelectorsTest.java`. Tests first: `fileMatchingGlobAndHeaderGetsTheRoleAndTheHeaderGroups`, `fileMatchingGlobWithOtherHeaderGetsNoRole`, `pathAnIgnoreRuleMatchesGivesNoNodeAndNoMention`. Check: ./gradlew :adapter:test --tests '*FileSelector*'
3. HODOS-9. Files: `core/graph/Node.java` (gains `fields`, a sorted copy), `core/profile/NodeRule.java` (levels, column by header or position, under-heading), `adapter/profile/NodeRules.java` plus one small class per select kind (`HeadingSelect`, `RowSelect`, `FieldTableSelect`, `FrontMatterSelect`, `ListItemSelect`, `FencedSelect`), `NodeRulesTest.java`, `check/src/test/.../TestGraphBuilder.java`. Tests first: `rowWhoseIdColumnMatchesGivesOneNodeWithItsSpanAndFields`, `rowWhoseIdColumnDoesNotMatchGivesNoNode`, `columnNamedByHeaderIsReadFromTheThirdCell`, `headingMatchingPatternCarriesIdAndTitle`. Check: ./gradlew :adapter:test --tests '*NodeRule*'

Stream 2
4. HODOS-10. Files: `core/graph/Scope.java`, `ScopeGraph.java`, `Declaration.java`, `GraphBuilder.java` (duplicate-id per scope), `core/profile/ScopeRule.java`, `Namespace.java`, `adapter/profile/Scopes.java`, `ScopeGraphTest.java`, `ScopesTest.java`. Tests first: `twoFoldersDeclaringSectionSevenGiveTwoNodesAndNoDuplicate`, `oneFolderDeclaringSectionSevenTwiceGivesOneDuplicateNamingBothSpans`, `declarationOfPrivateFileScopeIsNotVisibleFromItsParent`. Check: ./gradlew :core:test :adapter:test --tests '*Scope*'
5. HODOS-11. Files: `adapter/profile/MentionScan.java` (one RE2/J alternation per namespace, one pass over `Text` inlines, never `Code` or `FencedBlock`), `Ranges.java`, `MentionScanTest.java`. Tests first: `bareIdAndRangeGiveFourMentionsEachWithItsSpan`, `idInFencedBlockOrBackticksGivesNoMention`, `idInsideLongerWordGivesNoMention`. Check: ./gradlew :adapter:test --tests '*Mention*'
6. HODOS-12. Files: `core/graph/Resolver.java`, `Resolution.java`, `Edge.java` (gains `resolved`), `ResolverTest.java`; the qualifier alias read by `adapter/profile/Scopes.java`. Tests first: `bareSectionReferenceBindsInItsOwnFolder`, `referenceQualifiedByAnotherFoldersAliasBindsThere`, `twoDeclarationsAtOneDistanceGiveOneAmbiguousReferenceListingBoth`, `noVisibleDeclarationGivesOneDanglingReferenceAndKeepsTheEdge`, `idOfPrivateScopeMentionedOutsideIsDangling`; a jqwik law: the same declarations in any order resolve equally. Check: ./gradlew :core:test --tests '*Resolver*'
7. HODOS-13. Files: `adapter/profile/Manifest.java` (YAML through `StrictYaml`, the path a JSON Pointer), `RangeOwners.java`, `ProfileLint.java`, the example profile (`/prefixes`), `ManifestTest.java`. Tests first: `idDeclaredOutsideItsRangeGivesOneRangeOwnerNamingIdAndBothFiles`, `manifestPrefixNoNodeRuleDeclaresFailsLoadingNamingIt`, `idInTheFileItsRangeNamesGivesNothing`. Check: ./gradlew :adapter:test --tests '*Manifest*'
8. HODOS-14. Files: `core/graph/Edge.java` (gains `attributes`), `adapter/profile/FieldTables.java`, `FieldTablesTest.java`. Tests first: `supersedesFieldGivesOneEdgeCarryingItsPrecedence`, `idOfKindOutsideTheTargetsGivesNoEdgeAndOneDiagnostic`, `fieldHoldingThreeIdsGivesThreeEdgesEachWithItsSpan`. Check: ./gradlew :adapter:test --tests '*FieldTable*'

Stream 3
9. HODOS-15. Files: `adapter/profile/ProfileReader.java` (the pipeline: document, anchor and link facts for every page as today, then roles, node rules, scopes, mentions, resolution), `Profiles.java` (a name finds the built-in resource or `profiles/<name>/profile.yml` beside `hodos.yml`), `adapter/filesystem/DirectoryTree.java`, `adapter/profile/GraphYaml.java`, `Fixtures.java`, `RuleCoverage.java`, `cli/ProfileCommand.java`, `ProfileTestCommand.java`, `HodosCommand.java`, `ProfileTestCommandTest.java`. Tests first: `fixtureWhoseGraphEqualsExpectedPrintsNothingAndExitsZero`, `nodeTheProfileNoLongerBuildsIsNamedMissingAndExitIsOne`, `coverageListsRuleNoFixtureFires`. Check: ./gradlew :cli:test --tests '*ProfileTest*'
10. HODOS-16. Files: `adapter/src/main/resources/profiles/openspec/profile.yml` with `fixtures/*/` and `expected.graph.yml`, `adapter/profile/Hook.java`, `adapter/openspec/ScenarioClauses.java`, `ChangeDeltas.java`, `META-INF/services/dev.hodos.adapter.profile.Hook`, the schema (`hooks`), `OpenSpecProfileTest.java`, `RingsTest.java` if a package is new, `cli/build.gradle` (task `profileTestOwn`: `hodos profile test openspec`), `hodos.root.gradle` (gate depends on it), `ARCHITECTURE.md`, `docs/research/format-profiles.md` (which rules `openspec validate --strict` already holds, read and dated). Tests first: `specWithTwoRequirementsAndThreeScenariosGivesCapabilityRequirementsAndScenariosWithHeadingPaths`, `scenarioCarriesEachWhenAndThenClause`, `archivedChangePointsAtTheRequirementItModifiedAndTheOneItAdded`, `openspecProfileListsThreeHooksAtMost`. Check: ./gradlew :cli:installDist && cli/build/install/hodos/bin/hodos profile test openspec
11. HODOS-17. Files: `adapter/profile/Unmatched.java`, the schema (ignore by heading pattern and table header), `UnmatchedTest.java`, `cli/src/test/.../OwnTreeTest.java`. Tests first: `tableWhoseHeaderNoRuleClaimsGivesOneUnmatchedStructureNamingFileAndLine`, `tableAnIgnoreRuleNamesGivesNothing`, `ownSpecsThroughOpenspecProfileHoldNoUnmatchedStructure`. Check: ./gradlew :adapter:test --tests '*Unmatched*'

Stream 4
12. HODOS-18. Files: `core/gate/Gate.java` (returns `GateResult`), `core/gate/GateResult.java` (findings, notices), `check/LinksGate.java`, `check/StructureGate.java` (id `structure`: `unmatched-structure`, `range-owner`, `duplicate-id` and field-target diagnostics as findings), `cli/CheckCommand.java` (every gate), `cli/GateCommand.java` (one class, registered per gate id; replaces `CheckLinksCommand`), `cli/Gates.java`, `cli/HumanReport.java`, `adapter/json/FindingsJson.java`, `cli/build.gradle` (`checkOwnLinks` becomes `checkOwn`: `hodos check`), `hodos.root.gradle`, the `spec-changes` and `check` specs, `CheckCommandTest.java`. Tests first: `brokenLinkAndOrphanDocumentAreBothPrintedAndExitIsOne` (completed in step 14; here with a links and a structure finding), `formatJsonPrintsOneDocumentWhoseFindingsHoldGatePathLineAndMessage`, `gateNeedingFactTheProfileLacksReportsNothingAndSaysSoOnce`. Check: ./gradlew :cli:test --tests '*CheckCommand*'
13. HODOS-19. Files: `check/Baseline.java` (match by gate, path, message; stale entries), `core/port/BaselineStore.java`, `adapter/json/BaselineFile.java` (`hodos-baseline.json` beside `hodos.yml`, sorted), `cli/CheckCommand.java` (`--freeze`), `BaselineTest.java`, `CheckCommandBaselineTest.java`. Tests first: `frozenFindingThreeLinesLowerIsLeftOutAndExitIsZero`, `findingTheBaselineLacksIsTheOnlyOneReportedAndExitIsOne`, `fixedStoredFindingGivesOneStaleBaselineNamingItsEntry`, `freezeTwiceOverUnchangedTreeWritesEqualBytes`. Check: ./gradlew :check:test :cli:test --tests '*Baseline*'
14. HODOS-21. Files: `core/config/Configuration.java` (`roots`, `exempt` with path glob and reason), `ConfigurationReader.java`, `check/ReachableGate.java`, `hodos.yml` (new: roots `AGENTS.md`, `README.md`; exemptions for the backlog and archived changes, each with its reason), `ReachableGateTest.java`. Tests first: `documentLinkedFromNoReachableDocumentIsNamed`, `pageReachedThroughAnotherGivesNothing`, `exemptPathWithReasonGivesNothing`, `exemptionWithoutReasonExitsTwo` (in `ConfigurationReaderTest`). Check: ./gradlew :check:test --tests '*ReachableGate*'
15. HODOS-28. Files: `core/port/SpecTree.java` (`document(path)`: the neutral tree), `check/FakeSpecTree.java`, `DirectoryTree.java`, `check/SizeGate.java` (id `size`), `check/CitedLinesGate.java` (id `lines`), `check/LeakGate.java` (id `leaks`, its terms through the constructor), `adapter/filesystem/LeakTerms.java`, `Configuration.java` (`page-lines` 500, `node-chars` 1200, `sentence-words` 40, `leak-terms`), `.gitignore` (`*.local.txt`), `hodos.yml`, two new requirements in the `check` spec, tests `SizeGateTest`, `CitedLinesGateTest`, `LeakGateTest`. Tests first: `specOfTwoHundredThirtyOneLinesOverBudgetOfTwoHundredNamesBoth`, `requirementRowPastNodeBudgetNamesMeasuredValueAndBudget`, `longSentenceInFencedBlockGivesNothing`, `proseCitingSourceFileByLineNamesPageLineAndCitation`, `termOfTheIgnoredFileFoundInAnotherCaseNamesPageLineAndTerm`, `absentTermsFileGivesNothingAndSaysItRanWithoutTerms`; the leak fixture invents its terms (`ACME`). Check: ./gradlew :check:test --tests '*SizeGate*' --tests '*CitedLinesGate*' --tests '*LeakGate*' && ./gradlew :cli:checkOwn

Stream 5
16. HODOS-20. Files: `check/ReferencesGate.java`, the schema and `Profile` (`allow`), `cli/Gates.java`, `ReferencesGateTest.java`. Tests first: `mentionOfIdNoNodeDeclaresNamesFileLineAndId`, `mentionSeeingTwoDeclarationsListsBoth`, `mentionOnTheAllowListGivesNothing`. Check: ./gradlew :check:test --tests '*ReferencesGate*'
17. HODOS-23. Files: `check/ShapeGate.java`, `ShapeGateTest.java`. Tests first: `requirementFollowedByNoScenarioIsNamed`, `scenarioWithWhenAndNoThenIsNamed`, `specWithoutPurposeIsNamed`, `profileWithoutScenarioKindGivesNothingAndOneNotice`. Check: ./gradlew :check:test --tests '*ShapeGate*'
18. HODOS-24. Files: `check/DuplicatesGate.java`, `check/Clauses.java` (normalisation: case, spacing, punctuation), `DuplicatesGateTest.java`. Tests first: `requirementsDifferingOnlyInCaseSpacingAndPunctuationGiveOneFindingNamingBoth`, `twoRequirementsOfOneCapabilitySharingTitleGiveOneFinding`, `sameTitleInTwoCapabilitiesWithOtherTextGivesNothing`. Check: ./gradlew :check:test --tests '*DuplicatesGate*'
19. HODOS-22. Files: `check/IndexGate.java`, `Configuration.java` (`index`), `hodos.yml` (`index: openspec/specs/README.md`), `IndexGateTest.java`. Tests first: `specTheIndexDoesNotLinkIsNamedByItsCapability`, `capabilityListedTwiceIsNamedWithBothRows`, `purposeDifferingFromItsIndexRowNamesTheCapability`. Check: ./gradlew :check:test --tests '*IndexGate*' && ./gradlew :cli:checkOwn

Stream 6
20. HODOS-25. Files: `check/TermsGate.java`, the built-in profile and the schema (a glossary node rule of kind term with an aliases field; a mention rule into the namespace `term`), `TermsGateTest.java`. Tests first: `markedTermNoTermNodeCarriesNamesRequirementAndTerm`, `markedAliasOfDefinedTermGivesNothing`, `profileWithoutGlossaryGivesNothingAndSaysSoOnce`. Check: ./gradlew :check:test --tests '*TermsGate*'
21. HODOS-26. Files: `check/TermsGate.java`, `check/TermMeanings.java`, `TermsGateTest.java`. Tests first: `wordNamingOneTermAndAliasingAnotherGivesOneFindingNamingBoth`, `termDefinedInTwoFilesWithOtherTextNamesBothDefinitions`, `termDefinedTwiceWithEqualTextGivesNothing`. Check: ./gradlew :check:test --tests '*TermsGate*'
22. HODOS-27. Files: `check/SupersessionGate.java` (plain depth-first walk for the cycle), `SupersessionGateTest.java`. Tests first: `citationOfSupersededDecisionNamesRequirementAndBothDecisions`, `mentionInsideTheSupersedingDecisionGivesNothing`, `twoDecisionsSupersedingEachOtherGiveOneFindingNamingTheCycle`. Check: ./gradlew :check:test --tests '*SupersessionGate*'
23. HODOS-29. Files: `core/port/Symbols.java`, `adapter/java/JavaSymbols.java` (JavaParser lists the declared types of the source roots), `adapter/profile/ProfileReader.java` (code-symbol nodes from backticked words the port accepts; governs edges from the configuration), `Configuration.java` (`sources`, `governs`, symbol exemptions with reason), `check/SymbolsGate.java`, `gradle/libs.versions.toml`, lockfiles, verification metadata, `build-logic/allowed-licences.txt` if needed, `RingsTest.java`, `hodos.yml`, tests `SymbolsGateTest`, `JavaSymbolsTest`. Tests first: `classNoSourceRootHoldsNamesRequirementAndSymbol`, `backtickedCommandOrPathGivesNothing`, `governsGlobMatchingNoFileNamesCapabilityAndGlob`. Check: ./gradlew :check:test :adapter:test --tests '*Symbol*' && ./gradlew :cli:checkOwn

Stream 7
24. HODOS-31. Files: `core/index/Index.java`, `IndexNode.java`, `IndexEdge.java`, `IndexMeta.java`, `IndexCompiler.java`, `core/port/IndexStore.java`, `core/port/SpecTree.java` (`text(path)`), `adapter/index/IndexFile.java` (Jackson, keys and lists sorted, `\n`, SHA-256 from the JDK), `adapter/index/FreshIndex.java` (rebuilds when a source hash differs), `cli/IndexCommand.java`, `.gitignore` (`.hodos/`), `IndexCommandTest.java`, `IndexCompilerTest.java`. Tests first: `indexTwiceOverUnchangedTreeWritesEqualBytes`, `sameTreeUnderAnotherWorkingDirectoryGivesTheSameFile`, `verbAfterSpecChangeAnswersFromRebuiltIndex` (completed in step 28, here through `FreshIndex`). Check: ./gradlew :cli:test --tests '*IndexCommand*'
25. HODOS-32. Files: `core/index/Summary.java`, `Configuration.java` (`summary-cap`), `SummaryTest.java`. Tests first: `firstShallSentenceIsTheSummaryPrefixedByItsCapability`, `sentencePastTheCapEndsOnWordBorderAtOrUnderTheCap` (also a jqwik law), `requirementWithoutNormativeSentenceIsSummarisedByItsTitle`. Check: ./gradlew :core:test --tests '*Summary*'
26. HODOS-33. Files: `core/index/FlatIndex.java`, `core/index/Tokens.java`, `Configuration.java` (`index-cap` 8000), `cli/IndexCommand.java`, `cli/build.gradle` (task `indexOwn`: `hodos index` over hodos's tree), `hodos.root.gradle`, `FlatIndexTest.java`, `FlatIndexCommandTest.java`. Tests first: `threeRequirementsGiveThreeLinesOfIdAndSummary`, `flatIndexPastItsCapExitsOneNamingSizeAndCap`, `addedRequirementAddsOnlyItsLine`. Check: ./gradlew :core:test :cli:test --tests '*FlatIndex*' && ./gradlew :cli:indexOwn
27. HODOS-39. Files: `core/index/LlmsTxt.java`, `cli/ExportCommand.java`, `ExportLlmsTxtCommand.java`, `HodosCommand.java`, `ExportLlmsTxtCommandTest.java`. Tests first: `threeRequirementsGiveThreeLinkLinesOfTitlePathWithAnchorAndSummary`, `exportTwiceGivesEqualOutput`. Check: ./gradlew :cli:test --tests '*Export*'

Stream 8
28. HODOS-34. Files: `core/index/Words.java` (lower case under `Locale.ROOT`, split on what is no letter or digit), `Postings.java`, `Bm25.java`, `Search.java`, `IndexCompiler.java`, `cli/SearchCommand.java`, `SearchTest.java`, `SearchCommandTest.java`. Tests first: `wordOfOneTitleAndOtherBodiesRanksThatRequirementFirst`, `kindDecisionLimitsTheResultToDecisions`, `equalScoresAreOrderedByCanonicalId` (jqwik law), `queryNoNodeHoldsGivesEmptyResultAndExitZero`. Check: ./gradlew :core:test :cli:test --tests '*Search*'
29. HODOS-35. Files: `core/index/Synonyms.java`, `IndexCompiler.java` (terms), `Search.java`, `SynonymsTest.java`. Tests first: `queryByAliasEqualsQueryByCanonicalName`; `openGivenAliasExitsTwoNamingIt` lands in step 30. Check: ./gradlew :core:test --tests '*Synonym*'
30. HODOS-36. Files: `core/index/Open.java`, `Neighbours.java`, `cli/OpenCommand.java`, `NeighboursCommand.java`, `OpenCommandTest.java`, `NeighboursCommandTest.java`. Tests first: `openOfRequirementIdReturnsItAndItsScenariosAsWrittenAndNoOtherText`, `openOfUnknownIdExitsTwoNamingIt`, `openGivenAliasExitsTwoNamingIt`, `neighboursWithEdgeGovernsListsWhatThatKindReachesAndNothingElse`. Check: ./gradlew :cli:test --tests '*OpenCommand*' --tests '*NeighboursCommand*'
31. HODOS-38. Files: `core/index/Continuation.java` (the id encodes verb, arguments, offset and the index's hash), `core/index/Capped.java`, `Configuration.java` (a cap per verb, default 2000), the four commands (`--continue`), `ContinuationTest.java`. Tests first: `resultPastTheCapHoldsAtMostTheCapAndOneContinuationId`, `partsAskedUntilNoIdIsReturnedJoinToTheUncutResult` (jqwik law), `continuationAfterIndexChangeSaysSoAndNamesNoPartialResult`. Check: ./gradlew :core:test --tests '*Continuation*'

Stream 9
32. HODOS-37. Files: `core/index/Routes.java`, `Route.java`, `IndexCompiler.java`, `cli/RouteCommand.java`, `RouteCommandTest.java`. Tests first: `taskNamingPathUnderGovernsGlobPutsThatCapabilityFirst`, `taskNamingNoPathRanksCapabilitiesBySearchOverItsWords`, `taskMatchingNothingGivesEmptyAnswerAndExitZero`. Check: ./gradlew :cli:test --tests '*RouteCommand*'
33. HODOS-40. First a spike, not committed: the SDK's modern server answers `server/discover` over standard input and output; if it cannot, the fallback of the notes applies. Files: `core/index/Verbs.java` (the four verbs once, read by commands and tools), `adapter/mcp/McpServer.java`, `adapter/mcp/Tools.java`, `cli/McpCommand.java`, `gradle/libs.versions.toml`, lockfiles, verification metadata, `RingsTest.java`, `README.md`, `ARCHITECTURE.md`, `McpCommandTest.java`. Tests first: `discoverListsFourToolsInTheOrderRouteSearchOpenNeighbours`, `toolOpenAndCommandOpenReturnTheSameTextForOneId`, `toolResultPastTheCapIsCutAndCarriesContinuationId`, `callOfToolTheServerDoesNotListIsTheProtocolErrorNamingIt`. Check: ./gradlew :cli:test --tests '*Mcp*'

Stream 10
34. HODOS-30. Files: `docs/measurements.md` (one dated section: each repository at its commit, the hodos commit, findings per gate, thirty judged per gate, precision, the share in ignored paths and of explicit anchors), `docs/measurements/<date>-check/<repository>.baseline.json`, `docs/sources.md`. Corpora: hodos's own tree first, then jagt's OpenSpec tree, then three public OpenSpec repositories pinned by commit. A finding judged wrong is fixed here with its regression test; a gate under 0.9 is said so and repaired here. Test first: none, a measurement; each repair adds its own. Check: ./gradlew :cli:checkOwn
35. Close. Files: `ARCHITECTURE.md` (kinds table, library line, the gate's task list), `README.md`, `docs/sources.md` (JavaParser, the MCP Java SDK), `docs/decisions/` only if the owner answers an open question otherwise. `./gradlew pitest`: survivors on changed lines killed or a row in `gradle/mutants.tsv`; one review pass; the leak grep over `git diff --cached`. Check: ./gradlew gate --rerun-tasks
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Owner questions from HODOS-7, each with its recommendation, taken unless the owner answers otherwise:
- Must a mention or node pattern hold an id group? Recommended: yes, a node without an id cannot be referenced.
- Must in: name a declared file id? Recommended: yes, an undeclared one is a typo the loader should name.
- Ship slf4j-nop so the schema validator stops warning on stderr? Recommended: yes, runtime only, in adapter.

Plan notes, 2026-12-23.
Decided: a token is counted in `core` as characters divided by four, rounded up, no tokenizer library. Source: the vendor's token-counting page (the count is an API call and "an estimate"); jtokkit's newest release is 1.1.0 of 2024-07-19 and holds one vendor's encodings; a gate calls no network. The divisor is unmeasured.
Decided: BM25 is hodos's own code in `core/index`, Lucene's defaults k1 1.2 and b 0.75; Lucene is not used. Source: Lucene `SegmentInfos.write` gives every commit `StringHelper.randomId()`, so two builds differ; the index is one JSON file; `core` sees the JDK alone. Field weights title 3, summary 2, code anchors 2, body 1: unmeasured.
Decided: the MCP server is the protocol's Java SDK, `io.modelcontextprotocol.sdk:mcp` 2.2.1, its modern server, in `adapter/mcp`, over standard input and output. Source: the SDK's release notes (2.2.0 adds revision 2026-07-28, stateless). Fallback if the spike of step 33 fails: JSON-RPC over standard input and output written with Jackson, four tools and `server/discover`.
Decided: a term is marked, never inferred: the profile declares a glossary node rule and a mention rule into the namespace `term`; the built-in profile declares none until a tree has a glossary. Source: the requirement's title; `docs/research/consistency.md`, open question; an inferred use would report every common word.
Decided: a qualifier's alias is declared in the folder's manifest, read by the scope rule, the folder's name when absent. Source: the research note's open question; Structurizr hierarchical identifiers; an alias is the corpus's data, not the format's.
Decided: a manifest path is a JSON Pointer read by Jackson, not JSONPath; the example profile changes. Source: Jackson is already in `adapter`; one lookup does not earn a library.
Decided: a profile name finds `profiles/<name>/profile.yml` beside `hodos.yml`, a built-in the same path as a resource. Source: HODOS-7's recommended answer.
Decided: `slf4j-nop` stays `runtimeOnly` in `cli`, where HODOS-5 put it, not in `adapter` as the recommendation said. Source: `cli/build.gradle`; `ARCHITECTURE.md`, a library belongs to one ring.
Decided: hooks are found by `ServiceLoader`, the interface in `adapter/profile`; OpenSpec lists two, `scenario-clauses` and `change-deltas`. Source: `docs/research/format-profiles.md`, Profile design.
Decided: every Markdown page keeps its document, anchor and link facts whatever its role; a file with no role gives no typed node. Source: the `check` spec's links requirements; the profile spec, File selectors.
Decided: a node carries `fields` and an edge `attributes` and `resolved`; an OpenSpec requirement's id stays `<capability>#<title-slug>`, and the index spec's `check/no-such-requirement` is corrected. Source: `CanonicalId`; the graph spec.
Decided: a gate returns findings and notices (`GateResult`); `cli` prints each notice once on standard error. Source: the `check` spec, A gate reads the graph.
Decided: `hodos check <gate>` is one `GateCommand` registered per gate id; diagnostics become findings in one `StructureGate`. Source: `docs/rules/style.md`, Names; CPD's 74-token limit.
Decided: JSON for the report, the baseline and the index is written by Jackson in `adapter`; the baseline is `hodos-baseline.json` beside `hodos.yml`. Source: `ARCHITECTURE.md`, the library line; decision 0012 keeps `.hodos/` for generated files.
Decided: prose gates read the neutral document tree through `SpecTree.document`, and `open` reads source lines through `SpecTree.text`. Source: `SpecTree` already answers "what else the tree holds"; the closed node kinds hold no passage.
Decided: reachability and cycles are plain walks in `check`, no JGraphT. Source: `RingsTest`, `check` sees `core` and the JDK.
Decided: Java symbols are read by JavaParser 3.29.0 in `adapter/java`; an UpperCamelCase backticked word is a symbol; an exemption names the word and its reason. Source: JavaParser releases (3.28 adds the Java 25 syntax); the reachability exemption's shape.
Decided: `governs` globs of an OpenSpec tree come from `hodos.yml`; a format with a field for them uses a field rule. Source: OpenSpec has no such field; the example profile's `Applied in`.
Decided: defaults: page 500 lines, node 1200 characters, sentence 40 words, flat index 8000 tokens, answer 2000 tokens; no index page configured gives one notice. Source: the vendor's skills guidance (under 500 lines); the specs' own scenario numbers; all unmeasured.
Decided: the leak terms file is `leak-terms.local.txt`, and a terms file the ignore rules do not match exits 2. Source: HODOS-28, the list is never tracked.
Decided: `checkOwnLinks` becomes `checkOwn` (`hodos check`), with `profileTestOwn` and `indexOwn` beside it in `gate`. Source: `AGENTS.md`, hodos holds its own tree to every gate; `GateReachTest`.
Decided: the measurement is a section of `docs/measurements.md`, only the baselines are files; a wrong finding is fixed in this task, not split off. Source: `docs/measurements.md`, its first rule; this task's description.
Evidence (read 2026-12-23): github.com/modelcontextprotocol/java-sdk releases (2.2.1 of 10 Dec, 2.2.0 of 16 Nov; `server/discover` named for the client only, the server side and its stdio transport unverified); Maven Central metadata for `io.modelcontextprotocol.sdk:mcp` (2.2.1), `lucene-core` (10.6.1), `jtokkit` (1.1.0), `javaparser-core` (3.29.0, 2026-12-15); modelcontextprotocol.io specification 2026-07-28 changelog (`server/discover` a MUST, no `initialize`, tools SHOULD be listed in a deterministic order, `ttlMs` and `cacheScope` required on list results); Lucene `SegmentInfos.java`, main; Lucene `BM25Similarity` API page 10.3.0 (defaults; the numerator's form unverified); llmstxt.org (v2.1: an H1, a blockquote, H2 sections of `[name](url): notes` list items); the vendor's token-counting page; JavaParser releases (Java 25 as the top language level unverified).
Evidence, in the repository: `AGENTS.md`, `ARCHITECTURE.md`, the seven specs, `docs/research/` (three notes), decisions 0008, 0009, 0012, `docs/rules/`, every part HODOS-8 to HODOS-40, HODOS-5's and HODOS-7's notes, the `core`, `adapter`, `check` and `cli` sources, the build files.
Risks: `CollaboratorsTest`: `ProfileReader`, `CheckCommand`, `Gates` and `IndexCompiler` each want more than three collaborators; split by stage.
Risks: `RingsTest`: JavaParser, the MCP SDK and its Reactor and Jackson 2 dependencies stay in `adapter`; no `cli` signature holds their types; `core/index` and `core/graph` must not form a cycle.
Risks: `checkLicences`: JavaParser is dual LGPL or Apache-2.0, the MCP SDK's tree is unread; a licence the SBOM names otherwise fails the gate. Each new library changes every lockfile and the verification metadata.
Risks: changing `Node`, `Edge`, `Gate` and `SpecTree` touches every test builder and fake; CPD's 74 tokens and PMD's `TooManyMethods` bite in gate tests and in twelve near-equal gates.
Risks: hodos's own tree: the cited-line gate reads the `check` spec's scenario examples ("line 7") as citations; the sentence budget, the symbols gate (trailer names such as `Class`) and reachability (backlog, archived changes) will find things; each is fixed or exempted with its reason in its step.
Risks: the JDK glob `**/x/**` does not match `x/` at the root; the built-in profile's globs must match a tree rooted at the repository and at `openspec/`.
Risks: the flat index of hodos's own specs may pass 8000 tokens once every requirement has a line; `pitestDiff` runs on every step's changed lines, so the budget of a step is its mutants as well as its tests; JaCoCo 0.80 on records that only hold.
Risks: stream 9 is the least certain: the SDK's modern API "may change in minor releases until 3.0".
OPEN QUESTIONS: is `SpecTree.document` acceptable or must prose be a graph fact; should `index` default to a path; is characters-by-four the counter until HODOS-50 measures; which three public OpenSpec repositories.

Done: Stream 1 (HODOS-8, HODOS-9), the release commit "A file gets its role from the first matching selector"
Stream 1, plan corrected: `NodeRule` mirrors the YAML as `Selection` (select, levels, under-heading) and `IdRule` (column, pattern, heading-pattern), since Checkstyle caps a record at 8 components; `Column` is `Header` or `Position`; `FieldRule` gains its column. `Node` keeps a 4-argument constructor, so `TestGraphBuilder` did not change. `FileSelectors` and `NodeRules` are in `ConstructorsTest`'s awaiting-caller list until stream 3's `ProfileReader` calls them.
Decided (stream 1): front matter is a `FrontMatter` block of the neutral tree, read by `commonmark-ext-yaml-front-matter` 0.32.0 (BSD-2). Until scopes land, a canonical id is scoped by its file. A mention pattern must hold `id` (`prefix` and `n` for by-prefix); a node pattern need not, because an OpenSpec heading takes the title slug. A pattern's `title` group is the title; with no pattern the whole text is the title. `under-heading` matches any heading above. A field table is the first table under a heading, its head row a header and its body rows name and value. `ignore: {block: fenced}` drops fenced-block nodes. A leading `**/` also matches at the root. An empty id or slug gives no node. `SelectKeys` refuses a key the select does not read.
Review, rejected: (1) a field table's head row taken as a field: the GFM header is a header, and the corpora write `Field | Value`. (2) `pathAnIgnoreRuleMatchesGivesNoNodeAndNoMention` asserts only that there is no role: the mention scan of stream 2 reads only files with a role, and its test pins that. (3) a block ignore reaches only fenced-block nodes: mentions never read fenced blocks (stream 2, `MentionScan`).
Review, open: `FileSelectors` matches globs through the JDK default file system. On Windows that matcher ignores case and accepts `\\`. The fix belongs where the project picks a platform-neutral glob, for example JGit's `FastIgnoreRule`.
OPEN QUESTIONS (stream 1): a platform-neutral glob matcher, or is POSIX enough; gitignore semantics for `ignore` globs.
<!-- SECTION:NOTES:END -->
