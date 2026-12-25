## ADDED Requirements

### Requirement: Every cited command exists
`hodos check commands` SHALL report each target a cited command line names that no build file of the tree declares,
one finding naming the file, the line and the target (`CommandsGate`, `TextTargets`). A command line SHALL be a code
span or a line of a shell fenced block. A target holding a `<placeholder>` and a line of no known runner SHALL be
skipped; a tree holding no build file SHALL give one notice. The key `commands.known` SHALL name a target a plugin
brings, each with its reason.
#### Scenario: A task no build script registers
- **WHEN** a page cites the Gradle task publishDocs in a code span and no build script registers it
- **THEN** one finding names the page, its line and the task
#### Scenario: A placeholder target
- **WHEN** a page cites `make <target>`
- **THEN** nothing is reported

### Requirement: Every requirement id the code names is defined
`hodos check anchors` SHALL report each id a `code-mentions` pattern finds in the source roots that no node or more
than one node declares, one finding naming the source file, the line and the id (`AnchorsGate`, `JavaMentions`). A
profile declaring no code mention SHALL give one notice.
#### Scenario: An id no spec defines
- **WHEN** a comment in `Checkout.java` names `ABC-99` and no spec declares it
- **THEN** one finding names `Checkout.java`, the comment's line and `ABC-99`
#### Scenario: A defined id
- **WHEN** a comment names `ABC-42` and one requirement declares it
- **THEN** nothing is reported and the type holding the comment realizes that requirement
