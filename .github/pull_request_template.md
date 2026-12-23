<!-- One feature, one commit, against `release`. The rules: AGENTS.md. -->

## What changes

<!-- One sentence: the behaviour after this request, as WHEN and THEN. -->

## Spec change

<!-- The `openspec/changes/<task>/` folder this request carries, or "none: no behaviour changes". -->

## Decision

<!-- The `docs/decisions/` record this request adds or follows, or "none". -->

## Evidence

<!-- The paper or primary page with its check date, the `docs/research/` note, or the measurement in `docs/measurements.md`.
     A choice with none says "unmeasured" and names the experiment that settles it. -->

## Gate

- [ ] `./gradlew gate` exits 0, run, not cached
- [ ] a fixed bug has its regression test, seen red without the fix
- [ ] no employer, project, ticket, machine or home path in the diff
