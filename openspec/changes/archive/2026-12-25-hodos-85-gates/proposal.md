# hodos-85-gates: markers, cycles and smells over one revision

## Why

A page holding `TBD` ships an open question as a requirement; a cycle of `depends-on` or `governs` edges was found
only for supersession; vague wording is a known requirement smell. hodos reported none of these.

## What Changes

- `hodos check markers`: a marker of the profile's list, a whole token of prose outside code, is one finding naming the
  file, the line and the node holding it. The key `markers` replaces the profile's list.
- `hodos check cycles`: a cycle of one edge kind, every kind but `links` and `mentions`, is one finding naming the kind
  and every id. The supersession cycle moves here: a consumer's baseline entry for it under `supersession` goes stale.
- `hodos check smells`: a vague word, an escape clause or an open-ended list on a requirement's own lines is an
  advisory finding; the key `smells` replaces the profile's lists; it never gates.

## Impact

`check` spec: three requirements added; `consistency`: the supersession requirement loses its cycle clause. `core`:
`config/Wording`; `check`: `MarkersGate`, `CyclesGate`, `SmellsGate`; `nav`: the `vague` injector.
