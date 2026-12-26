# An organization's specification generated from code: many repositories, one index

Research checked 2026-12-25. Status of a row: "page" = confirmed on the primary page named; "abstract" = confirmed on the paper's
arXiv abstract page; "preview" = confirmed in the standard's free preview (front matter, contents, scope).
"snippet" = seen only in search excerpts; "unverified" = not confirmed on a primary page.
A number without "page" or "abstract" was not read at its source.

The question: an organization holds many repositories in several languages (Java, PHP, a TypeScript front end) and a C4 model of
its systems and containers. Can hodos generate one specification of it, mostly from code, that stays the one source of truth? And
are the business part and the infrastructure part two specifications or one?

## Verdict

- **One specification, two layers, never one file.** Behaviour is cut by bounded context, infrastructure by system and
  environment; each is its own set of capabilities under its own index, and the mapping between them is checked content.
- **Facts are generated, intent is written.** Operations, entities, value sets, states, messages and containers come from code and
  contracts without a model. A model only drafts wording, each sentence citing the facts it rests on, and a person accepts it.
- **The product is the check, as for the app index** ([`agent-packs`](agent-packs.md#verdict)): a generated page is regenerated and
  compared, and every hodos gate runs over it. Unchecked generated requirements measured 6.1% invented and 24.5% smelly.
- **Build on SCIP and tree-sitter, not on a code-graph product.** The one product that maps all three languages with routes is
  licensed for noncommercial use only.

## 1. One specification or two

| Source | What it says | Status |
|---|---|---|
| C4, <https://c4model.com/diagrams> | The core diagrams are the static structure: context, containers, components, code. System landscape, dynamic and deployment are supporting diagrams | page |
| C4 deployment, <https://c4model.com/diagrams/deployment> | Deployment shows how instances of containers "in the static model" are deployed onto infrastructure in one environment: a second view over the same elements | page |
| C4 abstractions, <https://c4model.com/abstractions> | A software system is made of containers, "applications and data stores": a data store belongs to the static model, not to deployment | page |
| C4 landscape, <https://c4model.com/diagrams/system-landscape> | Its scope is an enterprise, organisation or department: a map of the software systems within it | page |
| Structurizr DSL, <https://docs.structurizr.com/dsl/language> | One `model` holds `softwareSystem`, `container`, `component` and `deploymentEnvironment` with `containerInstance` naming a container by identifier; elements carry `url`, `properties`, tags; `!include` and `workspace extends` share elements | page |
| arc42, <https://docs.arc42.org/home/> | One template, twelve sections: building block view 5, runtime view 6, deployment view 7, crosscutting concepts 8, glossary 12 | page |
| arc42 section 1, <https://docs.arc42.org/section-1/> | Requirements live elsewhere: the section is an extract that links to the requirements documents | page |
| arc42 section 3, <https://docs.arc42.org/section-3/> | The business context and the technical context are separate, with a required mapping of domain inputs and outputs to channels | page |
| arc42 section 7, <https://docs.arc42.org/section-7/> | The infrastructure and "the mapping of (software) building blocks to that infrastructure" | page |
| ISO/IEC/IEEE 42010:2022 | One architecture description holds several views, a viewpoint governing one or more; a correspondence is a named relation between elements of the description | preview; clause 3 definitions unverified |
| ISO/IEC/IEEE 29148:2018 | Four specifications by level: business (BRS), stakeholder (StRS), system (SyRS), software (SRS) requirements | preview, clause titles; contents unverified |
| Evans, DDD Reference 2015, <https://www.domainlanguage.com/wp-content/uploads/2016/05/DDD_Reference_2015-03.pdf> | A model and its language hold inside one bounded context; a code base is one manifestation of the boundary; a context map names each model and the translation at its points of contact | page |
| OpenSpec concepts, <https://github.com/Fission-AI/OpenSpec/blob/main/docs/concepts.md> | Specs are organized by domain. "A spec is a behavior contract, not an implementation plan"; what can change without changing visible behaviour does not belong in it | page |
| OpenSpec stores (beta), <https://openspec.dev/docs/stores> | A store is the spec folder in a repository of its own that several code repositories share: "one spec serves all three" | page |
| GitHub Spec Kit, Kiro, BMAD | Each separates what and why (spec, requirements, PRD) from how (plan, design, architecture) as two files of one feature | page |
| SpecMine, arXiv 2608.25202 | 470,795 spec files from 73,030 repositories: implementation detail in specs may help agents "while making specs prone to decay" | abstract |

What follows:

- No source keeps business and infrastructure in two unrelated documents, and every source separates them inside one description.
  Deployment names static elements by identifier; the mapping is required content (arc42, C4 instances, 42010 correspondences).
- Behaviour is cut by domain or bounded context, never by repository; infrastructure follows systems and environments.
- Requirements are the one thing arc42 and 29148 hold apart from the architecture description.

What hodos's retrieval adds ([0009](../decisions/0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md),
[measurements](../measurements/index-shapes.md#2026-12-25-the-flat-index-fits-its-cap-by-cutting-its-longest-summaries)):

- hodos's own 176 requirements fill 7701 of the flat index's 8000 tokens; their ids alone take 2722, about 15 a requirement.
  One flat index therefore holds about 180 requirements with summaries and fails past about 500.
  An organization passes both, so its specification is several indexes whatever the split.
- The first cut that costs a reader least is the layer: a behaviour question needs no deployment node, and a single distractor
  already lowers reliability ([0027](../decisions/0027-the-flat-index-holds-without-the-close-distractor-claim.md)).
  The second cut is the bounded context. Both are unmeasured on an organization corpus: a `nav` arm settles them.

So: **one tree, one graph, one generated top index; a business store per bounded context and an infrastructure store per system,
each a set of capabilities with its own flat index; `realizes` and `depends-on` edges between the layers, checked.**
Two repositories of unrelated specifications would lose the edges every source demands; one mixed capability would fail
OpenSpec's behaviour rule and hodos's caps.

## 2. Recovering a specification from code

| Source | Finding | Status |
|---|---|---|
| Chikofsky and Cross, IEEE Software 1990, doi 10.1109/52.43044 | Design recovery needs knowledge beyond what examining the system gives: the domain and outside information | snippet |
| Ducasse and Pollet, IEEE TSE 2009, doi 10.1109/TSE.2009.19 | Architecture is not explicit in code and drifts as the software evolves | snippet |
| Sneed and Erdös, Workshop on Program Comprehension 1996 | Business rules extracted from COBOL aid an analyst, they replace none | snippet |
| Korn et al., requirements generation from code, arXiv 2606.25550 | Two projects of about 24k and 28k lines, 188 requirements: 6.1% hallucinated, 24.5% of "smell-free" ones smelly, rater agreement κ 0.213; "not yet viable" without human supervision | abstract and tables |
| Ouf et al., user stories from code, arXiv 2509.19587 | Average F1 0.8 up to 200 lines of a snippet; one example lets an 8B model match a 70B one | abstract |
| UCRBench, arXiv 2512.13360 | Use cases recovered from nine projects: partial, weak on domain-specific and multi-module systems, high omission | abstract, no numbers |
| COBRAIN, EASE 2025 | Business rules from COBOL: F1 0.73 for a model against 0.59 for rules, on a manual ground truth | page |
| AgentModernize, arXiv 2605.17535 | A behavioural specification graph: rule recall 92.3%, precision 90.2% on eight scenarios | abstract |
| CIAO, arXiv 2604.08293 | A repository to a C4 and 42010 document: 22 developers rated it broadly accurate, weak on high-level context and deployment views | abstract |
| CodeWiki, arXiv 2510.24428 | Repository documentation in seven languages: 68.79% on the authors' own benchmark and judge | abstract |
| SWD-Bench, arXiv 2604.06793 | A model as judge of documentation is unreliable; the best documentation raises an agent's issue-solving rate by 20% | abstract |
| Evaluating AGENTS.md, arXiv 2602.11988 | Generated and written context files do not raise success and cost over 20% more; overviews do not help | abstract |
| Legacy modernization by specification, arXiv 2612.22166 | Evidence-linked reverse engineering: the residual differences traced to inferred reference data and an unrecorded operator step | abstract |
| Respector, OOPS, OASIS | Endpoints from server code, static or by a model: see [`agent-packs`](agent-packs.md#2-spec-recovery-from-code) | as there |
| A measured hallucination rate for a C4 model generated from code | Not found | gap |
| A study of drift between a generated and a hand-written specification | Not found | gap |

What a repository already holds as data, and what reads it:

| Fact | Standard artefact | Read statically | Status |
|---|---|---|---|
| systems, containers, relationships, deployment | Structurizr DSL; `com.structurizr:structurizr-dsl` 6.2.4, Apache-2.0, in the consolidated `structurizr/structurizr` | yes, a JVM library | page |
| a model already exported | Structurizr's workspace JSON, written by its `export` command (<https://docs.structurizr.com/export>) | yes, plain JSON: no parser of the DSL is needed where the export is committed | page |
| graph operations and their types | a GraphQL schema in SDL files | yes | unverified: no page read |
| HTTP operations | OpenAPI; springdoc reads a running application, NelmioApiDocBundle and API Platform dump from a booted kernel | only where the file is committed | page |
| front-end routes | none official for Angular; Compodoc parses route arrays statically (MIT) | yes | page |
| entities and fields | SQL migrations; ORM mapping annotations and attributes in source | yes | page for Doctrine's schema tool |
| states and transitions | Symfony Workflow YAML, BPMN and DMN model files, an XState literal | yes, each is data | page |
| messages | AsyncAPI 3.1.0 (2026-01-31), CloudEvents 1.0.2; a schema registry is a running service | only where the file is committed | page |
| an inventory across repositories | Backstage's catalog: kinds System, Component, API, Resource, Domain with `dependsOn`, `providesApi`, `partOf`; hand-written | yes | page |
| bounded contexts | Context Mapper's discovery library: an application to a context, endpoints to aggregates, by reflection on the classpath | no | page |

What follows:

- Code gives structure and observed behaviour. Intent, rationale, actors and what is not built need a person or another source:
  the classic literature and the 2025-2026 measurements agree.
- A model's requirements from code are wrong often enough to need a check and a reviewer, and its overviews are not shown to help
  an agent. Model-written skills cost 8 to 11 points against none ([`agent-packs`](agent-packs.md#1-prior-art)).
- Half of the framework-native inventories need a bootable application. A gate over many repositories cannot boot them:
  it reads the artefact a repository commits, or the source.

## 3. Code-map tools

Hard constraints: a permissive licence, no hosted service, a file a foreign program reads, the same output for the same tree.

| Tool | Licence | Java, PHP, TypeScript | Output | Verdict | Status |
|---|---|---|---|---|---|
| GitNexus, `abhigyanpatwari/GitNexus` | PolyForm Noncommercial 1.0.0 | all three; routes; repository groups | an embedded graph database, queried by its CLI or MCP; no export found | excluded by licence | page; export and telemetry unverified |
| SCIP, `scip-code/scip` | Apache-2.0 | scip-java (runs the project's build), scip-typescript, scip-php (one maintainer, no release) | one protobuf schema; `scip print --json`; symbols are global strings | read as an optional input | page |
| tree-sitter and its Java, PHP, TypeScript grammars | MIT | all three | syntax trees and query captures; `jtreesitter` over FFM from Java 23, natives not bundled; `tree-sitter-ng` bundles them over JNI, one maintainer | the extraction engine | page |
| Joern | Apache-2.0 | Java, PHP, JavaScript front ends; TypeScript unconfirmed | a code property graph, exported as GraphML or CSV | heavier than a spec graph needs | page |
| Codebase-Memory MCP, `DeusData/codebase-memory-mcp` | MIT | all three, routes, cross-repository edges | SQLite, schema undocumented, no determinism claim | watch | page |
| CodeQL | GitHub's terms: open-source code and research only | Java, TypeScript; PHP not listed | SARIF, a database | excluded for private code | page |
| Serena | GPL-3.0-or-later, its LSP part MIT | by language server | MCP only | no file to read | page |
| Aider's repository map | Apache-2.0 | all three | a ranked text subset under a token budget | not an inventory | page |
| stack-graphs | Apache-2.0 or MIT | | | archived 2025-09-09 | page |
| LSIF | | | | superseded by SCIP | page |
| JavaParser, Spoon; `nikic/PHP-Parser`; ts-morph | permissive, each one language | one each | a library in its own runtime | JavaParser stays for Java, as today | page |
| DeepWiki, deepwiki-open, CodeWiki, RepoAgent | hosted, or MIT and Apache-2.0 | any | Markdown from a model, mandatory | prose with no check | page; hosted terms unverified |

Recommendation:

- **Contracts first**: Structurizr DSL, OpenAPI, AsyncAPI, SQL migrations, workflow and process model files are read by their
  own parsers as layers, as hodos reads four of them today.
- **Framework facts by tree-sitter queries kept as data**: an annotation, an attribute or a decorator with its literal is syntax,
  needs no build, and no permissive tool emits routes, entities, value sets and states for the three stacks together.
  The queries are hodos's own; the parser and the grammars are not.
- **SCIP as an input, never a step**: where a repository's pipeline already writes an index, hodos reads it for references across
  repositories. hodos runs no indexer: scip-java runs the project's build, which no gate may do.
- Unmeasured: that two runs give byte-equal captures, and what shipping native grammars costs the distribution and the native
  binary ([`native-image`](native-image.md)). A fixture experiment settles both before the choice of binding.

## 4. What is generated, and by what

| Part | From | By | A model |
|---|---|---|---|
| systems, containers, their relationships, deployment instances | the C4 model | Structurizr's parser | no |
| a repository's place in the model | a container's `url` or property against the repository's path | a lookup | no |
| operations, routes, entities, fields, value sets, states, transitions, messages | contracts, else source by query | layer adapters | no |
| calls between repositories | a client's configured target against a container's relationships; SCIP symbols where present | a join in the graph | no |
| the fact pages, the per-store indexes, the top index | the graph | a renderer under the size and fan-out budgets | no |
| a bounded context's border | the C4 model's groups, else a written mapping | configuration | no |
| a requirement's wording, a capability's Purpose, a glossary definition | the facts of one context | a draft behind the model port, each sentence citing fact ids | yes: Claude or a local model for a private corpus |
| goals, actors, rationale, what is not built | nowhere in code | a person | no |

- A fact is no requirement: "the system exposes an operation" is implementation detail by OpenSpec's rule and decays.
  A fact page is a reference a requirement cites; the requirement states the rule the operation serves.
- A draft is refused when a sentence cites no fact or a fact the graph lacks, and it carries a marker until a person accepts it.

## 5. One source of truth

- Each fact has one home: the code or contract it was read from. A generated page states it nowhere else by hand.
- `hodos` regenerates and compares: a committed generated page differing from this tree's render is a finding, as a stale app
  index card is. The page is not marked `linguist-generated`, so every gate reads it
  ([`what-a-gate-reads`](what-a-gate-reads.md)).
- Written intent sits in its own files beside the generated ones and is never overwritten. Its link to a fact is a `specifies`
  edge, so the drift check of [`change`](../../openspec/specs/change/spec.md) reports a requirement whose fact changed.
- The indexes are compiled from the graph, byte-identical on rebuild, as today.

## 6. The checks a generated specification meets

Today's gates and what a generated organization specification does to each:

| Gate or advice | Holds as generated, if the generator | Fails or lacks |
|---|---|---|
| `size` (500 lines a page, 1200 characters a node, 40 words a sentence) | splits a capability by aggregate when a page passes its budget | a drafted sentence past 40 words: refused at the draft |
| `index`, `navigability` (depth 1, fan-out 50), the flat index's cap | writes one index per store | one index over an organization passes all three; several indexes in one tree are not read today |
| `links`, `reachable` | links every page from its store's index | a link into another repository leaves the tree; many repositories as one tree are not read today |
| `structure`, `references`, `duplicates` | qualifies an id by store and capability, writes no templated requirement | one requirement per route would be reported as stated twice |
| `shape` | drafts a WHEN and a THEN per requirement | a fact rendered as a requirement has no honest scenario: facts are pages, not requirements |
| `operations` | | every operation no requirement specifies is a finding: the coverage list, a baseline on day one |
| `fields`, `enums` | | entities are read from Java alone; PHP and TypeScript value sets are not read |
| `states` | emits transitions with states | states read without transitions are all out of reach: a notice is missing |
| `symbols`, `drift`, `anchors` | | symbols are read from Java alone; code is compared as Java prints it |
| `terms` | scopes a term by its context | one word with two meanings in two contexts is legitimate under DDD and is reported today |
| `cycles` | | two containers calling each other form a `depends-on` cycle: real, common, and gating today |
| `smells`, `markers`, `hidden`, `leaks`, `lines` | checks a draft before it is written | none |
| `hodos advise`: split, flatten, qualify, one source | applies them while rendering | no advice names the aggregate to split a capability by, or a sentence to move between the layers |

Checks and advice missing for such a specification:

| Missing | Finding |
|---|---|
| generated page stale | the committed page differs from this tree's render |
| layer correspondence | a container with no repository, a repository with no container, a deployment instance of no container |
| architecture drift, advisory | a call between repositories the model holds no relationship for, and the reverse |
| layer separation, advisory | a business requirement naming a deployment node, a queue or a host: 29148's "appropriate" as read by Lubos et al. (arXiv 2408.10886, unverified on the standard) |
| evidence of a draft | a drafted sentence citing no fact, or an unaccepted draft |
| requirement pattern, advisory | a requirement sentence matching no EARS pattern (<https://alistairmavin.com/ears/>, page; Kiro writes requirements in it, page). Unmeasured on OpenSpec's SHALL sentences |
| intent coverage, advice | the facts of a context no requirement specifies, as one number per capability |

## 7. Measuring it

No model is trained: the private corpus is the first target and the measuring corpus, named "a private custom-format corpus".

- **Coverage against a hand-written specification**: each section and requirement of the written one is matched to generated
  nodes by the facts both name. Reported as section coverage, requirement coverage and the share of generated facts the written
  one never names. A requirement naming no fact counts as intent, outside the denominator.
- **Draft quality**: a seeded sample of drafted requirements judged right, wrong or invented by two labellers, against the 6.1%
  and 24.5% of Korn et al.
- **One specification against separate ones**: one `nav` case set, three arms: one index over everything, a business and an
  infrastructure index, an index per context. Recall, precision, tokens and hops with the paired difference and its error.
- **Task success**: 5 questions over `examples/org`, generated stores over `hodos mcp` against the code alone, 30 runs on Claude
  Haiku: +0.27 with a clustered error of 0.22, within the error ([measurement](../measurements/organization.md#2026-12-26-task-success-of-generated-stores-over-hodos-mcp-against-the-code-alone-on-the-synthetic-organization-m17)).
  The benefit to an agent is unmeasured; the private half waits for its tasks.
- **Determinism**: two renders of one tree are byte-equal, on a synthetic three-language fixture in the gate.

## What makes it not worth building

- The coverage of the hand-written specification stays low after the fact layer is in: then the facts a team needs are not the
  facts code holds, and only the checks are worth keeping.
  Measured 2026-12-26 on a private custom-format corpus, a gold of 30 rows: as-is 8 of 10 rows covered (3 in part), to-be 0 of
  10 with every fact generated, intent 10 outside the denominator. The as-is rows covered name an entity or a field; the two
  missed name a behaviour. Unmeasured: a larger gold, and an initiative whose rows are less about the data model
  ([measurement](../measurements/organization.md#2026-12-26-fact-precision-and-recall-client-call-false-positives-layers-and-architecture-precision-organization-coverage-m11-m12-m22-m23)).
- The split arms differ by less than their error: then one index per store is a cap workaround, not a navigation gain.
- Tree-sitter captures differ between runs or platforms: then the extractors run as programs behind a port, as
  [0022](../decisions/0022-an-external-linter-is-a-program-behind-a-port.md) runs a linter.
