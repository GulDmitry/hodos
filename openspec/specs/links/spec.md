# links Specification

## Purpose
Holds where a link, an anchor, a site route and a path in code lead, for the `links` and `reachable` gates; read it before changing either.

## Requirements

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

### Requirement: Every anchor reaches a heading
`hodos check links` SHALL report every relative link whose anchor the document it reaches does not hold (`LinksGate`).
A heading's anchor SHALL be the one a code host gives it: lower case, punctuation dropped, spaces as hyphens,
a repeated heading numbered from 1 (`HeadingSlugs`).
An element's `id` and an `a` element's `name` outside code SHALL be anchors as written, never numbered (`HtmlAnchors`).
An anchor is compared exactly; one on a file that is no document of the tree SHALL NOT be checked.
#### Scenario: A link to a missing heading
- **WHEN** `docs/README.md` links `rules/style.md#Comments` and `docs/rules/style.md` holds only the heading `## Comments`
- **THEN** the finding says `link `rules/style.md#Comments` reaches no heading `Comments` in docs/rules/style.md`
#### Scenario: An anchor in the same document
- **WHEN** `README.md` links `#install` and holds no heading `Install`
- **THEN** the finding says `link `#install` reaches no heading `install` in README.md`
#### Scenario: A heading with code and punctuation
- **WHEN** a document holds the heading ``## The `check` command`` and `## What's built, and what isn't?`
- **THEN** its anchors are `the-check-command` and `whats-built-and-what-isnt`
#### Scenario: A repeated heading
- **WHEN** a document holds the heading `## Scenario` three times
- **THEN** its anchors are `scenario`, `scenario-1` and `scenario-2`
#### Scenario: A line anchor on a source file
- **WHEN** a document links `../src/Main.java#L10` and that file exists
- **THEN** nothing is reported for it
#### Scenario: An explicit anchor
- **WHEN** `docs/install.md` holds `<a id="install"></a>` and `README.md` links `docs/install.md#install`
- **THEN** nothing is reported for it
#### Scenario: An id inside a fenced block
- **WHEN** `docs/install.md` holds `<a id="install"></a>` only in a fenced block and `README.md` links `docs/install.md#install`
- **THEN** the finding says `link `docs/install.md#install` reaches no heading `install` in docs/install.md`
#### Scenario: An explicit anchor beside repeated headings
- **WHEN** a document holds `<a id="scenario-1"></a>` and the heading `## Scenario` twice
- **THEN** its heading anchors are `scenario` and `scenario-1`

### Requirement: A URL template is no relative link
A destination with a scheme or a host SHALL NOT be followed by `links` even when it is no URI (`Destinations`).
A URL template holds a placeholder no URI allows, and still names another host.
#### Scenario: A URL template
- **WHEN** a document links `https://example.com/blob/[version]/README.md`
- **THEN** nothing is reported for it

### Requirement: A link starting with a slash is a site route
A site route SHALL be resolved from the folder the key `site-root` names, and SHALL NOT be followed by `links` while that key
is absent (`SiteRoutes`). A site generator, not the repository, decides where it leads. With no site root, `reachable` SHALL
follow a route to the one document whose path ends with it, as `<route>`, `<route>.md`, `<route>/index.md` or
`<route>/README.md`, and
SHALL NOT follow one that ends two documents' paths.
#### Scenario: A site route with no site root
- **WHEN** no `site-root` is configured and a page links `/getting-started/usage`, which names no file
- **THEN** nothing is reported for it
#### Scenario: A page reached only by a site route
- **WHEN** no `site-root` is configured and the root links `/commands/sql` alone, and `docs/docs/commands/sql.md` is the one
  document whose path ends with it
- **THEN** nothing is reported for `docs/docs/commands/sql.md`
#### Scenario: A site route ending two documents
- **WHEN** no `site-root` is configured, the root links `/notes` alone, and `docs/notes.md` and `blog/notes.md` exist
- **THEN** the findings name both

### Requirement: A link reaches what its host serves
`hodos check reachable` SHALL follow a link to a folder with no `README.md` to every document below it (`ReachableGate`).
It SHALL follow a link starting with a URL the key `site-urls` names to the tree's path after that URL (`SiteRoutes`),
which `links` SHALL NOT check: a host serves both.
#### Scenario: A link to a folder without a README
- **WHEN** the root links `docs/`, the folder holds no `README.md` and nothing else links `docs/guide.md`
- **THEN** nothing is reported for it
#### Scenario: A page linked by the repository's own URL
- **WHEN** `site-urls` holds `https://example.com/acme/blob/main/`, the root links
  `https://example.com/acme/blob/main/install.md` and nothing else links `install.md`
- **THEN** nothing is reported for it

### Requirement: Every document is reachable from a root
`hodos check reachable` SHALL report every document no chain of links or mentions from a root document reaches (`ReachableGate`).
It SHALL report each requirement of such a document; a link to a folder SHALL reach its `README.md`.
The roots SHALL be the key `roots` of either place of the configuration, else the profile's default.
An `exempt` entry SHALL name its path glob, its reason and only gates hodos has (`Exemptions`, `ConfigurationReader`);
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

### Requirement: A root is a path glob
A root SHALL be a path glob matching documents of the tree; one matching no document SHALL give one notice (`ReachableGate`).
#### Scenario: A root glob
- **WHEN** the roots are `specs/*/spec.md` and nothing links `specs/links/spec.md`
- **THEN** nothing is reported for it

### Requirement: A path written as code reaches the document it names
`reachable` SHALL follow a code span naming a document's path as a link (`PathMentions`).
The path SHALL be read from the page's folder, else from the tree's root, in a page's prose alone. A folder's path ending in `/` SHALL reach its `README.md`, else every
document below it. A span
holding a folder segment `<name>` and a literal folder segment SHALL reach every document it matches, each `<name>` standing
for one folder, a trailing `/` for every document below.
#### Scenario: A path in backticks
- **WHEN** the root names `docs/notes.md` in a code span and nothing links it
- **THEN** nothing is reported for it
#### Scenario: A folder template
- **WHEN** the root names `work/<id>/` in a code span and nothing links `work/abc-42/plan.md`
- **THEN** nothing is reported for it
#### Scenario: A folder without a README in backticks
- **WHEN** the changelog names `examples/doc/` in a code span, the folder holds no `README.md` and nothing links `examples/doc/doc.md`
- **THEN** nothing is reported for it
#### Scenario: A template of placeholders alone
- **WHEN** the root names `<name>/notes.md` in a code span and nothing links `docs/notes.md`
- **THEN** the finding names `docs/notes.md`
