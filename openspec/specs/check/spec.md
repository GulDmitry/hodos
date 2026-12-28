# check Specification

## Purpose
Holds how a gate runs, how findings are told and frozen, and the gates over a tree's structure; read it before changing a gate.

## Requirements

### Requirement: A gate is deterministic
A gate SHALL read only the tree it is given and SHALL give the same findings for the same tree (`Gate`).
A gate SHALL NOT call a model, the network or the clock. Cached gates SHALL run at once and their results SHALL be
collected in gate order (`CachedGates`), so the findings do not depend on which gate ends first.
A gate that throws SHALL fail the run with its own exception. File order SHALL NOT change any SARIF (`CheckCommandTest`).
#### Scenario: The same tree twice
- **WHEN** a gate runs twice over an unchanged tree
- **THEN** both runs give the same findings in the same order
#### Scenario: Gates at once
- **WHEN** the cached gates run at once over one tree
- **THEN** the findings equal those of a serial run, in gate order
#### Scenario: One gate fails
- **WHEN** one of two cached gates throws `gate failing broke`
- **THEN** the run fails with that exception and its message, with no cause
#### Scenario: Files written in another order
- **WHEN** a planted tree is copied file by file in a shuffled order
- **THEN** `hodos check --format sarif` prints the same bytes over the copy as over the original

### Requirement: The tree is every Markdown and YAML file under one directory
`hodos check` SHALL read every `.md`, `.yml` and `.yaml` file under the directory it is given, the working directory when none is
given (`DirectoryTree`). A `.md` file is a document, a YAML file only what the profile reads from it.
A file or directory whose name starts with a dot SHALL NOT be read.
A document SHALL be named by its path from that directory, with `/` between its parts.
A run SHALL read each file and build its graph once, its gates reading that one snapshot (`KeptTree`).
#### Scenario: A page in a subdirectory
- **WHEN** the directory holds `specs/check/spec.md`
- **THEN** it is read as the document `specs/check/spec.md`
#### Scenario: A hidden directory
- **WHEN** the directory holds `.git/hooks/README.md` with a broken link
- **THEN** nothing is reported for it
#### Scenario: A file that is not Markdown
- **WHEN** the directory holds `notes.txt` with the text `[gone](missing.md)`
- **THEN** nothing is reported for it
#### Scenario: A page edited during a run
- **WHEN** a page changes after the run first read it
- **THEN** every later gate of that run reads the page as it was first read

### Requirement: The tree leaves out what the repository's gitignore leaves out
Inside a repository, `hodos check` SHALL NOT read a path a `.gitignore` of that repository matches, nor anything under a
matched directory (`GitIgnore`). The rules are read as git reads them, a deeper file overriding a higher one.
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

### Requirement: A finding is one line and the exit code tells the outcome
`hodos check` SHALL print each finding on one line of standard output as `<path>:<line>: <message> [<gate>]` (`CheckRun`).
It SHALL exit 0 with no finding, 1 with at least one, and 2 when it could not run, naming why on standard error.
`hodos check <gate>` SHALL run that gate alone (`GateCommand`).
#### Scenario: A clean tree
- **WHEN** every link of the tree resolves
- **THEN** nothing is printed and the exit code is 0
#### Scenario: A broken link
- **WHEN** the third line of `README.md` links the missing `specs/check.md`
- **THEN** standard output holds `README.md:3: link `specs/check.md` reaches no file [links]` and the exit code is 1
#### Scenario: No such directory
- **WHEN** the directory given does not exist
- **THEN** standard error names it and the exit code is 2
#### Scenario: No gate named
- **WHEN** `hodos check` is run with no gate
- **THEN** every gate runs, and `hodos check --help` lists the gates
#### Scenario: One gate named
- **WHEN** `hodos check links` runs over a tree with a broken link and an orphan document
- **THEN** only the broken link is printed

### Requirement: A gate reads the graph
A gate SHALL read nodes, edges, spans and diagnostics of the [graph](/openspec/specs/graph/spec.md) and SHALL NOT name a format (`LinksGate`).
A gate needing a fact the profile in use does not give SHALL give a notice, not a finding (`GateResult`).
Each notice SHALL be printed once on standard error (`CheckRun`).
#### Scenario: A links edge to a missing document
- **WHEN** the graph holds a links edge from the seventh line of `docs/README.md`, written `rules/style.md`, to no file
- **THEN** the finding names `docs/README.md:7` and `link `rules/style.md` reaches no file`
#### Scenario: A format without scenarios
- **WHEN** the profile declares no scenario kind and `hodos check shape` runs
- **THEN** no finding is reported and standard error says once that the profile gives no scenarios
#### Scenario: A format without requirements
- **WHEN** the profile declares no requirement kind and `hodos check` runs
- **THEN** standard error says once that only documents were checked for reach

### Requirement: The index lists every capability once
`hodos check index` SHALL report a capability the spec index does not list, one it lists twice, and a row naming no capability (`IndexGate`).
A row's Purpose SHALL equal the Purpose of the spec it links, character for character.
The index SHALL be the page the key `index` names; a row SHALL be a row of its tables holding the column `Purpose`, a line
break of the spec's Purpose read as a space.
No index configured SHALL give one notice.
#### Scenario: A capability missing from the index
- **WHEN** `specs/nav/spec.md` exists and the index has no row linking it
- **THEN** the finding names `nav`
#### Scenario: A capability listed twice
- **WHEN** two rows of the index link `specs/nav/spec.md`
- **THEN** one finding names `nav` and both rows
#### Scenario: A Purpose that drifted
- **WHEN** a spec's Purpose and its index row differ
- **THEN** the finding names the capability

### Requirement: Every requirement has a scenario
`hodos check shape` SHALL report a requirement with no scenario, a scenario with no WHEN or no THEN, and a spec with no Purpose (`ShapeGate`).
The shape SHALL be read from the graph the profile built, so another format brings its own: a scenario lies inside its
requirement's span, its clauses are the fields `when` and `then`, a capability's Purpose its field `purpose`.
A profile giving no scenario kind SHALL get no requirement finding and one notice; so SHALL a field no node of its kind carries.
#### Scenario: A requirement without a scenario
- **WHEN** a spec holds `### Requirement: A link reaches a file` followed by no `#### Scenario:`
- **THEN** the finding names the requirement
#### Scenario: A scenario without an outcome
- **WHEN** a scenario holds a WHEN and no THEN
- **THEN** the finding names the scenario
#### Scenario: A spec without a Purpose
- **WHEN** a spec holds no `## Purpose`
- **THEN** the finding names the spec
#### Scenario: A format without scenarios
- **WHEN** the profile gives no scenario kind
- **THEN** nothing is reported and one notice says so

### Requirement: Pages, requirements and sentences stay within their budgets
`hodos check size` SHALL report a page over its line budget, a node over its character budget and a sentence over its word budget (`SizeGate`).
The budgets SHALL be the keys `page-lines`, 500 by default, `node-chars`, 1200, and `sentence-words`, 40; a finding SHALL name
the measured value and the budget. A sentence SHALL be read from prose outside code blocks.
A node's characters SHALL be those of its own lines, a nested node's lines not counted; a code-symbol node is not measured.
#### Scenario: A page past its budget
- **WHEN** the page budget is 200 lines and a spec holds 231
- **THEN** the finding names the spec, 231 and 200
#### Scenario: A table row past the node budget
- **WHEN** the node budget is 1200 characters and a requirement row holds 3400
- **THEN** the finding names the requirement, 3400 and 1200
#### Scenario: A requirement holding long scenarios
- **WHEN** a requirement's own lines hold 400 characters and its scenarios 2000
- **THEN** nothing is reported for the requirement
#### Scenario: A long class a requirement names
- **WHEN** a requirement names a class whose declaration holds more characters than the node budget
- **THEN** nothing is reported for its code-symbol node
#### Scenario: A long sentence in a fenced block
- **WHEN** a sentence past the word budget stands inside a fenced block
- **THEN** nothing is reported

### Requirement: Every code symbol a spec names exists
`hodos check symbols` SHALL report each unresolved `mentions` edge to a code symbol and each unresolved `governs` edge to a glob (`SymbolsGate`).
A requirement SHALL mention each backticked symbol of its own prose, scenarios excluded, and a capability govern each of its
`governs` globs (`CodeFacts`).
A language adapter SHALL decide which words are symbols: in Java, a type's name, upper case first with a lower-case
letter, or that name, `#` and a member (`JavaSymbols`).
#### Scenario: A renamed class
- **WHEN** a requirement names `LinksGate` and no class of that name exists in the source roots
- **THEN** the finding names the requirement and `LinksGate`
#### Scenario: A removed method
- **WHEN** a requirement names `LinksGate#run` and `LinksGate` declares no member `run`
- **THEN** the finding names the requirement and `LinksGate#run`
#### Scenario: A backticked word that is no symbol
- **WHEN** a requirement holds `` `hodos check links` `` or `` `docs/README.md` ``
- **THEN** nothing is reported for it
#### Scenario: A glob matching nothing
- **WHEN** `governs` gives the capability `nav` the glob `nav/**` and no file matches it
- **THEN** the finding names `nav` and `nav/**`
#### Scenario: A field edge
- **WHEN** a decision's field governs section `7.3` and no folder declares it
- **THEN** this gate reports nothing; the `references` gate does

### Requirement: A frozen violation is not reported again
`hodos check` SHALL leave out every finding the baseline file `hodos-baseline.json` holds and SHALL report every other (`Baseline`).
A finding SHALL be matched by its gate, path and message, never its line; `--freeze` SHALL write the baseline, sorted (`BaselineFile`).
A baseline entry of a gate that ran and no finding matches SHALL be reported as stale, on the first line of its entry's path.
#### Scenario: A stored violation recurs
- **WHEN** the baseline holds a broken link and the tree still holds it, three lines lower
- **THEN** nothing is reported and the exit code is 0
#### Scenario: A new violation
- **WHEN** the tree gains a second broken link the baseline does not hold
- **THEN** only that finding is reported and the exit code is 1
#### Scenario: A stored violation is fixed
- **WHEN** the baseline holds a broken link the tree no longer holds
- **THEN** one `baseline` finding names the entry and the exit code is 1
#### Scenario: A baseline written twice
- **WHEN** `--freeze` runs twice over an unchanged tree
- **THEN** both baseline files are equal byte for byte

### Requirement: Findings are reported for a human and as JSON
`hodos check` SHALL run every gate and report all findings sorted by path and line (`CheckCommand`), with a single
gate's exit codes. `--format json` SHALL print each finding's gate, path, line, message and `advisory` mark
(`FindingsJson`); an advisory finding SHALL leave the exit code alone and stay unfrozen (`CheckRun`).
The plugin `dev.hodos` SHALL run `hodos check` as `hodosCheck` under `check`, in its own JVM, failing on a finding
(`HodosPlugin`, `HodosCheckTask`).
#### Scenario: Every gate in one run
- **WHEN** `hodos check` runs over a tree with one broken link and one orphan document
- **THEN** both findings are printed and the exit code is 1
#### Scenario: JSON for a machine
- **WHEN** `hodos check --format json` runs over a tree with one broken link
- **THEN** standard output is one JSON document whose `findings` holds one entry with `gate`, `path`, `line`, `message`
  and `advisory`
#### Scenario: An advisory finding alone
- **WHEN** `hodos check navigability` runs over a tree whose one finding is advisory
- **THEN** the finding is printed ending `[navigability, advisory]` and the exit code is 0
#### Scenario: A finding fails a Gradle build
- **WHEN** a build applies the plugin and its tree holds a link to a missing file
- **THEN** `check` fails and its output names the link
#### Scenario: An unchanged tree in a Gradle build
- **WHEN** `hodosCheck` runs twice over a clean, unchanged tree
- **THEN** the second run reports the task up to date

### Requirement: A navigability lint reports without gating until its ablation
`hodos check navigability` SHALL report deep requirements, wide index pages and ambiguous link text (`NavigabilityGate`).
Depth SHALL count links as `reachable` follows them (`Depths`), from the key `index`, else from the roots, a notice
naming a start that matches no document.
Fan-out SHALL count the files and folders an index page links, once each, against `navigability.fan-out`, 50 by
default, unmeasured.
Its findings SHALL be advisory until `gating` names `navigability` (`Gating`).
#### Scenario: Two links with one text
- **WHEN** a page links `details` twice to two different files
- **THEN** one finding names the page and both targets, and the exit code is 0
#### Scenario: A requirement two pages from the index
- **WHEN** a requirement is reached only through two pages from the index
- **THEN** one finding names it and the depth 2
#### Scenario: The lint set gating
- **WHEN** `gating` names `navigability` and a finding exists
- **THEN** the exit code is 1
#### Scenario: An index page past its fan-out budget
- **WHEN** the fan-out budget is 2 and the index links two files, one of them twice, and a folder of three
- **THEN** the finding names the index, 3 and 2
#### Scenario: A tree with no index
- **WHEN** no index is configured and a requirement sits two links below the root
- **THEN** the finding names the depth 2 and one notice says depth is counted from the roots

### Requirement: Static identifiers use the format's own syntax
hodos SHALL read requirement identifiers and test tags in the syntax the profile in use declares and SHALL NOT define its own
([0005](../../../docs/decisions/0005-static-id-checks-go-upstream-first.md)).
#### Scenario: A format without identifiers
- **WHEN** the profile in use declares no requirement identifier
- **THEN** a requirement is named by its title, and no identifier is reported missing

### Requirement: A diagnostic of the profile is a finding
`hodos check structure` SHALL report each `duplicate-id`, `unmatched-structure`, `range-owner` and `field-target` diagnostic
of the graph as one finding at its first span (`StructureGate`).
#### Scenario: An id declared twice
- **WHEN** a page declares the anchor `usage` on its first line and the heading `# Usage` on its third
- **THEN** one finding names `README.md#usage` and both places

### Requirement: No prose cites a line number
`hodos check lines` SHALL report each citation of a line in prose outside code.
A citation is a source file with its line, as `Main.java:12` or `Main.java#L12`, or the word line with a number tied to a file name, as `Main.java line 12` or `line 12 of Main.java`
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

### Requirement: No page names a leak term
`hodos check leaks` SHALL report each line of a page naming a term of the leak terms file, case ignored, at a word's
start when the term starts with a letter or digit (`LeakGate`).
The file SHALL be the key `leak-terms`, `leak-terms.local.txt` by default, beside `hodos.yml`; one term per line (`LeakTerms`).
A file the repository's gitignore does not match SHALL exit 2; an absent one SHALL give a notice and no finding.
#### Scenario: A term in another case, and inside a longer word
- **WHEN** the terms file holds `abc-` and a page names `xabc-7` on one line and `ABC-7` on another
- **THEN** one finding names the page, the line of `ABC-7` and the term
#### Scenario: No terms file
- **WHEN** the terms file the configuration names is absent
- **THEN** nothing is reported and standard error says the gate ran without terms
#### Scenario: A terms file git would track
- **WHEN** the terms file exists and no gitignore rule matches it
- **THEN** the run exits 2 naming the file

### Requirement: The code a spec names is configured under one key
The key `code` SHALL hold `sources`, `src/main/java` by default, `governs`, globs per capability, and `symbols`, each word
exempt from the symbols gate with its reason, in either place of the configuration (`ConfigurationReader`).
A `governs` key naming no capability of the graph SHALL exit 2 naming the key and the capabilities (`CodeFacts`).
#### Scenario: A symbol exemption without a reason
- **WHEN** `code.symbols` names the word `Class` and no reason
- **THEN** the run exits 2 naming `Class` and `hodos.yml`
#### Scenario: A governs key naming no capability
- **WHEN** `code.governs` names `nav` and the specs hold only the capability `demo`
- **THEN** the run exits 2 naming `code.governs.nav` and `demo`

### Requirement: A line opening with a key starts a sentence
A line opening with a key, as `Kind: tests`, SHALL start a sentence when its paragraph opens so (`Sentences`).
A key is a word opening with a letter, then a colon. Elsewhere such a line SHALL continue its sentence, being prose
wrapped there.
A date and a colon opening a paragraph, as `2026-06-12:`, SHALL be no key: it labels one entry, not a list of fields.
#### Scenario: Lines of keys
- **WHEN** the lines `Kind: …`, `Holds: …` and `Written: …` follow one another, each under the word budget and together over it
- **THEN** nothing is reported
#### Scenario: A wrapped line opening with a word and a colon
- **WHEN** a paragraph opens with prose and its second line opens `note:`, the two lines together over the word budget
- **THEN** the finding names the paragraph's one sentence
#### Scenario: A paragraph opening with a date
- **WHEN** a paragraph opens `2026-06-12:`, its second line opens `agents:`, the two lines together over the word budget
- **THEN** the finding names the paragraph's first line and its one sentence

### Requirement: No source root gives one notice
A tree none of whose configured source roots exists SHALL give no code symbol and one notice from `symbols`; its `governs`
globs SHALL still be checked (`CodeTree`).
#### Scenario: No source root
- **WHEN** no configured source root exists and a requirement names `AppLayout`
- **THEN** nothing is reported for it and one notice says no symbol was checked

### Requirement: A node that is its page is measured as the page
A node that is its page's one typed node, only blank lines after it, SHALL be measured by the page budget alone
(`SizeGate`). Else a page of one node is held to a node's budget, far under the page's.
#### Scenario: A proposal that is one node
- **WHEN** a change node is its page's one typed node, only a blank line after it, and holds more characters than the
  node budget
- **THEN** nothing is reported

### Requirement: The tree leaves out what git attributes mark generated
`hodos check` SHALL NOT read a file `.gitattributes` marks `linguist-generated` (`GitAttributes`).
The mark SHALL count inside a repository, set or with any value but `false`. Nobody edits a generated file, so no finding there can be acted on.
A nearer file SHALL override a farther one and a later line an earlier one; `-linguist-generated` reads the file.
#### Scenario: Generated fixtures
- **WHEN** the repository's `.gitattributes` holds `fixtures/** linguist-generated=true` and `fixtures/SKILL.md` links
  a missing file
- **THEN** nothing is reported for it
#### Scenario: A generated mark unset nearer
- **WHEN** the root `.gitattributes` marks `docs/**` generated and `docs/.gitattributes` holds `keep.md -linguist-generated`
- **THEN** `docs/keep.md` is read and no other page under `docs/` is

### Requirement: A word holds a letter or a digit
A sentence's words SHALL be its tokens holding a letter or a digit (`Sentences`): an arrow or a breadcrumb mark is no word.
A middle dot between spaces SHALL end a sentence: it joins fields as a line break does.
A full stop inside a code span SHALL NOT end a sentence, and one before a closing bracket or quote SHALL.
An HTML `<br>` or a Markdown hard line break (two trailing spaces, a backslash) SHALL end its line, U+2028 in the
tree (`Inlines`), and so its sentence.
#### Scenario: Separators between words
- **WHEN** a sentence holds seven words and five `→` marks and the budget is eight words
- **THEN** nothing is reported
#### Scenario: Fields joined by a middle dot
- **WHEN** `Reads: … · Writes: … · Memory: …` holds three fields, each under the word budget and together over it
- **THEN** nothing is reported
#### Scenario: A code span closing on a full stop
- **WHEN** a sentence names `x.` in a code span and runs on past the word budget
- **THEN** the finding names that one sentence
#### Scenario: A full stop before a closing bracket
- **WHEN** `(five six.)` ends a sentence under the word budget and the next sentence is under it too
- **THEN** nothing is reported
#### Scenario: Lines ended by a break
- **WHEN** two lines each end in `<br>`, each under the word budget and together over it
- **THEN** nothing is reported
#### Scenario: Lines ended by a hard line break
- **WHEN** one line ends in two spaces and the next in a backslash, each under the word budget and together over it
- **THEN** nothing is reported

### Requirement: Abbreviations end no sentence
`e.g.`, `i.e.`, `etc.`, `cf.` and `vs.` SHALL end no sentence. Any case SHALL match (`Sentences`): a reader reads on.
#### Scenario: Common abbreviations
- **WHEN** a sentence holds `E.g.`, `i.e.`, `etc.`, `cf.` and `vs.` and runs on past the word budget
- **THEN** the finding names that one sentence from its first word

### Requirement: Findings are reported as SARIF
`--format sarif` SHALL print one SARIF 2.1.0 log. It SHALL hold a rule per gate and a result per finding with its level,
message, relative location and a fingerprint of gate, path and message, with no time and no absolute path
(`FindingsSarif`, `CheckRun`). A command other than `check`, a gate or `check meaning` SHALL refuse the format and exit 2 (`ReportFormat`).
#### Scenario: A broken link as SARIF
- **WHEN** `hodos check links --format sarif` runs over a tree with one broken link
- **THEN** standard output is one log valid against the SARIF 2.1.0 schema, the link an `error` result of rule `links`
  and the exit code is 1
#### Scenario: An advisory finding as SARIF
- **WHEN** a reported finding is advisory
- **THEN** its result's level is `note`
#### Scenario: A finding moved
- **WHEN** a finding moves three lines down a page
- **THEN** its fingerprint is unchanged
#### Scenario: No findings to report
- **WHEN** `hodos advise --format sarif` runs
- **THEN** it exits 2 naming the format

### Requirement: A PHP or TypeScript class a spec names is resolved
`hodos check symbols` SHALL take a word of the shape of a type name for a symbol in PHP and TypeScript files of the source
roots, and resolve it to the class, interface or trait declared there (`DeclaredSymbols`).
#### Scenario: A PHP and a TypeScript class
- **WHEN** a requirement names a PHP class and a TypeScript class the source roots declare
- **THEN** nothing is reported for them
#### Scenario: An undeclared PHP or TypeScript class
- **WHEN** a requirement names `GhostView` and no PHP or TypeScript file declares it
- **THEN** the finding names the requirement and `GhostView`

### Requirement: An unparsed code file gives one notice
A PHP or TypeScript source file that does not parse SHALL give one notice `unparsed-source: <file>:<line> does not parse` from
`symbols`, no finding, the exit code unchanged (`DeclaredSymbols`, `SymbolsGate`). Else its classes read as undeclared with no
reason given.
#### Scenario: A PHP file that does not parse
- **WHEN** `hodos check` reads a source root holding a PHP file that does not parse
- **THEN** one notice `unparsed-source` names the file and the line, and the exit code is that of the findings alone

### Requirement: A gate reads each page once
`patterns` SHALL read each page's text once for all its requirements, and SHALL ask the tree for each page's part of the
graph, never the whole graph (`PatternsGate`, `Requirements`).
#### Scenario: Two requirements on one page
- **WHEN** a page holds two requirements or more
- **THEN** its text is read once and the whole graph is never asked

### Requirement: A file that is not text is skipped
An entry file that is not valid UTF-8 SHALL be skipped, never a crash, and the other entry files read (`EntryFiles`).
A file that goes while the tree is walked SHALL be read as absent (`EntryFiles`).
A folder holding a `.git` file is another checkout: neither its pages nor its entry files SHALL be read (`GitPaths`,
`PageWalker`, `EntryFiles`).
#### Scenario: A binary entry file
- **WHEN** an entry file holds bytes that are not UTF-8 beside one that is text
- **THEN** only the text one is read
#### Scenario: A file gone mid-walk
- **WHEN** an entry file is a link to a file that does not exist
- **THEN** it is read as absent and the other entry files are read
#### Scenario: A nested checkout
- **WHEN** a folder of the tree holds a `.git` file, a `README.md` and a `.claude/notes.md`
- **THEN** neither of them is read, and the tree's own pages and entry files are

### Requirement: A reader of untrusted input refuses, never crashes
A profile page, `hodos.yml` or the file `--config` names, and a stored file of any bytes SHALL give a value or a `ConfigurationException`; a stored file
that is not UTF-8 SHALL be refused naming the file (`ProfileReader`, `ConfigurationReader`, `StoredText`). A cached run
or advice of any text SHALL be a value or a miss (`GateResultsJson`, `AdviceJson`). Each is a property of fixed seed in
the gate, over mutated valid inputs beside random ones.
#### Scenario: A stored file of any bytes
- **WHEN** `hodos-baseline.json` holds any bytes
- **THEN** reading it gives a baseline or a `ConfigurationException`, never another exception
#### Scenario: A cached run of any text
- **WHEN** a cached run's text is a stored JSON text with any span replaced by any noise
- **THEN** reading it gives the run or a miss

### Requirement: The MCP endpoint's guard holds for any body
The MCP endpoint SHALL answer a request of any body with a wrong token 401 and one from a foreign origin 403, and serve
the next right request (`HttpEndpoints`, `HttpEndpointsTest`).
#### Scenario: Any request body
- **WHEN** three requests carry the same body of any bytes: a wrong token, a foreign origin, then the right token
- **THEN** they are answered 401, 403 and 200

### Requirement: A gate reads the tree a page at a time or names why not
A gate SHALL be a `PageGate`, run once a page over what that page holds, or a `TreeGate` reading the whole graph.
A `TreeGate` SHALL carry its reason in its own class; a run's gate descriptions SHALL hold that reason (`GateDescriptions`,
`GateReadsTest`). A page SHALL be every file holding a node, an edge or a diagnostic (`SpecTree`). A page gate's
findings SHALL equal those of its whole-tree run; over a tree of no page it SHALL run once and give its notice.
#### Scenario: A page gate calls the whole graph
- **WHEN** a class implementing `PageGate` asks the tree for its whole graph
- **THEN** a rule test fails naming the class
#### Scenario: A gate reads the whole tree
- **WHEN** a gate asks the tree for its whole graph and is no `TreeGate`
- **THEN** a rule test fails naming the class
#### Scenario: The gate list
- **WHEN** a run's gates are described
- **THEN** each whole-tree gate's description holds its reason
#### Scenario: Page by page
- **WHEN** a page gate runs over each page of a stand tree
- **THEN** its findings equal those of one run over the whole tree
#### Scenario: An empty tree
- **WHEN** a page gate runs over a tree with no page
- **THEN** it gives its tree-level notice once
#### Scenario: A larger tree
- **WHEN** a page gate runs over a generated tree ten times larger
- **THEN** it opens each source once and allocates at most twice the bytes a page

### Requirement: The stand's gate score needs a clean tree and a planted one
`standScore` SHALL run each gate of `.stand/` over each of its trees and write one row a gate and class to
`build/stand/gates.tsv`: the findings planted, those found, and those printed beyond them (`StandScore`). A gate folder with
no `clean` tree, or with only a `clean` tree, SHALL fail the score naming the gate. The rows SHALL be sorted and equal bytes
for equal trees. The task SHALL call no model and the gate SHALL NOT reach it.
#### Scenario: A gate with only a clean tree
- **WHEN** a gate folder under `.stand/` holds no `clean` tree or only `clean`
- **THEN** `StandScoreTest` fails naming the gate
#### Scenario: Run twice
- **WHEN** `standScore` runs twice over one tree
- **THEN** `build/stand/gates.tsv` is byte-equal

### Requirement: A gate's precision is counted from a label file
`hodos check --labels <file>` SHALL read a file of `path`, `line` and `label` parted by tabs, the label `right` or `wrong`,
and SHALL print `precision: <right> of <labelled>, <n> unlabelled` after the findings, counting the findings of the gate
`hidden` only. A finding with no row SHALL count as unlabelled and in neither share. A file with a row that is no path, line
and label, or that labels one finding twice, SHALL fail the run naming its line. The option SHALL change no finding and no exit.
#### Scenario: Labels over four findings
- **WHEN** three findings hold the labels right, right and wrong and a fourth holds none
- **THEN** `--labels` prints `precision: 2 of 3, 1 unlabelled`
#### Scenario: A label of no verdict
- **WHEN** a row's label is neither `right` nor `wrong`
- **THEN** the run fails naming the file and the line
#### Scenario: Planted instructing comments
- **WHEN** `hodos check hidden` runs over a planted tree of a conceal, exfiltrate or run comment
- **THEN** it reports that comment's finding at its line and no other
