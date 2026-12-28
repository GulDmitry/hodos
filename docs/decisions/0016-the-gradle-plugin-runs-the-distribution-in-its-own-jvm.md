# 0016 — The Gradle plugin runs the distribution in its own JVM

[← decisions](README.md) · rule: [`check`](../../openspec/specs/check/spec.md) · map: [`ARCHITECTURE.md`](../../ARCHITECTURE.md) · on [0001](0001-the-rings-are-modules.md), [0007](0007-the-cli-ships-on-the-jvm-first.md)

## Status

Accepted 2026-12-24.

## Context

- A JVM project gates in Gradle; `hodos check` as a task of its `check` makes hodos one line of that build.
- The build's JVM may run an older Java than the distribution's 25, and holds its own versions of Jackson and the rest.
- A plugin seeing the rings would put their libraries on the build's class path and teach a ring about Gradle.

## Decision

- The module `gradle-plugin`, plugin `dev.hodos`, adds `hodosCheck` and makes `check` depend on it.
- The task runs `dev.hodos.cli.Hodos check` in its own JVM, on a Java 25 toolchain, from what the configuration `hodos`
  resolves to; its exit code and printed findings are the command's own.
- It sees no ring and no ring sees it (`RingsTest`); it is built and tested, never published from here.
- Inputs: the distribution and every file of the tree but `build/`, `.gradle/` and hodos's own `.hodos/`, since a link
  may name any file; output: the report; local state: `.hodos/cache/`. An unchanged tree is up to date.

## Rejected

- Calling the command in the build's JVM through Gradle's worker API with class-loader isolation: the build's Java
  version would bound hodos's; unmeasured whether a worker process on a toolchain saves time worth its wiring.
- A plugin depending on `cli`: the rings' libraries on every consumer's build class path.

## Reopen when

- A consumer's build measures the forked JVM's start-up as a cost worth a worker process, or the plugin is published.
