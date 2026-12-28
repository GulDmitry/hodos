# hodos-73: hodos proof says whether each scenario is pinned by a test, and entity names map as Spring Boot maps them

## Why

A scenario no test would notice breaking is a promise nobody keeps, and hand-kept requirement-to-test links are absent
in practice (arXiv 2206.04462). The entity layer mapped only unannotated names to snake_case, while Spring Boot's
default physical naming maps every unquoted name.

## What Changes

- A new capability `proof`, planned: a model writes one code mutant per scenario through the model port, the tests the
  configuration names run on a copy of the tree, and each scenario gets a verdict: pinned, mislinked, unpinned or
  inconclusive. Accepted mutants are stored under `hodos-proof/` and replayed without a model.
- Decision 0019: proof is a ring of its own that sees `core`, advises with exit 0, and its precision is unmeasured.
- `EntityLayer` maps a name an annotation gives through the same snake_case rule; a quoted name stays as written.

## Impact

`proof` spec: added, three planned requirements. `graph` spec: one requirement modified.
