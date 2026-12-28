## ADDED Requirements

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
