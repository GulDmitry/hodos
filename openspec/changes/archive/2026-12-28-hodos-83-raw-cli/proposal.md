# hodos-83-raw-cli: the CLI driver says its tools are replies, a comparison counts cases with gold

## Why

Through `claude-cli` the arm `raw` scored f1 0.00: the model saw the tool lines of the system prompt, called `grep` as a
session tool, got "No such tool available" and answered "tools unavailable". A comparison of 20 cases with 2 controls
printed no `few cases`, though only 18 hold gold.

## What Changes

- The `claude-cli` system prompt says the listed tools are not session tools: the reply is the JSON object naming one.
- `few cases` is judged on the cases with gold, not on all cases.

## Impact

`nav` spec: one requirement scenario added. `stand` spec: one requirement reworded.
