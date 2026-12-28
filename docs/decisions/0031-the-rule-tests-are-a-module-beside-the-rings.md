# 0031 — The rule tests are a module beside the rings

[← decisions](README.md) · rule: [`ARCHITECTURE.md`](../../ARCHITECTURE.md#the-rings) · on [0001](0001-the-rings-are-modules.md), [0013](0013-build-checks-with-logic-are-a-module-outside-the-rings.md)

## Status

Accepted 2026-12-27.

## Context

- The rule tests lived in `cli`, the ring that sees every other ring, so a rule about the rings could pass through code of the
  assembly, and `cli` carried ArchUnit, JavaParser and a YAML parser for them alone.
- Their build wiring sat in `cli/build.gradle` as one `afterEvaluate` block: facts about every task, and the graph walk over
  them as Groovy that no test covered.
- The tree had no rule for where a rule test lives.

## Decision

- The rule tests are the module `rules`, package `dev.hodos.rules`, test sources only, built by `hodos.conventions` like
  every module. It sees `core` and `adapter`, the rings the scanners import; no ring sees it (`RingsTest`).
- The plugin `hodos.rule-inputs`, applied by `rules` alone, hands the tests facts: the checks of each source set, the
  verification tasks, the declared edges of each task, the tasks that call a model. It walks nothing.
- The walk over the edges is Java, `TaskGraph`, with its own tests.
- A class of package `dev.hodos.rules` outside the module fails `CheckScopeTest`.
- The workflow files and the native metadata are read by Jackson, a library `adapter` already holds; SnakeYAML Engine leaves
  the catalogue and stays only as Jackson's own dependency.

## Rejected

- Rule tests kept in `cli` with a smaller scope: the assembly judging itself, and its dependencies for the tests' sake.
- The graph walk kept in Groovy: untested logic in the build, against [0013](0013-build-checks-with-logic-are-a-module-outside-the-rings.md).

## Reopen when

- A rule test needs a class of `cli`'s main code: then the rule moves to the ring that owns it.
