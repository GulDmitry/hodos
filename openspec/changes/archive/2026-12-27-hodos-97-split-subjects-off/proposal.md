# hodos-97-split-subjects-off: the split-subjects advice leaves the default set until it is measured

## Why

`hodos advise` over hodos's own tree printed 261 `split-subjects` recommendations of an unmeasured kind, so `adviseOwn`
failed on advice nobody had validated.

## What Changes

- `Recommenders.all` no longer holds `SplitSubjectsRecommender`; the class and its tests stay.
- The kind returns to the default set once its `nav` ablation is recorded.

## Impact

`advise` spec: one requirement modified.
