# mcp Specification

## Purpose

Holds the MCP server that serves a tree's verbs to an agent: its tools, instructions, transports and sources; read it before changing the server.

## Requirements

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
Discovery SHALL return instructions generated from the tree. They SHALL name the tree, by `--name` or its folder,
and list its capabilities in at most 2000 characters, the first 512 ending on a sentence and standing alone
(`Instructions`, `McpCommand`). Those that do not fit SHALL be counted in a last line naming `route`. A cut tool answer
SHALL end naming its continuation and a narrower call; an empty one SHALL say so and name the next tool; a whole one
SHALL be left as it is (`Steering`).
#### Scenario: Forty capabilities
- **WHEN** the tree holds forty capabilities
- **THEN** the instructions hold at most 2000 characters and their first 512 end on a sentence
#### Scenario: Capabilities left out
- **WHEN** twenty of forty capabilities fit the instructions
- **THEN** the last line reads `- and 20 more` and names `route`
#### Scenario: An empty search
- **WHEN** a search tool call matches nothing
- **THEN** the answer says so and names `route`
#### Scenario: A whole answer
- **WHEN** a tool's answer is one line under its cap
- **THEN** it is returned as it is

### Requirement: The check tool is opt-in and no tool writes
The tool `check` SHALL be served only when switched on. `hodos mcp --check` SHALL add it as a sixth tool, answering the
findings inside a file, a node or a folder as `hodos check` prints them, the scope `.` being the whole tree
(`Catalog`, `Judging`, `McpJudging`); a scope leaving the tree SHALL be refused. A scope with no finding SHALL answer `No finding.`; one that is no file, folder or
node id SHALL be refused naming it. No tool call SHALL change a file of the tree, `.hodos/` aside.
#### Scenario: A change folder with a broken link
- **WHEN** `check` is called over a change folder holding one broken link
- **THEN** the answer is that one finding
#### Scenario: The whole tree
- **WHEN** `check` is called over `.` and the tree holds one broken link
- **THEN** the answer is that one finding
#### Scenario: A node id
- **WHEN** `check` is called over a node id and the file holds a finding inside its span and another outside it
- **THEN** the answer is the finding inside its span
#### Scenario: A scope with no finding
- **WHEN** `check` is called over a file whose links all reach
- **THEN** the answer is `No finding.`
#### Scenario: A scope the tree does not hold
- **WHEN** `check` is called over `cart#requirement:checkout`, no file, folder or node id of the tree
- **THEN** the answer is a tool error naming it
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

### Requirement: HTTP endpoints are guarded
A tree SHALL be served over HTTP behind guards. Its endpoint SHALL be `/<name>/mcp` on Streamable HTTP, bound to
127.0.0.1 unless a host is given. A request
without the bearer token, when one is set, SHALL get 401 with `WWW-Authenticate: Bearer`; an Origin header that is not the
bound host SHALL get 403; a `GET` or `DELETE` SHALL get 405 (`HttpEndpoints`, `BearerFilter`, `OriginFilter`, `EraSwitch`).
#### Scenario: No token
- **WHEN** a request to a server holding a token carries none
- **THEN** the answer is 401 with `WWW-Authenticate: Bearer`
#### Scenario: Another origin
- **WHEN** a request carries an Origin header of `http://attacker.example`
- **THEN** the answer is 403
#### Scenario: A GET or a DELETE
- **WHEN** a request of either era is a `GET` or a `DELETE`
- **THEN** the answer is 405
#### Scenario: Two trees
- **WHEN** two trees are served
- **THEN** each answers on its own path

### Requirement: A git source is served at its resolved commit
A source SHALL be a folder or a git URL with a ref. A location holding `://` SHALL be a git URL, any other a folder. A
ref SHALL resolve to a commit, checked out in its own folder under the cache; a pointer file moved atomically SHALL name
the one served. A refresh SHALL fetch and move the pointer; a pinned commit SHALL never move; a ref no commit carries
SHALL be refused naming it (`GitSource`, `Source`).
#### Scenario: A folder
- **WHEN** a location holds no `://`
- **THEN** the folder it names is served
#### Scenario: A refresh after a new commit
- **WHEN** the branch served gains a commit and the source is refreshed
- **THEN** the pointer names the new commit
#### Scenario: An unknown ref
- **WHEN** the ref names no branch, tag or commit
- **THEN** the source is refused naming the ref

### Requirement: hodos serve answers over both transports
`hodos serve` SHALL serve trees over HTTP (`ServeCommand`). Each `--tree <name>=<folder or git URL>` SHALL get an
endpoint, the token read from `HODOS_MCP_TOKEN`; a host that is not loopback with no token SHALL exit 2 naming the
variable. A name holding other than letters, digits, `.`, `_` or `-` SHALL exit 2 naming it and those characters.
#### Scenario: Both transports
- **WHEN** the same tool call goes over standard input and over HTTP
- **THEN** both answers are equal
#### Scenario: A host other than loopback without a token
- **WHEN** `hodos serve` binds `192.0.2.1` and `HODOS_MCP_TOKEN` is unset
- **THEN** it exits 2 naming `HODOS_MCP_TOKEN`
#### Scenario: A tree name holding a space
- **WHEN** `hodos serve --tree "my specs=<folder>"` runs
- **THEN** it exits 2 naming the characters a name may hold

### Requirement: A refresh moves the pointer of a source a server serves
`hodos source refresh` SHALL move a git source's pointer (`SourceRefreshCommand`), and the next call SHALL answer from
the new revision, from the state folder in use (`Serving`). A refresh whose cache holds no source for the URL and `--ref` SHALL exit 2 naming both
(`SourceOptions`).
#### Scenario: A refreshed revision
- **WHEN** a server on a git ref is asked a search, the ref gains a commit and `hodos source refresh` runs
- **THEN** the next search answers from the new commit
#### Scenario: A refresh of a ref no server serves
- **WHEN** `hodos source refresh` runs with a `--ref` the cache holds no source for
- **THEN** it exits 2 naming the URL and the ref

### Requirement: hodos serves its own tree in the gate
The gate SHALL serve hodos's own tree. `./gradlew gate` SHALL serve it with `check` on, fed a fixed request list
(`mcpOwn`), and fail on instructions past 2000 characters, a description past 600 characters, a refused `index` or a
finding of `check`.
#### Scenario: A long description
- **WHEN** a tool's description passes 600 characters
- **THEN** the gate fails naming the tool

### Requirement: The app index tools are opt-in
`hodos mcp --app-index` and `hodos serve --app-index` SHALL add `tasks`, the task lines, and `task`, one to five cards
by id as their files hold them, after the spec index's tools, whatever `--state` says (`Catalog`, `AppIndexTasks`, `Serving`). Each SHALL cut
its answer at the index cap with a continuation id. Each description SHALL name the confirmation mark and say hodos calls
nothing. Without the switch neither SHALL be listed.
#### Scenario: Switched on
- **WHEN** a client lists the tools of `hodos mcp --app-index`
- **THEN** `tasks` and `task` follow the five verbs
#### Scenario: Switched off
- **WHEN** a client lists the tools of `hodos mcp`
- **THEN** neither `tasks` nor `task` is listed
#### Scenario: A card
- **WHEN** `task` is called with a card's id
- **THEN** the answer is the card's file as written

### Requirement: The app index answers follow the steering lines
A cut `tasks` or `task` answer SHALL end naming its continuation and a narrower call; an empty one SHALL say so and name
the next tool (`Catalog`, `Steering`).
#### Scenario: A cut answer
- **WHEN** a `tasks` or `task` answer is cut at the cap
- **THEN** it ends naming its continuation and a narrower call
#### Scenario: An empty answer
- **WHEN** `tasks` finds no task lines
- **THEN** the answer says so and names the next tool

### Requirement: The app index tools refuse what they cannot answer
Switched on over a tree with no stored app index, the server SHALL refuse to start naming it, with any `--state` (`Serving`). `task` SHALL
refuse an id the stored app index holds no card for, by its exact id and not by the file name it sanitizes to, naming it.
`tasks` SHALL refuse a continuation id of another verb or of task lines since changed (`AppIndexTasks`). `task` SHALL
refuse more than five ids, naming the limit (`Catalog`).
#### Scenario: An unknown card
- **WHEN** `task` is called with an id the app index holds no card for
- **THEN** the call is refused naming the id and `tasks`
#### Scenario: An id that only sanitizes to a card's file
- **WHEN** `task` is called with an id the stored index does not hold but that sanitizes to a card's file name
- **THEN** the call is refused naming the id and `tasks`
#### Scenario: Six card ids
- **WHEN** `task` is called with six ids
- **THEN** the call is refused naming the limit of five
#### Scenario: Task lines changed since the continuation
- **WHEN** `tasks` is continued after the task lines were written again with other cards
- **THEN** the call is refused asking to call again without the continuation id
#### Scenario: Switched on with none
- **WHEN** `hodos mcp --app-index` runs over a tree with no stored app index
- **THEN** it exits 2 naming the missing file

### Requirement: A tool takes the size of its page
Each verb's tool SHALL take `page_tokens`, an integer of 1 or more, the size of its answer's page in tokens, as
`--page-tokens` on the command line (`Definition`, `Catalog`). Left out, the page SHALL be the verb's cap.
#### Scenario: A page of 100000 tokens
- **WHEN** `search` is called with `page_tokens` 100000 and `open` with none
- **THEN** search is answered in a page of 100000 tokens and open in its cap's
