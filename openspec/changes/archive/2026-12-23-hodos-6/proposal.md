# hodos-6: a hodos.yml names the profile

## Why

The profile is a value the user sets; a flag per value does not survive ten gates. One file at the root of the tree holds them,
and a typo in it must fail the run, never become a silent default.

## What Changes

- `hodos.yml` at the root of the tree a run reads is its one configuration, read by `ConfigurationReader`; no parent is searched.
- A missing or empty file means every default; the profile defaults to `openspec`.
- An unknown key, a repeated key, a key without a value and a value of the wrong shape exit 2 naming the key and the file.
- A profile hodos does not have exits 2 naming it and the profiles it has (`Profiles`).
- `check links` reads its tree through the configuration.

## Impact

`profile` spec: one requirement added, one gains its key and anchor. `adapter` gains the runtime dependency Jackson 3 YAML
(Apache-2.0). No finding text changes; a run on a tree without `hodos.yml` is unchanged.
