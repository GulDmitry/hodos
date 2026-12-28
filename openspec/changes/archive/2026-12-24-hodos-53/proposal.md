# hodos-53: hodos advise prints recommendations derived from findings and graph metrics

## Why

A finding says what is wrong at one line; the author of a large specification needs the restructuring that clears the most.

## What Changes

- `hodos advise` runs every gate, keeps the findings `hodos.yml` does not exempt, says each gate notice on standard error, and
  prints each kind's recommendations; a count over the graph follows the same exemptions.
- Measured kinds print first, unmeasured ones under their own heading; `--format json` prints one document.

## Impact

`advise` spec: four requirements modified to name their code anchors; the order named by kind and targets, as a
recommendation has no id.
