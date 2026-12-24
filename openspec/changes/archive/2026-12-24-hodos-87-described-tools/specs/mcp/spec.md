## MODIFIED Requirements

### Requirement: The MCP server serves the five verbs
`hodos mcp` SHALL serve the five verbs as read-only MCP tools. It SHALL speak the revision 2026-07-28, stateless, one
JSON-RPC message per line, listing `index`, `route`, `search`, `open`, `neighbours` in that order (`Verb`, `ToolServer`,
`Tools`). A tool's result SHALL equal the command's but for a steering line (`Verbs`); `index` is cut at its cap. A
refusal SHALL be a tool error naming it, an unlisted tool the protocol's error.
#### Scenario: Discovery
- **WHEN** a client sends `server/discover`, then `tools/list`
- **THEN** discovery names the tools capability and the list holds five tools in the order `index`, `route`, `search`,
  `open`, `neighbours`
#### Scenario: A tool and its command
- **WHEN** the tool `open` and the command `hodos open` get the same id
- **THEN** both return the same text
#### Scenario: A result past the cap
- **WHEN** a tool's result passes its verb's cap
- **THEN** it is cut and carries a continuation id
#### Scenario: A tool the server does not list
- **WHEN** a client calls the tool `export`
- **THEN** the answer is the protocol's invalid-params error naming `export`

### Requirement: Every tool and parameter is described
A tool and each of its parameters SHALL carry a description. A tool's SHALL state its purpose, when to call it, what
comes back and the next call, under 600 characters (`Verb`, `Parameter`, `Catalog`). The required parameters SHALL be
marked; `open`'s `id` SHALL be an array of one to five strings, `kind` and `edge` enums of the tree's kinds.
#### Scenario: The tool list
- **WHEN** a client lists the tools
- **THEN** each tool and each of its parameters has a description and `open` marks `id` required
#### Scenario: A kind enum
- **WHEN** the profile's node kinds are `requirement` and `scenario`
- **THEN** the `kind` parameter of `search` is an enum of those two

### Requirement: The server gives instructions and steering lines
Discovery SHALL return instructions generated from the tree. They SHALL name the tree, by `--name` or its folder's
name, and list its capabilities, in at most 2000 characters, the first 512 ending on a sentence and standing alone
(`Instructions`, `McpCommand`). A cut tool answer SHALL end naming its continuation and a narrower call; an empty one
SHALL say so and name the next tool; a whole one SHALL be left as it is (`Steering`).
#### Scenario: Forty capabilities
- **WHEN** the tree holds forty capabilities
- **THEN** the instructions hold at most 2000 characters and their first 512 end on a sentence
#### Scenario: An empty search
- **WHEN** a search tool call matches nothing
- **THEN** the answer says so and names `route`
#### Scenario: A whole answer
- **WHEN** a tool's answer is one line under its cap
- **THEN** it is returned as it is

### Requirement: The check tool is opt-in and no tool writes
The tool `check` SHALL be served only when switched on. `hodos mcp --check` SHALL add it as a sixth tool, answering the
findings inside a file, a node or a folder as `hodos check` prints them (`Catalog`, `Judging`, `McpJudging`); a scope
leaving the tree SHALL be refused. No tool call SHALL change a file of the tree, `.hodos/` aside.
#### Scenario: A change folder with a broken link
- **WHEN** `check` is called over a change folder holding one broken link
- **THEN** the answer is that one finding
#### Scenario: A scope leaving the tree
- **WHEN** `check` is called over `../elsewhere`
- **THEN** the answer is a tool error naming it
#### Scenario: Every tool called
- **WHEN** every tool is called once
- **THEN** the tree is byte-equal to the tree before, `.hodos/` aside

### Requirement: Clients of both protocol eras are served
A client of the older protocol era SHALL get the same tools. The SDK's legacy stateless server SHALL serve it the same
instructions and tools (`LegacyServer`, `ToolServer`).
Over standard input an `initialize` claiming no modern version SHALL choose it; over HTTP the `MCP-Protocol-Version`
header SHALL, the modern server answering 2026-07-28 alone.
#### Scenario: A legacy initialize
- **WHEN** a client's first line is an `initialize` of revision 2025-06-18
- **THEN** the answer holds the instructions and a later `tools/list` the same tools
#### Scenario: An HTTP request naming no version
- **WHEN** an HTTP request carries no `MCP-Protocol-Version`
- **THEN** the legacy server answers it
