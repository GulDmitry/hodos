## ADDED Requirements

### Requirement: A pace sets what the loop spends first
`balanced` SHALL save tokens first (early hand-off, cheapest model that fits, no repeated run); `turbo` SHALL save wall
time first (larger contexts, `-Pquick` builds, more agents). Both SHALL run independent streams in parallel up to the
slots and keep every safety rule. The turbo commit gate SHALL run `gate.commit.suites.turbo` (`gate -Pquick`); the end
gate SHALL run `gate.end.suites` (`CommitGate`). `-Pquick` SHALL turn off property tests, JaCoCo and `pitestDiff`.
#### Scenario: Turbo commit gate
- **WHEN** the pace is `turbo` and the commit gate runs
- **THEN** it runs `gate -Pquick`, and the end gate runs `gate --rerun-tasks`
