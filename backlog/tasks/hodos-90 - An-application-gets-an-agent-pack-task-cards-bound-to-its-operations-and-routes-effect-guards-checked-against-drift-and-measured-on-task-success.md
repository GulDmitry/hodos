---
id: HODOS-90
title: >-
  An application gets an app index: task cards bound to its operations and
  routes, effect guards, checked against drift and measured on task success
status: In Progress
assignee: []
created_date: '2026-12-25T10:17:00Z'
updated_date: '2026-12-25T10:24:00Z'
labels:
  - pack
dependencies: []
priority: high
ordinal: 850
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
A spec for developers says how an application is built; an agent pack says what a user or a tester can do in it: a task index, task cards (role, preconditions, steps bound to real API operations or UI routes, the expected result, pre- and postconditions per step), the states a business object passes, effect classes (read, write, outward, irreversible) and a glossary. hodos builds it from what it already reads (OpenAPI, routes, schema, catalogs, specs, wiki pages), serves it over MCP and files, fails a gate when the application drifts from it, and measures it by task success. Evidence: docs/research/agent-packs.md. In the first iteration, before the release.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 hodos pack writes a task index and task cards for a tree whose profile reads its operations and routes, each step naming a node the graph holds
- [ ] #2 a pack gate fails when a card names an operation, route or state the application no longer holds
- [ ] #3 each step carries an effect class derived from its operation, and an outward or irreversible step is marked for human confirmation
- [ ] #4 the pack is served over MCP beside the spec tools and as plain files
- [ ] #5 task success with the pack against without it, at an equal token budget, is measured on a public app and on a private app by a local model or Claude only, the private result kept local and published as aggregates only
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
Three streams, 17 steps, one commit. Speed first: a step runs its targeted test alone; the one `./gradlew gate` is step 17.
Terms: the spec index is the flat index of [0009], how the application is built; the app index is what this task builds,
what a user or a tester can do in it. API first: a step binds to an operation; a UI route only where its scenario names none.

Stream 1: the app index from the graph, `hodos app-index`, plain files, effect classes (criteria 1, 3, files of 4). Its
step 1 is the contract the other streams branch from.
Stream 2: the drift gate and the MCP tools (criteria 2, MCP of 4). Branches after step 1.
Stream 3: the score and the two measurements (criterion 5). Code branches after step 1; its runs need streams 1 and 2 merged.
Merge order: 1, 2, 3. Disjoint files: stream 1 `core/appindex/**`, `core/config/AppIndex*.java`, `adapter/appindex/**`,
`adapter/config/**`, `cli/AppIndex*.java` but `AppIndexScore*`, `Hodos.java`, `examples/app-index/**`, the change folder;
stream 2 `check/AppIndex*.java`, `cli/Gates.java`, `cli/src/test/resources/.stand/app-index/**`, `adapter/mcp/**`,
`cli/Mcp*.java`, `cli/Serving.java`; stream 3 `nav/AppIndexScore*.java`, `adapter/nav/AppIndexResults*.java`,
`cli/AppIndexScore*.java`, `local/app-index/**`. The one shared line, `score` registered in `AppIndexCommand`, is added
when stream 3 merges.

Stream 1

1. The contract. Files: `openspec/changes/hodos-90-app-index/` (proposal, tasks, `specs/app-index/spec.md` with every
   requirement and scenario of the three streams, `specs/mcp/spec.md` delta), `core/appindex/` records `AppIndex`, `Card`,
   `Step`, `Effect` (`READ`, `WRITE`, `OUTWARD`, `IRREVERSIBLE`), `Binding` (`OPERATION`, `ROUTE`), port
   `core/port/AppIndexStore`, `core/config/AppIndexSettings` (keys `app-index.path`, `app-index.outward`,
   `app-index.irreversible`, none by default). No test: records and a port hold no case.
   Check: `openspec validate hodos-90-app-index --strict && ./gradlew :core:compileJava`
2. A card per requirement. Files: `core/appindex/AppIndexCompiler.java`, its test. A card is a requirement holding a
   `specifies` edge to an operation or a UI state; its steps are those edges in source order; a scenario naming an
   operation gives an API step with the route it also names as fallback; one naming only a UI state gives a UI step (route
   plus expected state, no more in this iteration). Tests first:
   `requirementNamingTwoOperationsGivesOneCardWithTwoStepsInSourceOrder`,
   `scenarioNamingAnOperationAndAScreenBindsTheOperationAndKeepsTheRouteAsFallback`,
   `scenarioNamingOnlyAScreenGivesAUiStep`, `requirementNamingNoOperationGivesNoCard`,
   `cardListsTheStatesItsClausesName`. Check: `./gradlew :core:test --tests '*AppIndexCompiler*'`
3. Effect classes. Files: `core/appindex/Effects.java`, its test. `GET`, `HEAD`, `OPTIONS` read; `POST`, `PUT`, `PATCH`
   write; `DELETE` irreversible; an operation or route a glob of `app-index.outward` or `app-index.irreversible` matches
   takes that class; a UI step is write unless a glob matches; outward and irreversible carry `confirm: human`. Tests
   first, one parameterized: `stepTakesItsEffectFromItsOperationsMethod`;
   `operationUnderAnOutwardGlobIsOutwardAndMarkedForConfirmation`, `deleteIsIrreversibleAndMarkedForConfirmation`.
   Check: `./gradlew :core:test --tests '*Effects*'`
4. The rendering. Files: `core/appindex/TaskLines.java` (one line a card: id, title, its strongest step's effect, under
   100 tokens by `Tokens`), `core/appindex/CardText.java` (title, preconditions from WHEN, numbered steps each one fields
   line `<operation or route> · <effect> · confirm` then the scenario's WHEN and THEN as written, expected result from
   THEN, states), their tests. Tests first: `appIndexHoldsOneLineACardSortedById`,
   `stepPrintsItsOperationEffectAndConfirmationBeforeItsProse`, `cardPastItsCapIsCutWithAContinuation`.
   Check: `./gradlew :core:test --tests '*TaskLines*' --tests '*CardText*'`
5. The files and the configuration. Files: `adapter/appindex/AppIndexFolder.java` (writes `app-index.md`,
   `cards/<id>.md`, `app-index.json`: each card's steps with node ids and a fingerprint of its source),
   `adapter/appindex/AppIndexFile.java` (reads `app-index.json`, the `AppIndexStore`),
   `adapter/config/ConfigurationReader.java`, `core/config/Configuration.java`, tests. Tests first:
   `appIndexWrittenTwiceIsByteEqual`, `storedAppIndexReadsBackEveryStepsNodeId`, `outwardGlobThatIsNoGlobFailsNamingItsKey`.
   Check: `./gradlew :adapter:test --tests '*AppIndex*' --tests '*ConfigurationReader*'`
6. The command. Files: `cli/AppIndexCommand.java`, `cli/Hodos.java`, `cli/AppIndexCommandTest.java`.
   `hodos app-index [--out <dir>]` writes to `app-index.path`; a tree whose layers give no operation and no route prints
   one notice and writes nothing. Tests first:
   `appIndexOverATreeWithAnApiDescriptionWritesItsTaskLinesAndCardsEachStepNamingAGraphNode`,
   `appIndexOverATreeWithNoOperationWritesNothingAndSaysSo`. Check: `./gradlew :cli:test --tests '*AppIndexCommand*'`
7. The synthetic fixture. Files: `examples/app-index/shop/` (an OpenAPI description, a routes file, a `tasks` capability
   of four requirements written in the shape of the private application's flows, every name invented, its committed
   `app-index/`), `hodos.yml` exemption row for it, `cli/build.gradle` task `appIndexExample` (`hodos app-index` into a
   build folder, fails when it differs from the committed one), reached by `gate`.
   Check: `./gradlew :cli:appIndexExample :cli:test --tests '*GateReach*'`

Stream 2

8. The gate. Files: `check/AppIndexGate.java`, its test over a fake tree. Findings: `app-index-dangling`, a stored step
   naming an operation, route or state the graph no longer holds; `app-index-stale`, a stored card whose fingerprint
   differs from this tree's compile, a card added or gone. No stored app index: one notice. Tests first:
   `storedStepNamingARemovedOperationIsReportedWithItsCard`, `storedStepNamingARemovedRouteIsReportedWithItsCard`,
   `storedCardNamingARemovedStateIsReported`, `cardWhoseRequirementChangedIsReportedStale`,
   `treeWithNoStoredAppIndexGivesOneNoticeAndNoFinding`. Check: `./gradlew :check:test --tests '*AppIndexGate*'`
9. The gate wired. Files: `cli/Gates.java` (id `app-index`, its description, built with `AppIndexFile`),
   `.stand/app-index/` (a clean tree, one planted tree per finding class), the command test's rows. hodos's own tree names
   no operation: `checkOwn` prints the notice. Test first:
   `checkAppIndexOverATreeWhoseApiLostAnOperationExitsOneNamingTheCard`.
   Check: `./gradlew :cli:test --tests '*CheckRun*' --tests '*Gates*'`
10. The MCP tools. Files: `adapter/mcp/Catalog.java`, `Tools.java`, `ToolServer.java`, `cli/McpCommand.java`,
    `cli/Serving.java`, tests. `hodos mcp --app-index` and `hodos serve --app-index` add `tasks` (the task lines, capped,
    a continuation id) and `task` (one to five cards by id) after the spec index's tools; each description names the
    confirmation mark and says hodos calls nothing. Tests first: `appIndexSwitchedOnListsTasksAndTaskAfterTheFiveVerbs`,
    `taskToolReturnsTheCardFileAsWritten`, `appIndexSwitchedOnOverATreeWithNoneIsRefusedNamingIt`,
    `withoutTheSwitchTheListHoldsFiveTools`.
    Check: `./gradlew :adapter:test --tests '*mcp*' && ./gradlew :cli:test --tests '*Mcp*'`

Stream 3

11. The score. Files: `nav/AppIndexScore.java` (over `Paired` and `ClusteredError`), `adapter/nav/AppIndexResults.java`
    (reads rows `case, arm, seed, passed, tokens, steps`), `cli/AppIndexScoreCommand.java`, tests.
    `hodos app-index score <results> --ceiling <tokens>` prints each arm's pass rate, mean tokens and steps, and the paired
    difference to the first arm with its error; a run past the ceiling counts as failed; fewer than three seeds exits 2;
    `--private` prints totals only, no case id. Tests first: `twoArmsOverThreeSeedsGiveOnePairedDifferenceWithItsError`,
    `runPastTheTokenCeilingCountsAsFailed`, `twoSeedsExitTwoNamingTheMinimum`, `privateScorePrintsNoCaseId`.
    Check: `./gradlew :nav:test --tests '*AppIndexScore*' && ./gradlew :cli:test --tests '*AppIndexScore*'`
12. The runner, a spike of half a session, no tracked file. AppWorld in a Python 3.11 environment under
    `local/app-index/appworld/`; its own agent package against the local model's OpenAI-compatible endpoint, a context
    prefix file and a token count per run; if it takes neither, a terminal agent over AppWorld's MCP server and
    `hodos mcp --app-index`. Check: one train task runs to `appworld evaluate` under each arm.
13. The public cards, in `local/app-index/appworld/tree/` only (AppWorld asks that nothing derived from its bundles is
    published in plain text): the apps' OpenAPI files as `layers.openapi`, a `tasks` capability of about thirty cards
    written by hand from the API documentation and the train split, before any dev task is read; `hodos app-index` and
    `hodos check app-index` green over it.
14. The public run. The first ten task ids of the dev split, sorted; two arms, the stock agent and the stock agent with
    the app index, both ending at one token ceiling fixed from three train tasks before the run; three seeds; sixty runs
    on Qwen3.5-9B Q4_K_M. Check: `hodos app-index score local/app-index/appworld/results.tsv --ceiling <t>`
15. The private run, all of it in `local/app-index/private/`. The application's API description (from its own exporter
    where the checkout holds none) and routes as layers, about ten hand-written cards; eight tasks with an end state read
    back through the API; the same two arms and ceiling rule, three seeds; a Claude session or the local model, on the DEV
    environment only, API calls first, a browser only for a UI step, nothing deleted, a credential read from a named
    environment variable. Check: `hodos app-index score local/app-index/private/results.tsv --ceiling <t> --private`

Closing, after the merges

16. The record. Files: `docs/measurements.md` (the public table with its sample size, AppWorld's version, the hodos
    commit, model, seeds; the private row as aggregates of "a private production-grade application"),
    `docs/research/agent-packs.md` (what the pilot settled, what stays unmeasured; "agent pack" there named the app index),
    `docs/decisions/0024-*.md` and its README row, `ARCHITECTURE.md` (the kind `app index`, the commands), `README.md`
    (spec index and app index told apart), `openspec/specs/README.md`, `hodos.yml` (`governs` for `app-index`), the change
    archived, each built requirement naming its code anchor.
17. The one gate. `./gradlew gate`; pitest survivors on the changed lines killed; one review pass; the leak grep over
    `git diff --cached`; the worktrees and branches removed; one commit.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Decided (the owner, 2026-12-25): the app index ships before the release as its own capability, built from the graph hodos reads; "spec index" names today's flat index, "app index" what this task builds, and the capability, command and files carry that name, not "pack"; few large streams in parallel worktrees, targeted tests per step, one gate at the end; the private run stays in `local/`, tracked files get a synthetic fixture and aggregates; the public measurement is the smallest AppWorld run the local model can do, the equal-token arm mandatory; a step binds to an API operation first, a UI route only where no operation covers it, the UI binding thin (route plus expected state) in this iteration.
Decided: no new node or edge kind: a card is a requirement holding a `specifies` edge to an operation or UI state, a step one such edge. Source: graph spec (closed kinds), agent-packs.md "compiled view of the graph". The note's `task` kind is not added.
Decided, chosen unasked: card grain is one per requirement, the grain of the spec index (0009). Revisit: a score arm with one card per scenario.
Decided, chosen unasked: a step is one fields line plus the scenario's own WHEN and THEN, extracted, never generated. Revisit: a score arm with the fields line alone.
Decided, chosen unasked: effect from the HTTP method; outward and a non-DELETE irreversible only from the globs `app-index.outward` and `app-index.irreversible`, since no API description field states them; a UI step is write unless a glob matches. Revisit when a layer gives an emits edge per operation.
Decided: drift is checked against the stored `app-index.json`: `app-index-dangling` and `app-index-stale`. The note's other gates (card cap, near-duplicate titles, label not in a catalog) are not built: no criterion asks.
Decided: not built, no criterion asks: glossary and per-entity state pages, skill-folder and Arazzo export, cards proposed by a model, the tester arm with seeded faults, the frontier-model arm. A card lists the states its clauses name.
Decided: hodos executes no call; the agent's runner does. hodos scores a results table. Source: agent-packs.md "What hodos can do".
Decided: equal budget is one token ceiling for both arms, a run past it a failure, so the control spends on steps what the other arm spends on cards. Source: arXiv 2606.15017 as the note reads it.
Decided: sample: 10 dev tasks, 2 arms, 3 seeds, one local model: a pilot, reported with its error; under the error it gives no verdict on the note's 10-point threshold.
Decided: AppWorld's cards, API files and transcripts stay in `local/`; the tracked example is a synthetic shop. Source: AppWorld README, licence section, read 2026-12-25.
Decided: hodos's own tree names no operation, so `checkOwn` gives the gate's notice; the gate reaches a real app index through `appIndexExample`.
Decided: one commit (Definition of Done 8), the three streams squashed.
Evidence: docs/research/agent-packs.md, whole, 2026-12-25. AppWorld README (github.com/StonyBrookNLP/appworld), 2026-12-25: HTTP API server, MCP server, `appworld evaluate`, Python 3.11, encrypted bundles; split sizes and the evaluate output not on the page, unverified. AppWorld guide `guides/evaluating_terminal_agents.md`, 2026-12-25: `initialize`, `save`, evaluate per task, "a bit experimental". The local model answers at its endpoint, 2026-12-25.
Risks: a floor: the best model at publication solved about 49% of AppWorld's normal tasks, a 9B model may pass none, and ten tasks give a wide error. The runner is unverified: whether AppWorld's agent takes a prefix and reports tokens against a local endpoint. AppWorld wants Python 3.11; the machine has 3.15. The private checkout may hold no API description. Rule tests: three collaborators in `AppIndexCompiler` and `AppIndexGate`; CPD between the two index compilers; JaCoCo per module; `GateReachTest` for `appIndexExample`; the mcp spec's five-tool scenario and the 600-character description cap; test data budgets; the leak grep over the fixture. One gate at the end finds every stream's lint and mutant debt at once. A card derived from a developer spec's requirement may be no user task: measured only with hand-written cards. Two things named index: the `index` gate and command stay the spec index's.
OPEN QUESTIONS: whether the task this one must precede should name it as a dependency; whether the pilot's ten tasks are enough for the owner or a longer run follows; which runner the spike keeps; whether the task's title and the note's file name move from "agent pack" to "app index".

Chosen unasked (orchestrator): HODOS-88 depends on HODOS-90; the pilot size stands; the public pilot runs on the local llama-server through the nav model port, the private DEV run in a Claude session; the title says app index.
Plan fixed, step 2: a scenario's code span gave no `specifies` edge (`OwnCode` leaves out nested nodes; the consistency spec said "its own lines"), so `LayerTree` also reads the code spans of a requirement's scenarios, the edge still from the requirement; the change carries the consistency delta.
Plan fixed, step 5: one adapter class, `AppIndexFolder`, writes the folder and reads `app-index.json` as the `AppIndexStore`; no `AppIndexFile`. Step 6: the command is registered in `HodosCommand`, not `Hodos.java`.
Plan fixed: the change stays open in the stream commits, so stream 3 adds its anchor; step 16 archives it.
Chosen unasked (stream 1): preconditions are the scenarios' GIVEN, not WHEN (WHEN is the step's action); source order is line order, two edges on one line by node id (the graph sorts edges, no column kept); `app-index.path` defaults to `app-index`; a card's continuation key is the first 12 hex digits of its fingerprint.
Done: Stream 1 (steps 1-7) 8ad53d1
Plan fixed, step 8: the findings are of the gate `app-index`, told apart by their message (a node the tree no longer holds; a card stale, gone or missing), not by two finding ids; the path is the stored `app-index.json`, line 1.
Plan fixed, step 10: `Catalog` and `ToolServer` take a value record `OptIns` (check, app index) instead of a fourth parameter (`CollaboratorsTest`), `Serving` a record `Switched`; the cards are read by `AppIndexTasks` in `cli`. `checkAppIndexOverATreeWhoseApiLostAnOperationExitsOneNamingTheCard` is the stand row `.stand/app-index/dangling`, run by `HodosTest`.
Open for the closing: `hodos.yml` `governs` for `app-index` (`core/appindex/**`, `adapter/appindex/**`, `check/AppIndexGate.java`, `cli/AppIndex*.java`), the `openspec/specs/README.md` row, the change archived.
Done: Stream 2 (steps 8-10), the commit after 8ad53d1 on this branch; stream 3 and the closing remain.
Plan fixed, step 11: a results row is the core record `core/nav/TaskRun`, since `adapter` does not see `nav`; `AppIndexScore` refuses fewer than three seeds of a task in an arm, or one task, arm and seed twice, with a `CaseException` (the command maps it to exit 2); `totals()` is the `--private` print, `text()` adds one line a task; the results file is TSV with a fixed header, read by a tab split (TSV allows no tab inside a field), no CSV library added.
Measure later: the public AppWorld pilot (10 dev tasks, 2 arms, 3 seeds, Qwen3.5-9B) scored by `hodos app-index score`, decides criterion 5's public row.
Measure later: the private DEV run (8 tasks, 2 arms, 3 seeds) scored with `--private`, decides criterion 5's private aggregate.
Open for stream 3: `cli/AppIndexScoreCommand.java` and its tests, `score` registered in `AppIndexCommand`.
Done: Stream 3 step 11 (AppIndexScore, AppIndexResults), the commit adding them; steps 12-17 and `AppIndexScoreCommand` remain.
<!-- SECTION:NOTES:END -->
