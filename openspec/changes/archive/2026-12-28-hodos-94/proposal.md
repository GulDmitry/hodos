# hodos-94: a two-level arm names a compiled capability by its folder

## Why

Stage A found the two-level arm refusing every `index` call: a compiled capability carries no title, and its purpose sits
in a field, not in the summary. The arm scored for its renderer's defect, not for its shape.

## What Changes

- `nav`: the two-level arm names a capability by the folder its id starts with, and gives its summary or else its
  `purpose` field (`CapabilityLines`).

## Impact

`nav` spec: 1 requirement modified. No code change: the fix and its test landed with stage A.
