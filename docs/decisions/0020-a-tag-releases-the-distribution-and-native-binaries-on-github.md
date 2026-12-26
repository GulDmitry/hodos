# 0020 — A tag releases the distribution and native binaries on GitHub

[← decisions](README.md) · rule: [`release`](../../openspec/specs/release/spec.md) · map: [`ARCHITECTURE.md`](../../ARCHITECTURE.md#the-build) · supersedes part of [0007](0007-the-cli-ships-on-the-jvm-first.md)

## Status

Accepted 2026-12-24; the binaries experimental since 2026-12-25.
Supersedes the native-image and package-manager part of [0007](0007-the-cli-ships-on-the-jvm-first.md).

## Context

- Install from source is a barrier for everyone who is not a contributor.
- `check` and `nav` are whole; the native binary checks as the JVM distribution (`nativeSmokeTest`).
- A published release and its tag cannot change once the repository makes releases immutable, and an asset upload is
  not atomic (GitHub Docs, Immutable releases, and `gh release create`, read 2026-12-24).

## Decision

- The JVM distribution is the deliverable. The native binaries are experimental and can be removed at any time.
  Oracle left Native Image out of its Java SE products after GraalVM for JDK 24 and moved startup work to OpenJDK's Project
  Leyden ([native image research](../research/native-image.md), unverified at the source, checked 2026-12-25).
- A release is GitHub release assets only: the distribution zip, a native binary for Linux x64, Linux arm64 and macOS
  arm64, the CycloneDX SBOM, `SHA256SUMS`, and the Sigstore bundles of the build provenance and the SBOM attestation.
- `release.yml` runs on a `v*` tag, the gate first; every other job waits for it, and a known vulnerability osv-scanner
  finds in the SBOM fails the build. It leaves a draft; the owner publishes it.
- Started by hand it builds, scans and checksums the same assets, and attests and publishes nothing.
- Release jobs build with Gradle's cache off: an asset comes from the tagged tree alone.

## Rejected

- Maven Central or a package manager: the owner's answer; no user has asked for one.
- A Windows binary: the smoke test runs the JVM start script, and native-image there needs MSVC; Windows runs the zip.
- A macOS x64 binary: unmeasured demand; the zip runs there.
- Publishing from the workflow: an immutable release with a missing asset cannot be mended.

## Reopen when

- GraalVM Community Edition and Mandrel stop shipping a native-image for the current JDK, or a binary costs more upkeep
  than its start time saves: the binaries go, the distribution stays.
- A user asks for a package manager, a Windows or a macOS x64 binary, or the JVM requirement keeps hodos out of a CI.
