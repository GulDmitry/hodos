# check Specification

## Purpose
Holds how a gate runs, how findings are told and frozen, and the gates over a tree's structure; read it before changing a gate.

## Requirements

### Requirement: A gate is deterministic
A gate SHALL read only the tree it is given and SHALL give the same findings for the same tree (`Gate`).
A gate SHALL NOT call a model, the network or the clock.
#### Scenario: The same tree twice
- **WHEN** a gate runs twice over an unchanged tree
- **THEN** both runs give the same findings in the same order

### Requirement: The tree is every Markdown file under one directory
`hodos check` SHALL read every `.md` file under the directory it is given, the working directory when none is given (`DirectoryTree`).
A file or directory whose name starts with a dot SHALL NOT be read, nor one the repository's gitignore leaves out.
A document SHALL be named by its path from that directory, with `/` between its parts.
#### Scenario: A page in a subdirectory
- **WHEN** the directory holds `specs/check/spec.md`
- **THEN** it is read as the document `specs/check/spec.md`
#### Scenario: A hidden directory
- **WHEN** the directory holds `.git/hooks/README.md` with a broken link
- **THEN** nothing is reported for it
#### Scenario: A file that is not Markdown
- **WHEN** the directory holds `notes.txt` with the text `[gone](missing.md)`
- **THEN** nothing is reported for it

### Requirement: The tree leaves out what the repository's gitignore leaves out
Inside a repository, `hodos check` SHALL NOT read a path a `.gitignore` of that repository matches, nor anything under a
matched directory; the rules are read as git reads them, a deeper file overriding a higher one (`GitIgnore`).
Only the `.gitignore` files from the repository's root down SHALL decide.
The directory given SHALL be read whatever rule matches it or a directory above it; only such a rule is set aside.
A directory in no repository SHALL be read whole.
#### Scenario: An ignored directory
- **WHEN** the repository's `.gitignore` holds `build/` and `build/report.md` holds a broken link
- **THEN** nothing is reported for it
#### Scenario: A file a nested rule re-includes
- **WHEN** the root `.gitignore` holds `*.md` and `docs/.gitignore` holds `!README.md`
- **THEN** `docs/README.md` is read and no other page is
#### Scenario: A directory in no repository
- **WHEN** no directory at or above the one given holds `.git` and its `.gitignore` holds `build/`
- **THEN** `build/report.md` is read
#### Scenario: A rule above the directory given
- **WHEN** the directory given is `docs` and the repository's `.gitignore` holds `/docs/_build/`
- **THEN** nothing under `docs/_build/` is read
#### Scenario: A directory given that a rule ignores
- **WHEN** the directory given is `build/site` and the repository's `.gitignore` holds `build/`
- **THEN** every Markdown file under `build/site` is read
#### Scenario: A rule beside the one the directory given sets aside
- **WHEN** the directory given is `build/site` and the repository's `.gitignore` holds `build/` and `drafts/`
- **THEN** `build/site/index.md` is read and nothing under `build/site/drafts/` is

### Requirement: Every relative link reaches a file
`hodos check links` SHALL report every link and image whose destination is relative and names no file or directory (`LinksGate`).
A destination is resolved from the directory of the document holding it; one starting with `/` from the tree's root.
A destination with a scheme or a host SHALL NOT be followed. A destination written as code is no link (`MarkdownReader`).
A destination outside the tree SHALL be looked up on the filesystem beside it.
#### Scenario: A link to a missing file
- **WHEN** `docs/README.md` links `rules/style.md` on line 7 and `docs/rules/style.md` does not exist
- **THEN** the finding names `docs/README.md`, line 7 and `link `rules/style.md` reaches no file`
#### Scenario: A link out of the repository
- **WHEN** a document links `https://example.com/missing.md` or `mailto:someone@example.com`
- **THEN** nothing is reported for it
#### Scenario: A link from the tree's root
- **WHEN** `specs/check/spec.md` links `/specs/README.md` and `specs/README.md` exists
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

### Requirement: A finding is one line and the exit code tells the outcome
`hodos check links` SHALL print each finding on one line of standard output as `<path>:<line>: <message> [<gate>]` (`CheckLinksCommand`).
It SHALL exit 0 with no finding, 1 with at least one, and 2 when it could not run, naming why on standard error.
#### Scenario: A clean tree
- **WHEN** every link of the tree resolves
- **THEN** nothing is printed and the exit code is 0
#### Scenario: A broken link
- **WHEN** `README.md` links the missing `specs/check.md` on line 3
- **THEN** standard output holds `README.md:3: link `specs/check.md` reaches no file [links]` and the exit code is 1
#### Scenario: No such directory
- **WHEN** the directory given does not exist
- **THEN** standard error names it and the exit code is 2
#### Scenario: No gate named
- **WHEN** `hodos check` is run with no gate
- **THEN** standard error lists the gates and the exit code is 2

### Requirement: A gate reads the graph
A gate SHALL read nodes, edges, spans and diagnostics of the [graph](/openspec/specs/graph/spec.md) and SHALL NOT name a format (`LinksGate`).
A gate needing a fact the profile in use does not give SHALL report nothing and say so once on standard error.
#### Scenario: A links edge to a missing document
- **WHEN** the graph holds a links edge from `docs/README.md`, line 7, written `rules/style.md`, to no document or file
- **THEN** the finding names `docs/README.md`, line 7 and `link `rules/style.md` reaches no file`
#### Scenario: A format without scenarios
- **WHEN** the profile declares no scenario kind and `hodos check shape` runs
- **THEN** no finding is reported and standard error says once that the profile gives no scenarios

### Requirement: Every document is reachable from a root
`hodos check reachable` SHALL report every document of the tree that no chain of relative links from a root document reaches.
It SHALL report a requirement no index row, link or mention reaches.
The root documents SHALL be named by configuration; an exemption SHALL name its path and its reason.
#### Scenario: An orphan document
- **WHEN** `docs/notes.md` is linked from no document reachable from the root `AGENTS.md`
- **THEN** the finding names `docs/notes.md`
#### Scenario: A document reached only through another
- **WHEN** the root links `docs/README.md` and that page links `docs/rules/style.md`
- **THEN** nothing is reported for either

### Requirement: The index lists every capability once
`hodos check index` SHALL report a capability the spec index does not list, one it lists twice, and a row naming no capability.
A row's Purpose SHALL equal the Purpose of the spec it links, character for character.
#### Scenario: A capability missing from the index
- **WHEN** `specs/nav/spec.md` exists and the index has no row linking it
- **THEN** the finding names `nav`
#### Scenario: A Purpose that drifted
- **WHEN** a spec's Purpose and its index row differ
- **THEN** the finding names the capability

### Requirement: Every requirement has a scenario
`hodos check shape` SHALL report a requirement with no scenario, a scenario with no WHEN or no THEN, and a spec with no Purpose.
The shape SHALL be read from the graph the profile built, so another format brings its own.
#### Scenario: A requirement without a scenario
- **WHEN** a spec holds `### Requirement: A link reaches a file` followed by no `#### Scenario:`
- **THEN** the finding names the requirement
#### Scenario: A scenario without an outcome
- **WHEN** a scenario holds a WHEN and no THEN
- **THEN** the finding names the scenario

### Requirement: Pages, requirements and sentences stay within their budgets
`hodos check size` SHALL report a page over its line budget, a node over its character budget and a sentence over its word budget.
Each budget SHALL be a configuration key with a default; a finding SHALL name the measured value and the budget.
#### Scenario: A page past its budget
- **WHEN** the page budget is 200 lines and a spec holds 231
- **THEN** the finding names the spec, 231 and 200
#### Scenario: A table row past the node budget
- **WHEN** the node budget is 1200 characters and a requirement row holds 3400
- **THEN** the finding names the requirement, 3400 and 1200

### Requirement: Every code symbol a spec names exists
`hodos check symbols` SHALL report a backticked symbol of a spec that the code does not hold, and a `governs` glob matching no file.
Which backticked words are symbols, and where they are looked up, SHALL be decided by a language adapter; Java is the first.
#### Scenario: A renamed class
- **WHEN** a requirement names `LinksGate` and no class of that name exists in the source roots
- **THEN** the finding names the requirement and `LinksGate`
#### Scenario: A backticked word that is no symbol
- **WHEN** a requirement holds `` `hodos check links` `` or `` `docs/README.md` ``
- **THEN** nothing is reported for it

### Requirement: A frozen violation is not reported again
`hodos check` SHALL leave out every finding the baseline file holds and SHALL report every other.
A finding SHALL be matched by its gate, path and message, never its line; `--freeze` SHALL write the baseline, sorted.
A baseline entry no finding matches SHALL be reported as stale.
#### Scenario: A stored violation recurs
- **WHEN** the baseline holds a broken link and the tree still holds it, three lines lower
- **THEN** nothing is reported and the exit code is 0
#### Scenario: A new violation
- **WHEN** the tree gains a second broken link the baseline does not hold
- **THEN** only that finding is reported and the exit code is 1

### Requirement: Findings are reported for a human and as JSON
`hodos check` with no gate named SHALL run every gate and report all findings together.
`--format json` SHALL print one JSON document holding every finding's gate, path, line and message.
The exit codes SHALL be those of a single gate.
#### Scenario: Every gate in one run
- **WHEN** `hodos check` runs over a tree with one broken link and one orphan document
- **THEN** both findings are printed and the exit code is 1
#### Scenario: JSON for a machine
- **WHEN** `hodos check --format json` runs over a tree with one broken link
- **THEN** standard output is one JSON document whose `findings` holds one entry with `gate`, `path`, `line` and `message`

### Requirement: A navigability lint reports without gating until its ablation
`hodos check navigability` SHALL report a requirement more than one link from the index, an index page past its fan-out budget
and a link text two links of one page share with different targets.
Its findings SHALL NOT change the exit code until the configuration sets the lint gating.
#### Scenario: Two links with one text
- **WHEN** a page links `details` twice to two different files
- **THEN** one finding names the page and both targets, and the exit code is 0

### Requirement: Static identifiers use the format's own syntax
hodos SHALL read requirement identifiers and test tags in the syntax the profile in use declares and SHALL NOT define its own
([0005](../../../docs/decisions/0005-static-id-checks-go-upstream-first.md)).
#### Scenario: A format without identifiers
- **WHEN** the profile in use declares no requirement identifier
- **THEN** a requirement is named by its title, and no identifier is reported missing
