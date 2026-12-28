# Measurements

[← AGENTS.md](../AGENTS.md)

Every number hodos measured about itself: a `nav` run, a mutation score, a gate's duration, a refresh's findings.

- **This page is the index**: one row a section, newest first, naming its date, what was measured and its page.
- **Dated, newest first**: one `## YYYY-MM-DD what was measured` section per measurement, on the topic page
  `docs/measurements/<topic>.md` it belongs to, newest first on each page and under 500 lines.
- **Each names what it led to**: a task, a decision, a note, or nothing, said in words.
- **Each can be run again**: the command, the commit, the corpus by its public name, the model and the seeds.
- **Its stand is tracked**: `stand/measurements/<date>-<slug>/` holds the `hodos.yml` it ran with, the script that
  reruns it (resuming a cut run) and, for a public corpus, one row a run, so anyone can recount or rerun it. A section
  links its folder. A private run tracks its configuration shape and script only, never a path or a row.
- A private corpus appears as an aggregate under the name "a private custom-format corpus", nothing else of it.
- A number quoted elsewhere links to its section, never restates it.

| date | what was measured | page |
|------|-------------------|------|
| 2026-12-28 | [the three metrics: Claude Haiku with hodos against Claude Haiku on `raw`, jagt and hodos](measurements/nav.md#2026-12-28-the-three-metrics-claude-haiku-with-hodos-against-claude-haiku-on-raw-jagt-and-hodos) | [nav](measurements/nav.md) |
| 2026-12-28 | [the split-subjects advice over hodos's and jagt's specs, and its precision](measurements/check.md#2026-12-28-the-split-subjects-advice-over-hodoss-and-jagts-specs-and-its-precision) | [check](measurements/check.md) |
| 2026-12-28 | [the prompt cache of the `claude-cli` driver, one case twice](measurements/nav.md#2026-12-28-the-prompt-cache-of-the-claude-cli-driver-one-case-twice) | [nav](measurements/nav.md) |
| 2026-12-28 | [the index folder at any size: header, block skipping, write, per-page scan, one edited page](measurements/runtime.md#2026-12-28-the-index-folder-at-any-size-header-block-skipping-write-per-page-scan-one-edited-page) | [runtime](measurements/runtime.md) |
| 2026-12-28 | [the first whole-run mutation score](measurements/tests.md#2026-12-28-the-first-whole-run-mutation-score) | [tests](measurements/tests.md) |
| 2026-12-27 | [the split-subjects advice over the `loop` spec](measurements/check.md#2026-12-27-the-split-subjects-advice-over-the-loop-spec) | [check](measurements/check.md) |
| 2026-12-27 | [`hodos check patterns` over hodos's own tree: one graph read, not one a requirement](measurements/runtime.md#2026-12-27-hodos-check-patterns-over-hodoss-own-tree-one-graph-read-not-one-a-requirement) | [runtime](measurements/runtime.md) |
| 2026-12-27 | [the cached gates run at once](measurements/runtime.md#2026-12-27-the-cached-gates-run-at-once) | [runtime](measurements/runtime.md) |
| 2026-12-27 | [the files a fresh session loads at start](measurements/runtime.md#2026-12-27-the-files-a-fresh-session-loads-at-start) | [runtime](measurements/runtime.md) |
| 2026-12-27 | [hot spots: fix commits a class holds in the last 300 commits](measurements/tests.md#2026-12-27-hot-spots-fix-commits-a-class-holds-in-the-last-300-commits) | [tests](measurements/tests.md) |
| 2026-12-27 | [mutation score of the whole run](measurements/tests.md#2026-12-27-mutation-score-of-the-whole-run) | [tests](measurements/tests.md) |
| 2026-12-27 | [mutants on changed lines only](measurements/tests.md#2026-12-27-mutants-on-changed-lines-only) | [tests](measurements/tests.md) |
| 2026-12-26 | [EARS pattern lint over five corpora](measurements/check.md#2026-12-26-ears-pattern-lint-over-five-corpora) | [check](measurements/check.md) |
| 2026-12-26 | [the size of each index shape, and the share of gold in the top k lines](measurements/index-shapes.md#2026-12-26-the-size-of-each-index-shape-and-the-share-of-gold-in-the-top-k-lines) | [index-shapes](measurements/index-shapes.md) |
| 2026-12-26 | [the index shapes on Claude Haiku, stage A of the index cost note](measurements/index-shapes.md#2026-12-26-the-index-shapes-on-claude-haiku-stage-a-of-the-index-cost-note) | [index-shapes](measurements/index-shapes.md) |
| 2026-12-26 | [generated lines and generated queries on Claude Haiku, stage B of the index cost note](measurements/index-shapes.md#2026-12-26-generated-lines-and-generated-queries-on-claude-haiku-stage-b-of-the-index-cost-note) | [index-shapes](measurements/index-shapes.md) |
| 2026-12-26 | [a requirement's concern by word lists, against 30 hand labels, and the flat index business-only](measurements/index-shapes.md#2026-12-26-a-requirements-concern-by-word-lists-against-30-hand-labels-and-the-flat-index-business-only) | [index-shapes](measurements/index-shapes.md) |
| 2026-12-26 | [the nav arms rerun on Claude Haiku (M1)](measurements/nav.md#2026-12-26-the-nav-arms-rerun-on-claude-haiku-m1) | [nav](measurements/nav.md) |
| 2026-12-26 | [the MCP surface's experiment 5, fewer hops, on Claude Haiku (M7)](measurements/nav.md#2026-12-26-the-mcp-surfaces-experiment-5-fewer-hops-on-claude-haiku-m7) | [nav](measurements/nav.md) |
| 2026-12-26 | [task success of generated stores over `hodos mcp` against the code alone, on the synthetic organization (M17)](measurements/organization.md#2026-12-26-task-success-of-generated-stores-over-hodos-mcp-against-the-code-alone-on-the-synthetic-organization-m17) | [organization](measurements/organization.md) |
| 2026-12-26 | [AppWorld pilot: the app's API docs against hodos's task cards, on Claude Haiku (M8)](measurements/organization.md#2026-12-26-appworld-pilot-the-apps-api-docs-against-hodoss-task-cards-on-claude-haiku-m8) | [organization](measurements/organization.md) |
| 2026-12-26 | [the store arms on a private custom-format corpus (S9)](measurements/organization.md#2026-12-26-the-store-arms-on-a-private-custom-format-corpus-s9) | [organization](measurements/organization.md) |
| 2026-12-26 | [fact precision and recall, client-call false positives, `layers` and `architecture` precision, organization coverage (M11, M12, M22, M23)](measurements/organization.md#2026-12-26-fact-precision-and-recall-client-call-false-positives-layers-and-architecture-precision-organization-coverage-m11-m12-m22-m23) | [organization](measurements/organization.md) |
| 2026-12-26 | [`hodos org generate`, the gates and `advise` over a private custom-format corpus (M10, M20, M24)](measurements/organization.md#2026-12-26-hodos-org-generate-the-gates-and-advise-over-a-private-custom-format-corpus-m10-m20-m24) | [organization](measurements/organization.md) |
| 2026-12-26 | [`hodos org draft` quality on Haiku over the synthetic organization](measurements/organization.md#2026-12-26-hodos-org-draft-quality-on-haiku-over-the-synthetic-organization) | [organization](measurements/organization.md) |
| 2026-12-26 | [the time of `--tick` with a cached usage reading (P28)](measurements/runtime.md#2026-12-26-the-time-of---tick-with-a-cached-usage-reading-p28) | [runtime](measurements/runtime.md) |
| 2026-12-26 | [the loop's restart after a real TERM and a real kill -9 of its JVM (M3)](measurements/runtime.md#2026-12-26-the-loops-restart-after-a-real-term-and-a-real-kill--9-of-its-jvm-m3) | [runtime](measurements/runtime.md) |
| 2026-12-25 | [drift precision with code compared as the language prints it](measurements/check.md#2026-12-25-drift-precision-with-code-compared-as-the-language-prints-it) | [check](measurements/check.md) |
| 2026-12-25 | [drift precision over one change](measurements/check.md#2026-12-25-drift-precision-over-one-change) | [check](measurements/check.md) |
| 2026-12-25 | [the hidden and agents gates over five OpenSpec corpora](measurements/check.md#2026-12-25-the-hidden-and-agents-gates-over-five-openspec-corpora) | [check](measurements/check.md) |
| 2026-12-25 | [the flat index fits its cap by cutting its longest summaries](measurements/index-shapes.md#2026-12-25-the-flat-index-fits-its-cap-by-cutting-its-longest-summaries) | [index-shapes](measurements/index-shapes.md) |
| 2026-12-25 | [the vague-word ablation on Claude Haiku](measurements/nav.md#2026-12-25-the-vague-word-ablation-on-claude-haiku) | [nav](measurements/nav.md) |
| 2026-12-25 | [the MCP surface's experiments 1-4 and 6 on Claude Haiku](measurements/nav.md#2026-12-25-the-mcp-surfaces-experiments-1-4-and-6-on-claude-haiku) | [nav](measurements/nav.md) |
| 2026-12-25 | [the first nav run on Claude Haiku through the Claude Code CLI](measurements/nav.md#2026-12-25-the-first-nav-run-on-claude-haiku-through-the-claude-code-cli) | [nav](measurements/nav.md) |
| 2026-12-25 | [the MCP surface's experiments on a local model, too small to decide](measurements/nav.md#2026-12-25-the-mcp-surfaces-experiments-on-a-local-model-too-small-to-decide) | [nav](measurements/nav.md) |
| 2026-12-25 | [the MCP surface's experiment 1 piloted on a local model, blocked](measurements/nav.md#2026-12-25-the-mcp-surfaces-experiment-1-piloted-on-a-local-model-blocked) | [nav](measurements/nav.md) |
| 2026-12-25 | [tree-sitter binding on Linux x86-64, under emulation](measurements/runtime.md#2026-12-25-tree-sitter-binding-on-linux-x86-64-under-emulation) | [runtime](measurements/runtime.md) |
| 2026-12-25 | [native binary with the four tree-sitter jars](measurements/runtime.md#2026-12-25-native-binary-with-the-four-tree-sitter-jars) | [runtime](measurements/runtime.md) |
| 2026-12-25 | [JVM start of the loop verbs, against no bash baseline](measurements/runtime.md#2026-12-25-jvm-start-of-the-loop-verbs-against-no-bash-baseline) | [runtime](measurements/runtime.md) |
| 2026-12-25 | [cost of `HostMachine.processes()`](measurements/runtime.md#2026-12-25-cost-of-hostmachineprocesses) | [runtime](measurements/runtime.md) |
| 2026-12-25 | [per-gate time of `hodos check` over hodos and jagt](measurements/runtime.md#2026-12-25-per-gate-time-of-hodos-check-over-hodos-and-jagt) | [runtime](measurements/runtime.md) |
| 2026-12-25 | [tree-sitter binding: natives bundled or built by hodos](measurements/runtime.md#2026-12-25-tree-sitter-binding-natives-bundled-or-built-by-hodos) | [runtime](measurements/runtime.md) |
| 2026-12-25 | [the native binary against the JVM distribution](measurements/runtime.md#2026-12-25-the-native-binary-against-the-jvm-distribution) | [runtime](measurements/runtime.md) |
| 2026-12-25 | [linters off the test path](measurements/tests.md#2026-12-25-linters-off-the-test-path) | [tests](measurements/tests.md) |
| 2026-12-24 | [check and advise over a private custom-format corpus, without a model](measurements/check.md#2026-12-24-check-and-advise-over-a-private-custom-format-corpus-without-a-model) | [check](measurements/check.md) |
| 2026-12-24 | [hodos advise over hodos and jagt](measurements/check.md#2026-12-24-hodos-advise-over-hodos-and-jagt) | [check](measurements/check.md) |
| 2026-12-24 | [the navigability lint over hodos and jagt](measurements/check.md#2026-12-24-the-navigability-lint-over-hodos-and-jagt) | [check](measurements/check.md) |
| 2026-12-24 | [every gate judged against its spec, usefulness beside it](measurements/check.md#2026-12-24-every-gate-judged-against-its-spec-usefulness-beside-it) | [check](measurements/check.md) |
| 2026-12-24 | [structure and reachable after their repairs, labelled twice](measurements/check.md#2026-12-24-structure-and-reachable-after-their-repairs-labelled-twice) | [check](measurements/check.md) |
| 2026-12-24 | [links, size and duplicates judged by two labellers](measurements/check.md#2026-12-24-links-size-and-duplicates-judged-by-two-labellers) | [check](measurements/check.md) |
| 2026-12-24 | [the check measurement rerun after the repairs](measurements/check.md#2026-12-24-the-check-measurement-rerun-after-the-repairs) | [check](measurements/check.md) |
| 2026-12-24 | [the first check measurement: every gate over five OpenSpec corpora](measurements/check.md#2026-12-24-the-first-check-measurement-every-gate-over-five-openspec-corpora) | [check](measurements/check.md) |
| 2026-12-24 | [the stand's pilot on a local model, blocked](measurements/nav.md#2026-12-24-the-stands-pilot-on-a-local-model-blocked) | [nav](measurements/nav.md) |
| 2026-12-24 | [the stand's generated cases against a second labeller](measurements/nav.md#2026-12-24-the-stands-generated-cases-against-a-second-labeller) | [nav](measurements/nav.md) |
| 2026-12-24 | [the cache: uncached, cold and warm runs](measurements/runtime.md#2026-12-24-the-cache-uncached-cold-and-warm-runs) | [runtime](measurements/runtime.md) |
| 2026-12-24 | [ten thousand mentions read through a profile](measurements/runtime.md#2026-12-24-ten-thousand-mentions-read-through-a-profile) | [runtime](measurements/runtime.md) |
| 2026-12-24 | [one graph per run, and hodos's own runs taken from the build cache](measurements/runtime.md#2026-12-24-one-graph-per-run-and-hodoss-own-runs-taken-from-the-build-cache) | [runtime](measurements/runtime.md) |
| 2026-12-24 | [the data hodos's tests arrange inline](measurements/tests.md#2026-12-24-the-data-hodoss-tests-arrange-inline) | [tests](measurements/tests.md) |
| 2026-12-23 | [hodos's own index with postings](measurements/index-shapes.md#2026-12-23-hodoss-own-index-with-postings) | [index-shapes](measurements/index-shapes.md) |
| 2026-12-23 | [test wall time with every infrastructure rule in](measurements/tests.md#2026-12-23-test-wall-time-with-every-infrastructure-rule-in) | [tests](measurements/tests.md) |
| 2026-12-23 | [a flaky test reproduced within a bound](measurements/tests.md#2026-12-23-a-flaky-test-reproduced-within-a-bound) | [tests](measurements/tests.md) |
| 2026-12-23 | [test wall time before and after concurrent tests](measurements/tests.md#2026-12-23-test-wall-time-before-and-after-concurrent-tests) | [tests](measurements/tests.md) |
| 2026-12-23 | [the gate with PIT on the diff](measurements/tests.md#2026-12-23-the-gate-with-pit-on-the-diff) | [tests](measurements/tests.md) |
| 2026-12-23 | [findings of the testing rule tests](measurements/tests.md#2026-12-23-findings-of-the-testing-rule-tests) | [tests](measurements/tests.md) |
| 2026-12-23 | [duplicates and untested classes](measurements/tests.md#2026-12-23-duplicates-and-untested-classes) | [tests](measurements/tests.md) |
