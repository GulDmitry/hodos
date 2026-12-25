## MODIFIED Requirements

### Requirement: HTTP endpoints are guarded
A tree SHALL be served over HTTP behind guards. Its endpoint SHALL be `/<name>/mcp` on Streamable HTTP, bound to
127.0.0.1 unless a host is given. A request
without the bearer token, when one is set, SHALL get 401 with `WWW-Authenticate: Bearer`; an `Origin` that is not the
bound host SHALL get 403; a `GET` or `DELETE` SHALL get 405 (`HttpEndpoints`, `BearerFilter`, `OriginFilter`, `EraSwitch`).
#### Scenario: No token
- **WHEN** a request to a server holding a token carries none
- **THEN** the answer is 401 with `WWW-Authenticate: Bearer`
#### Scenario: Two trees
- **WHEN** two trees are served
- **THEN** each answers on its own path

### Requirement: A git source is served at its resolved commit
A source SHALL be a folder or a git URL with a ref. A ref SHALL resolve to a commit, checked out in its own folder under
the cache; a pointer file moved atomically SHALL name the one served. A refresh SHALL fetch and move the pointer; a
pinned commit SHALL never move; a ref no commit carries SHALL be refused naming it (`GitSource`, `Source`).
#### Scenario: A refresh after a new commit
- **WHEN** the branch served gains a commit and the source is refreshed
- **THEN** the pointer names the new commit
#### Scenario: An unknown ref
- **WHEN** the ref names no branch, tag or commit
- **THEN** the source is refused naming the ref

### Requirement: hodos serve answers over both transports
`hodos serve` SHALL serve trees over HTTP (`ServeCommand`). Each `--tree <name>=<folder or git URL>` SHALL get an
endpoint, the token read from `HODOS_MCP_TOKEN`; a host that is not loopback with no token SHALL exit 2 naming the
variable. `hodos source refresh` SHALL move a git source's pointer (`SourceRefreshCommand`), and the next call SHALL
answer from the new revision (`Serving`).
#### Scenario: Both transports
- **WHEN** the same tool call goes over standard input and over HTTP
- **THEN** both answers are equal
#### Scenario: A refreshed revision
- **WHEN** a server on a git ref is asked a search, the ref gains a commit and `hodos source refresh` runs
- **THEN** the next search answers from the new commit

### Requirement: hodos serves its own tree in the gate
The gate SHALL serve hodos's own tree. `./gradlew gate` SHALL serve it with `check` on, fed a fixed request list
(`mcpOwn`), and fail on instructions past 2000 characters, a description past 600 characters, a refused `index` or a
finding of `check`.
#### Scenario: A long description
- **WHEN** a tool's description passes 600 characters
- **THEN** the gate fails naming the tool
