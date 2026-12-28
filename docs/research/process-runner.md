# One process runner

Research checked 2026-12-27. "unverified" = the page read did not say.

## Question

Does a library replace `adapter/process/Program`, which runs a program under a time limit, kills its descendants,
starts no shell, feeds standard input, sets environment entries and keeps or discards its output?

## Evidence

| Source | Finding | Status |
|---|---|---|
| [Apache Commons Exec](https://commons.apache.org/proper/commons-exec/) 2026-12-27 | Release 1.6.0 published 2025-11-25; Apache licence; Java baseline stated only for 1.4.0 (Java 8) | confirmed |
| [`ExecuteWatchdog`](https://commons.apache.org/proper/commons-exec/apidocs/org/apache/commons/exec/ExecuteWatchdog.html) 2026-12-27 | "Destroys a process running for too long"; names only the process given to `start(Process)`; says nothing of descendants | descendants: unverified |
| Commons Exec: stdin, environment, shell | the pages read do not say | unverified |
| [zt-exec](https://github.com/zeroturnaround/zt-exec) 2026-12-27 | 1.13.0 in its install snippet, Apache-2.0, Java 8 minimum; a timeout destroys the process; discard and any `OutputStream` supported | confirmed |
| zt-exec on descendants | "No. There is zt-process-killer for that." | confirmed: does not kill the tree |
| zt-exec release date, last commit | the page shows neither | unverified |
| `Program` descendant case | `ProgramTest.whenRunPassesItsLimitThenItsDescendantsAreKilledAndTheRunIsStopped`: a shell starts `sleep` and waits; past the limit both are gone | measured 2026-12-27 |

## Decision

Keep `Program`. zt-exec states it does not kill descendants; Commons Exec does not state it. `Program` kills the tree
through `ProcessHandle.descendants()` from the JDK, in about ten lines, and a library would add a dependency
and its lock without removing them. `Program` gains input, environment entries and kept or discarded output, so
`ClaudeCliModel` and `CommandTestRun` hold no `ProcessBuilder`; `ProcessesTest` pins it.

Reopens when: a library documents killing the tree and covers input, environment and output files.

OPEN QUESTIONS: does `ExecuteWatchdog` kill descendants (its source and issue tracker not read)?
