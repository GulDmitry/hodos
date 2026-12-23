## MODIFIED Requirements

### Requirement: A synonym expands a query, never an id
The compiled index SHALL hold each term node with its name, its aliases, its `aliases` field split on commas, and its id
(`IndexCompiler`, `IndexTerm`). A query holding a term's name or one of its aliases SHALL also search the name and every alias
(`Synonyms`). An alias SHALL NOT be accepted where an id is expected; the refusal SHALL name the term it
aliases (`Lookup`).
#### Scenario: A query by alias
- **WHEN** `basket` is an alias of the term `cart` and the query is `basket`
- **THEN** the result equals the result of the query `cart`
#### Scenario: An alias as an id
- **WHEN** `open` is given `basket`, an alias of the term `cart`
- **THEN** the exit code is 2 and standard error names `basket`
