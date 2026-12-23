## MODIFIED Requirements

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
