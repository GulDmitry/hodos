## MODIFIED Requirements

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

### Requirement: The app index tools refuse what they cannot answer
Switched on over a tree with no stored app index, the server SHALL refuse to start naming it (`Serving`). `task` SHALL
refuse an id the app index holds no card for, naming it; `tasks` SHALL refuse a continuation id of another verb or of
task lines since changed (`AppIndexTasks`). `task` SHALL refuse more than five ids, naming the limit (`Catalog`).
#### Scenario: An unknown card
- **WHEN** `task` is called with an id the app index holds no card for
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

## ADDED Requirements

### Requirement: A refresh moves the pointer of a source a server serves
`hodos source refresh` SHALL move a git source's pointer (`SourceRefreshCommand`), and the next call SHALL answer from
the new revision (`Serving`). A refresh whose cache holds no source for the URL and `--ref` SHALL exit 2 naming both
(`SourceOptions`).
#### Scenario: A refreshed revision
- **WHEN** a server on a git ref is asked a search, the ref gains a commit and `hodos source refresh` runs
- **THEN** the next search answers from the new commit
#### Scenario: A refresh of a ref no server serves
- **WHEN** `hodos source refresh` runs with a `--ref` the cache holds no source for
- **THEN** it exits 2 naming the URL and the ref
