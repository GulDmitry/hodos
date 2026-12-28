# hodos-91-specs-from-code: an organization tree, its spec read off the code

## Why

One specification of a whole organization is generated mostly from its code across many repositories and its
architecture model: a business store a bounded context, an infrastructure store a system, facts generated, intent
written ([organization spec](../../../../docs/research/organization-spec.md)). The task built it without a spec.

## What Changes

- An `org` key mounts code repositories beside the tree, reads the architecture model's export or DSL, joins repositories
  to containers and containers to contexts, and chooses the shipped `organization` profile.
- Code facts come from tree-sitter queries over Java, PHP and TypeScript, from GraphQL schemas, BPMN processes and SCIP
  indexes; calls between mounts join their containers.
- `hodos org generate` writes stores of fact pages and OpenSpec skeletons, marked and never overwriting a person's page;
  `org draft` and `org accept` turn a model's draft into requirements citing facts; `org coverage` scores the facts.
- New gates: `generated`, `correspondence`, `evidence`; advisory `architecture`, `layers`, `patterns`.
- Existing gates, the index, advice, nav and the cache hold for a tree of several stores and mounts.

## Impact

New `org` spec; `graph`, `index`, `consistency`, `advise`, `nav` and `cache` specs modified. Code in `core/org`,
`adapter/structurizr`, `adapter/treesitter`, `adapter/graphql`, `adapter/bpmn`, `adapter/scip`, `adapter/org`,
`adapter/filesystem/MountedTree`, the six new gates in `check`, three recommenders in `advise`, `nav/OrgCoverage`,
`nav/StoreArm` and the `Org*` commands in `cli`. No code changes and no test added: every scenario is pinned by a test.
