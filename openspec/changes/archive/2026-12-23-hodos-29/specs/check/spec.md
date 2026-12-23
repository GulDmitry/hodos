## MODIFIED Requirements

### Requirement: Every code symbol a spec names exists
`hodos check symbols` SHALL report a backticked symbol of a requirement's own text that the code does not hold, its
scenarios being example data, and a `governs` glob matching no file (`SymbolsGate`).
Which backticked words are symbols, and where they are looked up, SHALL be decided by a language adapter; Java is the first.
A Java symbol is a word of letters and digits starting upper case and holding a lower-case letter, looked up as a declared
type (`JavaSymbols`).
#### Scenario: A renamed class
- **WHEN** a requirement names `LinksGate` and no class of that name exists in the source roots
- **THEN** the finding names the requirement and `LinksGate`
#### Scenario: A backticked word that is no symbol
- **WHEN** a requirement holds `` `hodos check links` `` or `` `docs/README.md` ``
- **THEN** nothing is reported for it
#### Scenario: A glob matching nothing
- **WHEN** `governs` gives the capability `nav` the glob `nav/**` and no file matches it
- **THEN** the finding names `nav` and `nav/**`

## ADDED Requirements

### Requirement: The code a spec names is configured under one key
The key `code` SHALL hold `sources`, `src/main/java` by default, `governs`, globs per capability, and `symbols`, each word
exempt from the symbols gate with its reason (`ConfigurationReader`).
#### Scenario: A symbol exemption without a reason
- **WHEN** `code.symbols` names the word `Class` and no reason
- **THEN** the run exits 2 naming `Class` and `hodos.yml`
