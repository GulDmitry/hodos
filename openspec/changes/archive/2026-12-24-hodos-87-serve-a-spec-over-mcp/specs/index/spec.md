## ADDED Requirements

### Requirement: The index verb serves the flat index
The verb `index` SHALL answer the flat index (`Verb`, `Verbs`). It SHALL take no argument but a continuation and be cut
at `caps.index-tokens`, 2000 by default (unmeasured), as every verb is. `hodos index` prints it whole.
#### Scenario: An index past its cap
- **WHEN** the flat index measures 5000 tokens and `caps.index-tokens` is 2000
- **THEN** the answer holds its first lines, at most 2000 tokens, and one continuation id

### Requirement: Route names a capability's best requirements
A `route` line SHALL end with its best requirement ids (`Routes`). They SHALL come from the capability's file, at most
`caps.route-requirements`, 3 by default (unmeasured), ranked by their BM25 score over the task's words, then by their
place in the file.
#### Scenario: A routed capability's requirements
- **WHEN** a capability's file holds four requirements and three hold words of the task
- **THEN** its line ends with those three ids, the best scored first

## RENAMED Requirements

- FROM: `### Requirement: Open returns one node verbatim`
- TO: `### Requirement: Open returns one to five nodes verbatim`

## MODIFIED Requirements

### Requirement: Open returns one to five nodes verbatim
`hodos open <id>...` SHALL return one to five nodes as written (`Open`, `Verbs`, `OpenCommand`). Each SHALL be its own
source lines by its span, in the order asked, a blank line between two, for a requirement its scenarios with it,
trailing blank lines dropped. More than five ids SHALL exit 2 naming the limit. An id no node carries SHALL exit 2 naming it (`Lookup`).
#### Scenario: A requirement
- **WHEN** `open` is given a requirement's canonical id
- **THEN** the answer is that requirement and its scenarios as written, with no other requirement's text
#### Scenario: Three ids
- **WHEN** `open` is given the ids of `C`, `A` and `B`
- **THEN** the answer is the three nodes verbatim, `C` first and `B` last
#### Scenario: Six ids
- **WHEN** `open` is given six ids
- **THEN** the exit code is 2 and standard error names the limit of 5
#### Scenario: An unknown id
- **WHEN** `open` is given `check#requirement:no-such-requirement` among two known ids
- **THEN** the exit code is 2 and standard error names the unknown id

## REMOVED Requirements

### Requirement: The MCP server serves the same four verbs
**Reason**: moved to the new `mcp` capability, which holds the server, and served as five verbs.
**Migration**: read `The MCP server serves the five verbs` in `openspec/specs/mcp/spec.md`.
