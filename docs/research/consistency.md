# Consistency across spec layers

Research checked 2026-12-23. "unverified" = not confirmed on a primary page.

## Evidence

| Source | Finding | Status |
|---|---|---|
| NASA FRET (Apache-2.0, v3.1.0) | FRETish → temporal logic, consistency checking; desktop app; needs requirements rewritten | primary |
| DMN analysis arXiv 1603.07466 | Overlap and missing-rule detection on tables as hyper-rectangles | primary abstract |
| PassionNet arXiv 2412.01657 | Pairwise conflict F1 0.61–0.97, needs labelled pairs; optimistic CV | primary |
| VeriSpec arXiv 2610.01847 | LLM verifier on a 405-rule NL spec: 38.5% precision, $11.12 per validated inconsistency | primary |
| SAT-LLM, ASE 2024 NIER, [10.1145/3691620.3695302](https://doi.org/10.1145/3691620.3695302) | LLM → SMT conflicts; P 1.00 R 0.83 F1 0.91 against GPT-4's 0.85, 0.31, 0.46, on one set of 45 requirements and 12 conflict sets | primary full text, 2026-12-25 |
| arXiv 2605.29442 (20,574 agent sessions) | Causes: instruction-following failure 36.49%, underspecified/ambiguous/inconsistent instruction 15.36%; 44.10% of misread-intent episodes underspecified | primary |
| arXiv 2611.05094 | An orchestrator judging its own checks is the weak point | primary abstract |
| Fucci et al. arXiv 2206.04462 | Hand-kept requirement→test links absent in practice | primary abstract |
| arXiv 2608.25202 v5 (SDD in practice) | Most participants report code and spec diverged, by implementation drift or spec decay; in 63% of 266 repos one person ever touched a spec; 98.3% of 36,888 spec files have one author | primary full text, 2026-12-25 |
| Spec decay arXiv 2612.40537 (257 OpenSpec repositories) | A model jury linking scenarios to tests found later contradictions: scenario-test 10.1% of 2,258 pairs, scenario-code 7.7% of 981 scenarios (Python, TypeScript), none in Java; 61% and 53% real by a manual check of 143; 69.8% left the scenario unchanged. It asks tools to link scenarios to tests | primary abstract, 2026-12-25 |
| Atlas migrate lint; Spectral; oasdiff; buf breaking; Specmatic; ArchUnit 1.5.1 FreezingArchRule; Jena SHACL ShaclValidator; Sphinx-Needs 9.4.0 | Good single-layer linters; none joins requirements text | primary |

## Consequences

- Formal languages need a second artefact that drifts; Markdown stays the source.
- Deterministic slice: a WHEN/THEN scenario is (precondition, trigger, outcome); with terms resolved to nodes, contradiction = same precondition and trigger, different outcome; tables get gap/overlap checks.
- LLM contradiction/duplicate checks are advisory (exit 0) until a labelled corpus shows precision ≥ a configured floor (start 0.9, estimate); only on pairs checks 8/9 cannot decide that share ≥2 resolved nodes. Recall from seeded mutants (negated outcome, swapped state, changed number); precision from a human-labelled sample; recorded per model and prompt version.
- hodos calls or reads the single-layer tools, never reimplements them.
- No edge is a hand-kept link record: every edge is derived by an adapter or is an id already in the text that must resolve.
- A gate is a deterministic process outside the agent being gated.
- Harm order: gaps/underspecification; contradiction; spec↔contract/schema drift; terminology drift; duplicates.

## Graph model

Nodes carry id, kind, source (file + anchor), layer. Kinds of the specification: Term (name, aliases, definition); Requirement, Scenario (modality, given/when/then, resolved terms). Kinds of the code: Entity, Field (type, nullability, enum values); State, Transition (owner, from, to, trigger); Operation (protocol, method+path or rpc, schemas); Message (channel, schema). Kinds of the UI and design: Screen, UiState, CopyKey (route, locales); Component, Decision (allowed deps; status, supersedes).
Edges: defines, mentions, specifies, realizes, persists, exposes, emits, consumes, renders, supersedes, dependsOn; each records its deriving adapter.

```java
interface ArtifactAdapter {
    Layer layer();
    boolean accepts(Path file);
    GraphFragment read(Path file, SourceReader in); // facts + parse diagnostics, never judgements
}
```

Parsers: commonmark-java (OpenSpec), swagger-parser / asyncapi parser, JSqlParser or Atlas inspected-schema JSON, javaparser or ArchUnit importer (JPA), JSON/properties (i18n), a declared route inventory (UI) — all unverified.

Rule engine: plain Java predicates behind an ArchUnit-style fluent API with a frozen-violation store (chosen); RDF export + Jena SHACL for user rules (second); CEL for one-line user rules (later). Rejected: Soufflé (no JVM embedding) and Neo4j (server). JGraphT for reachability/cycles.

## First 15 hard checks (deterministic, harm × feasibility)

1. Dangling reference: every link or id resolves to exactly one node.
2. Requirement without scenario: ≥1 Scenario with WHEN and THEN.
3. Undefined term: every marked glossary term resolves to one Term.
4. One term, one meaning: no shared name/alias; no Term with two definitions.
5. Orphan spec: reachable from the index and ≥1 inbound mention.
6. Unknown state: a State named in a Scenario belongs to its entity's declared set.
7. State-machine completeness: non-terminal States have an outbound Transition; all reachable from the initial.
8. Conflicting outcome: identical resolved (given, when), THEN assigns different values to one node.
9. Duplicate requirement: identical normalised clause sets.
10. Operation coverage: every OpenAPI/AsyncAPI/proto Operation specified by a Requirement; every named Operation exists.
11. Field coverage: every Field a spec names exists in schema and entity with same type family and nullability.
12. Enum agreement: one concept's value sets equal across spec, DB, entity, API schema, i18n keys.
13. Removed but alive: a REMOVED requirement has no surviving Operation, Field or CopyKey realizing it.
14. Copy coverage: every UiState a spec names has a CopyKey in every configured locale.
15. Decision supersession: no citation of a superseded Decision; no supersession cycle.
Checks 1–5, 9, 15 need only the Markdown adapter: they ship first.

## Tasks (one commit each)

1. Graph core (node, edge, source anchor, immutable builder) — WHEN two fragments define one id THEN a duplicate-id diagnostic names both sources.
2. OpenSpec adapter — WHEN a requirement has two scenarios THEN one Requirement, two Scenarios with clauses.
3. Rule API, finding type, CLI exit code — WHEN a rule reports THEN exit non-zero, printing file, anchor, rule id.
4. Checks 1, 5. 5. Checks 2, 9. 6. Glossary adapter, checks 3, 4. 7. Frozen-violation store — WHEN a stored violation recurs THEN green; WHEN a new one appears THEN red.
8. State extraction, checks 6, 7. 9. Check 8. 10. OpenAPI adapter, check 10. 11. SQL schema + JPA adapters, check 11. 12. Check 12. 13. AsyncAPI + proto adapters, check 13. 14. i18n adapter check 14; decision adapter check 15. 15. RDF export + Jena SHACL runner. 16. LLM advisory check with mutant corpus — WHEN corpus precision < floor THEN it cannot be set gating.

Open: what `openspec validate --strict` already checks; SAT-LLM primary figures; whether glossary terms are marked in the text or inferred (check 3 depends on it).
