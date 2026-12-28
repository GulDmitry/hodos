## MODIFIED Requirements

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
findings inside a file, a node or a folder as `hodos check` prints them (`Catalog`, `Judging`, `McpJudging`); a scope
leaving the tree SHALL be refused. A scope with no finding SHALL answer `No finding.`; one that is no file, folder or
node id SHALL be refused naming it. No tool call SHALL change a file of the tree, `.hodos/` aside.
#### Scenario: A change folder with a broken link
- **WHEN** `check` is called over a change folder holding one broken link
- **THEN** the answer is that one finding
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

### Requirement: HTTP endpoints are guarded
A tree SHALL be served over HTTP behind guards. Its endpoint SHALL be `/<name>/mcp` on Streamable HTTP, bound to
127.0.0.1 unless a host is given. A request
without the bearer token, when one is set, SHALL get 401 with `WWW-Authenticate: Bearer`; an `Origin` that is not the
bound host SHALL get 403; a `GET` or `DELETE` SHALL get 405 (`HttpEndpoints`, `BearerFilter`, `OriginFilter`, `EraSwitch`).
#### Scenario: No token
- **WHEN** a request to a server holding a token carries none
- **THEN** the answer is 401 with `WWW-Authenticate: Bearer`
#### Scenario: Another origin
- **WHEN** a request carries the `Origin` `http://attacker.example`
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
variable, and a name holding other than letters, digits, `.`, `_` or `-` SHALL exit 2 naming them.
`hodos source refresh` SHALL move a git source's pointer (`SourceRefreshCommand`), and the next call SHALL answer from
the new revision (`Serving`).
#### Scenario: Both transports
- **WHEN** the same tool call goes over standard input and over HTTP
- **THEN** both answers are equal
#### Scenario: A host other than loopback without a token
- **WHEN** `hodos serve` binds `192.0.2.1` and `HODOS_MCP_TOKEN` is unset
- **THEN** it exits 2 naming `HODOS_MCP_TOKEN`
#### Scenario: A tree name holding a space
- **WHEN** `hodos serve --tree "my specs=<folder>"` runs
- **THEN** it exits 2 naming the characters a name may hold
#### Scenario: A refreshed revision
- **WHEN** a server on a git ref is asked a search, the ref gains a commit and `hodos source refresh` runs
- **THEN** the next search answers from the new commit
