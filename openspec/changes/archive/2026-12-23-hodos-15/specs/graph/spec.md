## MODIFIED Requirements

### Requirement: Names resolve on a scope graph
A reference SHALL resolve to the declarations visible from its scope: its own scope first, then an imported one, then each parent
(`Resolver`).
A qualified reference SHALL resolve its qualifier first, then the name inside that scope, among the declarations whose reach holds
the reference's scope (`ScopeGraph`).
#### Scenario: Two folders declare the same section number
- **WHEN** folders `billing` and `shipping` each declare section 7 and a page of `billing` mentions `§7`
- **THEN** the mention binds to `billing`'s section 7 and no finding is raised
#### Scenario: A qualified section
- **WHEN** a page of `billing` mentions `Shipping §7` and `Shipping` is the alias of folder `shipping`
- **THEN** the mention binds to `shipping`'s section 7
#### Scenario: A qualified name outside its reach
- **WHEN** a page of `billing` mentions `Shipping parcel` and the term `parcel` reaches only `shipping`
- **THEN** the mention is a `dangling-reference`
