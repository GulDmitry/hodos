## REMOVED Requirements

### Requirement: A requirement smell is a lint
**Reason**: the `vague-word` ablation showed no retrieval cost, so the gate, its key `smells` and its default lists
were removed (`docs/measurements.md`).
**Migration**: drop `smells` from `hodos.yml` and any baseline entry of gate `smells`.
