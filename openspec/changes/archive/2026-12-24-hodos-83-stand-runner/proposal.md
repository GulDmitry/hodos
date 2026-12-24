# hodos-83-stand-runner: a bench runs chosen cases on chosen models

## Why

The stand runs `hodos nav bench` by name from a Gradle task that takes the cases and the models to run; a bench read
every case of its folder and the one model of the first tree's configuration, so a pilot of ten cases or a run over
three models could not be said on its command line.

## What Changes

- `hodos nav bench --cases <ids>` runs only the cases of those ids, and exits 2 naming an id no case has.
- `hodos nav bench --model <directory>`, repeatable, runs the bench once per directory, with the `model` and `nav.price`
  keys of that directory's `hodos.yml` in place of the first tree's, each model's transcripts and log under its folder.

## Impact

`nav` spec: one requirement added. `cli/build.gradle`: the task `stand`.
