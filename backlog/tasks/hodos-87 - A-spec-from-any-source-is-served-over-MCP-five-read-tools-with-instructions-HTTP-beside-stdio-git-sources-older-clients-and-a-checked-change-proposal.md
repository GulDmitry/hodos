---
id: HODOS-87
title: >-
  A spec from any source is served over MCP: five read tools with instructions,
  HTTP beside stdio, git sources, older clients, and a checked change proposal
status: To Do
assignee: []
created_date: '2026-12-24T08:25:00Z'
updated_date: '2026-12-24T22:16:00Z'
labels:
  - mcp
dependencies:
  - HODOS-83
priority: low
ordinal: 450
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: an agent working on code reaches the spec it implements through one server, with the fewest tokens and hops (docs/research/mcp-surface.md).
What: read tools spec_index (the flat index, new), spec_route (with its top requirement ids), spec_search, spec_open (one to five ids), spec_neighbours, each with a description, parameter descriptions, enums and required marks, plus server instructions whose first 512 characters stand alone; an opt-in spec_check; one endpoint per tree over stdio and Streamable HTTP (localhost and a bearer token; OAuth through a gateway); a source named as a folder or a git URL and ref, rebuilt on a signal, never a timer; clients of the older protocol era served the same tools. Write-back stage A: the server writes nothing, the agent writes an OpenSpec change folder and spec_check judges it.
Decided: tool names stay the CLI verbs until the nav naming experiment says otherwise; stage B (a change_propose tool writing a branch) only by a new decision record the owner approves; hodos is not published to any MCP registry: users clone the repository and run the server locally; advise stays CLI-only.
Experiments (nav arms): tool names, descriptions, caps, a mixed raw-files-plus-tools arm (are the tools called at all), hops with spec_index, a tree argument against an endpoint per tree; compatibility and stage A as fixtures.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 tools/list gives the five read tools in fixed order, each with a description, parameter descriptions and required marks, and initialize returns server instructions
- [ ] #2 spec_index returns the flat index under its cap, and spec_open with three ids returns the three nodes verbatim
- [ ] #3 A server started on a git URL and ref answers spec_search from that revision, and after a rebuild signal from the new one
- [ ] #4 The same tools answer over stdio and over HTTP; an HTTP request without the bearer token is refused
- [ ] #5 spec_check over a change folder with a broken link returns that one finding; no tool writes a file
- [ ] #6 Each nav experiment named in the description is recorded in docs/measurements.md with its paired difference and error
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
Four streams, about one commit each. Streams 1, 2 and 3 touch disjoint files and build in parallel worktrees cut from
`release` after HODOS-83 lands; they merge in the order 1, 2, 3. Stream 4 is built on the merged `release`.
A step's check is one targeted test run; `./gradlew gate` runs once, at the end of the iteration (the loop's END), never per step or stream.

Stream 1: the surface (core/index, adapter/mcp/Tools and ToolServer, the cli verbs, the `mcp` spec). Steps 1-7.
Stream 2: transport and sources (new files only: adapter/mcp HTTP classes, adapter/source, the Jetty dependency). Steps 8-11.
Stream 3: nav variants (core/nav, nav/, adapter/config/NavKeys, the nav spec delta). Steps 12-14.
Stream 4: integration, own-tree gate, experiments, records (after 1, 2, 3 merged). Steps 15-20.

Stream 1

1. The change folder and the new capability. Files: `openspec/changes/hodos-87-serve-a-spec-over-mcp/` (proposal, deltas:
   `index` loses "The MCP server serves the same four verbs", gains the `index` verb, `open` with one to five ids,
   `route` with requirement ids; new capability `mcp` with one requirement per step 3-6, 8-11, 15-16), `hodos.yml`
   (`code.governs.mcp`: `adapter/src/main/java/dev/hodos/adapter/mcp/**`, `adapter/src/main/java/dev/hodos/adapter/source/**`,
   `cli/src/main/java/dev/hodos/cli/Mcp*.java`, `Serve*.java`, `Source*.java`; the mcp glob leaves `index`),
   `openspec/specs/README.md`. No test. Check: `openspec validate serve-a-spec-over-mcp --strict`.
2. The fifth verb. Files: `core/index/Verb` (`INDEX` first, no argument but `continue`; `parameters()` keeps
   returning names so `nav` compiles unchanged), `core/index/Verbs` (a verb with no argument is not refused; cap
   `caps.index-tokens`, 2000), `core/config/Caps`, `adapter/config/ConfigurationReader`. Test first, `VerbsTest`:
   `theIndexVerbReturnsTheFlatIndexCutAtItsCapWithAContinuation`. Check: `./gradlew :core:test --tests '*VerbsTest'`.
3. `open` takes one to five ids. Files: `core/index/Verbs`, `core/index/Open`, `cli/OpenCommand`. Tests first, `VerbsTest`:
   `openWithThreeIdsReturnsTheThreeNodesVerbatimInTheOrderAsked`, `openWithSixIdsIsRefusedNamingTheLimitOfFive`,
   `openWithOneUnknownIdAmongThreeIsRefusedNamingIt`; `OpenCommandTest`: the first case through the command.
   Check: `./gradlew :core:test --tests '*VerbsTest' :cli:test --tests '*OpenCommandTest'`.
4. `route` names requirement ids. Files: `core/index/Routes`, `core/index/Route`, `Caps` (`caps.route-requirements`, 3,
   unmeasured). Test first, `RoutesTest`: `aRoutedCapabilityNamesItsThreeBestRequirementIds`.
   Check: `./gradlew :core:test --tests '*RoutesTest'`.
5. Described tools. Files: `core/index/Parameter` (new record: name, description, required, many, values),
   `core/index/Verb` (`schema()`; each description states purpose, when to call, what comes back, the next call, under
   600 characters), `adapter/mcp/Tools` (description, `required`, `open`'s `id` as an array of one to five strings, `kind` and
   `edge` enums from the profile's kinds handed in by `cli/McpCommand`). Tests first, `ToolServerTest`:
   `theToolListHoldsTheFiveReadToolsInFixedOrderEachDescribed`, `everyParameterIsDescribedAndTheRequiredOnesAreMarked`,
   `kindAndEdgeAreEnumsOfTheProfilesKinds`. Check: `./gradlew :adapter:test --tests '*ToolServerTest'`.
6. Instructions and steering lines. Files: `core/index/Instructions` (new: generated from the tree's name and its
   capability list; the first 512 characters end on a sentence and stand alone; 2000 at most), `core/index/Steering`
   (new: a cut answer's last line names the continuation and the narrower call, an empty answer says so and names the
   next tool; applied by the tool, never by the command), `adapter/mcp/ToolServer` (the builder's `instructions`),
   `adapter/mcp/Tools`, `cli/McpCommand` (`--name`, default the root folder's name). Tests first,
   `InstructionsTest`: `theFirst512CharactersOfTheInstructionsEndOnASentence`,
   `instructionsOfATreeWithFortyCapabilitiesStayUnder2000Characters`; `SteeringTest`:
   `anEmptySearchSaysSoAndNamesRoute`, `aCutAnswerNamesItsContinuationAndTheNarrowerCall`; `ToolServerTest`:
   `discoveryReturnsTheServerInstructions`. Check: `./gradlew :core:test --tests '*InstructionsTest' --tests '*SteeringTest' :adapter:test --tests '*ToolServerTest'`.
7. The opt-in `check` tool and the older era over stdio. Files: `adapter/mcp/Judging` (new port: a scope in, an `Answer`
   out), `adapter/mcp/Tools` (a sixth tool only when a `Judging` is given; a scope leaving the tree is refused),
   `adapter/mcp/ToolServer` (a line opening with `initialize` and no modern version claim goes to the SDK's legacy
   stateless server built from the same tools; no own JSON-RPC), `cli/McpCommand` (`--check`, the `Judging` built from
   `CheckRun`). Tests first, `ToolServerTest`: `aLegacyInitializeReturnsTheInstructionsAndTheSameToolList`,
   `theCheckToolIsListedOnlyWhenSwitchedOn`; `McpCommandTest`:
   `checkOverAChangeFolderWithABrokenLinkReturnsThatOneFinding`, `noToolCallChangesAFileOfTheTree` (every tool called,
   the tree byte-equal after, `.hodos/` aside). Check: `./gradlew :adapter:test --tests '*ToolServerTest' :cli:test --tests '*McpCommandTest'`, then `./gradlew gate`.

Stream 2

8. The dependency and its record. Files: `gradle/libs.versions.toml` (Jetty 12.1.16, the EE11 servlet module),
   `adapter/build.gradle`, the lockfiles, `gradle/verification-metadata.xml`, `build-logic/allowed-licences.txt` if the
   licence is new, `docs/decisions/<next>-the-mcp-server-speaks-http-and-both-eras.md` (supersedes 0015's stdio-only
   and modern-only lines and 0009's "four verbs"), `docs/research/mcp-surface.md` (the Unread rows read today: the
   authorization page, the SDK's legacy server and servlet transports). No test.
   Check: `./gradlew resolveAndLockAll --write-locks`, then `./gradlew --write-verification-metadata sha256 :adapter:compileJava checkLicences`.
9. HTTP endpoints with their guards. Files (new): `adapter/mcp/HttpEndpoints` (Jetty; one servlet path per tree name,
   `/<name>/mcp`; binds the host given, 127.0.0.1 by default), `adapter/mcp/BearerFilter` (a missing or wrong token
   gets 401 with `WWW-Authenticate: Bearer`, compared in constant time), `adapter/mcp/OriginFilter` (a present Origin
   that is not the bound host gets 403). They take servlets, so stream 1's classes are not touched. Tests first,
   `HttpEndpointsTest`: `aRequestWithoutTheBearerTokenIsRefusedWith401`, `aRequestFromAnotherOriginIsRefusedWith403`,
   `twoTreesAnswerOnTwoPaths`; the 405 is the SDK servlets', pinned by step 15's test over the real servlets.
   Check: `./gradlew :adapter:test --tests '*HttpEndpointsTest'`.
10. The era of an HTTP request. File (new): `adapter/mcp/EraSwitch`, a servlet over two: a request whose
    `MCP-Protocol-Version` is 2026-07-28 goes to the modern servlet, any other or none to the SDK's legacy stateless
    servlet, both on one path. Test first, `EraSwitchTest`: `aRequestReachesTheServletOfTheEraItsVersionNames`
    (2026-07-28 and 2025-06-18). Check: `./gradlew :adapter:test --tests '*EraSwitchTest'`.
11. A git source. Files (new): `adapter/source/GitSource` (JGit: a bare mirror and one checkout per commit under
    `<cache>/<hash of the URL and ref>/`, resolve a ref to a commit, switch a `HEAD` pointer file by an atomic move;
    `served` reads the pointer, `refresh` fetches), `adapter/source/Source` (a location with `://` is a git URL at a ref,
    any other a folder), `adapter/source/package-info.java`. Tests first, `GitSourceTest` over a repository built in
    `@TempDir`: `aBranchIsServedAtItsResolvedCommit`, `aRefreshAfterNewCommitMovesThePointerToIt`,
    `aPinnedCommitNeverMovesOnRefresh`, `aRefNoCommitCarriesIsRefusedNamingIt`; `SourceTest`:
    `aLocationWithoutSchemeIsServedAsTheFolderItNames`, `aGitUrlIsServedFromItsCheckoutAtTheRef`.
    Check: `./gradlew :adapter:test --tests '*GitSourceTest'`, then `./gradlew gate`.

Stream 3

12. A wrong-tool call is counted. Files: `core/nav/Step` or `Score` (a call of a tool the arm lists that cannot answer
    the step: an id tool given no id of the index, a search after the gold was opened is not one), `nav/Scorer`,
    `nav/Report`, `adapter/json/NavReportJson`, nav spec delta in the change folder of step 1 (its `specs/nav/`, a
    file stream 1 does not write). Test first, `ScorerTest`: `aCallOfAListedToolThatCannotAnswerIsCountedAsAWrongToolCall`.
    Check: `./gradlew :nav:test --tests '*ScorerTest'`.
13. An arm takes a variant. Files: `core/nav/Variant` (new enum: `prefixed`, `described-today`, `described-example`,
    `cap-1000`, `cap-4000`, `tree-argument`), `core/nav/ArmSpec` (new record: arm and optional variant, written
    `tools+prefixed`), `core/nav/Arm` (`TOOLS`: every verb, the baseline of the six experiments), `nav/ArmTools`,
    `nav/Bench`, `adapter/config/NavKeys`. Tests first, `ArmToolsTest`: `theToolsArmListsEveryVerbInTheServersOrder`,
    `thePrefixedVariantNamesEachToolWithSpec`, `theCap1000VariantCutsAnAnswerAt1000Tokens`,
    `theTreeArgumentVariantAnswersFromTheTreeNamed`; `NavKeysTest`: `anUnknownVariantFailsNamingTheKeyNavArms`.
    Check: `./gradlew :nav:test --tests '*ArmToolsTest' :adapter:test --tests '*NavKeysTest'`.
14. The mixed arm. Files: `core/nav/Arm` (`MIXED`: the raw-file tools beside the verbs), `nav/ArmTools`, `nav/Pages`,
    `nav/Report` (the share of runs calling a verb). Tests first, `ArmToolsTest`:
    `theMixedArmListsTheRawToolsBesideTheVerbs`; `ReportTest`: `theShareOfRunsCallingAVerbIsReported`.
    Check: `./gradlew :nav:test --tests '*ArmToolsTest' --tests '*ReportTest'`, then `./gradlew gate`.

Stream 4

15. `hodos serve` and `hodos source refresh`. Files (new): `cli/ServeCommand` (`--tree <name>=<folder or git URL>` many,
    `--ref`, `--cache`, `--host`, `--port`, `--check`; the token from the environment variable `HODOS_MCP_TOKEN`; a
    host that is not loopback with no token exits 2), `cli/SourceCommand`, `cli/SourceRefreshCommand` (fetches and moves
    the pointer; the running server needs no message, its next call sees other source hashes and rebuilds);
    `cli/HodosCommand`, `cli/McpCommand` (`--tree` takes a git URL too). Tests first, `ServeCommandTest`:
    `theSameToolsAnswerOverStandardInputAndOverHttp`, `aHostOtherThanLoopbackWithoutATokenExits2NamingTheVariable`;
    `SourceRefreshCommandTest`: `aServerOnAGitRefAnswersSearchFromThatRevisionAndAfterARefreshFromTheNewOne`.
    Check: `./gradlew :cli:test --tests '*ServeCommandTest' --tests '*SourceRefreshCommandTest'`.
16. hodos serves its own tree in the gate. Files: `cli/build.gradle` (`mcpOwn`, cacheable like `indexOwn`: `hodos mcp
    --tree . --check` fed `cli/src/own/mcp-requests.jsonl`, failing on instructions past their caps, a description
    past 600 characters, an `index` answer past its cap, or a finding from `check`), `build.gradle` (`gate` depends on
    it), `ARCHITECTURE.md`. Tests: `GateReachTest` and `OwnRunInputsTest` hold it with no change to them; every
    finding it prints over hodos's specs, docs and backlog is fixed, none baselined. Check: `./gradlew :cli:mcpOwn :cli:test --tests '*GateReachTest' --tests '*OwnRunInputsTest'`.
17. The variants that need stream 1. Files: `core/nav/Variant` (`route-ids`, `open-many`, `with-index`, `instructed`,
    `entry-line`), `nav/ArmTools` (instructions and the generated entry-file line as the run's context),
    `adapter/config/NavKeys`. Tests first, `ArmToolsTest`: `theInstructedVariantPutsTheServerInstructionsBeforeTheTask`,
    `theOpenManyVariantOpensThreeIdsInOneHop`. Check: `./gradlew :nav:test --tests '*ArmToolsTest'`.
18. The six experiments, run. Files: `docs/measurements.md` (one section per experiment: arms, case, the hodos
    commit, the model, three seeds, each paired difference with its error and the sample's size and why). Each runs
    `hodos nav bench` from a copy of hodos's tree whose `hodos.yml` names the experiment's `nav.arms`, on the local
    model only (owner decision); the section holds that configuration, so no `stand/surface.yml` and no
    `-Psurface` are built. No gate reaches it (`GateReachTest`).
19. What the experiments decide. Files: `core/index/Verb` (names prefixed only if experiment 1's difference passes its
    error; descriptions and caps the same by experiments 2 and 3), the specs' `(unmeasured)` marks on the caps settled
    or kept, `docs/research/mcp-surface.md` (each "Unmeasured" line linked to its section). Test: the changed
    scenario's test, if a default moves. Check: `./gradlew :core:test :adapter:test --tests '*ToolServerTest'`.
20. Close. Files: `README.md` (serving a tree, the client configuration for both transports), `ARCHITECTURE.md` (the
    index row, the library row, `serve` and `source refresh` in the command row), `docs/sources.md` (Jetty, the
    protocol pages with today's date), the change archived (`openspec archive serve-a-spec-over-mcp`), each built
    requirement naming its code anchor, the task file deleted. One review pass over the task's diff; pitest survivors on
    changed lines killed or rowed in `gradle/mutants.tsv`. Check: `./gradlew gate` run for real, then
    `git diff --cached | grep -inE '<leak terms>'` empty.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Decided:
- Tools ship as the CLI verbs `index`, `route`, `search`, `open`, `neighbours`, and `check` when switched on; the `spec_` prefix is nav variant `prefixed`, adopted only if experiment 1's paired difference passes its clustered error. Source: the task's own Decided line; Anthropic, writing tools ("measure it").
- A new capability spec `mcp` holds the server's requirements; `index` keeps the verbs. Source: the size gate's page budget, `index` is the largest spec already.
- `index` is a fifth `Verb` cut at `caps.index-tokens`, 2000, with a continuation, like every verb. Source: mcp-surface.md "the caps stay"; Claude Code warns past 10,000 tokens.
- Steering lines are added by the tool, never by the command, in `core` so a nav arm measures them. Source: mcp-surface.md "the answer text stays equal but for the steering line".
- HTTP is the SDK's own `HttpServletMcpTransport` on embedded Jetty 12.1 (servlet 6.1), no own HTTP code. Source: mcp-core 2.2.1 sources (provided scope `jakarta.servlet-api` 6.1.0); AGENTS.md, the standard library first.
- The bearer token is a servlet filter, as the SDK's Javadoc says ("authentication ... belong in servlet filters in front of this servlet"); 401 with `WWW-Authenticate: Bearer`, no resource metadata, since the static token is not the protocol's OAuth and authorization is OPTIONAL. Source: the authorization page.
- A loopback bind needs a token only when the variable is set; any other bind refuses to start without one. Source: Streamable HTTP page, "SHOULD bind only to localhost", "SHOULD implement proper authentication".
- A bad Origin gets 403; GET and DELETE get 405. Source: Streamable HTTP page.
- Older clients are served by the SDK's legacy stateless server over the same tool definitions, chosen by the first line over stdio and by the `MCP-Protocol-Version` header over HTTP. Source: mcp-core 2.2.1 (`McpServer.sync(McpStatelessServerTransport)`; the modern server only rejects `initialize`); the versioning page's "a server may serve both eras".
- A git source is JGit, already locked in `adapter`; each commit is checked out in its own folder and a pointer file moves atomically, so a call never reads a half-moved tree.
- The rebuild signal is `hodos source refresh`; the server keeps no state and no admin endpoint: `FreshIndex` rebuilds when a source hash differs. A webhook runs that command. Source: index spec, "A verb SHALL answer from the stored index while meta matches, else rebuild it".
- The clone cache is `--cache`, default `.hodos/sources` under the working directory: no home path is read.
- v1 clones what JGit reaches with no credential (public HTTPS, a local path); a private repository is cloned by its user and served as a folder.
- `check` reaches the gates through a port `Judging` in `adapter/mcp`, implemented in `cli` by `CheckRun`: `adapter` never sees `check` (`RingsTest`).
- "No tool writes a file" is pinned as: the served tree is byte-equal after every tool call, `.hodos/` aside, which the index spec already lets a verb write.
- Not built, absent from the task's What: the resource mirror, `_meta` index hash, long `ttlMs`, the gating-finding line on `open`, stage B, any registry entry.
- Experiments run on 20 of the stand's cases by class, three seeds, public corpora (estimate: about 1,000 runs); the private corpus runs none of them.
- An HTTP test speaks to 127.0.0.1 on port 0 through the JDK's client.
- Stream 2: the era choice is a servlet over two, `EraSwitch`, not a filter forwarding between registered servlets:
  `HttpEndpoints` takes one servlet per tree, and no async forward is needed. Source: the risk line on forwarding.
- Stream 2: the pointer folder hashes the URL and the ref together, so two refs of one URL never share a `HEAD`.
- Stream 2: a git URL is a location with a scheme (`://`); an scp-like `git@` address needs a credential, out of v1.
- Stream 2: the bearer token is compared as SHA-256 digests with `MessageDigest.isEqual`, so its length leaks no time.
- Stream 2: an `Origin` passes when its host is the bound host; its port is not compared.
- Stream 2 adds no change folder: stream 1's `serve-a-spec-over-mcp` holds steps 8-11's requirements, their anchors
  (`HttpEndpoints`, `BearerFilter`, `OriginFilter`, `EraSwitch`, `GitSource`, `Source`) named at step 20.
- Stream 2: `ConstructorsTest` stays red until step 15 calls `HttpEndpoints`, `EraSwitch`, `GitSource` and `Source`
  from `ServeCommand` and `SourceRefreshCommand`.

Evidence (all read 2026-12-24):
- docs/research/mcp-surface.md, decisions 0009 and 0015, the index and nav specs, ARCHITECTURE.md, docs/rules/testing.md.
- https://modelcontextprotocol.io/specification/2026-07-28/basic/authorization: authorization OPTIONAL; a protected server is an OAuth 2.1 resource server and MUST implement RFC 9728; stdio takes credentials from the environment; 401 for a missing or invalid token.
- https://modelcontextprotocol.io/specification/2026-07-28/basic/transports/streamable-http: Origin MUST be validated, 403 when invalid; localhost SHOULD; a modern-only server answers GET and DELETE with 405; a request without `MCP-Protocol-Version` MAY be read as 2025-03-26; both eras by implementing the older revision beside this one.
- mcp-core 2.2.1 sources in the Gradle cache: `modern/server/transport/HttpServletMcpTransport`, `modern/server/McpServer` (`instructions`, `discoverCache`, `rejectLegacyInitialize`), `server/McpServer.sync(McpStatelessServerTransport)`, `server/transport/HttpServletStatelessServerTransport`.
- https://jetty.org/docs/jetty/12.1/programming-guide/server/http.html: names 12.1.16; `ServerConnector.setHost`. Unverified: the EE11 servlet module's coordinates and Jetty 12.1's minimum Java, the page was cut before them; step 8 settles both by resolving.

Risks:
- Jetty adds a dependency tree to `adapter`: licences (EPL-2.0 or Apache-2.0) against `allowed-licences.txt`, the lock and verification files, the native-image configuration of 0007's successor, Jetty's SLF4J logs on standard error (the no-op binding is in `cli`).
- A second decision number may collide with HODOS-83's; take the next free one at build time.
- `TestTimingTest` and "a test never calls the network": Jetty starts threads inside the library and the test calls a loopback socket; if the rule test reads that as a breach, the HTTP tests move to Jetty's in-memory connector.
- `CollaboratorsTest`: `ToolServer` holds the context, the mapper and the modern server already; the legacy server is a fourth, so the two servers go behind one new class.
- `StaticStateTest` and the stateless rule: the pointer file is the only state of a git source; no field caches a commit.
- Forwarding an async servlet request between two servlets in `EraFilter` is unverified on Jetty 12.1; the fallback is two paths, `/<name>/mcp` and `/<name>/mcp/legacy`.
- The legacy server's supported versions and whether its stateless handler returns `instructions` on `initialize` are read from the sources, not run; step 7's test settles it.
- Stream 3 compiles against `Verb.parameters()` as it is; stream 1 must keep that method's shape.
- The flat index of hodos's tree is near its 8000-token cap: `index` at 2000 tokens costs four calls; experiment 3 and 5 say whether the cap should differ.
- Experiments need a model that finishes runs: the last local pilot finished 0 of 20. Without one, criterion 6 stays open and the caps and names stay unmeasured.
- CPD (74 tokens) between `ServeCommand` and `McpCommand`, and between the modern and legacy tool definitions.
- The instructions name the tree by its folder name unless `name` is set: two checkouts of one tree differ.

Stream 1 steps 1-4 decided unasked:
- The change is `hodos-87-serve-a-spec-over-mcp`, named after its task (`spec-changes`), and archived in the steps' commit
  (`own:ChangeIsArchived`): the `mcp` spec holds steps 5-7, 9-11, 15-16 as planned requirements naming no anchor; the
  commit building one carries its own change adding the anchor.
- `code.governs.mcp` holds `adapter/mcp/**` and `cli/Mcp*.java` only: a governs glob must match a file, so
  `adapter/source/**`, `Serve*.java` and `Source*.java` join it in the commit creating them.
- `route`'s requirement ids are a requirement of their own, `Route names a capability's best requirements`: `openspec`
  warned on the route requirement past 500 characters. A line reads `<id> search: <req> <req> <req>`; ties go by place in
  the file, a requirement scoring zero still fills.
- `open` is renamed `Open returns one to five nodes verbatim`; two nodes are parted by a blank line. The stand's `owes`
  and the fifth-tool case's gold and transcript follow the renamed and moved ids.
- `Verb.takes(count)` and `Verb.most()` carry the arity; `Continuation.refused` takes the `Verb`. `Verb.parameters()`
  keeps its shape, `open`'s parameter stays `id` until step 5 names it `ids` on the tool.
- `hodos index` keeps its own help: `Hodos` gives a verb's description only to a command that has none.
- `Caps` holds the five verb caps as one `TokenCaps`, read by `CapsKey`, now its own file: checkstyle allows a record
  eight components, PMD `ConfigurationReader` no more imports.
- The flat index of hodos's tree stood at 8479 tokens with the new requirements: the first sentences of the `mcp`
  requirements and of thirteen `index` ones were split, leaving 7950 of 8000; the next part adding requirements has
  almost no room.

Stream 3 steps 12-14 decided unasked:
- The nav delta is its own change, `hodos-87-nav-variants`, archived in its commit: step 1's change was already archived.
  It modifies three `nav` requirements, their first sentences kept, so the flat index gains no line.
- A wrong-tool call is a refused call of a tool the arm lists, judged by `NavRun` and stored on `Step` as `wrongTool`; a
  tool outside the arm stays a refused hop only. A run "calls a verb" when a step's tool is a verb's label or
  `spec_<label>`, the own-index arm's `open(link)` aside (`Scorer`).
- `Transcript` keeps `arm` and gains `variant`; a stored transcript without either field still reads (`hodos nav score`
  over `stand/transcripts`). Stand files and the run log name an arm by `ArmSpec.label()`, `tools+prefixed`.
- `tools` and `mixed` give no context beside the task, as an MCP client sees none; step 17's `with-index` and
  `instructed` add it.
- `described-today` gives `Verb.description()` as written; until step 5 gives the server's schema the baseline equals it.
  `described-example` ends each description with a call on the tree's first requirement id, sorted.
- `tree-argument` serves every bench tree, the case's home first: `Corpus` gains its `name`, and `ArmTools` takes the
  list. A variant on `raw`, `own` or `oracle` stops the bench naming the arm.
- `hodos nav run --arm` still takes an arm without a variant: only `nav bench` runs the experiments.
- The verb tools of an arm, their names, descriptions, tree and caps, are `VerbTools`; `ArmTools` keeps the arm's
  dispatch (PMD's method count). `Totals` holds the walk as `Walking`, so the JSON report nests it (record size).
- No experiment ran: they need step 17's variants and a model; a hosted run waits for the owner's spend ceiling.

Stream 1 steps 5-7 decided unasked:
- Step 5's `ids` stays `id`, an array on the tool: renaming it changes stream 3's `Oracle`, `Scorer` and stored
  transcripts. Step 6's key `name` is `hodos mcp --name`: `Configuration` holds checkstyle's eight record components.
- Instructions and enums are built once, when the server starts (the SDK takes instructions at build); a call still
  rebuilds the index. Node kinds are `SpecTree.kinds()`, the profile's; edge kinds those the index holds.
- A required parameter stays required beside `continue`: both SDKs validate arguments against the schema.
- One `Definition` list (`Catalog`) feeds both SDKs' tool types; the legacy era is chosen per connection by its first
  `initialize` without a modern version claim.
- `check`'s scope is a path, file or folder, or a node id, its span; a path leaving the tree is refused in `Catalog`
  before any gate runs; no finding reads `No finding.`.
- A whole answer gets no steering line: `Capped.cut` read every one-line answer as cut until a mutation showed it.
- Tool descriptions are `Verb.description()`, also the verbs' command help and nav's `described-today` baseline.

Stream 4 steps 15-17 and 20 decided unasked:
- Stream 2's decision is 0023: HODOS-89 took 0021 and HODOS-86 0022 first.
- No servlet type leaves `adapter`: `HttpEndpoints.serving` takes `ToolServer`s, `ToolServer.servlet()` builds the era
  switch over the SDK's two servlets; their own Origin check is off, `OriginFilter` judges it.
- `Serving` builds a tree's server for `mcp` and `serve`; it asks the folder again on every call, so a refreshed git source
  answers at once. `SourceOptions` holds `--ref` (default `HEAD`) and `--cache` for `mcp`, `serve` and `source refresh`.
- `serve` defaults to the loopback address and port 7430; a tree's name is letters, digits, `.`, `_`, `-`.
- `mcpOwn` passes `--name hodos` so its report does not hold the worktree's folder name; "an `index` answer past its
  cap" became "a refused `index`": the verb cuts at its cap itself.
- Step 17: `plain` is experiment 5's baseline (no route ids, one id per `open`, no `index` tool); `route-ids`,
  `open-many`, `with-index` each add one saver. The `tools` arm keeps the shipped surface, so experiments 1-3 measure
  it. `with-index` lists the `index` tool, as the research's arm `spec_index` says, not the index as context.
- Steps 18-19 not done: the pilot on the local model failed every run on its context (docs/measurements.md, 2026-12-25);
  criterion 6 stays open, the `(unmeasured)` marks stay, the task stays.

Done: Stream 2 (steps 8-11) and stream 4 (steps 15-17, 20 but the task's removal) in one commit on top of release.

Steps 18-19 on the local model, decided unasked:
- Each experiment runs from a copy of hodos's tree whose `hodos.yml` holds its arms: `nav bench` reads arms from the
  first tree only, and a tracked `stand/surface.yml` nothing reads would be a second copy (plan step 18 rewritten).
- `nav.time-limit: 900`: at the default 600 most runs stalled on the shared server. Experiments 1-3 share one bench and
  one `tools` baseline; one case, `hodos-crawler-export`, three seeds an arm: about eight runs fit an hour.
- Experiment 5 runs `tools+plain` against `tools+with-index` ("hops with spec_index"), `tools` the all-savers reference.
- Scored from the transcripts, paired by seed: the bench was stopped before its report; the clustered error is unknown
  with one repository, so each section gives the by-pair error as orientation only.
- Step 19 moves nothing: no difference passes its error; the `(unmeasured)` marks stay; the research note's
  "Unmeasured" lines link to their sections (docs/measurements.md, 2026-12-25, too small to decide).

Measured: experiments 1-3, 15 runs, 11 ending without an answer at the hop or time limit; experiment 5, 2 runs.

Next, on Claude Haiku through the Claude Code CLI driver (owner order: the local llama-server is no longer used):
- Experiments 1-3: one bench, arms `tools`, `tools+prefixed`, `tools+described-example`, `tools+cap-1000`,
  `tools+cap-4000`; 20 cases by class, controls included, three seeds: 300 runs.
- Experiment 4: `mixed`, `mixed+instructed`, `mixed+entry-line`; the same 20 cases, three seeds: 180 runs.
- Experiment 5: `tools+plain`, `tools+route-ids`, `tools+open-many`, `tools+with-index`; 20 cases, three seeds: 240 runs.
- Experiment 6: `tools`, `tools+tree-argument` over hodos's and jagt's trees, their wrong-repository controls and ten
  cases of each tree, three seeds: about 150 runs.
- Then step 19 by their differences, criterion 6 closed, and the task removed.

OPEN QUESTIONS: whether a private git source needs a credential in v1.

Measured on Haiku (docs/measurements.md, 2026-12-25 experiments 1-4 and 6): 600 runs, 1.27 USD at list price.
Step 19 applied: names stay bare, descriptions stay, the 2000 cap stays (each within error); the entry-file line wins
recall, decided, and `README.md` gives it under `hodos mcp`; one endpoint per tree stays (a `tree` argument loses recall).
The research note's lines link to the section. Decided unasked: error taken over cases (paired by seed), since the
bench's repository-clustered error is unknown with one or two repositories.
Measure later: experiment 5, arms `tools+plain`, `tools+route-ids`, `tools+open-many`, `tools+with-index` over the 20
hodos cases, three seeds, 240 runs (stopped at 112 when measurements moved after every feature); decides whether
`open` takes several ids, `route` returns ids and `index` is a tool. Then criterion 6 closes and the task is removed.
<!-- SECTION:NOTES:END -->
