# hodos-62: hodos check outcomes reports two scenarios with one situation and two outcomes

## Why

A contradiction between two scenarios is decided by whichever one the agent happened to read.

## What Changes

- The OpenSpec profile reads a `GIVEN` line into the field `given`, and a clause keeps its code spans' backticks, so a
  gate sees which words are code.
- `OutcomesGate` compares scenarios whose precondition and trigger, each with its mentions replaced by the nodes they
  resolve to, are equal (`Situations`), and reports an entity their THEN set to two states.
- A clause holding a mention that does not resolve leaves its scenario uncompared.
- A declared precedence does not silence a finding; an exemption with its reason does: OpenSpec has no precedence field.

## Impact

`consistency` spec: the requirement gains its anchors and three scenarios. `profile` spec: the clause requirement reads
`GIVEN` and keeps backticks. `hodos check outcomes` is built.
