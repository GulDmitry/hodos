# hodos-30-precision: links, size and duplicates judged right on every corpus

## Why

The [measurement rerun](../../../../docs/measurements.md) after the first repairs judged `links`, `size` and `duplicates`
under 0.9: a URL template was reported as a broken link, generated fixtures and changelogs were held to prose budgets, a
proposal was held to a node's budget, and requirements sharing only a lead were reported as stated twice.

## What Changes

- A destination with a scheme or a host is outside the tree even when it is no URI.
- The tree leaves out a file its git attributes mark generated.
- A node that is its page's one typed node, only blank lines after it, is measured by the page budget alone.
- The profile `openspec` exempts a changelog from `size`.
- A word holds a letter or a digit, and a middle dot between spaces ends a sentence.
- Two requirements stating the same clauses are reported only when they also share their title or their scenarios.

## Impact

`check` spec: four requirements added. `consistency` spec: one modified. `profile` spec: one added.
