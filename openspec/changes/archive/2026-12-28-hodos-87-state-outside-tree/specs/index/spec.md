## ADDED Requirements

### Requirement: The state and the settings may lie outside the tree
The global option `--state <folder>` SHALL keep what a run writes under `.hodos/` (the index, the cache, the vectors)
in that folder. The global option `--config <file>` SHALL read the settings from that file, not from `hodos.yml` at the
tree's root (`Locations`, `IndexFolder`). With `--state` the run SHALL write no file and create no folder in the tree.
With neither option every path and every output SHALL stay as without them.
#### Scenario: A read-only tree
- **WHEN** the tree's folders are read-only and `index`, `search` and `open` run with `--state` naming another folder
- **THEN** each answers, the tree gains no file, and the index is in the state folder
#### Scenario: Settings outside the tree
- **WHEN** `hodos index --config` names a `hodos.yml` outside the tree setting `caps: {flat-index-tokens: 5}`
- **THEN** its settings apply and the flat index is ids alone
