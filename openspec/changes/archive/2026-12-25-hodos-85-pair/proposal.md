# hodos-85-pair: two revisions compared by canonical id

## Why

hodos read one revision only, so it could not say what a change did to the requirements; peers list what a change
added, removed or reworded.

## What Changes

- A revision is written once under `.hodos/revisions/<commit>/` and read by the same assembly as the working tree.
- A node's fingerprint is the SHA-256 of its text, white space collapsed.
- `hodos diff <earlier> [<later>]` lists each requirement added, removed, changed or renamed, by canonical id.

## Impact

New capability `change`. `core`: `change/Fingerprints`, `GraphDiff`, `Change`; `adapter`: `filesystem/GitRevisions`,
`json/ChangesJson`; `cli`: `DiffCommand`, `RevisionAssembly`.
