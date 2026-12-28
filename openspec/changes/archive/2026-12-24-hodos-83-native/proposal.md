# hodos-83-native: hodos builds as a native binary that checks as the JVM distribution

## Why

A gate that starts in milliseconds and needs no Java installed is one a team adds to every CI job
([0007](../../../../docs/decisions/0007-the-cli-ships-on-the-jvm-first.md)).

## What Changes

- `:cli:nativeCompile` builds the binary with GraalVM's native-image; picocli's annotation processor and
  `META-INF/native-image/` give it the reflection and resources the JVM finds alone.
- `:cli:nativeSmokeTest` runs the binary and the JVM distribution over every gate fixture, outside `gate`; the CI job
  `native` runs both on Linux.

## Impact

`check` spec: one requirement added.
