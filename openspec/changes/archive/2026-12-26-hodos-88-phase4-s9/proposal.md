# hodos-88-phase4-s9: `meaning` verdicts are kept, decision 0009 cites only what its page says

## Why

A rerun of `hodos check meaning` over an unchanged tree asked the model every pair again. Decision 0009 said Chroma found that close
distractors hurt most; the page says distractors hurt unevenly and gives no similarity result. The agnix pin already read 0.67.0.

## What Changes

- A model verdict is kept under the model's name and the whole conversation (`KeptVerdicts`, `CheckMeaningCommand`).
- Decision 0009 and the retrieval note state the Chroma claim as the page makes it, re-read 2026-12-26.
- A pair saying `SHALL` against `SHALL NOT` is a contradiction without a call (`ModelCheck`).

## Impact

`cache` spec: one requirement added; `consistency` spec: one scenario added.
