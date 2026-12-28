# cli Specification

## Purpose
Holds what the command line owes its user: grouped help, usage errors, colour, progress, shell completion and the pages of every command; read it before changing one.

## Requirements

### Requirement: The root help groups the commands
`hodos --help` SHALL list each command once under its group: Check, Find, Serve, Measure, Format, Install.
A row SHALL hold the first sentence of the command's description; the command's own help SHALL print all of it.
A command in no group SHALL refuse the command line to build (`HelpGroups`).
#### Scenario: A command in no group
- **WHEN** a command `stray` is registered in no group
- **THEN** building the command line fails naming `stray`

### Requirement: The root help ends with examples, exit codes and the usage page
The root help SHALL end with three examples, the exit codes 0, 1 and 2, and a link to the usage page; only the root SHALL
list `--version`, and it SHALL list the global options `--color`, `--config` and `--state` (`HodosCommand`).
`hodos` with no argument SHALL print the root help on standard output and exit 0.
`hodos help <command>` SHALL print what `hodos <command> --help` prints (`Hodos`).
#### Scenario: No argument
- **WHEN** `hodos` runs with no argument
- **THEN** standard output holds what `hodos --help` prints, and the exit is 0

### Requirement: A usage error names its fix
A wrong command line SHALL print on standard error the message, a suggestion when a command or option lies within edit
distance 2, then `Try `hodos <command> --help`.`; never the full usage, nothing on standard output, and exit 2.
An enum's candidates SHALL be printed in lower case (`UsageErrors`).
#### Scenario: A misspelt option
- **WHEN** `hodos check --fromat json` runs
- **THEN** standard error holds three lines, the second naming `--format`, the third the help hint of `hodos check`

### Requirement: Colour follows the user, then the variables, then the terminal
`--color always` or `never`, before or after the command, SHALL decide alone. Under `auto`, a non-empty `NO_COLOR` SHALL
turn colour off, then `FORCE_COLOR` or `CLICOLOR_FORCE` on, then `TERM=dumb` off, else the terminal decides
(`ColourPolicy`). A finding SHALL show its path and line bold and its gate faint, the same text once the escapes are
removed; `json` and `sarif` SHALL carry no escape (`CheckRun`).
#### Scenario: NO_COLOR beside FORCE_COLOR
- **WHEN** both `NO_COLOR` and `FORCE_COLOR` are set and `--color` is `auto`
- **THEN** no escape is printed

### Requirement: The help is styled when colour is on
The help SHALL style its option names and commands when colour is on, and hold no escape when it is off (`ColourPolicy`).
#### Scenario: The help under always
- **WHEN** `hodos --color always --help` runs
- **THEN** an option name carries a style escape
#### Scenario: The help under never
- **WHEN** `hodos --color never --help` runs
- **THEN** the help holds no escape

### Requirement: A slow run on a terminal names the gate running
When standard error itself is a terminal and a run of `hodos check` is past two seconds, each gate starting SHALL be
named on one line of standard error, rewritten in place and cleared before the findings (`Progress`).
Whether standard error is a terminal SHALL be asked of it alone, and be no terminal when that cannot be asked
(`StandardErrorProbe`).
#### Scenario: A run past two seconds on a terminal
- **WHEN** standard error is a terminal and the run is past two seconds
- **THEN** standard error holds `hodos: running gate links...`, and its last progress line is cleared

### Requirement: A shell completes hodos
`hodos completion bash` SHALL print a completion script for the whole command tree, the gates under `check` included;
`zsh` SHALL load bash completion first, then print the same script; another shell SHALL exit 2 naming bash and zsh
(`CompletionCommand`). The distribution SHALL ship both scripts under `completions/`, equal to what the command prints.
#### Scenario: An unknown shell
- **WHEN** `hodos completion fish` runs
- **THEN** the exit is 2 and standard error names `bash, zsh`

### Requirement: Every command has a README row and a usage section
Every top-level command of hodos, `help` excepted, SHALL have one row in the README's command table and one `##` heading
naming `hodos <command>` in `docs/usage.md`. Every second-level command, a gate of `hodos check` excepted, SHALL have a
usage line starting with `hodos <command> <subcommand>`, and every gate one row in the gate table (`HodosCommandTest`, `GatesTest`).
#### Scenario: A command without its README row
- **WHEN** a command is added and the README's command table holds no row naming it
- **THEN** a rule test fails naming the command
#### Scenario: A command with two usage headings
- **WHEN** `docs/usage.md` holds two headings naming `hodos mcp`
- **THEN** a rule test fails naming the command
#### Scenario: A second-level command without its usage line
- **WHEN** a subcommand of `org` is added and `docs/usage.md` holds no line starting with its `hodos org <subcommand>`
- **THEN** a rule test fails naming `org <subcommand>`
#### Scenario: A gate without its usage row
- **WHEN** a gate is added to `hodos check` and the gate table holds no row naming it
- **THEN** a rule test fails naming the gate
