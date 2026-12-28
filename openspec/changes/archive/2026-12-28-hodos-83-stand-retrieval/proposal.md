# hodos-83-stand-retrieval: the retrieval score ranks per arm and reports the reciprocal rank

## Why

The stand compares arms on ids with no model; `nav ceiling` ranked one arm and gave recall alone, and a private tree has no
archived change to draft cases from.

## What Changes

- `nav ceiling` prints the mean reciprocal rank after its recall lines (`Ceiling`).
- `--arms flat,search,neighbours` ranks by each arm's requirement ranking (`Rankings`); `--format tsv` writes one row a case
  and arm with its reciprocal rank and found at each k.
- `nav draft --edges <kinds>` drafts one case per node with edges of those kinds to requirements (`EdgeCases`).

## Impact

`nav` spec: three requirements added; the ceiling's text output gains one `mrr` line.
