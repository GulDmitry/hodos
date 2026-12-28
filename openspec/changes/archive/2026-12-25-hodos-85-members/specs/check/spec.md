## MODIFIED Requirements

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
