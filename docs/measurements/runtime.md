# Measurements: time, size, start and the cache

[← measurements](../measurements.md)

Sections newest first, under the rules of [measurements](../measurements.md); a new section goes on top.

## 2026-12-28 the index folder at any size: header, block skipping, write, per-page scan, one edited page

- Its stand: [`stand/measurements/2026-12-28-any-size/`](../../stand/measurements/2026-12-28-any-size/) holds every number.
- Command: a throwaway Java harness (not kept) over `TestGeneratedTreeBuilder(7, n)`, n = 10, 100, 1000 capabilities
  (101, 1001, 10001 nodes), at `628ab160` (index code equal to `55aaaf0b`, the green gate of HODOS-98). Counters wrap
  `IndexReads`; file opens come from JFR. One laptop-class machine with other builds running: times are single runs, row
  and block counts are exact.
- Line 1, header entries read by a search for `capability`, a word in every node: 1, 8 and 79 entries (one a 128-posting
  block, so 0.8 % of the nodes); the first 10 lines read 1, 8 and 71 blocks. With `--kind requirement` the ask doubles
  until enough requirements pass, and each round re-reads the header and the blocks: 632 entries and 568 blocks at
  n = 1000, eight times one round.
- Line 2, `Bm25.top` over 20 queries of 2 to 4 words: 0 of 1475 blocks skipped at n = 1000 (0 of 64 and 0 of 187 at 10 and
  100). Results equal the exhaustive ranking in 20 of 20. The same on a public OpenSpec tree (6290 nodes, 20 queries
  from its 300 commonest words): 0 of 257. In that tree 1090 of 1429 blocks have a max weight below their word's max, so
  the weights do differ; the blocks are already visited by bound, and the bound sums of the other words keep every block
  alive. Only a one-word search skipped any (8 of 79 blocks, ties).
- Line 3, `IndexFolder.write` of the whole index: 13 to 21, 28 to 45 and 186 to 261 ms; a cold build is 2 to 4.5 s, so the
  write is under a tenth of it. Only `postings-raw` passes 50000 entries (121483, 3 runs, at n = 1000); the biggest
  other table is `nodes` with 10001 rows, held in one run. The 64-run fan-in of the re-merge is reached at about 3.2
  million raw entries, 26000 capabilities by extrapolation of 121 entries a capability (an estimate). A build at 10000
  capabilities through `hodos index` did not finish in 9.5 minutes and was killed, so no run above n = 1000 measured
  `write` itself.
- Line 4: `IndexStats` already holds the flat index's sums (`proseLengths`, `fixedChars`, `stores`), and a page of the
  whole-tree flat index reads one batch (32 requirement rows) at any n: nothing to move there. What is left is a scan
  where `flatStats` is empty: a capability prefix, a store, a shape other than the full one. That scan reads every
  requirement id of its scope on each page: 72, 432 and 4032 rows, 7 to 18, 53 to 70 and 516 to 601 ms. For two stores
  (file names rewritten over the real tables; the generated tree has no organization layout) `FlatIndex.stores` also
  renders every store whole on each page: 161, 3802 and 128829 rows, 8 to 17 s a page at n = 1000.
- Line 5, one edited page, the paged path (`FreshIndex` over a `DirectoryTree`): 1 segment compiled, 1 source opened.
  All n + 1 segment files are read and every table is rewritten: 154, 279 and 1024 ms against 432, 509 and 2605 ms for a rebuild
  with the segments kept (4.2 s against 7.6 s at n = 3000). The cost of an edit is still linear in n.
  Through `hodos index` (`Indexing`) no segment is ever kept. The tree it builds is a `LayerTree`, not a `PagedTree`.
  So `FreshIndex` compiles the whole tree, and an edit opens every source and costs a full build: 4.8 s at n = 1000, 44 s at
  n = 3000 (cold 4.5 and 32 s, so more than linear).
- Led to: line 1 keeps the header as it is, no layered header before 1.0; the doubling rounds of a kind-filtered search
  are the cost to cut (keep the postings across rounds), not built. Line 2 keeps the block layout, no weight order; block
  skipping is unproven on every query set tried. Line 3 keeps 50000 and no buckets for now; re-measure at 20000
  capabilities or more. Line 4 builds no new sums in `IndexStats` for the whole tree. It asks for per-store sums there and
  a `Lines` over the stores instead of a whole render a page (not built). One defect fixed here: `StoreReads` read 512
  rows to return 32, now `min(512, most)`: rows a page for two stores 128829 to 26867 and 8 to 17 s to 2.7 to 2.9 s at
  n = 1000, pinned by `StoreReadsTest`. Line 5 moves neither `texts` nor the in-memory declarations behind the table
  yet: the N segment reads and the full rewrite dominate, so first `Indexing` must take the paged path (a `LayerTree`
  that is a `PagedTree`, not built), then re-measure. A 10000-capability build through `hodos index` is the open
  scale case.
- After the fixes, same harness shape, single runs under load 20 to 55 (estimates). A two-store flat page reads 96
  rows at 100 and 1000 requirements (was 470 and 5039). A store whose ids sort last reads 3 rows for its first page of 3
  (was about 103 and 1003). A kind-filtered search reads each block once across its rounds. `hodos index` composes a
  paged tree (`PagedRewritingTree`) and compiles one segment per edit. 1000 capabilities edit 1.0 to 1.5 s (was 2.4 to
  5.1 s); 3000 cold 17 s, edit 6 to 7 s (was 74 s and 45 to 53 s); 10000 cold 86 s, edit 26 s (was unfinished). The
  superlinear part was `LayerTree.scenarios`, one scan of all nodes per requirement. Still linear: an edit reads every
  segment file and rewrites every table.

## 2026-12-27 `hodos check patterns` over hodos's own tree: one graph read, not one a requirement

- Command: `hodos check patterns .` over hodos's own tree, one JFR run for the profile, three timed runs after the fix.
  Machine load average 70 to 94 (other builds running): the times are not comparable with a quiet machine.
- Profile (one run, 319 s): the hot frames were `Node.equals` and `OwnCode.nested`, reached through `DirectoryTree.graph()`,
  which rebuilt the whole graph on each call; `Requirements.statement` called it once per requirement, and re-read and
  re-split the page each time.
- After the fix (`Requirements.statements` reads the graph and each page once): 19.9 s (cold JVM), 10.4 s and 12.8 s.
- Then `OwnCode.nested`, quadratic in the nodes, took each requirement's nodes of its own file only (`OwnCode.byFile`);
  not re-timed whole, so its gain is unmeasured.
- Led to: the fix of `patterns`; `Class: gate-performance` in the commit.

## 2026-12-27 the cached gates run at once

- Command: `hodos check` over hodos's own tree, the common pool's parallelism 0 (serial) against the default (at once);
  the JSON findings compared with `cmp`. Load average 70 to 94.
- Serial 369 s, at once 554 s, one run each: the findings were byte-equal. Runs 2 and 3 were stopped as noise. The time
  is unmeasured until a quiet machine re-runs it; only the equality is a result, pinned by `CachedGatesTest`.
- Led to: the gates stay at once, collected in gate order; the speed claim is open.

## 2026-12-27 the files a fresh session loads at start

- Command: `wc -c` over the four always-loaded files; tokens estimated as bytes / 4 (unmeasured against a billed first turn).
  A cold session also pays the system prompt, tool list and skill list, which hodos does not control and which are not counted.

| file | bytes before | bytes after |
|------|--------------|-------------|
| `AGENTS.md` | 9895 | 9895 |
| `CLAUDE.local.md` | 3285 | 3133 |
| memory index | 992 | 1124 |
| loop prompt (`local/loop/prompt.md`) | 8846 | 8954 |
| total | 23018 (about 5.8 K tokens) | 23106 (about 5.8 K tokens) |

- The trim removed a rule `AGENTS.md` already holds (one task, one commit, the gate) and two repeats in the loop prompt. The
  speed rules added to the prompt cost the same bytes back, and the memory index grew by one line. Net: unchanged.
- The four files are a small part of a start. The larger parts are tools and skills, so the next cut is per-project plugin
  and built-in tool settings (jagt's agent-work page, commit unrecorded, pins in [`stand/corpora.yml`](../../stand/corpora.yml), measured 64.5 K to 43 K that way), not these files. Not measured here.
- Led to: the speed and sub-agent rules in the loop prompt and build brief; no further trim of these files.

## 2026-12-26 the time of `--tick` with a cached usage reading (P28)

- Command: `harness/bin/hodos-loop --tick` 20 times in a row, each timed by wall clock, from a fresh checkout's install
  (`:harness:installDist`), no budget open. An Apple-silicon laptop, JDK 25, codexbar 0.88.3.
- Before: one tick 14.1 s wall, 4.4 s CPU. The JVM itself starts in 0.15 s (`--help`); `backlog task list` takes 0.07 s;
  `codexbar usage --provider claude` is the rest (it starts the Claude CLI), so a class-data archive for the JVM would have
  saved about 0.1 s of 14. The other sources of codexbar fail or are not supported for Claude (`oauth`, `web`, `statusline`).
- After: first call 16.35 s (reads codexbar), the other 19 calls 0.38 to 0.39 s, median 0.38 s against the 1.5 s line.
  A tick after a quiet minute still costs the full read.
- Led to: `UsageCache` (90 s) in HODOS-84; no class-data archive.

## 2026-12-26 the loop's restart after a real TERM and a real kill -9 of its JVM (M3)

- Command: `kill -TERM <pid>` of the JVM `harness/bin/hodos-loop todo 30` runs, from inside its live session; once the
  next session ran, `kill -9 <pid>` of the new JVM the same way. Commit `176ed6b`, an Apple-silicon laptop. No agent ran.

| signal | JVM status | restart line after the kill | next session after the restart line | restarts in 60 min |
|---|---|---|---|---|
| TERM | 143 | 17 s | 20 s | 1 of 3 |
| kill -9 | 137 | unknown: the kill's time was not logged | 18 s | 2 of 3 |

- Both restarts kept the budget's baseline (opened 13:07:24Z, spent 3 of 30 after them) and the pace; `--tick` answered
  with `budget_exit=0` in each new session. The session in flight ends with its JVM: no Claude session from before a
  kill outlived it.
- Not covered: an agent running at the kill (none was), so whether `--spawn`ed agents outlive a restart stays tested
  on fakes only.
- Led to: the launcher's restart holds; the risk line in HODOS-84 is closed; no code change.

## 2026-12-25 tree-sitter binding on Linux x86-64, under emulation

- Command: `docker run --rm --platform linux/amd64 -v <clean clone> -w /w eclipse-temurin:25-jdk` running
  `./gradlew :adapter:test --tests '*TreeSitterQueriesTest'`, twice; the captures of `twoReadsOfOneFileGiveEqualCaptures`
  and the facts of one Java fixture written to files by a throwaway test edit in the clone, never tracked. Commit
  `e474bbb`, an Apple-silicon laptop emulating amd64, image pulled and run 2026-12-25.
- Both runs passed; the capture files of the two runs and of the same test on macOS aarch64 are byte-equal (`cmp`).
- Gradle's dependency verification refused four BOM `.module` files from the mirror in the container, so both runs used
  `--dependency-verification=lenient`; the four tree-sitter jars are not among the refused artifacts. Cause not
  investigated.
- Led to: the binding stays; no extractor behind a port. One fixture and one query file were captured, so other
  grammars on Linux are unmeasured; the phase 4 CI `native`/Linux job runs the whole suite.

## 2026-12-25 native binary with the four tree-sitter jars

- Command: `GRAALVM_HOME=<GraalVM CE 25.6.5.1> ./gradlew :cli:nativeCompile :cli:nativeSmokeTest`, then the binary and
  the JVM distribution over `examples/org` (`check`, `org generate`). Commit `e474bbb` plus the metadata below, an
  Apple-silicon laptop. Compile and smoke test took about 2 min with the build cache warm.
- First build: red on two metadata misses, each fixed once. A reflection miss in JavaParser (`variables` of
  `VariableDeclarationExpr`), and a resource and JNI miss in tree-sitter-ng (`Can't open lib/aarch64-macos-tree-sitter-java.dylib`).
  Added one `reachability-metadata.json` a library under `META-INF/native-image/`, and the eight records `NativeMetadataTest`
  found unlisted; that test is green.
- After the fix: 130 of 131 smoke tests pass. The one red is a stderr warning, not a miss: the JDK prints four lines
  ("A restricted method in java.lang.foreign.Linker has been called ... --enable-native-access") on the first
  `StandardErrorProbe` downcall.
- `StandardErrorProbe` (FFM downcall to libc `isatty`) needs no metadata: with stderr on a terminal (`script`) the
  output is coloured, with stderr redirected it is plain, and both runs print the warning. HODOS-92's question is
  answered: the probe works; the warning is open.
- Over `examples/org`: `check` and `org generate` give byte-equal output, the same exit codes (1 and 0) and equal
  generated trees, binary against JVM.
- Led to: the binding stays in the native binary, no port. A phase 4 item: silence the restricted-method warning in the
  binary (the JVM script passes the option; a native image has no flag for it, unverified) or replace the probe, then
  the smoke test goes green.

## 2026-12-25 JVM start of the loop verbs, against no bash baseline

- Command: `harness/bin/hodos-loop --tick` and `harness/bin/hodos-loop --may-launch`, 21 calls each with the first
  dropped, wall clock; all 42 exited 0. Commit `fd8e8fb`, an Apple-silicon laptop.
- `--tick`: median 16.46 s, max 18.62 s, n = 20. `--may-launch`: median 1.23 s, max 1.51 s, n = 20.
- Baseline: none. jagt's `jagt-loop` execs a jar verb, not a bash verb, so there is no bash script to compare with.
- Led to: `--tick` is over the 1.5 s line. Note in HODOS-84 with the cheapest fix, a class-data archive for the JVM
  start, built in phase 4; no code in phase 2. `--may-launch` stays in the JVM.

## 2026-12-25 cost of `HostMachine.processes()`

- Command: `HostMachine.processes()` through the production class, from a throwaway main under `local/measure/M5/`,
  21 calls with the first dropped; 20 timed. Commit `fd8e8fb`, an Apple-silicon laptop.
- Median 0.228 s, max 0.292 s, min 0.213 s.
- Led to: under the 1 s line, so `lsof` over all processes stays. No code change.

## 2026-12-25 per-gate time of `hodos check` over hodos and jagt

- Its stand: [`stand/measurements/2026-12-25-per-gate-time/`](../../stand/measurements/2026-12-25-per-gate-time/).

- Command: `hodos check . --no-cache` for the full run, and `hodos check <gate> --no-cache .` for each gate, from the
  build of commit `fd8e8fb`. hodos read at `fd8e8fb`; jagt, read-only, at its HEAD `86ca55ac8` (no corpus commit was
  named for it).
- Sample: 5 runs each. `meaning` is not timed: it asks the configured model, so it is not a deterministic gate.
  jagt's `patterns` ran past 600 s in run 1 and was stopped; it was not repeated, so it has no time (n = 0).
- Machine: an Apple-silicon laptop, with other agents' test JVMs running on it during the runs. Times are upper
  bounds for a quiet machine.
- Full run: hodos median 41.9 s, max 76.8 s; jagt median 18.1 s, max 48.3 s. Exit 1 (findings) in all 10 runs.
- Under 2 s median: hodos 2 gates (`supersession`, `drift`); jagt 14 gates.
- Exit 2 in every jagt run for `agents`: "agnix printed no report"; the external tool's output is missing, cause not
  checked. Its time is listed but not a clean gate time.
- Crash in every jagt run for `hidden`: an uncaught `UncheckedIOException` reading a file under `.claude/worktrees`, a
  concurrent agent's copy inside jagt (exit 1). Cause not checked; not fixed here.

| gate | hodos median / max s (n) | jagt median / max s (n) |
|---|---|---|
| patterns | 47.4 / 72.7 (5) | no time (n = 0) |
| reachable | 16.3 / 29.2 (5) | 4.8 / 9.5 (5) |
| size | 13.7 / 20.6 (5) | 4.5 / 21.9 (5) |
| index | 13.6 / 25.4 (5) | 1.9 / 4.6 (5) |
| removed | 11.4 / 28.2 (5) | 3.5 / 17.6 (5) |
| lines | 11.2 / 16.9 (5) | 4.0 / 27.3 (5) |
| duplicates | 11.2 / 27.0 (5) | 3.5 / 8.6 (5) |
| leaks | 11.1 / 26.4 (5) | 1.3 / 2.3 (5) |
| symbols | 11.0 / 15.4 (5) | 3.5 / 6.3 (5) |
| terms | 11.0 / 16.9 (5) | 6.1 / 17.3 (5) |
| rules | 10.7 / 23.6 (5) | 1.6 / 5.5 (5) |
| structure | 10.3 / 20.8 (5) | 3.5 / 6.1 (5) |
| references | 10.1 / 28.5 (5) | 3.9 / 6.9 (5) |
| links | 9.9 / 18.9 (5) | 6.9 / 8.7 (5) |
| shape | 9.9 / 26.4 (5) | 3.7 / 11.5 (5) |
| navigability | 9.5 / 14.8 (5) | 4.5 / 33.2 (5) |
| stamps | 9.5 / 13.8 (5) | 1.2 / 6.7 (5) |
| hidden | 9.3 / 37.2 (5) | 22.1 / 42.2 (5) |
| architecture | 9.1 / 11.8 (5) | 3.5 / 19.5 (5) |
| generated | 9.0 / 11.8 (5) | 3.3 / 20.3 (5) |
| correspondence | 9.0 / 11.3 (5) | 3.2 / 20.8 (5) |
| commands | 8.8 / 16.0 (5) | 1.3 / 2.2 (5) |
| layers | 8.7 / 10.9 (5) | 3.9 / 19.4 (5) |
| evidence | 8.5 / 15.3 (5) | 3.7 / 18.4 (5) |
| markers | 7.0 / 17.0 (5) | 4.0 / 6.4 (5) |
| cycles | 6.5 / 17.5 (5) | 3.2 / 22.6 (5) |
| agents | 2.7 / 6.3 (5) | 17.7 / 34.9 (5) |
| operations | 2.4 / 2.9 (5) | 1.2 / 3.7 (5) |
| states | 2.3 / 2.6 (5) | 1.3 / 2.7 (5) |
| outcomes | 2.3 / 2.6 (5) | 1.4 / 2.7 (5) |
| enums | 2.1 / 3.6 (5) | 1.2 / 4.3 (5) |
| copy | 2.1 / 3.6 (5) | 1.2 / 5.8 (5) |
| fields | 2.0 / 5.2 (5) | 1.3 / 5.0 (5) |
| anchors | 2.0 / 2.9 (5) | 1.3 / 2.2 (5) |
| drift | 1.8 / 3.3 (5) | 1.2 / 6.5 (5) |
| supersession | 1.5 / 3.6 (5) | 1.8 / 5.8 (5) |

- Led to: several gates in both repos are over 2 s median, so the two-second progress floor stays. The gates under
  2 s are named above. Open for the owner: the `patterns` gate over jagt ran past 600 s; `hidden` crashes on jagt's
  agent worktree files.

## 2026-12-25 tree-sitter binding: natives bundled or built by hodos

- Two bindings compared by what Maven Central ships, checked 2026-12-25: `jtreesitter` 0.27.0 (FFM) ships no natives;
  `tree-sitter-ng` (`io.github.bonede`, MIT, JNI) ships them for five platforms (macOS and Linux on x86-64 and
  aarch64, Windows x86-64) in each grammar jar.
- `tree-sitter-ng` 0.26.6 with the Java 0.23.5, PHP 0.24.2 and TypeScript 0.23.2 grammars: four jars of 2.7 MB in all.
  Two reads of one Java fixture gave equal captures on macOS aarch64 (`TreeSitterQueriesTest`); Linux x86-64 is in
  [its section](#2026-12-25-tree-sitter-binding-on-linux-x86-64-under-emulation), the native build in
  [its section](#2026-12-25-native-binary-with-the-four-tree-sitter-jars).
- Led to: `tree-sitter-ng` chosen in HODOS-91 stream 2; both later checks keep it.

## 2026-12-25 the native binary against the JVM distribution

- `GRAALVM_HOME=<GraalVM CE 25.6.5.1> ./gradlew :cli:nativeCompile :cli:nativeSmokeTest` on `5c688ff` plus this
  section's commit, an Apple M4; the JVM distribution started by `cli/build/install/hodos/bin/hodos` on OpenJDK 25.0.4.
- Start time: `hodos --version`, one warm-up, then the median of 10 runs.

| measure | native | JVM |
|---------|--------|-----|
| build | 4 min 54 s to generate the image (`nativeCompile`, 5 min 35 s in all) | `installDist`, seconds |
| size | 75.9 MiB, one file | 35 MiB of jars, plus a JDK 25 |
| start, `--version` | 31 ms (min 24) | 1154 ms (min 1008) |
| `nativeSmokeTest` | 108 of 108 cases equal the JVM's output and exit code | the reference |

Led to: the binary stays, experimental
([0020](../decisions/0020-a-tag-releases-the-distribution-and-native-binaries-on-github.md)); before it, the image was a
shared library (the plugin's default where `java-library` is applied), and JavaParser and Caffeine needed reflection
metadata under `cli/src/main/resources/META-INF/native-image/`.

## 2026-12-24 the cache: uncached, cold and warm runs

- `hodos check`, `advise` and `index` from `:cli:installDist` of this section's commit, over a copy of hodos's tree and
  of jagt's `openspec/` (jagt's commit that day unrecorded; pins in [`stand/corpora.yml`](../../stand/corpora.yml)).
  Processor time (user and system) in seconds, three runs each, the median first and the three after it. Cold: `.hodos/cache/` deleted before each run; warm: after a run over the same tree.

| tree | command | uncached | cold | warm |
|------|---------|----------|------|------|
| hodos | check | 15.8 (15.8, 16.4, 15.8) | 17.6 (17.6, 19.0, 17.3) | 3.6 (3.7, 3.6, 3.4) |
| hodos | advise | 16.3 (16.6, 16.3, 16.2) | 17.1 (17.0, 17.1, 19.6) | 3.6 (5.0, 3.6, 3.5) |
| hodos | index | 12.8 (12.8, 12.4, 13.1) | 13.7 (13.7, 13.7, 14.1) | 8.0 (8.2, 8.0, 7.7) |
| jagt | check | 21.1 (22.2, 21.1, 20.4) | 20.9 (20.9, 21.4, 20.0) | 3.4 (3.4, 3.3, 3.4) |
| jagt | advise | 26.7 (27.8, 23.4, 26.7) | 24.0 (22.5, 26.3, 24.0) | 2.8 (3.0, 2.8, 2.7) |
| jagt | index | 11.4 (10.3, 11.4, 12.0) | 11.3 (12.5, 11.3, 11.1) | 11.2 (10.7, 11.2, 11.3) |

- `check` with the run's entry deleted and the declared types kept: 10.3 (10.3, 9.7, 11.0) on hodos, against 17.6
  cold. On jagt 15.7 (19.7, 15.7, 14.7): its tree configures no source root, so no type is kept.
- Two `hodos check` started together over an empty cache, on each tree: both printed the uncached output, and so did
  the warm run after them.
- Led to: both entry kinds stay; the declared types pay on a tree with sources, the whole run on every tree. A cold
  run costs up to 1.8 s more than an uncached one, the hashes and the writes. `index` compiles on every run, so only
  the declared types shorten it.

## 2026-12-24 ten thousand mentions read through a profile

- `./gradlew :adapter:mentionBudget` from this section's commit: `TestMentionTreeBuilder`, seed 7, 200 files declaring 2000
  ids and mentioning them 10000 times.
- The figure is the test method's JUnit time, no JaCoCo agent, on one machine. Its load average stood above 100 from
  parallel builds, so each figure is high and noisy.

| `ScopeGraph` lookup | runs | seconds |
|---------------------|------|---------|
| every declaration filtered per lookup, before this commit | 1 | 8.0 |
| one hash access by namespace and name | 4 | 2.6, 3.4, 4.3, 5.0 |

- Led to: the hash lookup, and the budget `mentionBudgetSeconds` in `adapter/build.gradle`, which the old lookup fails;
  unmeasured on an idle machine.

## 2026-12-24 one graph per run, and hodos's own runs taken from the build cache

- `cli/build/install/hodos/bin/hodos <command> .` over hodos only (no public corpus; hodos at the commit built).
  Built from `release` before and from this section's commit after, run alternately twice; the machine under a load average of 140 to 185 from parallel builds, so only the ratio
  holds. Seconds of wall time.

| command | before, run 1 | after, run 1 | before, run 2 | after, run 2 |
|---------|---------------|--------------|---------------|--------------|
| `check` | 78.2 | 23.4 | 115.9 | 58.2 |
| `index` | 24.8 | 24.7 | 46.7 | 20.9 |
| `advise` | 72.7 | 34.3 | 252.0 | 28.6 |

- `index` built its graph once already; `check` and `advise` built it once per call, 18 times per `check`
  ([caching](../research/caching.md)).
- `hodos check --format json` gives byte-equal output, standard error and exit code before and after over hodos,
  jagt's `openspec/` (commit unrecorded; pins in [`stand/corpora.yml`](../../stand/corpora.yml)) and the 17 trees of `cli/src/test/resources/.stand/`.
- `:cli:checkOwn`, `:cli:indexOwn`, `:cli:adviseOwn` before: 204, 80 and 225 s in a batch gate, as the orchestrator
  profiled it, not rerun here.
- After, under the same load: a cache miss 172 s for `checkOwn` with the build before it, 34 s and 33 s for the others.
- All three `FROM-CACHE` over an unchanged tree in 9 s of build; a planted broken link reruns `checkOwn` and fails it.
- Led to: nothing yet; HODOS-89 caches across runs what the build cache cannot, per file.
