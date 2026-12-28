# hodos-23: hodos check shape reports a requirement without a scenario and a scenario without WHEN or THEN

## Why

A requirement with no scenario gives an agent nothing to test against.

## What Changes

- `ShapeGate` reads the graph the profile built: a requirement no scenario node lies inside, a scenario without the field
  `when` or `then`, and a capability without the field `purpose` are each one finding.
- A profile giving no scenario kind gets no requirement finding and one notice.

## Impact

`check` spec: one requirement modified.
