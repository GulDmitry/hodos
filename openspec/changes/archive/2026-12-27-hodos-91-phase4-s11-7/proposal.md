# hodos-91-phase4-s11-7: a code fact id carries its mount, a test source is left out by every stack's naming

## Why

Two mounts serving `GET /health`, or two services each holding `orders.total`, gave one id: one node, `duplicate-id`, and a
request matching both joined the survivor instead of `ambiguous-call`. `testSource` missed PHP, TypeScript and Gradle test names.

## What Changes

- Each mount is read by its own layers; a code fact id carries its mount after the layer (`MountedLayer`, `CodeFactLayers`).
- `testSource` leaves out `*Test.php`, `test/`, `*.test.ts`, `src/integrationTest/` and `src/testFixtures/` (`MountedTree`).

## Impact

`org` spec: one requirement added, one scenario of "A mount's files are read under its id" added.
