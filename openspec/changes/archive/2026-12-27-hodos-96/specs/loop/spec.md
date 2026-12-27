## MODIFIED Requirements

### Requirement: --merge lands build branches in order
`--merge` SHALL cherry-pick each branch onto the checked-out branch in the order given, copy its worktree's `local/`
without overwriting and remove the worktree (`Merge`). It SHALL number its `NNNN` decision records in name
order (`DecisionNumbers`), then run the suites of `merge.suites` in order, stopping at the first red and printing
`merge red: <Class> > <method>` per red test (`MergeChecks`). A conflict or a missing branch SHALL exit 1 naming
it, the earlier picks kept (`MergeVerb`).
#### Scenario: A conflict on the second branch
- **WHEN** branch `two` conflicts in `c.txt` after `one` picked cleanly
- **THEN** `one`'s commit stays, the tree is clean and the line says `merge stopped: two conflicts in c.txt; 1 merged`
#### Scenario: A record waits for its number
- **WHEN** the decisions hold 0001 to 0028 and `NNNN-x.md` waits
- **THEN** it becomes `0029-x.md` and every link and the index row follow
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

## ADDED Requirements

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
output's last 20 lines; a row SHALL go into `docs/measurements.md` and the task SHALL get `Measured: <what> exit=<n>
page=<page>`; a line with its `Measured:` note of exit 0 SHALL not run again, one of a non-zero exit SHALL (`MeasurementPage`).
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
