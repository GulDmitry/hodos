# hodos-79: a flaky test is reproduced within a bound and registered

## Why

A flaky test is a defect, but nothing said what to do when it does not reproduce, so a flake was re-run until green.

## What Changes

- `./gradlew :<module>:reproduce` repeats one test class until its run count or its timeout, and reports runs done
  and failures (`Reproduction`).
- `gradle/flaky-tests.tsv` registers a flake no cause was found for; `FlakyRegisterTest` holds every row whole and
  every `@Disabled` to a repeated row naming its bug.
- `docs/rules/flaky-tests.md` holds the procedure.

## Impact

`spec-changes` spec: one requirement added; the build gains `reproduce` (group help), the rule tests one class.
