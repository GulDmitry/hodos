# 0007 — The CLI ships on the JVM first

[← decisions](README.md) · rule: [`ARCHITECTURE.md`](../../ARCHITECTURE.md#the-build)

## Status

Accepted 2026-12-23. The native-image and package-manager part is superseded by
[0020](0020-a-tag-releases-the-distribution-and-native-binaries-on-github.md).

## Context

- A command-line tool run in CI and by agents should start in milliseconds and need no runtime installed.
- A native image needs reachability metadata for every reflective library, and a build per platform.
- Before the first gates exist, start-up time is not what holds anyone back.

## Decision

- hodos is a JVM application first: `./gradlew :cli:installDist`, a start script and jars, Java 25 required.
- The command line is picocli, which supports a native image through its annotation processor.
- No code relies on run-time classpath scanning, so a native image stays possible.
- A GraalVM native image and a package-manager install are backlog tasks, taken once `check` and `nav` are whole.

## Rejected

- Native image from the first commit: a per-platform release pipeline before there is anything to release.
- A Node or Go rewrite for distribution: the engineering chain of [0002](0002-the-linter-stack.md) is the JVM's.

## Reopen when

- A user reports the JVM requirement or start-up time as the reason hodos is not in their CI.
