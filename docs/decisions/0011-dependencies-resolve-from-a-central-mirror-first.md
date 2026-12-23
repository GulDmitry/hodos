# 0011 — Dependencies resolve from a Maven Central mirror first

[← decisions](README.md) · rule: [`ARCHITECTURE.md`](../../ARCHITECTURE.md#the-build) · on [0002](0002-the-linter-stack.md)

## Status

Accepted 2026-12-23: the first CI run failed dependency verification on three metadata files the plugin portal served
in place of Maven Central's.

## Decision

- Every repository block lists Google's Maven Central mirror (`maven-central.storage-download.googleapis.com/maven2`)
  first, then the repository it mirrors: `mavenCentral()`, or `gradlePluginPortal()` for plugins.
- In `pluginManagement` the mirror skips plugin markers (`*.gradle.plugin`): they are the portal's.
- `verification-metadata.xml` is written from an empty Gradle home, so it holds what a fresh runner fetches.
- Integrity stays with dependency verification: the source of an artifact never decides whether it is trusted.

## Rejected

- The portal alone: it serves Gradle module metadata a local cache never fetched, and hosted runners meet Central's rate limits.
- `--refresh-dependencies` in CI: it hides the gap between a local cache and a fresh runner instead of closing it.

## Reopen when

- The mirror is unavailable, or Gradle verifies a portal-served file against Central's checksum.
