# loop-tasks Specification

## Purpose
Holds how the work loop briefs, readies, squashes and measures a task and writes its agent's report; read it before changing those verbs.

## Requirements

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
