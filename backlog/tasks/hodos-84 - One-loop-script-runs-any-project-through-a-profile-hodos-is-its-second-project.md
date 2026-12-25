---
id: HODOS-84
title: >-
  One loop script runs any project through a profile; hodos is its second
  project
status: To Do
assignee: []
created_date: '2026-12-23T15:34:00Z'
updated_date: '2026-12-25T10:26:00Z'
labels:
  - loop
dependencies: []
priority: low
ordinal: 400
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: hodos-loop is a copy of jagt-loop with its paths and its budget file changed, and claude-limits is copied the same way as hodos-limits, so every fix to the loop must be made twice and the copies drift.
What: jagt-loop, its jar and claude-limits read one profile per project: repository, state folder, budget file, task prefix, gate command, prompts, and the optional pieces (waves, routes, clipboard, watchdog, commit-gate suites). An option whose piece the profile does not name refuses with one line naming what is missing. The jar's messages take the loop's name from the profile. hodos-loop becomes jagt-loop run with the hodos profile; hodos-limits is removed. installLoop installs both.
Touches: jagt's harness (the loop script, its driver, the jar, claude-limits, installLoop); the hodos profile; the hodos prompts move from the hodos-loop copy into the profile.
Order: the change lands in jagt while no jagt-loop runs, since installLoop replaces the script under a running loop.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 help, every option and every short flag of hodos-loop print and exit as jagt-loop's do, its name aside
- [ ] #2 hodos-loop todo refused and --limits --start N open a budget that leaves jagt-loop's budget file unchanged, and the reverse
- [ ] #3 An option whose piece the hodos profile does not name exits 2 with one line naming the missing piece
- [ ] #4 No copy of the loop script or of claude-limits remains; a fix to the loop lands in one file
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
Terms: "jagt" = jagt's private harness tree (harness/); "hodos" = this tree. Check J = jagt's `harness/test/test.sh` exit 0;
check H = `./gradlew gate --rerun-tasks` exit 0. Steps 1-7 run in a development copy of jagt (a jagt worktree plus a copy of
harness/), never in the tree the running loops and their on-change gate read; only step 8 touches the live harness and the home bin.

What a profile carries (the full diff of the hodos copies against jagt's sources):
- name: the loop's name in every message and in help (the copy rewrites the jar's output with sed).
- repository and its override variable; build root (jagt: a subfolder; hodos: the repository root) for gates, idle-daemon ends, `gradlew --stop`.
- state folder (today in the driver); budget file, refused mark and pace folder (today literals in claude-limits and in the loop's refusal watcher).
- task prefix (the In Progress listing; the freeze note).
- end gate command (jagt: testsFor piped to gate-suites; hodos: `gate --rerun-tasks`); commit gate (jagt: commit-plan over the suites
  document plus the board track; hodos: the suites named, default `gate`).
- prompts: SUPPORT, HANDOFF, `TODO`; hodos has no OUTSIDE section and reads no driver section.
- optional pieces: stale-server check (restart=), owner-order pruning at a hand-off, waves and skipped lines of `--tick`, route table
  (`--route`), clipboard (`--clipboard`, the `exchange=` line), watchdog, issues command (jagt: its issues and waves scripts; hodos: the
  open GitHub issues), hand-off note command (jagt: its note script; hodos: notes on the In Progress tasks).
- hodos only: required branch at start; the session's permission mode and a settings file whose hook refuses the question dialog.
- jar spots: the loop-prompt path pattern of Transcript and the `--gate` pattern of RunningWork name jagt-loop's own folder and name.

1. [jagt] The profile seam, behaviour unchanged. Files: `src/main/sh/jagt-loop`, `jagt-loop-claude` (state folder leaves it), new
   `src/main/sh/jagt-loop-profile` (jagt's values, the default), `shell-sources.txt`, `test/scripts.list`, new `test/jagt-loop-profile.bats`.
   A profile is a sourced shell file named by `--profile <file>` as the first argument; never read from the inherited environment.
   Tests first: "WHEN jagt-loop runs without --profile THEN every case of jagt-loop.bats passes unchanged"; "WHEN --profile names a
   missing file THEN exit 2 and one line names it". Check J.
2. [hodos] The hodos profile. Files: new `loop/profile` (line 2 `# hodos harness`; the repository found from the file's own place; the
   state folder and budget file names the installed copy uses today, so an open budget survives; the SUPPORT, HANDOFF and `TODO` prompts
   moved verbatim from the installed copy as PROMPT sections), `ARCHITECTURE.md` (one row under "Where a new thing goes"), new
   `cli/src/test/java/dev/hodos/rules/LoopScriptsTest.java`. Test first: "WHEN a file under loop/ is read THEN its first five lines
   hold `# hodos harness` and no line is exactly `# harness`". Check H. Committed in step 7.
3. [jagt] The name from the profile, and the wrapper (AC #1). Files: `harness/loop/Main.java` and each class holding the literal name
   (HelpVerbs, BudgetVerdict, SessionEnd, SuiteOutcome, LaunchVerdict, AgentSpawnVerbs, AgentStateVerbs, IdleGradle, PressureVerbs,
   RouteVerbs, Transcript, RunningWork), their tests, new `src/main/sh/hodos-loop` (`# hodos harness`; execs jagt-loop with the hodos
   profile; holds no prompt), `shell-sources.txt`, `test/scripts.list`, new `test/hodos-loop.bats` (copies hodos's `loop/profile` into
   its fixture repository). The name reaches the jar as one environment variable set on each jar call; unset, output is today's, so a
   running loop on the old script reads the new jar unchanged. Tests first: JUnit "WHEN no loop name is given THEN every verb prints
   what it printed before"; bats "WHEN hodos-loop runs help, each option and each short flag THEN output and exit equal jagt-loop's
   with the name replaced". Check J (its `check pitest survivors`).
4. [jagt] The budget from the profile (AC #2). Files: `src/main/sh/claude-limits` (budget file, refused mark, pace folder from the
   profile the loop passes on that one call), `jagt-loop` (refusal watcher), `test/claude-limits.bats`, `test/hodos-loop.bats`.
   Test first: "WHEN hodos-loop todo refused and --limits --start N open a budget THEN jagt-loop's budget file is byte-identical, and
   the reverse". Check J.
5. [jagt] Gates and optional pieces from the profile (AC #3). Files: `jagt-loop` (each piece above behind its profile key),
   `jagt-loop-claude` (session flags and settings from the profile), new `src/main/sh/jagt-loop-question-guard` (state folder as its
   argument) with `test/jagt-loop-question-guard.bats`, `jagt-loop-watchdog`, `jagt-loop-profile`, hodos's `loop/profile`.
   Tests first: "WHEN hodos-loop --route or --clipboard runs THEN exit 2 and one stderr line names the missing piece"; "WHEN
   hodos-loop --gate runs THEN it runs the profile's end gate in the repository root"; "WHEN hodos-loop todo starts THEN prompt.md
   holds the profile's `TODO` and HANDOFF sections and no OUTSIDE section". Check J, check H.
6. [jagt] installLoop installs both and retires the copies (AC #4). Files: `build.gradle` (installLoop deletes the retired names
   hodos-limits, hodos-loop-claude, hodos-loop-question-guard and their .prev), `shell-sources.txt`, `ARCHITECTURE.md` of the
   harness, `test/hodos-loop.bats`. Test first: "WHEN installLoop fills an install directory holding the old copies THEN hodos-loop is
   the wrapper with no PROMPT section, no hodos-limits and no hodos driver or guard remain, and claude-limits is the one budget script".
   Check: `gradlew -p harness installLoop -PinstallDir=<temp>/home/bin`, then J.
7. [jagt, hodos] The whole build verified without installing. In the development copy: `gradlew -p harness check pitest survivors
   installLoop -PinstallDir=<temp>/home/bin`; copy the scripts.list entries that have no shell-sources row into `<temp>/home/bin`;
   run test.sh with HOME=`<temp>/home`, the project directory set to the copy, the harness Gradle override set to the wrapper, the
   Gradle user home and JAVA_HOME set to the real ones (unmeasured: not run during planning). Then H; one review pass; the leak grep
   over `git diff --cached`; one hodos commit on `release` (explicit paths: `loop/profile`, `LoopScriptsTest.java`, `ARCHITECTURE.md`,
   this task file). No install, no change to the live harness.
8. [jagt, home bin] Install: ONLY WHEN NO LOOP RUNS (no jagt-loop, hodos-loop, watchdog or spawned agent process; no pid file with a
   live pid in either state folder). Copy the development copy's changed harness files into the live harness; `gradlew -p harness
   check pitest survivors installLoop`; check J on the real home; `hodos-loop help` and `hodos-loop --limits` against the open budget
   read, changing nothing; commit the harness in its private repository; remove the development copy and worktree.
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
<!-- SECTION:NOTES:END -->
