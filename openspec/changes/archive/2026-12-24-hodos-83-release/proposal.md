# hodos-83-release: a tag leaves a draft release of every asset, checksummed, attested and scanned

## Why

Install from source is a barrier for everyone who is not a contributor
([0020](../../../../docs/decisions/0020-a-tag-releases-the-distribution-and-native-binaries-on-github.md)).

## What Changes

- `release.yml` runs on a `v*` tag: the gate first; then the distribution with its SBOM scanned by osv-scanner, and
  each native binary run against the JVM distribution; then checksums, provenance and the SBOM attested, and a draft
  release the owner publishes.
- Started by hand it builds, scans and checksums the same assets and publishes nothing.

## Impact

`check` spec: the native binary requirement moves to a new `release` spec, which adds the release to it.
