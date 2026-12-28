# hodos-61: hodos check states reports an undeclared state and an incomplete state machine

## Why

A scenario moving an entity into a state nobody declared is a requirement no implementation can satisfy; a state with no
way out or no way in is a machine no implementation can complete.

## What Changes

- `StatesGate` reads state and transition nodes a profile builds from a declared table, and the states each scenario
  clause names: a code span after the entity's name.
- It reports a state outside its entity's set, a non-terminal state with no outbound transition and a state no chain of
  transitions from an initial one reaches; reachability is a plain walk in `Machines`.
- A profile giving no state node gives one notice and no finding.

## Impact

`consistency` spec: the requirement gains its anchors, its node fields and three scenarios. `hodos check states` is built.
