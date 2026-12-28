# Decisions

[← AGENTS.md](../../AGENTS.md)

One file per ARCHITECTURAL decision: the rings, a port, the build, how hodos ships. Costly to reverse, or one a
newcomer would undo as wrong. Never a feature's rule or parameter: that lives in `openspec/specs/` or `docs/rules/`.

- Named `NNNN-what-is-decided.md`, numbered in order, never renumbered.
- **Never edited once accepted**, typos aside: a change is a new record, marking the old `superseded by NNNN`.
- Sections: **Status** (date, state), **Context** (what forced it), **Decision**, **Rejected** (each with why),
  **Reopen when** (the measurement changing it); at most 50 lines.
- A record names its rule first, and this index lists every record.

## Index

- [0001 — The rings are modules](0001-the-rings-are-modules.md)
- [0002 — The linter stack](0002-the-linter-stack.md)
- [0003 — OpenSpec first, every format an adapter](0003-openspec-first-every-format-an-adapter.md)
- [0004 — Model calls go through a port](0004-model-calls-go-through-a-port.md)
- [0005 — Static ID checks go upstream first](0005-static-id-checks-go-upstream-first.md)
- [0006 — The fitness library is not adopted yet](0006-the-fitness-library-is-not-adopted-yet.md)
- [0007 — The CLI ships on the JVM first](0007-the-cli-ships-on-the-jvm-first.md)
- [0008 — One typed graph, built by format profiles](0008-one-typed-graph-built-by-format-profiles.md)
- [0009 — Retrieval is a flat index, lexical search and graph hops](0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md)
- [0010 — A model check advises until its precision is measured](0010-a-model-check-advises-until-its-precision-is-measured.md)
- [0011 — Dependencies resolve from a Maven Central mirror first](0011-dependencies-resolve-from-a-central-mirror-first.md)
- [0012 — The configuration is one file at the root of the tree](0012-the-configuration-is-one-file-at-the-root-of-the-tree.md)
- [0013 — Build checks with logic are a module outside the rings](0013-build-checks-with-logic-are-a-module-outside-the-rings.md)
- [0014 — Ranking and token counting are hodos's own code in core](0014-ranking-and-token-counting-are-hodos-own-code-in-core.md)
- [0015 — The MCP server is the protocol's Java SDK in adapter](0015-the-mcp-server-is-the-protocol-s-java-sdk-in-adapter.md)
- [0016 — The Gradle plugin runs the distribution in its own JVM](0016-the-gradle-plugin-runs-the-distribution-in-its-own-jvm.md)
- [0017 — Advise is a ring that sees core alone](0017-advise-is-a-ring-that-sees-core-alone.md)
- [0018 — A layer adds its facts after the specs are resolved](0018-a-layer-adds-its-facts-after-the-specs-are-resolved.md)
- [0019 — Proof is a ring that advises until its precision is measured](0019-proof-is-a-ring-that-advises-until-its-precision-is-measured.md)
- [0020 — A tag releases the distribution and native binaries on GitHub](0020-a-tag-releases-the-distribution-and-native-binaries-on-github.md)
- [0021 — hodos keeps pure results between runs](0021-hodos-keeps-pure-results-between-runs.md)
- [0022 — An external linter is a program behind a port](0022-an-external-linter-is-a-program-behind-a-port.md)
- [0023 — The MCP server speaks HTTP and both eras](0023-the-mcp-server-speaks-http-and-both-eras.md)
- [0024 — Test tags still wait for OpenSpec](0024-test-tags-still-wait-for-openspec.md)
- [0025 — A change is two graphs compared by canonical id](0025-a-change-is-two-graphs-compared-by-canonical-id.md)
- [0026 — A model answers through the Claude Code CLI at least cost](0026-a-model-answers-through-the-claude-code-cli-at-least-cost.md)
- [0027 — The flat index holds without the close-distractor claim](0027-the-flat-index-holds-without-the-close-distractor-claim.md)
- [0028 — The loop is a module beside the rings](0028-the-loop-is-a-module-beside-the-rings.md)
- [0029 — The flat index stays the default; every shape is a nav arm](0029-the-flat-index-stays-the-default-every-shape-a-nav-arm.md)
- [0030 — Mutants are judged on changed lines only](0030-mutants-are-judged-on-changed-lines-only.md)
- [0031 — The rule tests are a module beside the rings](0031-the-rule-tests-are-a-module-beside-the-rings.md)
- [0032 — The index is a folder of sorted tables read by lookup](0032-the-index-is-a-folder-of-sorted-tables-read-by-lookup.md)
- [0033 — The stand is scored and compared by tasks outside the gate](0033-the-stand-is-scored-and-compared-by-tasks-outside-the-gate.md)
- [0034 — The organization spec is one tree in two layers](0034-the-organization-spec-is-one-tree-in-two-layers.md)
- [0035 — Code facts come from tree-sitter-ng; SCIP is read, never run](0035-code-facts-come-from-tree-sitter-ng-and-scip-is-read-only.md)
- [0036 — Generated organization pages are committed](0036-generated-organization-pages-are-committed.md)
