## MODIFIED Requirements

### Requirement: Every code symbol a spec names exists
`hodos check symbols` SHALL report each unresolved `mentions` edge to a code symbol and each unresolved `governs` edge (`SymbolsGate`).
A requirement SHALL mention each backticked symbol of its own prose, scenarios excluded, and a capability govern each of its
`governs` globs (`CodeFacts`).
A language adapter SHALL decide which words are symbols and where they are declared: in Java, a word starting upper case and
holding a lower-case letter, declared as a type (`JavaSymbols`).
#### Scenario: A renamed class
- **WHEN** a requirement names `LinksGate` and no class of that name exists in the source roots
- **THEN** the finding names the requirement and `LinksGate`
#### Scenario: A backticked word that is no symbol
- **WHEN** a requirement holds `` `hodos check links` `` or `` `docs/README.md` ``
- **THEN** nothing is reported for it
#### Scenario: A glob matching nothing
- **WHEN** `governs` gives the capability `nav` the glob `nav/**` and no file matches it
- **THEN** the finding names `nav` and `nav/**`

### Requirement: The code a spec names is configured under one key
The key `code` SHALL hold `sources`, `src/main/java` by default, `governs`, globs per capability, and `symbols`, each word
exempt from the symbols gate with its reason (`ConfigurationReader`).
A `governs` key naming no capability of the graph SHALL exit 2 naming the key and the capabilities (`CodeFacts`).
#### Scenario: A symbol exemption without a reason
- **WHEN** `code.symbols` names the word `Class` and no reason
- **THEN** the run exits 2 naming `Class` and `hodos.yml`
#### Scenario: A governs key naming no capability
- **WHEN** `code.governs` names `nav` and the specs hold only the capability `demo`
- **THEN** the run exits 2 naming `code.governs.nav` and `demo`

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
