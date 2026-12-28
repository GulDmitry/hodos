---
id: HODOS-84
title: >-
  hodos runs its own work loop from its repository: sessions back to back on a
  budget, tested on fakes, nothing in the home folder
status: In Progress
assignee: []
created_date: '2026-12-23T15:34:00Z'
updated_date: '2026-12-25T11:44:00Z'
labels:
  - loop
dependencies: []
priority: low
ordinal: 400
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: the loop is a bash copy of another project's script in the home bin, run against a jar built elsewhere; every drift between the two has crashed it, and no test covers it.
What: a Gradle module `loop` beside the rings, started by `loop/bin/hodos-loop`, its state in the git-ignored `local/loop/`; every mode and option the installed script serves today, tested on fakes for claude, git, backlog and the clock. It runs nothing from another repository.
Touches: `loop/`, `settings.gradle`, the rule tests, `AGENTS.md`, `ARCHITECTURE.md`, a decision record, a `loop` capability spec.
Order: the installed script runs unchanged until the switch, which happens while no loop runs.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 help, each mode and each option of the plan print and exit as the plan's WHEN/THEN lines say, each line a test on fakes for claude, git, backlog and the clock
- [ ] #2 The loop starts from loop/bin/hodos-loop, keeps its state under local/loop/, and reads or runs nothing from another repository, the home bin or a home dot-folder of its own
- [ ] #3 An open budget survives the switch: copied into local/loop/, the first --tick of the new loop prints the same budget line the installed script printed
- [ ] #4 No copy of the loop remains outside the repository once the owner has confirmed the deletion; loop/profile is gone and no tracked file names a home path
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
hodos's own loop, in this repository, shipped in 0.1.0. This plan replaces the shared-loop plan and AC #1-#4 (superseded by the
owner's decision of 2026-12-25); each stream's WHEN/THEN lines are the acceptance. Prior art, read only: `~/bin/hodos-loop`,
`hodos-limits`, the driver and the guard for behaviour; jagt's harness sources for shape. Nothing is copied from a half-written file.
Until the switch (step 25) nothing touches `~/bin`, `~/.hodos-loop` or the running loop.

Phases (the release's five): Streams 1-6 are phase 1, features with their tests and no openspec change; step 22 is phase 2, the
measurements; step 23 is phase 3, the spec written from the code; step 24 is phase 4, the checks; steps 25-26 switch over.

Layout: Gradle module `loop` (package `dev.hodos.loop`), beside the rings like `build-tools`: it sees no ring and no ring sees it,
because a loop orchestrates sessions and is not a gate, and `cli` must not ship it. Libraries: picocli (the command line), Jackson
(transcript lines, the usage report, the budget file). `application` plugin: `:loop:installDist`.
- `loop/bin/hodos-loop`: the start command, shell, the supervisor (see Decided). `loop/bin/question-guard`: the hook, shell.
- `loop/loop.properties`: task prefix, branch, end-gate and commit-gate suites, session flags. `loop/prompts/{todo,support,handoff}.md`.
- State: `local/loop/` (git-ignored): pid, session, mode, pace, start, gated, commit-gated, done, handoff, pending, prompt.md,
  settings.json, loop.log, restarts, swap-used, budget.json, refused, agents, gate logs, `lib.<pid>/` (the loop's own copy of its jars).
- Ports in `dev.hodos.loop.port`, each with a fake under `loop/src/test`: `Programs` (run or start a program, no shell, a time limit),
  `Agent` (claude: session, headless run, transcript), `Repo` (git), `Board` (backlog), `Usage` (codexbar), `Machine` (processes,
  battery, memory, disk, caffeinate), `Pause` (a wait the clock fake skips); the clock is the JDK's `InstantSource`, built in `Main`.
- Seams between streams, interfaces declared in Stream 1: `Budget`, `RunningWork`, `Agents`, `EndGate`.

Stream 1: skeleton (alone, first). Stream 2: budget and launch. Stream 3: session verbs. Stream 4: gates. Stream 5: agents and
processes. Streams 2-5 build in parallel worktrees, each inside its own packages. Stream 6: the outer loop, prompts, docs (after
2-5). Stream 7: measurements, spec, checks, the switch (orchestrator and owner). Merge order: 1, 2, 3, 4, 5, 6, 7.
Done command of a build stream: `./gradlew :loop:test --tests 'dev.hodos.loop.<package>.*'` and
`./gradlew compileJava compileTestJava -q`, exit 0, then one commit. The one `./gradlew gate --rerun-tasks` runs in step 24.

Stream 1: skeleton
1. Module and rules. Files: `settings.gradle` (`include 'loop'`), `loop/build.gradle` (`hodos.conventions`, `application`),
   `gradle/libs.versions.toml` only if an alias is missing, lockfiles and `gradle/verification-metadata.xml`
   (`./gradlew resolveAndLockAll --write-locks`), `cli/src/test/java/dev/hodos/rules/RingsTest.java`, `LoopScriptsTest.java`,
   `NativeMetadataTest.java` (its filter), `AGENTS.md` (the marker rule names `loop/bin/` and `loop/profile`).
   Tests first: RingsTest "WHEN a class of dev.hodos.loop is read THEN it depends on no ring and no ring depends on it";
   LoopScriptsTest "WHEN a script under loop/bin is read THEN its marker line is `# hodos harness` and no line is `# harness`".
   Check: `./gradlew :cli:test --tests 'dev.hodos.rules.RingsTest' --tests 'dev.hodos.rules.LoopScriptsTest'`.
2. Ports, fakes, state, configuration. Files: `loop/src/main/java/dev/hodos/loop/port/*`, `state/StateDir`, `config/LoopConfig`,
   `host/*` (the real drivers over `ProcessBuilder` and `ProcessHandle`), `loop/loop.properties`, fakes in `loop/src/test/java/dev/hodos/loop/fake/`.
   Tests first: "WHEN loop.properties lacks a key THEN the loop exits 2 and one line names the key"; "WHEN the state folder is absent
   THEN it is created under local/loop of the repository the launcher sits in"; "WHEN a program runs past its limit THEN it is
   stopped and the result says so".
3. Command line and help. Files: `Main`, `cli/LoopCommand` (picocli), one stub class per verb exiting 2 ("not built"), so Streams 2-5
   fill their own files and never edit `Main`. Verbs: `todo`, `support`, `help`, `--pace`, `--slots`, `--free-slots`, `--handoff`,
   `--gate`, `--commit-gate`, `--done`, `--context`, `--tick`, `--may-launch`, `--spawn`, `--reports`, `--issues`, `--limits`,
   `--refused`, each short flag of today's help. Not built: `--route`, `--clipboard`, `-i` (today they refuse).
   Tests first: "WHEN help, -h or --help runs THEN the text names hodos-loop, every verb above and exit 0"; "WHEN an unknown
   option or no mode runs THEN usage goes to stderr and exit 2"; "WHEN todo gets points, N%, reset, refused, a pace and a last
   free argument THEN the budget option, the pace and the opening message are those".
4. Launcher and guard. Files: `loop/bin/hodos-loop`, `loop/bin/question-guard`, their cases in `state/StateDirTest` through
   `fake/TestLauncherBuilder` (the script with a fake `java` first on PATH). Tests first: "WHEN the distribution is missing THEN the launcher builds it
   with :loop:installDist"; "WHEN a mode starts THEN it runs from a copy of the jars in local/loop/lib.<pid> and a dead loop's copy
   goes"; "WHEN a verb runs while a loop lives THEN it uses that loop's copy"; "WHEN the hook reads the loop's session id THEN
   exit 2 and the refusal text; another session id THEN exit 0".
5. Decision record `docs/decisions/0028-the-loop-is-a-module-beside-the-rings.md`, one line in `README.md` added last. Commit.

Stream 2: budget and launch (packages `budget`, `launch`)
6. `--limits`, `--refused`. Files: `budget/*`. Budget file `local/loop/budget.json` with the keys today's file holds, so step 25 moves it as is.
   Tests first, one per mode: "WHEN --start N opens a budget THEN the baseline is the weekly used read now and the refused mark goes";
   "WHEN --add N runs THEN the budget rises and the baseline stays"; "WHEN --until P, --until-reset, --until-refused open a budget
   THEN the floor, the reset and the refused mode are kept"; "WHEN --budget finds spent >= budget, weekly left <= floor, the reset
   passed or the refused mark THEN exit 4 with its STOP word"; "WHEN the session window has <= 5 % left THEN exit 3 and the reset";
   "WHEN on battery at or under the floor THEN exit 4; --battery reads no usage"; "WHEN the usage cannot be read THEN exit 2".
7. `--pace`, `--slots`, `--free-slots`, `--may-launch`, the memory and disk refusals. Files: `launch/*`.
   Tests first: "WHEN --pace gets balanced or turbo THEN it is kept and printed"; "WHEN free memory is low or swap grew since the
   last check THEN --may-launch and --spawn exit 2 with the reason"; "WHEN the repository's volume has under 10 GB free THEN a
   launch is refused"; "WHEN a new agent would not fit the session's context THEN exit 2". Commit.

Stream 3: session verbs (packages `session`, `board`)
8. Transcript. Files: `session/Transcript*`. Tests first (synthetic transcript lines): "WHEN a transcript is read THEN context,
   grown since the first turn and idle minutes before the newest owner message are printed"; "WHEN owner messages arrived during
   the last turn THEN they are the late messages"; "WHEN the last turn is the limit refusal THEN its text is returned".
9. `--context`, `--tick`. Tests first: "WHEN --tick runs THEN it prints the budget line, budget_exit=, the context line, the
   agents and the first five open tasks, at most 15 lines, and exits with the budget's exit"; "WHEN no loop session has a
   transcript THEN --context exits 2 naming the path".
10. `--handoff`, `--done`, closing Done tasks. Files: `session/Handoff`, `session/Done`, `board/ClosedTasks`, `board/IdFloor`.
    Tests first: "WHEN --handoff runs with no live loop THEN exit 2"; "WHEN work still runs THEN --handoff and --done exit 1
    and list it"; "WHEN --handoff gets a message THEN the next session opens with it and the late messages"; "WHEN --done runs
    and the budget is not spent THEN exit 1, with --owner exit 0"; "WHEN a task is Done THEN its file goes in one commit and a
    stub of the highest id ever used stays, so no id is reused"; "WHEN a Done task holds uncommitted edits THEN the end is refused
    naming it"; "WHEN --handoff ends a session THEN its In Progress tasks stay In Progress; --done sets them To Do".
11. Prompts. Files: `session/LoopPrompt`, `loop/prompts/*.md` (text from `loop/profile`, the command `loop/bin/hodos-loop`, the
    brief files named by repository path). Tests first: "WHEN todo starts THEN prompt.md holds the todo and hand-off text"; "WHEN a
    session opens with a pending message THEN the first prompt carries it once and the pending file goes". Commit.

Stream 4: gates (package `gate`)
12. Suites. Files: `gate/Suites`, `gate/SuiteLimit`, `gate/RedGate`. Tests first: "WHEN a suite is red THEN the next still runs
    and the gate exits 1"; "WHEN a suite passes its ceiling THEN its result counts; at three times the ceiling it is stopped";
    "WHEN the gate is green THEN its log goes; red THEN the log stays and each failing test with its first cause line is printed";
    "WHEN the gate is red THEN the newest In Progress task, else the first open one, gets the note and no task is created".
13. `--gate`, `--commit-gate`. Files: `gate/EndGate`, `gate/CommitGate`, `gate/Worktrees`. Tests first: "WHEN nothing was committed
    since the loop's start THEN --gate runs nothing and exits 0"; "WHEN --gate runs THEN the suites run in a detached worktree of
    HEAD, removed before the run and after it, red included"; "WHEN on battery at its floor THEN the end gate is deferred";
    "WHEN --commit-gate is green THEN HEAD is kept as commit-gated and the next loop starts its batch there"; "WHEN a folder under
    .claude/worktrees is not a worktree git lists THEN it goes". Commit.

Stream 5: agents and processes (packages `agent`, `process`)
14. Running work. Files: `process/*`. Tests first: "WHEN a build or test runs in the repository or a worktree THEN it is listed,
    a spawned agent's own excepted"; "WHEN a process carries the loop's pid in its environment and outlived its session THEN it is
    stopped: TERM, CONT, KILL after 10 s"; "WHEN a test process outlived its parent THEN it is an orphan the gate reports".
15. `--spawn`, `--reports`, the registry. Files: `agent/*`. Tests first: "WHEN --spawn runs THEN a headless agent starts in the
    task's worktree on branch <task>-<slug> and outlives the session"; "WHEN no slot is free THEN --spawn exits 2"; "WHEN an
    agent finished THEN --reports lists it once"; "WHEN the loop ends THEN its agents are stopped; a restart keeps them".
16. `--issues` (the open GitHub issues through `gh`). Test first: "WHEN --issues runs THEN one line per open issue". Commit.

Stream 6: the outer loop, prompts, docs (package `run`)
17. Start. Files: `run/Startup`, `run/Companions`. Tests first: "WHEN the branch is not release THEN exit 2 before any state is
    written"; "WHEN a loop starts THEN start is the last green commit gate, else HEAD, and the budget opens; a restarted loop
    keeps start, pace and budget"; "WHEN a loop starts THEN settings.json names the guard by the repository's path and caffeinate
    follows the loop's pid"; "WHEN on battery at its floor THEN caffeinate is released".
18. Sessions. Files: `run/SessionLoop`, `run/Verdicts`. Tests first: "WHEN the budget says stop THEN no session opens and the loop
    ends; wait THEN it sleeps until the reset"; "WHEN a session ends handed off THEN a fresh one opens; done THEN the loop
    stops; within 2 min with neither THEN it is a crash and the loop stops"; "WHEN the budget cannot be read THEN it is read
    again after 10 min".
19. Refusal. Files: `run/RefusalWatch`, `run/Freeze`. Tests first: "WHEN the budget is until-refused and the transcript ends in
    the limit refusal THEN the mark is written, each dirty worktree is committed as WIP by explicit paths, the In Progress tasks
    get the note and the session is ended".
20. End and restart. Files: `run/StopAll`, `run/RestartLedger`, `run/LoopLog`, `loop/bin/hodos-loop`. Tests first: "WHEN the loop
    ends THEN caffeinate, the watchers, the agents, the builds and the Gradle daemons stop and the worktrees are pruned"; "WHEN the
    loop ends at a crash and no session gated HEAD THEN the end gate runs"; "WHEN the JVM ends unexpectedly THEN the launcher
    starts it again, at most 3 times in 60 min, keeping agents"; "WHEN the owner's Ctrl+C or a budget stop ends it THEN no
    restart"; "WHEN the loop writes a stderr line THEN loop.log holds it with its UTC time".
21. Docs: `ARCHITECTURE.md` (the module row, the library line, "Where a new thing goes"), `CONTRIBUTING.md` (the start command),
    `loop/profile` deleted. Commit.

Stream 7: measurements, spec, checks, the switch (orchestrator; step 26 asks the owner)
22. Phase 2: run this task's `Measure later:` lines with every other task's.
23. Phase 3: one change `openspec/changes/hodos-84/` adding capability `loop`, each requirement and scenario read off the merged
    code and its test names, the code anchor in backticks; `openspec validate hodos-84 --strict`, `openspec archive hodos-84 -y`;
    `openspec/specs/README.md` regenerated. One commit.
24. Phase 4: number the decision record; `./gradlew gate --rerun-tasks`; fix every finding of `checkOwn`, `indexOwn`,
    `adviseOwn`, `pitestDiff` and coverage over the new module and spec. One review pass. Leak grep.
25. The switch. `loop/bin/hodos-loop help`, `--limits`, `--context`, `--tick` beside `~/bin/hodos-loop`: the same lines, the name
    and paths aside. ONLY WHEN NO LOOP RUNS: copy the open budget and refused mark to `local/loop/budget.json` and
    `local/loop/refused`, and pace, start, commit-gated from `~/.hodos-loop`; start `loop/bin/hodos-loop todo` and see one session
    open, tick and hand off.
26. ASK THE OWNER, then: delete `~/bin/hodos-loop*`, `~/bin/hodos-limits*`, `~/.hodos-loop`, `~/.cache/hodos-limits-*`; point
    `loop-plan.local.md`, `loop-build.local.md` and `CLAUDE.local.md` at `loop/bin/hodos-loop`. Close the task.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Marker: hodos's loop scripts carry the header line `# hodos harness`, never `# harness` (jagt's harness gate claims every script whose line is exactly `# harness`). Installed copies in the home bin already carry it; they have no source in this tree yet. When this task brings the loop script into the tree, a gate test checks the marker on every script it installs.

Decided:
- The profile is a sourced shell file chosen by `--profile` as the first argument, never by an inherited variable: a loop started from inside another loop's session must not take its profile (AC #2 "and the reverse"). Source: jagt-loop-openrouter, a file that is both entry point and driver.
- The hodos profile and prompts are tracked in hodos at `loop/profile`, read in place; the installed `hodos-loop` is a wrapper kept in jagt's harness, because an installed copy cannot find its repository without a home path (AGENTS.md "No tracked file names its user").
- Every hodos-named script, the wrapper included, carries `# hodos harness`; the wrapper is listed in scripts.list by name so it has its case file. Source: this task's Marker note.
- The acceptance tests are bats cases in jagt's harness (the script under test lives there); hodos's gate holds the marker test only.
- The jar takes the loop's name from an environment variable on each call, default today's name. Source: jagt harness ARCHITECTURE.md "a shipped verb's args and output never change: a running loop calls a newer jar".
- hodos-loop's help equals jagt-loop's, the name aside; the copy's removed `restart=` clause and its extra `--refused` option go (`--limits --until-refused` stays). Source: AC #1.
- An option whose piece is missing stays in help and refuses at run with exit 2. Source: AC #1 with AC #3.
- The hodos profile keeps today's state folder and budget file names. Source: Risks, an open budget.
- Work at a refusal is staged by explicit paths for both projects, without `--no-verify`. Source: AGENTS.md "Never git add -A", "No git hook".
- The question-dialog guard becomes a harness script taking the state folder, switched on by a profile key.
- No openspec change in hodos: no hodos capability changes, the specs index holds no loop capability. Source: AGENTS.md "A behaviour change carries its openspec/changes".
- Development happens in a copy of the harness under a jagt worktree; the live harness changes only in step 8. Source: test.sh "stale install" compares the live sources with the home bin.
Evidence: this task; hodos AGENTS.md, ARCHITECTURE.md headings, cli rules tests; jagt AGENTS.md, harness ARCHITECTURE.md, build.gradle (installLoop, shellRatchet, `-PinstallDir`), settings.gradle, shell-sources.txt, src/main/sh (jagt-loop, jagt-loop-claude, claude-limits, heads of watchdog, clip, openrouter), test/test.sh, scripts.list, heads of jagt-loop.bats and claude-limits.bats, a grep of the loop's name over src/main/java, RunningWork, the jar's usage text; the installed hodos-loop, hodos-limits, hodos-loop-claude, hodos-loop-question-guard, each diffed against its jagt source; the process list on 2026-12-23: one jagt-loop and one hodos-loop running.
Risks:
- Running loop: installLoop swaps the jar and scripts under it; the old hodos-loop copy held in memory calls hodos-limits and hodos-loop-claude by path, so retiring them mid-run turns its budget read into exit 127 (read as unknown, a 1 h wait) and breaks `--spawn`; its sessions call the new `hodos-loop --tick` against old state.
- Running loop: a jar verb whose output changes without the name variable breaks the old script; the JUnit "prints what it printed before" case guards it.
- jagt's harness gate: a source edited in the live harness before install makes test.sh red ("stale install") inside a running jagt-loop's on-change gate; a script in the home bin with a line exactly `# harness` and no scripts.list row is red too.
- jagt's harness gate: shellRatchet limits for jagt-loop (290 code lines) and claude-limits (35) may need new rows' limits, never a raised old one without its reason; a shell-sources row pointing outside the harness fails installLoop when that file is absent, which is why the wrapper, not hodos's profile, is the installed source.
- jagt's harness gate under a temp HOME is unmeasured: bats, shellcheck or the JDK may resolve through the real home.
- Budget file: a profile naming the wrong file opens a second budget and leaves the open one unread, or lets one loop's `--start` overwrite the other's baseline; `--until-refused` sets pace in the state folder, so a wrong folder sets the other loop serial.
- RunningWork matches `jagt-loop --gate`: with `--profile` between name and option the pattern must still match, and one loop's gate must not count as the other's running work.

Decided (chosen unasked, orchestrator): the hodos profile is tracked in hodos at loop/profile; no hodos openspec change, since the loop is tooling, not hodos behaviour; the temp-HOME harness test is measured by the build step itself. Build runs in a jagt git worktree on its own branch (jagt's own loop is working in jagt now); the branch is merged into jagt's release and installed only when no loop runs, by the owner or a later session.

Progress 2026-12-23 (build agent, handed back at its context limit; nothing committed):
- Worktrees: jagt ~/www/jagt/.claude/worktrees/hodos-84-loop-profile (branch hodos-84-loop-profile, harness/ copied from the private harness repo's main by git archive); hodos ~/www/hodos/.claude/worktrees/hodos-84-loop-profile (branch hodos-84-loop-profile).
- Decided (chosen unasked): the jagt-side commit goes to the private harness repo (~/.jagt-harness.git) as branch hodos-84-loop-profile, built with plumbing (own GIT_INDEX_FILE, commit-tree on main, update-ref), never its HEAD or index; harness/ is excluded from the public jagt repo, so a commit there would publish it.
- Decided (chosen unasked): STATE_DIR stays the driver's default (jagt-loop-openrouter's own folder needs it); a profile overrides it. Pid variable per profile (LOOP_PID_VAR), JAGT_LOOP_PID still exported for the jar's spawned verb. The jar renames `jagt-loop` (not jagt-loop.jar, not jagt-loop-*) in its stdout/stderr when JAGT_LOOP_NAME is set (harness.loop.LoopName, wrapped in Main.main): one seam instead of a name in each of 12 classes. Freeze at a refusal stages explicit paths for both projects. claude-limits takes --profile first; jagt-loop passes it only when it got one, so jagt-loop.bats stubs see the same calls.
- Done, untested in bats: jagt-loop (profile seam, every piece behind a key or function, $LOOP_NAME in messages), new jagt-loop-profile, jagt-loop-question-guard, hodos-loop wrapper, claude-limits --profile, jagt-loop-claude LOOP_SESSION_FLAGS, Transcript and RunningWork patterns + JUnit cases, LoopName + LoopNameTest, shell-sources.txt and scripts.list rows. All shellcheck clean.
- Done, hodos: loop/profile (prompts moved verbatim), LoopScriptsTest (seen red with a planted `# harness` file, then green), ARCHITECTURE.md row, AGENTS.md rule line; ./gradlew gate --rerun-tasks exit 0.
- Next action: (1) bats: test/jagt-loop-profile.bats (missing --profile file exit 2 one line; default profile values, exit:0), test/jagt-loop-question-guard.bats (exit:0 other session, exit:2 loop session), claude-limits.bats case tagged opt:--profile (AC #2 both ways, byte-identical other budget file), test/hodos-loop.bats (fixture repo $HOME/www/hodos on release with loop/profile copied from ${HODOS_TREE:-$HOME/www/hodos}; AC #1 help/-h/--help and --handoff --done --pace --slots --context --may-launch --reports --spawn --limits equal jagt-loop's after renaming name, state folder, pid variable; AC #2 todo refused with claude/caffeinate/codexbar stubs leaves ~/.cache/claude-limits-budget.json and ~/.jagt-loop/pace byte-identical; AC #3 --route and --clipboard exit 2 one stderr line naming LOOP_ROUTES/LOOP_CLIPBOARD; --gate runs `gate --rerun-tasks` in the repository root; prompt.md holds `TODO` and HANDOFF, no OUTSIDE; claude args hold --permission-mode auto --settings <state>/settings.json). (2) build.gradle installLoop deletes hodos-limits, hodos-loop-claude, hodos-loop-question-guard and their .prev, with its bats case; harness ARCHITECTURE.md row for a profile. (3) Step 7: orchestrator-backend/gradlew -p harness check pitest survivors installLoop -PinstallDir=<temp>/home/bin, then test.sh with HOME=<temp>/home, HODOS_TREE=the hodos worktree, CLAUDE_HARNESS_GRADLE=the wrapper. (4) review agent per commit, leak grep, two commits, the Built: line.
- Step 8 also needs the hodos branch merged into release first: the wrapper reads ~/www/hodos/loop/profile.

Progress 2026-12-23 (build agent 2): steps 1-7 done, nothing installed. Tests seen red on the old scripts, then green: jagt-loop.bats (--profile cases), jagt-loop-profile.bats, jagt-loop-question-guard.bats, claude-limits.bats (opt:--profile, both budgets byte-identical), hodos-loop.bats (AC #1 parity over help and 24 option and short-flag calls; AC #2 both ways; AC #3 --route/-r/--clipboard/-b; --gate, --commit-gate, prompts, branch; AC #4 installLoop over old copies, red with the delete removed); LoopNameTest; LoopScriptsTest (red with a planted `# harness` file). Harness `check pitest survivors installLoop -PinstallDir=<temp>` exit 0; test.sh under a temp HOME (JAGT_ROOT and CLAUDE_PROJECT_DIR the worktree, HODOS_TREE the hodos worktree, real GRADLE_USER_HOME) exit 0; hodos `gate --rerun-tasks` exit 0 after rebase onto release.
Review fixes: LoopName holds a partial line until its newline or close (a name split across writes was missed); --profile made absolute and a missing default profile exits 2 in jagt-loop and claude-limits; branch check before the pending write; freeze stages with `xargs -r git add --`; guard hook paths quoted; installLoop also removes hodos-loop.prev (no old copy remains, AC #4); hodos profile: no shebang, first line the marker, commit gate default `gate --rerun-tasks`, issues via `gh` in the repository, note args set -u safe, budget-phrase sentence once in HANDOFF, `.local.md` prompts named without a home path; cli ruleInputs include loop/**; TreeFiles scanner (PMD TooManyMethods on CodeBase); shellcheck of the hodos profile as a bats case.
Rejected review findings, with why: JAGT_LOOP_PID stays exported beside the profile's pid variable, since the jar's shipped `spawned` and agent verbs read it and the prompts never call the other loop's script; deleting hodos-limits under a running old hodos-loop is handled by step 8's order (no loop runs), not by code; the openrouter driver with a hodos profile is not a supported pair (hodos runs Claude); --tick, --issues and --commit-gate differ by design, each a profile piece (Decided: a missing piece refuses), so AC #1 parity covers the options with no piece; the question guard stays shell, being a hook (harness ARCHITECTURE: hooks are shell for latency); hodos-loop.bats copies hodos's real profile, as the plan decided, so a hodos prompt edit can turn it red; the `TODO` prompt's "chosen unasked" and cherry-pick lines stay, as CLAUDE.local.md and AGENTS.md "one feature, one commit" already govern them; `~/bin/hodos-loop` and the Mac lines stay, the install location and platform of the tool, not its user.
Chosen unasked: the two jagt-loop.bats no-jar cases copy jagt-loop-profile too, the profile being a file the script needs beside it; the harness leak grep hits two pre-existing home-path fixture context lines in TranscriptTest, no added line.
Built: harness branch hodos-84-loop-profile a1db40b, hodos branch hodos-84-loop-profile f2d5cb4; step 8 waits until no loop runs: merge the hodos branch into release first (the wrapper reads loop/profile there), then the harness branch, then installLoop.

Decided (chosen unasked, orchestrator): hodos-loop.bats reads a fixture profile of loop/profile's shape, never hodos's real one, so a hodos prompt edit cannot turn jagt's suite red; fixed in the harness branch at step 8. The hodos side is on release.

Loop-script defects met 2026-12-24, for the rebuilt script: a red end gate files its task under the id of a task just closed and deleted (the id is reused); a red end gate leaves `.claude/worktrees/end-gate` behind, so the next `--gate` fails on it; `close_session` resets In Progress to To Do.
Loop crashes met 2026-12-25, both drift of the installed copy against a rebuilt jagt-loop.jar: `jl end-idle-gradle` (verb removed; the running loop's loaded body still called it) and `hodos-limits --until-refused` running `pace serial` (pace removed). Fixed in ~/bin: end_idle_gradle local, no serial pace, loop.log with ERR, signal and exit lines set up before the budget call, and the loop runs a snapshot of the jar. The drift ends only when hodos-loop is jagt-loop plus loop/profile; the prompts in loop/profile still name a `serial` pace.
Loop-script sync with jagt-loop 2026-12-25 (installed in ~/bin, backup hodos-loop.before-jagt-sync): self-restart at most 3 times in 60 min, verdict breaks wait 10 min and retry, a jar verb contract check at start, one jar copy per loop, handoff and done close Done tasks first, an emptied stub of the highest task id kept in backlog/archive/tasks so no id is reused, the end-gate worktree removed before and after its run, `end_idle_gradle` gone (its `--stop` killed agent builds). Open, chosen unasked: a TERM during a session kills bash 3.2 with no exit trap, so no restart (jagt has the same gap); no watchdog port, as this step's one shared script with loop/profile ends the copy.

Decided (owner 2026-12-25): every loop script leaves ~/bin; a project's loop lives in its own repository with its tests and checkers. hodos keeps no loop of its own: jagt's Java loop (JAGT-885, one loop for both projects, a profile naming the project root, state dir, budget verb or script, CLI driver and prompt) runs with loop/profile, and ~/bin/hodos-loop, hodos-limits, hodos-loop-claude and hodos-loop-question-guard are deleted. Until JAGT-885's launcher lands, ~/bin/hodos-loop runs unchanged. Next action: when jagt sends the decision record, the profile keys and the launcher command, map loop/profile onto them and run hodos through the repo launcher.

Decided (owner 2026-12-25, relayed by jagt and in line with the owner's own word here): nothing of hodos lives in the home folder. The loop's state moves from ~/.hodos-loop to the git-ignored ~/www/hodos/local/loop/; jagt's launcher is called by its repo path or a PATH entry. Chosen unasked: loop/profile stays tracked, since it holds no machine path and the profile is hodos's own documented shape (LoopScriptsTest); only machine-specific values go to local/loop/.

Decided (owner 2026-12-25, relayed by jagt): no shared loop. hodos builds its own loop inside this repository, with its own tests, and runs nothing from jagt; jagt's loop serves jagt only; nothing in ~/bin, a home dot-folder or at system level. This replaces the plan to run jagt's Java loop (JAGT-885) with loop/profile: no jagt launcher, no jagt profile, no waiting on JAGT-885. Until hodos's own loop lands, ~/bin/hodos-loop runs unchanged. Next action: plan and build hodos's own loop (Java, in this repo, tested, state under local/loop/) inside this release: everything planned ships in 0.1.0, nothing is deferred past it.

Plan of 2026-12-25 (own loop, 26 steps, 7 streams).
Decided:
- The loop is a Gradle module `loop` beside the rings, seeing none: a loop is no gate, and `cli` must not ship it. Source: decision 0013 (`build-tools`), `RingsTest`.
- The supervisor is the shell launcher `loop/bin/hodos-loop`: Java cannot tell the owner's INT from a TERM without `sun.misc.Signal`, whose "internal proprietary API" warning no annotation suppresses and `-Werror` fails. Source: javac 25.0.4 run 2026-12-25.
- The question hook stays shell: a hook must not pay a JVM start. Source: the installed guard.
- The loop runs a per-pid copy of its jars in `local/loop/lib.<pid>`: a rebuild under a running loop crashed it twice on 2026-12-25. Source: this task's crash notes.
- Scripts live in `loop/bin/`; the marker rule narrows to scripts, since `loop/` now holds Java. Source: `LoopScriptsTest`.
- Configuration is `loop/loop.properties` (JDK `Properties`); prompts are `loop/prompts/*.md`, text taken from `loop/profile`, which is deleted. Source: AGENTS.md "library before our own code".
- picocli and Jackson, already locked, for the command line and JSON. Source: `gradle/libs.versions.toml`.
- The budget file keeps today's keys, so the open budget moves as a copy. Source: Risks of the earlier plan.
- Not built: `--route`, `--clipboard`, `-i`, the other providers' quota lines (`model-quota` is jagt's, in the home bin). Source: today they refuse; owner: nothing from jagt.
- `--handoff` leaves In Progress tasks In Progress; only `--done` sets them To Do. Source: defect note of 2026-12-24.
- A red end gate notes the open task and creates none. Source: the installed script; CLAUDE.local.md.
- No build stream carries an openspec change: one change `hodos-84` adds capability `loop` in phase 3, written from the merged code. Source: the owner's five phases (prompt step 8a). This replaces "no openspec change".
- `loop.log` lines carry a UTC time: state, not output. Source: AGENTS.md "English and UTC only".
- Stub verb classes land in Stream 1, so Streams 2-5 touch disjoint files.
Evidence (read 2026-12-25): this task; AGENTS.md; ARCHITECTURE.md; settings.gradle; build-tools/build.gradle; LoopScriptsTest; decision 0026; loop/profile; loop-build.local.md; loop-plan.local.md; `~/bin/hodos-loop`, `hodos-limits`, `hodos-loop-claude`, `hodos-loop-question-guard`; the jar's `usage` text; the file list of jagt's harness loop sources (sizes only); a javac probe of `sun.misc.Signal` under `-Xlint:all -Werror`. No web search: no choice rested on an outside source.
Risks:
- `pitestDiff` and 0.80 coverage over a whole new module at the one end gate: survivors on every new line; step 24 budgets for it.
- `CollaboratorsTest` (three per class) against a loop that touches claude, git, backlog, usage and the machine: verbs compose small units.
- `NativeMetadataTest`, `GateReachTest`, `CheckScopeTest`, `OwnRunInputsTest` may each need the new module named.
- New configurations need lock and verification rows, or the build fails offline.
- `checkOwn` and `indexOwn` over a new spec and `loop/prompts/*.md`: size and index caps, links, hidden-content lint.
- Tests named before their spec scenarios exist: a rule test matching names to scenarios would be red until step 23.
- A tracked prompt or settings line naming a home path: the hook command is written at run time into `local/loop/settings.json`.
- The transcript path follows Claude Code's own folder naming, which a CLI release can change.
- The launcher's restart and the hook are shell: tested through a fake `java`, never under a real TERM.
- The switch under a running loop loses its budget baseline: step 25 runs only when no loop runs.
Measure later: JVM start cost of `--tick` and `--may-launch` per call against the bash script, 20 calls each; decides whether the verbs stay in the JVM.
Measure later: one real TERM and one real kill -9 of the JVM under a live session; decides whether the launcher's restart holds.
Next action: launch Stream 1.
Stream 1 built (plan fixes, why): the launcher and guard cases live in `StateDirTest`, not `bin/LauncherTest`, since
`TestNamesTest` names a test after a main class and the scripts read the folder `StateDir` keeps; the marker is the first line
after a shebang, as a script needs one; Jackson's alias `jackson-databind` is locked in Stream 1, so Streams 2-5 touch no lockfile;
`loop.properties` keys: `task.prefix`, `branch`, `gate.end.suites`, `gate.commit.suites` (split on `;`), `session.flags`.
Seams: `seam/{Budget,RunningWork,Agents,EndGate}` with stub implementations `budget/WeeklyBudget`, `process/RunningBuilds`,
`agent/AgentRegistry`, `gate/WorktreeEndGate`, wired in `cli/LoopCommand`; every verb class takes the one `verb/Loop` record; the
modes go through `run/Sessions` (Stream 6). `LoopScriptsTest` still names `loop/profile`: Stream 6 drops it with the file.
Rule tests red on release before this stream, untouched by it: ConstructorsTest, StaticStateTest, NativeMetadataTest,
TestMethodsTest (2), RingsTest cycles, TestDataBudgetTest (2), all in `core/appindex`, `check`, `adapter`; for the step 24 gate.
Done: Stream 1 (steps 1-5), the commit "hodos's loop has its skeleton"; done command green: `:loop:test`, `compileJava compileTestJava`.
Stream 4 built (plan fixes, why): `gate/EndGate` is `gate/WorktreeEndGate`, since `seam/EndGate` holds the name; the battery
floor reaches the end gate as `Budget.battery()`, one method on the seam, stubbed in `budget/WeeklyBudget` for Stream 2 to fill,
so the floor stays one rule; `WorktreeEndGate` takes the `Budget` in `cli/LoopCommand`; one 15 min ceiling for every suite, as
today's `suite-limit` default; a red note names the log by its repository-relative path, never a home path; `CommitGate.batchStart()`
gives Stream 6 the batch's start (the last green commit gate, else HEAD); tests share `fake/ScriptedPrograms`, `fake/FakeBudget`
and `fake/TestContextBuilder`.
Measure later: the wall time of `./gradlew gate --rerun-tasks` on a clean tree, 3 runs; decides whether the 15 min ceiling holds.
Done: Stream 4 (steps 12-13), the commit "The loop's gates run".
Stream 3 built (plan fixes, why): the Done-task closing and the board listings run git and backlog through `Programs` in
`board/Commands`, since the `Board` and `Repo` ports lack status edits and commits and widening them would touch Stream 1's
shared fakes; the `--handoff` answer wait (a bare hand-off waits up to 10 min after a question to the owner) is kept from the
installed script; `session/LoopSession` holds what `--handoff` and `--done` share (live pid, transcript, busy work, the
delayed TERM of the loop's claude children). Seam left for Stream 6: `--context` prints the context line only; the pace,
handoff threshold and slot fields of today's line are Stream 2's, joined there; `run/Sessions` calls `LoopPrompt.write` and
`first`.
Done: Stream 3 (steps 8-11), the commit "The loop's session verbs run".
Stream 5 built (plan fixes, why): `ProcessRow` carries the working directory and the environment, filled by `HostMachine`
from two `ps` calls and one `lsof`, never one call per process; a detached process is one carrying `HODOS_LOOP_PID=<local/loop/pid>`
that is not below the loop and belongs to no spawned agent, so an agent outlives its session; `Stopper` (TERM, CONT, 10 s, KILL
what still lives) serves both seams; the seams grow `RunningWork.orphans()`, `stopDetached()`, `stopRunning()` and
`Agents.processes()`, `stop()` for Stream 6's StopAll; a free slot is a new seam `seam/Room` on `verb/Loop`, stubbed in
`launch/LaunchRoom` for Stream 2 to fill, since the pace's cap is theirs; an agent's exit code is not kept (the spawning verb's JVM
is gone when it ends), so `--reports` says `finished`; `--issues` lets `gh` find the repository from the folder it runs in; the task's
worktree is found by `agent/TaskWorktree` over `git worktree list --porcelain`, a second parse beside `gate/Worktrees.prune()`.
Measure later: `HostMachine.processes()` wall time on the owner's Mac, 20 calls; decides whether `lsof` over all processes stays.
For Stream 6: one `Repo.worktrees()` (the port, `GitRepo`, `FakeRepo`) replaces the parses of `git worktree list --porcelain` in
`agent/TaskWorktree` and `gate/Worktrees.prune()`; not done in Stream 5, since `FakeRepo`'s new component touches Stream 4's tests.
`fake/TestLoopBuilder` serves Streams 3 and 5: fixed seam answers by default, `realWork()` for the real agents and running work.
Done: Stream 5 (steps 14-16), the commit "The loop's agents and processes run".
Stream 2 built (plan fixes, why): `--may-launch` needs the session's context growth and its running background agents, which
only the transcript holds, so a seventh seam `seam/SessionLoad` (`ContextLoad(grown, running)`) is filled by
`session/LoopSessionLoad` over Stream 3's `Transcript` and a new `session/AgentTraffic`; `Room` (Stream 5) is
`launch/LaunchRoom`: disk, memory and swap, then a slot beside the spawned agents; `--may-launch` runs the same machine checks.
Chosen unasked: the floors are constants (weekly 2, session 5, battery 20 %), no `CLAUDE_*_FLOOR` override, since nothing sets one;
`--floor` and `--loop` are not built, being in neither the help nor any caller; the refusal mark is `local/loop/refused`;
`swap-used.prev` and the refit retry go, their net effect being one refusal and a baseline that advances; `--limits` errors
start `hodos-loop --limits:`; JSON null and a missing key are one. The budget line matches the installed jar's on one
synthetic budget file (run 2026-12-25), pinned by `WeeklyBudgetTest`.
Open for Stream 6: `--spawn` counts only spawned agents against the slots, not the session's own background agents.
Done: Stream 2 (steps 6-7), the commit "The loop's budget and launch verbs run".
Stream 6 built (plan fixes, why): the restart ledger lives in the launcher, not `run/RestartLedger`, since only the
supervisor decides once the JVM is gone; at the limit it calls the hidden `--stop-all`. The launcher starts the JVM in the
background, so the JVM ignores Ctrl+C, which reaches the session; the launcher's INT trap writes `local/loop/interrupted`,
which the JVM reads after each session (owner stop only with the session's exit 130) and each minute of a wait; JVM exit 0,
2 and 130 end the loop, any other restarts it with the mark `local/loop/restarting` (keeps start, pace, budget). A window-low
wait re-reads the budget every 15 min, as today, rather than parsing the reset. `loop.log` takes every stderr line of a mode
through `run/LoopLog`, a tee wired in `cli/LoopCommand`, and the launcher's own lines. The watches run on daemon threads
through the `run/Background` seam, so tests start none. Fixed: the loop's session is a grandchild of the launcher (JVM
between), so `--handoff`, `--done` and the refusal watch find it by `ProcessTree.sessions`; `Repo.worktrees()` replaced
both porcelain parses; `--context` and `--tick` print `running= launch= pace= handoff= spawned= slots=`; `--spawn` counts
the session's own background agents against the slots. `loop/profile` deleted; ARCHITECTURE, CONTRIBUTING, AGENTS updated.
For step 24 (pre-existing loop rule findings): RingsTest cycle fake<->agent<->process through `TestLoopBuilder.realWork()`;
TestDataBudgetTest on `WorktreeEndGateTest`'s command list.
Measure later: Ctrl+C in a live session under the backgrounded JVM: the JVM ignores it and claude still gets it (Node
resets inherited SIG_IGN, unverified); decides whether the launcher's background start holds.
Done: Stream 6 (steps 17-21), the commit "The loop runs sessions back to back". Every stream of phase 1 is built.
<!-- SECTION:NOTES:END -->
