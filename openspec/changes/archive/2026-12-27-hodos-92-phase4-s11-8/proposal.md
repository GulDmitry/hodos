# hodos-92-phase4-s11-8: the help keeps its colours, the native binary can ask for a terminal

## Why

`ColourPolicy` built a colour scheme with no styles, so `--color always --help` printed only bare resets. The native image held no
downcall metadata for the `isatty` probe, so progress could never show there. The probe's test passed for a probe that always said no.

## What Changes

- The help carries picocli's default styles when colour is on (`ColourPolicy`).
- The native metadata holds the `int(int)` downcall and the image build allows native access (`NativeMetadataTest`).
- The probe is tested on a pseudo-terminal and on a pipe (`StandardErrorProbeTest`).

## Impact

`cli` spec: one scenario added; `release` spec: one requirement added. The native run itself is unverified: no GraalVM on the
machine that made this change.
