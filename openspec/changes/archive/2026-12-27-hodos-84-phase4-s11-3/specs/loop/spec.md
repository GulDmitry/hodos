## MODIFIED Requirements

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

### Requirement: A commit adding a leak term is refused
`harness/bin/commit-guard` SHALL exit 2 naming `<file>: <term>` when a `git commit` runs and a line the commit adds
holds a term of `leak-terms.local.txt`, the case ignored; the commit adds the staged diff, and under `-a`, `--all` or a
pathspec every tracked change as well. It SHALL exit 2 naming `commit message: <term>` when a term is in a `-m` message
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

## ADDED Requirements

### Requirement: A spawned agent runs under the loop's guards
`--spawn` SHALL start its agent with `--settings` naming the loop's `settings.json`, so the question guard and the commit
guard apply to it (`SpawnVerb`).
#### Scenario: A spawned agent is guarded
- **WHEN** `--spawn` builds its command line
- **THEN** it holds `--settings` with the loop's `settings.json`
