# hodos-47: hodos nav bench compares arms by paired differences over seeds

## Why

One run per arm cannot tell an effect from noise, and every later design choice rests on these numbers.

## What Changes

- `hodos nav bench` runs every case under every configured arm and seed, and reports paired differences with a clustered error.
- The keys `nav.arms`, `nav.seeds`, `nav.price` and `nav.ceiling`; a spend ceiling per call and per bench.
- Every transcript stored, one run log line per run, and `hodos nav score` replaying stored transcripts with no model.
- The expected minutes printed before the start, a hang guard at three times them, and `--parallel`.

## Impact

`nav` spec: one requirement modified, one added.
