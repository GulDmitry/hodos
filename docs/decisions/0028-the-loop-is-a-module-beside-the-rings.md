# 0028 — The loop is a module beside the rings

[← decisions](README.md) · rule: [`ARCHITECTURE.md`](../../ARCHITECTURE.md#the-rings) · on [0001](0001-the-rings-are-modules.md), [0013](0013-build-checks-with-logic-are-a-module-outside-the-rings.md)

## Status

Accepted 2026-12-25.

## Context

- hodos's work loop was a shell copy of another project's script in the home folder, run against a jar built elsewhere;
  every drift between the two crashed it, and no test covered it.
- The loop runs sessions back to back on a budget; it is no gate, and the distribution must not ship it.
- A rebuild under a running loop removed a jar verb its loaded body still called, twice in one day.

## Decision

- The loop is the Gradle module `harness`, package `dev.hodos.harness`, built by `hodos.conventions`; it sees no ring and no
  ring sees it (`RingsTest`). `cli` does not ship it; `:harness:installDist` builds it.
- It reaches the world through ports in `dev.hodos.harness.port` (programs, the agent, git, the backlog, the usage report,
  the machine, a pause), each with a fake under its tests; the clock is the JDK's `InstantSource`, built in `Main`.
- Its settings are `harness/loop.properties`, its state the git-ignored `local/loop/`; nothing is read from or written to
  the home bin or a home dot-folder of its own.
- The launcher `harness/bin/hodos-loop` is shell and supervises the JVM: Java cannot tell the owner's INT from a TERM without
  `sun.misc.Signal`, whose internal-API warning no annotation suppresses under `-Werror` (javac 25.0.4, run 2026-12-25).
- A mode runs from its own copy of the jars, `local/loop/lib.<pid>`; a verb runs from the distribution, so a fix to a
  verb reaches it under a live loop.
- The question hook `harness/bin/question-guard` stays shell: a hook must not pay a JVM start.
- Picocli parses the command line; each verb is its own class built from one `Loop` record, so work on one verb never
  edits the list of verbs.

## Rejected

- One loop shared with another project, chosen by a profile: its drift crashed hodos's loop, and it ran code from
  another repository.
- The supervisor in Java: see the signal above.

## Reopen when

- A Java API tells INT from TERM without an internal-API warning.
- A verb's JVM start measures too slow for a hook or a tick: the task's `Measure later` line decides it.
