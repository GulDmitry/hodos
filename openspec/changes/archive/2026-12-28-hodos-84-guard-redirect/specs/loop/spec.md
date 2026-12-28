## MODIFIED Requirements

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
