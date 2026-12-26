## ADDED Requirements

### Requirement: A store arm compiles one tree's indexes by store
`nav.arms` SHALL take `one-index`, `two-layers` and `per-context`, each a slicing of one tree's flat index: whole, one a
layer, one a store, each slice served as its own flat index with `open` over the whole tree (`StoreArm`, `ArmTools`).
A tree of fewer than two stores, or of one layer for `two-layers`, SHALL be refused naming what it holds, no model
called, the command exiting 2.
#### Scenario: Three arms over one tree
- **WHEN** a tree holds `business/billing`, `business/claims` and `infrastructure/gateway`
- **THEN** each arm answers the same gold ids, from one, two and three indexes
#### Scenario: One store
- **WHEN** the arm is `per-context` and the tree holds only `business/billing`
- **THEN** the run exits 2 naming `per-context` and `business/billing`
