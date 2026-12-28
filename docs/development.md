# Development

[← README.md](../README.md)

How hodos tests itself. Each part links to its home; nothing here restates it.

| part | what it holds | home |
|------|---------------|------|
| The gate | `./gradlew gate`: every module built and checked, licences, specs, and hodos over its own tree (`checkOwn`, `profileTestOwn`, `indexOwn`, `adviseOwn`, `mcpOwn`) | [The build](../ARCHITECTURE.md#the-build) |
| Rule tests | tests in `rules/src/test/java/dev/hodos/rules/` that pin a rule of `AGENTS.md` or `docs/rules/` on the code and the tree: the rings and compositions, adapter packages per kind, format names, processes, static state, collaborators, check scope, test names, workflows, linter rows | [`testing`](rules/testing.md), [`style`](rules/style.md) |
| The stand | `stand/cases/` (a `nav` case is a data file), `stand/corpora.yml` (the corpora each at a commit), `stand/thresholds/`, `stand/transcripts/` (recorded model runs, replayed without a model) | [test stand research](research/test-stand.md), [sources](sources.md#corpora) |
| Stand case order | `hodos nav draft <cases> --tree <corpus>` first; a model labels only the tasks no archive gives; the second labeller stays | [test stand research](research/test-stand.md) |
| Mutation | PIT over the lines a change touches, by the tests named after their class; an equivalent mutant is a row of `gradle/mutants.tsv` with its reason | [The build](../ARCHITECTURE.md#the-build) |
| The flaky register | a test that does not reproduce on demand is reproduced within a bound and registered in `gradle/flaky-tests.tsv` | [`flaky-tests`](rules/flaky-tests.md) |
| Test data budgets | a collection, parameter source or text block over its budget is a row of `gradle/test-data.tsv` with its reason | [`testing`](rules/testing.md) |
| Measurements | every number hodos measured about itself, dated, newest first | [`measurements`](measurements.md) |
| The refresh | the monthly and pre-release procedure | [`refresh`](refresh.md) |
| Loop completion | `source <(harness/bin/hodos-loop --completion bash)` completes the modes, paces and options (zsh: the same with `--completion zsh`) | [`CompletionCommandTest`](../harness/src/test/java/dev/hodos/harness/cli/CompletionCommandTest.java) |
| The public page | main publishes `site/` to GitHub Pages after the gate | [`ci.yml`](../.github/workflows/ci.yml) |

[Contributing](../CONTRIBUTING.md) lists the steps of a change.
