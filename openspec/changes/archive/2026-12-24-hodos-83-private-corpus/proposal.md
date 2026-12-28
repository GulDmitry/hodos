# hodos-83-private-corpus: a first run over a private custom-format corpus repairs what it judged wrong

## Why

A judged sample of the run's findings and recommendations held five wrong findings and three wrong recommendations;
and qualify-reference advised a form the format's own mention rule does not read.

## What Changes

- `symbols` reports an unresolved `governs` edge only when it names a glob; a field edge to a missing section is
  the `references` gate's.
- `supersession` leaves out a citation on a line that also cites the decision superseding it.
- `typed-field` advises only a field whose ids are at least a third of its words.
- qualify-reference writes the alias a format declares for the owner's scope (`SpecTree.aliases`), and gives one
  recommendation per ambiguous mention, one qualified form per candidate.

## Impact

`check/SymbolsGate`, `check/SupersessionGate`, `advise/TypedFieldRecommender`, `advise/QualifyReferenceRecommender`,
`core/port/SpecTree`, the trees wrapping it, `adapter/profile/ProfileReader`, `adapter/filesystem/DirectoryTree`.
