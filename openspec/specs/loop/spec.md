# loop Specification

## Purpose
Holds hodos's own work loop under `harness/`: its launcher, hooks, modes, budget, sessions, gates and agents; read it before changing the loop.

## Requirements

### Requirement: One command with modes and options
`hodos-loop` SHALL take one mode, `todo` or `support`, or one option (`LoopCommand`). `help`, `-h` and `--help` SHALL
print the help naming every mode and option and exit 0; `--version` SHALL print one line and exit 0 (`VersionCommand`).
No mode SHALL print the usage on standard error and exit 2. An unknown word SHALL exit 2 with two lines on standard
error: the word with the nearest mode or option, then `Try `hodos-loop --help`.` (`UsageError`). An option not built
SHALL say so and exit 2.
#### Scenario: A mistyped mode
- **WHEN** `hodos-loop sopport` runs
- **THEN** standard error names `sopport` and asks ``Did you mean `support`?``, and the exit is 2
#### Scenario: No mode
- **WHEN** `hodos-loop` runs with no argument
- **THEN** standard error starts with `usage: hodos-loop` and the exit is 2

### Requirement: The help fits the terminal and colours only a terminal
The help SHALL fold at `COLUMNS`, 120 when it holds no number, each folded description under its own column
(`HelpText`). Colour SHALL follow the rule of `hodos`: off under a non-empty `NO_COLOR`, on under a non-empty
`FORCE_COLOR` or `CLICOLOR_FORCE`, off under `TERM=dumb`, and decided by the terminal otherwise (`Colour`).
#### Scenario: An 80-column terminal
- **WHEN** the help is rendered with `COLUMNS=80`
- **THEN** no line passes 80 columns and every option's description starts at one column
#### Scenario: NO_COLOR beside FORCE_COLOR
- **WHEN** both `NO_COLOR` and `FORCE_COLOR` are set
- **THEN** the help holds no escape code

### Requirement: Shell completion
`--completion bash|zsh` SHALL print a completion script for the modes, paces and options; zsh's SHALL load bash
completion first; another shell SHALL exit 2 naming it (`CompletionCommand`).
#### Scenario: Completing the first letter
- **WHEN** the bash script is sourced and `hodos-loop t` is completed
- **THEN** the reply is `todo`

### Requirement: The settings and the state live in the repository
The loop SHALL read `harness/loop.properties`; a missing key SHALL exit 2 with one line naming it (`LoopConfig`). Its
state SHALL live in the git-ignored `local/loop/` of the repository the launcher sits in, created when absent
(`StateDir`).
#### Scenario: A key missing
- **WHEN** `loop.properties` lacks one key and `--tick` runs
- **THEN** the exit is 2 and one line names the key

### Requirement: The launcher builds, copies and restarts
A mode SHALL run from its own copy of the jars in `local/loop/lib.<pid>`, removing a dead loop's copy; a verb SHALL run
from the distribution, even while a loop lives. A mode's JVM ending with any exit but 0, 2 and 130 SHALL be started
again, keeping the agents, at most 3 times in 60 min; past that the launcher SHALL run `--stop-all` and log the limit
to `loop.log`.
#### Scenario: The JVM keeps crashing
- **WHEN** a mode's JVM ends with exits 1, 143, 1 and 1
- **THEN** it ran 4 times, `--stop-all` ran once, `loop.log` names the restart limit and the exit is 1
#### Scenario: The owner's Ctrl+C
- **WHEN** a mode's JVM ends with exit 130
- **THEN** it is not started again and no `restarting` mark is written
#### Scenario: A verb under a live loop
- **WHEN** `--handoff` runs while a loop lives with its own copy of the jars
- **THEN** it runs from `harness/build/install/hodos-loop/lib`

### Requirement: The question dialog is refused to the loop's session
`harness/bin/question-guard` SHALL exit 2 with its refusal when the hook's session id is the loop's, and 0 otherwise.
#### Scenario: The loop's session asks
- **WHEN** the hook reads the session id held in `local/loop/session`
- **THEN** the exit is 2 and standard error starts with `Refused: the question dialog blocks the loop`

### Requirement: A commit adding a leak term is refused
`harness/bin/commit-guard` SHALL exit 2 naming `<file>: <term>` when a `git commit` runs and a line the commit adds
holds a term of `leak-terms.local.txt`, the case ignored. The commit adds the staged diff, and under `-a`, `--all` or a
pathspec every tracked change as well; a shell redirect is no pathspec. It SHALL exit 2 naming `commit message: <term>` when a term is in a `-m` message
or a `-F` file. Any other command, or no term found, SHALL exit 0.
#### Scenario: A staged term
- **WHEN** the leak terms hold `acme`, `notes/plan.md` stages `visit Acme today` and the agent runs `git commit`
- **THEN** the exit is 2 and standard error holds `notes/plan.md: acme`
#### Scenario: An unstaged term under `-a`
- **WHEN** a tracked file holds an unstaged term and the agent runs `git commit -am plan`, `git commit --all` or `git commit -m plan <path>`
- **THEN** the exit is 2 and standard error holds `<path>: <term>`
#### Scenario: A term in the message
- **WHEN** the agent runs `git commit -m` with a message holding a term, or `-F` with a file holding one
- **THEN** the exit is 2 and standard error holds `commit message: <term>`
#### Scenario: Not a commit
- **WHEN** the agent runs `git status` with a term staged
- **THEN** the exit is 0
#### Scenario: A redirected commit
- **WHEN** a tracked file holds an unstaged term and the agent runs `git commit -m plan 2>/dev/null`
- **THEN** the exit is 0

### Requirement: A spawned agent runs under the loop's guards
`--spawn` SHALL start its agent with `--settings` naming the loop's `settings.json`, so the question guard and the commit
guard apply to it (`SpawnVerb`).
#### Scenario: A spawned agent is guarded
- **WHEN** `--spawn` builds its command line
- **THEN** it holds `--settings` with the loop's `settings.json`

### Requirement: A mode reads a budget, a pace and an opening message
A mode SHALL take a budget (points, `N%`, `reset` or `refused`), then a pace, then a last free argument as the first
session's opening message, each optional; any other shape SHALL give no invocation (`Invocation`).
#### Scenario: Every argument given
- **WHEN** `todo 20 turbo "ship it"` is parsed
- **THEN** the budget is 20 points, the pace `turbo` and the opening message `ship it`

### Requirement: A loop starts on release from the last green commit gate
A mode off the `release` branch SHALL exit 2 with `hodos-loop: not on release` before any state is written (`Startup`).
A start SHALL keep `start` as the last green commit gate, else HEAD, the pace and the opening message, open the budget,
write `prompt.md` and a `settings.json` naming `question-guard` and, on Bash, `commit-guard` by the repository's path. A
restart SHALL keep start, pace and budget.
#### Scenario: A fresh start
- **WHEN** `commit-gated` holds `c0ffee` and `todo 20 turbo "ship it"` starts
- **THEN** `start` is `c0ffee`, the pace `turbo`, the budget 20 and `settings.json` names both hooks
#### Scenario: A restart
- **WHEN** the loop starts again with the `restarting` mark
- **THEN** start, pace and budget are those before and the mark goes

### Requirement: The machine stays awake while the loop runs
A start SHALL hold `caffeinate` on the loop's pid beside two watches; on battery at its floor it SHALL release it
(`Companions`).
#### Scenario: The battery reaches its floor
- **WHEN** the loop runs on battery at its floor
- **THEN** `caffeinate` gets TERM and the loop says it was released

### Requirement: Sessions run back to back on the budget's verdict
Before each session the budget SHALL decide (`SessionLoop`, `Verdicts`): stop ends the loop; a low session window waits
15 min, an unreadable budget 10 min, then reads again. A session handed off SHALL be followed by a fresh one, `--done`
SHALL stop the loop, and a session ending within 2 min with neither SHALL be a crash that stops it. The owner's
interrupt SHALL end the loop as interrupted.
#### Scenario: The budget says stop
- **WHEN** the budget's verdict is stop
- **THEN** no session opens and the loop says `stopped after 0 session(s)`
#### Scenario: A session ends at once
- **WHEN** a session ends within 2 min with no hand-off and no `--done`
- **THEN** the loop stops saying it `ended within 2 min without a hand-off`

### Requirement: A refusal freezes the work
Under an until-refused budget, a transcript ending in the limit refusal SHALL write the `refused` mark, commit each
dirty worktree as `WIP: frozen at a refusal` by explicit paths, note each In Progress task and end the session
(`RefusalWatch`, `Freeze`).
#### Scenario: The model refuses
- **WHEN** the transcript ends in `You've hit your limit` and task `ABC-1`'s worktree holds `a.txt` and `b.txt`
- **THEN** `git add --all -- a.txt b.txt` and the WIP commit run there, `ABC-1` gets the note and the session gets TERM

### Requirement: The end leaves nothing running
A loop's end SHALL stop `caffeinate`, its agents, the detached processes, the builds and the Gradle daemons, and prune
the worktrees (`StopAll`). A loop ending at a crash with HEAD not gated by a session SHALL run the end gate
(`Sessions`).
#### Scenario: A crash with HEAD ungated
- **WHEN** the loop ends at a crash and `gated` is not HEAD
- **THEN** the end gate runs once

### Requirement: The end leaves no worktree and no branch
`StopAll` SHALL remove each landed task and `worktree-agent-*` worktree and branch, a locked one included, and print a
blocker line to stderr and the log for each left (`Landed`). `--done` SHALL do the same first, then refuse naming each
one left and each `lib.<pid>` copy of a loop that no longer runs (`Leftovers`).
#### Scenario: A stop sweeps what landed
- **WHEN** the loop stops, `abc-1-slug` and `worktree-agent-1` are landed and `abc-2-slug` holds an unlanded commit
- **THEN** the first two worktrees and branches are gone and one blocker line names `abc-2-slug`
#### Scenario: A locked worktree goes
- **WHEN** a landed worktree is locked and a sweep runs
- **THEN** it is removed with its branch
#### Scenario: The end refuses garbage
- **WHEN** `--done` runs with `abc-1-slug` unlanded and `lib.9999` of a dead pid
- **THEN** the exit is 1 and the lines name both
#### Scenario: The end removes what landed
- **WHEN** `--done` runs with `worktree-agent-1` landed
- **THEN** its branch is gone and the end goes on

### Requirement: The loop's log
Every standard-error line of a mode SHALL also go to `local/loop/loop.log`, after its UTC time (`LoopLog`).
#### Scenario: Two lines
- **WHEN** the loop writes `hodos-loop: session 1` and `hodos-loop: stopped` at 08:00 UTC
- **THEN** `loop.log` holds both, each after `2026-01-05T08:00:00Z`

### Requirement: A budget opens and rises
`--start N` SHALL open a budget of N points from the weekly used read now and drop the refused mark. `--add N` SHALL
raise it, keeping the baseline. `--until P`, `--until-reset` and `--until-refused` SHALL keep their floor, reset or
refused mode (`Limits`); `--refused` is `--limits --until-refused`. The budget file is `local/loop/budget.json` in the
installed script's keys (`WeeklyBudget`).
#### Scenario: A budget raised
- **WHEN** a budget of 5 from weekly used 30 % is open and `--add 3` runs
- **THEN** the line reads `budget raised to 8 points from weekly used 30% (stop at 38%)`

### Requirement: The usage is read or the call fails
`--limits` SHALL print the weekly and session usage (`Limits`). A mode that opens a budget SHALL read the usage anew; any
other mode SHALL reuse a reading at most 90 s old, kept in the state folder, because one read takes about 10 s
(`UsageCache`). An unreadable usage, no budget open or a wrong number SHALL exit 2 with one line naming it (`WeeklyBudget`).
#### Scenario: No number
- **WHEN** `--start five` runs
- **THEN** the exit is 2 and the line says `--start needs a number, got 'five'`
#### Scenario: No budget open
- **WHEN** the budget is read and none is open
- **THEN** the exit is 2 and the line says `no budget open (--start N)`
#### Scenario: A young reading
- **WHEN** two budget checks run 90 s apart
- **THEN** the usage is read once
#### Scenario: An old reading
- **WHEN** two budget checks run 91 s apart
- **THEN** the usage is read twice
#### Scenario: A budget opens
- **WHEN** `--start 5` runs right after a report
- **THEN** the usage is read anew

### Requirement: The budget's verdict
`--budget` SHALL exit 4 with its stop word when the budget is spent (`STOP-BUDGET`), weekly left is at its floor of 2 %
(`STOP-WEEKLY`), the reset passed (`STOP-RESET`) or the refused mark is set (`STOP-REFUSED`). It SHALL exit 3 with the
reset when the session window has 5 % or less left (`STOP-SESSION`), and 4 on battery at 20 % or less (`STOP-BATTERY`).
`--battery` SHALL read the battery alone (`Limits`).
#### Scenario: A spent budget
- **WHEN** the budget is 5 from weekly used 30 % and weekly used reads 37 %
- **THEN** the exit is 4 and the last line is `STOP-BUDGET: budget spent`
#### Scenario: A low session window
- **WHEN** the session window has 5 % left
- **THEN** the exit is 3 and the line names the reset

### Requirement: A pace sets what the loop spends first
`balanced` SHALL save tokens first (early hand-off, cheapest model that fits, no repeated run); `turbo` SHALL save wall
time first (larger contexts, `-Pquick` builds, more agents). Both SHALL run independent streams in parallel up to the
slots and keep every safety rule. The turbo commit gate SHALL run `gate.commit.suites.turbo` (`gate -Pquick`); the end
gate SHALL run `gate.end.suites` (`CommitGate`). `-Pquick` SHALL turn off property tests, JaCoCo and `pitestDiff`.
#### Scenario: Turbo commit gate
- **WHEN** the pace is `turbo` and the commit gate runs
- **THEN** it runs `gate -Pquick`, and the end gate runs `gate --rerun-tasks`

### Requirement: The pace and the slots
`--pace` SHALL print the pace, or keep `balanced` or `turbo` and print it; another word SHALL exit 2 and keep the pace
(`PaceVerb`). The pace's slots SHALL shrink in proportion when free memory drops under half, never under one
(`MachineSlots`); `--free-slots` SHALL print the slots left, 0 with no loop session (`FreeSlotsVerb`).
#### Scenario: A pace that does not exist
- **WHEN** `--pace slow` runs
- **THEN** the exit is 2, the line says `'slow' is not balanced or turbo` and the pace stays

### Requirement: A launch fits the machine and the session
A launch SHALL be refused with its reason when free memory is low, swap grew by 1 GB or more since the last check, the
repository's volume holds under 10 GB free, or every slot runs an agent (`LaunchRoom`). It SHALL also be refused when a
new agent would not fit the session's context (`LaunchAllowance`). `--may-launch` SHALL exit 2 with the reason on a
refusal (`MayLaunchVerb`).
#### Scenario: Every slot busy
- **WHEN** two agents run in two slots and `--spawn` asks for room
- **THEN** it is refused with `running=2 slots=2: let a running agent finish.`

### Requirement: The transcript tells context, growth, idle time and late messages
The session's transcript SHALL give its context tokens, their growth since the first turn and the idle minutes before
the owner's newest message (`Transcript`). It SHALL give the owner's messages during the last turn as the late messages,
the limit refusal's text when it ends the last turn, and the minutes left of 10 after a question to the owner. The
launched agents not yet notified SHALL count as running (`LoopSessionLoad`, `AgentTraffic`).
#### Scenario: A context line
- **WHEN** a transcript grew by 35000 tokens to 95010 and the owner wrote 75 min after the last turn
- **THEN** the line reads `context=95010 grown=35000 idle_min=75`

### Requirement: --context says when to hand off
`--context` SHALL print the context line, the running agents, the launch verdict, the pace with its `handoff_at` and the
slots, then `handoff=now|stay reason=<grown|agent|dirty|below>`: now when grown passed `handoff_at`, no agent runs and
the tree is clean, `backlog/` aside (`ContextVerb`, `HandoffVerdict`). No transcript SHALL exit 2 naming the path.
#### Scenario: Grown past the threshold with edits
- **WHEN** grown passes `handoff_at`, no agent runs and the tree holds an edit outside `backlog/`
- **THEN** the line ends `handoff=stay reason=dirty`
#### Scenario: Only the backlog edited
- **WHEN** grown passes `handoff_at`, no agent runs and only `backlog/` files are modified
- **THEN** the line ends `handoff=now reason=grown`

### Requirement: --tick is one bookkeeping call
`--tick` SHALL print the budget line, `budget_exit=`, the context line, the agents and the first five open tasks in at
most 15 lines, and exit with the budget's exit (`TickVerb`).
#### Scenario: A tick
- **WHEN** `--tick` runs with a spent budget and six open tasks
- **THEN** at most 15 lines print, five tasks among them, and the exit is 4

### Requirement: --handoff ends the session for a fresh one
`--handoff` SHALL exit 2 with no live loop, and 1 listing the work still running (`HandoffVerb`). It SHALL keep its
message and the late messages for the next session, end the topmost `claude` below the launcher and leave In Progress
tasks In Progress (`LoopSession`). A bare hand-off within 10 min of a question to the owner SHALL exit 1 naming the
wait.
#### Scenario: A hand-off with a message
- **WHEN** `--handoff "what next?"` runs and the last turn drew a late message
- **THEN** `pending` starts with `what next?` and ends with the late message, the session gets TERM and no task changes
#### Scenario: The JVM under a subshell
- **WHEN** the session runs below the JVM below the launcher and itself started `claude -p`
- **THEN** the session gets TERM and the `claude -p` it started does not

### Requirement: --done stops the loop only on a spent budget
`--done` SHALL exit 1 listing the work still running, and 1 when the budget is not spent; `--owner` SHALL stop whatever
budget is left. It SHALL set In Progress tasks To Do, mark `done` and end the session (`DoneVerb`).
#### Scenario: The owner orders a stop
- **WHEN** `--done --owner` runs with budget left and `ABC-7` In Progress
- **THEN** the exit is 0, `ABC-7` is set To Do and `done` is written

### Requirement: A Done task's file goes in a commit, its id never reused
At a hand-off and at the end, each Done task's file SHALL go in one commit, and a stub of the highest id ever used SHALL
stay under `backlog/archive/tasks/`, so no id is reused (`ClosedTasks`, `IdFloor`). A Done task with uncommitted edits
SHALL refuse the end, naming it.
#### Scenario: The highest id closed
- **WHEN** `ABC-3` is Done and the history's highest id is `ABC-9`
- **THEN** `ABC-3`'s file goes in one commit and `backlog/archive/tasks/` keeps a Done stub of `ABC-9`

### Requirement: A closed task leaves no worktree and no branch
Closing a task SHALL remove every worktree and branch named `<task>-*` whose commits are all in the checked-out branch
by patch content, the worktree first (`Landed`). A worktree with uncommitted tracked changes, or a branch with a commit
not in it, SHALL refuse the close, naming each path and branch; nothing of the task goes.
#### Scenario: A closed task leaves no tree
- **WHEN** `ABC-3` is Done and `abc-3-slug` is landed
- **THEN** its worktree and branch are gone and those of `abc-30-other` stay
#### Scenario: An unlanded task branch
- **WHEN** `ABC-3` is Done and `abc-3-slug` holds a commit not in the checked-out branch
- **THEN** the close is refused naming the branch and its worktree, and the task file and the branch stay
#### Scenario: A dirty task worktree
- **WHEN** `ABC-3` is Done and its worktree holds an uncommitted tracked change
- **THEN** the close is refused naming the worktree

### Requirement: The session's prompt
A mode SHALL write `prompt.md` from its prompt and the hand-off prompt under `harness/prompts/` (`LoopPrompt`). A
session's first prompt SHALL carry a pending message once, and the pending file SHALL go.
#### Scenario: A pending message
- **WHEN** `pending` holds `fix the tick` and two sessions open
- **THEN** the first prompt ends with it, the second does not and `pending` is gone

### Requirement: Suites run under a soft ceiling and a red one notes its task
The suites SHALL each run, a red one not stopping the next; a suite past its 15 min ceiling SHALL count, one at three
times it SHALL be stopped and count red (`Suites`). A green gate's log SHALL go; a red one's SHALL stay and each failing
test with its first cause line SHALL print, or what Gradle says went wrong. A red gate SHALL note the newest In Progress
task, else the first open one, and create no task; with none open it SHALL print the log's path (`RedGate`).
#### Scenario: A suite at three times its ceiling
- **WHEN** a suite reaches 2700 s
- **THEN** it is stopped, counts red and the gate exits 1
#### Scenario: A red gate with no task in progress
- **WHEN** the gate is red, nothing is In Progress and `ABC-9` is the first open task
- **THEN** `ABC-9` gets the note naming the log and no task is created

### Requirement: The end gate runs in a detached worktree
`--gate` SHALL run nothing and exit 0 when nothing was committed since the loop's start, and defer on battery at its
floor. Otherwise it SHALL run the suites in a detached worktree of HEAD, removed before and after the run, then keep
HEAD as `gated`, red included (`WorktreeEndGate`). A folder under `.claude/worktrees` git does not list SHALL go
(`Worktrees`), a read-only folder inside it included.
#### Scenario: Nothing committed
- **WHEN** HEAD is the loop's `start` and `--gate` runs
- **THEN** no program runs and the exit is 0
#### Scenario: On battery at its floor
- **WHEN** `--gate` runs on battery at its floor
- **THEN** no program runs and the line says the end gate is deferred
#### Scenario: A red gate leaves a read-only folder
- **WHEN** a red gate left a read-only folder in its worktree and the tree is removed
- **THEN** the whole tree is gone

### Requirement: The commit gate marks where the next batch starts
`--commit-gate` SHALL run the named suites, else the configured ones; a green one SHALL keep HEAD as `commit-gated`,
where the next loop's batch starts (`CommitGate`).
#### Scenario: A green commit gate
- **WHEN** `--commit-gate` is green at `abc123`
- **THEN** the next loop's batch starts at `abc123`

### Requirement: The running work and what outlived its session
A build or test in the repository or a worktree SHALL be listed as running, except a spawned agent's own and the shell
running the verb (`RunningBuilds`). A process carrying the loop's pid in its environment that outlived its session SHALL
get TERM, CONT, then KILL after 10 s (`Stopper`); a test process that outlived its parent SHALL be an orphan the gate
reports.
#### Scenario: A detached process
- **WHEN** a process carries `HODOS_LOOP_PID` of the loop and belongs to no session or agent
- **THEN** it gets TERM, CONT and, 10 s later, KILL

### Requirement: Agents run headless beside the session
`--spawn` SHALL start a headless agent in the task's worktree on branch `<task>-<slug>`, its report going into the
task's notes (`SpawnVerb`); with no slot free, the session's own background agents counted, it SHALL exit 2.
`--reports` SHALL list each finished agent once (`ReportsVerb`). The loop's end SHALL stop its agents; a restart SHALL
keep them (`AgentRegistry`). `--issues` SHALL print one line per open GitHub issue (`IssuesVerb`).
#### Scenario: No slot free
- **WHEN** every slot is taken and `--spawn` runs
- **THEN** the exit is 2, the line says `no agent slot free` and no agent starts
#### Scenario: A finished agent read twice
- **WHEN** `ABC-7`'s agent finished and `--reports` runs twice
- **THEN** one line names `ABC-7 finished` with its model, start, report and log

### Requirement: --merge lands build branches in order
`--merge` SHALL cherry-pick each branch onto the checked-out branch in the order given, copy its worktree's `local/`
without overwriting, then remove its worktree and branch (`Merge`). It SHALL number its `NNNN` decision records in name
order (`DecisionNumbers`), then run `merge.suites` in order, stopping at the first red and printing
`merge red: <Class> > <method>` per red test (`MergeChecks`). A conflict or a missing branch SHALL exit 1 naming
it, the earlier picks kept (`MergeVerb`).
#### Scenario: A conflict on the second branch
- **WHEN** branch `two` conflicts in `c.txt` after `one` picked cleanly
- **THEN** `one`'s commit stays, the tree is clean and the line says `merge stopped: two conflicts in c.txt; 1 merged`
#### Scenario: A record waits for its number
- **WHEN** the decisions hold 0001 to 0028 and `NNNN-x.md` waits
- **THEN** it becomes `0029-x.md` and every link and the index row follow
#### Scenario: A merged branch is gone
- **WHEN** branch `one` merges cleanly
- **THEN** its worktree and its branch are gone
#### Scenario: A branch that does not exist
- **WHEN** `--merge one nope` runs and `nope` is no branch
- **THEN** the exit is 1, the line says `merge stopped: nope does not exist; 0 merged` and nothing is picked
#### Scenario: A second run after a stop
- **WHEN** `--merge one two` runs again after a stop at `two`
- **THEN** `one`'s commit is skipped and the line names `two` and its paths
#### Scenario: The suite is the configured one
- **WHEN** `merge.suites` is `compileJava compileTestJava -q` and two branches pick cleanly
- **THEN** the line `Merge checks runs now: compileJava compileTestJava -q` is printed and the merge line ends `compile_exit=0`
#### Scenario: A merged branch breaks a rule test
- **WHEN** a merged branch breaks a rule test
- **THEN** the exit is 1, a line names `RingsTest > <method>` and both picks stay on the checked-out branch
#### Scenario: A red compile
- **WHEN** the compile suite is red
- **THEN** the later suites do not run
#### Scenario: Nothing is reverted
- **WHEN** a suite is red
- **THEN** every pick stays

### Requirement: --brief writes one file for a build agent
`--brief <task> <stream>` SHALL write `local/loop/briefs/<task>-<stream>.md` and print its path: the task's description,
its `Decided:` lines, the plan's `Stream <stream>:` block, the last 30 note lines and the `AGENTS.md` read-first rows
that block's paths point at (`BriefVerb`, `Brief`). A stream not in the plan SHALL exit 2 writing nothing.
#### Scenario: A stream not planned
- **WHEN** `--brief ABC-7 9` runs and the plan holds no `Stream 9:`
- **THEN** the exit is 2, the line says so and no brief is written

### Requirement: --ready compacts the notes and lints the plan
`--ready <task>` SHALL keep every `Decided:`, `Done:`, `Measure later:` and `BLOCKED` note line, free prose after a `Next
action:` line and only the last `Next action:` block (`NotesCompaction`). It SHALL then exit 1 with one line per step lacking a
WHEN/THEN or a command, or per `BLOCKED` line, and 0 otherwise (`ReadyVerb`, `Readiness`).
#### Scenario: Incomplete steps
- **WHEN** step 2 names no WHEN/THEN and step 3 no command
- **THEN** the exit is 1 and the lines say `step 2: no WHEN/THEN` and `step 3: no command`
#### Scenario: Prose after a superseded Next action
- **WHEN** a prose paragraph follows a `Next action:` line and a later `Next action:` exists
- **THEN** the paragraph stays and only the earlier `Next action:` block goes

### Requirement: A program runs under a time limit
The loop SHALL run every program with no shell and a time limit; one past it SHALL be stopped and its result SHALL say
so (`HostPrograms`).
#### Scenario: A program past its limit
- **WHEN** a program runs past its limit
- **THEN** it is stopped and the result says so

### Requirement: The harness writes the spawn report
`--spawn --done <command>` SHALL store the command and the worktree's head; the prompt SHALL ask the agent for one
`OPEN QUESTIONS:` line only (`SpawnVerb`). `--reports` SHALL, for a finished agent, read the branch and the commits
since the stored head, run the command in the worktree and append `Report: branch=<b> commits=<sha subject; ..>
done=<command> exit=<n>` to the notes (`SpawnReport`).
#### Scenario: A done command stored
- **WHEN** `--spawn` runs with `--done`
- **THEN** the agent's files hold the command and the base, and the prompt asks for no sha, branch or gate exit
#### Scenario: A report written by the harness
- **WHEN** `ABC-7`'s agent finished with one commit and a green done command and `--reports` runs twice
- **THEN** the board got one note naming the branch, the commit and `exit=0`, and the second run adds none
#### Scenario: No done command
- **WHEN** an agent finished and `--spawn` had no `--done`
- **THEN** the note says `done=none`

### Requirement: Every git call goes through one port
The Java harness SHALL run every git command through `Repo.git(folder, arguments)`, which returns the program's outcome
(`Repo`, `GitRepo`); no class but `GitRepo` SHALL hold the word `git` as a command (`GitCallsTest`). `harness/bin/commit-guard`
keeps its own calls, as a hook script cannot reach a port.
#### Scenario: A git call in a worktree folder
- **WHEN** `git` is asked for `status --porcelain` in a worktree folder
- **THEN** the program run is `git status --porcelain` in that folder
#### Scenario: A worktree removed
- **WHEN** a worktree is removed
- **THEN** the fake `Repo` saw `worktree remove -f -f <path>` and the programs port saw no call
#### Scenario: A refusal with a dirty worktree
- **WHEN** the model refuses and a task worktree is dirty
- **THEN** the fake `Repo` saw `add --all -- a.txt b.txt` and the WIP commit in that worktree
#### Scenario: A git command outside the port
- **WHEN** the harness's main sources are read
- **THEN** only `host/GitRepo.java` holds the word `"git"` as a command and no class is named `Git`

### Requirement: --squash folds a task's fixups into its commit
`--squash [<base>]` SHALL run `git -c sequence.editor=: rebase -i --autosquash --autostash <base>` through `Repo.git`,
the base defaulting to the branch's upstream, and read the tree of HEAD before and after (`Squash`, `SquashVerb`). A
conflict SHALL abort the rebase and exit 1 with HEAD unchanged; a tree that differs afterwards SHALL return HEAD to its
head before (`reset --keep`) and exit 1; no base and no upstream SHALL exit 2 with nothing run.
#### Scenario: Two fixups of one task commit
- **WHEN** a task commit has two `fixup!` commits
- **THEN** one commit is left past the base, `HEAD^{tree}` is the same hash and the line says `squashed 2 fixups tree=<hash> unchanged`
#### Scenario: The rebase conflicts
- **WHEN** the rebase conflicts
- **THEN** it is aborted, HEAD is the head before and the exit is 1
#### Scenario: No base
- **WHEN** no base is given and the branch has no upstream
- **THEN** the exit is 2 and nothing runs
#### Scenario: The tree differs afterwards
- **WHEN** the tree differs after the rebase
- **THEN** HEAD goes back to the head before and the exit is 1

### Requirement: --measure runs a task's measurement lines
A note line `Measure later: <what> | run: <command> | page: <docs/measurements/<name>.md>` SHALL be runnable. `--measure
<task>` SHALL run each in the repository in note order under the suite limit and write the output to
`local/measure/<task>-<n>.log`; a line without `run:` and `page:` SHALL print `left for an agent: <what>`
(`MeasureVerb`, `MeasureLines`).
#### Scenario: One runnable line and one for an agent
- **WHEN** a task holds one runnable line and one without `run:`
- **THEN** the command ran once, its log exists and the other line prints `left for an agent: <what>`

### Requirement: A measurement's result goes to its page
Each result SHALL go on top of its page as `## <UTC date> <what>` with the command, the exit, the seconds and the
output's last 20 lines. A row SHALL go into `docs/measurements.md`. The task SHALL get `Measured: <what> exit=<n>
page=<page>`. A line with its `Measured:` note of exit 0 SHALL not run again; one of a non-zero exit SHALL
(`MeasurementPage`).
#### Scenario: A green command
- **WHEN** the command exits 0
- **THEN** the page's first section is the new one, the index holds its row and the board got the note
#### Scenario: A second run
- **WHEN** `--measure` runs again
- **THEN** a line with its `Measured:` note of exit 0 does not run and one of a non-zero exit does

### Requirement: The help names every option
The help and the completion SHALL name `--squash` and `--measure`, and `--spawn`'s `--done <command>`. An option not
built SHALL exit 2 saying so.
#### Scenario: The help
- **WHEN** the help is rendered
- **THEN** it names `--squash` and `--measure`

### Requirement: The launcher rebuilds a stale distribution
`harness/bin/hodos-loop` SHALL build the distribution with `:harness:installDist` when it is missing or a harness
source is newer than its last build, so a verb never runs a fixed bug's old code.
#### Scenario: A source changed since the last build
- **WHEN** a harness source is newer than the last build
- **THEN** the launcher runs `:harness:installDist` before the verb
#### Scenario: Nothing changed since the last build
- **WHEN** the last build is newer than every harness source
- **THEN** the launcher runs the verb without building
