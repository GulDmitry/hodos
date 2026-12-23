# 0002 — The linter stack

[← decisions](README.md) · rule: [`ARCHITECTURE.md`](../../ARCHITECTURE.md#the-build)

## Status

Accepted 2026-12-23.

## Context

- Most of hodos is written by agents; what no check refuses arrives sooner or later.
- Two linters owning one rule disagree, and a rule switched off with no reason is switched off forever.

## Decision

- One conventions plugin, `hodos.conventions`, applied to every module and so to every source set, tests included.
- The chain: Spotless with google-java-format, javac `-Xlint:all -Werror`, Error Prone with NullAway in JSpecify mode,
  Checkstyle's Google checks with zero warnings allowed, PMD with every Java category at its defaults, JaCoCo with a
  0.80 line floor per module, ArchUnit rule tests, PIT on request.
- A rule is on, or has one row in `gradle/linters.tsv`: `owned` by another tool's rule, `contradicts` a named
  convention, `needs-config` hodos does not have, or `on` with the property changed. `LintersTest` pins the register.
- A warning only upstream can fix has a row in `build-logic/accepted-warnings.txt` naming the version and what ends it.
- Every configuration is locked and every artifact checksum-verified; the SBOM is checked against a licence allow-list.
- `CheckScopeTest` fails when a source set lacks a link of the chain.

## Rejected

- SonarQube or a hosted analyser: a second home for the same rules, and a gate that needs a server.
- A linter per module chosen by need: a check holds for all code.
- Suppression annotations in code as the register: the reason is then scattered and unreviewed.

## Reopen when

- A tool of the chain stops supporting the current Java release for more than one Gradle minor.
