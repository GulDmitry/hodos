## MODIFIED Requirements

### Requirement: A clause names a state
A clause SHALL name a state by a code span after its entity's name, the case ignored, before the next entity's name on
that line (`StateNames`). A THEN negating it, by `not`, `never`, `no longer`, `cannot`, `nor` or `n't` before the span,
SHALL set no state; `states` still sees the name.
A state node SHALL carry the fields `entity`, `title` and `kind`, holding `initial` or `terminal`; a transition node the
fields `entity`, `from` and `to` (`Machines`).
#### Scenario: Two entities in one clause
- **WHEN** the order and the invoice declare states and a WHEN reads ``the invoice of the Order is `closed` ``
- **THEN** it names the order's state `closed` and no state of the invoice
#### Scenario: A negated outcome
- **WHEN** two scenarios hold one WHEN, one THEN sets the order `paid` and the other reads ``the order is not `closed` ``
- **THEN** `outcomes` reports nothing
