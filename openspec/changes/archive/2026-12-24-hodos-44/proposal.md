# hodos-44: a local model answers nav through an OpenAI-compatible endpoint

## Why

The question nav asks is whether a small model finds its way, and small models run locally.

## What Changes

- A driver in `adapter` for the OpenAI-compatible chat API with tool calls, over the JDK's HTTP client and Jackson.
- The model port is given the time the run has left, so a hung call is cut off and the run ends as `stalled`.
- The arm `own` fails when the tree lacks the index page it starts from, instead of giving the model empty context.

## Impact

`nav` spec: three requirements modified.
