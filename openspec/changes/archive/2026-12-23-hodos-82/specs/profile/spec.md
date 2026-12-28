## ADDED Requirements

### Requirement: An OpenSpec rename points the change at the new id
A `FROM:` and `TO:` pair of a `## RENAMED Requirements` section SHALL point the change at the requirement under its new title,
the edge's attribute `renamed-from` holding the old id; a `FROM:` without its `TO:` SHALL give no edge (`ChangeDeltas`).
#### Scenario: A renamed requirement
- **WHEN** a change's `RENAMED` section holds `FROM:` `Old rule` and `TO:` `New rule`
- **THEN** the change points at `New rule`, its edge naming `Old rule`'s id as `renamed-from`
