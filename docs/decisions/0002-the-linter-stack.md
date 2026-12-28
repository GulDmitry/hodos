# 0002 — The linter stack

[← decisions](README.md) · rule: [`ARCHITECTURE.md`](../../ARCHITECTURE.md#the-build)

## Status

Accepted 2026-12-23. Amended 2026-12-23: PIT moves into the gate on the diff, CPD and the class rule join the chain,
tests run concurrently, rule tests keep the gate whole and the workflows pinned.

## Context

- Most of hodos is written by agents; what no check refuses arrives sooner or later.
- Two linters owning one rule disagree, and a rule switched off with no reason is switched off forever.

## Decision

- One conventions plugin, `hodos.conventions`, applied to every module and so to every source set, tests included.
- The chain: Spotless with google-java-format, javac `-Xlint:all -Werror`, Error Prone with NullAway in JSpecify mode.
  Then Checkstyle's Google checks with zero warnings allowed, and PMD with every Java category at its defaults.
  Then JaCoCo with a 0.80 line floor per module, refusing a class with a branch no test reaches.
  Then CPD at 74 tokens over every source set (`de.aaschmid.cpd`, the plugin `hodos.duplication`).
  Last, ArchUnit and scanner rule tests, and JUnit running methods and classes concurrently in every module.
- PIT runs inside the gate on the main classes a change touches; a survivor on a changed line fails it, an equivalent
  mutant is a row of `gradle/mutants.tsv`, and the nightly run mutates everything.
- `GateReachTest` fails on a verification task the gate does not reach; `WorkflowsTest` on an action not pinned to a
  full commit, a job without a timeout, or a gate job without the history its merge base needs.
- A rule is on, or has one row in `gradle/linters.tsv`: `owned` by another tool's rule, `contradicts` a named
  convention, `needs-config` hodos does not have, or `on` with the property changed. `LintersTest` pins the register.
- A warning only upstream can fix has a row in `build-logic/accepted-warnings.txt` naming the version and what ends it.
- Every configuration is locked and every artifact checksum-verified; the SBOM is checked against a licence allow-list.
- `CheckScopeTest` fails when a source set lacks a link of the chain.

## Rejected

- SonarQube or a hosted analyser: a second home for the same rules, and a gate that needs a server.
- A linter per module chosen by need: a check holds for all code.
- Suppression annotations in code as the register: the reason is then scattered and unreviewed.
- PIT on request only: no step ran it before a merge, so a survivor reached `main` unseen.
- A commit trailer for an equivalent mutant: the register is reviewed in the tree, as `gradle/linters.tsv` is.

## Reopen when

- A tool of the chain stops supporting the current Java release for more than one Gradle minor.
