# hodos-83-follow-ups: a dated answer keeps its decision, catalogs give value sets, hodos's own tree has a shape

## Why

A judged sample of `supersession` held two wrong findings, both a dated answer citing the decision taken at its date.
`enums` compared no copy: a catalog key path holds no concept name. hodos named no shape of its own, so `rules` never
ran over its own tree.

## What Changes

- A mention pattern's group `date` puts the date it captured on the edge as `dated`; `supersession` leaves a dated
  mention out.
- `enums.catalogs` maps a concept to a key prefix; the catalog layer gives the concept one field node whose values are
  the key segments after the prefix, in any locale.
- `openspec/rules/changes.ttl` holds a shape: every change is archived; `hodos.yml` names it under `rules`, so
  `checkOwn` runs `rules` over hodos and an open change fails the gate.

## Impact

`adapter/profile/mention/MentionScan`, `Links`, `PatternPlace`, `check/SupersessionGate`, `adapter/i18n/CatalogLayer`,
`core/config/CopyLayers`, `adapter/config/ConfigurationReader`, `hodos.yml`, `openspec/rules/changes.ttl`.
