## MODIFIED Requirements

### Requirement: A continuation id holds its whole question
A continuation id SHALL encode the verb, its arguments, the offset and the index's hash, so no state is kept between calls
(`Continuation`). An id asked after the index changed, or of another verb, SHALL exit 2 saying so and print no part (`Verbs`).
#### Scenario: The index changed
- **WHEN** a continuation id is asked after the index changed
- **THEN** the answer says the index changed and names no partial result

### Requirement: The MCP server serves the same four verbs
`hodos mcp` SHALL serve `route`, `search`, `open` and `neighbours` as read-only tools of the MCP revision 2026-07-28, stateless,
one JSON-RPC message per line, listed in that order (`Verb`, `ToolServer`, `Tools`, `McpCommand`). A tool's result SHALL equal the
command's for the same arguments (`Verbs`); a refusal SHALL be a tool error naming it, an unlisted tool the protocol's error.
#### Scenario: Discovery
- **WHEN** a client sends `server/discover`, then `tools/list`
- **THEN** discovery names the tools capability and the list holds four tools in the order `route`, `search`, `open`, `neighbours`
#### Scenario: A tool and its command
- **WHEN** the tool `open` and the command `hodos open` get the same id
- **THEN** both return the same text
#### Scenario: A result past the cap
- **WHEN** a tool's result passes its verb's cap
- **THEN** it is cut and carries a continuation id
#### Scenario: A tool the server does not list
- **WHEN** a client calls the tool `export`
- **THEN** the answer is the protocol's invalid-params error naming `export`
