# hodos-88-phase4-s11-10: refresh defects

## Why

`checkFixTrailers` judged only a commit carrying `Case`: 23 of 28 commits with a postmortem trailer went unjudged, and
`Class` was free text.

Five layer readers read a repeated key last-wins.
A SCIP index and the stored `app-index.json` were no source of the run: a changed one served a stale cached result.

## What Changes

- `spec-changes`: a commit carrying any of the four trailers is judged for all four; `Class` names a word of
  `fix-classes.txt`.
- `cache`: the run key covers `layers.scip` files and the stored `app-index.json`.
- `release`: the `site` job states and pins its deletion of older Pages deployments and its `deployments: write`.
- `graph`: five layer readers (`YamlMappers`) fail on a repeated key instead of reading the last one.

## Impact

`spec-changes`, `cache`, `graph` and `release` specs: one requirement modified each.
Commits whose `Class` is free prose turn red until the squash rewrites it.
