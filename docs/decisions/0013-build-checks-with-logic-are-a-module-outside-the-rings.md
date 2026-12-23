# 0013 — Build checks with logic are a module outside the rings

[← decisions](README.md) · rule: [`ARCHITECTURE.md`](../../ARCHITECTURE.md#the-build) · on [0001](0001-the-rings-are-modules.md), [0002](0002-the-linter-stack.md)

## Status

Accepted 2026-12-23. Amended 2026-12-23: the module holds the JUnit Platform Launcher for `Reproduction`.

## Context

- The gate gains checks with cases to test: which lines a diff touches, which mutants stand on them, which register row
  explains one.
- Java inside the included build `build-logic/` sits outside `hodos.conventions`: no Error Prone, no PMD, no JaCoCo,
  no PIT. A check must hold for all code (AGENTS.md).
- A ring holding this code would ship it, or teach a ring about Gradle, git and PIT.

## Decision

- Such logic lives in the module `build-tools`, package `dev.hodos.buildtools`, built by `hodos.conventions` like every
  ring, so the whole chain, the 0.80 line floor and PIT hold it.
- No ring sees `build-tools` and it sees no ring; `RingsTest` pins both directions. `cli` does not ship it.
- It reads the JDK, and the JUnit Platform Launcher for `Reproduction` alone. Git runs from Gradle (`git diff -U0`,
  `git merge-base`, `git log`); the module reads text, never a repository.
- Each other module has a configuration `reproduction` on `build-tools`, read by its `reproduce` task alone; no
  ring's classes see it (`RingsTest`).
- A Gradle script in `build-logic/` keeps only wiring: which task runs, on which files, with which arguments.

## Rejected

- Java or Groovy classes in `build-logic/` under Checkstyle alone: a second, weaker standard for the code that judges the rest.
- A PIT mutation interceptor of our own (pitest.org, advanced page, read 2026-12-23): one more artifact on PIT's class
  path, where filtering the report to the changed lines needs none; it would save the minutes of mutants off the diff.
- Arcmutate's `+GIT` feature: a commercial distribution, its licence unverified (blog.pitest.org, read 2026-12-23).
- JGit to read the diff: it reads the user's git configuration, which a gate must not depend on.

## Reopen when

- A check needs Gradle's API at execution time, which a module of plain Java cannot have.
