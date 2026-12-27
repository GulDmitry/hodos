## MODIFIED Requirements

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
