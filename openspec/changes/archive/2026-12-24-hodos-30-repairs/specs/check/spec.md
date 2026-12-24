## MODIFIED Requirements

### Requirement: Every relative link reaches a file
`hodos check links` SHALL report every link and image whose destination is relative and names no file or directory (`LinksGate`).
A destination is resolved from the directory of the document holding it; one starting with `/` is a site route.
A destination with a scheme or a host SHALL NOT be followed. A destination written as code is no link (`MarkdownReader`).
A destination outside the tree SHALL be looked up on the filesystem beside it.
#### Scenario: A link to a missing file
- **WHEN** the seventh line of `docs/README.md` links `rules/style.md` and `docs/rules/style.md` does not exist
- **THEN** the finding names `docs/README.md:7` and `link `rules/style.md` reaches no file`
#### Scenario: A link out of the repository
- **WHEN** a document links `https://example.com/missing.md` or `mailto:someone@example.com`
- **THEN** nothing is reported for it
#### Scenario: A link from the tree's root
- **WHEN** `site-root` is `.`, `specs/check/spec.md` links `/specs/README.md` and `specs/README.md` exists
- **THEN** nothing is reported for it
#### Scenario: A link leaving the tree
- **WHEN** the tree is `openspec/specs`, a document links `../../LICENSE` and that file exists beside the tree
- **THEN** nothing is reported for it
#### Scenario: A destination no reader can follow
- **WHEN** a document links `read me.md`, a destination with a bare space
- **THEN** the finding says `link `read me.md` is not a link a reader can follow`
#### Scenario: An escaped destination
- **WHEN** a document links `read%20me.md` and the file `read me.md` exists beside it
- **THEN** nothing is reported for it

### Requirement: Every document is reachable from a root
`hodos check reachable` SHALL report every document no chain of links or mentions from a root document reaches (`ReachableGate`).
It SHALL report each requirement of such a document; a link to a folder SHALL reach its `README.md`.
The roots SHALL be the key `roots`, else the profile's default; an `exempt` entry SHALL name its path glob, its reason and only gates hodos has (`Exemptions`, `ConfigurationReader`);
a glob's leading `**/` SHALL also match at the root (`Glob`).
#### Scenario: An orphan document
- **WHEN** `docs/notes.md` is linked from no document reachable from the root `AGENTS.md`
- **THEN** the finding names `docs/notes.md`
#### Scenario: A document reached only through another
- **WHEN** the root links `docs/README.md` and that page links `docs/rules/style.md`
- **THEN** nothing is reported for either
#### Scenario: An exempt path
- **WHEN** `hodos.yml` exempts `backlog/**` from `reachable` with a reason and nothing links `backlog/tasks/abc-42.md`
- **THEN** nothing is reported for it
#### Scenario: An exemption without a reason
- **WHEN** an `exempt` entry names a path and no reason
- **THEN** the run exits 2 naming the path and `hodos.yml`
#### Scenario: An exemption naming an unknown gate
- **WHEN** an `exempt` entry names the gate `reachble`
- **THEN** the run exits 2 naming `reachble` and `hodos.yml`
#### Scenario: An exemption glob at the root
- **WHEN** an `exempt` entry names `**/fixtures/**` and a finding names `fixtures/abc/spec.md`
- **THEN** nothing is reported for it

### Requirement: No prose cites a line number
`hodos check lines` SHALL report each citation of a line in prose outside code: a source file with its line, as `Main.java:12`
or `Main.java#L12`, or the word line with a number tied to a file name, as `Main.java line 12` or `line 12 of Main.java`
(`CitedLinesGate`). A finding SHALL name the page, its line and the citation.
#### Scenario: A source file cited by its line
- **WHEN** a page's prose says the rule sits in `src/Main.java:12`, written as plain text
- **THEN** the finding names the page, its line and `src/Main.java:12`
#### Scenario: A file and its line in words
- **WHEN** a page's prose says the rule sits on `line 12 of Main.java`, written as plain text
- **THEN** the finding names `line 12 of Main.java`
#### Scenario: A line of a test input
- **WHEN** a page's prose says the parser keeps body line 2
- **THEN** nothing is reported
#### Scenario: A citation written as code
- **WHEN** the same citation stands in backticks or a fenced block
- **THEN** nothing is reported

## ADDED Requirements

### Requirement: A link starting with a slash is a site route
A site route SHALL be resolved from the folder the key `site-root` names, and SHALL NOT be followed, by `links` or by
`reachable`, while that key is absent (`SiteRoutes`): a site generator, not the repository, decides where it leads.
#### Scenario: A site route with no site root
- **WHEN** no `site-root` is configured and a page links `/getting-started/usage`, which names no file
- **THEN** nothing is reported for it
#### Scenario: A page reached only by a site route
- **WHEN** no `site-root` is configured and the root links `/docs/notes.md` alone
- **THEN** the finding names `docs/notes.md`

### Requirement: A root is a path glob
A root SHALL be a path glob matching documents of the tree; one matching no document SHALL give one notice (`ReachableGate`).
#### Scenario: A root glob
- **WHEN** the roots are `specs/*/spec.md` and nothing links `specs/links/spec.md`
- **THEN** nothing is reported for it

### Requirement: A line opening with a key starts a sentence
A line opening with a word and a colon, as `Kind: tests`, SHALL start a sentence of its own (`Sentences`).
#### Scenario: Lines of keys
- **WHEN** the lines `Kind: …`, `Holds: …` and `Written: …` follow one another, each under the word budget and together over it
- **THEN** nothing is reported


### Requirement: No source root gives one notice
A tree none of whose configured source roots exists SHALL give no code symbol and one notice from `symbols`; its `governs`
globs SHALL still be checked (`CodeTree`).
#### Scenario: No source root
- **WHEN** no configured source root exists and a requirement names `AppLayout`
- **THEN** nothing is reported for it and one notice says no symbol was checked
